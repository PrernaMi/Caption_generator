package com.prernamittal.captiongenerator.features.modelmanager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.prernamittal.captiongenerator.domain.models.InstallationStatus
import com.prernamittal.captiongenerator.domain.models.ModelDownloadProgress
import com.prernamittal.captiongenerator.domain.models.ModelInstallation
import com.prernamittal.captiongenerator.domain.models.SpeechModelMetadata
import com.prernamittal.captiongenerator.domain.repositories.ModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ModelItemUiState(
    val metadata: SpeechModelMetadata,
    val installation: ModelInstallation?,
    val downloadProgress: ModelDownloadProgress?
)

data class ModelManagerUiState(
    val models: List<ModelItemUiState> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null
)

class ModelManagerViewModel(
    private val modelRepository: ModelRepository
) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ModelManagerUiState> = combine(
        modelRepository.getAvailableModels(),
        modelRepository.getInstallations(),
        modelRepository.getDownloadProgress(),
        _message
    ) { available, installations, progressMap, message ->
        val items = available.map { meta ->
            ModelItemUiState(
                metadata = meta,
                installation = installations.find { it.modelId == meta.id },
                downloadProgress = progressMap[meta.id]
            )
        }
        ModelManagerUiState(
            models = items,
            isLoading = false,
            message = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ModelManagerUiState(isLoading = true)
    )

    fun downloadModel(modelId: String) {
        viewModelScope.launch {
            val result = modelRepository.downloadModel(modelId)
            result.onSuccess {
                _message.value = "Queued model download: $modelId"
            }.onFailure {
                _message.value = "Download failed: ${it.message}"
            }
        }
    }

    fun deleteModel(modelId: String) {
        viewModelScope.launch {
            val result = modelRepository.deleteModel(modelId)
            result.onSuccess {
                _message.value = "Model deleted: $modelId"
            }.onFailure {
                _message.value = "Delete failed: ${it.message}"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        fun provideFactory(modelRepository: ModelRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ModelManagerViewModel(modelRepository) as T
                }
            }
    }
}
