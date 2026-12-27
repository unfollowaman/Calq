package com.example.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import com.example.data.preferences.AccentColorPreset
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.hypot

/**
 * Coordinates an even radial theme wipe originating from the Theme toggle control.
 */
@Stable
class ThemeWipeController {
    internal var pendingOrigin: Offset? by mutableStateOf(null)
    internal var requestToken: Long by mutableLongStateOf(0L)

    fun prepareWipeFrom(originInRoot: Offset) {
        pendingOrigin = originInRoot
        requestToken += 1L
    }

    internal fun consumeOrigin(fallbackCenter: Offset): Offset? {
        val origin = pendingOrigin ?: return null
        pendingOrigin = null
        return if (origin.x.isFinite() && origin.y.isFinite()) origin else fallbackCenter
    }

    internal fun clearPending() {
        pendingOrigin = null
    }
}

val LocalThemeWipeController = compositionLocalOf<ThemeWipeController?> { null }

// Smooth, steady glide curve so the circular reveal travels evenly from the toggle across all corners.
private val ThemeWipeEasing: Easing = CubicBezierEasing(0.28f, 0.04f, 0.24f, 1.0f)

private class WipeCaptureRequest(
    val layer: GraphicsLayer,
    val recorded: CompletableDeferred<Boolean> = CompletableDeferred()
)

internal fun computeMaxWipeRadius(
    origin: Offset,
    width: Float,
    height: Float
): Float {
    if (width <= 0f || height <= 0f) return 0f
    val dx = maxOf(origin.x, width - origin.x)
    val dy = maxOf(origin.y, height - origin.y)
    return hypot(dx, dy)
}

/**
 * Wraps the root app theme and performs a radial circular wipe when switching between light and dark themes
 * via the Theme selector, expanding evenly from the toggle's coordinates across the full screen.
 *
 * Uses event-driven offscreen capture: no GraphicsLayer is allocated or recorded during normal idle
 * rendering; a temporary GraphicsLayer is created for a single frame only when a wipe starts and is
 * released immediately once the snapshot bitmap is extracted.
 */
@Composable
fun ThemeWipeHost(
    targetDarkTheme: Boolean,
    accentPreset: AccentColorPreset,
    controller: ThemeWipeController = remember { ThemeWipeController() },
    modifier: Modifier = Modifier,
    content: @Composable (displayedDarkTheme: Boolean) -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val graphicsContext = LocalGraphicsContext.current

    var activeDarkTheme by remember { mutableStateOf(targetDarkTheme) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var pendingCapture by remember { mutableStateOf<WipeCaptureRequest?>(null) }

    var isWiping by remember { mutableStateOf(false) }
    var wipeOrigin by remember { mutableStateOf(Offset.Zero) }
    var wipeSnapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    var wipeFallbackColor by remember { mutableStateOf(Color.Transparent) }
    val wipeProgress = remember { Animatable(0f) }
    val holePath = remember { Path() }

    // Expire unconsumed pending origins (e.g., user tapped the already-active theme option)
    LaunchedEffect(controller.requestToken) {
        if (controller.requestToken > 0L) {
            delay(450L)
            controller.clearPending()
        }
    }

    LaunchedEffect(targetDarkTheme) {
        if (targetDarkTheme == activeDarkTheme) return@LaunchedEffect

        val fallbackCenter = Offset(containerSize.width * 0.5f, containerSize.height * 0.5f)
        val requestedOrigin = controller.consumeOrigin(fallbackCenter)

        if (requestedOrigin == null || reducedMotion || containerSize.width <= 0 || containerSize.height <= 0 || isWiping) {
            pendingCapture = null
            isWiping = false
            wipeSnapshot = null
            wipeProgress.snapTo(0f)
            activeDarkTheme = targetDarkTheme
            return@LaunchedEffect
        }

        // Capture a single frame of the previous theme on demand, then immediately release the GraphicsLayer.
        val captureLayer = graphicsContext.createGraphicsLayer()
        val request = WipeCaptureRequest(layer = captureLayer)
        val snapshot = try {
            pendingCapture = request
            val didRecord = withTimeoutOrNull(48L) {
                request.recorded.await()
            } ?: false
            if (didRecord) {
                withTimeoutOrNull(64L) {
                    captureLayer.toImageBitmap()
                }
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        } finally {
            if (pendingCapture === request) {
                pendingCapture = null
            }
            graphicsContext.releaseGraphicsLayer(captureLayer)
        }

        val oldBg = buildCalqPalette(darkTheme = activeDarkTheme, accentPreset = accentPreset).background

        wipeOrigin = requestedOrigin
        wipeSnapshot = snapshot
        wipeFallbackColor = oldBg
        wipeProgress.snapTo(0f)
        isWiping = true
        activeDarkTheme = targetDarkTheme

        try {
            wipeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = CalqMotion.themeWipeDurationMs,
                    easing = ThemeWipeEasing
                )
            )
        } finally {
            isWiping = false
            wipeSnapshot = null
            wipeProgress.snapTo(0f)
        }
    }

    CompositionLocalProvider(
        LocalThemeWipeController provides controller,
        LocalReducedMotion provides reducedMotion
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onSizeChanged { containerSize = it }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val capture = pendingCapture
                        if (capture != null && !capture.recorded.isCompleted) {
                            val recordedOk = try {
                                capture.layer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(capture.layer)
                                true
                            } catch (_: Throwable) {
                                drawContent()
                                false
                            }
                            capture.recorded.complete(recordedOk)
                        } else {
                            drawContent()
                        }
                    }
            ) {
                content(activeDarkTheme)
            }

            if (isWiping && containerSize.width > 0 && containerSize.height > 0) {
                val progress = wipeProgress.value.coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("theme_wipe_overlay")
                ) {
                    val maxRadius = computeMaxWipeRadius(wipeOrigin, size.width, size.height)
                    val currentRadius = (maxRadius * progress).coerceAtLeast(0f)
                    holePath.reset()
                    holePath.addOval(
                        Rect(
                            center = wipeOrigin,
                            radius = currentRadius
                        )
                    )

                    clipPath(path = holePath, clipOp = ClipOp.Difference) {
                        val snapshot = wipeSnapshot
                        if (snapshot != null) {
                            drawImage(
                                image = snapshot,
                                dstSize = containerSize
                            )
                        } else {
                            drawRect(color = wipeFallbackColor)
                        }
                    }
                }
            }
        }
    }
}
