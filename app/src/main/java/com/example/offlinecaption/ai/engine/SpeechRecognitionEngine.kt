package com.example.offlinecaption.ai.engine

import com.example.offlinecaption.domain.models.CaptionSegment

interface SpeechRecognitionEngine {
    fun isModelReady(modelId: String): Boolean
    suspend fun transcribeAudio(
        audioPath: String,
        modelId: String,
        onProgress: (Float) -> Unit
    ): Result<List<CaptionSegment>>
}
