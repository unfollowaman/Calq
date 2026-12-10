package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.math.AngleUnit
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.viewmodel.CalculatorMode

/**
 * A tactile physical keycap with neomorphic bevel highlights, drop shadows,
 * and realistic mechanical press depression.
 */
@Composable
fun CalqKeycap(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    contentColor: Color,
    fontSize: TextUnit = 26.sp,
    subText: String? = null,
    keyType: SoundKeyType = SoundKeyType.NUMBER,
    soundManager: TactileFeedbackManager? = null,
    testTag: String = "key_$text",
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    val pressedOffset by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "keyOffset"
    )

    val shadowElevation by animateDpAsState(
        targetValue = if (isPressed) 1.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "keyElevation"
    )

    val shape = RoundedCornerShape(22.dp)
    val colors = LocalCalqColors.current

    Box(
        modifier = modifier
            .padding(horizontal = 4.dp, vertical = 5.dp)
            .graphicsLayer {
                translationY = pressedOffset.toPx()
            }
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = colors.bevelShadow,
                spotColor = colors.bevelShadow
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isPressed) {
                        listOf(backgroundColor.copy(alpha = 0.92f), backgroundColor)
                    } else {
                        listOf(
                            backgroundColor,
                            backgroundColor.copy(alpha = 0.94f)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.bevelHighlight,
                        colors.bevelShadow
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.2f))
            ) {
                soundManager?.playClickSound(keyType)
                soundManager?.performHaptic(view)
                onClick()
            }
            .testTag(testTag)
            .semantics { contentDescription = text },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (subText != null) {
                Text(
                    text = subText,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = text,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = fontSize,
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * The iconic retro calculator LCD Display with authentic phosphor glow,
 * status badge row, main result, and sub-expression line.
 */
@Composable
fun CalqDisplay(
    expression: String,
    displayValue: String,
    livePreview: String?,
    hasError: Boolean,
    errorMessage: String?,
    angleUnit: AngleUnit,
    mode: CalculatorMode,
    isInverse: Boolean,
    soundEnabled: Boolean,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val displayShape = RoundedCornerShape(24.dp)

    // Dynamic auto-scaling font size for large numeric strings
    val displayFontSize = when {
        displayValue.length > 14 -> 30.sp
        displayValue.length > 10 -> 38.sp
        displayValue.length > 7 -> 44.sp
        else -> 56.sp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            // Outer bezel shadow to give inset screen effect
            .shadow(elevation = 3.dp, shape = displayShape)
            .clip(displayShape)
            .background(colors.screenBg)
            .border(
                width = 1.5.dp,
                color = if (colors.isDark) Color(0x33000000) else Color(0x22FFFFFF),
                shape = displayShape
            )
            .padding(18.dp)
            .pointerInput(Unit) {
                // Double-tap display to backspace
                detectTapGestures(
                    onDoubleTap = { onBackspace() }
                )
            }
            .testTag("calculator_display")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Status Badges Row (Retro LCD Matrix Indicators)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = if (angleUnit == AngleUnit.DEG) "DEG" else "RAD",
                        isActive = true,
                        activeColor = colors.screenText,
                        inactiveColor = colors.screenSubtext
                    )
                    StatusBadge(
                        text = if (mode == CalculatorMode.SCIENTIFIC) "SCI" else "STD",
                        isActive = mode == CalculatorMode.SCIENTIFIC,
                        activeColor = colors.screenText,
                        inactiveColor = colors.screenSubtext
                    )
                    if (isInverse) {
                        StatusBadge(
                            text = "INV",
                            isActive = true,
                            activeColor = colors.keyNumBg,
                            inactiveColor = colors.screenSubtext
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (soundEnabled) {
                        Text(
                            text = "♫",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = colors.screenSubtext
                        )
                    }
                    Text(
                        text = "CALQ",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp,
                        color = colors.screenSubtext
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Display Digits (Right aligned, geometric digital font)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = if (hasError) (errorMessage ?: "Error") else displayValue,
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = displayFontSize,
                    color = if (hasError) colors.keyNumBg else colors.screenText,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("display_main_text")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Expression Sub-line (e.g., "28 + 67 - 20" or Live Preview)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live preview badge if available
                if (livePreview != null && livePreview != displayValue) {
                    Text(
                        text = "= $livePreview",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.keyOpBg
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Text(
                    text = expression.ifEmpty { " " },
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = colors.screenSubtext,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("display_expression_text")
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    isActive: Boolean,
    activeColor: Color,
    inactiveColor: Color
) {
    Text(
        text = text,
        fontFamily = ChakraPetchFontFamily,
        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
        fontSize = 10.sp,
        letterSpacing = 1.sp,
        color = if (isActive) activeColor else inactiveColor.copy(alpha = 0.4f)
    )
}

/**
 * Top Segmented Bar with hamburger navigation button and quick calculator controls.
 */
@Composable
fun CalqTopBar(
    isDarkTheme: Boolean,
    mode: CalculatorMode,
    angleUnit: AngleUnit,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    canSaveCalculation: Boolean,
    onOpenMenu: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleMode: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSaveCalculation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Leading Hamburger Menu + Mode & Angle Segmented Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("hamburger_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Navigation Menu",
                    tint = colors.onChassis,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Mode toggle (STD / SCI)
            SegmentedPill(
                label = if (mode == CalculatorMode.STANDARD) "STD" else "SCI",
                icon = Icons.Outlined.Functions,
                isActive = mode == CalculatorMode.SCIENTIFIC,
                onClick = onToggleMode,
                testTag = "toggle_mode_button"
            )

            // Angle unit toggle (DEG / RAD)
            SegmentedPill(
                label = if (angleUnit == AngleUnit.DEG) "DEG" else "RAD",
                icon = null,
                isActive = angleUnit == AngleUnit.RAD,
                onClick = onToggleAngleUnit,
                testTag = "toggle_angle_button"
            )
        }

        // Secondary Quick Utilities (Save, Sound, Haptics, Theme) — all >= 48dp touch targets
        Row(
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Save / Bookmark current calculation
            IconButton(
                onClick = onSaveCalculation,
                enabled = canSaveCalculation,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("save_calculation_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = "Save Calculation",
                    tint = if (canSaveCalculation) colors.keyOpBg else colors.onChassisSubtext.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Sound toggle
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_sound_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                    contentDescription = if (soundEnabled) "Mute Sound" else "Enable Sound",
                    tint = if (soundEnabled) colors.keyOpBg else colors.onChassisSubtext,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Haptics toggle
            IconButton(
                onClick = onToggleHaptics,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_haptics_button")
            ) {
                Icon(
                    imageVector = if (hapticsEnabled) Icons.Outlined.Vibration else Icons.Outlined.PhoneAndroid,
                    contentDescription = if (hapticsEnabled) "Disable Haptics" else "Enable Haptics",
                    tint = if (hapticsEnabled) colors.keyOpBg else colors.onChassisSubtext,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Theme toggle (Light/Dark inverted theme)
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_theme_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
                    tint = if (isDarkTheme) Color(0xFFFFB74D) else colors.keyUtilBg,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Consistent top app bar for secondary CALQ sections with hamburger menu and optional back button.
 * When both [onNavigateBack] and [onOpenMenu] are supplied, Back appears on the leading edge
 * and Menu remains accessible on the trailing edge so users can reach app-wide navigation from any mode.
 */
@Composable
fun CalqSectionTopBar(
    title: String,
    subtitle: String? = null,
    onOpenMenu: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val titleColor = colors.onChassis

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onNavigateBack != null) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("section_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate Back",
                    tint = titleColor
                )
            }
        } else if (onOpenMenu != null) {
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("hamburger_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Navigation Menu",
                    tint = titleColor
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = title.uppercase(),
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 1.2.sp,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = colors.onChassisSubtext,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            actions()
            if (onNavigateBack != null && onOpenMenu != null) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hamburger_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open Navigation Menu",
                        tint = titleColor
                    )
                }
            }
        }
    }
}

@Composable
fun SegmentedPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalCalqColors.current
    val pillShape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(pillShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = pillShape,
            color = if (isActive) colors.keyOpBg else colors.chassisBg,
            border = BorderStroke(
                1.dp,
                if (isActive) colors.keyOpBg else colors.chassisBorder
            ),
            modifier = Modifier.height(34.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isActive) Color.White else colors.onChassisSubtext,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = label,
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = if (isActive) Color.White else colors.onChassis
                )
            }
        }
    }
}
