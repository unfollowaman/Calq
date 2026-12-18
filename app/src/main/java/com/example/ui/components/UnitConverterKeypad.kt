package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.audio.SoundKeyType
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion

internal fun appendConverterDigit(current: String, digit: String): String = when (current) {
    "0" -> digit
    "-0" -> "-$digit"
    else -> current + digit
}

internal fun appendConverterDoubleZero(current: String): String = when (current) {
    "", "0" -> "0"
    "-", "-0" -> "-0"
    else -> current + "00"
}

internal fun appendConverterDecimal(current: String): String = when {
    current.contains(".") -> current
    current.isEmpty() -> "0."
    current == "-" -> "-0."
    else -> "$current."
}

internal fun dropLastConverterChar(current: String): String =
    if (current.isEmpty()) "" else current.dropLast(1)

/**
 * Dedicated numeric keypad for the CALQ Unit Converter.
 * Columns 1–3 hold 0–9, 00, and decimal point; column 4 holds two-row-tall Backspace and AC keys.
 * Uses existing CALQ design tokens, press animations, haptic/sound preferences, and reduced-motion rules.
 */
@Composable
fun UnitConverterKeypad(
    onDigit: (String) -> Unit,
    onDoubleZero: () -> Unit,
    onDecimal: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    rowHeight: Dp = 62.dp,
    fillHeight: Boolean = false,
    keySpacing: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val reducedMotion = rememberReducedMotion()

    val digitBg = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest
    val digitPressedBg = if (colors.isDark) colors.surfaceContainerHigh else colors.surfaceContainerLow
    val digitBorder = colors.outlineVariant

    val backspaceBg = colors.primaryContainer
    val backspacePressedBg = colors.errorContainer
    val backspaceBorder = colors.primaryContainer

    val clearBg = colors.primary
    val clearPressedBg = colors.primary.copy(alpha = 0.85f)

    val isCompact = rowHeight < 56.dp
    val digitTextStyle = if (isCompact) {
        CalqMonoTypography.keypadDigit.copy(fontSize = 21.sp, lineHeight = 25.sp)
    } else {
        CalqMonoTypography.keypadDigit.copy(fontSize = 24.sp, lineHeight = 28.sp)
    }
    val doubleZeroTextStyle = digitTextStyle.copy(
        fontSize = (digitTextStyle.fontSize.value - 2f).sp
    )
    val clearTextStyle = if (isCompact) {
        CalqMonoTypography.keypadUtility.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium)
    } else {
        CalqMonoTypography.keypadUtility.copy(fontSize = 19.sp, fontWeight = FontWeight.Medium)
    }

    val containerHeightModifier = if (fillHeight) {
        Modifier.fillMaxHeight()
    } else {
        Modifier.height(rowHeight * 4 + keySpacing * 3)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(containerHeightModifier)
            .testTag("converter_keypad"),
        horizontalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        // Left 3 columns × 4 rows: digits, 00, decimal
        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            listOf(
                listOf("7", "8", "9"),
                listOf("4", "5", "6"),
                listOf("1", "2", "3")
            ).forEach { rowDigits ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing)
                ) {
                    rowDigits.forEach { digit ->
                        ConverterKeyTile(
                            label = digit,
                            backgroundColor = digitBg,
                            pressedBackgroundColor = digitPressedBg,
                            borderColor = digitBorder,
                            contentColor = colors.onSurface,
                            textStyle = digitTextStyle,
                            keyType = SoundKeyType.NUMBER,
                            reducedMotion = reducedMotion,
                            contentDescriptionText = digit,
                            testTag = "converter_key_$digit",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onDigit(digit) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                ConverterKeyTile(
                    label = "00",
                    backgroundColor = digitBg,
                    pressedBackgroundColor = digitPressedBg,
                    borderColor = digitBorder,
                    contentColor = colors.onSurface,
                    textStyle = doubleZeroTextStyle,
                    keyType = SoundKeyType.NUMBER,
                    reducedMotion = reducedMotion,
                    contentDescriptionText = "Double zero",
                    testTag = "converter_key_00",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onDoubleZero
                )
                ConverterKeyTile(
                    label = "0",
                    backgroundColor = digitBg,
                    pressedBackgroundColor = digitPressedBg,
                    borderColor = digitBorder,
                    contentColor = colors.onSurface,
                    textStyle = digitTextStyle,
                    keyType = SoundKeyType.NUMBER,
                    reducedMotion = reducedMotion,
                    contentDescriptionText = "0",
                    testTag = "converter_key_0",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onDigit("0") }
                )
                ConverterKeyTile(
                    label = ".",
                    backgroundColor = digitBg,
                    pressedBackgroundColor = digitPressedBg,
                    borderColor = digitBorder,
                    contentColor = colors.onSurface,
                    textStyle = digitTextStyle,
                    keyType = SoundKeyType.NUMBER,
                    reducedMotion = reducedMotion,
                    contentDescriptionText = "Decimal point",
                    testTag = "converter_key_decimal",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = onDecimal
                )
            }
        }

        // Right column: Backspace (spans 2 rows) and AC (spans 2 rows)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            ConverterKeyTile(
                label = "Backspace",
                icon = Icons.AutoMirrored.Outlined.Backspace,
                backgroundColor = backspaceBg,
                pressedBackgroundColor = backspacePressedBg,
                borderColor = backspaceBorder,
                contentColor = colors.onSurface,
                textStyle = clearTextStyle,
                keyType = SoundKeyType.UTILITY,
                reducedMotion = reducedMotion,
                contentDescriptionText = "Backspace",
                testTag = "converter_key_backspace",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                onClick = onBackspace
            )
            ConverterKeyTile(
                label = "AC",
                backgroundColor = clearBg,
                pressedBackgroundColor = clearPressedBg,
                borderColor = clearBg,
                contentColor = colors.onPrimary,
                textStyle = clearTextStyle,
                keyType = SoundKeyType.UTILITY,
                reducedMotion = reducedMotion,
                contentDescriptionText = "All Clear",
                testTag = "converter_clear_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                onClick = onClear
            )
        }
    }
}

@Composable
private fun ConverterKeyTile(
    label: String,
    backgroundColor: Color,
    pressedBackgroundColor: Color,
    borderColor: Color,
    contentColor: Color,
    textStyle: TextStyle,
    keyType: SoundKeyType,
    reducedMotion: Boolean,
    contentDescriptionText: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current
    val tactile = LocalTactileFeedback.current

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed) pressedBackgroundColor else backgroundColor,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(durationMillis = CalqMotion.pressDurationMs)
        },
        label = "converterKeyBg"
    )
    val glyphScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) CalqMotion.keyPressGlyphScale else 1f,
        animationSpec = when {
            reducedMotion -> snap()
            isPressed -> tween(
                durationMillis = CalqMotion.keyPressInDurationMs,
                easing = FastOutLinearInEasing
            )
            else -> tween(
                durationMillis = CalqMotion.keyReleaseDurationMs,
                easing = LinearOutSlowInEasing
            )
        },
        label = "converterKeyScale"
    )

    Surface(
        onClick = {
            tactile?.playClickSound(keyType)
            tactile?.performHaptic(view, HapticType.KEY_PRESS)
            onClick()
        },
        shape = CalqShapes.md,
        color = animatedBg,
        border = BorderStroke(CalqSpacing.divider, borderColor),
        interactionSource = interactionSource,
        modifier = modifier
            .semantics {
                role = Role.Button
                contentDescription = contentDescriptionText
            }
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            scaleX = glyphScale
                            scaleY = glyphScale
                        }
                )
            } else {
                Text(
                    text = label,
                    style = textStyle,
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .graphicsLayer {
                            scaleX = glyphScale
                            scaleY = glyphScale
                        }
                )
            }
        }
    }
}
