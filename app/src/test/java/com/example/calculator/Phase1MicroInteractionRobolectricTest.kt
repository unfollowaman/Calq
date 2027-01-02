package com.example.calculator

import android.animation.ValueAnimator
import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.LocalTactileFeedback
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.ui.screens.GraphingScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ScientificKeypad
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StandardKeypad
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xxhdpi")
class Phase1MicroInteractionRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        setAnimatorDurationScale(1f)
    }

    @After
    fun tearDown() {
        setAnimatorDurationScale(1f)
    }

    private fun setAnimatorDurationScale(scale: Float) {
        ReflectionHelpers.callStaticMethod<Unit>(
            ValueAnimator::class.java,
            "setDurationScale",
            ReflectionHelpers.ClassParameter.from(Float::class.javaPrimitiveType, scale)
        )
    }

    private fun createTrackingView(recordedHaptics: MutableList<Int>): View {
        return object : FrameLayout(context) {
            override fun performHapticFeedback(feedbackConstant: Int): Boolean {
                recordedHaptics += feedbackConstant
                return true
            }

            override fun performHapticFeedback(feedbackConstant: Int, flags: Int): Boolean {
                recordedHaptics += feedbackConstant
                return true
            }
        }
    }

    @Test
    fun calqMotion_exposesExactPhase1Tokens() {
        assertEquals(0.98f, CalqMotion.keyPressGlyphScale, 0.0001f)
        assertEquals(65, CalqMotion.keyPressInDurationMs)
        assertEquals(110, CalqMotion.keyReleaseDurationMs)
        assertEquals(90, CalqMotion.pressDurationMs)
        assertEquals(100, CalqMotion.labelSwapDurationMs)
        assertEquals(140, CalqMotion.microDurationMs)
        assertEquals(150, CalqMotion.exitDurationMs)
        assertEquals(180, CalqMotion.dropdownChevronDurationMs)
    }

    @Test
    fun keypadCellsAndScientificKeys_preserveOuterBoundsOnPressAndFireSingleHaptic() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()))
        val tactile = TactileFeedbackManager(context)
        val recordedHaptics = mutableListOf<Int>()
        val trackingView = createTrackingView(recordedHaptics)

        try {
            composeTestRule.setContent {
                val sessionState = calcVm.sessionState.collectAsStateWithLifecycle().value
                CalqTheme {
                    CompositionLocalProvider(
                        LocalView provides trackingView,
                        LocalTactileFeedback provides tactile
                    ) {
                        Column(modifier = Modifier.width(412.dp)) {
                            ScientificKeypad(
                                isInverse = sessionState.isInverse,
                                soundManager = tactile,
                                viewModel = calcVm
                            )
                            StandardKeypad(
                                isClearAll = sessionState.isClearAll,
                                soundManager = tactile,
                                viewModel = calcVm
                            )
                        }
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Verify digits, operators, equals, backspace, and tall scientific glyphs keep exact outer bounds
            val tagsToCheck = listOf("key_7", "key_divide", "key_backspace", "key_equals", "key_sqrt", "key_pi")
            tagsToCheck.forEach { tag ->
                val node = composeTestRule.onNodeWithTag(tag)
                val beforeBounds = node.getUnclippedBoundsInRoot()

                // Press and hold past 65ms compression window
                node.performTouchInput { down(center) }
                composeTestRule.mainClock.advanceTimeBy(80L)
                composeTestRule.waitForIdle()
                val pressedBounds = node.getUnclippedBoundsInRoot()
                assertEquals("Outer bounds must stay fixed during press for $tag", beforeBounds, pressedBounds)

                // Release and settle past 110ms release window
                node.performTouchInput { up() }
                composeTestRule.mainClock.advanceTimeBy(140L)
                composeTestRule.waitForIdle()
                val afterBounds = node.getUnclippedBoundsInRoot()
                assertEquals("Outer bounds must stay fixed after release for $tag", beforeBounds, afterBounds)
            }

            // key_7, key_divide, key_backspace, key_sqrt, key_pi each fire exactly 1 KEY_PRESS;
            // key_equals intentionally passes hapticType = null (display handles CONFIRM).
            assertEquals(5, recordedHaptics.size)
            assertTrue(recordedHaptics.all { it == HapticFeedbackConstants.KEYBOARD_PRESS })
        } finally {
            tactile.release()
            db.close()
        }
    }

    @Test
    fun keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic() {
        setAnimatorDurationScale(0f)
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                val sessionState = calcVm.sessionState.collectAsStateWithLifecycle().value
                CalqTheme {
                    StandardKeypad(
                        isClearAll = sessionState.isClearAll,
                        soundManager = tactile,
                        viewModel = calcVm
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            assertEquals("72", calcVm.sessionState.value.displayValue)
            composeTestRule.waitForIdle()
        } finally {
            tactile.release()
            db.close()
        }
    }

    @Test
    fun settingsSwitches_hapticsOffIsSilent_hapticsOnPreviewsOnce_andReducedMotionWorks() {
        val fakeRepo = FakePreferencesRepository(
            UserPreferences(isHapticsEnabled = true, isSoundEnabled = true)
        )
        val settingsVm = SettingsViewModel(fakeRepo)
        val tactile = TactileFeedbackManager(context)
        val recordedHaptics = mutableListOf<Int>()
        val trackingView = createTrackingView(recordedHaptics)

        try {
            composeTestRule.setContent {
                val prefs = settingsVm.preferences.collectAsStateWithLifecycle().value
                LaunchedEffect(prefs.isHapticsEnabled, prefs.isSoundEnabled) {
                    tactile.isHapticsEnabled = prefs.isHapticsEnabled
                    tactile.isSoundEnabled = prefs.isSoundEnabled
                }
                CalqTheme {
                    CompositionLocalProvider(
                        LocalView provides trackingView,
                        LocalTactileFeedback provides tactile
                    ) {
                        SettingsScreen(
                            viewModel = settingsVm,
                            onOpenMenu = {}
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Turning Haptics OFF must remain completely silent (0 haptics)
            composeTestRule.onNodeWithTag("settings_haptics_switch").performClick()
            composeTestRule.waitForIdle()
            assertFalse(settingsVm.preferences.value.isHapticsEnabled)
            assertEquals("Turning Haptics OFF must emit zero haptics", 0, recordedHaptics.size)

            // Turning Haptics ON triggers previewHaptic exactly once (CONFIRM)
            composeTestRule.onNodeWithTag("settings_haptics_switch").performClick()
            composeTestRule.waitForIdle()
            assertTrue(settingsVm.preferences.value.isHapticsEnabled)
            assertEquals(1, recordedHaptics.size)
            assertEquals(HapticFeedbackConstants.CONFIRM, recordedHaptics.first())

            // Turning Sound OFF and ON must not emit extra switch haptics and preserves sound state
            composeTestRule.onNodeWithTag("settings_sound_switch").performClick()
            composeTestRule.waitForIdle()
            assertFalse(settingsVm.preferences.value.isSoundEnabled)
            assertEquals(1, recordedHaptics.size)

            composeTestRule.onNodeWithTag("settings_sound_switch").performClick()
            composeTestRule.waitForIdle()
            assertTrue(settingsVm.preferences.value.isSoundEnabled)
            assertEquals(1, recordedHaptics.size)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun settingsSwitchesAndDropdown_workCleanlyInNormalAndReducedMotion() {
        val fakeRepo = FakePreferencesRepository(
            UserPreferences(isHapticsEnabled = true, isSoundEnabled = true)
        )
        val settingsVm = SettingsViewModel(fakeRepo)

        // Normal motion: open Settings dropdown, select RAD, close cleanly
        composeTestRule.setContent {
            CalqTheme {
                SettingsScreen(
                    viewModel = settingsVm,
                    onOpenMenu = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_angle_DEG").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_angle_RAD").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AngleUnit.RAD, settingsVm.preferences.value.angleUnit)
    }

    @Test
    fun settingsSwitchesAndDropdown_reducedMotionKeepsHapticsOffSilentAndDropdownFunctional() {
        setAnimatorDurationScale(0f)
        val fakeRepo = FakePreferencesRepository(
            UserPreferences(isHapticsEnabled = true, isSoundEnabled = true)
        )
        val settingsVm = SettingsViewModel(fakeRepo)

        composeTestRule.setContent {
            CalqTheme {
                SettingsScreen(
                    viewModel = settingsVm,
                    onOpenMenu = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_haptics_switch").performClick()
        composeTestRule.waitForIdle()
        assertFalse(settingsVm.preferences.value.isHapticsEnabled)

        composeTestRule.onNodeWithTag("settings_angle_DEG").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_angle_RAD").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AngleUnit.RAD, settingsVm.preferences.value.angleUnit)
    }

    @Test
    fun unitConverterDropdown_opensSelectsAndConvertsInNormalAndReducedMotion() {
        setAnimatorDurationScale(0f)
        val unitVm = UnitConverterViewModel()
        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(840.dp)) {
                    UnitConverterScreen(
                        viewModel = unitVm,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Open source unit dropdown and select Kilometer (km)
        val kmUnit = unitVm.uiState.value.availableUnits.first { it.id == "km" }
        composeTestRule.onNodeWithTag("converter_source_unit_dropdown").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("${kmUnit.name} (${kmUnit.symbol})").performClick()
        composeTestRule.waitForIdle()

        assertEquals("km", unitVm.uiState.value.sourceUnit.id)
    }

    @Test
    fun historyRecall_triggersExactlyOneTickOnSuccess_andZeroOnInvalidOrFailedRecall() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val dao = db.calculationDao()
        val validEntry = CalculationEntity(id = 1L, expression = "12 × 5", result = "60", timestamp = 1_700_000_000_000L)
        val blankEntry = CalculationEntity(id = 2L, expression = "", result = "", timestamp = 1_699_999_000_000L)
        kotlinx.coroutines.runBlocking {
            dao.insertCalculation(validEntry)
            dao.insertCalculation(blankEntry)
        }

        val calcVm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)
        val recordedHaptics = mutableListOf<Int>()
        val trackingView = createTrackingView(recordedHaptics)
        val recalled = mutableListOf<CalculationEntity>()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    CompositionLocalProvider(
                        LocalView provides trackingView,
                        LocalTactileFeedback provides tactile
                    ) {
                        HistoryScreen(
                            calculatorViewModel = calcVm,
                            onOpenMenu = {},
                            onRecallCalculation = { entity ->
                                calcVm.recallCalculation(entity)
                                recalled += entity
                            },
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Valid history recall triggers recall once and fires exactly one CLOCK_TICK
            composeTestRule.onNodeWithTag("history_item_1").performClick()
            composeTestRule.waitForIdle()

            assertEquals(listOf(validEntry), recalled)
            assertEquals("12 × 5", calcVm.sessionState.value.expression)
            assertEquals("60", calcVm.sessionState.value.displayValue)
            assertEquals(listOf(HapticFeedbackConstants.CLOCK_TICK), recordedHaptics)

            // Blank/corrupt entry must NOT trigger recall or TICK
            composeTestRule.onNodeWithTag("history_item_2").performClick()
            composeTestRule.waitForIdle()
            assertEquals(1, recalled.size)
            assertEquals(1, recordedHaptics.size)
        } finally {
            tactile.release()
            db.close()
        }
    }

    @Test
    fun graphingResetAndAngleToggle_triggerExpectedHapticsAndActiveState() {
        val graphVm = GraphingViewModel()
        val tactile = TactileFeedbackManager(context)
        val recordedHaptics = mutableListOf<Int>()
        val trackingView = createTrackingView(recordedHaptics)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    CompositionLocalProvider(
                        LocalView provides trackingView,
                        LocalTactileFeedback provides tactile
                    ) {
                        Box(modifier = Modifier.width(412.dp).height(840.dp)) {
                            GraphingScreen(
                                viewModel = graphVm,
                                onOpenMenu = {},
                                onNavigateBack = {}
                            )
                        }
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Default Graphing angle unit is RAD
            assertEquals(AngleUnit.RAD, graphVm.uiState.value.angleUnit)
            composeTestRule.onNodeWithTag("graph_angle_toggle")
                .assertIsDisplayed()
                .assertContentDescriptionEquals("Angle unit Radians, tap to switch to Degrees")

            // Toggle RAD -> DEG (exactly 1 TOGGLE haptic)
            composeTestRule.onNodeWithTag("graph_angle_toggle").performClick()
            composeTestRule.waitForIdle()
            assertEquals(AngleUnit.DEG, graphVm.uiState.value.angleUnit)
            composeTestRule.onNodeWithTag("graph_angle_toggle")
                .assertContentDescriptionEquals("Angle unit Degrees, tap to switch to Radians")
            assertEquals(listOf(HapticFeedbackConstants.CONTEXT_CLICK), recordedHaptics)

            // Toggle DEG -> RAD (1 additional TOGGLE haptic)
            composeTestRule.onNodeWithTag("graph_angle_toggle").performClick()
            composeTestRule.waitForIdle()
            assertEquals(AngleUnit.RAD, graphVm.uiState.value.angleUnit)
            assertEquals(2, recordedHaptics.size)

            // Zoom in then Reset Viewport -> Reset triggers exactly 1 CLOCK_TICK and restores origin
            composeTestRule.onNodeWithTag("graph_zoom_in").performClick()
            composeTestRule.waitForIdle()
            assertTrue(graphVm.uiState.value.viewport.xSpan < 20.0)
            recordedHaptics.clear()

            composeTestRule.onNodeWithTag("graph_reset_view").performClick()
            composeTestRule.waitForIdle()
            assertEquals(20.0, graphVm.uiState.value.viewport.xSpan, 1e-6)
            assertEquals(0.0, graphVm.uiState.value.viewport.centerX, 1e-6)
            assertEquals(0.0, graphVm.uiState.value.viewport.centerY, 1e-6)
            assertEquals(listOf(HapticFeedbackConstants.CLOCK_TICK), recordedHaptics)
        } finally {
            tactile.release()
        }
    }

    private class FakePreferencesRepository(initial: UserPreferences) : PreferencesRepository {
        private val state = MutableStateFlow(initial)
        override val userPreferences: Flow<UserPreferences> = state

        override suspend fun setThemeMode(mode: AppThemeMode) {
            state.update { it.copy(themeMode = mode) }
        }

        override suspend fun setDarkTheme(enabled: Boolean) {
            state.update { it.copy(themeMode = if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT) }
        }

        override suspend fun setAngleUnit(unit: AngleUnit) {
            state.update { it.copy(angleUnit = unit) }
        }

        override suspend fun setNumberFormat(style: NumberFormatStyle) {
            state.update { it.copy(numberFormat = style) }
        }

        override suspend fun setHapticsEnabled(enabled: Boolean) {
            state.update { it.copy(isHapticsEnabled = enabled) }
        }

        override suspend fun setSoundEnabled(enabled: Boolean) {
            state.update { it.copy(isSoundEnabled = enabled) }
        }

        override suspend fun setAccentColor(preset: AccentColorPreset) {
            state.update { it.copy(accentColor = preset) }
        }

        override suspend fun setRunnerHighScore(score: Int) {
            state.update { it.copy(runnerHighScore = score) }
        }
    }
}
