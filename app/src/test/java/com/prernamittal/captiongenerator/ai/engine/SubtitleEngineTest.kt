package com.prernamittal.captiongenerator.ai.engine

import com.k2fsa.sherpa.onnx.OfflineRecognizerResult
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class SubtitleEngineTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `resolveModelManifest detects NeMo CTC model files correctly`() {
        val modelDir = tempFolder.newFolder("indic_conformer_int8")
        File(modelDir, "tokens.txt").writeText("<blk> 0\n<unk> 1\nhello 2\nworld 3\n")
        File(modelDir, "model.int8.onnx").writeBytes(ByteArray(100))

        val manifest = SubtitleEngine.resolveModelManifest(modelDir)

        assertEquals(ModelArchitecture.NEMO_CTC, manifest.architecture)
        assertEquals("tokens.txt", manifest.tokensFile.name)
        assertEquals("model.int8.onnx", manifest.nemoModelFile?.name)
    }

    @Test
    fun `resolveModelManifest detects models located in nested subdirectories`() {
        val rootDir = tempFolder.newFolder("models_root")
        val innerDir = File(rootDir, "sherpa-onnx-indic-conformer-hindi-2024-05-08").apply { mkdirs() }
        File(innerDir, "tokens.txt").writeText("a 0\nb 1\n")
        File(innerDir, "model.onnx").writeBytes(ByteArray(100))

        val manifest = SubtitleEngine.resolveModelManifest(rootDir)

        assertEquals(ModelArchitecture.NEMO_CTC, manifest.architecture)
        assertEquals("tokens.txt", manifest.tokensFile.name)
        assertEquals("model.onnx", manifest.nemoModelFile?.name)
    }

    @Test
    fun `resolveModelManifest detects Transducer architecture when encoder decoder joiner present`() {
        val modelDir = tempFolder.newFolder("transducer_model")
        File(modelDir, "tokens.txt").writeText("a 0\n")
        File(modelDir, "encoder.onnx").writeBytes(ByteArray(50))
        File(modelDir, "decoder.onnx").writeBytes(ByteArray(50))
        File(modelDir, "joiner.onnx").writeBytes(ByteArray(50))

        val manifest = SubtitleEngine.resolveModelManifest(modelDir)

        assertEquals(ModelArchitecture.TRANSDUCER, manifest.architecture)
        assertNotNull(manifest.encoderFile)
        assertNotNull(manifest.decoderFile)
        assertNotNull(manifest.joinerFile)
    }

    @Test(expected = FileNotFoundException::class)
    fun `resolveModelManifest throws FileNotFoundException when tokens missing`() {
        val emptyDir = tempFolder.newFolder("empty_model")
        File(emptyDir, "model.onnx").writeBytes(ByteArray(10))
        SubtitleEngine.resolveModelManifest(emptyDir)
    }

    @Test
    fun `generateCaptions runs inference and returns fullText with word and token timestamps`() = runBlocking {
        val audioFile = createTestWavFile(durationMs = 2000L)
        val mockBackend = FakeRecognizerBackend(
            fakeText = "hello world offline subtitle",
            fakeTokens = arrayOf(" ", "hello", " ", "world", " ", "offline", " ", "subtitle"),
            fakeTimestamps = floatArrayOf(0.1f, 0.2f, 0.6f, 0.7f, 1.1f, 1.2f, 1.6f, 1.7f),
            fakeDurations = floatArrayOf(0.1f, 0.35f, 0.1f, 0.35f, 0.1f, 0.35f, 0.1f, 0.35f)
        )

        val engine = SubtitleEngine(
            modelDir = tempFolder.root,
            customBackendProvider = { mockBackend }
        )

        val result = engine.generateCaptions(audioFile.absolutePath)

        assertEquals("hello world offline subtitle", result.fullText)
        assertEquals(4, result.words.size)
        assertEquals("hello", result.words[0].word)
        assertEquals("world", result.words[1].word)
        assertEquals("offline", result.words[2].word)
        assertEquals("subtitle", result.words[3].word)

        // Verify timestamps
        assertTrue("Start timestamp should be >= 0", result.words[0].startMs >= 0)
        assertTrue("End timestamp should be after start", result.words[0].endMs > result.words[0].startMs)
        assertTrue("Words should be chronologically ordered", result.words[1].startMs >= result.words[0].startMs)

        // Verify native stream was properly closed to prevent memory leaks
        assertTrue("Stream must be released after inference", mockBackend.lastStream?.isClosed == true)

        engine.release()
    }

    @Test
    fun `releasing engine prevents subsequent caption generation and frees backend`() = runBlocking {
        val audioFile = createTestWavFile(durationMs = 1000L)
        val mockBackend = FakeRecognizerBackend(
            fakeText = "test transcript",
            fakeTokens = arrayOf("test", "transcript"),
            fakeTimestamps = floatArrayOf(0.1f, 0.5f)
        )

        val engine = SubtitleEngine(
            modelDir = tempFolder.root,
            customBackendProvider = { mockBackend }
        )

        // First inference succeeds
        val result = engine.generateCaptions(audioFile.absolutePath)
        assertEquals("test transcript", result.fullText)

        // Release engine
        engine.release()
        assertTrue("Backend must be closed upon engine release", mockBackend.isClosed)

        // Second call must fail gracefully
        try {
            engine.generateCaptions(audioFile.absolutePath)
            fail("Expected IllegalStateException after release")
        } catch (e: IllegalStateException) {
            assertTrue(e.message?.contains("already been released") == true)
        }
    }

    @Test
    fun `stream is strictly released even if decode throws an exception`() = runBlocking {
        val audioFile = createTestWavFile(durationMs = 500L)
        val failingBackend = object : RecognizerBackend {
            var streamCreated: FakeStreamBackend? = null
            override fun createStream(): StreamBackend {
                val s = FakeStreamBackend()
                streamCreated = s
                return s
            }
            override fun decode(stream: StreamBackend) {
                throw RuntimeException("Simulated native decode failure")
            }
            override fun getResult(stream: StreamBackend): OfflineRecognizerResult {
                throw UnsupportedOperationException()
            }
            override fun close() {}
        }

        val engine = SubtitleEngine(
            modelDir = tempFolder.root,
            customBackendProvider = { failingBackend }
        )

        try {
            engine.generateCaptions(audioFile.absolutePath)
            fail("Expected RuntimeException")
        } catch (e: RuntimeException) {
            assertEquals("Simulated native decode failure", e.message)
        }

        // STREAM MUST BE CLOSED DESPITE EXCEPTION
        assertTrue(
            "Stream must be closed in finally block to prevent memory leak",
            failingBackend.streamCreated?.isClosed == true
        )

        engine.release()
    }

    @Test
    fun `release during active decode defers backend close until decode completes`() = runBlocking {
        val audioFile = createTestWavFile(durationMs = 500L)
        val decodeStarted = java.util.concurrent.CountDownLatch(1)
        val allowDecodeFinish = java.util.concurrent.CountDownLatch(1)
        var closedWhileDecoding = false
        var backendClosed = false

        val slowBackend = object : RecognizerBackend {
            @Volatile var isDecodingNow = false
            override fun createStream(): StreamBackend = FakeStreamBackend()
            override fun decode(stream: StreamBackend) {
                isDecodingNow = true
                decodeStarted.countDown()
                allowDecodeFinish.await(2, java.util.concurrent.TimeUnit.SECONDS)
                isDecodingNow = false
            }
            override fun getResult(stream: StreamBackend): OfflineRecognizerResult {
                return OfflineRecognizerResult("ok", arrayOf("ok"), floatArrayOf(0f), "", "", "", floatArrayOf())
            }
            override fun close() {
                if (isDecodingNow) closedWhileDecoding = true
                backendClosed = true
            }
        }

        val engine = SubtitleEngine(
            modelDir = tempFolder.root,
            customBackendProvider = { slowBackend }
        )

        val job = launch(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { engine.generateCaptions(audioFile.absolutePath) }
        }

        assertTrue(decodeStarted.await(2, java.util.concurrent.TimeUnit.SECONDS))
        engine.release()
        assertFalse("Backend must NOT be closed while decode is still active", backendClosed)
        allowDecodeFinish.countDown()
        job.join()

        assertFalse("Backend must never close concurrently during decode", closedWhileDecoding)
        assertTrue("Backend must be closed after active decode finishes", backendClosed)
    }

    @Test
    fun `toCaptionSegments groups words into timed segments for video overlay`() {
        val subtitleResult = SubtitleResult(
            fullText = "First segment word one word two second segment word three",
            words = listOf(
                WordTimestamp("First", 0L, 200L),
                WordTimestamp("segment", 210L, 500L),
                WordTimestamp("word", 510L, 800L),
                WordTimestamp("one", 810L, 1100L),
                WordTimestamp("word", 1110L, 1400L),
                WordTimestamp("two", 1410L, 1700L),
                WordTimestamp("second", 1710L, 2000L)
            ),
            audioDurationMs = 2100L
        )

        val segments = subtitleResult.toCaptionSegments(maxWordsPerSegment = 3)

        assertEquals(3, segments.size)
        assertEquals("First segment word", segments[0].text)
        assertEquals(0L, segments[0].startMs)
        assertEquals(800L, segments[0].endMs)

        assertEquals("one word two", segments[1].text)
        assertEquals(810L, segments[1].startMs)
        assertEquals(1700L, segments[1].endMs)

        assertEquals("second", segments[2].text)
        assertEquals(1710L, segments[2].startMs)
        assertEquals(2000L, segments[2].endMs)
    }

    @Test
    fun `whisper supported languages contains hi and en and excludes hinglish directly`() {
        assertTrue(SubtitleEngine.SUPPORTED_WHISPER_LANGUAGES.contains("hi"))
        assertTrue(SubtitleEngine.SUPPORTED_WHISPER_LANGUAGES.contains("en"))
        assertFalse(SubtitleEngine.SUPPORTED_WHISPER_LANGUAGES.contains("hinglish"))
    }

    private fun createTestWavFile(durationMs: Long): File {
        val sampleRate = 16000
        val numSamples = ((durationMs * sampleRate) / 1000L).toInt()
        val dataSize = numSamples * 2
        val file = tempFolder.newFile("test_audio_${System.currentTimeMillis()}.wav")

        FileOutputStream(file).use { fos ->
            val bb = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            bb.put("RIFF".toByteArray(Charsets.US_ASCII))
            bb.putInt(36 + dataSize)
            bb.put("WAVE".toByteArray(Charsets.US_ASCII))
            bb.put("fmt ".toByteArray(Charsets.US_ASCII))
            bb.putInt(16)
            bb.putShort(1)
            bb.putShort(1) // Mono
            bb.putInt(sampleRate)
            bb.putInt(sampleRate * 2)
            bb.putShort(2)
            bb.putShort(16)
            bb.put("data".toByteArray(Charsets.US_ASCII))
            bb.putInt(dataSize)
            fos.write(bb.array())

            val pcm = ByteArray(dataSize) { 0 }
            fos.write(pcm)
        }
        return file
    }

    private class FakeStreamBackend : StreamBackend {
        var isClosed: Boolean = false
        val samplesReceived = mutableListOf<Float>()

        override fun acceptWaveform(samples: FloatArray, sampleRate: Int) {
            samplesReceived.addAll(samples.toList())
        }

        override fun close() {
            isClosed = true
        }
    }

    private class FakeRecognizerBackend(
        private val fakeText: String,
        private val fakeTokens: Array<String>,
        private val fakeTimestamps: FloatArray,
        private val fakeDurations: FloatArray = FloatArray(0)
    ) : RecognizerBackend {
        var isClosed: Boolean = false
        var lastStream: FakeStreamBackend? = null

        override fun createStream(): StreamBackend {
            val s = FakeStreamBackend()
            lastStream = s
            return s
        }

        override fun decode(stream: StreamBackend) {
            // no-op for mock
        }

        override fun getResult(stream: StreamBackend): OfflineRecognizerResult {
            return OfflineRecognizerResult(
                fakeText,
                fakeTokens,
                fakeTimestamps,
                "", // lang
                "", // emotion
                "", // event
                fakeDurations
            )
        }

        override fun close() {
            isClosed = true
        }
    }
}
