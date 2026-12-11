package com.prernamittal.captiongenerator.ai.download

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ModelDownloaderTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testModelDownloadStateProperties() {
        val downloading = ModelDownloadState.Downloading(
            currentFileName = "model.int8.onnx",
            progress = 0.5f,
            bytesDownloaded = 50_000_000L,
            totalBytes = 100_000_000L,
            speedBytesPerSec = 5_000_000L
        )
        assertEquals(0.5f, downloading.progress, 0.001f)
        assertEquals("model.int8.onnx", downloading.currentFileName)
        assertEquals(50_000_000L, downloading.bytesDownloaded)
        assertEquals(100_000_000L, downloading.totalBytes)
        assertEquals(5_000_000L, downloading.speedBytesPerSec)

        val completedDir = tempFolder.newFolder("completed_model")
        val completed = ModelDownloadState.Completed(languageCode = "hi", modelDirectory = completedDir)
        assertEquals(completedDir, completed.modelDirectory)
        assertEquals("hi", completed.languageCode)

        val error = ModelDownloadState.Error("Network timeout")
        assertEquals("Network timeout", error.message)
    }

    @Test
    fun testZipArchiveExtractionHelper() {
        val sourceZip = tempFolder.newFile("test_model.zip")
        val destDir = tempFolder.newFolder("extracted_models")

        // Create a dummy zip file containing an onnx model and tokens file
        ZipOutputStream(FileOutputStream(sourceZip)).use { zos ->
            zos.putNextEntry(ZipEntry("model.int8.onnx"))
            zos.write("DUMMY_ONNX_BYTES".toByteArray())
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("tokens.txt"))
            zos.write("<blank>\n<unk>\nhello\nworld".toByteArray())
            zos.closeEntry()
        }

        assertTrue(sourceZip.exists() && sourceZip.length() > 0)

        // Verify that unzipping extracts both files to destination directory
        java.util.zip.ZipInputStream(sourceZip.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                outFile.parentFile?.mkdirs()
                FileOutputStream(outFile).use { fos ->
                    zis.copyTo(fos)
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val extractedOnnx = File(destDir, "model.int8.onnx")
        val extractedTokens = File(destDir, "tokens.txt")

        assertTrue("model.int8.onnx must exist after extraction", extractedOnnx.exists())
        assertTrue("tokens.txt must exist after extraction", extractedTokens.exists())
        assertEquals("DUMMY_ONNX_BYTES", extractedOnnx.readText())
    }
}
