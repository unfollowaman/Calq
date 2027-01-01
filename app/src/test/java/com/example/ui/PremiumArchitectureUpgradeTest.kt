package com.example.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.math.AngleUnit
import com.example.math.MathNotationFormatter
import com.example.math.MathSpanKind
import com.example.math.MatrixOperation
import com.example.math.NumberFormatStyle
import com.example.ui.screens.MatrixScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
class PremiumArchitectureUpgradeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun mathNotationFormatter_interactiveAndStaticTypesetting_preservesRoundTripCaret() {
        val interactiveCases = listOf(
            "2^2",
            "10^(3+1)",
            "2^",
            "e^-1",
            "9 * 8 + sin(45)"
        )
        for (raw in interactiveCases) {
            val formatted = MathNotationFormatter.formatInteractive(raw)
            for (rawIdx in 0..raw.length) {
                val visual = formatted.toVisualOffset(rawIdx)
                assertTrue(visual in 0..formatted.displayText.length)
                val roundTrip = formatted.toRawOffset(visual)
                assertTrue(roundTrip in 0..raw.length)
            }
        }

        val power2 = MathNotationFormatter.formatInteractive("2^2")
        assertEquals("22", power2.displayText)
        assertTrue(power2.spans.any { it.kind == MathSpanKind.SUPERSCRIPT && power2.displayText.substring(it.start, it.endExclusive) == "2" })

        val staticFormula = MathNotationFormatter.formatStatic("e^(k*t) + log_b(x) + sqrt(x)", enableSubscripts = true)
        assertTrue(staticFormula.displayText.contains("√("))
        assertTrue(staticFormula.displayText.contains("k×t"))
        assertTrue(staticFormula.spans.any { it.kind == MathSpanKind.SUPERSCRIPT && staticFormula.displayText.substring(it.start, it.endExclusive) == "k×t" })
        assertTrue(staticFormula.spans.any { it.kind == MathSpanKind.SUBSCRIPT && staticFormula.displayText.substring(it.start, it.endExclusive) == "b" })
    }

    @Test
    fun settingsScreen_segmentedControlsSwitchInOneTapAndReserveTouchTargets() {
        val prefsRepo = InMemoryPreferencesRepository(UserPreferences())
        val settingsVm = SettingsViewModel(prefsRepo)

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(320.dp).height(760.dp)) {
                    SettingsScreen(
                        viewModel = settingsVm,
                        onOpenMenu = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Angle unit 1-tap switching without opening a dropdown
        val radBounds = composeTestRule.onNodeWithTag("settings_angle_RAD").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue("Expected RAD segment height >= 48.dp, was ${radBounds.height}", radBounds.height >= 47.9f.dp)
        composeTestRule.onNodeWithTag("settings_angle_RAD").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AngleUnit.RAD, settingsVm.preferences.value.angleUnit)

        // Display format 1-tap switching without opening a dropdown
        val sciFormat = composeTestRule.onNodeWithTag("settings_format_SCIENTIFIC").assertIsDisplayed()
        val sciBounds = sciFormat.getUnclippedBoundsInRoot()
        assertTrue("Expected SCI segment height >= 48.dp, was ${sciBounds.height}", sciBounds.height >= 47.9f.dp)
        sciFormat.performClick()
        composeTestRule.waitForIdle()
        assertEquals(NumberFormatStyle.SCIENTIFIC, settingsVm.preferences.value.numberFormat)

        // Theme 1-tap switching across Light / Dark / System
        composeTestRule.onNodeWithTag("settings_theme_dark").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.DARK, settingsVm.preferences.value.themeMode)

        composeTestRule.onNodeWithTag("settings_theme_system").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.SYSTEM, settingsVm.preferences.value.themeMode)
    }

    @Test
    fun matrixScreen_rendersSquareBracketsAndScalarHandoff() {
        val matrixVm = MatrixViewModel()
        matrixVm.selectOperation(MatrixOperation.DETERMINANT)
        var sentScalar: String? = null

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(840.dp)) {
                    MatrixScreen(
                        viewModel = matrixVm,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onSendToCalculator = { sentScalar = it }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("matrix_a_bracket_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("matrix_compute_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("matrix_scalar_result").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("matrix_send_to_calc_button").performScrollTo().assertIsDisplayed().performClick()
        assertEquals("1", sentScalar)
    }

    @Test
    fun crossToolWorkflow_calculatorConverterAndGraphingRoundTrip() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val prefsRepo = InMemoryPreferencesRepository()
        val settingsVm = SettingsViewModel(prefsRepo)
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(840.dp)) {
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

            // Calculate 9 * 8 = 72
            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            // Send 72 to Unit Converter
            composeTestRule.onNodeWithTag("calc_send_to_converter_button").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("unit_converter_category_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("converter_carried_value_banner")
                .assertIsDisplayed()
                .assertTextContains("72", substring = true)

            composeTestRule.onNodeWithTag("converter_category_LENGTH").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("unit_converter_screen").assertIsDisplayed()
            assertEquals("72", converterVm.uiState.value.inputText)

            // Send converted value back to Calculator
            composeTestRule.onNodeWithTag("converter_send_to_calc_button").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()

            // Send Calculator value to Graphing
            composeTestRule.onNodeWithTag("calc_send_to_graph_button").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("graphing_screen").assertIsDisplayed()
        } finally {
            db.close()
        }
    }
}
