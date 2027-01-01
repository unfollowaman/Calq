package com.example.calculator

import com.example.fakes.FakeCalculationDao

import android.animation.ValueAnimator
import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.ui.screens.CalculatorScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import org.junit.After
import org.junit.Assert.assertEquals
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
class ClearVanishRobolectricTest {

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
    fun portraitClear_playsVanishChoreographyWithoutDuplicatingSemanticsAndPreservesHistory() {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_2").performClick()
            composeTestRule.onNodeWithTag("key_add").performClick()
            composeTestRule.onNodeWithTag("key_3").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("5")
            composeTestRule.onNodeWithTag("key_clear").performClick()

            // Mid-vanish: single display_main_text node exists and state already holds cleared "0"
            composeTestRule.mainClock.advanceTimeBy(60L)
            composeTestRule.onAllNodesWithTag("display_main_text").assertCountEquals(1)
            composeTestRule.onAllNodesWithTag("display_expression_text").assertCountEquals(1)

            // After full vanish + zero settle window: resting "0" is settled and visible
            composeTestRule.mainClock.advanceTimeBy(220L)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
            assertTrue(vm.uiState.value.clearEventId >= 1L)
            assertTrue(vm.uiState.value.lastClearHadContent)
            assertEquals(1, vm.uiState.value.persistedHistory.size)

            // AC while already at "0" completes clean pulse with zero errors
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(200L)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
            assertEquals(false, vm.uiState.value.lastClearHadContent)
            assertEquals(1, vm.uiState.value.persistedHistory.size)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun midVanishTypingInterruption_immediatelyCancelsVanishAndDisplaysNewDigit() {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_4").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_5").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("20")

            // Trigger C, step 40ms into vanish, then immediately tap 7
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(40L)
            composeTestRule.onNodeWithTag("key_7").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("7")
            composeTestRule.onNodeWithTag("display_expression_text").assertTextEquals("7")
            assertEquals("7", vm.uiState.value.displayValue)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun errorStateClear_vanishesErrorAndSupportingDetailCleanly() {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_5").performClick()
            composeTestRule.onNodeWithTag("key_divide").performClick()
            composeTestRule.onNodeWithTag("key_0").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("Undefined")
            composeTestRule.onNodeWithTag("display_error_detail_text").assertIsDisplayed()

            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(260L)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
            composeTestRule.onAllNodesWithTag("display_error_detail_text").assertCountEquals(0)
        } finally {
            tactile.release()
        }
    }

    @Test
    @Config(sdk = [33], qualifiers = "w840dp-h390dp-xxhdpi")
    fun landscapeClear_playsVanishChoreographyCleanly() {
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("calculator_landscape_layout").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.onNodeWithTag("key_subtract").performClick()
            composeTestRule.onNodeWithTag("key_4").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("5")

            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.mainClock.advanceTimeBy(260L)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
        } finally {
            tactile.release()
        }
    }

    @Test
    fun reducedMotion_snapsClearImmediatelyWithoutDelay() {
        setAnimatorDurationScale(0f)
        val dao = FakeCalculationDao()
        val vm = CalculatorViewModel(CalculationRepository(dao))
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    CalculatorScreen(
                        viewModel = vm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_add").performClick()
            composeTestRule.onNodeWithTag("key_1").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("display_main_text").assertTextEquals("9")

            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("display_main_text").assertIsDisplayed().assertTextEquals("0")
        } finally {
            tactile.release()
        }
    }
}
