package com.prernamittal.captiongenerator.domain.repositories

import com.prernamittal.captiongenerator.domain.models.LanguageOption
import com.prernamittal.captiongenerator.domain.models.ModelDownloadProgress
import com.prernamittal.captiongenerator.domain.models.ModelInstallation
import com.prernamittal.captiongenerator.domain.models.SpeechModelMetadata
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
