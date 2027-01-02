package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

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

@Stable
internal class KeyPressFeedbackState {
    var bgProgress by mutableFloatStateOf(0f)
        private set
    var scaleProgress by mutableFloatStateOf(0f)
        private set

    fun snapTo(pressed: Boolean) {
        bgProgress = if (pressed) 1f else 0f
        scaleProgress = 0f
    }

    suspend fun animateTo(pressed: Boolean, reducedMotion: Boolean) {
        if (reducedMotion) {
            snapTo(pressed)
            return
        }
        val targetBg = if (pressed) 1f else 0f
        val targetScale = if (pressed) 1f else 0f
        val startBg = bgProgress
        val startScale = scaleProgress
        if (startBg == targetBg && startScale == targetScale) return

        val bgDurationNs = CalqMotion.pressDurationMs * 1_000_000L
        val scaleDurationNs = if (pressed) {
            CalqMotion.keyPressInDurationMs * 1_000_000L
        } else {
            CalqMotion.keyReleaseDurationMs * 1_000_000L
        }
        val maxDurationNs = maxOf(bgDurationNs, scaleDurationNs).coerceAtLeast(1L)
        val scaleEasing = if (pressed) FastOutLinearInEasing else LinearOutSlowInEasing

        var startNanos = Long.MIN_VALUE
        while (currentCoroutineContext().isActive) {
            val done = withFrameNanos { frameNanos ->
                if (startNanos == Long.MIN_VALUE) {
                    startNanos = frameNanos
                }
                val elapsed = (frameNanos - startNanos).coerceAtLeast(0L)
                val bgFraction = (elapsed.toFloat() / bgDurationNs).coerceIn(0f, 1f)
                val scaleFraction = (elapsed.toFloat() / scaleDurationNs).coerceIn(0f, 1f)

                val bgT = FastOutSlowInEasing.transform(bgFraction)
                val scaleT = scaleEasing.transform(scaleFraction)

                bgProgress = startBg + (targetBg - startBg) * bgT
                scaleProgress = startScale + (targetScale - startScale) * scaleT
                elapsed >= maxDurationNs
            }
            if (done) break
        }
        bgProgress = targetBg
        scaleProgress = targetScale
    }
}

@Composable
internal fun rememberKeypadPressFeedback(
    interactionSource: MutableInteractionSource,
    reducedMotion: Boolean
): KeyPressFeedbackState {
    val state = remember { KeyPressFeedbackState() }
    val currentReducedMotion by rememberUpdatedState(reducedMotion)

    LaunchedEffect(interactionSource) {
        var activePresses = 0
        var animJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    val wasPressed = activePresses > 0
                    activePresses++
                    if (!wasPressed) {
                        animJob?.cancel()
                        if (currentReducedMotion) {
                            animJob = null
                            state.snapTo(pressed = true)
                        } else {
                            animJob = launch {
                                state.animateTo(pressed = true, reducedMotion = false)
                            }
                        }
                    }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    if (activePresses > 0) activePresses--
                    if (activePresses == 0) {
                        animJob?.cancel()
                        if (currentReducedMotion) {
                            animJob = null
                            state.snapTo(pressed = false)
                        } else {
                            animJob = launch {
                                state.animateTo(pressed = false, reducedMotion = false)
                            }
                        }
                    }
                }
            }
        }
    }

    return state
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
    reducedMotion: Boolean = rememberReducedMotion(),
    testTag: String = "key_$label",
    shape: Shape = CalqShapes.none,
    border: BorderStroke? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val view = LocalView.current
    val tactile = soundManager ?: LocalTactileFeedback.current
    val pressFeedback = rememberKeypadPressFeedback(
        interactionSource = interactionSource,
        reducedMotion = reducedMotion
    )

    val borderModifier = if (border != null) {
        Modifier.border(border, shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                val p = pressFeedback.bgProgress
                val resolvedBg = when {
                    p <= 0f -> backgroundColor
                    p >= 1f -> pressedBackgroundColor
                    else -> lerp(backgroundColor, pressedBackgroundColor, p)
                }
                drawRect(resolvedBg)
            }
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
                        val scale = if (reducedMotion) {
                            1f
                        } else {
                            1f - (1f - CalqMotion.keyPressGlyphScale) * pressFeedback.scaleProgress
                        }
                        scaleX = scale
                        scaleY = scale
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
                    val scale = if (reducedMotion) {
                        1f
                    } else {
                        1f - (1f - CalqMotion.keyPressGlyphScale) * pressFeedback.scaleProgress
                    }
                    scaleX = scale
                    scaleY = scale
                }
            )
        }
    }
}

@Composable
private fun ScientificKeyLabelText(
    label: String,
    contentColor: Color,
    pressFeedback: KeyPressFeedbackState,
    reducedMotion: Boolean
) {
    Text(
        text = label,
        style = CalqMonoTypography.scientificKey,
        color = contentColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Clip,
        modifier = Modifier.graphicsLayer {
            val scale = if (reducedMotion) {
                1f
            } else {
                1f - (1f - CalqMotion.keyPressGlyphScale) * pressFeedback.scaleProgress
            }
            scaleX = scale
            scaleY = scale
        }
    )
}

/**
 * Stitch 8dp-rounded scientific strip key (48dp min-height, surfaceContainerLow).
 */
@Composable
fun CalqScientificKey(
    label: String,
    isActive: Boolean = false,
    animateLabelChanges: Boolean = false,
    contentDescriptionText: String = label,
    keyType: SoundKeyType = SoundKeyType.UTILITY,
    soundManager: TactileFeedbackManager? = null,
    reducedMotion: Boolean = rememberReducedMotion(),
    testTag: String = "key_$label",
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val view = LocalView.current
    val tactile = soundManager ?: LocalTactileFeedback.current
    val pressFeedback = rememberKeypadPressFeedback(
        interactionSource = interactionSource,
        reducedMotion = reducedMotion
    )

    val baseBg = if (isActive) colors.primary else colors.surfaceContainerLow
    val pressedBg = if (isActive) colors.primary.copy(alpha = 0.85f) else colors.surfaceContainerHigh
    val contentColor = if (isActive) colors.onPrimary else colors.onSurface

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .clip(CalqShapes.default)
            .drawBehind {
                val p = pressFeedback.bgProgress
                val resolvedBg = when {
                    p <= 0f -> baseBg
                    p >= 1f -> pressedBg
                    else -> lerp(baseBg, pressedBg, p)
                }
                drawRect(resolvedBg)
            }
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
        if (animateLabelChanges) {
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
                ScientificKeyLabelText(
                    label = targetLabel,
                    contentColor = contentColor,
                    pressFeedback = pressFeedback,
                    reducedMotion = reducedMotion
                )
            }
        } else {
            ScientificKeyLabelText(
                label = label,
                contentColor = contentColor,
                pressFeedback = pressFeedback,
                reducedMotion = reducedMotion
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
    reducedMotion: Boolean = rememberReducedMotion(),
    testTag: String? = null
) {
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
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
 * Tactile multi-option segmented control with >= 48dp touch targets per segment,
 * crisp 1dp border housing, smooth selection transition, reduced-motion support,
 * and optional root-coordinate origin reporting for radial theme wipes.
 */
@Composable
fun <T> CalqSegmentedControl(
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    useMonospace: Boolean = false,
    reducedMotion: Boolean = rememberReducedMotion(),
    optionTestTag: ((T) -> String)? = null,
    onBeforeSelect: ((T, Offset?) -> Unit)? = null
) {
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val animDuration = if (reducedMotion) 0 else CalqMotion.exitDurationMs

    Surface(
        shape = CalqShapes.default,
        color = colors.surfaceContainerLow,
        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                var segmentOriginInRoot by remember(option) { mutableStateOf<Offset?>(null) }

                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) colors.primary else Color.Transparent,
                    animationSpec = if (reducedMotion) snap() else tween(durationMillis = animDuration),
                    label = "segmentedBg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                    animationSpec = if (reducedMotion) snap() else tween(durationMillis = animDuration),
                    label = "segmentedFg"
                )

                val tagModifier = if (optionTestTag != null) {
                    Modifier.testTag(optionTestTag(option))
                } else {
                    Modifier
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                        .clip(CalqShapes.default)
                        .background(bgColor)
                        .onGloballyPositioned { coords ->
                            segmentOriginInRoot = coords.boundsInRoot().center
                        }
                        .clickable(role = Role.RadioButton) {
                            onBeforeSelect?.invoke(option, segmentOriginInRoot)
                            if (!isSelected) {
                                tactile?.performHaptic(view, HapticType.TICK)
                            }
                            onSelect(option)
                        }
                        .then(tagModifier)
                        .semantics {
                            selected = isSelected
                            contentDescription = "${optionLabel(option)}${if (isSelected) ", selected" else ""}"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = optionLabel(option),
                        style = if (useMonospace) {
                            CalqMonoTypography.monoMedium
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fgColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                    )
                }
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
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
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
 * Shared architectural search field (12dp radius, chassis OutlinedTextField colors, >= 48dp clear action).
 */
@Composable
fun CalqSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    inputTestTag: String,
    clearButtonTestTag: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = Icons.Outlined.Search,
    leadingContentDescription: String = "Search",
    clearContentDescription: String = "Clear search",
    onClear: () -> Unit = { onQueryChange("") }
) {
    val colors = LocalCalqColors.current
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = leadingContentDescription,
                tint = colors.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag(clearButtonTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = clearContentDescription,
                        tint = colors.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = CalqShapes.md,
        colors = calqChassisTextFieldColors(),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CalqSpacing.pageMargin, vertical = 10.dp)
            .testTag(inputTestTag)
    )
}

/**
 * Vertically centered wrapper around [CalqEmptyState] with optional extra action content below.
 */
@Composable
fun CalqCenteredEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CalqEmptyState(
            icon = icon,
            title = title,
            subtitle = subtitle,
            action = action
        )
        extraContent?.invoke(this)
    }
}

/**
 * Shared confirmation modal built atop [CalqDialog].
 */
@Composable
fun CalqConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "Cancel",
    confirmTestTag: String? = null
) {
    val colors = LocalCalqColors.current
    CalqDialog(
        title = title,
        onDismissRequest = onDismiss,
        dismissAction = {
            CalqOutlinedButton(
                text = dismissText,
                onClick = onDismiss,
                borderColor = colors.outlineVariant
            )
        },
        confirmAction = {
            CalqPrimaryButton(
                text = confirmText,
                onClick = onConfirm,
                testTag = confirmTestTag
            )
        }
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )
    }
}

/**
 * Shared calculation bookmarking dialog used by Calculator and History screens.
 */
@Composable
fun CalqSaveCalculationDialog(
    dialogTitle: String,
    previewExpression: String?,
    titleValue: String,
    onTitleChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean = true,
    typesetPreview: Boolean = false,
    errorReason: String? = null,
    titlePlaceholder: String? = null,
    titleInputTestTag: String? = null,
    confirmButtonTestTag: String? = null
) {
    val colors = LocalCalqColors.current
    CalqDialog(
        title = dialogTitle,
        onDismissRequest = onDismiss,
        dismissAction = {
            CalqOutlinedButton(
                text = "Cancel",
                onClick = onDismiss,
                borderColor = colors.outlineVariant
            )
        },
        confirmAction = {
            CalqPrimaryButton(
                text = "Save",
                enabled = confirmEnabled,
                onClick = onConfirm,
                testTag = confirmButtonTestTag
            )
        }
    ) {
        if (previewExpression != null) {
            Surface(
                shape = CalqShapes.default,
                color = colors.surfaceContainerLow,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (typesetPreview) {
                    TypesetMathText(
                        expression = previewExpression,
                        enableSubscripts = false,
                        style = CalqMonoTypography.monoMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    Text(
                        text = previewExpression,
                        style = CalqMonoTypography.monoMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else if (errorReason != null) {
            Surface(
                shape = CalqShapes.default,
                color = colors.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = titleValue,
            onValueChange = onTitleChange,
            label = { Text("Title (optional)") },
            placeholder = titlePlaceholder?.let { hint -> { Text(hint) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (confirmEnabled) onConfirm() }),
            shape = CalqShapes.default,
            colors = calqChassisTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .let { if (titleInputTestTag != null) it.testTag(titleInputTestTag) else it }
        )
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

internal data class DottedSurfaceGeometry(
    val points: List<Offset>,
    val strokeWidthPx: Float,
    val cols: Int,
    val rows: Int,
    val spacingPx: Float,
    val startX: Float,
    val startY: Float
)

internal fun computeDottedSurfaceGeometry(
    widthPx: Float,
    heightPx: Float,
    dotDiameterPx: Float,
    spacingDpPx: Float,
    edgePaddingPx: Float
): DottedSurfaceGeometry {
    val radiusPx = (dotDiameterPx * 0.5f).coerceAtLeast(0.5f)
    val spacingPx = spacingDpPx.coerceAtLeast(radiusPx * 4f)

    val usableWidth = widthPx - edgePaddingPx * 2f
    val usableHeight = heightPx - edgePaddingPx * 2f
    if (usableWidth < 0f || usableHeight < 0f || !widthPx.isFinite() || !heightPx.isFinite()) {
        return DottedSurfaceGeometry(
            points = emptyList(),
            strokeWidthPx = radiusPx * 2f,
            cols = 0,
            rows = 0,
            spacingPx = spacingPx,
            startX = 0f,
            startY = 0f
        )
    }

    val cols = (usableWidth / spacingPx).toInt() + 1
    val rows = (usableHeight / spacingPx).toInt() + 1

    val totalSpanX = (cols - 1).coerceAtLeast(0) * spacingPx
    val totalSpanY = (rows - 1).coerceAtLeast(0) * spacingPx

    val startX = (widthPx - totalSpanX) * 0.5f
    val startY = (heightPx - totalSpanY) * 0.5f

    val points = ArrayList<Offset>(rows * cols)
    for (r in 0 until rows) {
        val cy = startY + r * spacingPx
        for (c in 0 until cols) {
            val cx = startX + c * spacingPx
            points.add(Offset(cx, cy))
        }
    }

    return DottedSurfaceGeometry(
        points = points,
        strokeWidthPx = radiusPx * 2f,
        cols = cols,
        rows = rows,
        spacingPx = spacingPx,
        startX = startX,
        startY = startY
    )
}

internal class CalqDottedSurfaceNode(
    var dotColor: Color,
    var dotDiameter: Dp,
    var spacing: Dp,
    var edgePadding: Dp
) : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {

    private var cachedWidth: Float = -1f
    private var cachedHeight: Float = -1f
    private var cachedDensity: Float = -1f
    private var cachedDotDiameter: Dp = Dp.Unspecified
    private var cachedSpacing: Dp = Dp.Unspecified
    private var cachedEdgePadding: Dp = Dp.Unspecified
    private var cachedGeometry: DottedSurfaceGeometry? = null

    override fun ContentDrawScope.draw() {
        val densityValue = currentValueOf(LocalDensity).density
        val w = size.width
        val h = size.height
        val geom = cachedGeometry?.takeIf {
            cachedWidth == w &&
                cachedHeight == h &&
                cachedDensity == densityValue &&
                cachedDotDiameter == dotDiameter &&
                cachedSpacing == spacing &&
                cachedEdgePadding == edgePadding
        } ?: computeDottedSurfaceGeometry(
            widthPx = w,
            heightPx = h,
            dotDiameterPx = dotDiameter.toPx(),
            spacingDpPx = spacing.toPx(),
            edgePaddingPx = edgePadding.toPx()
        ).also {
            cachedWidth = w
            cachedHeight = h
            cachedDensity = densityValue
            cachedDotDiameter = dotDiameter
            cachedSpacing = spacing
            cachedEdgePadding = edgePadding
            cachedGeometry = it
        }

        if (geom.points.isNotEmpty()) {
            drawPoints(
                points = geom.points,
                pointMode = PointMode.Points,
                color = dotColor,
                strokeWidth = geom.strokeWidthPx,
                cap = StrokeCap.Round
            )
        }
        drawContent()
    }

    override fun onDetach() {
        cachedGeometry = null
        cachedWidth = -1f
        cachedHeight = -1f
    }
}

private data class CalqDottedSurfaceElement(
    val dotColor: Color,
    val dotDiameter: Dp,
    val spacing: Dp,
    val edgePadding: Dp
) : ModifierNodeElement<CalqDottedSurfaceNode>() {

    override fun create(): CalqDottedSurfaceNode = CalqDottedSurfaceNode(
        dotColor = dotColor,
        dotDiameter = dotDiameter,
        spacing = spacing,
        edgePadding = edgePadding
    )

    override fun update(node: CalqDottedSurfaceNode) {
        val geometryChanged = node.dotDiameter != dotDiameter ||
            node.spacing != spacing ||
            node.edgePadding != edgePadding
        val colorChanged = node.dotColor != dotColor
        node.dotColor = dotColor
        node.dotDiameter = dotDiameter
        node.spacing = spacing
        node.edgePadding = edgePadding
        if (geometryChanged || colorChanged) {
            node.invalidateDraw()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "calqDottedSurface"
        properties["dotColor"] = dotColor
        properties["dotDiameter"] = dotDiameter
        properties["spacing"] = spacing
        properties["edgePadding"] = edgePadding
    }
}

/**
 * Draws an evenly spaced, low-contrast geometric dot grid behind a display surface.
 * Uses pure Compose Canvas `drawPoints` with cached node geometry so redraws (cursor blinks,
 * flash overlays, and theme color updates) never rebuild dot coordinates unless size, density,
 * dot diameter, spacing, or edge padding change.
 */
fun Modifier.calqDottedSurface(
    dotColor: Color,
    dotDiameter: Dp = 2.dp,
    spacing: Dp = 28.dp,
    edgePadding: Dp = 14.dp
): Modifier = this then CalqDottedSurfaceElement(
    dotColor = dotColor,
    dotDiameter = dotDiameter,
    spacing = spacing,
    edgePadding = edgePadding
)
