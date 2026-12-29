package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StartupPreferencesSnapshot(
    val preferences: UserPreferences = UserPreferences(),
    val isLoaded: Boolean = false
)

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _startupState = MutableStateFlow(StartupPreferencesSnapshot())
    val startupState: StateFlow<StartupPreferencesSnapshot> = _startupState.asStateFlow()

    private val _preferences = MutableStateFlow(UserPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                preferencesRepository.userPreferences.collect { loadedPrefs ->
                    _preferences.value = loadedPrefs
                    _startupState.value = StartupPreferencesSnapshot(
                        preferences = loadedPrefs,
                        isLoaded = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _startupState.value = StartupPreferencesSnapshot(
                    preferences = _preferences.value,
                    isLoaded = true
                )
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkTheme(enabled) }
    }

    fun setAngleUnit(unit: AngleUnit) {
        viewModelScope.launch { preferencesRepository.setAngleUnit(unit) }
    }

    fun setNumberFormat(style: NumberFormatStyle) {
        viewModelScope.launch { preferencesRepository.setNumberFormat(style) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setAccentColor(preset: AccentColorPreset) {
        viewModelScope.launch { preferencesRepository.setAccentColor(preset) }
    }

    fun updateRunnerHighScore(score: Int) {
        viewModelScope.launch { preferencesRepository.setRunnerHighScore(score) }
    }
}
