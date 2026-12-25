package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion

/**
 * Tracks whether the top-level navigation drawer is currently open/opening so every
 * hamburger trigger smoothly squishes and rotates into a close "X" in sync with drawer motion.
 */
val LocalIsDrawerOpen = compositionLocalOf { false }

internal data class HamburgerMorphGeometry(
    val topOffsetFactor: Float,
    val bottomOffsetFactor: Float,
    val middleAlpha: Float,
    val middleScaleX: Float,
    val topRotationDeg: Float,
    val bottomRotationDeg: Float
)

private val HamburgerRotateEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

internal fun computeHamburgerMorphGeometry(progress: Float): HamburgerMorphGeometry {
    val t = progress.coerceIn(0f, 1f)
    // Phase 1 (0.00 -> 0.45): pull top and bottom bars toward center and fade middle bar out
    val squishT = FastOutSlowInEasing.transform((t / 0.45f).coerceIn(0f, 1f))
    // Phase 2 (0.40 -> 1.00): rotate outer bars into a centered close "X"
    val rotateT = HamburgerRotateEasing.transform(((t - 0.40f) / 0.60f).coerceIn(0f, 1f))

    return HamburgerMorphGeometry(
        topOffsetFactor = -(1f - squishT),
        bottomOffsetFactor = (1f - squishT),
        middleAlpha = (1f - squishT).coerceIn(0f, 1f),
        middleScaleX = 1f - 0.55f * squishT,
        topRotationDeg = 45f * rotateT,
        bottomRotationDeg = -45f * rotateT
    )
}

/**
 * Animated 3-bar hamburger menu icon that pulls top & bottom bars toward the center,
 * fades the middle bar out, and rotates the outer bars into a crisp "X" close icon.
 */
@Composable
fun CalqHamburgerCloseIcon(
    isOpen: Boolean,
    tint: Color,
    contentDescription: String?,
    iconSize: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val morphProgress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(
                durationMillis = CalqMotion.hamburgerMorphDurationMs,
                easing = LinearEasing
            )
        },
        label = "hamburgerMorphProgress"
    )
    val geom = computeHamburgerMorphGeometry(morphProgress)

    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .size(iconSize)
            .then(semanticsModifier)
    ) {
        val barHalfLen = size.width * (8.5f / 24f)
        val barSpacing = size.height * (5.2f / 24f)
        val strokeWidth = size.minDimension * (2.0f / 24f)
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f

        if (geom.middleAlpha > 0.005f) {
            val midHalf = barHalfLen * geom.middleScaleX
            drawLine(
                color = tint.copy(alpha = tint.alpha * geom.middleAlpha),
                start = Offset(cx - midHalf, cy),
                end = Offset(cx + midHalf, cy),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        val topY = cy + geom.topOffsetFactor * barSpacing
        rotate(degrees = geom.topRotationDeg, pivot = Offset(cx, topY)) {
            drawLine(
                color = tint,
                start = Offset(cx - barHalfLen, topY),
                end = Offset(cx + barHalfLen, topY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        val bottomY = cy + geom.bottomOffsetFactor * barSpacing
        rotate(degrees = geom.bottomRotationDeg, pivot = Offset(cx, bottomY)) {
            drawLine(
                color = tint,
                start = Offset(cx - barHalfLen, bottomY),
                end = Offset(cx + barHalfLen, bottomY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Stitch architectural top bar used across all secondary CALQ screens.
 * Supports leading Back or Menu button, Mulish title-lg heading, trailing actions,
 * and a crisp 1dp bottom border.
 */
@Composable
fun CalqSectionTopBar(
    title: String,
    subtitle: String? = null,
    onOpenMenu: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    strongDivider: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val isDrawerOpen = LocalIsDrawerOpen.current
    val dividerColor = if (strongDivider) colors.gridBorder else colors.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onNavigateBack != null) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("section_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate Back",
                        tint = colors.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else if (onOpenMenu != null) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("hamburger_menu_button")
                ) {
                    CalqHamburgerCloseIcon(
                        isOpen = isDrawerOpen,
                        tint = colors.onSurface,
                        contentDescription = if (isDrawerOpen) "Close Navigation Menu" else "Open Navigation Menu"
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                actions()
                if (onNavigateBack != null && onOpenMenu != null) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("hamburger_menu_button")
                    ) {
                        CalqHamburgerCloseIcon(
                            isOpen = isDrawerOpen,
                            tint = colors.onSurface,
                            contentDescription = if (isDrawerOpen) "Close Navigation Menu" else "Open Navigation Menu"
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = CalqSpacing.divider, color = dividerColor)
    }
}

/**
 * Stitch 0dp edge-to-edge architectural keypad cell with crisp 90ms press feedback,
 * sound, and haptic triggers.
 */
@Composable
fun CalqKeypadCell(
    label: String,
    backgroundColor: Color,
    pressedBackgroundColor: Color,
    contentColor: Color,
    textStyle: TextStyle = CalqMonoTypography.keypadDigit,
    icon: ImageVector? = null,
    contentDescriptionText: String = label,
    keyType: SoundKeyType = SoundKeyType.NUMBER,
    hapticType: HapticType? = HapticType.KEY_PRESS,
    soundManager: TactileFeedbackManager? = null,
    testTag: String = "key_$label",
    shape: Shape = CalqShapes.none,
    border: BorderStroke? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current
    val tactile = soundManager ?: LocalTactileFeedback.current
    val reducedMotion = rememberReducedMotion()

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed) pressedBackgroundColor else backgroundColor,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(durationMillis = CalqMotion.pressDurationMs)
        },
        label = "keypadCellBg"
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
        label = "keypadGlyphScale"
    )

    val borderModifier = if (border != null) {
        Modifier.border(border, shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(animatedBg)
            .then(borderModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.copy(alpha = 0.14f)),
                role = Role.Button
            ) {
                tactile?.playClickSound(keyType)
                if (hapticType != null) {
                    tactile?.performHaptic(view, hapticType)
                }
                onClick()
            }
            .testTag(testTag)
            .semantics { contentDescription = contentDescriptionText },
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
                modifier = Modifier.graphicsLayer {
                    scaleX = glyphScale
                    scaleY = glyphScale
                }
            )
        }
    }
}

/**
 * Stitch 8dp-rounded scientific strip key (48dp min-height, surfaceContainerLow).
 */
@Composable
fun CalqScientificKey(
    label: String,
    isActive: Boolean = false,
    contentDescriptionText: String = label,
    keyType: SoundKeyType = SoundKeyType.UTILITY,
    soundManager: TactileFeedbackManager? = null,
    testTag: String = "key_$label",
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current
    val tactile = soundManager ?: LocalTactileFeedback.current
    val reducedMotion = rememberReducedMotion()

    val baseBg = if (isActive) colors.primary else colors.surfaceContainerLow
    val pressedBg = if (isActive) colors.primary.copy(alpha = 0.85f) else colors.surfaceContainerHigh
    val contentColor = if (isActive) colors.onPrimary else colors.onSurface

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed) pressedBg else baseBg,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(durationMillis = CalqMotion.pressDurationMs)
        },
        label = "sciKeyBg"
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
        label = "sciKeyGlyphScale"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .clip(CalqShapes.default)
            .background(animatedBg)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.copy(alpha = 0.15f)),
                role = Role.Button
            ) {
                tactile?.playClickSound(keyType)
                tactile?.performHaptic(view, HapticType.KEY_PRESS)
                onClick()
            }
            .testTag(testTag)
            .semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                val transition = if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    fadeIn(tween(110)) togetherWith fadeOut(tween(90))
                }
                transition using SizeTransform(clip = false)
            },
            label = "sciKeyLabel"
        ) { targetLabel ->
            Text(
                text = targetLabel,
                style = CalqMonoTypography.scientificKey,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier.graphicsLayer {
                    scaleX = glyphScale
                    scaleY = glyphScale
                }
            )
        }
    }
}

/**
 * Stitch selectable chip with >= 48dp touch target, 8dp corners, crisp 1dp border when unselected,
 * smooth 150ms selection color transitions, and optional semantic TICK haptic on discrete selection.
 */
@Composable
fun CalqChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useMonospace: Boolean = false,
    compactHeight: Dp = 38.dp,
    enableHaptic: Boolean = true,
    testTag: String? = null
) {
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val duration = if (reducedMotion) 0 else CalqMotion.exitDurationMs

    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.surfaceContainerLow,
        animationSpec = tween(durationMillis = duration),
        label = "chipBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.onSurface,
        animationSpec = tween(durationMillis = duration),
        label = "chipFg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.outlineVariant,
        animationSpec = tween(durationMillis = duration),
        label = "chipBorder"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
            .clip(CalqShapes.default)
            .clickable(role = Role.Tab) {
                if (enableHaptic && !selected) {
                    tactile?.performHaptic(view, HapticType.TICK)
                }
                onClick()
            }
            .let { if (testTag != null) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CalqShapes.default,
            color = bgColor,
            border = BorderStroke(CalqSpacing.divider, borderColor),
            modifier = Modifier.defaultMinSize(minHeight = compactHeight)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = if (useMonospace) CalqMonoTypography.monoMedium else MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = fgColor,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Stitch monochrome capsule switch matching settings/code.html with a 48dp minimum touch target.
 */
@Composable
fun CalqPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescriptionText: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val reducedMotion = rememberReducedMotion()
    val colorSpec: AnimationSpec<Color> = if (reducedMotion) {
        snap()
    } else {
        tween(durationMillis = CalqMotion.exitDurationMs, easing = LinearOutSlowInEasing)
    }
    val dpSpec: AnimationSpec<Dp> = if (reducedMotion) {
        snap()
    } else {
        tween(durationMillis = CalqMotion.exitDurationMs, easing = LinearOutSlowInEasing)
    }

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.onSurface else colors.surfaceContainerHighest,
        animationSpec = colorSpec,
        label = "switchTrack"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) colors.onSurface else colors.outlineVariant,
        animationSpec = colorSpec,
        label = "switchBorder"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) colors.surfaceContainerLowest else colors.onSurface,
        animationSpec = colorSpec,
        label = "switchThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = dpSpec,
        label = "switchThumbOffset"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = CalqSpacing.touchTarget)
            .clip(CalqShapes.full)
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            )
            .testTag(testTag)
            .semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .clip(CalqShapes.full)
                .background(trackColor)
                .border(CalqSpacing.divider, borderColor, CalqShapes.full),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CalqShapes.full)
                    .background(thumbColor)
            )
        }
    }
}

/**
 * Stitch solid primary action button (8dp corners, >= 48dp height).
 */
@Composable
fun CalqPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val colors = LocalCalqColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CalqShapes.default,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceContainerHigh,
            disabledContentColor = colors.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

/**
 * Stitch crisp 1dp-outlined secondary button (8dp corners, >= 48dp height).
 */
@Composable
fun CalqOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    borderColor: Color = LocalCalqColors.current.onSurface,
    contentColor: Color = LocalCalqColors.current.onSurface,
    testTag: String? = null
) {
    val colors = LocalCalqColors.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CalqShapes.default,
        border = BorderStroke(
            CalqSpacing.divider,
            if (enabled) borderColor else colors.outlineVariant
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surfaceContainerLowest,
            contentColor = contentColor,
            disabledContentColor = colors.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

/**
 * Stitch empty state container with centered icon tile, heading, and body message.
 */
@Composable
fun CalqEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val colors = LocalCalqColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CalqShapes.md)
                .background(colors.surfaceContainerLow)
                .border(CalqSpacing.divider, colors.outlineVariant, CalqShapes.md),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(20.dp))
            action()
        }
    }
}

/**
 * Stitch architectural modal dialog (16dp radius, 1dp outlineVariant border, surfaceContainerLowest).
 */
@Composable
fun CalqDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmAction: @Composable () -> Unit,
    dismissAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalCalqColors.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = CalqShapes.lg,
            color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
            border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .elasticOverscroll(Orientation.Vertical)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
                    .testTag("calq_dialog_scroll_container")
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                content()
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissAction != null) {
                        dismissAction()
                    }
                    confirmAction()
                }
            }
        }
    }
}

/**
 * Custom scientific mode toolbar icon reproducing the two-line "√π / e=" symbol.
 * Drawn as resolution-independent Compose Canvas geometry so it stays sharp at every
 * density and unaffected by system font scaling.
 */
@Composable
fun CalqScientificModeIcon(
    tint: Color,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val strokeWidth = size.minDimension * (1.85f / 24f)
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Upper-left: radical symbol "√" with overbar extending across "π"
        val radicalPath = Path().apply {
            moveTo(w * 0.10f, h * 0.30f)
            lineTo(w * 0.21f, h * 0.28f)
            lineTo(w * 0.31f, h * 0.45f)
            lineTo(w * 0.45f, h * 0.10f)
            lineTo(w * 0.90f, h * 0.10f)
        }
        drawPath(path = radicalPath, color = tint, style = stroke)

        // Upper-right: "π" tucked beneath the overbar
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.24f),
            end = Offset(w * 0.87f, h * 0.24f),
            strokeWidth = strokeWidth * 0.95f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.60f, h * 0.24f),
            end = Offset(w * 0.58f, h * 0.46f),
            strokeWidth = strokeWidth * 0.92f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.77f, h * 0.24f),
            end = Offset(w * 0.78f, h * 0.46f),
            strokeWidth = strokeWidth * 0.92f,
            cap = StrokeCap.Round
        )

        // Lower-left: lowercase "e"
        val ePath = Path().apply {
            moveTo(w * 0.17f, h * 0.74f)
            lineTo(w * 0.46f, h * 0.74f)
            cubicTo(w * 0.46f, h * 0.58f, w * 0.16f, h * 0.58f, w * 0.16f, h * 0.74f)
            cubicTo(w * 0.16f, h * 0.90f, w * 0.37f, h * 0.92f, w * 0.44f, h * 0.84f)
        }
        drawPath(path = ePath, color = tint, style = stroke)

        // Lower-right: equals sign "="
        drawLine(
            color = tint,
            start = Offset(w * 0.58f, h * 0.67f),
            end = Offset(w * 0.87f, h * 0.67f),
            strokeWidth = strokeWidth * 0.95f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.58f, h * 0.82f),
            end = Offset(w * 0.87f, h * 0.82f),
            strokeWidth = strokeWidth * 0.95f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Draws an evenly spaced, low-contrast geometric dot grid behind a display surface.
 * Uses pure Compose Canvas drawing with no bitmaps, textures, or continuous animations.
 */
fun Modifier.calqDottedSurface(
    dotColor: Color,
    dotDiameter: Dp = 2.dp,
    spacing: Dp = 28.dp,
    edgePadding: Dp = 14.dp
): Modifier = drawBehind {
    val radiusPx = (dotDiameter.toPx() * 0.5f).coerceAtLeast(0.5f)
    val spacingPx = spacing.toPx().coerceAtLeast(radiusPx * 4f)
    val edgePx = edgePadding.toPx()

    val usableWidth = size.width - edgePx * 2f
    val usableHeight = size.height - edgePx * 2f
    if (usableWidth < 0f || usableHeight < 0f) return@drawBehind

    val cols = (usableWidth / spacingPx).toInt() + 1
    val rows = (usableHeight / spacingPx).toInt() + 1

    val totalSpanX = (cols - 1).coerceAtLeast(0) * spacingPx
    val totalSpanY = (rows - 1).coerceAtLeast(0) * spacingPx

    val startX = (size.width - totalSpanX) * 0.5f
    val startY = (size.height - totalSpanY) * 0.5f

    for (r in 0 until rows) {
        val cy = startY + r * spacingPx
        for (c in 0 until cols) {
            val cx = startX + c * spacingPx
            drawCircle(
                color = dotColor,
                radius = radiusPx,
                center = Offset(cx, cy)
            )
        }
    }
}
