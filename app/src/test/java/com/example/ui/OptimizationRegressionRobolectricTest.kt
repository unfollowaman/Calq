package com.example.ui

import com.example.fakes.FakeCalculationDao

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.math.AngleUnit
import com.example.math.GraphCompileResult
import com.example.math.GraphEvaluator
import com.example.math.MathEngine
import com.example.math.NumberFormatStyle
import com.example.ui.screens.CalculatorScreen
import com.example.ui.CalqAppShell
import com.example.ui.screens.GraphSamplingConfig
import com.example.ui.screens.GraphSamplingQuality
import com.example.ui.screens.GraphingScreen
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import kotlin.math.PI

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class OptimizationRegressionRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        setAnimatorDurationScale(1f)
    }

    @After
    fun tearDown() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        setAnimatorDurationScale(1f)
    }

    private fun setAnimatorDurationScale(scale: Float) {
        ReflectionHelpers.callStaticMethod<Unit>(
            ValueAnimator::class.java,
            "setDurationScale",
            ReflectionHelpers.ClassParameter.from(Float::class.javaPrimitiveType, scale)
        )
    }

    // ---- Area A: Surgical Hot-Path Optimization & Split State ----

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun calculatorViewModel_splitFlowsStayConsistentWithUiStateAcrossEditsAndHistory() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val dao = FakeCalculationDao()
            val repo = CalculationRepository(dao)
            val prefs = InMemoryPreferencesRepository()
            val vm = CalculatorViewModel(repo, prefs)
            advanceUntilIdle()

            assertFalse(vm.hasHistory.value)
            assertEquals(CalculatorMode.STANDARD, vm.mode.value)
            assertEquals(NumberFormatStyle.STANDARD, vm.numberFormat.value)

            vm.setMode(CalculatorMode.SCIENTIFIC)
            prefs.setNumberFormat(NumberFormatStyle.THOUSANDS_SEPARATORS)
            advanceUntilIdle()

            assertEquals(CalculatorMode.SCIENTIFIC, vm.mode.value)
            assertEquals(NumberFormatStyle.THOUSANDS_SEPARATORS, vm.numberFormat.value)
            assertEquals(vm.mode.value, vm.sessionState.value.mode)
            assertEquals(vm.numberFormat.value, vm.uiState.value.numberFormat)

            vm.onDigit("1")
            vm.onDigit("2")
            vm.onDigit("0")
            vm.onDigit("0")
            vm.onOperator("+")
            vm.onDigit("5")
            assertEquals("1,205", vm.sessionState.value.primaryResultText)
            assertEquals(vm.sessionState.value.primaryResultText, vm.uiState.value.primaryResultText)

            vm.onEquals()
            advanceUntilIdle()

            assertTrue(vm.hasHistory.value)
            assertEquals(1, vm.historyEntries.value.size)
            assertEquals(vm.historyEntries.value, vm.uiState.value.persistedHistory)

            val savedId = vm.historyEntries.value.first().id
            vm.deleteHistoryItem(savedId)
            advanceUntilIdle()

            assertFalse(vm.hasHistory.value)
            assertTrue(vm.historyEntries.value.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun mathEngine_evalCache_isolatesAngleUnitsAndHandlesWhitespace() {
        val degResult = MathEngine.evaluate("sin(90)", AngleUnit.DEG)
        val radResult = MathEngine.evaluate("sin(90)", AngleUnit.RAD)
        val paddedDegResult = MathEngine.evaluate("  sin(90)  ", AngleUnit.DEG)

        assertEquals("1", degResult.formatted)
        assertEquals(1.0, degResult.value, 1e-9)
        assertEquals(degResult, paddedDegResult)
        assertNotEquals(degResult.value, radResult.value, 1e-3)
        assertEquals(kotlin.math.sin(90.0), radResult.value, 1e-9)
    }

    @Test
    fun graphEvaluator_scratchEvaluateAtMatchesSingleArgEvaluateAt() {
        val compiled = (GraphEvaluator.compile("2sin(x) + x^2 - 1/x") as GraphCompileResult.Success).compiled
        val scratch = DoubleArray(compiled.requiredScratchSize)
        val sampleXs = listOf(-4.5, -PI, -1.0, 0.0, 0.25, PI / 2.0, 3.0)

        for (unit in AngleUnit.entries) {
            for (x in sampleXs) {
                val expected = compiled.evaluateAt(x, unit)
                val actual = compiled.evaluateAt(x, unit, scratch)
                if (expected.isNaN()) {
                    assertTrue("Expected NaN for x=$x unit=$unit", actual.isNaN())
                } else {
                    assertEquals("Mismatch at x=$x unit=$unit", expected, actual, 1e-12)
                }
            }
        }
    }

    // ---- Area B: Lazy ViewModel Initialization & State Preservation ----

    @Test
    fun calqAppShell_lazyFactory_defersSecondaryViewModelsAndPreservesStateAcrossNavigation() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val store = ViewModelStore()
        val storeOwner = object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = store
        }
        val createdCounts = mutableMapOf<Class<*>, Int>()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                createdCounts[modelClass] = (createdCounts[modelClass] ?: 0) + 1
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
                    else -> throw IllegalArgumentException("Unexpected VM: ${modelClass.name}")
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

            // At launch on Calculator, ZERO secondary tool ViewModels are instantiated.
            assertEquals(0, createdCounts.values.sum())

            // Navigate to Settings and History — still ZERO secondary tool ViewModels instantiated.
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_settings").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_history").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            assertEquals(0, createdCounts.values.sum())

            // Open Modes -> Graphing: only GraphingViewModel is instantiated once.
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_modes").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            assertEquals(0, createdCounts.values.sum())

            composeTestRule.onNodeWithText("Graphing").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("graphing_screen").assertIsDisplayed()
            assertEquals(1, createdCounts[GraphingViewModel::class.java] ?: 0)
            assertEquals(1, createdCounts.values.sum())

            // Mutate GraphingViewModel state (zoom in) then return to Calculator via back/drawer.
            composeTestRule.onNodeWithTag("graph_zoom_in").performClick()
            composeTestRule.waitForIdle()
            val graphVm = ViewModelProvider(storeOwner, factory)[GraphingViewModel::class.java]
            val zoomedSpan = graphVm.uiState.value.viewport.xSpan
            assertTrue(zoomedSpan < 20.0)

            composeTestRule.onNodeWithTag("section_back_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_calculator").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            // Return to Graphing via Modes -> same ViewModel instance reused, zoomed viewport preserved!
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_modes").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Graphing").performClick()
            composeTestRule.waitForIdle()

            assertEquals(1, createdCounts[GraphingViewModel::class.java] ?: 0)
            assertEquals(zoomedSpan, graphVm.uiState.value.viewport.xSpan, 1e-6)
        } finally {
            store.clear()
            db.close()
        }
    }

    // ---- Area C: Startup Theme Readiness ----

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun settingsViewModel_startupState_waitsForFirstEmissionAndResolvesThemeModes() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val prefsStream = MutableSharedFlow<UserPreferences>(replay = 0)
            val repo = object : PreferencesRepository {
                override val userPreferences: Flow<UserPreferences> = prefsStream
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
            assertFalse(vm.startupState.value.isLoaded)

            val savedPrefs = UserPreferences(
                themeMode = AppThemeMode.DARK,
                accentColor = AccentColorPreset.EMERALD_CHARCOAL,
                angleUnit = AngleUnit.RAD
            )
            prefsStream.emit(savedPrefs)
            advanceUntilIdle()

            assertTrue(vm.startupState.value.isLoaded)
            assertEquals(savedPrefs, vm.startupState.value.preferences)

            // Verify theme resolution mapping for all AppThemeMode values
            assertFalse(AppThemeMode.LIGHT.resolveDarkTheme(systemInDarkTheme = true))
            assertTrue(AppThemeMode.DARK.resolveDarkTheme(systemInDarkTheme = false))
            assertFalse(AppThemeMode.SYSTEM.resolveDarkTheme(systemInDarkTheme = false))
            assertTrue(AppThemeMode.SYSTEM.resolveDarkTheme(systemInDarkTheme = true))
        } finally {
            Dispatchers.resetMain()
        }
    }

    // ---- Area D: Caret Activity-Driven Blinking & Inactivity Timeout ----

    @Test
    fun calculatorScreen_caretBlinkSettlesAfterCycleLimitAndResumesOnInput() {
        assertEquals(530, CalqMotion.caretBlinkPeriodMs)
        assertEquals(5, CalqMotion.caretBlinkCycleCount)
        assertEquals(0f, CalqMotion.clearVanishBlurDp, 0.0001f)

        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme {
                    CalculatorScreen(
                        viewModel = calcVm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            // Active expression enters editing state (showExpressionCursor = true)
            composeTestRule.onNodeWithTag("key_1").performClick()
            composeTestRule.onNodeWithTag("key_2").performClick()
            composeTestRule.onNodeWithTag("key_add").performClick()
            composeTestRule.onNodeWithTag("key_3").performClick()
            composeTestRule.waitForIdle()
            assertFalse(calcVm.sessionState.value.isNewCalculation)

            // Advance past the full 5-cycle blink window (5 * 2 * 530ms = 5300ms):
            // if caret still ran an infinite loop, waitForIdle() after autoAdvance=true would never settle cleanly.
            val totalBlinkWindowMs = (CalqMotion.caretBlinkCycleCount * 2 * CalqMotion.caretBlinkPeriodMs).toLong()
            composeTestRule.mainClock.advanceTimeBy(totalBlinkWindowMs + 250L)
            composeTestRule.waitForIdle()

            // New input resumes active editing & updates expression cleanly
            composeTestRule.onNodeWithTag("key_4").performClick()
            composeTestRule.waitForIdle()
            assertEquals("12 + 34", calcVm.sessionState.value.expression)
            assertEquals("46", calcVm.sessionState.value.primaryResultText)

            // Evaluating with '=' clears active editing caret cleanly
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("46")
            assertTrue(calcVm.sessionState.value.isNewCalculation)
        } finally {
            tactile.release()
        }
    }

    // ---- Area E: Dynamic Graph Sampling & Settle Debounce ----

    @Test
    fun graphSamplingConfig_resolvesBoundedInteractiveAndFinalCounts() {
        assertEquals(140L, GraphSamplingConfig.SETTLE_DEBOUNCE_MS)

        for (widthPx in listOf(120f, 640f, 1080f, 2400f)) {
            val interactive = GraphSamplingConfig.resolveSampleCount(widthPx, GraphSamplingQuality.INTERACTIVE)
            val finalSamples = GraphSamplingConfig.resolveSampleCount(widthPx, GraphSamplingQuality.FINAL)
            assertTrue(
                "INTERACTIVE ($interactive) out of bounds for width=$widthPx",
                interactive in GraphSamplingConfig.INTERACTIVE_MIN_SAMPLES..GraphSamplingConfig.INTERACTIVE_MAX_SAMPLES
            )
            assertTrue(
                "FINAL ($finalSamples) out of bounds for width=$widthPx",
                finalSamples in GraphSamplingConfig.FINAL_MIN_SAMPLES..GraphSamplingConfig.FINAL_MAX_SAMPLES
            )
            assertTrue("Expected interactive < final for width=$widthPx", interactive < finalSamples)
        }
    }

    @Test
    fun graphingScreen_panGestureAndRetouchInterruption_settleCleanlyAcrossDebounce() {
        val graphVm = GraphingViewModel()
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(840.dp)) {
                        GraphingScreen(
                            viewModel = graphVm,
                            onOpenMenu = {},
                            onNavigateBack = {}
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            val initialCenterX = graphVm.uiState.value.viewport.centerX
            composeTestRule.mainClock.autoAdvance = false

            // Drag right to enter INTERACTIVE sampling and pan viewport left
            composeTestRule.onNodeWithTag("graph_canvas_container").performTouchInput {
                swipeRight(startX = centerX - 80f, endX = centerX + 80f, durationMillis = 120L)
            }
            composeTestRule.mainClock.advanceTimeBy(50L)
            val pannedCenterX = graphVm.uiState.value.viewport.centerX
            assertTrue("Expected pan to shift viewport centerX ($initialCenterX -> $pannedCenterX)", pannedCenterX < initialCenterX)

            // Re-touch before 140ms settle debounce completes, then drag left
            composeTestRule.mainClock.advanceTimeBy(60L)
            composeTestRule.onNodeWithTag("graph_canvas_container").performTouchInput {
                swipeLeft(startX = centerX + 40f, endX = centerX - 40f, durationMillis = 100L)
            }

            // Advance past 140ms SETTLE_DEBOUNCE_MS so quality returns to FINAL cleanly
            composeTestRule.mainClock.advanceTimeBy(GraphSamplingConfig.SETTLE_DEBOUNCE_MS + 100L)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("graph_canvas_container").assertIsDisplayed()
            assertTrue(graphVm.uiState.value.viewport.centerX > pannedCenterX)
        } finally {
            tactile.release()
        }
    }
}
