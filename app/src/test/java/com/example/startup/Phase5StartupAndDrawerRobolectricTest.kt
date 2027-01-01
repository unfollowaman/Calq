package com.example.startup

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.ui.CalqAppShell
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.ThemeWipeHost
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase5StartupAndDrawerRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun createInMemoryDb(): CalqDatabase =
        Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()

    // ---- Navigation Drawer Tests ----

    @Test
    fun navigationDrawer_isNotComposedWhileClosed_composesOnOpen_andDisposesWhenClosed() {
        val db = createInMemoryDb()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val store = ViewModelStore()
        val storeOwner = object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = store
        }
        val createdSecondaryCounts = mutableMapOf<Class<*>, Int>()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                createdSecondaryCounts[modelClass] = (createdSecondaryCounts[modelClass] ?: 0) + 1
                return when {
                    modelClass.isAssignableFrom(SavedCalculationsViewModel::class.java) ->
                        SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao())) as T
                    modelClass.isAssignableFrom(UnitConverterViewModel::class.java) ->
                        UnitConverterViewModel() as T
                    modelClass.isAssignableFrom(FormulaLibraryViewModel::class.java) ->
                        FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao())) as T
                    modelClass.isAssignableFrom(GraphingViewModel::class.java) ->
                        GraphingViewModel(prefsRepo) as T
                    modelClass.isAssignableFrom(MatrixViewModel::class.java) ->
                        MatrixViewModel() as T
                    else -> error("Unexpected ViewModel ${modelClass.name}")
                }
            }
        }

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalqAppShell(
                            calculatorViewModel = calcVm,
                            settingsViewModel = settingsVm,
                            viewModelFactory = factory,
                            viewModelStoreOwner = storeOwner
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Drawer content MUST NOT exist in Compose tree while closed at startup
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertDoesNotExist()
            composeTestRule.onNodeWithTag("drawer_brand_logo").assertDoesNotExist()
            composeTestRule.onNodeWithTag("drawer_close_button").assertDoesNotExist()
            composeTestRule.onNodeWithTag("drawer_item_calculator").assertDoesNotExist()
            assertEquals(0, createdSecondaryCounts.values.sum())

            // Opening drawer composes sheet immediately without creating secondary ViewModels
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()
            composeTestRule.onNodeWithTag("drawer_brand_logo").assertIsDisplayed()
            composeTestRule.onNodeWithTag("drawer_close_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("drawer_item_settings")
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            val openBounds = composeTestRule.onNodeWithTag("navigation_drawer_sheet").getUnclippedBoundsInRoot()
            assertEquals(0f, openBounds.left.value, 1f)
            assertEquals(320f, openBounds.right.value, 1f)
            assertEquals(0, createdSecondaryCounts.values.sum())

            // Closing drawer disposes sheet cleanly once settled
            composeTestRule.onNodeWithTag("drawer_close_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertDoesNotExist()
            composeTestRule.onNodeWithTag("drawer_item_calculator").assertDoesNotExist()
        } finally {
            store.clear()
            db.close()
        }
    }

    @Test
    fun navigationDrawer_preservesScrollPositionSelectionAndFollowsThemeAndAccentWhenOpen() {
        val db = createInMemoryDb()
        val prefsRepo = InMemoryPreferencesRepository(
            UserPreferences(
                themeMode = AppThemeMode.LIGHT,
                accentColor = AccentColorPreset.CORAL_SLATE
            )
        )
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()
        val observedDrawerThemeState = mutableListOf<Triple<Boolean, Color, Color>>()

        try {
            composeTestRule.setContent {
                val prefs by settingsVm.preferences.collectAsStateWithLifecycle()
                val darkTheme = prefs.themeMode.resolveDarkTheme(isSystemInDarkTheme())
                CalqTheme(darkTheme = darkTheme, accentPreset = prefs.accentColor) {
                    val palette = LocalCalqColors.current
                    SideEffect {
                        observedDrawerThemeState.add(Triple(palette.isDark, palette.primary, palette.background))
                    }
                    // Compact height forces drawer destination list to scroll
                    Box(modifier = Modifier.width(412.dp).height(460.dp)) {
                        CalqAppShell(
                            calculatorViewModel = calcVm,
                            settingsViewModel = settingsVm,
                            savedCalculationsViewModel = savedVm,
                            unitConverterViewModel = converterVm,
                            formulaLibraryViewModel = formulaVm,
                            graphingViewModel = graphVm,
                            matrixViewModel = matrixVm
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Open drawer, scroll to bottom ("About"), verify scroll and navigate
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_about").performScrollTo().assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("about_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertDoesNotExist()

            // Reopen drawer: hoisted ScrollState must keep "About" scrolled into view!
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()
            composeTestRule.onNodeWithTag("drawer_item_about").assertIsDisplayed()

            // Change theme + accent while drawer is open and verify drawer remains open & adopts updated theme/accent
            settingsVm.setThemeMode(AppThemeMode.DARK)
            settingsVm.setAccentColor(AccentColorPreset.COBALT_AMBER)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()
            val latest = observedDrawerThemeState.last()
            assertTrue("Expected dark theme active while drawer open", latest.first)
            assertEquals(Color(AccentColorPreset.COBALT_AMBER.darkPrimaryHex), latest.second)
        } finally {
            db.close()
        }
    }

    @Test
    fun navigationDrawer_rapidOpenCloseAndMidAnimationInterruption_doNotCrashOrDuplicateNavigate() {
        val db = createInMemoryDb()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalqAppShell(
                            calculatorViewModel = calcVm,
                            settingsViewModel = settingsVm,
                            savedCalculationsViewModel = savedVm,
                            unitConverterViewModel = converterVm,
                            formulaLibraryViewModel = formulaVm,
                            graphingViewModel = graphVm,
                            matrixViewModel = matrixVm
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.mainClock.autoAdvance = false

            // Start opening drawer and interrupt mid-animation
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.mainClock.advanceTimeBy(96L)
            composeTestRule.waitForIdle()
            assertEquals(1, composeTestRule.onAllNodesWithTag("navigation_drawer_sheet").fetchSemanticsNodes().size)

            // Swipe left mid-open to cancel and close cleanly
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").performTouchInput {
                swipeLeft(startX = 280f, endX = 20f, durationMillis = 80L)
            }
            composeTestRule.mainClock.autoAdvance = true
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertDoesNotExist()

            // Rapidly open -> close -> open -> navigate to Settings
            repeat(3) {
                composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("drawer_close_button").performClick()
                composeTestRule.waitForIdle()
            }
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_settings").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertDoesNotExist()
        } finally {
            db.close()
        }
    }

    // ---- Startup Gate & First-Frame Theme/Accent Accuracy Tests ----

    @Test
    fun startupGate_withDelayedPreferences_neverRendersDefaultThemeFlashFrameBeforeSavedTheme() {
        val prefsFlow = MutableSharedFlow<UserPreferences>(replay = 0)
        val delayedRepo = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = prefsFlow
            override suspend fun setThemeMode(mode: AppThemeMode) = Unit
            override suspend fun setDarkTheme(enabled: Boolean) = Unit
            override suspend fun setAngleUnit(unit: AngleUnit) = Unit
            override suspend fun setNumberFormat(style: NumberFormatStyle) = Unit
            override suspend fun setHapticsEnabled(enabled: Boolean) = Unit
            override suspend fun setSoundEnabled(enabled: Boolean) = Unit
            override suspend fun setAccentColor(preset: AccentColorPreset) = Unit
            override suspend fun setRunnerHighScore(score: Int) = Unit
        }
        val settingsVm = SettingsViewModel(delayedRepo)
        val renderedFrames = mutableListOf<Pair<Boolean, AccentColorPreset>>()

        composeTestRule.setContent {
            val startupState by settingsVm.startupState.collectAsStateWithLifecycle()
            if (!startupState.isLoaded) {
                return@setContent
            }
            val prefs = startupState.preferences
            val darkTheme = prefs.themeMode.resolveDarkTheme(isSystemInDarkTheme())
            ThemeWipeHost(
                targetDarkTheme = darkTheme,
                accentPreset = prefs.accentColor
            ) { displayedDark ->
                SideEffect {
                    renderedFrames.add(displayedDark to prefs.accentColor)
                }
                CalqTheme(darkTheme = displayedDark, accentPreset = prefs.accentColor) {
                    Box(modifier = Modifier.fillMaxSize())
                }
            }
        }
        composeTestRule.waitForIdle()

        // While DataStore hasn't emitted yet, ZERO themed frames are rendered (splash screen stays active)
        assertTrue(renderedFrames.isEmpty())

        // Emit delayed user preferences (DARK + EMERALD_CHARCOAL)
        runBlocking {
            prefsFlow.emit(
                UserPreferences(
                    themeMode = AppThemeMode.DARK,
                    accentColor = AccentColorPreset.EMERALD_CHARCOAL
                )
            )
        }
        composeTestRule.waitForIdle()

        // First rendered frame MUST immediately match saved preferences, zero intermediate (false, CORAL_SLATE) flash!
        assertFalse(renderedFrames.isEmpty())
        assertTrue(
            "Every rendered frame must match (true, EMERALD_CHARCOAL), got $renderedFrames",
            renderedFrames.all { it == (true to AccentColorPreset.EMERALD_CHARCOAL) }
        )
    }

    @Test
    fun dataStorePreferences_corruptedFileRecoversToDefaultsWithoutHangingStartup() = runBlocking {
        val pbFile = File(tempFolder.root, "corrupt_calq.preferences_pb").apply {
            writeBytes(byteArrayOf(0x01, 0x02, 0x7F, -12, 0x33, 0x19))
        }
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                scope = scope,
                produceFile = { pbFile }
            )
            val repo = DataStorePreferencesRepository(dataStore)
            val prefs = repo.userPreferences.first()
            assertEquals(UserPreferences(), prefs)
        } finally {
            scope.cancel()
        }
    }
}
