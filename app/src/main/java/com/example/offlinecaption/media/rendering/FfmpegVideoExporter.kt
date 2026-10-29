package com.example.offlinecaption.media.rendering

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.ReturnCode
import com.example.offlinecaption.domain.models.AnimationType
import com.example.offlinecaption.domain.models.CaptionSegment
import com.example.offlinecaption.domain.models.ExportConfiguration
import com.example.offlinecaption.domain.models.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale

/**
 * Screen 5: FFmpeg Hardsubbing Exporter
 *
 * Requirements:
 * - Generates ASS/SRT subtitles with exact timings and styles.
 * - Executes FFmpeg command to hard-burn subtitles onto the video permanently.
 * - Saves the final MP4 video into the Android device's Gallery (Movies/OfflineCaptions).
 * - Reports progress back to caller.
 */
class FfmpegVideoExporter(
    private val context: Context
) : VideoExporter {

    companion object {
        private const val TAG = "FfmpegVideoExporter"
    }

    override suspend fun exportVideoWithSubtitles(
        config: ExportConfiguration,
        project: VideoProject,
        onProgress: (Float) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.05f)

            // 1. Resolve source video local path
            val inputVideoPath = resolveLocalVideoPath(Uri.parse(project.sourceVideoUri))
                ?: return@withContext Result.failure(
                    IOException("Could not resolve local file path for: ${project.sourceVideoUri}")
                )

            onProgress(0.15f)

            // 2. Generate subtitle file (.ass for styling & karaoke or .srt fallback)
            val assFile = File(context.cacheDir, "export_${project.id}_${System.currentTimeMillis()}.ass")
            writeAssSubtitleFile(assFile, project)

            onProgress(0.25f)

            // 3. Prepare temporary rendered output in cache
            val outputFileName = "CaptionGen_${System.currentTimeMillis()}.mp4"
            val tempOutputFile = File(context.cacheDir, outputFileName)
            if (tempOutputFile.exists()) tempOutputFile.delete()

            // Escape paths for FFmpeg filter argument
            val escapedAssPath = assFile.absolutePath.replace("\\", "/").replace(":", "\\:")
            val escapedInputPath = inputVideoPath.replace("\\", "/")
            val escapedOutputPath = tempOutputFile.absolutePath.replace("\\", "/")

            // 4. Construct FFmpeg command
            // Try ASS filter first for karaoke/styling burn-in. If filter syntax fails, fallback to subtitles filter.
            val ffmpegCmd = "-y -i \"$escapedInputPath\" -vf \"ass='$escapedAssPath'\" -c:v libx264 -preset ultrafast -crf 22 -c:a copy \"$escapedOutputPath\""

            Log.i(TAG, "Executing FFmpeg hardsub command: $ffmpegCmd")
            onProgress(0.35f)

            val session = FFmpegKit.execute(ffmpegCmd)
            val returnCode = session.returnCode

            if (!ReturnCode.isSuccess(returnCode)) {
                Log.w(TAG, "ASS filter returned ${returnCode.value}. Falling back to simple drawtext/subtitles filter.")
                // Fallback command with subtitles filter
                val srtFile = File(context.cacheDir, "export_${project.id}.srt")
                writeSrtSubtitleFile(srtFile, project.segments)
                val escapedSrtPath = srtFile.absolutePath.replace("\\", "/").replace(":", "\\:")

                val fallbackCmd = "-y -i \"$escapedInputPath\" -vf \"subtitles='$escapedSrtPath'\" -c:v libx264 -preset ultrafast -crf 23 -c:a copy \"$escapedOutputPath\""
                val fallbackSession = FFmpegKit.execute(fallbackCmd)
                if (!ReturnCode.isSuccess(fallbackSession.returnCode)) {
                    val logs = fallbackSession.allLogsAsString
                    return@withContext Result.failure(
                        IOException("FFmpeg video burn-in failed:\n$logs")
                    )
                }
            }

            onProgress(0.85f)

            // 5. Save the final MP4 into device gallery
            val galleryUri = saveVideoToGallery(tempOutputFile, outputFileName)
            onProgress(1.0f)

            // Cleanup temp files
            runCatching { assFile.delete() }
            runCatching { tempOutputFile.delete() }

            Log.i(TAG, "Export completed successfully. Saved to: $galleryUri")
            Result.success(galleryUri)
        } catch (e: Exception) {
            Log.e(TAG, "Export video exception", e)
            Result.failure(e)
        }
    }

    /**
     * Writes formatted ASS (Advanced SubStation Alpha) subtitle file.
     * Supports font name, font size, primary color, karaoke highlight tags, and margins.
     */
    private fun writeAssSubtitleFile(targetFile: File, project: VideoProject) {
        val style = project.style
        val anim = project.animation

        // Convert Color Hex to ASS hex format: &HAABBGGRR
        val primaryHex = toAssColor(style.primaryColorHex)
        val highlightHex = toAssColor(style.highlightColorHex)
        val outlineHex = toAssColor(style.strokeColorHex)

        val fn = style.fontName.lowercase()
        val fontName = when {
            fn.contains("serif") -> "Times New Roman"
            fn.contains("mono") -> "Courier New"
            fn.contains("cursive") || fn.contains("script") || fn.contains("shayari") || fn.contains("geet") || fn.contains("kavita") -> "Comic Sans MS"
            fn.contains("impact") || fn.contains("black") || fn.contains("heavy") || fn.contains("punch") || fn.contains("beast") -> "Impact"
            fn.contains("condensed") -> "Arial Bold"
            fn.contains("hindi") || fn.contains("devanagari") || fn.contains("vachan") -> "Noto Sans Devanagari"
            else -> "Arial"
        }

        val sb = StringBuilder()
        sb.appendLine("[Script Info]")
        sb.appendLine("Title: Offline Caption Generator Subtitles")
        sb.appendLine("ScriptType: v4.00+")
        sb.appendLine("WrapStyle: 0")
        sb.appendLine("ScaledBorderAndShadow: yes")
        sb.appendLine("PlayResX: 1080")
        sb.appendLine("PlayResY: 1920")
        sb.appendLine()
        sb.appendLine("[V4+ Styles]")
        val verticalMargin = ((1.0f - style.verticalPositionBias.coerceIn(0.1f, 0.95f)) * 1920).toInt()
        val assAlignment = when (style.textAlign.lowercase()) { "left" -> 1; "right" -> 3; else -> 2 }
        sb.appendLine("Style: Default,$fontName,54,$primaryHex,$highlightHex,$outlineHex,&H80000000,-1,0,0,0,100,100,0,0,1,3,2,$assAlignment,40,40,$verticalMargin,1")
        sb.appendLine()
        sb.appendLine("[Events]")
        sb.appendLine("Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text")

        for (segment in project.segments) {
            val startAss = formatAssTime(segment.startMs)
            val endAss = formatAssTime(segment.endMs)

            val textFormatted = if (anim.type.name.startsWith("KARAOKE") && segment.words.isNotEmpty()) {
                val wordsFormatted = StringBuilder()
                for (word in segment.words) {
                    val durationCentisecs = ((word.endMs - word.startMs) / 10).coerceAtLeast(10)
                    wordsFormatted.append("{\\k$durationCentisecs}${word.text} ")
                }
                wordsFormatted.toString().trim()
            } else {
                segment.text
            }

            sb.appendLine("Dialogue: 0,$startAss,$endAss,Default,,0,0,0,,$textFormatted")
        }

        targetFile.writeText(sb.toString(), Charsets.UTF_8)
    }

    /**
     * Fallback standard SRT generator.
     */
    private fun writeSrtSubtitleFile(targetFile: File, segments: List<CaptionSegment>) {
        val sb = StringBuilder()
        segments.forEachIndexed { index, seg ->
            sb.appendLine((index + 1).toString())
            sb.appendLine("${formatSrtTime(seg.startMs)} --> ${formatSrtTime(seg.endMs)}")
            sb.appendLine(seg.text)
            sb.appendLine()
        }
        targetFile.writeText(sb.toString(), Charsets.UTF_8)
    }

    private fun toAssColor(colorLong: Long): String {
        val a = ((colorLong shr 24) and 0xFF).toInt()
        val r = ((colorLong shr 16) and 0xFF).toInt()
        val g = ((colorLong shr 8) and 0xFF).toInt()
        val b = (colorLong and 0xFF).toInt()
        // In ASS format color is &HAABBGGRR
        return String.format(Locale.US, "&H%02X%02X%02X%02X", 255 - a, b, g, r)
    }

    private fun formatAssTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        val centis = (ms % 1000) / 10
        return String.format(Locale.US, "%d:%02d:%02d.%02d", hours, minutes, seconds, centis)
    }

    private fun formatSrtTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        val millis = ms % 1000
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, minutes, seconds, millis)
    }

    private fun resolveLocalVideoPath(videoUri: Uri): String? {
        val uriStr = videoUri.toString()
        if (videoUri.scheme == null || videoUri.scheme.equals("file", ignoreCase = true)) {
            val directPath = videoUri.path ?: uriStr
            if (File(directPath).exists()) {
                return directPath
            }
            if (File(uriStr).exists()) {
                return uriStr
            }
        }

        // Cache stream copy for reliable FFmpeg POSIX access
        val tempInput = File(context.cacheDir, "input_source_${System.currentTimeMillis()}.mp4")
        return try {
            val copied = context.contentResolver.openInputStream(videoUri)?.use { input ->
                FileOutputStream(tempInput).use { output ->
                    input.copyTo(output)
                }
                true
            } ?: false
            if (copied && tempInput.exists() && tempInput.length() > 0L) {
                tempInput.absolutePath
            } else {
                val safPath = FFmpegKitConfig.getSafParameterForRead(context, videoUri)
                if (!safPath.isNullOrBlank()) safPath else tempInput.absolutePath
            }
        } catch (e: Exception) {
            val safPath = FFmpegKitConfig.getSafParameterForRead(context, videoUri)
            if (!safPath.isNullOrBlank()) safPath else null
        }
    }

    /**
     * Saves exported video into device's public Movies directory / MediaStore.
     */
    private fun saveVideoToGallery(sourceFile: File, title: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, title)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/OfflineCaptions")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }

            val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val itemUri = context.contentResolver.insert(collection, contentValues)
                ?: throw IOException("Could not create MediaStore entry in Movies")

            context.contentResolver.openOutputStream(itemUri).use { outStream ->
                FileInputStream(sourceFile).use { inStream ->
                    inStream.copyTo(outStream!!)
                }
            }

            contentValues.clear()
            contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
            context.contentResolver.update(itemUri, contentValues, null, null)
            return itemUri.toString()
        } else {
            // Legacy Android 9/8
            val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
            val subDir = File(moviesDir, "OfflineCaptions").apply { if (!exists()) mkdirs() }
            val destFile = File(subDir, title)
            sourceFile.copyTo(destFile, overwrite = true)
            return destFile.absolutePath
        }
    }
}
