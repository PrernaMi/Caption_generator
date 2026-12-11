package com.prernamittal.captiongenerator.core.files

import android.content.Context
import java.io.File

data class StorageBreakdown(
    val modelsSizeBytes: Long,
    val cacheSizeBytes: Long,
    val exportsSizeBytes: Long,
    val totalAppSizeBytes: Long
)

class StorageManager(private val context: Context) {

    fun getStorageBreakdown(): StorageBreakdown {
        val modelsDir = File(context.filesDir, "models")
        val cacheDir = context.cacheDir
        val exportsDir = File(context.filesDir, "exports")

        val modelsSize = getDirSize(modelsDir)
        val cacheSize = getDirSize(cacheDir)
        val exportsSize = getDirSize(exportsDir)

        return StorageBreakdown(
            modelsSizeBytes = modelsSize,
            cacheSizeBytes = cacheSize,
            exportsSizeBytes = exportsSize,
            totalAppSizeBytes = modelsSize + cacheSize + exportsSize
        )
    }

    fun clearTemporaryCache(): Long {
        val cacheDir = context.cacheDir
        val deletedBytes = getDirSize(cacheDir)
        cacheDir.deleteRecursively()
        cacheDir.mkdirs()
        return deletedBytes
    }

    private fun getDirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var bytes = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) {
                bytes += file.length()
            }
        }
        return bytes
    }
}
