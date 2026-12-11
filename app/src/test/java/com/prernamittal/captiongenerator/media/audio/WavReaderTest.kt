package com.prernamittal.captiongenerator.media.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavReaderTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `readWav parses valid 16kHz mono 16-bit PCM WAV successfully`() {
        val sampleRate = 16000
        val numSamples = 1600 // 0.1 seconds
        val wavFile = createMockPcmWav(
            sampleRate = sampleRate,
            numChannels = 1,
            numSamples = numSamples,
            bitsPerSample = 16
        )

        val result = WavReader.readWav(wavFile)

        assertNotNull(result)
        assertEquals(sampleRate, result.sampleRate)
        assertEquals(1, result.numChannels)
        assertEquals(numSamples, result.samples.size)
        assertEquals(100L, result.durationMs) // 1600 / 16000 * 1000 = 100ms
        assertTrue("Normalized samples must be in [-1.0, 1.0]", result.samples.all { it in -1.0f..1.0f })
    }

    @Test
    fun `readWav handles custom metadata chunks like LIST and JUNK from ffmpeg`() {
        val sampleRate = 16000
        val numSamples = 800 // 50ms
        val wavFile = createWavWithMetadataChunks(
            sampleRate = sampleRate,
            numSamples = numSamples
        )

        val result = WavReader.readWav(wavFile)

        assertNotNull(result)
        assertEquals(sampleRate, result.sampleRate)
        assertEquals(numSamples, result.samples.size)
        assertEquals(50L, result.durationMs)
    }

    @Test
    fun `readWav downmixes stereo audio to mono`() {
        val sampleRate = 16000
        val frames = 1000
        val wavFile = createMockPcmWav(
            sampleRate = sampleRate,
            numChannels = 2,
            numSamples = frames,
            bitsPerSample = 16
        )

        val result = WavReader.readWav(wavFile)

        assertEquals(1, result.numChannels)
        assertEquals(frames, result.samples.size)
    }

    @Test(expected = IOException::class)
    fun `readWav throws IOException on non-existent file`() {
        WavReader.readWav(File(tempFolder.root, "does_not_exist.wav"))
    }

    @Test
    fun `readWav throws IOException on corrupted WAV header`() {
        val badFile = tempFolder.newFile("corrupt.wav")
        badFile.writeBytes(ByteArray(50) { 0 })

        try {
            WavReader.readWav(badFile)
            fail("Expected IOException on invalid header")
        } catch (e: IOException) {
            assertTrue(e.message?.contains("missing RIFF header") == true)
        }
    }

    private fun createMockPcmWav(
        sampleRate: Int,
        numChannels: Int,
        numSamples: Int,
        bitsPerSample: Int
    ): File {
        val file = tempFolder.newFile("test_${System.currentTimeMillis()}.wav")
        val bytesPerSample = bitsPerSample / 8
        val dataSize = numSamples * numChannels * bytesPerSample
        val totalFileSize = 36 + dataSize

        FileOutputStream(file).use { fos ->
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            header.put("RIFF".toByteArray(Charsets.US_ASCII))
            header.putInt(totalFileSize)
            header.put("WAVE".toByteArray(Charsets.US_ASCII))

            header.put("fmt ".toByteArray(Charsets.US_ASCII))
            header.putInt(16) // fmt subchunk size
            header.putShort(1) // PCM format
            header.putShort(numChannels.toShort())
            header.putInt(sampleRate)
            header.putInt(sampleRate * numChannels * bytesPerSample) // byte rate
            header.putShort((numChannels * bytesPerSample).toShort()) // block align
            header.putShort(bitsPerSample.toShort())

            header.put("data".toByteArray(Charsets.US_ASCII))
            header.putInt(dataSize)

            fos.write(header.array())

            // Write test audio samples (sine wave or simple pattern)
            val audioData = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until numSamples) {
                val value = (10000 * Math.sin(2.0 * Math.PI * i / 20.0)).toInt().toShort()
                for (ch in 0 until numChannels) {
                    audioData.putShort(value)
                }
            }
            fos.write(audioData.array())
        }
        return file
    }

    private fun createWavWithMetadataChunks(sampleRate: Int, numSamples: Int): File {
        val file = tempFolder.newFile("test_metadata_${System.currentTimeMillis()}.wav")
        val dataSize = numSamples * 2
        val junkText = "FFmpeg metadata padding and comments"
        val junkBytes = junkText.toByteArray(Charsets.US_ASCII)

        FileOutputStream(file).use { fos ->
            val bb = ByteBuffer.allocate(256).order(ByteOrder.LITTLE_ENDIAN)
            bb.put("RIFF".toByteArray(Charsets.US_ASCII))
            bb.putInt(36 + dataSize + 8 + junkBytes.size)
            bb.put("WAVE".toByteArray(Charsets.US_ASCII))

            // LIST metadata chunk placed before fmt
            bb.put("LIST".toByteArray(Charsets.US_ASCII))
            bb.putInt(junkBytes.size)
            bb.put(junkBytes)

            // fmt chunk
            bb.put("fmt ".toByteArray(Charsets.US_ASCII))
            bb.putInt(16)
            bb.putShort(1)
            bb.putShort(1) // Mono
            bb.putInt(sampleRate)
            bb.putInt(sampleRate * 2)
            bb.putShort(2)
            bb.putShort(16)

            // data chunk
            bb.put("data".toByteArray(Charsets.US_ASCII))
            bb.putInt(dataSize)

            fos.write(bb.array(), 0, bb.position())

            val audioData = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until numSamples) {
                audioData.putShort(5000)
            }
            fos.write(audioData.array())
        }
        return file
    }
}
