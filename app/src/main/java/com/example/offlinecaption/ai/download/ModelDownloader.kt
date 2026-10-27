package com.example.offlinecaption.ai.download

import android.content.Context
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
 * State representing download and extraction progress of AI models.
 */
sealed class ModelDownloadState {
    object Idle : ModelDownloadState()
    data class Connecting(val message: String = "Connecting to model repository...") : ModelDownloadState()
    data class Downloading(
        val progress: Float,             // 0.0 to 1.0
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val speedBytesPerSec: Long = 0L
    ) : ModelDownloadState()
    data class Extracting(val currentEntry: String, val count: Int) : ModelDownloadState()
    data class Completed(val modelDirectory: File) : ModelDownloadState()
    data class Error(val message: String, val cause: Throwable? = null) : ModelDownloadState()
}

/**
 * Interface for downloading and extracting offline speech recognition models.
 */
interface ModelDownloader {
    /**
     * Downloads an AI model zip (such as IndicConformer int8 ONNX) from [modelUrl],
     * extracts it to the app's internal storage, and reports progress.
     */
    suspend fun downloadAndExtractModel(
        modelUrl: String,
        modelName: String = "IndicConformer int8 ONNX",
        targetDirName: String = "indic_conformer_int8",
        onProgress: (ModelDownloadState) -> Unit
    ): Result<File>
}

/**
 * Production implementation of [ModelDownloader] using OkHttp and ZipInputStream.
 */
class DefaultModelDownloader(
    private val context: Context,
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
) : ModelDownloader {

    companion object {
        // IndicConformer int8 ONNX model URL (Sherpa-ONNX / AI4Bharat Indic ASR)
        const val DEFAULT_INDIC_CONFORMER_URL =
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-indic-conformer-hindi-2024-05-08.zip"
    }

    override suspend fun downloadAndExtractModel(
        modelUrl: String,
        modelName: String,
        targetDirName: String,
        onProgress: (ModelDownloadState) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var tempZipFile: File? = null
        try {
            onProgress(ModelDownloadState.Connecting("Connecting to $modelName download source..."))

            // 1. Prepare target internal storage directory
            val modelsBaseDir = File(context.filesDir, "models").apply {
                if (!exists()) mkdirs()
            }
            val destinationDir = File(modelsBaseDir, targetDirName).apply {
                if (!exists()) mkdirs()
            }

            // 2. Prepare temporary file for downloading zip
            tempZipFile = File(context.cacheDir, "model_download_${System.currentTimeMillis()}.zip")
            if (tempZipFile.exists()) {
                tempZipFile.delete()
            }

            // 3. Initiate HTTP request via OkHttp
            val request = Request.Builder()
                .url(modelUrl)
                .addHeader("User-Agent", "OfflineCaptionGenerator-Android")
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                val errorMsg = "HTTP download failed with code ${response.code}: ${response.message}"
                onProgress(ModelDownloadState.Error(errorMsg))
                return@withContext Result.failure(IOException(errorMsg))
            }

            val body = response.body
                ?: throw IOException("Empty response body received from $modelUrl")

            val totalBytes = body.contentLength()
            var bytesDownloaded = 0L
            var lastSpeedCheckTime = System.currentTimeMillis()
            var bytesSinceLastCheck = 0L
            var currentSpeed = 0L

            // 4. Stream response to disk while emitting progress
            body.byteStream().use { inputStream ->
                FileOutputStream(tempZipFile).use { outputStream ->
                    val buffer = ByteArray(16 * 1024) // 16 KB buffer
                    var read: Int
                    while (inputStream.read(buffer).also { read = it } != -1) {
                        if (!isActive) {
                            throw IOException("Model download was cancelled by user.")
                        }

                        outputStream.write(buffer, 0, read)
                        bytesDownloaded += read
                        bytesSinceLastCheck += read

                        // Calculate download speed every 500ms
                        val now = System.currentTimeMillis()
                        val elapsed = now - lastSpeedCheckTime
                        if (elapsed >= 500) {
                            currentSpeed = (bytesSinceLastCheck * 1000L) / elapsed
                            lastSpeedCheckTime = now
                            bytesSinceLastCheck = 0L

                            val progressFraction = if (totalBytes > 0) {
                                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            } else 0f

                            onProgress(
                                ModelDownloadState.Downloading(
                                    progress = progressFraction,
                                    bytesDownloaded = bytesDownloaded,
                                    totalBytes = totalBytes,
                                    speedBytesPerSec = currentSpeed
                                )
                            )
                        }
                    }
                    outputStream.flush()
                }
            }

            // 5. Extract downloaded zip archive to internal storage
            onProgress(ModelDownloadState.Extracting("Preparing extraction...", 0))
            unzipArchive(tempZipFile, destinationDir) { entryName, count ->
                onProgress(ModelDownloadState.Extracting(entryName, count))
            }

            // 6. Complete and clean up temporary zip
            tempZipFile.delete()
            onProgress(ModelDownloadState.Completed(destinationDir))
            Result.success(destinationDir)

        } catch (e: Exception) {
            tempZipFile?.delete()
            val errorMsg = e.message ?: "Failed to download and extract $modelName"
            onProgress(ModelDownloadState.Error(errorMsg, e))
            Result.failure(e)
        }
    }

    /**
     * Extracts a zip archive to [destinationDir] safely with Zip Slip vulnerability check.
     */
    private fun unzipArchive(
        zipFile: File,
        destinationDir: File,
        onEntry: (String, Int) -> Unit
    ) {
        val destCanonicalPath = destinationDir.canonicalPath
        var extractedCount = 0

        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val newFile = File(destinationDir, entry.name)

                // Guard against Zip Slip path traversal vulnerability
                val newFileCanonical = newFile.canonicalPath
                if (!newFileCanonical.startsWith(destCanonicalPath + File.separator) &&
                    newFileCanonical != destCanonicalPath
                ) {
                    throw SecurityException("Zip entry is outside of target directory: ${entry.name}")
                }

                if (entry.isDirectory) {
                    newFile.mkdirs()
                } else {
                    newFile.parentFile?.let { if (!it.exists()) it.mkdirs() }
                    FileOutputStream(newFile).use { fos ->
                        zis.copyTo(fos)
                    }
                    extractedCount++
                    onEntry(entry.name, extractedCount)
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }
}
