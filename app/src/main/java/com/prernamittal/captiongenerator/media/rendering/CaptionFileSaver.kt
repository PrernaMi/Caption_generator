package com.prernamittal.captiongenerator.media.rendering

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.Locale

/** Saves captions with their timings as an .srt subtitle file the user can find in Downloads. */
object CaptionFileSaver {

    private const val TAG = "CaptionFileSaver"
    private const val FOLDER = "OfflineCaptions"

    /** SubRip format: number, "start --> end", text and a blank line for every caption. */
    fun toSrt(segments: List<CaptionSegment>): String =
        segments.mapIndexed { index, segment ->
            "${index + 1}\r\n${srtTime(segment.startMs)} --> ${srtTime(segment.endMs)}\r\n${segment.text}\r\n"
        }.joinToString("\r\n")

    private fun srtTime(ms: Long): String {
        val seconds = ms / 1000
        return String.format(
            Locale.US, "%02d:%02d:%02d,%03d",
            seconds / 3600, (seconds % 3600) / 60, seconds % 60, ms % 1000
        )
    }

    /** Returns a description of where the file went. */
    suspend fun save(context: Context, projectName: String, segments: List<CaptionSegment>): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val base = projectName.substringBeforeLast('.')
                    .replace(Regex("[\\/:*?\"<>|]"), "_")
                    .ifBlank { "captions" }
                val fileName = "$base.srt"
                val bytes = toSrt(segments).toByteArray(Charsets.UTF_8)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/x-subrip")
                        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$FOLDER")
                    }
                    val resolver = context.contentResolver
                    val item = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IOException("Could not create a Downloads entry")
                    val output = resolver.openOutputStream(item)
                        ?: throw IOException("Could not open $item")
                    output.use { it.write(bytes) }
                    "Downloads/$FOLDER"
                } else {
                    // Public Downloads needs a storage permission here, so use the app's own folder
                    val folder = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                        ?: throw IOException("No external storage")
                    val file = File(folder, fileName)
                    file.writeBytes(bytes)
                    file.absolutePath
                }
            }.onFailure { Log.e(TAG, "Could not save captions", it) }
        }
}
