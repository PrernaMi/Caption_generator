package com.prernamittal.captiongenerator.ai.engine

import com.prernamittal.captiongenerator.domain.models.CaptionSegment

interface SpeechRecognitionEngine {
    fun isModelReady(modelId: String): Boolean
    suspend fun transcribeAudio(
        audioPath: String,
        modelId: String,
        onProgress: (Float) -> Unit
    ): Result<List<CaptionSegment>>
}
