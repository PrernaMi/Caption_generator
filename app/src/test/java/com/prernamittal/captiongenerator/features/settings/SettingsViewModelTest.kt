package com.prernamittal.captiongenerator.features.settings

import com.prernamittal.captiongenerator.domain.repositories.SettingsRepository
import com.prernamittal.captiongenerator.domain.repositories.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeSettingsRepository : SettingsRepository {
        private val settingsFlow = MutableStateFlow(UserSettings())

        override fun getSettings(): Flow<UserSettings> = settingsFlow.asStateFlow()

        override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
            settingsFlow.value = transform(settingsFlow.value)
        }
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun toggleHighContrast_updatesSettingsState() = runTest {
        val repo = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.settings.collect()
        }

        advanceUntilIdle()
        assertTrue(viewModel.settings.value.highContrastCaptions)

        viewModel.toggleHighContrast(false)
        advanceUntilIdle()

        assertFalse(viewModel.settings.value.highContrastCaptions)
    }

    @Test
    fun updateFontSize_updatesSettingsValue() = runTest {
        val repo = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.settings.collect()
        }

        viewModel.updateFontSize(26f)
        advanceUntilIdle()

        assertEquals(26f, viewModel.settings.value.defaultFontSizeSp, 0.1f)
    }
}
