package com.example.offlinecaption.domain.repositories

import com.example.offlinecaption.domain.models.LanguageOption
import com.example.offlinecaption.domain.models.ModelDownloadProgress
import com.example.offlinecaption.domain.models.ModelInstallation
import com.example.offlinecaption.domain.models.SpeechModelMetadata
import kotlinx.coroutines.flow.Flow

interface ModelRepository {
    fun getAvailableModels(): Flow<List<SpeechModelMetadata>>
    fun getInstallations(): Flow<List<ModelInstallation>>
    fun getDownloadProgress(): Flow<Map<String, ModelDownloadProgress>>
    suspend fun downloadModel(modelId: String): Result<Unit>
    suspend fun cancelDownload(modelId: String)
    suspend fun deleteModel(modelId: String): Result<Unit>
}

interface LanguageRepository {
    fun getSupportedLanguages(): Flow<List<LanguageOption>>
    suspend fun getLanguageByCode(code: String): LanguageOption?
}
