package com.prernamittal.captiongenerator.ai.download

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Real-time download state for AI speech recognition models.
 */
sealed class ModelDownloadState {
    object Idle : ModelDownloadState()

    data class Connecting(
        val message: String = "Connecting..."
    ) : ModelDownloadState()

    data class Downloading(
        val currentFileName: String,
        val progress: Float,             // 0.0 to 1.0
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val speedBytesPerSec: Long = 0L,
        val currentStep: Int = 1,
        val totalSteps: Int = 2
    ) : ModelDownloadState()

    data class Completed(
        val languageCode: String,
        val modelDirectory: File
    ) : ModelDownloadState()

    data class Error(
        val message: String,
        val cause: Throwable? = null
    ) : ModelDownloadState()
}

/**
 * Descriptor for a specific file that must be downloaded for a model.
 */
data class ModelFileSpec(
    val fileName: String,
    val downloadUrl: String,
    val expectedMinBytes: Long = 1024L
)

/**
 * Interface for on-demand AI Model Downloading.
 */
interface ModelDownloader {
    /**
     * Checks if the required model files exist and are valid for [languageCode].
     */
    fun isModelDownloaded(languageCode: String): Boolean

    /**
     * Returns the model directory in internal storage: context.filesDir/models/{langOrModel}
     */
    fun getModelDirectory(languageCode: String): File

    /**
     * Downloads on-demand speech models directly from Hugging Face repository:
     * https://huggingface.co/parismitaglobalsolutions/indicconformer-sherpa-onnx
     *
     * Saves files directly into context.filesDir/models/{languageCode}/
     */
    suspend fun downloadLanguageModel(
        languageCode: String,
        onProgress: (ModelDownloadState) -> Unit
    ): Result<File>
}

/**
 * Production implementation of [ModelDownloader] using OkHttp and Coroutines.
 *
 * Source Hugging Face Repository:
 * https://huggingface.co/parismitaglobalsolutions/indicconformer-sherpa-onnx
 *
 * Supported Families:
 * 1. 22 Indian Languages (AI4Bharat IndicConformer int8):
 *    - Tokens: resolve/main/tokens.txt (shared across all Indian languages)
 *    - Model:  resolve/main/{languageCode}/model.int8.onnx
 *    - Target: context.filesDir/models/{languageCode}/
 *
 * 2. English (NeMo Fast-Conformer CTC):
 *    - Tokens: resolve/main/en/tokens.txt
 *    - Model:  resolve/main/en/model.int8.onnx
 *    - Target: context.filesDir/models/en/
 *
 * 3. Hinglish (Oriserve Whisper Fine-Tune):
 *    - Variant: hi-hinglish-swift (encoder, decoder, weights, tokens.txt)
 *    - Target:  context.filesDir/models/hi-hinglish-swift/
 *
 * 4. International Languages (OpenAI Multilingual Whisper):
 *    - Variant: whisper-multilingual-swift (encoder, decoder, tokens.txt)
 *    - Target:  context.filesDir/models/whisper-multilingual-swift/ (shared)
 */
class DefaultModelDownloader(
    private val context: Context,
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()
) : ModelDownloader {

    companion object {
        private const val TAG = "ModelDownloader"

        const val HF_BASE_URL =
            "https://huggingface.co/parismitaglobalsolutions/indicconformer-sherpa-onnx/resolve/main"

        const val SHARED_INDIC_TOKENS_URL = "$HF_BASE_URL/tokens.txt"

        val INDIC_LANGUAGES = setOf(
            "hi", "mr", "bn", "ta", "te", "gu", "kn", "ml", "pa", "or",
            "as", "ur", "sa", "ne", "sd", "kok", "mai", "doi", "brx", "sat",
            "ks", "mni"
        )

        val GLOBAL_LANGUAGES = setOf(
            "en_whisper", "es", "fr", "de", "ja", "zh", "pt", "it", "ru", "ko",
            "ar", "nl", "tr", "vi"
        )
    }

    private val modelsBaseDir: File
        get() = File(context.filesDir, "models").apply { if (!exists()) mkdirs() }

    override fun getModelDirectory(languageCode: String): File {
        val normalized = languageCode.trim().lowercase()
        return when {
            normalized == "hinglish" || normalized == "hi-en" ->
                File(modelsBaseDir, "hi-hinglish-swift")
            normalized == "en" ->
                File(modelsBaseDir, "en")
            INDIC_LANGUAGES.contains(normalized) ->
                File(modelsBaseDir, normalized)
            else ->
                File(modelsBaseDir, "whisper-multilingual-swift")
        }
    }

    override fun isModelDownloaded(languageCode: String): Boolean {
        val targetDir = getModelDirectory(languageCode)
        if (!targetDir.exists() || !targetDir.isDirectory) return false

        val normalized = languageCode.trim().lowercase()
        return when {
            normalized == "en" -> {
                val tokens = File(targetDir, "tokens.txt")
                val model = File(targetDir, "model.int8.onnx")
                tokens.exists() && tokens.length() > 0 && model.exists() && model.length() > 50_000_000L
            }
            normalized == "hinglish" || normalized == "hi-en" -> {
                val tokens = File(targetDir, "tokens.txt")
                val enc = File(targetDir, "encoder.int8.onnx")
                val encWeights = File(targetDir, "encoder.weights")
                val dec = File(targetDir, "decoder.int8.onnx")
                val decWeights = File(targetDir, "decoder.weights")
                tokens.exists() && tokens.length() > 100_000L &&
                        enc.exists() && enc.length() > 10_000_000L &&
                        encWeights.exists() && encWeights.length() > 40_000_000L &&
                        dec.exists() && dec.length() > 50_000_000L &&
                        decWeights.exists() && decWeights.length() > 80_000_000L
            }
            INDIC_LANGUAGES.contains(normalized) -> {
                val tokens = File(targetDir, "tokens.txt")
                val model = File(targetDir, "model.int8.onnx")
                tokens.exists() && tokens.length() > 0 && model.exists() && model.length() > 50_000_000L
            }
            else -> {
                // International multilingual whisper
                val tokens = File(targetDir, "tokens.txt")
                val enc = File(targetDir, "encoder.int8.onnx")
                val dec = File(targetDir, "decoder.int8.onnx")
                tokens.exists() && enc.exists() && dec.exists() && enc.length() > 50_000_000L && dec.length() > 100_000_000L
            }
        }
    }

    override suspend fun downloadLanguageModel(
        languageCode: String,
        onProgress: (ModelDownloadState) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val normalized = languageCode.trim().lowercase()
        val targetDir = getModelDirectory(normalized).apply { if (!exists()) mkdirs() }
        val sharedDir = File(modelsBaseDir, "shared").apply { if (!exists()) mkdirs() }

        try {
            onProgress(ModelDownloadState.Connecting("Connecting..."))

            val filesToDownload = resolveFilesForLanguage(normalized, targetDir, sharedDir)
            val totalSteps = filesToDownload.size

            for ((index, spec) in filesToDownload.withIndex()) {
                val currentStep = index + 1
                val destFile = File(targetDir, spec.fileName)

                // Skip if already downloaded and valid
                if (destFile.exists() && destFile.length() >= spec.expectedMinBytes) {
                    Log.d(TAG, "File ${spec.fileName} already exists with valid size (${destFile.length()} bytes). Skipping.")
                    continue
                }

                downloadFileWithProgress(
                    url = spec.downloadUrl,
                    destinationFile = destFile,
                    fileNameDisplay = "${spec.fileName} ($normalized)",
                    step = currentStep,
                    totalSteps = totalSteps,
                    onProgress = onProgress
                )
            }

            Log.i(TAG, "Model successfully downloaded for $normalized at ${targetDir.absolutePath}")
            val completed = ModelDownloadState.Completed(normalized, targetDir)
            onProgress(completed)
            Result.success(targetDir)
        } catch (e: Exception) {
            if (e is CancellationException || !currentCoroutineContext().isActive) {
                Log.d(TAG, "Model download cancelled for $normalized")
                onProgress(ModelDownloadState.Idle)
                Result.failure(e)
            } else {
                Log.e(TAG, "Error downloading model for $normalized", e)
                val errorState = ModelDownloadState.Error(
                    // Details stay in the log: they name the files and server
                    message = "Download failed. Check your internet connection and try again.",
                    cause = e
                )
                onProgress(errorState)
                Result.failure(e)
            }
        }
    }

    /**
     * Resolves the required files and download URLs for a given language.
     * Implements shared tokenizer reuse across Indian languages to avoid redundant downloads.
     */
    private fun resolveFilesForLanguage(
        normalizedLang: String,
        targetDir: File,
        sharedDir: File
    ): List<ModelFileSpec> {
        return when {
            normalizedLang == "en" -> {
                listOf(
                    ModelFileSpec("tokens.txt", "$HF_BASE_URL/en/tokens.txt", expectedMinBytes = 5_000L),
                    ModelFileSpec("model.int8.onnx", "$HF_BASE_URL/en/model.int8.onnx", expectedMinBytes = 100_000_000L)
                )
            }
            normalizedLang == "hinglish" || normalizedLang == "hi-en" -> {
                listOf(
                    ModelFileSpec("tokens.txt", "$HF_BASE_URL/hi-hinglish-swift/tokens.txt", expectedMinBytes = 500_000L),
                    ModelFileSpec("encoder.int8.onnx", "$HF_BASE_URL/hi-hinglish-swift/encoder.int8.onnx", expectedMinBytes = 20_000_000L),
                    ModelFileSpec("encoder.weights", "$HF_BASE_URL/hi-hinglish-swift/encoder.weights", expectedMinBytes = 50_000_000L),
                    ModelFileSpec("decoder.int8.onnx", "$HF_BASE_URL/hi-hinglish-swift/decoder.int8.onnx", expectedMinBytes = 100_000_000L),
                    ModelFileSpec("decoder.weights", "$HF_BASE_URL/hi-hinglish-swift/decoder.weights", expectedMinBytes = 100_000_000L)
                )
            }
            INDIC_LANGUAGES.contains(normalizedLang) -> {
                // Ensure shared tokens.txt is available
                val sharedTokensFile = File(sharedDir, "indic_tokens.txt")
                val targetTokensFile = File(targetDir, "tokens.txt")

                // If shared tokens file exists, copy it directly
                if (sharedTokensFile.exists() && sharedTokensFile.length() > 50_000L && !targetTokensFile.exists()) {
                    sharedTokensFile.copyTo(targetTokensFile, overwrite = true)
                }

                val list = mutableListOf<ModelFileSpec>()
                if (!targetTokensFile.exists() || targetTokensFile.length() < 50_000L) {
                    list.add(ModelFileSpec("tokens.txt", SHARED_INDIC_TOKENS_URL, expectedMinBytes = 50_000L))
                }
                list.add(ModelFileSpec("model.int8.onnx", "$HF_BASE_URL/$normalizedLang/model.int8.onnx", expectedMinBytes = 100_000_000L))
                list
            }
            else -> {
                // International multilingual whisper model (shared by all international languages)
                listOf(
                    ModelFileSpec("tokens.txt", "$HF_BASE_URL/whisper-multilingual-swift/tokens.txt", expectedMinBytes = 500_000L),
                    ModelFileSpec("encoder.int8.onnx", "$HF_BASE_URL/whisper-multilingual-swift/encoder.int8.onnx", expectedMinBytes = 80_000_000L),
                    ModelFileSpec("decoder.int8.onnx", "$HF_BASE_URL/whisper-multilingual-swift/decoder.int8.onnx", expectedMinBytes = 200_000_000L)
                )
            }
        }
    }

    /**
     * Downloads a single file from [url] into [destinationFile] using OkHttp streaming.
     * Writes to a temporary cache file first to guarantee atomic replacement and prevent corrupted models.
     */
    private suspend fun downloadFileWithProgress(
        url: String,
        destinationFile: File,
        fileNameDisplay: String,
        step: Int,
        totalSteps: Int,
        onProgress: (ModelDownloadState) -> Unit
    ) {
        val tempFile = File(context.cacheDir, "temp_${destinationFile.name}_${System.currentTimeMillis()}")
        if (tempFile.exists()) tempFile.delete()

        val request = Request.Builder()
            .url(url)
            .addHeader("User-Agent", "OfflineCaptionGenerator-Android/1.0")
            .build()

        val call = okHttpClient.newCall(request)
        val cancellationHandle = currentCoroutineContext().job.invokeOnCompletion {
            call.cancel()
        }

        val response = try {
            call.execute()
        } catch (e: Exception) {
            cancellationHandle.dispose()
            throw e
        }
        if (!response.isSuccessful) {
            throw IOException("Download failed for $fileNameDisplay. HTTP code: ${response.code} ${response.message}")
        }

        val body = response.body ?: throw IOException("Empty response body from $url")
        val totalBytes = body.contentLength()
        var bytesDownloaded = 0L

        var lastTime = System.currentTimeMillis()
        var bytesSinceLast = 0L
        var currentSpeed = 0L

        try {
            body.byteStream().use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    var bytesRead: Int

                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        if (!currentCoroutineContext().isActive) {
                            tempFile.delete()
                            throw IOException("Download cancelled by user.")
                        }

                        output.write(buffer, 0, bytesRead)
                        bytesDownloaded += bytesRead
                        bytesSinceLast += bytesRead

                        val now = System.currentTimeMillis()
                        if (now - lastTime >= 150) {
                            val durationSec = (now - lastTime) / 1000f
                            if (durationSec > 0) {
                                currentSpeed = (bytesSinceLast / durationSec).toLong()
                            }
                            bytesSinceLast = 0L
                            lastTime = now

                            val progressRatio = if (totalBytes > 0) {
                                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0.5f
                            }

                            onProgress(
                                ModelDownloadState.Downloading(
                                    currentFileName = fileNameDisplay,
                                    progress = progressRatio,
                                    bytesDownloaded = bytesDownloaded,
                                    totalBytes = totalBytes,
                                    speedBytesPerSec = currentSpeed,
                                    currentStep = step,
                                    totalSteps = totalSteps
                                )
                            )
                        }
                    }
                    output.flush()
                }
            }

            // Atomic move from temporary file to permanent internal destination
            if (destinationFile.exists()) destinationFile.delete()
            if (!tempFile.renameTo(destinationFile)) {
                tempFile.copyTo(destinationFile, overwrite = true)
                tempFile.delete()
            }

            // If this was indic tokens.txt, also cache in shared directory for other Indian languages
            if (destinationFile.name == "tokens.txt" && destinationFile.length() > 50_000L && destinationFile.length() < 200_000L) {
                val sharedDir = File(modelsBaseDir, "shared")
                if (!sharedDir.exists()) sharedDir.mkdirs()
                val sharedTokens = File(sharedDir, "indic_tokens.txt")
                destinationFile.copyTo(sharedTokens, overwrite = true)
            }
        } finally {
            cancellationHandle.dispose()
            if (tempFile.exists()) {
                tempFile.delete()
            }
        }
    }
}
