package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

class MainActivity : ComponentActivity() {

    private val database by lazy { CalqDatabase.getDatabase(applicationContext) }
    private val preferencesRepository by lazy { DataStorePreferencesRepository(applicationContext) }
    private val calculationRepository by lazy { CalculationRepository(database.calculationDao()) }
    private val savedCalculationRepository by lazy { SavedCalculationRepository(database.savedCalculationDao()) }
    private val formulaBookmarkRepository by lazy { FormulaBookmarkRepository(database.formulaBookmarkDao()) }

    private val calqFactory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return when {
                modelClass.isAssignableFrom(CalculatorViewModel::class.java) ->
                    CalculatorViewModel(calculationRepository, preferencesRepository) as T
                modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                    SettingsViewModel(preferencesRepository) as T
                modelClass.isAssignableFrom(SavedCalculationsViewModel::class.java) ->
                    SavedCalculationsViewModel(savedCalculationRepository) as T
                modelClass.isAssignableFrom(UnitConverterViewModel::class.java) ->
                    UnitConverterViewModel() as T
                modelClass.isAssignableFrom(FormulaLibraryViewModel::class.java) ->
                    FormulaLibraryViewModel(formulaBookmarkRepository) as T
                modelClass.isAssignableFrom(GraphingViewModel::class.java) ->
                    GraphingViewModel(preferencesRepository) as T
                modelClass.isAssignableFrom(MatrixViewModel::class.java) ->
                    MatrixViewModel() as T
                else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    private val calculatorViewModel: CalculatorViewModel by viewModels { calqFactory }
    private val settingsViewModel: SettingsViewModel by viewModels { calqFactory }
    private val savedCalculationsViewModel: SavedCalculationsViewModel by viewModels { calqFactory }
    private val unitConverterViewModel: UnitConverterViewModel by viewModels { calqFactory }
    private val formulaLibraryViewModel: FormulaLibraryViewModel by viewModels { calqFactory }
    private val graphingViewModel: GraphingViewModel by viewModels { calqFactory }
    private val matrixViewModel: MatrixViewModel by viewModels { calqFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs by settingsViewModel.preferences.collectAsStateWithLifecycle()
            val systemInDarkTheme = isSystemInDarkTheme()
            val effectiveDarkTheme = prefs.themeMode.resolveDarkTheme(systemInDarkTheme)

            ThemeWipeHost(
                targetDarkTheme = effectiveDarkTheme,
                accentPreset = prefs.accentColor,
                modifier = Modifier.fillMaxSize()
            ) { displayedDarkTheme ->
                LaunchedEffect(displayedDarkTheme) {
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

                CalqTheme(
                    darkTheme = displayedDarkTheme,
                    accentPreset = prefs.accentColor
                ) {
                    CalqAppShell(
                        calculatorViewModel = calculatorViewModel,
                        settingsViewModel = settingsViewModel,
                        savedCalculationsViewModel = savedCalculationsViewModel,
                        unitConverterViewModel = unitConverterViewModel,
                        formulaLibraryViewModel = formulaLibraryViewModel,
                        graphingViewModel = graphingViewModel,
                        matrixViewModel = matrixViewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
