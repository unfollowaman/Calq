package com.example.converter

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.math.ConversionCategory
import com.example.math.NumberFormatStyle
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.components.appendConverterDecimal
import com.example.ui.components.appendConverterDigit
import com.example.ui.components.appendConverterDoubleZero
import com.example.ui.components.dropLastConverterChar
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.UnitConverterViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h844dp")
class UnitConverterKeypadRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun resetAnimatorScale() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    @Test
    fun keypadHelpers_handleLeadingZeroNegativeDoubleZeroDecimalAndBackspace() {
        assertEquals("5", appendConverterDigit("0", "5"))
        assertEquals("-5", appendConverterDigit("-0", "5"))
        assertEquals("123", appendConverterDigit("12", "3"))
        assertEquals("0", appendConverterDoubleZero(""))
        assertEquals("0", appendConverterDoubleZero("0"))
        assertEquals("-0", appendConverterDoubleZero("-"))
        assertEquals("-0", appendConverterDoubleZero("-0"))
        assertEquals("100", appendConverterDoubleZero("1"))
        assertEquals("0.", appendConverterDecimal(""))
        assertEquals("-0.", appendConverterDecimal("-"))
        assertEquals("12.", appendConverterDecimal("12"))
        assertEquals("12.3", appendConverterDecimal("12.3"))
        assertEquals("", dropLastConverterChar(""))
        assertEquals("", dropLastConverterChar("7"))
        assertEquals("12", dropLastConverterChar("123"))
    }

    @Test
    fun keypad_isImmediatelyVisible_usesAcNotClr_andExcludesArithmeticOperators() {
        val viewModel = UnitConverterViewModel()
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                    UnitConverterScreen(
                        viewModel = viewModel,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Keypad must be visible immediately without tapping the input field
        composeTestRule.onNodeWithTag("converter_keypad").assertIsDisplayed()
        listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "00").forEach { digit ->
            composeTestRule.onNodeWithTag("converter_key_$digit").assertIsDisplayed()
        }
        composeTestRule.onNodeWithTag("converter_key_decimal").assertIsDisplayed()
        composeTestRule.onNodeWithTag("converter_key_backspace").assertIsDisplayed()
        composeTestRule.onNodeWithTag("converter_clear_button").assertIsDisplayed()

        // Explicit AC requirement: label is AC, never CLR
        composeTestRule.onNodeWithText("AC").assertIsDisplayed()
        composeTestRule.onNodeWithText("CLR").assertDoesNotExist()

        // Arithmetic operators and equals must not appear anywhere on the converter keypad screen
        listOf("+", "−", "×", "÷", "%", "=").forEach { forbidden ->
            composeTestRule.onNodeWithText(forbidden).assertDoesNotExist()
        }
    }

    @Test
    fun inputField_neverExposesImeEditableSemantics_evenWhenTapped() {
        val viewModel = UnitConverterViewModel()
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                    UnitConverterScreen(
                        viewModel = viewModel,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val node = composeTestRule.onNodeWithTag("converter_input_field")
        node.assertIsDisplayed()
        node.performClick()
        composeTestRule.waitForIdle()

        val semanticsConfig = node.fetchSemanticsNode().config
        assertFalse(
            "Converter input must not expose EditableText to trigger IME",
            semanticsConfig.contains(SemanticsProperties.EditableText)
        )
        assertFalse(
            "Converter input must not expose SetText IME action",
            semanticsConfig.contains(SemanticsActions.SetText)
        )
    }

    @Test
    fun keypadKeys_updateInputAndResultImmediately_andPreventDuplicateDecimals() {
        val viewModel = UnitConverterViewModel()
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                    UnitConverterScreen(
                        viewModel = viewModel,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Clear default "1"
        composeTestRule.onNodeWithTag("converter_clear_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("", viewModel.uiState.value.inputText)
        assertEquals("", viewModel.uiState.value.outputRaw)

        // Enter 1, 00, ., 5, ., 2 (second dot ignored) -> "100.52"
        composeTestRule.onNodeWithTag("converter_key_1").performClick()
        composeTestRule.onNodeWithTag("converter_key_00").performClick()
        composeTestRule.onNodeWithTag("converter_key_decimal").performClick()
        composeTestRule.onNodeWithTag("converter_key_5").performClick()
        composeTestRule.onNodeWithTag("converter_key_decimal").performClick()
        composeTestRule.onNodeWithTag("converter_key_2").performClick()
        composeTestRule.waitForIdle()

        assertEquals("100.52", viewModel.uiState.value.inputText)
        assertTrue(viewModel.uiState.value.outputRaw.startsWith("329.79"))

        // Backspace twice -> "100."
        composeTestRule.onNodeWithTag("converter_key_backspace").performClick()
        composeTestRule.onNodeWithTag("converter_key_backspace").performClick()
        composeTestRule.waitForIdle()
        assertEquals("100.", viewModel.uiState.value.inputText)

        // Backspace once more -> "100"
        composeTestRule.onNodeWithTag("converter_key_backspace").performClick()
        composeTestRule.waitForIdle()
        assertEquals("100", viewModel.uiState.value.inputText)
        assertTrue(viewModel.uiState.value.outputRaw.startsWith("328.08"))

        // AC clears immediately
        composeTestRule.onNodeWithTag("converter_clear_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("", viewModel.uiState.value.inputText)
        assertEquals("", viewModel.uiState.value.outputRaw)
    }

    @Test
    fun temperature_signToggleAndKeypad_computeNegativeConversionAndPreserveSwapAndDropdowns() {
        val viewModel = UnitConverterViewModel()
        viewModel.selectCategory(ConversionCategory.TEMPERATURE)
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                    UnitConverterScreen(
                        viewModel = viewModel,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Clear, toggle negative, enter 40 -> -40 °C = -40 °F
        composeTestRule.onNodeWithTag("converter_clear_button").performClick()
        composeTestRule.onNodeWithTag("converter_toggle_sign_button").performClick()
        composeTestRule.onNodeWithTag("converter_key_4").performClick()
        composeTestRule.onNodeWithTag("converter_key_0").performClick()
        composeTestRule.waitForIdle()

        assertEquals("-40", viewModel.uiState.value.inputText)
        assertEquals("-40", viewModel.uiState.value.outputRaw)

        // Verify source dropdown still opens and lets user pick Kelvin
        composeTestRule.onNodeWithTag("converter_source_unit_dropdown").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Kelvin (K)").performClick()
        composeTestRule.waitForIdle()
        assertEquals("k", viewModel.uiState.value.sourceUnit.id)
        assertTrue(viewModel.uiState.value.errorMessage != null) // -40 K is below absolute zero

        // Swap units still works
        val beforeSource = viewModel.uiState.value.sourceUnit.id
        val beforeTarget = viewModel.uiState.value.targetUnit.id
        composeTestRule.onNodeWithTag("converter_swap_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(beforeTarget, viewModel.uiState.value.sourceUnit.id)
        assertEquals(beforeSource, viewModel.uiState.value.targetUnit.id)
    }

    @Test
    fun darkTheme_andReducedMotion_renderKeypadAndUpdateValuesCleanly() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        val viewModel = UnitConverterViewModel()
        composeTestRule.setContent {
            CalqTheme(darkTheme = true) {
                Box(modifier = Modifier.width(412.dp).height(844.dp)) {
                    UnitConverterScreen(
                        viewModel = viewModel,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("converter_keypad").assertIsDisplayed()
        composeTestRule.onNodeWithTag("converter_key_9").performClick()
        composeTestRule.waitForIdle()
        assertEquals("19", viewModel.uiState.value.inputText)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w800dp-h390dp")
    fun landscape_placesCardsAndKeypadSideBySide() {
        val viewModel = UnitConverterViewModel()
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                Box(modifier = Modifier.width(800.dp).height(390.dp)) {
                    UnitConverterScreen(
                        viewModel = viewModel,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val inputBounds = composeTestRule.onNodeWithTag("converter_input_field").getUnclippedBoundsInRoot()
        val keypadBounds = composeTestRule.onNodeWithTag("converter_keypad").getUnclippedBoundsInRoot()

        assertTrue(
            "In landscape, keypad (${keypadBounds.left}) should sit to the right of input (${inputBounds.right})",
            keypadBounds.left >= inputBounds.right
        )
    }
}
