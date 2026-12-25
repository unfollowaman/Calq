package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CalqMotion
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

val DrawerPaperUnfoldEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
val DrawerPaperFoldEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

val PaperUnfoldRotationYKey = SemanticsPropertyKey<Float>("PaperUnfoldRotationY")
val PaperUnfoldCreaseAlphaKey = SemanticsPropertyKey<Float>("PaperUnfoldCreaseAlpha")
val PaperUnfoldScrimAlphaKey = SemanticsPropertyKey<Float>("PaperUnfoldScrimAlpha")
val PaperUnfoldPivotXKey = SemanticsPropertyKey<Float>("PaperUnfoldPivotX")
val PaperUnfoldPivotYKey = SemanticsPropertyKey<Float>("PaperUnfoldPivotY")
val PaperUnfoldCameraDistanceKey = SemanticsPropertyKey<Float>("PaperUnfoldCameraDistance")
val PaperUnfoldViewportScaleKey = SemanticsPropertyKey<Float>("PaperUnfoldViewportScale")
val PaperUnfoldContentAlphaKey = SemanticsPropertyKey<Float>("PaperUnfoldContentAlpha")

fun SemanticsPropertyReceiver.paperUnfoldSemantics(
    frame: PaperUnfoldFrame,
    cameraDistancePx: Float
) {
    this[PaperUnfoldRotationYKey] = frame.rotationYDeg
    this[PaperUnfoldCreaseAlphaKey] = frame.creaseAlpha
    this[PaperUnfoldScrimAlphaKey] = frame.scrimAlpha
    this[PaperUnfoldPivotXKey] = 0f
    this[PaperUnfoldPivotYKey] = 0.5f
    this[PaperUnfoldCameraDistanceKey] = cameraDistancePx
    this[PaperUnfoldContentAlphaKey] = frame.contentAlpha
}

@Immutable
data class PaperUnfoldFrame(
    val rotationYDeg: Float,
    val openProgress: Float,
    val visibilityAlpha: Float,
    val creaseAlpha: Float,
    val surfaceShadeAlpha: Float,
    val scrimAlpha: Float,
    val outerEdgeShadowAlpha: Float,
    val outerEdgeShadowWidthDp: Float,
    val projectedWidthFraction: Float,
    val viewportScale: Float,
    val viewportOffsetXDp: Float,
    val contentAlpha: Float,
    val contentOffsetXDp: Float,
    val edgeHighlightAlpha: Float,
    val cameraDistanceMultiplier: Float
)

fun computePaperUnfoldFrame(
    rotationYDeg: Float,
    reducedMotion: Boolean = false,
    cameraDistanceMultiplier: Float = CalqMotion.drawerCameraDistanceMultiplier
): PaperUnfoldFrame {
    val foldedAngle = CalqMotion.drawerFoldedRotationYDeg
    val openAngle = CalqMotion.drawerOpenRotationYDeg
    val clampedAngle = rotationYDeg.coerceIn(foldedAngle, openAngle)
    val openProgress = ((clampedAngle - foldedAngle) / (openAngle - foldedAngle)).coerceIn(0f, 1f)
    val foldFraction = (1f - openProgress).coerceIn(0f, 1f)

    // Smooth entry alpha across -92deg..-82deg so the edge softly catches light as it clears the bezel
    val visibilityAlpha = ((clampedAngle - (-92f)) / 10f).coerceIn(0f, 1f)

    // Starts dark while folded (-95deg) and fades completely transparent as drawer reaches 0deg
    val creaseAlpha = CalqMotion.drawerMaxCreaseAlpha * foldFraction
    val surfaceShadeAlpha = 0.11f * foldFraction
    val scrimAlpha = CalqMotion.drawerMaxScrimAlpha * openProgress

    // Projected horizontal width fraction in viewport space: 0 when >= 90deg edge-on, 1 at 0deg flat
    val angleRad = Math.toRadians(abs(clampedAngle).toDouble())
    val projectedWidthFraction = cos(angleRad).toFloat().coerceIn(0f, 1f)

    // Directional outer-edge drop shadow: broad & diffuse mid-swing, crisp & tight when landed flat
    val midSwingCurve = sin(openProgress * PI).toFloat().coerceIn(0f, 1f)
    val outerEdgeShadowAlpha = if (openProgress <= 0.04f) {
        0f
    } else {
        (0.24f * midSwingCurve + 0.11f * openProgress).coerceIn(0f, 0.28f)
    }
    val outerEdgeShadowWidthDp = 12f + 22f * midSwingCurve

    // Subtle viewport depth recess (disabled cleanly under reducedMotion)
    val viewportScale = if (reducedMotion) 1f else 1f - 0.015f * openProgress
    val viewportOffsetXDp = if (reducedMotion) 0f else 6f * openProgress

    // Content micro-settle over the flattening tail (openProgress 0.55..1.0) so typography never squishes abruptly
    val rawSettle = ((openProgress - 0.55f) / 0.45f).coerceIn(0f, 1f)
    val easedSettle = 1f - (1f - rawSettle) * (1f - rawSettle)
    val contentAlpha = if (reducedMotion) {
        if (openProgress > 0.01f) 1f else 0f
    } else {
        if (openProgress <= 0.001f) 0f else 0.65f + 0.35f * easedSettle
    }
    val contentOffsetXDp = if (reducedMotion) 0f else -6f * (1f - easedSettle)

    val edgeHighlightAlpha = (0.24f * openProgress).coerceIn(0f, 0.24f)

    return PaperUnfoldFrame(
        rotationYDeg = clampedAngle,
        openProgress = openProgress,
        visibilityAlpha = visibilityAlpha,
        creaseAlpha = creaseAlpha,
        surfaceShadeAlpha = surfaceShadeAlpha,
        scrimAlpha = scrimAlpha,
        outerEdgeShadowAlpha = outerEdgeShadowAlpha,
        outerEdgeShadowWidthDp = outerEdgeShadowWidthDp,
        projectedWidthFraction = projectedWidthFraction,
        viewportScale = viewportScale,
        viewportOffsetXDp = viewportOffsetXDp,
        contentAlpha = contentAlpha,
        contentOffsetXDp = contentOffsetXDp,
        edgeHighlightAlpha = edgeHighlightAlpha,
        cameraDistanceMultiplier = cameraDistanceMultiplier
    )
}

fun computeAngularVelocityDegPerSec(
    velocityPxPerSec: Float,
    drawerWidthPx: Float
): Float {
    val span = CalqMotion.drawerOpenRotationYDeg - CalqMotion.drawerFoldedRotationYDeg
    return ((velocityPxPerSec / drawerWidthPx.coerceAtLeast(1f)) * span).coerceIn(-1200f, 1200f)
}

@Stable
class PaperUnfoldDrawerState(initialOpen: Boolean = false) {
    var targetOpen by mutableStateOf(initialOpen)
        private set

    internal val rotationAnimatable = Animatable(
        if (initialOpen) CalqMotion.drawerOpenRotationYDeg else CalqMotion.drawerFoldedRotationYDeg
    ).apply {
        updateBounds(
            lowerBound = CalqMotion.drawerFoldedRotationYDeg,
            upperBound = CalqMotion.drawerOpenRotationYDeg
        )
    }

    val rotationYDeg: Float
        get() = rotationAnimatable.value

    val openProgress: Float
        get() = computePaperUnfoldFrame(rotationAnimatable.value).openProgress

    val isOpen: Boolean
        get() = openProgress > 0.01f || targetOpen

    suspend fun open(reducedMotion: Boolean = false) {
        targetOpen = true
        val targetAngle = CalqMotion.drawerOpenRotationYDeg
        if (reducedMotion) {
            rotationAnimatable.snapTo(targetAngle)
            return
        }
        val span = CalqMotion.drawerOpenRotationYDeg - CalqMotion.drawerFoldedRotationYDeg
        val remainingFraction = ((targetAngle - rotationAnimatable.value) / span).coerceIn(0.08f, 1f)
        val durationMs = (CalqMotion.drawerUnfoldDurationMs * remainingFraction).roundToInt()
            .coerceAtLeast(1)
        rotationAnimatable.animateTo(
            targetValue = targetAngle,
            animationSpec = tween(
                durationMillis = durationMs,
                easing = DrawerPaperUnfoldEasing
            )
        )
    }

    suspend fun close(reducedMotion: Boolean = false) {
        targetOpen = false
        val targetAngle = CalqMotion.drawerFoldedRotationYDeg
        if (reducedMotion) {
            rotationAnimatable.snapTo(targetAngle)
            return
        }
        val span = CalqMotion.drawerOpenRotationYDeg - CalqMotion.drawerFoldedRotationYDeg
        val remainingFraction = ((rotationAnimatable.value - targetAngle) / span).coerceIn(0.08f, 1f)
        val durationMs = (CalqMotion.drawerFoldDurationMs * remainingFraction).roundToInt()
            .coerceAtLeast(1)
        rotationAnimatable.animateTo(
            targetValue = targetAngle,
            animationSpec = tween(
                durationMillis = durationMs,
                easing = DrawerPaperFoldEasing
            )
        )
    }

    internal suspend fun dragToAngle(angleDeg: Float) {
        val clamped = angleDeg.coerceIn(
            CalqMotion.drawerFoldedRotationYDeg,
            CalqMotion.drawerOpenRotationYDeg
        )
        rotationAnimatable.snapTo(clamped)
        targetOpen = computePaperUnfoldFrame(clamped).openProgress >= 0.5f
    }

    internal suspend fun settleAfterDrag(
        velocityPxPerSec: Float,
        drawerWidthPx: Float,
        reducedMotion: Boolean
    ) {
        val shouldOpen = when {
            velocityPxPerSec > 380f -> true
            velocityPxPerSec < -380f -> false
            else -> openProgress >= 0.42f
        }
        targetOpen = shouldOpen
        val targetAngle = if (shouldOpen) {
            CalqMotion.drawerOpenRotationYDeg
        } else {
            CalqMotion.drawerFoldedRotationYDeg
        }
        if (reducedMotion) {
            rotationAnimatable.snapTo(targetAngle)
            return
        }

        // Preserve continuous finger angular velocity using a crisp damped spring on gesture handoff
        val angularVelocity = computeAngularVelocityDegPerSec(velocityPxPerSec, drawerWidthPx)
        val settleSpec = if (shouldOpen) {
            spring<Float>(
                dampingRatio = 0.90f,
                stiffness = 420f,
                visibilityThreshold = 0.05f
            )
        } else {
            spring<Float>(
                dampingRatio = 0.94f,
                stiffness = 620f,
                visibilityThreshold = 0.05f
            )
        }
        rotationAnimatable.animateTo(
            targetValue = targetAngle,
            animationSpec = settleSpec,
            initialVelocity = angularVelocity
        )
    }
}

@Composable
fun rememberPaperUnfoldDrawerState(initialOpen: Boolean = false): PaperUnfoldDrawerState {
    return remember { PaperUnfoldDrawerState(initialOpen = initialOpen) }
}

@Composable
fun PaperUnfoldDrawerLayout(
    drawerState: PaperUnfoldDrawerState,
    gesturesEnabled: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    drawerMaxWidth: Dp = 320.dp,
    scrimColor: Color = Color.Black,
    drawerContent: @Composable BoxScope.(isInteractive: Boolean, contentModifier: Modifier) -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val edgeTriggerWidthPx = with(density) { 28.dp.toPx() }
    val drawerWidthPx = with(density) { drawerMaxWidth.toPx().coerceAtLeast(1f) }
    val cameraDistanceValue = CalqMotion.drawerCameraDistanceMultiplier * density.density
    val frame = computePaperUnfoldFrame(
        rotationYDeg = drawerState.rotationYDeg,
        reducedMotion = reducedMotion
    )
    val isInteractive = drawerState.targetOpen || frame.openProgress > 0.04f

    val angleSpan = CalqMotion.drawerOpenRotationYDeg - CalqMotion.drawerFoldedRotationYDeg

    val contentSettleModifier = if (reducedMotion) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            alpha = frame.contentAlpha
            translationX = frame.contentOffsetXDp.dp.toPx()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(gesturesEnabled, reducedMotion, drawerState, drawerWidthPx) {
                if (!gesturesEnabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startedOpen = drawerState.targetOpen || drawerState.openProgress > 0.05f
                    if (!startedOpen && down.position.x > edgeTriggerWidthPx) {
                        return@awaitEachGesture
                    }

                    val velocityTracker = VelocityTracker()
                    var dragActive = false
                    val dragStart = awaitHorizontalTouchSlopOrCancellation(down.id) { change, overSlop ->
                        val validDirection = if (startedOpen) overSlop < 0f else overSlop > 0f
                        if (validDirection) {
                            change.consume()
                            dragActive = true
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                        }
                    }

                    if (dragStart != null && dragActive) {
                        horizontalDrag(dragStart.id) { change ->
                            val dx = change.positionChange().x
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            val deltaAngle = (dx / drawerWidthPx) * angleSpan
                            scope.launch {
                                drawerState.dragToAngle(drawerState.rotationYDeg + deltaAngle)
                            }
                        }
                        val velocityX = velocityTracker.calculateVelocity().x
                        scope.launch {
                            drawerState.settleAfterDrag(
                                velocityPxPerSec = velocityX,
                                drawerWidthPx = drawerWidthPx,
                                reducedMotion = reducedMotion
                            )
                        }
                    }
                }
            }
    ) {
        // Primary viewport content with synchronized depth recess
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (!reducedMotion && frame.openProgress > 0.001f) {
                        Modifier.graphicsLayer {
                            scaleX = frame.viewportScale
                            scaleY = frame.viewportScale
                            translationX = frame.viewportOffsetXDp.dp.toPx()
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                    } else {
                        Modifier
                    }
                )
                .semantics {
                    this[PaperUnfoldViewportScaleKey] = frame.viewportScale
                }
                .testTag("paper_unfold_viewport_container")
        ) {
            content()
        }

        // Synchronized backdrop scrim over main viewport
        if (frame.openProgress > 0.001f || drawerState.targetOpen) {
            val scrimInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor.copy(alpha = frame.scrimAlpha))
                    .then(
                        if (isInteractive) {
                            Modifier.clickable(
                                interactionSource = scrimInteraction,
                                indication = null,
                                onClick = {
                                    scope.launch { drawerState.close(reducedMotion = reducedMotion) }
                                }
                            )
                        } else {
                            Modifier
                        }
                    )
                    .testTag("paper_unfold_scrim")
            )
        }

        // Directional outer-edge drop shadow projected onto the viewport ahead of the swinging right edge
        if (frame.outerEdgeShadowAlpha > 0.001f && frame.projectedWidthFraction > 0.01f) {
            val shadowXOffsetPx = (drawerWidthPx * frame.projectedWidthFraction).roundToInt()
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .offset { IntOffset(x = shadowXOffsetPx, y = 0) }
                    .width(frame.outerEdgeShadowWidthDp.dp)
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Black.copy(alpha = frame.outerEdgeShadowAlpha),
                            0.45f to Color.Black.copy(alpha = frame.outerEdgeShadowAlpha * 0.35f),
                            1.0f to Color.Transparent
                        )
                    )
                    .testTag("paper_unfold_edge_shadow")
            )
        }

        // 3D perspective container anchored strictly at left-center hinge
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .widthIn(max = drawerMaxWidth)
                .graphicsLayer {
                    cameraDistance = cameraDistanceValue
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    rotationY = frame.rotationYDeg
                    alpha = frame.visibilityAlpha
                }
                .semantics {
                    paperUnfoldSemantics(
                        frame = frame,
                        cameraDistancePx = cameraDistanceValue
                    )
                }
                .testTag("paper_unfold_perspective_container")
        ) {
            drawerContent(isInteractive, contentSettleModifier)

            // Directional paper sheen + inner left hinge crease shadow + 1dp outer bezel highlight
            if (frame.creaseAlpha > 0.001f || frame.edgeHighlightAlpha > 0.001f) {
                Box(modifier = Modifier.matchParentSize()) {
                    if (frame.creaseAlpha > 0.001f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to Color.Black.copy(alpha = frame.surfaceShadeAlpha),
                                        0.65f to Color.Black.copy(alpha = frame.surfaceShadeAlpha * 0.35f),
                                        1.0f to Color.White.copy(alpha = frame.surfaceShadeAlpha * 0.18f)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxHeight()
                                .width(64.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to Color.Black.copy(alpha = frame.creaseAlpha),
                                        0.35f to Color.Black.copy(alpha = frame.creaseAlpha * 0.45f),
                                        0.72f to Color.Black.copy(alpha = frame.creaseAlpha * 0.12f),
                                        1.0f to Color.Transparent
                                    )
                                )
                                .testTag("paper_unfold_crease_shadow")
                        )
                    }
                    if (frame.edgeHighlightAlpha > 0.001f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(Color.White.copy(alpha = frame.edgeHighlightAlpha))
                        )
                    }
                }
            }
        }
    }
}
