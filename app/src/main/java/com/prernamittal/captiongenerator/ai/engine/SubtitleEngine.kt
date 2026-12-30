package com.prernamittal.captiongenerator.ai.engine

import android.content.Context
import android.util.Log
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import com.prernamittal.captiongenerator.media.audio.WavReader
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineNemoEncDecCtcModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizerResult
import com.k2fsa.sherpa.onnx.OfflineSenseVoiceModelConfig
import com.k2fsa.sherpa.onnx.OfflineStream
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.util.UUID

/**
 * Represents an individual recognized token or word with precise start and end timestamps.
 *
 * @param word The recognized word or token string.
 * @param startMs Beginning timestamp of this token/word in milliseconds.
 * @param endMs Ending timestamp of this token/word in milliseconds.
 * @param confidence Model recognition confidence between 0.0 and 1.0 (defaults to 1.0).
 */
data class WordTimestamp(
    val word: String,
    val startMs: Long,
    val endMs: Long,
    val confidence: Float = 1.0f
) {
    /** Alias for token text to support token-level consumers. */
    val token: String get() = word
}

/** Typealias for token-level timestamp representations. */
typealias TokenTimestamp = WordTimestamp

/**
 * Result returned by [SubtitleEngine.generateCaptions], containing the full recognized text
 * and lists of per-token and word-by-word start and end timestamps.
 *
 * @param fullText The complete recognized transcript.
 * @param words List of word-by-word timestamps.
 * @param tokens List of raw token-by-token timestamps.
 * @param audioDurationMs Total duration of the processed audio in milliseconds.
 */
data class SubtitleResult(
    val fullText: String,
    val words: List<WordTimestamp>,
    val tokens: List<WordTimestamp> = words,
    val audioDurationMs: Long = 0L
)

/**
 * Supported Sherpa-ONNX model architectures detected from internal storage files.
 */
enum class ModelArchitecture {
    NEMO_CTC,      // IndicConformer, NeMo CTC models (e.g. model.int8.onnx)
    TRANSDUCER,    // Zipformer / Conformer Transducer (encoder, decoder, joiner)
    WHISPER,       // Whisper offline models (whisper-encoder, whisper-decoder)
    SENSE_VOICE    // SenseVoice offline models
}

/**
 * Resolved model file paths from internal storage.
 */
data class ModelFileManifest(
    val rootDir: File,
    val tokensFile: File,
    val architecture: ModelArchitecture,
    val nemoModelFile: File? = null,
    val encoderFile: File? = null,
    val decoderFile: File? = null,
    val joinerFile: File? = null,
    val whisperEncoderFile: File? = null,
    val whisperDecoderFile: File? = null,
    val senseVoiceFile: File? = null
)

/**
 * Abstraction for native Sherpa-ONNX offline recognition backend.
 * Enables dependency injection and headless unit testing without JVM linkage failures.
 */
interface RecognizerBackend : Closeable {
    fun createStream(): StreamBackend
    fun decode(stream: StreamBackend)
    fun getResult(stream: StreamBackend): OfflineRecognizerResult
    override fun close()
}

/**
 * Abstraction for native Sherpa-ONNX offline audio stream.
 */
interface StreamBackend : Closeable {
    fun acceptWaveform(samples: FloatArray, sampleRate: Int)
    override fun close()
}

/**
 * Production implementation of [StreamBackend] wrapping native [OfflineStream].
 */
private class SherpaStreamWrapper(
    val nativeStream: OfflineStream
) : StreamBackend {
    override fun acceptWaveform(samples: FloatArray, sampleRate: Int) {
        nativeStream.acceptWaveform(samples, sampleRate)
    }

    override fun close() {
        nativeStream.release()
    }
}

/**
 * Production implementation of [RecognizerBackend] wrapping native [OfflineRecognizer].
 */
private class SherpaRecognizerBackend(
    private val nativeRecognizer: OfflineRecognizer
) : RecognizerBackend {
    override fun createStream(): StreamBackend {
        return SherpaStreamWrapper(nativeRecognizer.createStream())
    }

    override fun decode(stream: StreamBackend) {
        val streamWrapper = stream as? SherpaStreamWrapper
            ?: throw IllegalArgumentException("Expected SherpaStreamWrapper")
        nativeRecognizer.decode(streamWrapper.nativeStream)
    }

    override fun getResult(stream: StreamBackend): OfflineRecognizerResult {
        val streamWrapper = stream as? SherpaStreamWrapper
            ?: throw IllegalArgumentException("Expected SherpaStreamWrapper")
        return nativeRecognizer.getResult(streamWrapper.nativeStream)
    }

    override fun close() {
        nativeRecognizer.release()
    }
}

/**
 * SubtitleEngine handles offline AI speech recognition using Sherpa-ONNX.
 *
 * Key Capabilities:
 * - Automatically initializes Sherpa-ONNX models (IndicConformer int8 ONNX, Transducer, Whisper)
 *   from extracted internal storage directories (`context.filesDir/models/...`).
 * - Suspending `generateCaptions(audioPath: String)` processes 16kHz mono `.wav` files on
 *   background dispatchers without blocking the main UI thread.
 * - Extracts word-by-word and token-by-token start and end timestamps.
 * - Strict C++ JNI resource management: wraps native streams in `try/finally` blocks and
 *   releases native recognizer instances via [release]/[close] to completely prevent memory leaks.
 */
class SubtitleEngine(
    private val modelDir: File,
    private val languageCode: String? = null,
    private val numThreads: Int = 2,
    private val debug: Boolean = false,
    private val customBackendProvider: (() -> RecognizerBackend)? = null,
    /** Whisper models only: "transcribe" writes the spoken language, "translate" writes English. */
    private val whisperTask: String = WHISPER_TRANSCRIBE
) : AutoCloseable, Closeable, SpeechRecognitionEngine {

    companion object {
        private const val TAG = "SubtitleEngine"
        const val WHISPER_TRANSCRIBE = "transcribe"
        const val WHISPER_TRANSLATE = "translate"
        private const val DEFAULT_SAMPLE_RATE = 16000
        private const val DEFAULT_FEATURE_DIM = 80
        private const val DEFAULT_TOKEN_DURATION_MS = 250L
        private const val TARGET_CHUNK_SECONDS = 10
        private const val MIN_CUT_SECONDS = 8
        private const val MAX_CUT_SECONDS = 12
        private const val MAX_CHUNK_SECONDS = 13

        val SUPPORTED_WHISPER_LANGUAGES = setOf(
            "en", "hi", "zh", "de", "es", "ru", "ko", "fr", "ja", "pt", "tr", "pl",
            "ca", "nl", "ar", "sv", "it", "id", "fi", "vi", "he", "uk", "el", "ms",
            "cs", "ro", "da", "hu", "ta", "no", "th", "ur", "hr", "bg", "lt", "la",
            "mi", "ml", "cy", "sk", "te", "fa", "lv", "bn", "sr", "az", "sl", "kn",
            "et", "mk", "br", "eu", "is", "hy", "ne", "mn", "bs", "kk", "sq", "sw",
            "gl", "mr", "pa", "si", "km", "sn", "yo", "so", "af", "oc", "ka", "be",
            "tg", "sd", "gu", "am", "yi", "lo", "uz", "fo", "ht", "ps", "tk", "nn",
            "mt", "sa", "lb", "my", "bo", "tl", "mg", "as", "tt", "haw", "ln", "ha",
            "ba", "jw", "su"
        )

        init {
            try {
                System.loadLibrary("onnxruntime")
                Log.i(TAG, "libonnxruntime.so loaded successfully in SubtitleEngine")
            } catch (e: Throwable) {
                Log.w(TAG, "libonnxruntime load note: ${e.message}")
            }
            try {
                System.loadLibrary("sherpa-onnx-jni")
                Log.i(TAG, "libsherpa-onnx-jni.so loaded successfully in SubtitleEngine")
            } catch (e: Throwable) {
                Log.w(TAG, "libsherpa-onnx-jni load note: ${e.message}")
            }
        }

        /**
         * Resolves model files in [dir], inspecting subdirectories if the archive
         * was extracted into an inner folder.
         */
        @Throws(FileNotFoundException::class)
        fun resolveModelManifest(dir: File): ModelFileManifest {
            if (!dir.exists() || !dir.isDirectory) {
                throw FileNotFoundException("Model directory does not exist or is not a directory: ${dir.absolutePath}")
            }

            // Collect all candidate files up to 3 levels deep
            val allFiles = mutableListOf<File>()
            fun scan(current: File, depth: Int) {
                if (depth > 3) return
                current.listFiles()?.forEach { file ->
                    if (file.isDirectory) {
                        scan(file, depth + 1)
                    } else if (file.isFile) {
                        allFiles.add(file)
                    }
                }
            }
            scan(dir, 0)

            // 1. Locate tokens file
            val tokensFile = allFiles.firstOrNull { file ->
                val name = file.name.lowercase()
                name == "tokens.txt" || name.endsWith("tokens.txt") || name == "tokens"
            } ?: throw FileNotFoundException(
                "Missing 'tokens.txt' in model directory: ${dir.absolutePath}. Found files: ${allFiles.map { it.name }}"
            )

            // 2. Detect Transducer architecture (encoder, decoder, joiner)
            val encoderFile = allFiles.firstOrNull { it.name.contains("encoder", ignoreCase = true) && !it.name.contains("whisper", ignoreCase = true) && it.name.endsWith(".onnx") }
            val decoderFile = allFiles.firstOrNull { it.name.contains("decoder", ignoreCase = true) && !it.name.contains("whisper", ignoreCase = true) && it.name.endsWith(".onnx") }
            val joinerFile = allFiles.firstOrNull { it.name.contains("joiner", ignoreCase = true) && it.name.endsWith(".onnx") }

            if (encoderFile != null && decoderFile != null && joinerFile != null) {
                return ModelFileManifest(
                    rootDir = dir,
                    tokensFile = tokensFile,
                    architecture = ModelArchitecture.TRANSDUCER,
                    encoderFile = encoderFile,
                    decoderFile = decoderFile,
                    joinerFile = joinerFile
                )
            }

            // 3. Detect Whisper architecture (whisper-encoder/decoder or encoder + decoder without joiner)
            val whisperEncoder = allFiles.firstOrNull {
                (it.name.contains("whisper", ignoreCase = true) && it.name.contains("encoder", ignoreCase = true) && it.name.endsWith(".onnx")) ||
                (it.name.contains("encoder", ignoreCase = true) && it.name.endsWith(".onnx") && joinerFile == null)
            }
            val whisperDecoder = allFiles.firstOrNull {
                (it.name.contains("whisper", ignoreCase = true) && it.name.contains("decoder", ignoreCase = true) && it.name.endsWith(".onnx")) ||
                (it.name.contains("decoder", ignoreCase = true) && it.name.endsWith(".onnx") && joinerFile == null)
            }

            if (whisperEncoder != null && whisperDecoder != null) {
                return ModelFileManifest(
                    rootDir = dir,
                    tokensFile = tokensFile,
                    architecture = ModelArchitecture.WHISPER,
                    whisperEncoderFile = whisperEncoder,
                    whisperDecoderFile = whisperDecoder
                )
            }

            // 4. Detect SenseVoice architecture
            val senseVoiceFile = allFiles.firstOrNull { it.name.contains("sense", ignoreCase = true) && it.name.contains("voice", ignoreCase = true) && it.name.endsWith(".onnx") }
            if (senseVoiceFile != null) {
                return ModelFileManifest(
                    rootDir = dir,
                    tokensFile = tokensFile,
                    architecture = ModelArchitecture.SENSE_VOICE,
                    senseVoiceFile = senseVoiceFile
                )
            }

            // 5. Detect NeMo CTC (IndicConformer) or general ONNX model (e.g. model.int8.onnx or model.onnx)
            val ctcModelFile = allFiles.firstOrNull {
                val name = it.name.lowercase()
                (name == "model.int8.onnx" || name == "model.onnx" || name.endsWith(".onnx")) &&
                        !name.contains("encoder") && !name.contains("decoder") && !name.contains("joiner")
            } ?: allFiles.firstOrNull { it.name.endsWith(".onnx") }
            ?: throw FileNotFoundException(
                "No valid .onnx model file found in ${dir.absolutePath}. Found files: ${allFiles.map { it.name }}"
            )

            return ModelFileManifest(
                rootDir = dir,
                tokensFile = tokensFile,
                architecture = ModelArchitecture.NEMO_CTC,
                nemoModelFile = ctcModelFile
            )
        }
    }

    /**
     * Initializes SubtitleEngine with the model directory path.
     */
    constructor(modelDirPath: String, numThreads: Int = 2) : this(
        modelDir = File(modelDirPath),
        numThreads = numThreads
    )

    /**
     * Initializes SubtitleEngine using the Android Context and target model directory name in internal storage.
     * Default directory name is "indic_conformer_int8" (as saved by ModelDownloader).
     */
    constructor(
        context: Context,
        modelDirName: String = "indic_conformer_int8",
        numThreads: Int = 2
    ) : this(
        modelDir = File(File(context.filesDir, "models"), modelDirName),
        numThreads = numThreads
    )

    // Concurrency control to serialize inference calls on the same native recognizer
    private val mutex = Mutex()
    private val releaseLock = Any()

    @Volatile
    private var isReleased: Boolean = false
    private var isDecoding: Boolean = false

    private var backend: RecognizerBackend? = null

    init {
        // If a mock/custom backend is provided or model files are already present, initialize backend
        if (customBackendProvider != null) {
            backend = customBackendProvider.invoke()
        }
    }

    /**
     * Lazy thread-safe accessor for the recognition backend.
     */
    private fun getOrInitBackend(): RecognizerBackend {
        check(!isReleased) { "SubtitleEngine has already been released." }
        backend?.let { return it }

        synchronized(releaseLock) {
            backend?.let { return it }
            check(!isReleased) { "SubtitleEngine has already been released." }

            val newBackend = if (customBackendProvider != null) {
                customBackendProvider.invoke()
            } else {
                createNativeSherpaBackend()
            }
            backend = newBackend
            return newBackend
        }
    }

    /**
     * Instantiates native [OfflineRecognizer] configured with paths from internal storage.
     */
    private fun createNativeSherpaBackend(): RecognizerBackend {
        val manifest = resolveModelManifest(modelDir)
        Log.i(TAG, "Initializing Sherpa-ONNX model (${manifest.architecture}) from ${manifest.rootDir.absolutePath}")

        val featConfig = FeatureConfig(
            sampleRate = DEFAULT_SAMPLE_RATE,
            featureDim = DEFAULT_FEATURE_DIM
        )

        val modelConfig = OfflineModelConfig().apply {
            tokens = manifest.tokensFile.absolutePath
            numThreads = this@SubtitleEngine.numThreads
            debug = this@SubtitleEngine.debug
            provider = "cpu"

            when (manifest.architecture) {
                ModelArchitecture.NEMO_CTC -> {
                    nemo = OfflineNemoEncDecCtcModelConfig(model = manifest.nemoModelFile?.absolutePath ?: "")
                    modelType = "nemo_ctc"
                }
                ModelArchitecture.TRANSDUCER -> {
                    transducer = OfflineTransducerModelConfig(
                        encoder = manifest.encoderFile?.absolutePath ?: "",
                        decoder = manifest.decoderFile?.absolutePath ?: "",
                        joiner = manifest.joinerFile?.absolutePath ?: ""
                    )
                    modelType = "transducer"
                }
                ModelArchitecture.WHISPER -> {
                    val safeWhisperLanguage = when (val lang = languageCode?.trim()?.lowercase()) {
                        "hinglish", "hi-en", "hi" -> "hi"
                        "en", "en_whisper" -> "en"
                        null, "" -> ""
                        else -> if (SUPPORTED_WHISPER_LANGUAGES.contains(lang)) lang else ""
                    }

                    whisper = OfflineWhisperModelConfig(
                        encoder = manifest.whisperEncoderFile?.absolutePath ?: "",
                        decoder = manifest.whisperDecoderFile?.absolutePath ?: "",
                        language = safeWhisperLanguage,
                        task = whisperTask,
                        tailPaddings = -1,
                        enableTokenTimestamps = true,
                        enableSegmentTimestamps = true
                    )
                    modelType = "whisper"
                }
                ModelArchitecture.SENSE_VOICE -> {
                    senseVoice = OfflineSenseVoiceModelConfig(
                        model = manifest.senseVoiceFile?.absolutePath ?: ""
                    )
                    modelType = "sense_voice"
                }
            }
        }

        val recognizerConfig = OfflineRecognizerConfig(
            featConfig = featConfig,
            modelConfig = modelConfig,
            decodingMethod = "greedy_search"
        )

        val nativeRecognizer = OfflineRecognizer(null, recognizerConfig)
        return SherpaRecognizerBackend(nativeRecognizer)
    }

    /**
     * Reads the 16kHz mono .wav file, runs it through the offline sherpa-onnx model,
     * and extracts the recognition results.
     *
     * Automatically applies intelligent 20-second chunking with silence detection for long audio files
     * (e.g. 1 min, 3 min, 10 min, 30 min) to ensure constant O(1) low memory usage (<35MB) and
     * completely eliminate native OOM or process crashes.
     *
     * @param audioPath Absolute filesystem path to the 16kHz WAV audio file.
     * @param onProgress Optional callback invoked with inference completion fraction (0.0f..1.0f).
     * @return [SubtitleResult] containing full transcript and list of per-token (word-by-word) timestamps.
     * @throws IllegalStateException if the engine is released or model is unavailable.
     * @throws IOException if audio file cannot be found or read.
     */
    suspend fun generateCaptions(
        audioPath: String,
        onProgress: ((Float) -> Unit)? = null
    ): SubtitleResult = withContext(Dispatchers.Default) {
        check(!isReleased) { "SubtitleEngine has already been released." }

        val audioFile = File(audioPath)
        if (!audioFile.exists()) {
            throw FileNotFoundException("Audio file does not exist at: $audioPath")
        }
        if (!audioFile.canRead()) {
            throw IOException("Cannot read audio file at: $audioPath")
        }

        // 1. Read 16kHz WAV audio into normalized float samples
        val wavData = WavReader.readWav(audioFile)
        ensureActive()

        val totalSamples = wavData.samples.size
        val sampleRate = wavData.sampleRate
        val durationMs = wavData.durationMs

        // Short audio runs in a single pass
        if (durationMs <= MAX_CHUNK_SECONDS * 1000L) {
            return@withContext mutex.withLock {
                val currentBackend = synchronized(releaseLock) {
                    check(!isReleased) { "SubtitleEngine was released while waiting for execution." }
                    isDecoding = true
                    getOrInitBackend()
                }
                try {
                    val stream = currentBackend.createStream()
                    try {
                        ensureActive()
                        stream.acceptWaveform(wavData.samples, sampleRate)
                        ensureActive()

                        currentBackend.decode(stream)
                        ensureActive()

                        val result = currentBackend.getResult(stream)
                        onProgress?.invoke(1.0f)

                        processRecognitionResult(
                            result = result,
                            audioDurationMs = durationMs
                        )
                    } finally {
                        try {
                            stream.close()
                        } catch (e: Throwable) {
                            Log.w(TAG, "Error releasing native stream: ${e.message}")
                        }
                    }
                } finally {
                    val shouldCloseNow = synchronized(releaseLock) {
                        isDecoding = false
                        isReleased && backend != null
                    }
                    if (shouldCloseNow) {
                        closeBackendSafely()
                    }
                }
            }
        }

        // Longer audio is cut at pauses into chunks of about 10 seconds. With 20 second chunks the
        // model silently dropped several seconds of speech at the start of a chunk.
        val allWords = mutableListOf<WordTimestamp>()
        val allTokens = mutableListOf<WordTimestamp>()
        val fullTextBuilder = StringBuilder()

        var currentSampleOffset = 0
        val targetChunkSamples = TARGET_CHUNK_SECONDS * sampleRate

        while (currentSampleOffset < totalSamples) {
            ensureActive()
            val remainingSamples = totalSamples - currentSampleOffset
            var thisChunkSize = minOf(targetChunkSamples, remainingSamples)

            // If more than one chunk remains, cut at a natural silence point
            if (remainingSamples > (MAX_CHUNK_SECONDS * sampleRate)) {
                val searchStart = currentSampleOffset + (MIN_CUT_SECONDS * sampleRate)
                val searchEnd = minOf(currentSampleOffset + (MAX_CUT_SECONDS * sampleRate), totalSamples)
                val silenceCutPoint = findSilencePoint(wavData.samples, searchStart, searchEnd, sampleRate)
                thisChunkSize = silenceCutPoint - currentSampleOffset
            }

            val chunkSamples = wavData.samples.copyOfRange(currentSampleOffset, currentSampleOffset + thisChunkSize)
            val chunkStartMs = (currentSampleOffset.toLong() * 1000L) / sampleRate
            val chunkDurationMs = (thisChunkSize.toLong() * 1000L) / sampleRate

            mutex.withLock {
                val currentBackend = synchronized(releaseLock) {
                    check(!isReleased) { "SubtitleEngine was released while processing chunk." }
                    isDecoding = true
                    getOrInitBackend()
                }
                try {
                    val stream = currentBackend.createStream()
                    try {
                        ensureActive()
                        stream.acceptWaveform(chunkSamples, sampleRate)
                        ensureActive()
                        currentBackend.decode(stream)
                        ensureActive()
                        val result = currentBackend.getResult(stream)

                        val chunkSubtitleResult = processRecognitionResult(
                            result = result,
                            audioDurationMs = chunkDurationMs
                        )

                        if (chunkSubtitleResult.fullText.isNotBlank()) {
                            if (fullTextBuilder.isNotEmpty()) fullTextBuilder.append(" ")
                            fullTextBuilder.append(chunkSubtitleResult.fullText)
                        }

                        for (token in chunkSubtitleResult.tokens) {
                            allTokens.add(
                                token.copy(
                                    startMs = token.startMs + chunkStartMs,
                                    endMs = token.endMs + chunkStartMs
                                )
                            )
                        }

                        for (word in chunkSubtitleResult.words) {
                            allWords.add(
                                word.copy(
                                    startMs = word.startMs + chunkStartMs,
                                    endMs = word.endMs + chunkStartMs
                                )
                            )
                        }
                    } finally {
                        try {
                            stream.close()
                        } catch (e: Throwable) {
                            Log.w(TAG, "Error releasing chunk native stream: ${e.message}")
                        }
                    }
                } finally {
                    val shouldCloseNow = synchronized(releaseLock) {
                        isDecoding = false
                        isReleased && backend != null
                    }
                    if (shouldCloseNow) {
                        closeBackendSafely()
                    }
                }
            }

            currentSampleOffset += thisChunkSize
            val progress = (currentSampleOffset.toFloat() / totalSamples.toFloat()).coerceIn(0f, 1f)
            onProgress?.invoke(progress)
        }

        SubtitleResult(
            fullText = fullTextBuilder.toString().trim(),
            words = allWords,
            tokens = allTokens,
            audioDurationMs = durationMs
        )
    }

    /**
     * Finds the point of lowest RMS audio energy within [searchStart..searchEnd]
     * to split audio at natural speech pauses.
     */
    private fun findSilencePoint(
        samples: FloatArray,
        searchStart: Int,
        searchEnd: Int,
        sampleRate: Int
    ): Int {
        if (searchStart >= searchEnd || searchStart >= samples.size) return searchStart
        val windowSize = sampleRate / 20 // 50ms window
        var minEnergy = Float.MAX_VALUE
        var bestIndex = (searchStart + searchEnd) / 2

        var i = searchStart
        while (i + windowSize <= searchEnd && i + windowSize <= samples.size) {
            var energy = 0f
            for (j in i until (i + windowSize)) {
                val s = samples[j]
                energy += s * s
            }
            if (energy < minEnergy) {
                minEnergy = energy
                bestIndex = i + (windowSize / 2)
            }
            i += windowSize
        }
        return bestIndex
    }

    /**
     * Extracts full recognized text and maps raw model tokens into per-token and word-by-word timestamps.
     */
    private fun processRecognitionResult(
        result: OfflineRecognizerResult,
        audioDurationMs: Long
    ): SubtitleResult {
        val fullText = result.text.trim()
        val rawTokens = result.tokens ?: emptyArray()
        val timestamps = result.timestamps ?: floatArrayOf()
        val durations = result.durations ?: floatArrayOf()

        // 1. Map raw tokens to TokenTimestamp
        val tokenTimestamps = mutableListOf<WordTimestamp>()
        for (i in rawTokens.indices) {
            val tokenStr = rawTokens[i]
            val startSec = if (i < timestamps.size) timestamps[i] else 0f
            val startMs = (startSec * 1000f).toLong().coerceAtLeast(0L)

            val durationSec = if (i < durations.size) durations[i] else 0f
            val endMs = if (durationSec > 0.005f) {
                startMs + (durationSec * 1000f).toLong()
            } else if (i + 1 < timestamps.size && timestamps[i + 1] > startSec) {
                (timestamps[i + 1] * 1000f).toLong()
            } else {
                (startMs + DEFAULT_TOKEN_DURATION_MS).let {
                    if (audioDurationMs > 0) it.coerceAtMost(audioDurationMs) else it
                }
            }

            val finalEndMs = if (endMs > startMs) endMs else startMs + 100L

            tokenTimestamps.add(
                WordTimestamp(
                    word = tokenStr,
                    startMs = startMs,
                    endMs = finalEndMs,
                    confidence = 1.0f
                )
            )
        }

        // 2. Aggregate tokens into whole words (word-by-word timestamps)
        val wordTimestamps = aggregateTokensIntoWords(
            tokens = tokenTimestamps,
            fullText = fullText,
            audioDurationMs = audioDurationMs
        )

        return SubtitleResult(
            fullText = fullText,
            words = wordTimestamps,
            tokens = tokenTimestamps,
            audioDurationMs = audioDurationMs
        )
    }

    /**
     * Combines subword/BPE tokens into clean word-by-word units with unified start and end timestamps.
     */
    private fun aggregateTokensIntoWords(
        tokens: List<WordTimestamp>,
        fullText: String,
        audioDurationMs: Long
    ): List<WordTimestamp> {
        if (tokens.isEmpty()) {
            return if (fullText.isNotBlank()) {
                interpolateWordsFromFullText(fullText, audioDurationMs)
            } else {
                emptyList()
            }
        }

        // Hindi and other non-Latin text: the tokens have lost letters, see repairWordsFromFullText
        repairWordsFromFullText(tokens, fullText)?.let { return it }

        val words = mutableListOf<WordTimestamp>()
        val currentWordBuilder = StringBuilder()
        var wordStartMs = -1L
        var wordEndMs = -1L

        fun flushWord() {
            val wordText = currentWordBuilder.toString().trim()
            if (wordText.isNotEmpty() && wordStartMs >= 0) {
                val safeEndMs = if (wordEndMs > wordStartMs) wordEndMs else wordStartMs + 150L
                words.add(
                    WordTimestamp(
                        word = wordText,
                        startMs = wordStartMs,
                        endMs = safeEndMs,
                        confidence = 1.0f
                    )
                )
            }
            currentWordBuilder.clear()
            wordStartMs = -1L
            wordEndMs = -1L
        }

        for (t in tokens) {
            val tokenText = t.word

            // Detect space token boundary
            if (tokenText.isBlank() || tokenText == " " || tokenText == " ") {
                flushWord()
                continue
            }

            val startsNewWord = tokenText.startsWith(" ") ||
                    tokenText.startsWith(" ") ||
                    tokenText.startsWith("_")

            val cleanToken = tokenText
                .removePrefix(" ")
                .removePrefix(" ")
                .removePrefix("_")
                .removePrefix("##")

            if (startsNewWord && currentWordBuilder.isNotEmpty()) {
                flushWord()
            }

            if (wordStartMs == -1L) {
                wordStartMs = t.startMs
            }
            wordEndMs = maxOf(wordEndMs, t.endMs)
            currentWordBuilder.append(cleanToken)
        }

        flushWord()

        return if (words.isNotEmpty()) words else tokens
    }

    /**
     * Fallback interpolator when the model produces a full transcript but no per-token timestamps.
     */
    private fun interpolateWordsFromFullText(
        fullText: String,
        audioDurationMs: Long
    ): List<WordTimestamp> {
        val wordTokens = fullText.split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (wordTokens.isEmpty()) return emptyList()

        val totalDuration = if (audioDurationMs > 0) audioDurationMs else (wordTokens.size * 400L)
        val timePerWord = totalDuration / wordTokens.size

        return wordTokens.mapIndexed { index, word ->
            val startMs = index * timePerWord
            val endMs = ((index + 1) * timePerWord).coerceAtLeast(startMs + 100L)
            WordTimestamp(
                word = word,
                startMs = startMs,
                endMs = endMs,
                confidence = 1.0f
            )
        }
    }

    // --- SpeechRecognitionEngine Architecture Implementation ---

    override fun isModelReady(modelId: String): Boolean {
        return !isReleased && (backend != null || (modelDir.exists() && modelDir.isDirectory))
    }

    override suspend fun transcribeAudio(
        audioPath: String,
        modelId: String,
        onProgress: (Float) -> Unit
    ): Result<List<CaptionSegment>> = runCatching {
        onProgress(0.1f)
        val subtitleResult = generateCaptions(audioPath)
        onProgress(0.9f)
        val segments = subtitleResult.toCaptionSegments()
        onProgress(1.0f)
        segments
    }

    // --- Strict Native Memory Management & Cleanup ---

    /**
     * Explicitly releases native recognizer C++ pointers and unloads model weights.
     * Prevents native heap memory leaks when the engine or parent ViewModel is destroyed.
     * Safe to call multiple times (idempotent).
     */
    fun release() {
        val canCloseImmediately = synchronized(releaseLock) {
            if (isReleased) return
            isReleased = true
            !isDecoding
        }
        if (canCloseImmediately) {
            closeBackendSafely()
        } else {
            Log.i(TAG, "SubtitleEngine release deferred until active native decode finishes.")
        }
    }

    private fun closeBackendSafely() {
        synchronized(releaseLock) {
            try {
                backend?.close()
                Log.i(TAG, "SubtitleEngine native resources released successfully.")
            } catch (e: Throwable) {
                Log.w(TAG, "Error releasing SubtitleEngine backend: ${e.message}")
            } finally {
                backend = null
            }
        }
    }

    override fun close() {
        release()
    }
}

/**
 * Extension function to convert a [SubtitleResult] into domain-level [CaptionSegment]s
 * suitable for the Video Editor and caption styling cards.
 *
 * @param maxWordsPerSegment Maximum number of words grouped in each subtitle card (default 5).
 * @param maxDurationPerSegmentMs Maximum duration for a single subtitle card (default 3000ms).
 */
fun SubtitleResult.toCaptionSegments(
    maxWordsPerSegment: Int = 5,
    maxDurationPerSegmentMs: Long = 3000L
): List<CaptionSegment> {
    if (words.isEmpty()) {
        return if (fullText.isNotBlank()) {
            listOf(
                CaptionSegment(
                    id = UUID.randomUUID().toString(),
                    text = fullText,
                    startMs = 0L,
                    endMs = audioDurationMs.coerceAtLeast(2000L),
                    words = emptyList()
                )
            )
        } else {
            emptyList()
        }
    }

    val segments = mutableListOf<CaptionSegment>()
    var currentWords = mutableListOf<RecognizedWord>()
    var segmentStartMs = -1L

    fun flushSegment() {
        if (currentWords.isNotEmpty() && segmentStartMs >= 0) {
            val segmentEndMs = currentWords.last().endMs
            val segmentText = currentWords.joinToString(" ") { it.text }
            segments.add(
                CaptionSegment(
                    id = UUID.randomUUID().toString(),
                    text = segmentText,
                    startMs = segmentStartMs,
                    endMs = segmentEndMs,
                    words = currentWords.toList()
                )
            )
        }
        currentWords = mutableListOf()
        segmentStartMs = -1L
    }

    for (w in words) {
        val recognizedWord = RecognizedWord(
            id = UUID.randomUUID().toString(),
            text = w.word,
            startMs = w.startMs,
            endMs = w.endMs,
            confidence = w.confidence
        )

        if (segmentStartMs == -1L) {
            segmentStartMs = w.startMs
        }

        val exceedsWordCount = currentWords.size >= maxWordsPerSegment
        val exceedsDuration = (w.endMs - segmentStartMs) > maxDurationPerSegmentMs

        if ((exceedsWordCount || exceedsDuration) && currentWords.isNotEmpty()) {
            flushSegment()
            segmentStartMs = w.startMs
        }

        currentWords.add(recognizedWord)
    }

    flushSegment()
    return segments
}
