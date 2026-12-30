package com.prernamittal.captiongenerator.media.audio

import com.prernamittal.captiongenerator.core.theme.AppIcons
import com.prernamittal.captiongenerator.core.theme.GlobalBackground
import com.prernamittal.captiongenerator.core.theme.SurfaceCardBackground
import com.prernamittal.captiongenerator.core.theme.PrimaryButtonColor
import com.prernamittal.captiongenerator.core.theme.TextAndIconWhite
import com.prernamittal.captiongenerator.core.theme.AccentOnDark
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.ReturnCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

// STRICT 4-COLOR PALETTE ENFORCEMENT

/**
 * Audio Extraction Exception containing details and FFmpeg failure logs.
 */
class AudioExtractionException(
    message: String,
    val ffmpegLogs: String? = null,
    cause: Throwable? = null
) : IOException(message, cause)

/**
 * Interface for extracting speech-ready audio from videos.
 */
interface AudioExtractor {
    /**
     * Extracts audio from an MP4 video URI and saves it as a 16kHz, mono .wav file
     * in the application's cache directory (context.cacheDir).
     *
     * @param videoUri Selected video URI from gallery (content:// or file://)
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
 * Converts input video stream to 16kHz Mono 16-bit linear PCM WAV:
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
        var tempInputFileToClean: File? = null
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
            val (inputArg, tempFile) = resolveInputSource(videoUri)
            tempInputFileToClean = tempFile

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
                Result.failure(
                    AudioExtractionException(
                        message = "FFmpeg audio extraction failed with return code ${returnCode.value}.",
                        ffmpegLogs = session.allLogsAsString
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                AudioExtractionException(
                    message = "Audio extraction failed: ${e.message}",
                    cause = e
                )
            )
        } finally {
            tempInputFileToClean?.let { file ->
                runCatching { if (file.exists()) file.delete() }
            }
        }
    }

    private data class InputSource(val path: String, val tempFileToClean: File? = null)

    private fun resolveInputSource(videoUri: Uri): InputSource {
        val uriStr = videoUri.toString()
        // 1. Direct file path or file:// scheme
        if (videoUri.scheme == null || videoUri.scheme.equals("file", ignoreCase = true)) {
            val directPath = videoUri.path ?: uriStr
            if (File(directPath).exists()) {
                return InputSource(directPath, null)
            }
            if (File(uriStr).exists()) {
                return InputSource(uriStr, null)
            }
        }

        // 2. Stream content:// URI to a temporary cache file.
        // This is 100% reliable across Android 10-15 and avoid SAF permission drops in native threads.
        val tempInput = File(context.cacheDir, "temp_video_input_${System.currentTimeMillis()}.mp4")
        return try {
            val streamOpened = context.contentResolver.openInputStream(videoUri)?.use { input ->
                FileOutputStream(tempInput).use { output ->
                    input.copyTo(output)
                }
                true
            } ?: false

            if (streamOpened && tempInput.exists() && tempInput.length() > 0L) {
                InputSource(tempInput.absolutePath, tempInput)
            } else {
                val safPath = FFmpegKitConfig.getSafParameterForRead(context, videoUri)
                if (!safPath.isNullOrBlank()) InputSource(safPath, null) else InputSource(tempInput.absolutePath, tempInput)
            }
        } catch (e: Exception) {
            val safPath = FFmpegKitConfig.getSafParameterForRead(context, videoUri)
            if (!safPath.isNullOrBlank()) InputSource(safPath, null) else throw IOException("Could not open input stream from URI: $videoUri", e)
        }
    }
}

/**
 * Composable Loader Dialog for Audio Extraction.
 *
 * Strict UI Rules:
 * - Background: #17191d
 * - Card: #313339 (0dp elevation, 0dp stroke/border)
 * - Progress Bar: #2a5ed0
 * - Text: #ffffff
 */
@Composable
fun AudioExtractionLoaderDialog(
    visible: Boolean,
    onCancel: () -> Unit = {}
) {
    if (!visible) return

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Waveform Icon in GlobalBackground Pill
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(GlobalBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.AudioLines,
                        contentDescription = null,
                        tint = AccentOnDark,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Extracting Audio...",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextAndIconWhite
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Converting video stream to 16kHz mono WAV for on-device AI recognition.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextAndIconWhite.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Indeterminate 4-color progress indicator
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = AccentOnDark,
                    trackColor = GlobalBackground
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(shape = RoundedCornerShape(6.dp), onClick = onCancel) {
                    Text(
                        text = "Cancel",
                        color = TextAndIconWhite.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
