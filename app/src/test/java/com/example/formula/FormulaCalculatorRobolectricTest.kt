package com.example.formula

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.FormulaLibraryViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class FormulaCalculatorRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tier1_directNumericCalculationAndClear() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("geo_circle_area")

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_calculator_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_input_radius_r").performTextInput("2")
        composeRule.onNodeWithTag("formula_calculate_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_output_area_a").assertTextContains("12.566", substring = true)

        composeRule.onNodeWithTag("formula_clear_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_result_card").assertDoesNotExist()
    }

    @Test
    fun tier2_modeSwitchingComplexRootsAndAngleToggle() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("alg_quadratic")

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_input_coeff_a").performTextInput("1")
        composeRule.onNodeWithTag("formula_input_coeff_b").performTextInput("0")
        composeRule.onNodeWithTag("formula_input_coeff_c").performTextInput("4")
        composeRule.onNodeWithTag("formula_calculate_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_output_roots_x").assertTextContains("i", substring = true)

        // Switch to trig formula with DEG/RAD chips
        composeRule.runOnIdle { viewModel.openFormulaById("trig_double_sin") }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_angle_DEG").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_angle_RAD").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_input_angle_theta").performTextInput("45")
        composeRule.onNodeWithTag("formula_calculate_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_output_sin_2theta_out").assertTextContains("1", substring = true)

        // Mode switch check on Pythagorean
        composeRule.runOnIdle { viewModel.openFormulaById("geo_pythagorean") }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_mode_solve_leg_a").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_input_hyp_c").performTextInput("5")
        composeRule.onNodeWithTag("formula_input_leg_b").performTextInput("4")
        composeRule.onNodeWithTag("formula_calculate_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_output_leg_a").assertTextContains("3", substring = true)
    }

    @Test
    fun tier3_structuredNumberListBulkPasteAndCoordinateInput() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("prob_mean")

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_list_item_data_x_0").performTextInput("10")
        composeRule.onNodeWithTag("formula_list_item_data_x_1").performTextInput("20")
        composeRule.onNodeWithTag("formula_list_item_data_x_2").performTextInput("30")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_list_count_data_x").assertTextContains("3 valid", substring = true)

        composeRule.onNodeWithTag("formula_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_output_mean_x").assertTextContains("20", substring = true)

        // Switch to coordinate input
        composeRule.runOnIdle { viewModel.openFormulaById("coord_distance") }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_input_x1").performTextInput("0")
        composeRule.onNodeWithTag("formula_input_y1").performTextInput("0")
        composeRule.onNodeWithTag("formula_input_x2").performTextInput("3")
        composeRule.onNodeWithTag("formula_input_y2").performTextInput("4")
        composeRule.onNodeWithTag("formula_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_output_dist_d").assertTextContains("5", substring = true)
    }

    @Test
    fun tier4_referenceOnlyShowsBannerAndNoCalculateButton() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("calc_ftc")

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_reference_only_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Reference Formula").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_calculate_button").assertDoesNotExist()
    }

    @Test
    fun darkTheme_rendersErrorBannerAndCopyBookmarkControls() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("geo_heron")

        composeRule.setContent {
            CalqTheme(darkTheme = true) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        // Copy & Bookmark controls remain visible and accessible above the fold
        composeRule.onNodeWithTag("formula_copy_button").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_detail_bookmark_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Invalid triangle triggers Outside Valid Domain error banner
        composeRule.onNodeWithTag("formula_input_side_a").performTextInput("1")
        composeRule.onNodeWithTag("formula_input_side_b").performTextInput("2")
        composeRule.onNodeWithTag("formula_input_side_c").performTextInput("10")
        composeRule.onNodeWithTag("formula_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_error_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Outside Valid Domain").assertIsDisplayed()
    }

    @Test
    fun multiOutputAndPairedListPasteAddRemoveWork() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.openFormulaById("alg_cramer_2x2")

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_input_sys_a").performTextInput("2")
        composeRule.onNodeWithTag("formula_input_sys_b").performTextInput("1")
        composeRule.onNodeWithTag("formula_input_sys_e").performTextInput("5")
        composeRule.onNodeWithTag("formula_input_sys_c").performTextInput("1")
        composeRule.onNodeWithTag("formula_input_sys_d").performTextInput("-1")
        composeRule.onNodeWithTag("formula_input_sys_f").performTextInput("1")
        composeRule.onNodeWithTag("formula_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_output_sol_x").performScrollTo().assertTextContains("2", substring = true)
        composeRule.onNodeWithTag("formula_output_sol_y").performScrollTo().assertTextContains("1", substring = true)

        // Paired list add/paste/calculate on linear regression
        composeRule.runOnIdle { viewModel.openFormulaById("stat_linear_regression") }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_paired_add_xy_pairs").performScrollTo().performClick()
        composeRule.onNodeWithText("Paste pairs").performScrollTo().performClick()
        composeRule.onNodeWithTag("formula_paired_paste_xy_pairs").performScrollTo().performTextInput("1, 3\n2, 5\n3, 7")
        composeRule.onNodeWithText("Apply pairs").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_paired_count_xy_pairs").assertTextContains("3 valid", substring = true)
        composeRule.onNodeWithTag("formula_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_output_slope_b1").performScrollTo().assertTextContains("2", substring = true)
        composeRule.onNodeWithTag("formula_output_intercept_b0").performScrollTo().assertTextContains("1", substring = true)
    }
}
