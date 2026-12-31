package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

enum class AccentColorPreset(
    val displayName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long = primaryHex,
    val darkPrimaryHex: Long = primaryHex,
    val onDarkPrimaryHex: Long = 0xFF141413,
    val lightContainerHex: Long = 0xFFFFEDEC,
    val onLightContainerHex: Long = 0xFF680013,
    val darkContainerHex: Long = 0xFF5C101B,
    val onDarkContainerHex: Long = 0xFFFFDAD9,
    val darkSecondaryHex: Long = 0xFF7AA2FF,
    val onDarkSecondaryHex: Long = 0xFF0A1E52,
    val lightSecondaryContainerHex: Long = 0xFFE8EEFF,
    val onLightSecondaryContainerHex: Long = 0xFF0F296B,
    val darkSecondaryContainerHex: Long = 0xFF1B3370,
    val onDarkSecondaryContainerHex: Long = 0xFFDCE5FF
) {
    CORAL_SLATE(
        displayName = "CALQ Red",
        primaryHex = 0xFFC91F30,
        secondaryHex = 0xFF2B59C3,
        accentHex = 0xFFF43F50,
        darkPrimaryHex = 0xFFFF5A68,
        onDarkPrimaryHex = 0xFF2B0005,
        lightContainerHex = 0xFFFFEDEC,
        onLightContainerHex = 0xFF680013,
        darkContainerHex = 0xFF5C101B,
        onDarkContainerHex = 0xFFFFDAD9,
        darkSecondaryHex = 0xFF7AA2FF,
        onDarkSecondaryHex = 0xFF0A1E52,
        lightSecondaryContainerHex = 0xFFE8EEFF,
        onLightSecondaryContainerHex = 0xFF0F296B,
        darkSecondaryContainerHex = 0xFF1B3370,
        onDarkSecondaryContainerHex = 0xFFDCE5FF
    ),
    COBALT_AMBER(
        displayName = "Cobalt Blue",
        primaryHex = 0xFF2B59C3,
        secondaryHex = 0xFF007A63,
        accentHex = 0xFF2B59C3,
        darkPrimaryHex = 0xFF7AA2FF,
        onDarkPrimaryHex = 0xFF0A1E52,
        lightContainerHex = 0xFFE8EEFF,
        onLightContainerHex = 0xFF0F296B,
        darkContainerHex = 0xFF1B3370,
        onDarkContainerHex = 0xFFDCE5FF,
        darkSecondaryHex = 0xFF47BE9D,
        onDarkSecondaryHex = 0xFF002920,
        lightSecondaryContainerHex = 0xFFE0F5F0,
        onLightSecondaryContainerHex = 0xFF00382B,
        darkSecondaryContainerHex = 0xFF004D3C,
        onDarkSecondaryContainerHex = 0xFFBAFFE6
    ),
    EMERALD_CHARCOAL(
        displayName = "Emerald Teal",
        primaryHex = 0xFF007A63,
        secondaryHex = 0xFF2B59C3,
        accentHex = 0xFF007A63,
        darkPrimaryHex = 0xFF47BE9D,
        onDarkPrimaryHex = 0xFF002920,
        lightContainerHex = 0xFFE0F5F0,
        onLightContainerHex = 0xFF00382B,
        darkContainerHex = 0xFF004D3C,
        onDarkContainerHex = 0xFFBAFFE6,
        darkSecondaryHex = 0xFF7AA2FF,
        onDarkSecondaryHex = 0xFF0A1E52,
        lightSecondaryContainerHex = 0xFFE8EEFF,
        onLightSecondaryContainerHex = 0xFF0F296B,
        darkSecondaryContainerHex = 0xFF1B3370,
        onDarkSecondaryContainerHex = 0xFFDCE5FF
    ),
    TERRACOTTA_SAGE(
        displayName = "Terracotta Rust",
        primaryHex = 0xFFB84A24,
        secondaryHex = 0xFF007A63,
        accentHex = 0xFFD95B30,
        darkPrimaryHex = 0xFFFF8A61,
        onDarkPrimaryHex = 0xFF3B1103,
        lightContainerHex = 0xFFFFEBE3,
        onLightContainerHex = 0xFF521805,
        darkContainerHex = 0xFF6E270E,
        onDarkContainerHex = 0xFFFFE0D4,
        darkSecondaryHex = 0xFF47BE9D,
        onDarkSecondaryHex = 0xFF002920,
        lightSecondaryContainerHex = 0xFFE0F5F0,
        onLightSecondaryContainerHex = 0xFF00382B,
        darkSecondaryContainerHex = 0xFF004D3C,
        onDarkSecondaryContainerHex = 0xFFBAFFE6
    ),
    VIOLET_STEEL(
        displayName = "Studio Indigo",
        primaryHex = 0xFF5847C2,
        secondaryHex = 0xFF007A63,
        accentHex = 0xFF6C5CE7,
        darkPrimaryHex = 0xFFA294FF,
        onDarkPrimaryHex = 0xFF1B0F5C,
        lightContainerHex = 0xFFECE9FF,
        onLightContainerHex = 0xFF211369,
        darkContainerHex = 0xFF342785,
        onDarkContainerHex = 0xFFE5E0FF,
        darkSecondaryHex = 0xFF47BE9D,
        onDarkSecondaryHex = 0xFF002920,
        lightSecondaryContainerHex = 0xFFE0F5F0,
        onLightSecondaryContainerHex = 0xFF00382B,
        darkSecondaryContainerHex = 0xFF004D3C,
        onDarkSecondaryContainerHex = 0xFFBAFFE6
    )
}

enum class AppThemeMode(
    val displayName: String,
    val subtitle: String
) {
    LIGHT("Light", "Warm paper light surfaces"),
    DARK("Dark", "Warm charcoal dark surfaces"),
    SYSTEM("System", "Follows Android system theme");

    fun resolveDarkTheme(systemInDarkTheme: Boolean): Boolean = when (this) {
        LIGHT -> false
        DARK -> true
        SYSTEM -> systemInDarkTheme
    }
}

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val numberFormat: NumberFormatStyle = NumberFormatStyle.STANDARD,
    val isHapticsEnabled: Boolean = true,
    val isSoundEnabled: Boolean = false,
    val accentColor: AccentColorPreset = AccentColorPreset.CORAL_SLATE,
    val runnerHighScore: Int = 0,
    val isScientificMode: Boolean = false
) {
    /** Backward-compatible convenience property reflecting explicit dark selection. */
    val isDarkTheme: Boolean
        get() = themeMode == AppThemeMode.DARK
}

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun setDarkTheme(enabled: Boolean)
    suspend fun setAngleUnit(unit: AngleUnit)
    suspend fun setNumberFormat(style: NumberFormatStyle)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setAccentColor(preset: AccentColorPreset)
    suspend fun setRunnerHighScore(score: Int)
    suspend fun setScientificMode(enabled: Boolean) {}
}

private val Context.calqDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calq_preferences",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class DataStorePreferencesRepository(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

    constructor(context: Context) : this(context.applicationContext.calqDataStore)

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val NUMBER_FORMAT = stringPreferencesKey("number_format")
        val HAPTICS_ENABLED = booleanPreferencesKey("is_haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("is_sound_enabled")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val RUNNER_HIGH_SCORE = intPreferencesKey("runner_high_score")
        val SCIENTIFIC_MODE = booleanPreferencesKey("is_scientific_mode")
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
            val resolvedThemeMode = prefs[Keys.THEME_MODE]?.let { name ->
                AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: prefs[Keys.DARK_THEME]?.let { legacyDark ->
                // Seamless backward-compatible migration of legacy boolean dark-theme preference
                if (legacyDark) AppThemeMode.DARK else AppThemeMode.LIGHT
            } ?: AppThemeMode.SYSTEM

            UserPreferences(
                themeMode = resolvedThemeMode,
                angleUnit = prefs[Keys.ANGLE_UNIT]?.let { name ->
                    AngleUnit.entries.firstOrNull { it.name == name }
                } ?: AngleUnit.DEG,
                numberFormat = prefs[Keys.NUMBER_FORMAT]?.let { name ->
                    NumberFormatStyle.entries.firstOrNull { it.name == name }
                } ?: NumberFormatStyle.STANDARD,
                isHapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                isSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
                accentColor = prefs[Keys.ACCENT_COLOR]?.let { name ->
                    AccentColorPreset.entries.firstOrNull { it.name == name }
                } ?: AccentColorPreset.CORAL_SLATE,
                runnerHighScore = (prefs[Keys.RUNNER_HIGH_SCORE] ?: 0).coerceAtLeast(0),
                isScientificMode = prefs[Keys.SCIENTIFIC_MODE] ?: false
            )
        }
        .distinctUntilChanged()

    override suspend fun setThemeMode(mode: AppThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
            when (mode) {
                AppThemeMode.DARK -> prefs[Keys.DARK_THEME] = true
                AppThemeMode.LIGHT -> prefs[Keys.DARK_THEME] = false
                AppThemeMode.SYSTEM -> prefs.remove(Keys.DARK_THEME)
            }
        }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        setThemeMode(if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT)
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

    override suspend fun setRunnerHighScore(score: Int) {
        val sanitized = score.coerceAtLeast(0)
        dataStore.edit { prefs ->
            val current = prefs[Keys.RUNNER_HIGH_SCORE] ?: 0
            if (sanitized > current) {
                prefs[Keys.RUNNER_HIGH_SCORE] = sanitized
            }
        }
    }

    override suspend fun setScientificMode(enabled: Boolean) {
        dataStore.edit { it[Keys.SCIENTIFIC_MODE] = enabled }
    }
}

class InMemoryPreferencesRepository(
    initial: UserPreferences = UserPreferences()
) : PreferencesRepository {

    private val _prefs = MutableStateFlow(initial)
    override val userPreferences: Flow<UserPreferences> = _prefs.asStateFlow()

    override suspend fun setThemeMode(mode: AppThemeMode) {
        _prefs.update { it.copy(themeMode = mode) }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        setThemeMode(if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT)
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

    override suspend fun setRunnerHighScore(score: Int) {
        val sanitized = score.coerceAtLeast(0)
        _prefs.update { current ->
            if (sanitized > current.runnerHighScore) current.copy(runnerHighScore = sanitized) else current
        }
    }

    override suspend fun setScientificMode(enabled: Boolean) {
        _prefs.update { it.copy(isScientificMode = enabled) }
    }
}
