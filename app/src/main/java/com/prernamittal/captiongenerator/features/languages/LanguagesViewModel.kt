package com.prernamittal.captiongenerator.features.languages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.prernamittal.captiongenerator.domain.models.LanguageOption
import com.prernamittal.captiongenerator.domain.repositories.LanguageRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LanguagesUiState(
    val languages: List<LanguageOption> = emptyList(),
    val isLoading: Boolean = false
)

class LanguagesViewModel(
    private val languageRepository: LanguageRepository
) : ViewModel() {

    val uiState: StateFlow<LanguagesUiState> = languageRepository.getSupportedLanguages()
        .map { LanguagesUiState(languages = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LanguagesUiState(isLoading = true)
        )

    companion object {
        fun provideFactory(languageRepository: LanguageRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LanguagesViewModel(languageRepository) as T
                }
            }
    }
}
