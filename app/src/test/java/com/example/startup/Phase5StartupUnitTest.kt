package com.example.startup

import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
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
class Phase5StartupUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun settingsViewModel_delayedPreferences_blocksUntilReadyThenAppliesSavedThemeAndAccent() = runTest {
        val stream = MutableSharedFlow<UserPreferences>(replay = 0)
        val repo = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = stream
            override suspend fun setThemeMode(mode: AppThemeMode) = Unit
            override suspend fun setDarkTheme(enabled: Boolean) = Unit
            override suspend fun setAngleUnit(unit: AngleUnit) = Unit
            override suspend fun setNumberFormat(style: NumberFormatStyle) = Unit
            override suspend fun setHapticsEnabled(enabled: Boolean) = Unit
            override suspend fun setSoundEnabled(enabled: Boolean) = Unit
            override suspend fun setAccentColor(preset: AccentColorPreset) = Unit
            override suspend fun setRunnerHighScore(score: Int) = Unit
        }

        val vm = SettingsViewModel(repo)
        testScheduler.runCurrent()
        assertFalse("Startup gate must stay closed before first preferences emission", vm.startupState.value.isLoaded)

        val expected = UserPreferences(
            themeMode = AppThemeMode.DARK,
            accentColor = AccentColorPreset.COBALT_AMBER
        )
        stream.emit(expected)
        advanceUntilIdle()

        assertTrue(vm.startupState.value.isLoaded)
        assertEquals(expected, vm.startupState.value.preferences)
        assertEquals(expected, vm.preferences.value)
    }

    @Test
    fun settingsViewModel_repositoryFailure_releasesSplashGateWithDefaultPreferences() = runTest {
        val failingRepo = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = flow {
                throw IllegalStateException("Simulated DataStore read failure")
            }
            override suspend fun setThemeMode(mode: AppThemeMode) = Unit
            override suspend fun setDarkTheme(enabled: Boolean) = Unit
            override suspend fun setAngleUnit(unit: AngleUnit) = Unit
            override suspend fun setNumberFormat(style: NumberFormatStyle) = Unit
            override suspend fun setHapticsEnabled(enabled: Boolean) = Unit
            override suspend fun setSoundEnabled(enabled: Boolean) = Unit
            override suspend fun setAccentColor(preset: AccentColorPreset) = Unit
            override suspend fun setRunnerHighScore(score: Int) = Unit
        }

        val vm = SettingsViewModel(failingRepo)
        advanceUntilIdle()

        assertTrue("Splash gate must release cleanly on storage error rather than hanging", vm.startupState.value.isLoaded)
        assertEquals(UserPreferences(), vm.startupState.value.preferences)
    }

    @Test
    fun appThemeMode_resolveDarkTheme_respectsSystemChanges() = runTest {
        val inMemory = InMemoryPreferencesRepository(UserPreferences())
        val vm = SettingsViewModel(inMemory)
        advanceUntilIdle()

        assertTrue(vm.startupState.value.isLoaded)
        assertEquals(AppThemeMode.SYSTEM, vm.startupState.value.preferences.themeMode)
        assertEquals(AccentColorPreset.CORAL_SLATE, vm.startupState.value.preferences.accentColor)

        assertFalse(AppThemeMode.SYSTEM.resolveDarkTheme(systemInDarkTheme = false))
        assertTrue(AppThemeMode.SYSTEM.resolveDarkTheme(systemInDarkTheme = true))
        assertFalse(AppThemeMode.LIGHT.resolveDarkTheme(systemInDarkTheme = true))
        assertTrue(AppThemeMode.DARK.resolveDarkTheme(systemInDarkTheme = false))
    }
}
