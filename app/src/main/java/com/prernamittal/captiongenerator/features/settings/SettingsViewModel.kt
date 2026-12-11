package com.prernamittal.captiongenerator.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.prernamittal.captiongenerator.domain.repositories.SettingsRepository
import com.prernamittal.captiongenerator.domain.repositories.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.getSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    fun toggleHighContrast(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(highContrastCaptions = enabled) }
        }
    }

    fun toggleAutoHighlight(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(autoHighlightWords = enabled) }
        }
    }

    fun updateFontSize(sizeSp: Float) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(defaultFontSizeSp = sizeSp) }
        }
    }

    fun updateMaxLines(maxLines: Int) {
        viewModelScope.launch {
            settingsRepository.updateSettings { it.copy(maxLinesPerCaption = maxLines) }
        }
    }

    companion object {
        fun provideFactory(settingsRepository: SettingsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(settingsRepository) as T
                }
            }
    }
}
