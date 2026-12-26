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

/** Saves captions as a subtitle or text file the user can find in Downloads. */
object CaptionFileSaver {

    private const val TAG = "CaptionFileSaver"
    private const val FOLDER = "OfflineCaptions"

    /** Returns a description of where the file went. */
    suspend fun save(
        context: Context,
        projectName: String,
        segments: List<CaptionSegment>,
        format: SubtitleFormat = SubtitleFormat.SRT,
        offsetMs: Long = 0L,
        useTranslation: Boolean = false
    ): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val base = projectName.substringBeforeLast('.')
                    .replace(Regex("[\\/:*?\"<>|]"), "_")
                    .ifBlank { "captions" }
                val fileName = "$base.${format.extension}"
                val bytes = SubtitleFormats.write(format, segments, offsetMs, useTranslation).toByteArray(Charsets.UTF_8)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, format.mimeType)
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
