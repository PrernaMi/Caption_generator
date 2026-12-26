package com.prernamittal.captiongenerator.core.files

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.prernamittal.captiongenerator.domain.models.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Keeps the app's own copy of the sound files added to a project. Access to a picked file is
 * temporary, so a project that only remembered the picker Uri could not play it later.
 */
class ProjectAudioStore(private val context: Context) {

    enum class Slot { VOICE_OVER, MUSIC }

    // Outside Auto Backup, like the project videos
    private val directory: File
        get() = File(context.noBackupFilesDir, "audio").apply { mkdirs() }

    private fun prefix(projectId: String, slot: Slot) = "${projectId}_${slot.name.lowercase()}"

    /** Copies the picked file and returns the track to store, or null if it cannot be read. */
    suspend fun keep(projectId: String, slot: Slot, picked: Uri): AudioTrack? = withContext(Dispatchers.IO) {
        val name = displayName(picked)
        // Earlier picks are kept until the project is deleted, so undo can bring them back
        val target = File(directory, "${prefix(projectId, slot)}_${System.currentTimeMillis()}")
        try {
            val input = context.contentResolver.openInputStream(picked) ?: throw IOException("No stream for $picked")
            input.use { source -> target.outputStream().use { source.copyTo(it) } }
            if (target.length() == 0L) throw IOException("Empty file")
            AudioTrack(uri = Uri.fromFile(target).toString(), name = name)
        } catch (e: Exception) {
            Log.w(TAG, "Could not keep a copy of the audio", e)
            target.delete()
            null
        }
    }

    suspend fun deleteAll(projectId: String) = withContext(Dispatchers.IO) {
        directory.listFiles { file -> file.name.startsWith("${projectId}_") }?.forEach { it.delete() }
        Unit
    }

    private fun displayName(uri: Uri): String {
        val fromProvider = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return fromProvider?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "Audio"
    }

    private companion object {
        const val TAG = "ProjectAudioStore"
    }
}
