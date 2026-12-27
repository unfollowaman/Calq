package com.example

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.SAVED_STATE_REGISTRY_OWNER_KEY
import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.data.CalculationRepository
import com.example.data.CalqDatabase
import com.example.data.FormulaBookmarkRepository
import com.example.data.SavedCalculationRepository
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.ui.CalqAppShell
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.ThemeWipeHost
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel

/**
 * Application-context-backed ViewModel factory so neither the factory nor any
 * repository or ViewModel retains an implicit reference to MainActivity.
 */
private class CalqViewModelFactory(appContext: Context) : ViewModelProvider.Factory {
    private val context = appContext.applicationContext
    private val database by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { CalqDatabase.getDatabase(context) }
    private val preferencesRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        DataStorePreferencesRepository(context)
    }
    private val calculationRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        CalculationRepository(database.calculationDao())
    }
    private val savedCalculationRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SavedCalculationRepository(database.savedCalculationDao())
    }
    private val formulaBookmarkRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        FormulaBookmarkRepository(database.formulaBookmarkDao())
    }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return create(modelClass, CreationExtras.Empty)
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val savedStateHandle = if (
            extras[SAVED_STATE_REGISTRY_OWNER_KEY] != null &&
            extras[VIEW_MODEL_STORE_OWNER_KEY] != null
        ) {
            runCatching { extras.createSavedStateHandle() }.getOrNull()
        } else {
            null
        }
        return when {
            modelClass.isAssignableFrom(CalculatorViewModel::class.java) ->
                CalculatorViewModel(calculationRepository, preferencesRepository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(preferencesRepository) as T
            modelClass.isAssignableFrom(SavedCalculationsViewModel::class.java) ->
                SavedCalculationsViewModel(savedCalculationRepository) as T
            modelClass.isAssignableFrom(UnitConverterViewModel::class.java) ->
                UnitConverterViewModel(savedStateHandle) as T
            modelClass.isAssignableFrom(FormulaLibraryViewModel::class.java) ->
                FormulaLibraryViewModel(formulaBookmarkRepository, savedStateHandle) as T
            modelClass.isAssignableFrom(GraphingViewModel::class.java) ->
                GraphingViewModel(preferencesRepository, savedStateHandle) as T
            modelClass.isAssignableFrom(MatrixViewModel::class.java) ->
                MatrixViewModel(savedStateHandle) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

class MainActivity : ComponentActivity() {

    private val calqFactory by lazy { CalqViewModelFactory(applicationContext) }

    // Only startup-critical ViewModels are resolved on launch; secondary tool
    // ViewModels are lazily instantiated on first navigation via MainActivity's ViewModelStore.
    private val calculatorViewModel: CalculatorViewModel by viewModels { calqFactory }
    private val settingsViewModel: SettingsViewModel by viewModels { calqFactory }

    private var isFirstThemedContentComposed = false
    private var startupPreDrawListener: ViewTreeObserver.OnPreDrawListener? = null
    private var startupContentView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Eagerly touch settingsViewModel before setContent so DataStore starts
        // loading theme/accent preferences in parallel with Activity/Compose setup.
        if (!settingsViewModel.startupState.value.isLoaded) {
            val contentView = findViewById<View>(android.R.id.content)
            startupContentView = contentView
            val listener = object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    if (settingsViewModel.startupState.value.isLoaded && isFirstThemedContentComposed) {
                        clearStartupPreDrawListener()
                        return true
                    }
                    return false
                }
            }
            startupPreDrawListener = listener
            contentView.viewTreeObserver.addOnPreDrawListener(listener)
        }

        setContent {
            val startupState by settingsViewModel.startupState.collectAsStateWithLifecycle()
            if (!startupState.isLoaded) {
                return@setContent
            }

            val prefs = startupState.preferences
            val systemInDarkTheme = isSystemInDarkTheme()
            val effectiveDarkTheme = prefs.themeMode.resolveDarkTheme(systemInDarkTheme)

            ThemeWipeHost(
                targetDarkTheme = effectiveDarkTheme,
                accentPreset = prefs.accentColor,
                modifier = Modifier.fillMaxSize()
            ) { displayedDarkTheme ->
                var lastAppliedBarDarkTheme by remember { mutableStateOf<Boolean?>(null) }
                SideEffect {
                    isFirstThemedContentComposed = true
                    if (lastAppliedBarDarkTheme != displayedDarkTheme) {
                        lastAppliedBarDarkTheme = displayedDarkTheme
                        val barStyle = if (displayedDarkTheme) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        }
                        enableEdgeToEdge(
                            statusBarStyle = barStyle,
                            navigationBarStyle = barStyle
                        )
                    }
                }

                CalqTheme(
                    darkTheme = displayedDarkTheme,
                    accentPreset = prefs.accentColor
                ) {
                    CalqAppShell(
                        calculatorViewModel = calculatorViewModel,
                        settingsViewModel = settingsViewModel,
                        viewModelFactory = calqFactory,
                        viewModelStoreOwner = this@MainActivity,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        clearStartupPreDrawListener()
        super.onDestroy()
    }

    private fun clearStartupPreDrawListener() {
        val listener = startupPreDrawListener
        val view = startupContentView
        if (listener != null && view != null && view.viewTreeObserver.isAlive) {
            view.viewTreeObserver.removeOnPreDrawListener(listener)
        }
        startupPreDrawListener = null
        startupContentView = null
    }
}
