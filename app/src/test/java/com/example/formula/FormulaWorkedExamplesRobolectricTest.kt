package com.example.formula

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.FormulaLibraryViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class FormulaWorkedExamplesRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun executableFormula_expandSwitchAndTryWithoutOverwritingEarly() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("alg_quadratic")

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        // Enter custom user values first
        composeRule.onNodeWithTag("formula_input_coeff_a").performTextInput("7")
        composeRule.waitForIdle()

        // Scroll LazyColumn to the worked examples item (index 6) and expand
        composeRule.onNodeWithTag("formula_detail_list").performScrollToIndex(6)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worked_examples_toggle").performClick()
        composeRule.mainClock.advanceTimeBy(400)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_detail_list")
            .performScrollToNode(hasTestTag("worked_examples_switcher"))
        composeRule.onNodeWithTag("worked_examples_switcher").assertIsDisplayed()
        composeRule.onNodeWithTag("worked_example_card_ex_alg_quadratic_real").assertIsDisplayed()

        // Switch to complex roots example — user input "7" must remain untouched!
        composeRule.onNodeWithTag("worked_example_chip_ex_alg_quadratic_complex").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worked_example_card_ex_alg_quadratic_complex").assertIsDisplayed()
        assertEquals("7", viewModel.uiState.value.calculatorState.scalarInputs["coeff_a"])

        // Swipe up inside LazyColumn so the bottom Try button of the tall card is fully visible
        repeat(4) {
            composeRule.onNodeWithTag("formula_detail_list").performTouchInput { swipeUp() }
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("worked_example_try_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals("1", viewModel.uiState.value.calculatorState.scalarInputs["coeff_a"])
        assertEquals("2", viewModel.uiState.value.calculatorState.scalarInputs["coeff_b"])
        assertEquals("5", viewModel.uiState.value.calculatorState.scalarInputs["coeff_c"])
        composeRule.onNodeWithTag("formula_detail_list").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worked_example_loaded_notice").assertIsDisplayed()

        // Scroll back to calculator result card to confirm complex root output
        composeRule.onNodeWithTag("formula_detail_list")
            .performScrollToNode(hasTestTag("formula_output_roots_x"))
        composeRule.onNodeWithTag("formula_output_roots_x").assertTextContains("i", substring = true)
    }

    @Test
    fun conceptualReferenceOnlyFormula_showsBadgeAndNoTryButton() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("calc_power_deriv")

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_reference_only_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_detail_list").performScrollToIndex(6)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worked_examples_toggle").performClick()
        composeRule.mainClock.advanceTimeBy(400)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_detail_list")
            .performScrollToNode(hasTestTag("worked_example_conceptual_badge"))
        composeRule.onNodeWithTag("worked_example_conceptual_badge").assertIsDisplayed()

        composeRule.onNodeWithTag("formula_detail_list").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worked_example_answer_box").assertIsDisplayed()
        composeRule.onNodeWithTag("worked_example_try_button").assertDoesNotExist()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h640dp")
    fun darkThemeNarrowScreenAndLargeFont_rendersWorkedExamplesCleanly() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("geo_pythagorean")
        viewModel.toggleExamplesExpanded()

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
            ) {
                CalqTheme(darkTheme = true) {
                    FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_detail_list").performScrollToIndex(6)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worked_examples_section").assertExists()

        repeat(6) {
            composeRule.onNodeWithTag("formula_detail_list").performTouchInput { swipeUp() }
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("worked_example_answer_box").assertIsDisplayed()
        composeRule.onNodeWithTag("worked_example_try_button").assertIsDisplayed()
        assertTrue(viewModel.uiState.value.isExamplesExpanded)
    }
}
