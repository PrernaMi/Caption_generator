package com.prernamittal.captiongenerator.data.repositories

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.prernamittal.captiongenerator.domain.repositories.SettingsRepository
import com.prernamittal.captiongenerator.domain.repositories.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class DataStoreSettingsRepository(
    private val context: Context
) : SettingsRepository {

    private object PreferencesKeys {
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val DEFAULT_MODEL = stringPreferencesKey("default_model")
        val AUTO_HIGHLIGHT = booleanPreferencesKey("auto_highlight")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val MAX_LINES = intPreferencesKey("max_lines")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val EXPORT_RES = stringPreferencesKey("export_res")
        val DARK_THEME_ONLY = booleanPreferencesKey("dark_theme_only")
    }

    override fun getSettings(): Flow<UserSettings> {
        return context.dataStore.data.map { prefs ->
            UserSettings(
                defaultLanguageCode = prefs[PreferencesKeys.DEFAULT_LANGUAGE] ?: "en",
                defaultModelId = prefs[PreferencesKeys.DEFAULT_MODEL] ?: "whisper-tiny-en",
                autoHighlightWords = prefs[PreferencesKeys.AUTO_HIGHLIGHT] ?: true,
                highContrastCaptions = prefs[PreferencesKeys.HIGH_CONTRAST] ?: true,
                maxLinesPerCaption = prefs[PreferencesKeys.MAX_LINES] ?: 2,
                defaultFontSizeSp = prefs[PreferencesKeys.FONT_SIZE] ?: 22f,
                exportResolution = prefs[PreferencesKeys.EXPORT_RES] ?: "1080p",
                darkThemeOnly = prefs[PreferencesKeys.DARK_THEME_ONLY] ?: true
            )
        }
    }

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        context.dataStore.edit { prefs ->
            val current = UserSettings(
                defaultLanguageCode = prefs[PreferencesKeys.DEFAULT_LANGUAGE] ?: "en",
                defaultModelId = prefs[PreferencesKeys.DEFAULT_MODEL] ?: "whisper-tiny-en",
                autoHighlightWords = prefs[PreferencesKeys.AUTO_HIGHLIGHT] ?: true,
                highContrastCaptions = prefs[PreferencesKeys.HIGH_CONTRAST] ?: true,
                maxLinesPerCaption = prefs[PreferencesKeys.MAX_LINES] ?: 2,
                defaultFontSizeSp = prefs[PreferencesKeys.FONT_SIZE] ?: 22f,
                exportResolution = prefs[PreferencesKeys.EXPORT_RES] ?: "1080p",
                darkThemeOnly = prefs[PreferencesKeys.DARK_THEME_ONLY] ?: true
            )
            val updated = transform(current)
            prefs[PreferencesKeys.DEFAULT_LANGUAGE] = updated.defaultLanguageCode
            prefs[PreferencesKeys.DEFAULT_MODEL] = updated.defaultModelId
            prefs[PreferencesKeys.AUTO_HIGHLIGHT] = updated.autoHighlightWords
            prefs[PreferencesKeys.HIGH_CONTRAST] = updated.highContrastCaptions
            prefs[PreferencesKeys.MAX_LINES] = updated.maxLinesPerCaption
            prefs[PreferencesKeys.FONT_SIZE] = updated.defaultFontSizeSp
            prefs[PreferencesKeys.EXPORT_RES] = updated.exportResolution
            prefs[PreferencesKeys.DARK_THEME_ONLY] = updated.darkThemeOnly
        }
    }
}
