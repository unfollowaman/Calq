package com.example

import android.content.Context
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.CalculationRepository
import com.example.data.CalqDatabase
import com.example.data.FormulaBookmarkRepository
import com.example.data.FormulaCatalog
import com.example.data.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.math.AngleUnit
import com.example.math.MatrixResult
import com.example.math.NumberFormatStyle
import com.example.ui.CalculatorScreen
import com.example.ui.CalqAppShell
import com.example.ui.GraphingScreen
import com.example.ui.MatrixScreen
import com.example.ui.SavedCalculationsScreen
import com.example.ui.components.PaperUnfoldRotationYKey
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Source-grounded UI obstacle verification suite covering Obstacles #1, #2, #3, #4, and #5:
 * - Obstacle #1: Home Calculator header aligns hamburger trigger to top-left matching left drawer.
 * - Obstacle #2: Formula Detail (<-) leaks top-level left-edge drawer swipe gesture.
 * - Obstacle #3: Graphing lacks tap-to-edit on plotted rows, cursor-aware helper chips, and keyboard Done submission.
 * - Obstacle #4: Graphing canvas lacks tap-to-trace / curve coordinate readout.
 * - Obstacle #5: Matrix grid & CalqDialog forms lack keyboard Next/Done traversal and dialog scroll safety.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class UiObstaclesAuditRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    // =========================================================================
    // OBSTACLE 1: Top-Left Hamburger Menu Alignment (Portrait & Landscape)
    // =========================================================================

    @Test
    fun obstacle1a_portraitCalculatorHeader_placesHamburgerTopLeft() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Portrait: [Hamburger] [Logo] ... [Share] [Save] [Scientific]
            composeTestRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
            val pMenu = composeTestRule.onNodeWithTag("hamburger_menu_button").getUnclippedBoundsInRoot()
            val pLogo = composeTestRule.onNodeWithTag("calculator_brand_logo").getUnclippedBoundsInRoot()
            val pShare = composeTestRule.onNodeWithTag("share_calculation_button").getUnclippedBoundsInRoot()
            val pSave = composeTestRule.onNodeWithTag("save_calculation_button").getUnclippedBoundsInRoot()
            val pSci = composeTestRule.onNodeWithTag("toggle_mode_button").getUnclippedBoundsInRoot()

            assertTrue("Portrait hamburger must sit at top-left leading edge (left=${pMenu.left})", pMenu.left <= 24.dp)
            assertTrue(
                "Portrait header must be Hamburger < Logo < Share < Save < Scientific",
                pMenu.right <= pLogo.left &&
                    pLogo.right <= pShare.left &&
                    pShare.left < pSave.left &&
                    pSave.left < pSci.left
            )
        } finally {
            tactile.release()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w915dp-h412dp")
    fun obstacle1b_landscapeCalculatorHeader_placesHamburgerTopLeft() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(915.dp).height(412.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Landscape: [Hamburger] [Logo] [Save] [Share] | [Display]
            composeTestRule.onNodeWithTag("calculator_landscape_layout").assertIsDisplayed()
            val lMenu = composeTestRule.onNodeWithTag("hamburger_menu_button").getUnclippedBoundsInRoot()
            val lLogo = composeTestRule.onNodeWithTag("calculator_brand_logo").getUnclippedBoundsInRoot()
            val lSave = composeTestRule.onNodeWithTag("save_calculation_button").getUnclippedBoundsInRoot()
            val lShare = composeTestRule.onNodeWithTag("share_calculation_button").getUnclippedBoundsInRoot()

            assertTrue("Landscape hamburger must sit at top-left leading edge (left=${lMenu.left})", lMenu.left <= 24.dp)
            assertTrue(
                "Landscape header must be Hamburger < Logo < Save < Share",
                lMenu.right <= lLogo.left &&
                    lLogo.right <= lSave.left &&
                    lSave.left < lShare.left
            )
        } finally {
            tactile.release()
        }
    }

    // =========================================================================
    // OBSTACLE 2: Formula Detail Screen Must Lock Root Drawer Edge Swipe
    // =========================================================================

    @Test
    fun obstacle2_formulaDetailScreen_disablesLeftEdgeNavigationDrawerSwipe() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()
        val firstFormula = FormulaCatalog.allFormulas.first()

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

            // Navigate to Formula Library via drawer
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_formula_library").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("formula_library_screen").assertIsDisplayed()

            // Drawer must still be folded shut before opening detail (-95deg)
            val closedAngle = composeTestRule
                .onNodeWithTag("paper_unfold_perspective_container")
                .fetchSemanticsNode()
                .config[PaperUnfoldRotationYKey]
            assertTrue("Drawer should start folded closed (rotationY=$closedAngle)", closedAngle <= -94.9f)

            // Open a formula detail sub-screen (`<-` Back header)
            composeTestRule.onNodeWithTag("formula_card_${firstFormula.id}").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("formula_detail_screen").assertIsDisplayed()

            // Left-edge swipe must NOT open the root navigation drawer while on the child detail screen
            composeTestRule.onNodeWithTag("formula_detail_screen").performTouchInput {
                swipeRight(startX = 2f, endX = 320f)
            }
            composeTestRule.waitForIdle()

            val afterSwipeAngle = composeTestRule
                .onNodeWithTag("paper_unfold_perspective_container")
                .fetchSemanticsNode()
                .config[PaperUnfoldRotationYKey]
            assertTrue(
                "Root drawer should remain folded closed on Formula Detail left-edge swipe (rotationY=$afterSwipeAngle)",
                afterSwipeAngle <= -94.9f
            )
        } finally {
            db.close()
        }
    }

    // =========================================================================
    // OBSTACLE 3: Graphing Tap-to-Edit Row, Cursor-Aware Chips & IME Done
    // =========================================================================

    @Test
    fun obstacle3_graphing_supportsTapToEditRowCursorInsertionAndKeyboardDone() {
        val vm = GraphingViewModel()
        val originalQuadId = vm.uiState.value.functions[1].id
        val originalQuadColor = vm.uiState.value.functions[1].colorArgb

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                    GraphingScreen(
                        viewModel = vm,
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // 1. Tap the second plotted function row ("0.2x^2 - 2") to load it into f(x) = editor
        composeTestRule.onNodeWithTag("graph_function_list").assertIsDisplayed()
        composeTestRule.onNodeWithText("0.2x^2 - 2").performClick()
        composeTestRule.waitForIdle()
        assertEquals("0.2x^2 - 2", vm.uiState.value.inputExpression)
        composeTestRule.onNodeWithTag("graph_add_function_button").assertTextContains("Save")

        // 2. Replace expression with "cos()" and move cursor inside parentheses to insert "x" via chip
        composeTestRule.onNodeWithTag("graph_function_input").performTextReplacement("cos()")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("graph_function_input").performSemanticsAction(SemanticsActions.SetSelection) {
            it(4, 4, true)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("x").performClick()
        composeTestRule.waitForIdle()
        assertEquals("cos(x)", vm.uiState.value.inputExpression)

        // 3. Submit edit via keyboard Done action (must update existing row in-place preserving id & color)
        composeTestRule.onNodeWithTag("graph_function_input").performImeAction()
        composeTestRule.waitForIdle()

        assertEquals(2, vm.uiState.value.functions.size)
        val updated = vm.uiState.value.functions[1]
        assertEquals(originalQuadId, updated.id)
        assertEquals(originalQuadColor, updated.colorArgb)
        assertEquals("cos(x)", updated.expression)
        assertEquals("", vm.uiState.value.inputExpression)
    }

    // =========================================================================
    // OBSTACLE 4: Graphing Canvas Tap-to-Trace Coordinate Inspection
    // =========================================================================

    @Test
    fun obstacle4_graphingCanvas_tapRevealsCoordinateTraceAndDismissesCleanly() {
        val vm = GraphingViewModel()

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                    GraphingScreen(
                        viewModel = vm,
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Default viewport is centered at (0, 0) and sin(x) passes directly through (0, 0) at canvas center.
        composeTestRule.onNodeWithTag("graph_canvas_container").performTouchInput {
            click(center)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("graph_trace_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("graph_trace_badge").assert(
            hasAnyDescendant(hasText("sin(x)", substring = true))
        )
        composeTestRule.onNodeWithTag("graph_trace_badge").assert(
            hasAnyDescendant(hasText("x = 0", substring = true))
        )

        // Panning must still pan viewport smoothly without breaking gestures
        val oldCenterX = vm.uiState.value.viewport.centerX
        composeTestRule.onNodeWithTag("graph_canvas_container").performTouchInput {
            swipeLeft()
        }
        composeTestRule.waitForIdle()
        assertTrue(vm.uiState.value.viewport.centerX != oldCenterX)

        // Tapping trace clear button dismisses badge
        composeTestRule.onNodeWithTag("graph_trace_clear").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("graph_trace_badge").assertDoesNotExist()
    }

    // =========================================================================
    // OBSTACLE 5: Matrix Cell Next/Done Traversal & Dialog Scroll/IME Support
    // =========================================================================

    @Test
    fun obstacle5a_matrixCells_supportKeyboardNextTraversalAndDoneToCompute() {
        val vm = MatrixViewModel()
        lateinit var hostView: View

        composeTestRule.setContent {
            hostView = androidx.compose.ui.platform.LocalView.current
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                    MatrixScreen(
                        viewModel = vm,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Focus first cell A[0,0]: must advertise IME_ACTION_NEXT
        composeTestRule.onNodeWithTag("matrix_a_cell_0_0").performClick()
        composeTestRule.waitForIdle()
        val infoFirst = EditorInfo()
        composeTestRule.runOnUiThread { hostView.onCreateInputConnection(infoFirst) }
        assertEquals(
            EditorInfo.IME_ACTION_NEXT,
            infoFirst.imeOptions and EditorInfo.IME_MASK_ACTION
        )

        // Stepping via IME Next from A[0,0] across Matrix A (4 steps) and Matrix B (3 steps) reaches B[1,1]
        composeTestRule.onNodeWithTag("matrix_a_cell_0_0").performImeAction()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("matrix_a_cell_0_1").performTextReplacement("7")
        composeTestRule.onNodeWithTag("matrix_a_cell_0_1").performImeAction()
        composeTestRule.waitForIdle()
        assertEquals("7", vm.uiState.value.matrixA.cells[0][1])

        // Focus last active field B[1,1]: must advertise IME_ACTION_DONE and trigger Compute on Done
        composeTestRule.onNodeWithTag("matrix_b_cell_1_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        val infoLast = EditorInfo()
        composeTestRule.runOnUiThread { hostView.onCreateInputConnection(infoLast) }
        assertEquals(
            EditorInfo.IME_ACTION_DONE,
            infoLast.imeOptions and EditorInfo.IME_MASK_ACTION
        )

        composeTestRule.onNodeWithTag("matrix_b_cell_1_1").performImeAction()
        composeTestRule.waitForIdle()

        assertTrue(
            "Pressing keyboard Done on the final matrix cell must compute the result",
            vm.uiState.value.result is MatrixResult.MatrixOutput
        )
    }

    @Test
    fun obstacle5b_savedCalculationDialog_isScrollableAndSupportsNextDoneKeyboardActions() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        SavedCalculationsScreen(
                            viewModel = savedVm,
                            numberFormat = NumberFormatStyle.STANDARD,
                            angleUnit = AngleUnit.DEG,
                            onOpenMenu = {},
                            onRecallSaved = {},
                            onDeleteSavedItem = {}
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Open "New saved calculation" dialog
            composeTestRule.onNodeWithTag("add_saved_calculation_button").performClick()
            composeTestRule.waitForIdle()

            // Dialog body must support vertical scrolling so IME never traps action buttons offscreen
            composeTestRule.onNode(hasScrollAction()).assertExists()

            // Title -> IME Next -> Expression -> IME Done -> saves directly
            composeTestRule.onNodeWithTag("new_saved_title_input").performClick()
            composeTestRule.onNodeWithTag("new_saved_title_input").performTextInput("Area Quick")
            composeTestRule.onNodeWithTag("new_saved_title_input").performImeAction()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("new_saved_expression_input").performTextInput("6 * 7")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("new_saved_expression_input").performImeAction()
            composeTestRule.waitForIdle()

            // Dialog dismissed and saved item persisted
            composeTestRule.onNodeWithTag("new_saved_expression_input").assertDoesNotExist()
            composeTestRule.onAllNodesWithText("Area Quick").fetchSemanticsNodes().let {
                assertFalse("Saved item should appear in list", it.isEmpty())
            }
        } finally {
            db.close()
        }
    }
}
