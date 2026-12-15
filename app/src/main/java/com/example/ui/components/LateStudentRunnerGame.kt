package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.game.MorningRushConfig
import com.example.game.MorningRushEngine
import com.example.game.MorningRushGameState
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion

private fun formatMeters(value: Int): String = value.coerceAtLeast(0).toString().padStart(4, '0')

private const val LANDING_SETTLE_DURATION_SEC = 0.11f
private const val COLLISION_FLASH_DURATION_SEC = 0.22f

/**
 * Playable native Jetpack Compose Canvas host for Morning Rush — Late Student Runner
 * on the About screen, driven by the validated [MorningRushEngine].
 *
 * Phase 2 visual architecture:
 * - Delegates all 2D illustration & Canvas rendering to [MorningRushRenderer] and [MorningRushPalette].
 * - Preserves 100% of Phase 1 gameplay simulation, collision bounds, lifecycle pause, and DataStore persistence.
 * - High-frequency frame ticks invalidate only the Canvas draw phase via [renderTick] (zero per-frame
 *   composable tree recomposition).
 * - Respects Android system reduced-motion settings cleanly across animations and button micro-interactions.
 */
@Composable
fun LateStudentRunnerGame(
    persistedHighScore: Int = 0,
    onHighScoreUpdated: (Int) -> Unit = {},
    engine: MorningRushEngine? = null,
    reducedMotionOverride: Boolean? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val tactile = LocalTactileFeedback.current
    val systemReducedMotion = rememberReducedMotion()
    val reducedMotion = reducedMotionOverride ?: systemReducedMotion
    val latestOnHighScoreUpdated by rememberUpdatedState(onHighScoreUpdated)

    val activeEngine = remember(engine) {
        engine ?: MorningRushEngine(
            config = MorningRushConfig(),
            initialHighScoreMeters = persistedHighScore,
            onHighScoreUpdated = { latestOnHighScoreUpdated(it) }
        )
    }

    var hudState by remember(activeEngine) { mutableStateOf(activeEngine.hudSnapshot()) }
    // Track baseline high score at start of run to highlight a newly broken personal best subtly
    var runBaselineHighScore by remember(activeEngine) { mutableIntStateOf(activeEngine.highScoreMeters) }
    // Observed exclusively inside Canvas draw lambda to avoid recomposing surrounding UI every frame
    var renderTick by remember(activeEngine) { mutableLongStateOf(0L) }

    // Visual-only animation timers (never affect simulation physics or collision rules)
    var wasAirborne by remember(activeEngine) { mutableStateOf(false) }
    var landingSettleElapsedSec by remember(activeEngine) { mutableFloatStateOf(LANDING_SETTLE_DURATION_SEC) }
    var collisionFlashAlpha by remember(activeEngine) { mutableFloatStateOf(0f) }

    fun syncHudAndInvalidateCanvas() {
        val prevState = hudState.gameState
        val nextHud = activeEngine.hudSnapshot()
        if (nextHud.gameState == MorningRushGameState.GAME_OVER && prevState != MorningRushGameState.GAME_OVER) {
            collisionFlashAlpha = if (reducedMotion) 0f else 1f
            tactile?.performHaptic(view, HapticType.REJECT)
        }
        if (nextHud != hudState) {
            hudState = nextHud
        }
        renderTick += 1L
    }

    fun startOrRestartRun(isRestart: Boolean) {
        runBaselineHighScore = activeEngine.highScoreMeters
        wasAirborne = false
        landingSettleElapsedSec = LANDING_SETTLE_DURATION_SEC
        collisionFlashAlpha = 0f
        if (isRestart) {
            activeEngine.restart()
        } else {
            activeEngine.startNewRun()
        }
        syncHudAndInvalidateCanvas()
    }

    // Keep persisted high score synchronized once DataStore emits on startup
    LaunchedEffect(persistedHighScore, activeEngine) {
        activeEngine.syncPersistedHighScore(persistedHighScore)
        val nextHud = activeEngine.hudSnapshot()
        if (hudState.gameState == MorningRushGameState.READY) {
            runBaselineHighScore = nextHud.highScoreMeters
        }
        if (nextHud != hudState) {
            hudState = nextHud
        }
    }

    // Safely suspend gameplay when app enters background or composable leaves composition
    DisposableEffect(lifecycleOwner, activeEngine) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                if (activeEngine.pause()) {
                    syncHudAndInvalidateCanvas()
                } else {
                    activeEngine.flushHighScore()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            activeEngine.pause()
            activeEngine.flushHighScore()
        }
    }

    // Single session-guarded animation loop active strictly while RUNNING
    LaunchedEffect(activeEngine, hudState.gameState, hudState.sessionId) {
        if (hudState.gameState != MorningRushGameState.RUNNING) return@LaunchedEffect
        val boundSessionId = hudState.sessionId
        var lastFrameNanos = 0L

        while (
            activeEngine.gameState == MorningRushGameState.RUNNING &&
            activeEngine.sessionId == boundSessionId
        ) {
            withFrameNanos { nowNanos ->
                if (activeEngine.sessionId != boundSessionId ||
                    activeEngine.gameState != MorningRushGameState.RUNNING
                ) {
                    return@withFrameNanos
                }

                if (lastFrameNanos == 0L) {
                    // First frame after start or resume anchors the clock with zero delta
                    lastFrameNanos = nowNanos
                    return@withFrameNanos
                }

                val dtSeconds = (nowNanos - lastFrameNanos) / 1_000_000_000f
                lastFrameNanos = nowNanos

                val prevAirborne = !activeEngine.player.onGround
                if (activeEngine.step(dtSeconds, expectedSessionId = boundSessionId)) {
                    val clampedDt = dtSeconds.coerceIn(0f, activeEngine.config.maxFrameDeltaSeconds)
                    // Pure visual landing settle impulse when transitioning airborne -> grounded
                    val nowGrounded = activeEngine.player.onGround
                    if (prevAirborne && nowGrounded && !reducedMotion) {
                        landingSettleElapsedSec = 0f
                    } else if (landingSettleElapsedSec < LANDING_SETTLE_DURATION_SEC) {
                        landingSettleElapsedSec = (landingSettleElapsedSec + clampedDt)
                            .coerceAtMost(LANDING_SETTLE_DURATION_SEC)
                    }
                    wasAirborne = !nowGrounded

                    val nextHud = activeEngine.hudSnapshot()
                    if (nextHud.gameState == MorningRushGameState.GAME_OVER &&
                        hudState.gameState != MorningRushGameState.GAME_OVER
                    ) {
                        collisionFlashAlpha = if (reducedMotion) 0f else 1f
                        tactile?.performHaptic(view, HapticType.REJECT)
                    }
                    renderTick += 1L
                    if (nextHud != hudState) {
                        hudState = nextHud
                    }
                }
            }
        }
    }

    // Short visual-only decay for the restrained collision ring after GAME_OVER (disabled in reduced motion)
    LaunchedEffect(hudState.gameState, reducedMotion) {
        if (hudState.gameState != MorningRushGameState.GAME_OVER || reducedMotion) {
            collisionFlashAlpha = 0f
            return@LaunchedEffect
        }
        var lastNanos = 0L
        while (collisionFlashAlpha > 0f) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                collisionFlashAlpha = (collisionFlashAlpha - dt / COLLISION_FLASH_DURATION_SEC).coerceAtLeast(0f)
                renderTick += 1L
            }
        }
    }

    val config = activeEngine.config
    val palette = remember(colors) { MorningRushPalette.fromCalqColors(colors) }

    val bellPaint = remember(palette.outlineMuted) {
        createMorningRushPaint(
            colorArgb = palette.outlineMuted.toArgb(),
            textSizePx = 9.0f,
            bold = true
        )
    }
    val statusPaint = remember(palette.statusBadgeText) {
        createMorningRushPaint(
            colorArgb = palette.statusBadgeText.toArgb(),
            textSizePx = 8.6f,
            bold = true
        )
    }

    val isNewRecordActive = hudState.distanceMeters > 0 && hudState.highScoreMeters > runBaselineHighScore
    val highScoreBorderColor by animateColorAsState(
        targetValue = if (isNewRecordActive) colors.accent else colors.outlineVariant,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.microDurationMs),
        label = "runnerHighScoreBorder"
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .testTag("late_student_runner_section"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        // Header + Refined HI & Distance HUD Badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalqSpacing.pageMargin),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = "MORNING RUSH",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
                Text(
                    text = "Late Student Runner",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // High Score Badge — restrained flat secondary badge so current distance stays visually primary
                Surface(
                    shape = CalqShapes.sm,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, highScoreBorderColor)
                ) {
                    Text(
                        text = "HI ${formatMeters(hudState.highScoreMeters)}",
                        style = CalqMonoTypography.monoSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isNewRecordActive) colors.primary else colors.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("runner_high_score_text")
                    )
                }

                // Current Distance Badge — crisp high-contrast tabular counter
                Surface(
                    shape = CalqShapes.sm,
                    color = colors.inverseSurface
                ) {
                    Text(
                        text = "${formatMeters(hudState.distanceMeters)}m",
                        style = CalqMonoTypography.monoSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.inverseOnSurface,
                        modifier = Modifier
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                            .testTag("runner_distance_text")
                    )
                }
            }
        }

        // Playable 390:216 Aspect-Ratio Native Compose Canvas (strictly clipped to frame bounds)
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 2.dp, color = colors.gridBorder)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(config.worldWidth / config.worldHeight)
                    .clipToBounds()
                    .background(palette.stageBackground)
                    .pointerInput(activeEngine) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            when (activeEngine.gameState) {
                                MorningRushGameState.READY -> startOrRestartRun(isRestart = false)
                                MorningRushGameState.PAUSED -> {
                                    activeEngine.resume()
                                    syncHudAndInvalidateCanvas()
                                }
                                MorningRushGameState.GAME_OVER -> startOrRestartRun(isRestart = true)
                                MorningRushGameState.RUNNING -> {
                                    if (activeEngine.onJumpPress()) {
                                        tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                        renderTick += 1L
                                    }
                                }
                            }
                            waitForUpOrCancellation()
                            activeEngine.onJumpRelease()
                        }
                    }
                    .semantics {
                        contentDescription = when (hudState.gameState) {
                            MorningRushGameState.READY -> "Morning Rush game canvas, ready to sprint"
                            MorningRushGameState.RUNNING -> "Morning Rush game canvas, running, tap to jump"
                            MorningRushGameState.PAUSED -> "Morning Rush game canvas, paused, tap to resume"
                            MorningRushGameState.GAME_OVER -> "Morning Rush game canvas, run ended, tap to retry"
                        }
                    }
                    .testTag("runner_canvas")
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    // Subscribe draw phase exclusively to frame ticks
                    @Suppress("UNUSED_VARIABLE")
                    val currentTick = renderTick

                    val settleProgress = if (landingSettleElapsedSec < LANDING_SETTLE_DURATION_SEC) {
                        (landingSettleElapsedSec / LANDING_SETTLE_DURATION_SEC).coerceIn(0f, 1f)
                    } else {
                        0f
                    }

                    val visualFrame = MorningRushVisualFrame.compute(
                        gameState = activeEngine.gameState,
                        player = activeEngine.player,
                        distanceMetersFloat = activeEngine.distanceMetersFloat,
                        config = config,
                        landingSettleProgress = settleProgress,
                        collisionFlashAlpha = collisionFlashAlpha,
                        reducedMotion = reducedMotion
                    )

                    drawMorningRushScene(
                        config = config,
                        gameState = activeEngine.gameState,
                        playerY = activeEngine.player.y,
                        obstacles = activeEngine.obstacles,
                        visual = visualFrame,
                        palette = palette,
                        bellPaint = bellPaint,
                        statusPaint = statusPaint
                    )
                }
            }
            HorizontalDivider(thickness = 2.dp, color = colors.gridBorder)
        }

        // Single Primary Control Row (Sprint / Jump / Resume / Retry) with smooth state transition
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalqSpacing.pageMargin)
        ) {
            AnimatedContent(
                targetState = hudState.gameState,
                transitionSpec = {
                    if (reducedMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        fadeIn(tween(CalqMotion.microDurationMs)) togetherWith
                            fadeOut(tween(CalqMotion.pressDurationMs))
                    }
                },
                label = "runnerActionButtonState"
            ) { targetState ->
                when (targetState) {
                    MorningRushGameState.READY -> {
                        MorningRushActionButton(
                            text = "Sprint",
                            icon = Icons.Default.PlayArrow,
                            reducedMotion = reducedMotion,
                            testTag = "runner_start_button",
                            onClick = { startOrRestartRun(isRestart = false) }
                        )
                    }
                    MorningRushGameState.PAUSED -> {
                        MorningRushActionButton(
                            text = "Resume",
                            icon = Icons.Default.PlayArrow,
                            reducedMotion = reducedMotion,
                            testTag = "runner_resume_button",
                            onClick = {
                                activeEngine.resume()
                                syncHudAndInvalidateCanvas()
                            }
                        )
                    }
                    MorningRushGameState.GAME_OVER -> {
                        MorningRushActionButton(
                            text = "Retry",
                            icon = Icons.Default.Replay,
                            reducedMotion = reducedMotion,
                            testTag = "runner_start_button",
                            onClick = { startOrRestartRun(isRestart = true) }
                        )
                    }
                    MorningRushGameState.RUNNING -> {
                        MorningRushActionButton(
                            text = "Jump",
                            icon = Icons.Default.ArrowUpward,
                            reducedMotion = reducedMotion,
                            testTag = "runner_jump_button",
                            onClick = {
                                if (activeEngine.triggerDiscreteJump()) {
                                    tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                    renderTick += 1L
                                }
                            }
                        )
                    }
                }
            }
        }
    }
    }
}

/**
 * CALQ-styled primary action button for Morning Rush with restrained 90ms press micro-interaction
 * (disabled under reduced motion) that never delays tap responsiveness.
 */
@Composable
private fun MorningRushActionButton(
    text: String,
    icon: ImageVector,
    reducedMotion: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.985f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.pressDurationMs),
        label = "runnerButtonPressScale"
    )

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CalqShapes.default,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceContainerHigh,
            disabledContentColor = colors.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
