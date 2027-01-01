package com.example.formula

import com.example.fakes.FakeFormulaBookmarkDao

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.catalog.FormulaCatalog
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.FormulaLibraryViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class FormulaLibraryRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun expandedCatalogue_categoryFilter_search_detail_bookmark_andBack() {
        val dao = FakeFormulaBookmarkDao()
        val repo = FormulaBookmarkRepository(dao)
        val viewModel = FormulaLibraryViewModel(repo)

        composeRule.setContent {
            CalqTheme(darkTheme = false) {
                FormulaLibraryScreen(
                    viewModel = viewModel,
                    onOpenMenu = {},
                    onNavigateBack = {}
                )
            }
        }
        composeRule.waitForIdle()

        // All-category view displays the full expanded catalogue.
        composeRule.onNodeWithTag("formula_library_screen").assertIsDisplayed()
        assertEquals(FormulaCatalog.allFormulas.size, viewModel.uiState.value.filteredFormulas.size)

        // Filter to a new category (Commercial Math) via its chip.
        composeRule.onNodeWithTag("formula_category_COMMERCIAL_MATH")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("formula_card_fin_emi"))
        composeRule.onNodeWithTag("formula_card_fin_emi").assertIsDisplayed()

        // Switch back to All and search by alias.
        composeRule.onNodeWithTag("formula_category_ALL")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("formula_search_input").performTextInput("Sridharacharya")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_card_alg_quadratic").assertIsDisplayed()

        // Open detail screen, bookmark formula, verify detail content, then navigate back.
        composeRule.onNodeWithTag("formula_card_alg_quadratic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formula_detail_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Quadratic Formula").assertIsDisplayed()
        composeRule.onNodeWithTag("formula_detail_bookmark_button").performClick()
        composeRule.waitForIdle()
        assertEquals("alg_quadratic", viewModel.uiState.value.selectedFormula?.id)

        // Return to list via ViewModel back action.
        composeRule.runOnIdle { viewModel.closeFormulaDetail() }
        composeRule.waitForIdle()
        assertNull(viewModel.uiState.value.selectedFormula)
        composeRule.onNodeWithTag("formula_list").assertIsDisplayed()
    }
}
