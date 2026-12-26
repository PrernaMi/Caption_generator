package com.prernamittal.captiongenerator.ai.translate

import android.content.Context
import android.net.Uri
import android.util.Log
import com.prernamittal.captiongenerator.ai.download.DefaultModelDownloader
import com.prernamittal.captiongenerator.ai.download.ModelDownloadState
import com.prernamittal.captiongenerator.ai.engine.SubtitleEngine
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.media.audio.AudioExtractor
import kotlinx.coroutines.CancellationException
import java.io.IOException

/**
 * Translates a project's captions to English on the phone. The multilingual Whisper pack listens
 * to the audio again and writes what is said in English; those words are then placed on the
 * existing captions by time, so caption timings and the original text stay as they are.
 */
class CaptionTranslator(
    private val context: Context,
    private val audioExtractor: AudioExtractor
) {
    private val downloader = DefaultModelDownloader(context)

    fun isLanguagePackReady(): Boolean = downloader.isModelDownloaded(LANGUAGE_PACK)

    /** @param onProgress fraction downloaded, 0 to 1 */
    suspend fun downloadLanguagePack(onProgress: (Float) -> Unit): Result<Unit> =
        downloader.downloadLanguageModel(LANGUAGE_PACK) { state ->
            if (state is ModelDownloadState.Downloading) {
                // Files come one after another; the last and largest one carries most of the bar
                val step = (state.currentStep - 1).coerceAtLeast(0)
                val steps = state.totalSteps.coerceAtLeast(1)
                onProgress(((step + state.progress) / steps).coerceIn(0f, 1f))
            }
        }.map { }

    suspend fun translate(project: VideoProject, onProgress: (Float) -> Unit): Result<List<CaptionSegment>> {
        if (project.segments.isEmpty()) return Result.failure(IOException("There are no captions to translate."))
        var engine: SubtitleEngine? = null
        var wav: java.io.File? = null
        return try {
            onProgress(0.02f)
            // The words being captioned come from the voice-over when the project has one
            val source = project.audio.voiceOver?.uri ?: project.sourceVideoUri
            wav = audioExtractor.extractAudioToWav(Uri.parse(source)).getOrThrow()
            onProgress(0.12f)

            engine = SubtitleEngine(
                modelDir = downloader.getModelDirectory(LANGUAGE_PACK),
                languageCode = whisperLanguage(project.selectedLanguageCode),
                numThreads = 2,
                whisperTask = SubtitleEngine.WHISPER_TRANSLATE
            )
            val result = engine.generateCaptions(wav.absolutePath) { onProgress(0.12f + it * 0.85f) }
            val translated = TranslationAligner.assign(project.segments, result.words)
            if (translated.none { !it.translation.isNullOrBlank() }) {
                throw IOException("No speech could be translated in this video.")
            }
            onProgress(1f)
            Result.success(translated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: Throwable) {
            // The cause names model files, so it only goes to the log
            Log.e(TAG, "Translation failed", e)
            Result.failure(IOException("Could not translate the captions. Please try again.", e))
        } finally {
            runCatching { engine?.release() }
            runCatching { wav?.delete() }
        }
    }

    /** The spoken language for Whisper, or null to let it detect the language itself. */
    private fun whisperLanguage(code: String): String? = when (val language = code.trim().lowercase()) {
        "hinglish", "hi-en" -> "hi"
        in SubtitleEngine.SUPPORTED_WHISPER_LANGUAGES -> language
        else -> null
    }

    companion object {
        private const val TAG = "CaptionTranslator"

        /** Any language without a pack of its own is served by the multilingual Whisper pack. */
        const val LANGUAGE_PACK = "multilingual"
        const val LANGUAGE_PACK_SIZE = "358 MB"
    }
}
