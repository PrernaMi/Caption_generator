package com.example.offlinecaption.ai.manager

import android.content.Context
import android.util.Log
import com.example.offlinecaption.ai.engine.ModelArchitecture
import com.example.offlinecaption.ai.engine.SubtitleEngine
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineNemoEncDecCtcModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineSenseVoiceModelConfig
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream

/**
 * Metadata descriptor for an AI model that can be downloaded on-demand.
 */
data class AIModelInfo(
    val id: String,
    val name: String,
    val category: String,
    val sizeBytes: Long,
    val sizeDisplay: String,
    val downloadUrl: String,
    val description: String,
    val supportedLanguageCodes: List<String>
)

/**
 * ModelManager: Singleton manager handling on-demand AI speech recognition model
 * downloading, state checking, extraction into private internal storage, and
 * dynamic Sherpa-ONNX configuration building.
 *
 * Models:
 * 1. AI4Bharat IndicConformer (int8) - 22 Indian Languages (~190 MB)
 * 2. Oriserve Whisper (Hinglish Fine-Tuned) - Hindi + English Mix (~75 MB)
 * 3. OpenAI Whisper Tiny (Multilingual int8) - English & 13 Global Languages (~75 MB)
 */
object ModelManager {

    private const val TAG = "ModelManager"

    // Model IDs
    const val MODEL_INDIC_CONFORMER = "indic_conformer_int8"
    const val MODEL_HINGLISH_WHISPER = "oriserve_whisper_hinglish"
    const val MODEL_WHISPER_GLOBAL = "whisper_multilingual_int8"

    const val HF_INDIC_REPO = "https://huggingface.co/parismitaglobalsolutions/indicconformer-sherpa-onnx/resolve/main"
    const val URL_INDIC_TOKENS = "$HF_INDIC_REPO/tokens.txt"
    const val URL_INDIC_CONFORMER_HINDI = "$HF_INDIC_REPO/hi/model.int8.onnx"
    const val URL_HINGLISH_WHISPER =
        "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-whisper-tiny.en.zip"
    const val URL_WHISPER_GLOBAL =
        "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-whisper-tiny.zip"

    val INDIC_LANGUAGES = listOf(
        "hi", "mr", "bn", "ta", "te", "gu", "kn", "ml", "pa", "or",
        "as", "ur", "sa", "ne", "sd", "kok", "mai", "doi", "brx", "sat",
        "ks", "mni"
    )

    val GLOBAL_LANGUAGES = listOf(
        "en", "es", "fr", "de", "ja", "zh", "pt", "it", "ru", "ko",
        "ar", "nl", "tr", "vi"
    )

    val MODELS: List<AIModelInfo> = listOf(
        AIModelInfo(
            id = MODEL_INDIC_CONFORMER,
            name = "AI4Bharat IndicConformer (int8)",
            category = "Indian",
            sizeBytes = 197_595_593L,
            sizeDisplay = "190 MB",
            downloadUrl = URL_INDIC_CONFORMER_HINDI,
            description = "Supports 22 Indian languages: Hindi, Marathi, Bengali, Tamil, Telugu, Gujarati, Punjabi, etc.",
            supportedLanguageCodes = INDIC_LANGUAGES
        ),
        AIModelInfo(
            id = MODEL_HINGLISH_WHISPER,
            name = "Oriserve Whisper (Hinglish)",
            category = "Hinglish",
            sizeBytes = 75_000_000L,
            sizeDisplay = "75 MB",
            downloadUrl = URL_HINGLISH_WHISPER,
            description = "Fine-tuned for natural conversational Hindi + English mix, ideal for reels and creators.",
            supportedLanguageCodes = listOf("hinglish", "hi-en")
        ),
        AIModelInfo(
            id = MODEL_WHISPER_GLOBAL,
            name = "OpenAI Whisper Multilingual (int8)",
            category = "Global",
            sizeBytes = 75_000_000L,
            sizeDisplay = "75 MB",
            downloadUrl = URL_WHISPER_GLOBAL,
            description = "High accuracy for English & 13 global languages (Spanish, French, German, Japanese, Chinese, etc.).",
            supportedLanguageCodes = GLOBAL_LANGUAGES
        )
    )

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Resolves which AI model should be used for a given language code.
     */
    fun getModelForLanguage(languageCode: String): AIModelInfo {
        return getDetailedModelInfo(languageCode)
    }

    /**
     * Returns tailored AIModelInfo with exact language name and exact Hugging Face download size.
     */
    fun getDetailedModelInfo(languageCode: String): AIModelInfo {
        val normalized = languageCode.trim().lowercase()
        return when {
            normalized == "hinglish" || normalized == "hi-en" -> {
                AIModelInfo(
                    id = "hi-hinglish-swift",
                    name = "Oriserve Whisper (Hinglish)",
                    category = "Hinglish",
                    sizeBytes = 451_151_475L,
                    sizeDisplay = "430 MB",
                    downloadUrl = "$HF_INDIC_REPO/hi-hinglish-swift/encoder.int8.onnx",
                    description = "Fine-tuned for natural conversational Hindi + English mix.",
                    supportedLanguageCodes = listOf("hinglish", "hi-en")
                )
            }
            normalized == "en" -> {
                AIModelInfo(
                    id = "en",
                    name = "English NeMo Fast-Conformer",
                    category = "Global",
                    sizeBytes = 174_621_490L,
                    sizeDisplay = "166.5 MB",
                    downloadUrl = "$HF_INDIC_REPO/en/model.int8.onnx",
                    description = "High accuracy CTC model for English speech recognition.",
                    supportedLanguageCodes = listOf("en")
                )
            }
            INDIC_LANGUAGES.contains(normalized) -> {
                val displayName = when (normalized) {
                    "hi" -> "Hindi"
                    "mr" -> "Marathi"
                    "bn" -> "Bengali"
                    "ta" -> "Tamil"
                    "te" -> "Telugu"
                    "gu" -> "Gujarati"
                    "kn" -> "Kannada"
                    "ml" -> "Malayalam"
                    "pa" -> "Punjabi"
                    "or" -> "Odia"
                    "as" -> "Assamese"
                    "ur" -> "Urdu"
                    "sa" -> "Sanskrit"
                    "ne" -> "Nepali"
                    "sd" -> "Sindhi"
                    "kok" -> "Konkani"
                    "mai" -> "Maithili"
                    "doi" -> "Dogri"
                    "brx" -> "Bodo"
                    "sat" -> "Santali"
                    "ks" -> "Kashmiri"
                    "mni" -> "Manipuri"
                    else -> normalized.replaceFirstChar { it.uppercase() }
                }
                AIModelInfo(
                    id = normalized,
                    name = "$displayName IndicConformer (int8)",
                    category = "Indian",
                    sizeBytes = 197_595_593L,
                    sizeDisplay = "188.4 MB",
                    downloadUrl = "$HF_INDIC_REPO/$normalized/model.int8.onnx",
                    description = "AI4Bharat 100% offline int8 speech-to-text model for $displayName.",
                    supportedLanguageCodes = listOf(normalized)
                )
            }
            else -> {
                val displayName = normalized.replaceFirstChar { it.uppercase() }
                AIModelInfo(
                    id = "whisper-multilingual-swift",
                    name = "OpenAI Whisper ($displayName)",
                    category = "Global",
                    sizeBytes = 375_775_317L,
                    sizeDisplay = "358 MB",
                    downloadUrl = "$HF_INDIC_REPO/whisper-multilingual-swift/encoder.int8.onnx",
                    description = "Multilingual Whisper model covering global languages ($displayName).",
                    supportedLanguageCodes = listOf(normalized)
                )
            }
        }
    }

    /**
     * Returns the private internal storage directory for the given [modelNameOrLang].
     * Path: context.filesDir/models/{modelNameOrLang}
     */
    fun getModelDir(context: Context, modelNameOrLang: String): File {
        val baseDir = File(context.filesDir, "models")
        return File(baseDir, modelNameOrLang)
    }

    /**
     * Checks if the required files (tokens.txt, encoder.onnx/model.int8.onnx) exist in internal storage.
     */
    fun isModelDownloaded(context: Context, modelNameOrLang: String): Boolean {
        val dir = getModelDir(context, modelNameOrLang)
        if (!dir.exists() || !dir.isDirectory) {
            return false
        }
        return checkDirHasModel(dir)
    }

    private fun checkDirHasModel(dir: File): Boolean {
        try {
            val manifest = SubtitleEngine.resolveModelManifest(dir)
            val hasWhisperWeightsIfHinglish = if (dir.name.contains("hinglish", ignoreCase = true)) {
                val encW = File(dir, "encoder.weights")
                val decW = File(dir, "decoder.weights")
                encW.exists() && encW.length() > 40_000_000L && decW.exists() && decW.length() > 80_000_000L
            } else true

            return manifest.tokensFile.exists() && hasWhisperWeightsIfHinglish &&
                    (manifest.nemoModelFile?.exists() == true ||
                            (manifest.encoderFile?.exists() == true && manifest.decoderFile?.exists() == true) ||
                            (manifest.whisperEncoderFile?.exists() == true && manifest.whisperDecoderFile?.exists() == true) ||
                            manifest.senseVoiceFile?.exists() == true)
        } catch (_: Exception) {
            return false
        }
    }

    /**
     * Downloads model directly into context.filesDir/models/{modelNameOrLang}/
     */
    suspend fun downloadModel(
        context: Context,
        url: String,
        modelName: String,
        progressCallback: (progress: Float, statusText: String) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val normalized = if (modelName == MODEL_INDIC_CONFORMER) "hi" else modelName
        val destinationDir = File(File(context.filesDir, "models"), normalized).apply {
            if (!exists()) mkdirs()
        }

        var tempZipFile: File? = null
        try {
            progressCallback(0.02f, "Connecting to Hugging Face...")

            // Direct Hugging Face download from parismitaglobalsolutions/indicconformer-sherpa-onnx
            if (modelName == MODEL_INDIC_CONFORMER || INDIC_LANGUAGES.contains(modelName)) {
                val lang = if (modelName == MODEL_INDIC_CONFORMER) "hi" else modelName
                val files = listOf(
                    "tokens.txt" to URL_INDIC_TOKENS,
                    "model.int8.onnx" to "$HF_INDIC_REPO/$lang/model.int8.onnx"
                )

                for ((fileName, fileUrl) in files) {
                    val destFile = File(destinationDir, fileName)
                    progressCallback(0.05f, "Connecting to $fileName...")

                    val req = Request.Builder().url(fileUrl).build()
                    val resp = okHttpClient.newCall(req).execute()
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IOException("Failed to download $fileName: HTTP ${resp.code}"))
                    }

                    val b = resp.body ?: return@withContext Result.failure(IOException("Empty body for $fileName"))
                    val total = b.contentLength()
                    var dl = 0L

                    b.byteStream().use { input ->
                        FileOutputStream(destFile).use { output ->
                            val buf = ByteArray(32 * 1024)
                            var r: Int
                            while (input.read(buf).also { r = it } != -1) {
                                if (!isActive) return@withContext Result.failure(IOException("Cancelled"))
                                output.write(buf, 0, r)
                                dl += r
                                val pct = if (total > 0) (dl.toFloat() / total.toFloat()) else 0.5f
                                if (fileName.endsWith(".onnx")) {
                                    val mbDl = dl / (1024 * 1024)
                                    val mbTot = if (total > 0) total / (1024 * 1024) else 190
                                    progressCallback(
                                        0.10f + (pct * 0.88f),
                                        "Downloading ($lang): $mbDl MB / $mbTot MB (${(pct * 100).toInt()}%)"
                                    )
                                }
                            }
                            output.flush()
                        }
                    }
                }

                progressCallback(1.0f, "IndicConformer ($lang) ready")
                return@withContext Result.success(destinationDir)
            }

            // Zip download branch for standard packages
            tempZipFile = File(context.cacheDir, "model_${modelName}_${System.currentTimeMillis()}.zip")
            if (tempZipFile.exists()) tempZipFile.delete()

            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "OfflineCaptionGenerator-Android")
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(
                    IOException("HTTP download error: code ${response.code} ${response.message}")
                )
            }

            val body = response.body
                ?: return@withContext Result.failure(IOException("Empty response body from $url"))

            val totalBytes = body.contentLength()
            var bytesDownloaded = 0L

            body.byteStream().use { input ->
                FileOutputStream(tempZipFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    var read: Int
                    var lastUpdate = System.currentTimeMillis()

                    while (input.read(buffer).also { read = it } != -1) {
                        if (!isActive) {
                            return@withContext Result.failure(IOException("Download cancelled"))
                        }
                        output.write(buffer, 0, read)
                        bytesDownloaded += read

                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 100) {
                            val ratio = if (totalBytes > 0) (bytesDownloaded.toFloat() / totalBytes.toFloat()) else 0.5f
                            val dlMb = bytesDownloaded / (1024 * 1024)
                            val totalMb = if (totalBytes > 0) totalBytes / (1024 * 1024) else 190
                            progressCallback(
                                (ratio * 0.85f).coerceIn(0.05f, 0.85f),
                                "Downloading: $dlMb MB / $totalMb MB (${(ratio * 100).toInt()}%)"
                            )
                            lastUpdate = now
                        }
                    }
                    output.flush()
                }
            }

            progressCallback(0.88f, "Extracting AI model files...")
            unzipFile(tempZipFile, destinationDir)

            progressCallback(1.0f, "Model ready for offline AI recognition")
            Log.i(TAG, "Successfully downloaded and extracted $modelName to ${destinationDir.absolutePath}")
            Result.success(destinationDir)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download/extract model $modelName", e)
            Result.failure(e)
        } finally {
            try {
                tempZipFile?.let { if (it.exists()) it.delete() }
            } catch (_: Exception) {}
        }
    }

    /**
     * Extracts a zip file into [destinationDir] safely with zip-slip protection.
     */
    private fun unzipFile(zipFile: File, destinationDir: File) {
        val destCanonicalPath = destinationDir.canonicalPath
        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            val buffer = ByteArray(32 * 1024)

            while (entry != null) {
                val newFile = File(destinationDir, entry.name)
                val canonicalPath = newFile.canonicalPath
                if (!canonicalPath.startsWith(destCanonicalPath)) {
                    throw SecurityException("Zip traversal vulnerability detected in: ${entry.name}")
                }

                if (entry.isDirectory) {
                    if (!newFile.isDirectory && !newFile.mkdirs()) {
                        throw IOException("Failed to create directory: $newFile")
                    }
                } else {
                    val parent = newFile.parentFile
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs()
                    }
                    FileOutputStream(newFile).use { fos ->
                        var len: Int
                        while (zis.read(buffer).also { len = it } > 0) {
                            fos.write(buffer, 0, len)
                        }
                        fos.flush()
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }

    /**
     * Dynamically assigns the absolute paths of extracted ONNX files (encoder, decoder, joiner, tokens)
     * from context.filesDir/models/{modelName} to the sherpa-onnx configuration object.
     *
     * @param context Application context
     * @param modelName Subfolder name inside filesDir/models/
     * @param numThreads CPU thread count for inference (default 2)
     */
    fun getSherpaConfig(
        context: Context,
        modelName: String,
        numThreads: Int = 2
    ): OfflineRecognizerConfig {
        val modelDir = getModelDir(context, modelName)
        val manifest = SubtitleEngine.resolveModelManifest(modelDir)

        val featConfig = FeatureConfig(
            sampleRate = 16000,
            featureDim = 80
        )

        val modelConfig = OfflineModelConfig().apply {
            tokens = manifest.tokensFile.absolutePath
            this.numThreads = numThreads
            debug = false
            provider = "cpu"

            when (manifest.architecture) {
                ModelArchitecture.NEMO_CTC -> {
                    nemo = OfflineNemoEncDecCtcModelConfig(
                        model = manifest.nemoModelFile?.absolutePath ?: ""
                    )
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
                    whisper = OfflineWhisperModelConfig(
                        encoder = manifest.whisperEncoderFile?.absolutePath ?: "",
                        decoder = manifest.whisperDecoderFile?.absolutePath ?: ""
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

        return OfflineRecognizerConfig(
            featConfig = featConfig,
            modelConfig = modelConfig,
            decodingMethod = "greedy_search"
        )
    }

    /**
     * Deletes model files from private internal storage to free up space.
     */
    fun deleteModel(context: Context, modelName: String): Boolean {
        val dir = getModelDir(context, modelName)
        return if (dir.exists()) {
            dir.deleteRecursively()
        } else {
            false
        }
    }
}
