package com.example.formula

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import com.example.data.catalog.FormulaCategory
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
class FormulaSearchRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun typoSearch_showsDidYouMeanAndAppliesCorrection() {
        val viewModel = FormulaLibraryViewModel()

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_search_input").performTextInput("pythagorian")
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()

        assertEquals("geo_pythagorean", viewModel.uiState.value.filteredFormulas.first().id)
        composeRule.onNodeWithTag("formula_card_geo_pythagorean").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_search_did_you_mean").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals("pythagorean", viewModel.uiState.value.searchQuery)
        assertEquals("geo_pythagorean", viewModel.uiState.value.filteredFormulas.first().id)
    }

    @Test
    fun symbolSearch_andClearButton_restoreFullList() {
        val viewModel = FormulaLibraryViewModel()

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_search_input").performTextInput("πr²")
        composeRule.waitForIdle()
        assertEquals("geo_circle_area", viewModel.uiState.value.filteredFormulas.first().id)
        composeRule.onNodeWithTag("formula_card_geo_circle_area").assertIsDisplayed()

        composeRule.onNodeWithTag("formula_search_clear_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("", viewModel.uiState.value.searchQuery)
        assertEquals(139, viewModel.uiState.value.filteredFormulas.size)
    }

    @Test
    fun emptyStateInCategory_offersSearchAllAndClearActions() {
        val viewModel = FormulaLibraryViewModel()
        viewModel.selectCategory(FormulaCategory.GEOMETRY)

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(viewModel = viewModel, onOpenMenu = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_search_input").performTextInput("ohm")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("formula_empty_state").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_empty_search_all_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals(null, viewModel.uiState.value.selectedCategory)
        assertEquals("phys_ohm", viewModel.uiState.value.filteredFormulas.first().id)
        composeRule.onNodeWithTag("formula_card_phys_ohm").assertIsDisplayed()

        // Test genuine empty query with no results + clear button
        composeRule.onNodeWithTag("formula_search_input").performTextClearance()
        composeRule.onNodeWithTag("formula_search_input").performTextInput("zzzzqxjkp")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_empty_clear_search_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(139, viewModel.uiState.value.filteredFormulas.size)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h640dp")
    fun darkThemeNarrowScreenAndLargeFont_searchRendersCleanly() {
        val viewModel = FormulaLibraryViewModel()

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

        composeRule.onNodeWithTag("formula_search_input").performTextInput("circumfrence")
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()

        assertTrue(viewModel.uiState.value.filteredFormulas.isNotEmpty())
        assertEquals("geo_circle_circumference", viewModel.uiState.value.filteredFormulas.first().id)
        composeRule.onNodeWithTag("formula_search_did_you_mean").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_card_geo_circle_circumference").assertIsDisplayed()
    }
}
