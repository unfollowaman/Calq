package com.example.calculator

import com.example.fakes.FakeCalculationDao

import android.animation.ValueAnimator
import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.math.AngleUnit
import com.example.ui.screens.CalculatorScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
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
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class Phase2CalculatorHotPathRobolectricTest {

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

    @Test
    fun calculatorScreen_saveEligibilityAndDialogConfirmWorkWithoutLegacyUiStateMirror() {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)
        val savedRecords = mutableListOf<Triple<String, String, String>>()

        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { expr, result, title ->
                            savedRecords.add(Triple(expr, result, title))
                        }
                    )
                }
            }
            composeTestRule.waitForIdle()

            // Initial empty state -> Save disabled
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsNotEnabled()

            // Plain number -> Save enabled
            composeTestRule.onNodeWithTag("key_4").performClick()
            composeTestRule.onNodeWithTag("key_2").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsEnabled()

            // Incomplete trailing operator -> Save disabled
            composeTestRule.onNodeWithTag("key_divide").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsNotEnabled()

            // Division by zero -> Save disabled, Undefined displayed
            composeTestRule.onNodeWithTag("key_0").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("Undefined")
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsNotEnabled()

            // Clear & compute valid scientific expression -> Save enabled
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(260L)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsNotEnabled()

            composeTestRule.onNodeWithTag("toggle_mode_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("key_sin").performClick()
            composeTestRule.waitForIdle()
            // Incomplete "sin(" -> Save disabled
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsNotEnabled()

            composeTestRule.onNodeWithTag("key_3").performClick()
            composeTestRule.onNodeWithTag("key_0").performClick()
            composeTestRule.onNodeWithTag("key_paren_close").performClick()
            composeTestRule.waitForIdle()
            assertEquals(AngleUnit.DEG, vm.sessionState.value.angleUnit)
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("0.5")
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsEnabled()

            // Open Save Dialog -> shows expression preview & confirms save
            composeTestRule.onNodeWithTag("save_calculation_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("sin(30) = 0.5").assertIsDisplayed()
            composeTestRule.onNodeWithTag("save_calculation_title_input").performTextInput("Half Sine")
            composeTestRule.onNodeWithTag("confirm_save_calculation_button").performClick()
            composeTestRule.waitForIdle()

            assertEquals(1, savedRecords.size)
            assertEquals(Triple("sin(30)", "0.5", "Half Sine"), savedRecords[0])
            // Confirm production screen never materialized legacy CalculatorUiState
            assertEquals(0, vm.legacyUiStateProjectionCount)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun rapidClearSequenceAndMidVanishInterruption_stayVisuallyCleanInDarkTheme() {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = true) {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            // Compute 7 × 8 = 56
            composeTestRule.onNodeWithTag("key_7").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("56")

            // Rapid C followed immediately by AC mid-vanish
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(30L)
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(260L)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
            composeTestRule.onAllNodesWithTag("display_main_text").assertCountEquals(1)
            assertFalse(vm.sessionState.value.lastClearHadContent)

            // Type new expression, C, type mid-vanish, and tap C again immediately
            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("9")
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(25L)
            composeTestRule.onNodeWithTag("key_3").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("3")

            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(260L)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
            assertTrue(vm.sessionState.value.lastClearHadContent)
            assertEquals(0, vm.legacyUiStateProjectionCount)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun reducedMotionClearAndRapidTyping_updatesAuthoritativeSessionCleanly() {
        setAnimatorDurationScale(0f)
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_1").performClick()
            composeTestRule.onNodeWithTag("key_2").performClick()
            composeTestRule.onNodeWithTag("key_add").performClick()
            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("20")
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
            assertEquals("", vm.sessionState.value.expression)
            assertEquals(0, vm.legacyUiStateProjectionCount)
        } finally {
            tactile.release()
        }
    }
}
