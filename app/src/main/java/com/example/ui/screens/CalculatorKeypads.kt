package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.HapticType
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.ui.components.CalqKeypadCell
import com.example.ui.components.CalqScientificKey
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.CalculatorViewModel

private enum class StandardKeyRole {
    CLEAR,
    UTILITY,
    DIGIT,
    OPERATOR,
    EQUALS
}

private data class StandardKeySpec(
    val testTag: String,
    val role: StandardKeyRole,
    val label: String,
    val contentDescription: String? = null,
    val keyType: SoundKeyType,
    val icon: ImageVector? = null,
    val hapticType: HapticType? = HapticType.KEY_PRESS,
    val onPress: (CalculatorViewModel) -> Unit
)

private fun digitKey(digit: String) = StandardKeySpec(
    testTag = "key_$digit",
    role = StandardKeyRole.DIGIT,
    label = digit,
    keyType = SoundKeyType.NUMBER,
    onPress = { it.onDigit(digit) }
)

private val StandardKeypadRows: List<List<StandardKeySpec>> = listOf(
    listOf(
        StandardKeySpec(
            testTag = "key_clear",
            role = StandardKeyRole.CLEAR,
            label = "AC",
            keyType = SoundKeyType.UTILITY,
            onPress = { it.onClear() }
        ),
        StandardKeySpec(
            testTag = "key_negate",
            role = StandardKeyRole.UTILITY,
            label = "+/−",
            contentDescription = "Toggle Sign",
            keyType = SoundKeyType.UTILITY,
            onPress = { it.onNegate() }
        ),
        StandardKeySpec(
            testTag = "key_percent",
            role = StandardKeyRole.UTILITY,
            label = "%",
            contentDescription = "Percent",
            keyType = SoundKeyType.UTILITY,
            onPress = { it.onPercentage() }
        ),
        StandardKeySpec(
            testTag = "key_divide",
            role = StandardKeyRole.OPERATOR,
            label = "÷",
            contentDescription = "Divide",
            keyType = SoundKeyType.OPERATOR,
            onPress = { it.onOperator("÷") }
        )
    ),
    listOf(
        digitKey("7"),
        digitKey("8"),
        digitKey("9"),
        StandardKeySpec(
            testTag = "key_multiply",
            role = StandardKeyRole.OPERATOR,
            label = "×",
            contentDescription = "Multiply",
            keyType = SoundKeyType.OPERATOR,
            onPress = { it.onOperator("×") }
        )
    ),
    listOf(
        digitKey("4"),
        digitKey("5"),
        digitKey("6"),
        StandardKeySpec(
            testTag = "key_subtract",
            role = StandardKeyRole.OPERATOR,
            label = "−",
            contentDescription = "Subtract",
            keyType = SoundKeyType.OPERATOR,
            onPress = { it.onOperator("-") }
        )
    ),
    listOf(
        digitKey("1"),
        digitKey("2"),
        digitKey("3"),
        StandardKeySpec(
            testTag = "key_add",
            role = StandardKeyRole.OPERATOR,
            label = "+",
            contentDescription = "Add",
            keyType = SoundKeyType.OPERATOR,
            onPress = { it.onOperator("+") }
        )
    ),
    listOf(
        digitKey("0"),
        StandardKeySpec(
            testTag = "key_decimal",
            role = StandardKeyRole.DIGIT,
            label = ".",
            contentDescription = "Decimal Point",
            keyType = SoundKeyType.NUMBER,
            onPress = { it.onDecimal() }
        ),
        StandardKeySpec(
            testTag = "key_backspace",
            role = StandardKeyRole.DIGIT,
            label = "⌫",
            contentDescription = "Backspace",
            keyType = SoundKeyType.UTILITY,
            icon = Icons.AutoMirrored.Outlined.Backspace,
            onPress = { it.onBackspace() }
        ),
        StandardKeySpec(
            testTag = "key_equals",
            role = StandardKeyRole.EQUALS,
            label = "=",
            contentDescription = "Equals",
            keyType = SoundKeyType.EQUALS,
            hapticType = null,
            onPress = { it.onEquals() }
        )
    )
)

private data class ScientificKeySpec(
    val testTag: String,
    val label: String,
    val contentDescription: String,
    val inverseLabel: String? = null,
    val inverseContentDescription: String? = null,
    val animateLabelChanges: Boolean = false,
    val isInverseToggle: Boolean = false,
    val onPress: (CalculatorViewModel) -> Unit
)

private object SciKeys {
    val inv = ScientificKeySpec("key_inverse", "2nd", "Enable inverse functions", "2nd", "Inverse functions active", isInverseToggle = true) { it.toggleInverse() }
    val sin = ScientificKeySpec("key_sin", "sin", "Sine", "sin⁻¹", "Inverse Sine", animateLabelChanges = true) { it.onScientificFunction("sin") }
    val cos = ScientificKeySpec("key_cos", "cos", "Cosine", "cos⁻¹", "Inverse Cosine", animateLabelChanges = true) { it.onScientificFunction("cos") }
    val tan = ScientificKeySpec("key_tan", "tan", "Tangent", "tan⁻¹", "Inverse Tangent", animateLabelChanges = true) { it.onScientificFunction("tan") }
    val log = ScientificKeySpec("key_log", "log", "Base 10 Logarithm", "10ˣ", "Ten to the power of x", animateLabelChanges = true) { it.onScientificFunction("log") }
    val ln = ScientificKeySpec("key_ln", "ln", "Natural Logarithm", "eˣ", "Euler number to the power of x", animateLabelChanges = true) { it.onScientificFunction("ln") }
    val sqr = ScientificKeySpec("key_square", "x²", "Square") { it.onScientificFunction("sqr") }
    val pow = ScientificKeySpec("key_power", "xʸ", "Power") { it.onScientificFunction("pow") }
    val sqrt = ScientificKeySpec("key_sqrt", "√x", "Square Root") { it.onScientificFunction("sqrt") }
    val cbrt = ScientificKeySpec("key_cbrt", "∛x", "Cube Root") { it.onScientificFunction("cbrt") }
    val fact = ScientificKeySpec("key_factorial", "n!", "Factorial") { it.onScientificFunction("fact") }
    val pi = ScientificKeySpec("key_pi", "π", "Pi") { it.onConstant("π") }
    val e = ScientificKeySpec("key_e", "e", "Euler Constant e") { it.onConstant("e") }
    val parenOpen = ScientificKeySpec("key_paren_open", "(", "Open Parenthesis") { it.onParenthesis(true) }
    val parenClose = ScientificKeySpec("key_paren_close", ")", "Close Parenthesis") { it.onParenthesis(false) }
    val reciprocal = ScientificKeySpec("key_reciprocal", "1/x", "Reciprocal") { it.onScientificFunction("reciprocal") }
}

private val PortraitScientificRows: List<List<ScientificKeySpec>> = listOf(
    listOf(SciKeys.sin, SciKeys.cos, SciKeys.tan, SciKeys.log, SciKeys.ln),
    listOf(SciKeys.sqr, SciKeys.pow, SciKeys.sqrt, SciKeys.cbrt, SciKeys.fact),
    listOf(SciKeys.pi, SciKeys.e, SciKeys.parenOpen, SciKeys.parenClose, SciKeys.reciprocal)
)

private val LandscapeScientificRows: List<List<ScientificKeySpec>> = listOf(
    listOf(SciKeys.inv, SciKeys.sin, SciKeys.cos, SciKeys.tan),
    listOf(SciKeys.log, SciKeys.ln, SciKeys.reciprocal),
    listOf(SciKeys.sqr, SciKeys.pow, SciKeys.fact),
    listOf(SciKeys.sqrt, SciKeys.cbrt, SciKeys.pi),
    listOf(SciKeys.parenOpen, SciKeys.parenClose, SciKeys.e)
)

@Composable
internal fun StandardKeypad(
    isClearAll: Boolean,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    rowHeight: Dp? = 68.dp,
    roundedStyle: Boolean = true,
    keySpacing: Dp = 8.dp,
    equalsUsesOperatorStyle: Boolean = false,
    digitTextStyle: TextStyle = CalqMonoTypography.keypadDigit,
    utilityTextStyle: TextStyle = CalqMonoTypography.keypadUtility,
    operatorTextStyle: TextStyle = CalqMonoTypography.keypadOperator,
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val clearLabel = if (isClearAll) "AC" else "C"

    val cellShape = if (roundedStyle) CalqShapes.md else CalqShapes.none
    val spacing = if (roundedStyle) keySpacing else CalqSpacing.divider

    val numBg = if (roundedStyle) {
        if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest
    } else {
        colors.keypadCellBg
    }
    val numPressedBg = if (roundedStyle) {
        if (colors.isDark) colors.surfaceContainerHigh else colors.surfaceContainerLow
    } else {
        colors.keypadCellPressedBg
    }
    val numBorder = if (roundedStyle) BorderStroke(CalqSpacing.divider, colors.outlineVariant) else null

    val opBg = if (roundedStyle) colors.primaryContainer else colors.keypadOperatorBg
    val opPressedBg = if (roundedStyle) lerp(colors.primaryContainer, colors.primary, 0.22f) else colors.keypadOperatorPressedBg
    val opContent = if (roundedStyle) colors.primary else colors.keypadOperatorContent
    val opBorder = if (roundedStyle) BorderStroke(CalqSpacing.divider, colors.primaryContainer) else null

    val eqBg = if (equalsUsesOperatorStyle) colors.keypadOperatorBg else colors.primary
    val eqPressedBg = if (equalsUsesOperatorStyle) colors.keypadOperatorPressedBg else colors.primary.copy(alpha = 0.85f)
    val eqContent = if (equalsUsesOperatorStyle) colors.keypadOperatorContent else colors.onPrimary

    val containerModifier = if (roundedStyle || rowHeight == null) {
        modifier.fillMaxWidth()
    } else {
        modifier
            .fillMaxWidth()
            .background(colors.gridBorder)
            .padding(top = CalqSpacing.divider)
    }

    Column(
        modifier = containerModifier,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        StandardKeypadRows.forEach { rowSpecs ->
            val rowModifier = if (rowHeight != null) {
                Modifier.fillMaxWidth().height(rowHeight)
            } else {
                Modifier.fillMaxWidth().weight(1f)
            }
            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                rowSpecs.forEach { spec ->
                    val label = if (spec.role == StandardKeyRole.CLEAR) clearLabel else spec.label
                    val description = if (spec.role == StandardKeyRole.CLEAR) {
                        if (isClearAll) "All Clear" else "Clear"
                    } else {
                        spec.contentDescription
                    }
                    val (bg, pressedBg, fg, border, style) = when (spec.role) {
                        StandardKeyRole.CLEAR -> KeyStyleTuple(numBg, numPressedBg, colors.primary, numBorder, utilityTextStyle)
                        StandardKeyRole.UTILITY -> KeyStyleTuple(numBg, numPressedBg, colors.onSurface, numBorder, utilityTextStyle)
                        StandardKeyRole.DIGIT -> KeyStyleTuple(numBg, numPressedBg, colors.onSurface, numBorder, digitTextStyle)
                        StandardKeyRole.OPERATOR -> KeyStyleTuple(opBg, opPressedBg, opContent, opBorder, operatorTextStyle)
                        StandardKeyRole.EQUALS -> KeyStyleTuple(eqBg, eqPressedBg, eqContent, null, operatorTextStyle)
                    }
                    CalqKeypadCell(
                        label = label,
                        icon = spec.icon,
                        backgroundColor = bg,
                        pressedBackgroundColor = pressedBg,
                        contentColor = fg,
                        textStyle = style,
                        contentDescriptionText = description ?: label,
                        keyType = spec.keyType,
                        hapticType = spec.hapticType,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = spec.testTag,
                        shape = cellShape,
                        border = border,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { spec.onPress(viewModel) }
                    )
                }
            }
        }
    }
}

private data class KeyStyleTuple(
    val bg: androidx.compose.ui.graphics.Color,
    val pressedBg: androidx.compose.ui.graphics.Color,
    val fg: androidx.compose.ui.graphics.Color,
    val border: BorderStroke?,
    val style: TextStyle
)

@Composable
internal fun ScientificKeypad(
    isInverse: Boolean,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
    ) {
        PortraitScientificRows.forEach { rowSpecs ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
            ) {
                rowSpecs.forEach { spec ->
                    val label = if (isInverse && spec.inverseLabel != null) spec.inverseLabel else spec.label
                    val description = if (isInverse && spec.inverseContentDescription != null) {
                        spec.inverseContentDescription
                    } else {
                        spec.contentDescription
                    }
                    CalqScientificKey(
                        label = label,
                        animateLabelChanges = spec.animateLabelChanges,
                        contentDescriptionText = description,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = spec.testTag,
                        modifier = Modifier.weight(1f),
                        onClick = { spec.onPress(viewModel) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun LandscapeScientificKeypad(
    isInverse: Boolean,
    keySciStyle: TextStyle,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
    ) {
        LandscapeScientificRows.forEach { rowSpecs ->
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
            ) {
                rowSpecs.forEach { spec ->
                    if (spec.isInverseToggle) {
                        CalqKeypadCell(
                            label = spec.label,
                            backgroundColor = if (isInverse) colors.primary else colors.surfaceContainerLow,
                            pressedBackgroundColor = if (isInverse) colors.primary.copy(alpha = 0.85f) else colors.surfaceContainerHigh,
                            contentColor = if (isInverse) colors.onPrimary else colors.primary,
                            textStyle = keySciStyle.copy(fontWeight = FontWeight.SemiBold),
                            contentDescriptionText = (if (isInverse) spec.inverseContentDescription else spec.contentDescription) ?: spec.label,
                            keyType = SoundKeyType.UTILITY,
                            hapticType = HapticType.TOGGLE,
                            soundManager = soundManager,
                            reducedMotion = reducedMotion,
                            testTag = spec.testTag,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { spec.onPress(viewModel) }
                        )
                    } else {
                        val label = if (isInverse && spec.inverseLabel != null) spec.inverseLabel else spec.label
                        val description = if (isInverse && spec.inverseContentDescription != null) {
                            spec.inverseContentDescription
                        } else {
                            spec.contentDescription
                        }
                        CalqKeypadCell(
                            label = label,
                            backgroundColor = colors.surfaceContainerLow,
                            pressedBackgroundColor = colors.surfaceContainerHigh,
                            contentColor = colors.onSurface,
                            textStyle = keySciStyle,
                            contentDescriptionText = description,
                            keyType = SoundKeyType.UTILITY,
                            soundManager = soundManager,
                            reducedMotion = reducedMotion,
                            testTag = spec.testTag,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { spec.onPress(viewModel) }
                        )
                    }
                }
            }
        }
    }
}
