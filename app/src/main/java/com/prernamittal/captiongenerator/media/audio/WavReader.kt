package com.prernamittal.captiongenerator.media.audio

import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Representation of decoded PCM audio data with sample rate, channels, and duration.
 */
data class WavAudioData(
    val samples: FloatArray,
    val sampleRate: Int,
    val numChannels: Int,
    val durationMs: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as WavAudioData
        return sampleRate == other.sampleRate &&
                numChannels == other.numChannels &&
                durationMs == other.durationMs &&
                samples.contentEquals(other.samples)
    }

    override fun hashCode(): Int {
        var result = samples.contentHashCode()
        result = 31 * result + sampleRate
        result = 31 * result + numChannels
        result = 31 * result + durationMs.hashCode()
        return result
    }
}

/**
 * Robust WAV file parser for offline speech recognition.
 *
 * Reads standard RIFF/WAVE PCM files, transparently skips non-audio chunks (such as LIST,
 * INFO, or JUNK emitted by FFmpeg), downmixes multichannel audio to mono, and normalizes
 * 16-bit linear PCM into `[-1.0f, 1.0f]` float samples required by Sherpa-ONNX.
 */
object WavReader {

    @Throws(IOException::class)
    fun readWav(file: File): WavAudioData {
        if (!file.exists()) {
            throw IOException("WAV file does not exist: ${file.absolutePath}")
        }
        if (file.length() < 44) {
            throw IOException("File too small to be a valid WAV (${file.length()} bytes)")
        }

        FileInputStream(file).use { fis ->
            BufferedInputStream(fis, 64 * 1024).use { bis ->
                // 1. Read RIFF/RIFX header (12 bytes)
                val header = ByteArray(12)
                readFully(bis, header)

                val riff = String(header, 0, 4, Charsets.US_ASCII)
                val wave = String(header, 8, 4, Charsets.US_ASCII)

                if (riff != "RIFF" && riff != "RIFX") {
                    throw IOException("Invalid WAV file: missing RIFF header (found '$riff')")
                }
                if (wave != "WAVE") {
                    throw IOException("Invalid WAV file: missing WAVE format (found '$wave')")
                }

                val byteOrder = if (riff == "RIFX") ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN

                var audioFormat = -1
                var numChannels = -1
                var sampleRate = -1
                var bitsPerSample = -1
                var samples: FloatArray? = null

                val chunkHeader = ByteArray(8)

                // 2. Iterate through subchunks until end of stream or "data" is consumed
                while (bis.read(chunkHeader) == 8) {
                    val chunkId = String(chunkHeader, 0, 4, Charsets.US_ASCII)
                    val chunkSize = ByteBuffer.wrap(chunkHeader, 4, 4).order(byteOrder).int.toLong() and 0xFFFFFFFFL

                    when (chunkId) {
                        "fmt " -> {
                            val fmtBytes = ByteArray(chunkSize.toInt())
                            readFully(bis, fmtBytes)
                            val bb = ByteBuffer.wrap(fmtBytes).order(byteOrder)

                            audioFormat = bb.short.toInt() and 0xFFFF
                            numChannels = bb.short.toInt() and 0xFFFF
                            sampleRate = bb.int
                            val byteRate = bb.int
                            val blockAlign = bb.short.toInt() and 0xFFFF
                            bitsPerSample = bb.short.toInt() and 0xFFFF

                            // Support uncompressed PCM (1) or IEEE float (3)
                            if (audioFormat != 1 && audioFormat != 3) {
                                throw IOException("Unsupported WAV audio format: $audioFormat (only PCM 1 is supported)")
                            }
                        }

                        "data" -> {
                            if (numChannels <= 0 || sampleRate <= 0 || bitsPerSample <= 0) {
                                throw IOException("Invalid WAV: 'data' chunk found before 'fmt ' chunk")
                            }

                            val bytesToRead = chunkSize.toInt()
                            val dataBytes = ByteArray(bytesToRead)
                            readFully(bis, dataBytes)

                            samples = decodePcmSamples(
                                dataBytes = dataBytes,
                                audioFormat = audioFormat,
                                numChannels = numChannels,
                                bitsPerSample = bitsPerSample,
                                byteOrder = byteOrder
                            )
                            break
                        }

                        else -> {
                            // Skip metadata chunks (e.g. LIST, INFO, JUNK)
                            var skipped = 0L
                            while (skipped < chunkSize) {
                                val s = bis.skip(chunkSize - skipped)
                                if (s <= 0) break
                                skipped += s
                            }
                            // WAV chunks with odd sizes include a 1-byte padding byte
                            if (chunkSize % 2L != 0L) {
                                bis.skip(1)
                            }
                        }
                    }
                }

                val finalSamples = samples
                    ?: throw IOException("No 'data' chunk found in WAV file: ${file.name}")

                val durationMs = if (sampleRate > 0) {
                    (finalSamples.size.toLong() * 1000L) / sampleRate
                } else 0L

                return WavAudioData(
                    samples = finalSamples,
                    sampleRate = sampleRate,
                    numChannels = 1, // Downmixed to mono
                    durationMs = durationMs
                )
            }
        }
    }

    private fun decodePcmSamples(
        dataBytes: ByteArray,
        audioFormat: Int,
        numChannels: Int,
        bitsPerSample: Int,
        byteOrder: ByteOrder
    ): FloatArray {
        val buffer = ByteBuffer.wrap(dataBytes).order(byteOrder)

        return when {
            audioFormat == 1 && bitsPerSample == 16 -> {
                val totalShorts = dataBytes.size / 2
                val totalFrames = totalShorts / numChannels
                val monoSamples = FloatArray(totalFrames)

                if (numChannels == 1) {
                    for (i in 0 until totalFrames) {
                        monoSamples[i] = buffer.short / 32768.0f
                    }
                } else {
                    for (i in 0 until totalFrames) {
                        var sum = 0f
                        for (ch in 0 until numChannels) {
                            sum += buffer.short / 32768.0f
                        }
                        monoSamples[i] = sum / numChannels
                    }
                }
                monoSamples
            }

            audioFormat == 1 && bitsPerSample == 8 -> {
                val totalFrames = dataBytes.size / numChannels
                val monoSamples = FloatArray(totalFrames)

                if (numChannels == 1) {
                    for (i in 0 until totalFrames) {
                        val uVal = buffer.get().toInt() and 0xFF
                        monoSamples[i] = (uVal - 128) / 128.0f
                    }
                } else {
                    for (i in 0 until totalFrames) {
                        var sum = 0f
                        for (ch in 0 until numChannels) {
                            val uVal = buffer.get().toInt() and 0xFF
                            sum += (uVal - 128) / 128.0f
                        }
                        monoSamples[i] = sum / numChannels
                    }
                }
                monoSamples
            }

            audioFormat == 3 && bitsPerSample == 32 -> {
                val totalFloats = dataBytes.size / 4
                val totalFrames = totalFloats / numChannels
                val monoSamples = FloatArray(totalFrames)

                if (numChannels == 1) {
                    for (i in 0 until totalFrames) {
                        monoSamples[i] = buffer.float
                    }
                } else {
                    for (i in 0 until totalFrames) {
                        var sum = 0f
                        for (ch in 0 until numChannels) {
                            sum += buffer.float
                        }
                        monoSamples[i] = sum / numChannels
                    }
                }
                monoSamples
            }

            else -> throw IOException("Unsupported PCM configuration: bitsPerSample=$bitsPerSample, format=$audioFormat")
        }
    }

    private fun readFully(bis: BufferedInputStream, buffer: ByteArray) {
        var offset = 0
        while (offset < buffer.size) {
            val count = bis.read(buffer, offset, buffer.size - offset)
            if (count < 0) {
                throw IOException("Unexpected end of WAV file")
            }
            offset += count
        }
    }
}
