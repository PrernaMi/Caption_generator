package com.example.offlinecaption.media.audio

interface AudioExtractor {
    suspend fun extractAudio(
        videoUri: String,
        outputWavPath: String,
        sampleRate: Int = 16000,
        channels: Int = 1
    ): Result<String>
}
