package com.prernamittal.captiongenerator.features.recognition

import com.prernamittal.captiongenerator.core.analytics.Analytics
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.prernamittal.captiongenerator.ai.engine.SubtitleEngine
import com.prernamittal.captiongenerator.ai.engine.toCaptionSegments
import com.prernamittal.captiongenerator.domain.models.ProjectStatus
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.domain.repositories.ProjectRepository
import com.prernamittal.captiongenerator.media.audio.AudioExtractor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * Represents which stage of the 4-step pipeline is currently executing.
 */
enum class PipelineStage {
    IDLE,
    EXTRACTING_AUDIO,
    LOADING_MODEL,
    RUNNING_INFERENCE,
    BUILDING_SEGMENTS,
    COMPLETE,
    ERROR
}

/**
 * UI state for the caption generation progress screen.
 */
data class GenerationUiState(
    val stage: PipelineStage = PipelineStage.IDLE,
    val overallProgress: Float = 0f,
    val stageMessage: String = "Starting…",
    val wordsFound: Int = 0,
    val segmentsCreated: Int = 0,
    val audioDurationMs: Long = 0L,
    val errorMessage: String? = null,
    val completedProjectId: String? = null
) {
    val isRunning: Boolean get() = stage != PipelineStage.IDLE &&
            stage != PipelineStage.COMPLETE &&
            stage != PipelineStage.ERROR

    val isComplete: Boolean get() = stage == PipelineStage.COMPLETE
    val isError: Boolean get() = stage == PipelineStage.ERROR

    /** Per-stage completion state for the pipeline steps display. */
    val isAudioExtracted: Boolean get() = stage.ordinal > PipelineStage.EXTRACTING_AUDIO.ordinal
    val isModelLoaded: Boolean get() = stage.ordinal > PipelineStage.LOADING_MODEL.ordinal
    val isInferenceRunning: Boolean get() = stage == PipelineStage.RUNNING_INFERENCE
    val isInferenceComplete: Boolean get() = stage.ordinal > PipelineStage.RUNNING_INFERENCE.ordinal
    val isSegmentsBuilding: Boolean get() = stage == PipelineStage.BUILDING_SEGMENTS
    val isSegmentsComplete: Boolean get() = stage == PipelineStage.COMPLETE
}

/**
 * ViewModel that orchestrates the full 4-stage offline caption generation pipeline:
 *
 * Stage 1 — Audio Extraction: Uses FFmpeg to extract 16kHz mono WAV from the source video.
 * Stage 2 — Model Load:       Initializes SubtitleEngine with model from internal storage.
 * Stage 3 — AI Inference:     Runs sherpa-onnx offline inference on the WAV audio.
 * Stage 4 — Segment Build:    Groups raw word timestamps into subtitle cards and persists to DB.
 *
 * Correct handling:
 * - `SubtitleEngine` is released in `onCleared()` to prevent native C++ memory leaks.
 * - All coroutines are launched on `viewModelScope` — automatically cancelled on ViewModel death.
 * - Progress is reported to `_uiState` using `MutableStateFlow` for reactive UI updates.
 */
class CaptionGenerationViewModel(
    private val projectId: String,
    private val projectRepository: ProjectRepository,
    private val audioExtractor: AudioExtractor,
    private val context: Context
) : ViewModel() {

    companion object {
        private const val TAG = "CaptionGenerationVM"

        fun provideFactory(
            projectId: String,
            projectRepository: ProjectRepository,
            audioExtractor: AudioExtractor,
            context: Context
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CaptionGenerationViewModel(
                    projectId = projectId,
                    projectRepository = projectRepository,
                    audioExtractor = audioExtractor,
                    context = context
                ) as T
            }
        }
    }

    private val _uiState = MutableStateFlow(GenerationUiState())
    val uiState: StateFlow<GenerationUiState> = _uiState.asStateFlow()

    // Hold reference for memory-safe cleanup in onCleared()
    private var subtitleEngine: SubtitleEngine? = null
    private var generationJob: Job? = null

    /**
     * Starts the full end-to-end caption generation pipeline for [projectId].
     * Safe to call multiple times — subsequent calls are ignored if already running.
     */
    fun startGeneration() {
        if (_uiState.value.isRunning) {
            Log.d(TAG, "Generation already in progress, ignoring duplicate start call.")
            return
        }

        generationJob = viewModelScope.launch {
            runCatching {
                executeGenerationPipeline()
            }.onFailure { throwable ->
                if (throwable is CancellationException) {
                    Log.d(TAG, "Caption generation coroutine cancelled.")
                    return@launch
                }
                Log.e(TAG, "Caption generation failed: ${throwable.message}", throwable)
                Analytics.log("captions_failed", "stage" to _uiState.value.stage.name.lowercase())
                // Exception text names files and engines, so the user gets a per-stage message
                val userMessage = when (_uiState.value.stage) {
                    PipelineStage.EXTRACTING_AUDIO -> "Could not read audio from this video."
                    PipelineStage.LOADING_MODEL -> "Could not set up the language. Check your internet and try again."
                    else -> "Caption generation failed. Please try again."
                }
                _uiState.value = _uiState.value.copy(
                    stage = PipelineStage.ERROR,
                    overallProgress = 0f,
                    errorMessage = userMessage
                )
                // Mark project as error state in DB
                runCatching {
                    val project = projectRepository.getProjectById(projectId)
                    if (project != null) {
                        projectRepository.saveProject(project.copy(status = ProjectStatus.ERROR))
                    }
                }
            }
        }
    }

    /**
     * Cancels any in-progress generation and releases native resources.
     */
    fun cancelGeneration() {
        generationJob?.cancel()
        runCatching { com.arthenica.ffmpegkit.FFmpegKit.cancel() }
        releaseEngine()
        _uiState.value = GenerationUiState(
            stage = PipelineStage.IDLE,
            stageMessage = "Cancelled"
        )
    }

    private suspend fun executeGenerationPipeline() {
        // ── Load project from database ──────────────────────────────────────
        val project: VideoProject = projectRepository.getProjectById(projectId)
            ?: throw IllegalArgumentException("Project '$projectId' not found in database.")

        // With a voice-over, the captions are for what the voice-over says
        val videoUri = Uri.parse(project.audio.voiceOver?.uri ?: project.sourceVideoUri)

        // ── Stage 1: Extract 16kHz mono WAV from the source video ──────────
        updateStage(PipelineStage.EXTRACTING_AUDIO, 0.05f, "Extracting audio from video…")
        Log.i(TAG, "Stage 1: Extracting audio from ${project.sourceVideoUri}")

        projectRepository.saveProject(project.copy(status = ProjectStatus.TRANSCRIBING))

        val wavFile: File = audioExtractor.extractAudioToWav(videoUri)
            .getOrElse { e ->
                throw RuntimeException("Audio extraction failed: ${e.message}", e)
            }

        if (!wavFile.exists() || wavFile.length() == 0L) {
            throw RuntimeException("Extracted WAV file is empty or missing at: ${wavFile.absolutePath}")
        }

        updateStage(PipelineStage.EXTRACTING_AUDIO, 0.25f, "Audio extracted (${wavFile.length() / 1024}KB)")
        Log.i(TAG, "Stage 1 complete: WAV at ${wavFile.absolutePath} (${wavFile.length()} bytes)")

        // ── Stage 2: Initialize the Sherpa-ONNX model ───────────────────────
        updateStage(PipelineStage.LOADING_MODEL, 0.30f, "Preparing language…")
        Log.i(TAG, "Stage 2: Initializing SubtitleEngine from internal storage")

        // 1. Resolve model by specific language code
        val selectedLang = project.selectedLanguageCode.lowercase().trim()
        val modelInfo = com.prernamittal.captiongenerator.ai.manager.ModelManager.getDetailedModelInfo(selectedLang)

        val downloader = com.prernamittal.captiongenerator.ai.download.DefaultModelDownloader(context)
        val isDownloaded = downloader.isModelDownloaded(selectedLang)

        if (!isDownloaded) {
            updateStage(PipelineStage.LOADING_MODEL, 0.32f, "Downloading language pack (${modelInfo.sizeDisplay})…")
            val dlResult = downloader.downloadLanguageModel(selectedLang) { state ->
                if (state is com.prernamittal.captiongenerator.ai.download.ModelDownloadState.Downloading) {
                    val overall = 0.30f + (state.progress * 0.12f)
                    val mbDl = state.bytesDownloaded / (1024 * 1024)
                    val mbTot = state.totalBytes / (1024 * 1024)
                    updateStage(PipelineStage.LOADING_MODEL, overall, "Downloading: $mbDl MB / $mbTot MB (${(state.progress * 100).toInt()}%)")
                }
            }
            if (dlResult.isFailure) {
                throw RuntimeException("Failed to download AI model for $selectedLang: ${dlResult.exceptionOrNull()?.message}")
            }
        }

        val targetDir = downloader.getModelDirectory(selectedLang)
        val modelDir = if (targetDir.exists() && targetDir.isDirectory && downloader.isModelDownloaded(selectedLang)) {
            targetDir
        } else {
            resolveModelDirectory(selectedLang)
                ?: resolveModelDirectory(modelInfo.id)
                ?: throw RuntimeException(
                    "Model '${modelInfo.name}' could not be located in internal storage at: ${targetDir.absolutePath}"
                )
        }

        val engine = try {
            SubtitleEngine(
                modelDir = modelDir,
                languageCode = selectedLang,
                numThreads = 2
            )
        } catch (t: Throwable) {
            throw RuntimeException("Failed to initialize AI model from ${modelDir.name}: ${t.message}", t)
        }
        subtitleEngine = engine

        updateStage(PipelineStage.LOADING_MODEL, 0.44f, "Language ready")
        Log.i(TAG, "Stage 2 complete: SubtitleEngine ready with model from ${modelDir.absolutePath}")

        // ── Stage 3: Run offline AI inference ───────────────────────────────
        updateStage(PipelineStage.RUNNING_INFERENCE, 0.45f, "Transcribing speech offline…")
        Log.i(TAG, "Stage 3: Running Sherpa-ONNX inference on ${wavFile.absolutePath}")

        val subtitleResult = engine.generateCaptions(wavFile.absolutePath) { progress ->
            val overall = 0.45f + (progress * 0.30f)
            val percent = (progress * 100).toInt()
            updateStage(
                PipelineStage.RUNNING_INFERENCE,
                overall,
                "Transcribing speech offline ($percent%)…"
            )
        }

        updateStage(
            PipelineStage.RUNNING_INFERENCE,
            0.75f,
            "Found ${subtitleResult.words.size} words (${subtitleResult.audioDurationMs / 1000}s audio)"
        )
        Log.i(TAG, "Stage 3 complete: '${subtitleResult.fullText.take(80)}…' (${subtitleResult.words.size} words)")

        // Release native engine resources as soon as inference is done
        releaseEngine()

        // Clean up temporary WAV file from cache
        runCatching { wavFile.delete() }

        // ── Stage 4: Build subtitle segments and persist ────────────────────
        updateStage(PipelineStage.BUILDING_SEGMENTS, 0.80f, "Building subtitle segments…")
        Log.i(TAG, "Stage 4: Grouping ${subtitleResult.words.size} words into caption segments")

        val captionSegments = subtitleResult.toCaptionSegments(
            maxWordsPerSegment = 5,
            maxDurationPerSegmentMs = 3000L
        )

        _uiState.value = _uiState.value.copy(
            wordsFound = subtitleResult.words.size,
            segmentsCreated = captionSegments.size,
            audioDurationMs = subtitleResult.audioDurationMs
        )

        // Save completed project with segments and status to Room DB
        val updatedProject = project.copy(
            segments = captionSegments,
            // A voice-over can be shorter or longer than the video it is laid over
            durationMs = if (project.audio.voiceOver == null) subtitleResult.audioDurationMs else project.durationMs,
            status = ProjectStatus.READY_FOR_EDITING,
            modifiedAtEpochMs = System.currentTimeMillis()
        )
        projectRepository.saveProject(updatedProject)

        Log.i(TAG, "Stage 4 complete: ${captionSegments.size} segments saved to DB for project $projectId")
        Analytics.log(
            "captions_generated",
            "language" to project.selectedLanguageCode,
            "captions" to captionSegments.size,
            "video_seconds" to subtitleResult.audioDurationMs / 1000
        )

        // ── Complete ─────────────────────────────────────────────────────────
        _uiState.value = _uiState.value.copy(
            stage = PipelineStage.COMPLETE,
            overallProgress = 1.0f,
            stageMessage = "${captionSegments.size} captions generated — ready to edit!",
            completedProjectId = projectId,
            wordsFound = subtitleResult.words.size,
            segmentsCreated = captionSegments.size
        )
    }

    private fun updateStage(stage: PipelineStage, progress: Float, message: String) {
        _uiState.value = _uiState.value.copy(
            stage = stage,
            overallProgress = progress,
            stageMessage = message
        )
    }

    /**
     * Resolves the model directory for [targetModelName] in internal storage.
     * Falls back to any directory containing a `tokens.txt` and `.onnx` file.
     */
    private fun resolveModelDirectory(targetModelName: String? = null): File? {
        if (!targetModelName.isNullOrBlank()) {
            val targetDir = com.prernamittal.captiongenerator.ai.manager.ModelManager.getModelDir(context, targetModelName)
            if (targetDir.exists() && targetDir.isDirectory) {
                return targetDir
            }
        }

        val modelsRoot = File(context.filesDir, "models")
        if (!modelsRoot.exists()) return null

        return modelsRoot.listFiles()
            ?.filter { it.isDirectory }
            ?.firstOrNull { dir ->
                val files = dir.walkTopDown().toList()
                val hasTokens = files.any { it.name.contains("tokens", ignoreCase = true) && (it.name.endsWith(".txt") || it.name == "tokens") }
                val hasOnnx = files.any { it.name.endsWith(".onnx") }
                hasTokens && hasOnnx
            }
    }

    /**
     * Releases native SubtitleEngine (JNI/C++ OfflineRecognizer + ONNX session).
     * Safe to call multiple times — idempotent.
     */
    private fun releaseEngine() {
        runCatching {
            subtitleEngine?.release()
        }.onFailure { e ->
            Log.w(TAG, "Error releasing SubtitleEngine: ${e.message}")
        }
        subtitleEngine = null
    }

    override fun onCleared() {
        super.onCleared()
        generationJob?.cancel()
        releaseEngine()
        Log.d(TAG, "CaptionGenerationViewModel cleared — native resources freed.")
    }
}
