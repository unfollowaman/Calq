package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

enum class AccentColorPreset(
    val displayName: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    CORAL_SLATE("Classic Coral", 0xFFE75A4D, 0xFF6B8FA7),
    COBALT_AMBER("Cobalt & Amber", 0xFF3A7BD5, 0xFFD9822B),
    EMERALD_CHARCOAL("Emerald Studio", 0xFF2E9E6E, 0xFF4F7CAC),
    TERRACOTTA_SAGE("Terracotta & Sage", 0xFFC85A32, 0xFF5D8A72),
    VIOLET_STEEL("Indigo & Steel", 0xFF6C5CE7, 0xFF547AA5)
}

data class UserPreferences(
    val isDarkTheme: Boolean = false,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val numberFormat: NumberFormatStyle = NumberFormatStyle.STANDARD,
    val isHapticsEnabled: Boolean = true,
    val isSoundEnabled: Boolean = true,
    val accentColor: AccentColorPreset = AccentColorPreset.CORAL_SLATE
)

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun setDarkTheme(enabled: Boolean)
    suspend fun setAngleUnit(unit: AngleUnit)
    suspend fun setNumberFormat(style: NumberFormatStyle)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setAccentColor(preset: AccentColorPreset)
}

private val Context.calqDataStore: DataStore<Preferences> by preferencesDataStore(name = "calq_preferences")

class DataStorePreferencesRepository(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

    constructor(context: Context) : this(context.applicationContext.calqDataStore)

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val NUMBER_FORMAT = stringPreferencesKey("number_format")
        val HAPTICS_ENABLED = booleanPreferencesKey("is_haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("is_sound_enabled")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
    }

    override val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
                angleUnit = prefs[Keys.ANGLE_UNIT]?.let { name ->
                    AngleUnit.entries.firstOrNull { it.name == name }
                } ?: AngleUnit.DEG,
                numberFormat = prefs[Keys.NUMBER_FORMAT]?.let { name ->
                    NumberFormatStyle.entries.firstOrNull { it.name == name }
                } ?: NumberFormatStyle.STANDARD,
                isHapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                isSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                accentColor = prefs[Keys.ACCENT_COLOR]?.let { name ->
                    AccentColorPreset.entries.firstOrNull { it.name == name }
                } ?: AccentColorPreset.CORAL_SLATE
            )
        }

    override suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    override suspend fun setAngleUnit(unit: AngleUnit) {
        dataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    override suspend fun setNumberFormat(style: NumberFormatStyle) {
        dataStore.edit { it[Keys.NUMBER_FORMAT] = style.name }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    override suspend fun setAccentColor(preset: AccentColorPreset) {
        dataStore.edit { it[Keys.ACCENT_COLOR] = preset.name }
    }
}

class InMemoryPreferencesRepository(
    initial: UserPreferences = UserPreferences()
) : PreferencesRepository {

    private val _prefs = MutableStateFlow(initial)
    override val userPreferences: Flow<UserPreferences> = _prefs.asStateFlow()

    override suspend fun setDarkTheme(enabled: Boolean) {
        _prefs.update { it.copy(isDarkTheme = enabled) }
    }

    override suspend fun setAngleUnit(unit: AngleUnit) {
        _prefs.update { it.copy(angleUnit = unit) }
    }

    override suspend fun setNumberFormat(style: NumberFormatStyle) {
        _prefs.update { it.copy(numberFormat = style) }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        _prefs.update { it.copy(isHapticsEnabled = enabled) }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        _prefs.update { it.copy(isSoundEnabled = enabled) }
    }

    override suspend fun setAccentColor(preset: AccentColorPreset) {
        _prefs.update { it.copy(accentColor = preset) }
    }
}
