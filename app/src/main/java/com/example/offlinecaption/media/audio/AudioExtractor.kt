package com.example.offlinecaption.media.audio

import android.content.Context
import android.net.Uri
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.ReturnCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Audio Extraction Exception containing details and FFmpeg failure logs.
 */
class AudioExtractionException(message: String, val ffmpegLogs: String? = null, cause: Throwable? = null) :
    IOException(message, cause)

/**
 * Interface for extracting speech-ready audio from videos.
 */
interface AudioExtractor {
    /**
     * Extracts audio from an MP4 video URI and saves it as a 16kHz, mono .wav file
     * in the application's cache directory.
     *
     * @param videoUri Selected video URI (content:// or file://)
     * @param outputFileName Optional custom filename (defaults to timestamped name)
     * @return Result containing the extracted File on success, or an Exception on failure.
     */
    suspend fun extractAudioToWav(
        videoUri: Uri,
        outputFileName: String? = null
    ): Result<File>
}

/**
 * Implementation of [AudioExtractor] using ffmpeg-kit-full.
 * Converts input video stream to 16kHz Mono 16-bit PCM WAV:
 * - -vn: Disable video stream
 * - -acodec pcm_s16le: Uncompressed 16-bit linear PCM
 * - -ar 16000: Resample to 16 kHz (speech recognition standard)
 * - -ac 1: Downmix channels to 1 (mono)
 */
class FfmpegAudioExtractor(
    private val context: Context
) : AudioExtractor {

    override suspend fun extractAudioToWav(
        videoUri: Uri,
        outputFileName: String?
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 1. Prepare target output file in app's cache directory
            val cacheDir = context.cacheDir
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }
            val fileName = outputFileName ?: "extracted_audio_${System.currentTimeMillis()}.wav"
            val outputWavFile = File(cacheDir, fileName)
            if (outputWavFile.exists()) {
                outputWavFile.delete()
            }

            // 2. Resolve input source parameter
            // Handle content:// URIs with SAF or temporary cache fallback
            val inputArg = resolveInputSource(videoUri)

            // 3. Construct FFmpeg command
            // -y: Overwrite output file
            // -i: Input media path/saf descriptor
            // -vn: Strip video stream
            // -acodec pcm_s16le: PCM 16-bit little-endian
            // -ar 16000: 16 kHz sample rate
            // -ac 1: Mono audio channel
            val command = "-y -i \"$inputArg\" -vn -acodec pcm_s16le -ar 16000 -ac 1 \"${outputWavFile.absolutePath}\""

            // 4. Execute synchronously on IO Dispatcher
            val session = FFmpegKit.execute(command)
            val returnCode = session.returnCode

            // 5. Inspect execution result
            if (ReturnCode.isSuccess(returnCode)) {
                if (outputWavFile.exists() && outputWavFile.length() > 0L) {
                    Result.success(outputWavFile)
                } else {
                    Result.failure(
                        AudioExtractionException(
                            message = "FFmpeg completed with success code, but output WAV file is empty or missing.",
                            ffmpegLogs = session.allLogsAsString
                        )
                    )
                }
            } else if (ReturnCode.isCancel(returnCode)) {
                Result.failure(
                    AudioExtractionException(
                        message = "Audio extraction was cancelled.",
                        ffmpegLogs = session.allLogsAsString
                    )
                )
            } else {
                val errorLogs = session.failStackTrace ?: session.allLogsAsString
                Result.failure(
                    AudioExtractionException(
                        message = "FFmpeg execution failed with return code ${returnCode.value}.",
                        ffmpegLogs = errorLogs
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                AudioExtractionException(
                    message = "Unexpected error during audio extraction: ${e.message}",
                    cause = e
                )
            )
        }
    }

    /**
     * Resolves the video URI into a format FFmpeg can read.
     * Tries Storage Access Framework (SAF) first, falling back to copying to cache if needed.
     */
    private fun resolveInputSource(uri: Uri): String {
        return when (uri.scheme) {
            "file" -> uri.path ?: uri.toString()
            "content" -> {
                try {
                    // Try getting SAF path from FFmpegKit
                    val safPath = FFmpegKitConfig.getSafParameterForRead(context, uri)
                    if (!safPath.isNullOrBlank()) {
                        safPath
                    } else {
                        copyUriToCache(uri)
                    }
                } catch (_: Exception) {
                    copyUriToCache(uri)
                }
            }
            else -> uri.toString()
        }
    }

    /**
     * Fallback for content URIs: stream the content to a temporary cache file.
     */
    private fun copyUriToCache(uri: Uri): String {
        val tempInputFile = File(context.cacheDir, "input_video_${System.currentTimeMillis()}.mp4")
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(tempInputFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        } ?: throw IOException("Unable to open input stream for URI: $uri")
        return tempInputFile.absolutePath
    }
}
