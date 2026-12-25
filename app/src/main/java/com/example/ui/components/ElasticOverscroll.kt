package com.example.ui.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sqrt

/**
 * Physical constants for CALQ's elastic (rubber-band) overscroll behavior.
 *
 * Uses an analytical hyperbolic drag curve (matching iOS UIScrollView asymptotic stiffness)
 * paired with a critically damped spring (`dampingRatio = 1.0`) so stretched containers return
 * quickly at first and settle smoothly into rest without jitter or overshoot oscillation.
 */
object ElasticOverscrollDefaults {
    const val ResistanceSlope = 0.55f
    val VerticalMaxStretch: Dp = 120.dp
    val HorizontalMaxStretch: Dp = 56.dp
    val MinStretchFloor: Dp = 28.dp
    const val ContainerStretchFraction = 0.35f

    const val SpringStiffness = 340f
    const val FlingMomentumScale = 0.42f
    val MinFlingImpactVelocity: Dp = 45.dp
    const val CatchSnapThresholdPx = 0.5f
}

/**
 * Pure, frame-rate-independent physics math for rubber-band drag resistance and critically damped
 * return velocity safety bounds.
 */
internal object ElasticOverscrollPhysics {

    /**
     * Advances a visual overscroll offset under a raw finger delta [rawDeltaPx] away from rest.
     *
     * Closed-form hyperbolic curve:
     * `v(x) = M * (k * x) / (M + k * x)`
     * where `k = slope` and `M = maxStretchPx`.
     * Inverting `currentVisualPx -> virtualPull` guarantees identical displacement regardless of
     * display refresh rate (60Hz / 90Hz / 120Hz) or event batching, while progressively stiffening
     * toward the asymptotic cap [maxStretchPx].
     */
    fun applyRubberBandStretch(
        currentVisualPx: Float,
        rawDeltaPx: Float,
        maxStretchPx: Float,
        slope: Float = ElasticOverscrollDefaults.ResistanceSlope
    ): Float {
        if (maxStretchPx <= 0.5f || rawDeltaPx == 0f || slope <= 0f) return 0f

        val absCurrent = abs(currentVisualPx).coerceIn(0f, maxStretchPx - 0.01f)
        val virtualCurrent = (maxStretchPx * absCurrent) / (slope * (maxStretchPx - absCurrent))
        val virtualNext = virtualCurrent + abs(rawDeltaPx)
        val absNext = (maxStretchPx * slope * virtualNext) / (maxStretchPx + slope * virtualNext)
        val direction = if (currentVisualPx != 0f && sign(currentVisualPx) == sign(rawDeltaPx)) {
            sign(currentVisualPx)
        } else {
            sign(rawDeltaPx)
        }
        return (direction * absNext).coerceIn(-maxStretchPx, maxStretchPx)
    }

    /**
     * Instantaneous compliance `dv/dx = k * (1 - |v| / M)^2` at the given visual offset.
     */
    fun complianceAt(
        currentVisualPx: Float,
        maxStretchPx: Float,
        slope: Float = ElasticOverscrollDefaults.ResistanceSlope
    ): Float {
        if (maxStretchPx <= 0f) return 0f
        val ratio = (abs(currentVisualPx) / maxStretchPx).coerceIn(0f, 1f)
        val oneMinusRatio = 1f - ratio
        return slope * oneMinusRatio * oneMinusRatio
    }

    /**
     * Caps velocity for a critically damped spring targeting `0f` so:
     * - Momentum impact from `0` stays within `0.65 * maxStretchPx` peak overshoot.
     * - Outward flick velocity while stretched receives progressive resistance.
     * - Inward flick velocity toward `0` satisfies `|v_inward| < omega * |offset|` (critical
     *   damping condition guaranteeing zero opposite-edge crossover).
     */
    fun sanitizeSpringVelocity(
        currentOffsetPx: Float,
        rawVelocityPxPerSec: Float,
        maxStretchPx: Float,
        stiffness: Float = ElasticOverscrollDefaults.SpringStiffness
    ): Float {
        if (maxStretchPx <= 0.5f || stiffness <= 0f) return 0f
        val omega = sqrt(stiffness)

        // Impact from resting boundary: x_max = v0 / (e * omega)
        if (abs(currentOffsetPx) <= ElasticOverscrollDefaults.CatchSnapThresholdPx) {
            val maxImpactV0 = maxStretchPx * 0.65f * E.toFloat() * omega
            return rawVelocityPxPerSec.coerceIn(-maxImpactV0, maxImpactV0)
        }

        val absOffset = abs(currentOffsetPx)
        val sameDirection = sign(rawVelocityPxPerSec) == sign(currentOffsetPx)
        if (sameDirection) {
            val outwardHeadroom = (maxStretchPx - absOffset).coerceAtLeast(0f)
            val maxOutwardV0 = outwardHeadroom * omega * 1.4f
            val resisted = rawVelocityPxPerSec * complianceAt(currentOffsetPx, maxStretchPx)
            return resisted.coerceIn(-maxOutwardV0, maxOutwardV0)
        } else {
            // Keep x(t) on the same side of 0: (v0 + omega * x0) >= 0 -> |v_inward| <= 0.92 * omega * |x0|
            val maxInwardV0 = omega * absOffset * 0.92f
            return rawVelocityPxPerSec.coerceIn(-maxInwardV0, maxInwardV0)
        }
    }
}

@Stable
class ElasticOverscrollState internal constructor(
    val orientation: Orientation,
    private val coroutineScope: CoroutineScope,
    initialEnabled: Boolean,
    initialReducedMotion: Boolean,
    initialRequestedMaxStretchPx: Float,
    initialMinFloorPx: Float,
    initialMinImpactVelocityPxPerSec: Float
) {
    private val _offsetPx = mutableFloatStateOf(0f)
    val offsetPx: Float get() = _offsetPx.floatValue

    val isStretched: Boolean get() = abs(_offsetPx.floatValue) > ElasticOverscrollDefaults.CatchSnapThresholdPx

    internal var enabled: Boolean = initialEnabled
        set(value) {
            field = value
            if (!value) snapImmediateToRest()
        }

    internal var reducedMotion: Boolean = initialReducedMotion
        set(value) {
            field = value
            if (value) snapImmediateToRest()
        }

    internal var requestedMaxStretchPx: Float = initialRequestedMaxStretchPx
    internal var minFloorPx: Float = initialMinFloorPx
    internal var minImpactVelocityPxPerSec: Float = initialMinImpactVelocityPxPerSec

    private var containerMainAxisPx: Float = 0f
    private var springJob: Job? = null
    private var releaseFallbackJob: Job? = null
    private var isPointerDown: Boolean = false
    private var flingHandledRelease: Boolean = false

    val effectiveMaxStretchPx: Float
        get() = if (containerMainAxisPx > 0f) {
            min(
                requestedMaxStretchPx,
                max(minFloorPx, containerMainAxisPx * ElasticOverscrollDefaults.ContainerStretchFraction)
            )
        } else {
            requestedMaxStretchPx
        }

    val isSpringAnimating: Boolean get() = springJob?.isActive == true

    internal fun updateContainerSizePx(sizePx: Float) {
        if (sizePx > 0f) {
            containerMainAxisPx = sizePx
        }
    }

    internal fun onPointerDown() {
        isPointerDown = true
        flingHandledRelease = false
        releaseFallbackJob?.cancel()
        releaseFallbackJob = null
        // Freeze any in-progress spring immediately at the exact caught offset without jumping
        if (springJob?.isActive == true) {
            springJob?.cancel()
            springJob = null
        }
    }

    internal fun onAllPointersUp() {
        isPointerDown = false
        if (!flingHandledRelease &&
            abs(_offsetPx.floatValue) > ElasticOverscrollDefaults.CatchSnapThresholdPx &&
            springJob?.isActive != true
        ) {
            releaseFallbackJob?.cancel()
            releaseFallbackJob = coroutineScope.launch {
                if (!isPointerDown &&
                    !flingHandledRelease &&
                    abs(_offsetPx.floatValue) > ElasticOverscrollDefaults.CatchSnapThresholdPx &&
                    springJob?.isActive != true
                ) {
                    launchSpringToRest(0f)
                }
            }
        }
    }

    fun snapImmediateToRest() {
        springJob?.cancel()
        springJob = null
        releaseFallbackJob?.cancel()
        releaseFallbackJob = null
        _offsetPx.floatValue = 0f
    }

    internal fun launchSpringToRest(rawVelocityPxPerSec: Float) {
        springJob?.cancel()
        releaseFallbackJob?.cancel()
        releaseFallbackJob = null

        if (!enabled || reducedMotion) {
            _offsetPx.floatValue = 0f
            return
        }

        val maxStretch = effectiveMaxStretchPx
        val current = _offsetPx.floatValue
        val safeV0 = ElasticOverscrollPhysics.sanitizeSpringVelocity(
            currentOffsetPx = current,
            rawVelocityPxPerSec = rawVelocityPxPerSec,
            maxStretchPx = maxStretch,
            stiffness = ElasticOverscrollDefaults.SpringStiffness
        )

        if (abs(current) <= ElasticOverscrollDefaults.CatchSnapThresholdPx &&
            abs(safeV0) < minImpactVelocityPxPerSec
        ) {
            _offsetPx.floatValue = 0f
            return
        }

        // Sub-pixel seed when starting from 0 with fling momentum ensures Compose AnimationState
        // never treats targetValue == initialValue as immediately settled before frame 1.
        val startValue = if (abs(current) < 0.01f && abs(safeV0) >= minImpactVelocityPxPerSec) {
            sign(safeV0) * 0.5f
        } else {
            current
        }
        _offsetPx.floatValue = startValue

        springJob = coroutineScope.launch {
            try {
                val animState = AnimationState(
                    initialValue = startValue,
                    initialVelocity = safeV0
                )
                animState.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = ElasticOverscrollDefaults.SpringStiffness
                    )
                ) {
                    _offsetPx.floatValue = value.coerceIn(-maxStretch, maxStretch)
                }
                _offsetPx.floatValue = 0f
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
        }
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {

        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (!enabled || reducedMotion) return Offset.Zero
            if (source != NestedScrollSource.UserInput) return Offset.Zero

            val delta = axisValue(available)
            val current = _offsetPx.floatValue
            if (abs(current) <= 0.01f || delta == 0f) return Offset.Zero

            // Dragging in the opposite direction while stretched unwinds tension back to 0
            // before normal scrolling of the inner container resumes.
            val isUnwinding = (current > 0f && delta < 0f) || (current < 0f && delta > 0f)
            if (!isUnwinding) return Offset.Zero

            springJob?.cancel()
            springJob = null

            val next = if (current > 0f) {
                (current + delta).coerceAtLeast(0f)
            } else {
                (current + delta).coerceAtMost(0f)
            }
            val consumed = next - current
            _offsetPx.floatValue = if (abs(next) < 0.01f) 0f else next
            return toOffset(consumed)
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (!enabled || reducedMotion) return Offset.Zero
            // SideEffect (fling frames hitting boundary) is handled as continuous momentum overshoot in onPostFling.
            if (source != NestedScrollSource.UserInput) return Offset.Zero

            val delta = axisValue(available)
            if (abs(delta) < 0.001f) return Offset.Zero

            springJob?.cancel()
            springJob = null

            val next = ElasticOverscrollPhysics.applyRubberBandStretch(
                currentVisualPx = _offsetPx.floatValue,
                rawDeltaPx = delta,
                maxStretchPx = effectiveMaxStretchPx,
                slope = ElasticOverscrollDefaults.ResistanceSlope
            )
            _offsetPx.floatValue = next
            return toOffset(delta)
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (!enabled || reducedMotion) return Velocity.Zero
            val current = _offsetPx.floatValue
            val velocity = velocityValue(available)

            if (abs(current) > ElasticOverscrollDefaults.CatchSnapThresholdPx) {
                flingHandledRelease = true
                releaseFallbackJob?.cancel()
                releaseFallbackJob = null
                launchSpringToRest(velocity)
                return toVelocity(velocity)
            }
            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (!enabled || reducedMotion) return Velocity.Zero
            val leftover = velocityValue(available)

            if (abs(leftover) >= minImpactVelocityPxPerSec &&
                abs(_offsetPx.floatValue) <= ElasticOverscrollDefaults.CatchSnapThresholdPx
            ) {
                flingHandledRelease = true
                releaseFallbackJob?.cancel()
                releaseFallbackJob = null
                launchSpringToRest(leftover * ElasticOverscrollDefaults.FlingMomentumScale)
                return toVelocity(leftover)
            }

            if (abs(_offsetPx.floatValue) > ElasticOverscrollDefaults.CatchSnapThresholdPx &&
                springJob?.isActive != true
            ) {
                flingHandledRelease = true
                launchSpringToRest(0f)
            }
            return Velocity.Zero
        }
    }

    private fun axisValue(offset: Offset): Float =
        if (orientation == Orientation.Vertical) offset.y else offset.x

    private fun velocityValue(velocity: Velocity): Float =
        if (orientation == Orientation.Vertical) velocity.y else velocity.x

    private fun toOffset(value: Float): Offset =
        if (orientation == Orientation.Vertical) Offset(0f, value) else Offset(value, 0f)

    private fun toVelocity(value: Float): Velocity =
        if (orientation == Orientation.Vertical) Velocity(0f, value) else Velocity(value, 0f)
}

@Composable
fun rememberElasticOverscrollState(
    orientation: Orientation = Orientation.Vertical,
    enabled: Boolean = true,
    maxStretch: Dp = if (orientation == Orientation.Vertical) {
        ElasticOverscrollDefaults.VerticalMaxStretch
    } else {
        ElasticOverscrollDefaults.HorizontalMaxStretch
    }
): ElasticOverscrollState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val reducedMotion = rememberReducedMotion()
    val requestedMaxStretchPx = with(density) { maxStretch.toPx() }
    val minFloorPx = with(density) { ElasticOverscrollDefaults.MinStretchFloor.toPx() }
    val minImpactVelocityPxPerSec = with(density) { ElasticOverscrollDefaults.MinFlingImpactVelocity.toPx() }

    val state = remember(orientation, scope) {
        ElasticOverscrollState(
            orientation = orientation,
            coroutineScope = scope,
            initialEnabled = enabled,
            initialReducedMotion = reducedMotion,
            initialRequestedMaxStretchPx = requestedMaxStretchPx,
            initialMinFloorPx = minFloorPx,
            initialMinImpactVelocityPxPerSec = minImpactVelocityPxPerSec
        )
    }

    SideEffect {
        state.requestedMaxStretchPx = requestedMaxStretchPx
        state.minFloorPx = minFloorPx
        state.minImpactVelocityPxPerSec = minImpactVelocityPxPerSec
        state.reducedMotion = reducedMotion
        state.enabled = enabled
    }

    return state
}

/**
 * Adds a physical rubber-band overscroll (drag resistance, momentum fling overshoot, critically
 * damped spring-back, and mid-air touch catch/unwind) around a scrollable Compose container.
 *
 * Placement rule:
 * - For `LazyColumn` / `LazyRow`, pass inside its `modifier` parameter (it wraps the internal
 *   scrollable as a nested-scroll parent).
 * - For `Modifier.verticalScroll` / `Modifier.horizontalScroll`, apply `.elasticOverscroll(...)`
 *   **before** `.verticalScroll(...)` / `.horizontalScroll(...)`.
 */
@Composable
fun Modifier.elasticOverscroll(
    orientation: Orientation = Orientation.Vertical,
    enabled: Boolean = true,
    maxStretch: Dp = if (orientation == Orientation.Vertical) {
        ElasticOverscrollDefaults.VerticalMaxStretch
    } else {
        ElasticOverscrollDefaults.HorizontalMaxStretch
    },
    state: ElasticOverscrollState = rememberElasticOverscrollState(
        orientation = orientation,
        enabled = enabled,
        maxStretch = maxStretch
    )
): Modifier = this
    .clipToBounds()
    .onSizeChanged { size ->
        state.updateContainerSizePx(
            if (orientation == Orientation.Vertical) size.height.toFloat() else size.width.toFloat()
        )
    }
    .pointerInput(state) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            state.onPointerDown()
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.changes.none { it.pressed }) {
                    state.onAllPointersUp()
                    break
                }
            }
        }
    }
    .nestedScroll(state.nestedScrollConnection)
    .graphicsLayer {
        val offset = state.offsetPx
        if (orientation == Orientation.Vertical) {
            translationY = offset
        } else {
            translationX = offset
        }
    }
