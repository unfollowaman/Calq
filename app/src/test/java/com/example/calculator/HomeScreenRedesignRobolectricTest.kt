package com.example.calculator

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.math.AngleUnit
import com.example.math.SaveValidationResult
import com.example.ui.screens.CalculatorScreen
import com.example.ui.CalqAppShell
import com.example.ui.screens.buildShareCalculationText
import com.example.ui.screens.createShareCalculationIntent
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorSessionState
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class HomeScreenRedesignRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun resetAnimatorScale() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    @Test
    fun shareHelpers_buildReadableTextAndNativeChooserIntent() {
        assertEquals("", buildShareCalculationText(CalculatorSessionState()))
        assertEquals(
            "125 × 8 = 1000",
            buildShareCalculationText(
                CalculatorSessionState(expression = "125 × 8", displayValue = "1000", isNewCalculation = true)
            )
        )
        assertEquals(
            "42",
            buildShareCalculationText(
                CalculatorSessionState(expression = "42", displayValue = "42", isNewCalculation = true)
            )
        )
        assertEquals(
            "",
            buildShareCalculationText(
                CalculatorSessionState(expression = "5 ÷ 0", displayValue = "Undefined", hasError = true)
            )
        )

        val chooser = createShareCalculationIntent("125 × 8 = 1,000")
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val target = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull(target)
        assertEquals(Intent.ACTION_SEND, target?.action)
        assertEquals("text/plain", target?.type)
        assertEquals("125 × 8 = 1,000", target?.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun portraitHeader_ordersMenuModeSwitcherShareSaveScientific_withoutHeaderLogo() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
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

            composeTestRule.onNodeWithTag("calculator_brand_logo").assertDoesNotExist()
            composeTestRule.onNodeWithTag("mode_switcher_button").assertDoesNotExist()
            val menu = composeTestRule.onNodeWithTag("hamburger_menu_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val share = composeTestRule.onNodeWithTag("share_calculation_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val save = composeTestRule.onNodeWithTag("save_calculation_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val sci = composeTestRule.onNodeWithTag("toggle_mode_button").assertIsDisplayed().getUnclippedBoundsInRoot()

            assertTrue(menu.left < share.left)
            assertTrue(share.left < save.left)
            assertTrue(save.left < sci.left)

            // Minimum 48dp touch targets
            assertTrue(share.width >= 48.dp)
            assertTrue(save.width >= 48.dp)
            assertTrue(sci.width >= 48.dp)
            assertTrue(menu.width >= 48.dp)

            // Inline angle unit pill is displayed; old horizontal mode strip is not expanded
            composeTestRule.onNodeWithTag("toggle_angle_button").assertIsDisplayed()
            composeTestRule.onNodeWithText("Standard").assertDoesNotExist()
            composeTestRule.onNodeWithText("Scientific").assertDoesNotExist()
            composeTestRule.onNodeWithText("Graphing").assertDoesNotExist()
            composeTestRule.onNodeWithText("Matrix").assertDoesNotExist()
            composeTestRule.onNodeWithText("Converter").assertDoesNotExist()
        } finally {
            tactile.release()
        }
    }

    @Test
    fun narrowViewport_headerActionsDoNotCollide() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(320.dp).height(640.dp)) {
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

            composeTestRule.onNodeWithTag("calculator_brand_logo").assertDoesNotExist()
            composeTestRule.onNodeWithTag("mode_switcher_button").assertDoesNotExist()
            val menu = composeTestRule.onNodeWithTag("hamburger_menu_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val share = composeTestRule.onNodeWithTag("share_calculation_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue("Hamburger must not collide with Share button on 320dp screen", menu.right <= share.left)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun scientificToggle_expandsAndCollapsesInPlace_preservesCalculationInverseAndAnglePreference() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        var menuOpened = false
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = { menuOpened = true },
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Initial state: collapsed, DEG preference preserved
            assertEquals(CalculatorMode.STANDARD, calcVm.sessionState.value.mode)
            assertEquals(AngleUnit.DEG, calcVm.sessionState.value.angleUnit)
            assertEquals(
                "Collapsed",
                composeTestRule.onNodeWithTag("toggle_mode_button")
                    .fetchSemanticsNode().config[SemanticsProperties.StateDescription]
            )
            composeTestRule.onNodeWithTag("key_sin").assertDoesNotExist()
            composeTestRule.onNodeWithTag("key_inverse").assertDoesNotExist()

            // Enter 125 × 8
            composeTestRule.onNodeWithTag("key_1").performClick()
            composeTestRule.onNodeWithTag("key_2").performClick()
            composeTestRule.onNodeWithTag("key_5").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.waitForIdle()
            assertEquals("1000", calcVm.sessionState.value.primaryResultText)

            // Expand scientific controls via custom scientific button
            composeTestRule.onNodeWithTag("toggle_mode_button").performClick()
            composeTestRule.waitForIdle()
            assertFalse(menuOpened)
            assertEquals(CalculatorMode.SCIENTIFIC, calcVm.sessionState.value.mode)
            assertEquals(AngleUnit.DEG, calcVm.sessionState.value.angleUnit)
            assertEquals("125 × 8", calcVm.sessionState.value.expression)
            assertEquals("1000", calcVm.sessionState.value.primaryResultText)
            assertEquals(
                "Expanded",
                composeTestRule.onNodeWithTag("toggle_mode_button")
                    .fetchSemanticsNode().config[SemanticsProperties.StateDescription]
            )
            composeTestRule.onNodeWithTag("key_sin").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_inverse").assertIsDisplayed()

            // Second function toggle still works
            composeTestRule.onNodeWithTag("key_inverse").performClick()
            composeTestRule.waitForIdle()
            assertTrue(calcVm.sessionState.value.isInverse)
            composeTestRule.onNodeWithText("sin⁻¹").assertIsDisplayed()

            // Collapse scientific controls and verify calculation preserved
            composeTestRule.onNodeWithTag("toggle_mode_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals(CalculatorMode.STANDARD, calcVm.sessionState.value.mode)
            assertEquals(AngleUnit.DEG, calcVm.sessionState.value.angleUnit)
            assertEquals("125 × 8", calcVm.sessionState.value.expression)
            assertEquals("1000", calcVm.sessionState.value.primaryResultText)
            composeTestRule.onNodeWithTag("key_sin").assertDoesNotExist()
        } finally {
            tactile.release()
        }
    }

    @Test
    fun keypadAndShareSaveActions_preserveBackspaceDecimalClearAndSharePayload() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        var sharedPayload: String? = null
        var savedTuple: Triple<String, String, String>? = null
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { expr, res, title -> savedTuple = Triple(expr, res, title) },
                            onShareCalculation = { text -> sharedPayload = text }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Share & Save are disabled at resting 0
            composeTestRule.onNodeWithTag("share_calculation_button").assertIsNotEnabled()
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsNotEnabled()

            // Backspace key is preserved on standard keypad
            composeTestRule.onNodeWithTag("key_backspace").assertIsDisplayed()

            // Build 12.5 + 7.5 = 20 with decimal validation & backspace test
            composeTestRule.onNodeWithTag("key_1").performClick()
            composeTestRule.onNodeWithTag("key_2").performClick()
            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.onNodeWithTag("key_backspace").performClick()
            composeTestRule.onNodeWithTag("key_decimal").performClick()
            composeTestRule.onNodeWithTag("key_decimal").performClick() // ignored duplicate decimal
            composeTestRule.onNodeWithTag("key_5").performClick()
            composeTestRule.onNodeWithTag("key_add").performClick()
            composeTestRule.onNodeWithTag("key_7").performClick()
            composeTestRule.onNodeWithTag("key_decimal").performClick()
            composeTestRule.onNodeWithTag("key_5").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            assertEquals("12.5 + 7.5", calcVm.sessionState.value.expression)
            assertEquals("20", calcVm.sessionState.value.primaryResultText)

            // Display expression sits in upper-right above lower-right main result
            val exprBounds = composeTestRule.onNodeWithTag("display_expression_text").getUnclippedBoundsInRoot()
            val mainBounds = composeTestRule.onNodeWithTag("display_main_text").getUnclippedBoundsInRoot()
            assertTrue("Expression should sit above main result inside dotted display card", exprBounds.bottom < mainBounds.top)

            // Share triggers payload
            composeTestRule.onNodeWithTag("share_calculation_button").assertIsEnabled().performClick()
            assertEquals("12.5 + 7.5 = 20", sharedPayload)

            // Save button is enabled with validated payload
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsEnabled()
            val saveValidation = calcVm.sessionState.value.saveValidation as? SaveValidationResult.Valid
            assertNotNull(saveValidation)
            assertEquals("12.5 + 7.5", saveValidation?.expression)
            assertEquals("20", saveValidation?.canonicalResult)

            // Clear resets cleanly and disables Share/Save again
            composeTestRule.onNodeWithTag("key_clear").performClick()
            composeTestRule.waitForIdle()
            assertEquals("", calcVm.sessionState.value.expression)
            assertEquals("0", calcVm.sessionState.value.primaryResultText)
            composeTestRule.onNodeWithTag("share_calculation_button").assertIsNotEnabled()
            composeTestRule.onNodeWithTag("save_calculation_button").assertIsNotEnabled()
        } finally {
            tactile.release()
        }
    }

    @Test
    fun darkTheme_andReducedMotion_renderDisplayAndKeypadCleanly() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = true) {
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

            composeTestRule.onNodeWithTag("calculator_display").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_7").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_6").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            assertEquals("42", calcVm.sessionState.value.primaryResultText)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun navigationDrawer_keepsGraphingMatrixAndConverterAccessible() {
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

            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_item_conversions").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("drawer_item_modes").performScrollTo().assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Graphing").assertIsDisplayed()
            composeTestRule.onNodeWithText("Matrix").assertIsDisplayed()
        } finally {
            db.close()
        }
    }
}
