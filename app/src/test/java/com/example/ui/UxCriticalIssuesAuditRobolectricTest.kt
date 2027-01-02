package com.example.ui

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Insets as AndroidInsets
import android.text.InputType
import android.view.View
import android.view.WindowInsets as PlatformWindowInsets
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.catalog.FormulaCatalog
import com.example.data.local.SavedCalculationEntity
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.ui.screens.CalculatorScreen
import com.example.ui.CalqAppShell
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorMode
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
 * Audit verification suite directly observing all 5 top-priority UI/UX defects
 * before resolution, and verifying their optimal fixes afterward.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class UxCriticalIssuesAuditRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    // =========================================================================
    // ISSUE 1: Post-Equals / Post-Recall Backspace, Broken Negation, Display Copy
    // =========================================================================

    @Test
    fun issue1_backspaceAfterEqualsAndRecall_editsLastTokenInsteadOfWipingToZero() {
        val vm = CalculatorViewModel()

        // Evaluate 125 + 40 = 165
        "125".forEach { vm.onDigit(it.toString()) }
        vm.onOperator("+")
        "40".forEach { vm.onDigit(it.toString()) }
        vm.onEquals()
        assertEquals("125 + 40", vm.sessionState.value.expression)
        assertEquals("165", vm.sessionState.value.displayValue)

        // Tapping Backspace after `=` must remove only '0' -> "125 + 4", NOT wipe to "0"
        vm.onBackspace()
        assertEquals("125 + 4", vm.sessionState.value.expression)
        assertFalse(vm.sessionState.value.isNewCalculation)
        assertEquals("129", vm.sessionState.value.primaryResultText)

        // Recall from History, then Backspace must edit expression cleanly
        vm.recallCalculation(CalculationEntity(id = 1L, expression = "15 × 32", result = "480"))
        vm.onBackspace()
        assertEquals("15 × 3", vm.sessionState.value.expression)
        assertEquals("45", vm.sessionState.value.primaryResultText)

        // Recall from Saved, then Backspace must edit expression cleanly
        vm.recallSavedCalculation(
            SavedCalculationEntity(id = 2L, title = "Sample", expression = "100 + 25", result = "125")
        )
        vm.onBackspace()
        assertEquals("100 + 2", vm.sessionState.value.expression)
        assertEquals("102", vm.sessionState.value.primaryResultText)
    }

    @Test
    fun issue1_negate_handlesPowerOpenParenAndClosedGroupWithoutBreakingSyntax() {
        val vm = CalculatorViewModel()

        // Case A: Power exponent: 10^2 -> 10^(-2) -> 10^2
        vm.onDigit("1")
        vm.onDigit("0")
        vm.onScientificFunction("pow") // "10^"
        vm.onDigit("2")
        assertEquals("10^2", vm.sessionState.value.expression)
        vm.onNegate()
        assertEquals("10^(-2)", vm.sessionState.value.expression)
        assertEquals("0.01", vm.sessionState.value.liveResultPreview)
        vm.onNegate()
        assertEquals("10^2", vm.sessionState.value.expression)
        assertEquals("100", vm.sessionState.value.liveResultPreview)

        // Case B: Inside unclosed function/group: sin(30 -> sin(-30 -> sin(30
        vm.onClear()
        vm.onScientificFunction("sin") // "sin("
        vm.onDigit("3")
        vm.onDigit("0")
        vm.onNegate()
        assertEquals("sin(-30", vm.sessionState.value.expression)
        assertEquals("-0.5", vm.sessionState.value.liveResultPreview)
        vm.onNegate()
        assertEquals("sin(30", vm.sessionState.value.expression)
        assertEquals("0.5", vm.sessionState.value.liveResultPreview)

        // Case C: Trailing closed parenthesized group / function: sin(30) -> -sin(30) -> sin(30)
        vm.onParenthesis(false) // "sin(30)"
        vm.onNegate()
        assertEquals("-sin(30)", vm.sessionState.value.expression)
        assertEquals("-0.5", vm.sessionState.value.liveResultPreview)
        vm.onNegate()
        assertEquals("sin(30)", vm.sessionState.value.expression)
        assertEquals("0.5", vm.sessionState.value.liveResultPreview)
    }

    @Test
    fun issue1_displayProvidesCopyActionAndDoubleTapDoesNotDelete() {
        val vm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.clearPrimaryClip()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = vm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_4").performClick()
            composeTestRule.onNodeWithTag("key_2").performClick()
            composeTestRule.onNodeWithTag("key_add").performClick()
            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            // Double-tapping display must NOT erase or truncate the expression/result
            composeTestRule.onNodeWithTag("calculator_display").performTouchInput {
                doubleClick(center)
            }
            composeTestRule.waitForIdle()
            assertEquals("42 + 8", vm.sessionState.value.expression)
            assertEquals("50", vm.sessionState.value.primaryResultText)

            // Explicit copy button copies result cleanly to clipboard
            composeTestRule.onNodeWithTag("copy_result_button")
                .assertIsDisplayed()
                .assertIsEnabled()
                .performClick()
            composeTestRule.waitForIdle()

            val clipText = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
            assertEquals("50", clipText)
        } finally {
            tactile.release()
        }
    }

    // =========================================================================
    // ISSUE 2: Angle Unit Indicator/Toggle on Calculator + Landscape Parity
    // =========================================================================

    @Test
    fun issue2_portraitCalculator_displaysAndTogglesAngleUnitInline() {
        val prefsRepo = InMemoryPreferencesRepository()
        val vm = CalculatorViewModel(preferencesRepository = prefsRepo)
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = vm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Visible DEG indicator on main screen right away
            composeTestRule.onNodeWithTag("toggle_angle_button").assertIsDisplayed()
            composeTestRule.onNodeWithText("DEG").assertIsDisplayed()

            // Expand scientific, compute sin(90) -> 1 in DEG
            composeTestRule.onNodeWithTag("toggle_mode_button").performClick()
            composeTestRule.onNodeWithTag("key_sin").performClick()
            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.onNodeWithTag("key_0").performClick()
            composeTestRule.waitForIdle()
            assertEquals("1", vm.sessionState.value.primaryResultText)

            // Toggle DEG -> RAD inline and verify immediate live re-evaluation
            composeTestRule.onNodeWithTag("toggle_angle_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals(AngleUnit.RAD, vm.sessionState.value.angleUnit)
            composeTestRule.onNodeWithText("RAD").assertIsDisplayed()
            assertTrue(vm.sessionState.value.primaryResultText.startsWith("0.8939"))
        } finally {
            tactile.release()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w860dp-h410dp")
    fun issue2_landscapeCalculator_exposesInverseToggleAngleToggleShareAndMenu() {
        val vm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        var menuOpened = false
        var sharedText: String? = null

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(860.dp).height(410.dp)) {
                        CalculatorScreen(
                            viewModel = vm,
                            soundManager = tactile,
                            onOpenMenu = { menuOpened = true },
                            onSaveCalculation = { _, _, _ -> },
                            onShareCalculation = { sharedText = it }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("calculator_landscape_layout").assertIsDisplayed()
            composeTestRule.onNodeWithTag("toggle_angle_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("hamburger_menu_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("share_calculation_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_inverse").assertIsDisplayed()

            // Verify 2nd toggles inverse trig labels in landscape
            composeTestRule.onNodeWithTag("key_inverse").performClick()
            composeTestRule.waitForIdle()
            assertTrue(vm.sessionState.value.isInverse)
            composeTestRule.onNodeWithText("sin⁻¹").assertIsDisplayed()

            // Menu and Share actually work in landscape
            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("share_calculation_button").assertIsEnabled().performClick()
            assertEquals("9", sharedText)

            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            assertTrue(menuOpened)
        } finally {
            tactile.release()
        }
    }

    // =========================================================================
    // ISSUE 3: Unit Converter AC Position Trap, Real Mid-String Cursor, Result Copy
    // =========================================================================

    @Test
    fun issue3_unitConverter_movesAcAboveBackspaceSupportsCursorEditAndCopyOutput() {
        val vm = UnitConverterViewModel()
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.clearPrimaryClip()

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                    UnitConverterScreen(
                        viewModel = vm,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Clear (`AC`) must sit ABOVE Backspace in column 4, never in the bottom-right `=` trap
        val clearBounds = composeTestRule.onNodeWithTag("converter_clear_button").getUnclippedBoundsInRoot()
        val backspaceBounds = composeTestRule.onNodeWithTag("converter_key_backspace").getUnclippedBoundsInRoot()
        assertTrue(
            "AC (bottom=${clearBounds.bottom}) must sit above Backspace (top=${backspaceBounds.top})",
            clearBounds.bottom <= backspaceBounds.top
        )

        // Enter "125", tap near the left of the input text box to move cursor into middle, insert "9"
        composeTestRule.onNodeWithTag("converter_clear_button").performClick()
        composeTestRule.onNodeWithTag("converter_key_1").performClick()
        composeTestRule.onNodeWithTag("converter_key_2").performClick()
        composeTestRule.onNodeWithTag("converter_key_5").performClick()
        composeTestRule.waitForIdle()
        assertEquals("125", vm.uiState.value.inputText)

        // Tap at the left edge of the text display to place cursor at index 0
        composeTestRule.onNodeWithTag("converter_input_value_text").performTouchInput {
            click(Offset(x = 0f, y = centerY))
        }
        composeTestRule.onNodeWithTag("converter_key_9").performClick()
        composeTestRule.waitForIdle()
        assertEquals("9125", vm.uiState.value.inputText)

        // Copy converted output button copies converted number cleanly
        composeTestRule.onNodeWithTag("converter_copy_output_button")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        composeTestRule.waitForIdle()

        val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
        assertNotNull(copied)
        assertTrue("Copied output ($copied) should match converted feet", copied!!.startsWith("29937."))
    }

    // =========================================================================
    // ISSUE 4: Formula Library Missing IME Inset Handling & Signed Integer Keyboard
    // =========================================================================

    @Test
    fun issue4_formulaLibrary_resizesForImeAndAllowsSignedIntegerKeyboard() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val radicalFormula = FormulaCatalog.findById("alg_radical_rule")!!
        formulaVm.openFormulaDetail(radicalFormula)

        lateinit var hostView: View
        try {
            composeTestRule.setContent {
                hostView = LocalView.current
                CalqTheme {
                    Box(modifier = Modifier.fillMaxSize()) {
                        FormulaLibraryScreen(
                            viewModel = formulaVm,
                            onOpenMenu = {}
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Part A: Dispatch a 320px bottom IME WindowInset; content container bottom must shrink above IME
            val fullHeightBounds = composeTestRule.onNodeWithTag("formula_detail_content_host").getUnclippedBoundsInRoot()
            val imePx = 320
            composeTestRule.runOnUiThread {
                val insets = PlatformWindowInsets.Builder()
                    .setInsets(PlatformWindowInsets.Type.ime(), AndroidInsets.of(0, 0, 0, imePx))
                    .build()
                hostView.dispatchApplyWindowInsets(insets)
            }
            composeTestRule.waitForIdle()
            val imeHeightBounds = composeTestRule.onNodeWithTag("formula_detail_content_host").getUnclippedBoundsInRoot()
            assertTrue(
                "Formula detail host bottom (${imeHeightBounds.bottom}) must shrink when IME is visible (was ${fullHeightBounds.bottom})",
                imeHeightBounds.bottom < fullHeightBounds.bottom
            )

            // Part B: Focus signed INTEGER input `exp_m` ("Integer numerator exponent") and verify IME EditorInfo permits `-`
            composeTestRule.onNodeWithTag("formula_input_exp_m")
                .performScrollTo()
                .performClick()
            composeTestRule.waitForIdle()

            val editorInfo = EditorInfo()
            val ic = composeTestRule.runOnUiThread {
                hostView.onCreateInputConnection(editorInfo)
            }
            assertNotNull("Expected active InputConnection on focused formula field", ic)
            val inputClass = editorInfo.inputType and InputType.TYPE_MASK_CLASS
            val isSignedNumber = inputClass == InputType.TYPE_CLASS_NUMBER &&
                (editorInfo.inputType and InputType.TYPE_NUMBER_FLAG_SIGNED) != 0
            val supportsMinusOnKeyboard = inputClass == InputType.TYPE_CLASS_TEXT || isSignedNumber
            assertTrue(
                "Signed INTEGER formula field must use a keyboard type that supports '-' (got inputType=0x${editorInfo.inputType.toString(16)})",
                supportsMinusOnKeyboard
            )
        } finally {
            db.close()
        }
    }

    // =========================================================================
    // ISSUE 5: Contradictory Top Bar (<- + Hamburger Together) & Navigation Consistency
    // =========================================================================

    @Test
    fun issue5_topLevelDrawerScreensShowOnlyMenu_andChildScreensShowOnlyBack() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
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

            // Verify all top-level drawer destinations show ONLY Hamburger (no redundant Back arrow)
            val topLevelTags = listOf(
                "drawer_item_modes",
                "drawer_item_history",
                "drawer_item_conversions",
                "drawer_item_saved",
                "drawer_item_formula_library",
                "drawer_item_settings",
                "drawer_item_about"
            )
            topLevelTags.forEach { drawerTag ->
                composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag(drawerTag).performScrollTo().performClick()
                composeTestRule.waitForIdle()

                composeTestRule.onNodeWithTag("hamburger_menu_button").assertIsDisplayed()
                composeTestRule.onNodeWithTag("section_back_button").assertDoesNotExist()
            }

            // Navigate Modes -> Graphing (pushed child screen): must show ONLY Back arrow (returns to Modes)
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_modes").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("mode_card_graphing").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("graphing_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("section_back_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("hamburger_menu_button").assertDoesNotExist()
            composeTestRule.onNodeWithTag("section_back_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("modes_screen").assertIsDisplayed()

            // Navigate Conversions -> Length (pushed child screen): must show ONLY Back arrow (returns to Categories)
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_conversions").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("converter_category_LENGTH").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("unit_converter_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("section_back_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("hamburger_menu_button").assertDoesNotExist()
            composeTestRule.onNodeWithTag("section_back_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("unit_converter_category_screen").assertIsDisplayed()
        } finally {
            db.close()
        }
    }
}
