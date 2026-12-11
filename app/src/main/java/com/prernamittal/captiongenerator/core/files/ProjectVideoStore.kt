package com.prernamittal.captiongenerator.core.files

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Keeps the app's own copy of each project's video. Access to a picked gallery video is temporary,
 * so a project that only remembered the picker Uri could not be reopened later.
 */
class ProjectVideoStore(private val context: Context) {

    // Outside Auto Backup: videos are far larger than the backup quota
    private val directory: File
        get() = File(context.noBackupFilesDir, "videos").apply { mkdirs() }

    private fun fileFor(projectId: String) = File(directory, "$projectId.mp4")

    /**
     * Returns the Uri the project should store: the app's copy of [sourceUri], or [sourceUri]
     * unchanged if it is not a gallery Uri or cannot be copied.
     */
    suspend fun keep(projectId: String, sourceUri: String): String = withContext(Dispatchers.IO) {
        val uri = Uri.parse(sourceUri)
        if (uri.scheme != "content") return@withContext sourceUri

        val target = fileFor(projectId)
        val partial = File(directory, "$projectId.part")
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("No stream for $uri")
            input.use { source -> partial.outputStream().use { source.copyTo(it) } }
            if (!partial.renameTo(target)) throw IOException("Could not move video into place")
            Uri.fromFile(target).toString()
        } catch (e: Exception) {
            Log.w(TAG, "Could not keep a copy of the video for $projectId", e)
            partial.delete()
            sourceUri
        }
    }

    suspend fun delete(projectId: String) = withContext(Dispatchers.IO) {
        fileFor(projectId).delete()
        Unit
    }

    private companion object {
        const val TAG = "ProjectVideoStore"
    }
}
