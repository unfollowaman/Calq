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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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

private const val LANDING_SETTLE_DURATION_SEC = 0.14f
private const val COLLISION_FLASH_DURATION_SEC = 0.22f
private const val GAME_OVER_RECOIL_DURATION_SEC = 0.30f

/**
 * Playable native Jetpack Compose Canvas host for Morning Rush — Late Student Runner
 * on the About screen, driven by the validated [MorningRushEngine].
 *
 * Features:
 * - Variable jump height (short tap vs held jump), coyote time, and pre-landing jump buffering.
 * - Slide / duck button and canvas swipe-down gesture (plus fast-fall while airborne).
 * - Dotted paper parallax sky, dynamic ground contact shadows, collectibles, close calls, and 100m milestones.
 * - High-frequency frame ticks invalidate only the Canvas draw phase via [renderTick] (zero per-frame
 *   composable tree recomposition) and respect Android system reduced-motion settings.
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
    val density = LocalDensity.current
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
    var runBaselineHighScore by remember(activeEngine) { mutableIntStateOf(activeEngine.highScoreMeters) }
    var renderTick by remember(activeEngine) { mutableLongStateOf(0L) }

    // Visual-only animation timers (never alter simulation physics or collision rules)
    var landingSettleElapsedSec by remember(activeEngine) { mutableFloatStateOf(LANDING_SETTLE_DURATION_SEC) }
    var collisionFlashAlpha by remember(activeEngine) { mutableFloatStateOf(0f) }
    var gameOverElapsedSec by remember(activeEngine) { mutableFloatStateOf(0f) }
    var accessibleSlideTimerSec by remember(activeEngine) { mutableFloatStateOf(0f) }

    fun syncHudAndInvalidateCanvas() {
        val prevState = hudState.gameState
        val prevNotes = hudState.notesCollected
        val prevMilestone = hudState.activeMilestoneMeters
        val nextHud = activeEngine.hudSnapshot()

        if (nextHud.gameState == MorningRushGameState.GAME_OVER && prevState != MorningRushGameState.GAME_OVER) {
            collisionFlashAlpha = if (reducedMotion) 0f else 1f
            gameOverElapsedSec = 0f
            accessibleSlideTimerSec = 0f
            tactile?.performHaptic(view, HapticType.REJECT)
        } else {
            if (nextHud.notesCollected > prevNotes) {
                tactile?.performHaptic(view, HapticType.CONFIRM)
            }
            if (nextHud.activeMilestoneMeters > prevMilestone && nextHud.activeMilestoneMeters > 0) {
                tactile?.performHaptic(view, HapticType.TOGGLE)
            }
        }

        if (nextHud != hudState) {
            hudState = nextHud
        }
        renderTick += 1L
    }

    fun startOrRestartRun(isRestart: Boolean) {
        runBaselineHighScore = activeEngine.highScoreMeters
        landingSettleElapsedSec = LANDING_SETTLE_DURATION_SEC
        collisionFlashAlpha = 0f
        gameOverElapsedSec = 0f
        accessibleSlideTimerSec = 0f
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
                accessibleSlideTimerSec = 0f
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
                    lastFrameNanos = nowNanos
                    return@withFrameNanos
                }

                val dtSeconds = (nowNanos - lastFrameNanos) / 1_000_000_000f
                lastFrameNanos = nowNanos

                val prevAirborne = !activeEngine.player.onGround
                if (activeEngine.step(dtSeconds, expectedSessionId = boundSessionId)) {
                    val clampedDt = dtSeconds.coerceIn(0f, activeEngine.config.maxFrameDeltaSeconds)

                    if (accessibleSlideTimerSec > 0f) {
                        accessibleSlideTimerSec = (accessibleSlideTimerSec - clampedDt).coerceAtLeast(0f)
                        if (accessibleSlideTimerSec == 0f) {
                            activeEngine.onDuckRelease()
                        }
                    }

                    val nowGrounded = activeEngine.player.onGround
                    if (prevAirborne && nowGrounded && !reducedMotion) {
                        landingSettleElapsedSec = 0f
                    } else if (landingSettleElapsedSec < LANDING_SETTLE_DURATION_SEC) {
                        landingSettleElapsedSec = (landingSettleElapsedSec + clampedDt)
                            .coerceAtMost(LANDING_SETTLE_DURATION_SEC)
                    }

                    syncHudAndInvalidateCanvas()
                }
            }
        }
    }

    // Short visual-only decay for collision ring and crash recoil after GAME_OVER (disabled in reduced motion)
    LaunchedEffect(hudState.gameState, reducedMotion) {
        if (hudState.gameState != MorningRushGameState.GAME_OVER || reducedMotion) {
            collisionFlashAlpha = 0f
            gameOverElapsedSec = 0f
            return@LaunchedEffect
        }
        var lastNanos = 0L
        while (collisionFlashAlpha > 0f || gameOverElapsedSec < GAME_OVER_RECOIL_DURATION_SEC) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                collisionFlashAlpha = (collisionFlashAlpha - dt / COLLISION_FLASH_DURATION_SEC).coerceAtLeast(0f)
                gameOverElapsedSec = (gameOverElapsedSec + dt).coerceAtMost(GAME_OVER_RECOIL_DURATION_SEC)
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
    val stampPaint = remember(palette.accent) {
        createMorningRushPaint(
            colorArgb = palette.accent.toArgb(),
            textSizePx = 8.8f,
            bold = true
        )
    }

    val isNewRecordActive = hudState.distanceMeters > 0 && hudState.highScoreMeters > runBaselineHighScore
    val highScoreBorderColor by animateColorAsState(
        targetValue = if (isNewRecordActive) colors.accent else colors.outlineVariant,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.microDurationMs),
        label = "runnerHighScoreBorder"
    )
    val swipeDownThresholdPx = remember(density) { with(density) { 24.dp.toPx() } }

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
            // Header + Refined HI, Notes & Distance HUD Badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CalqSpacing.pageMargin),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MORNING RUSH",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary
                        )
                        if (hudState.notesCollected > 0) {
                            Surface(
                                shape = CalqShapes.sm,
                                color = colors.primaryContainer,
                                modifier = Modifier.testTag("runner_notes_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Description,
                                        contentDescription = "Notes collected",
                                        tint = colors.primary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "+${hudState.notesCollected}",
                                        style = CalqMonoTypography.monoSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = colors.primary
                                    )
                                }
                            }
                        }
                    }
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
                HorizontalDivider(thickness = 2.dp, color = colors.onSurface)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(config.worldWidth / config.worldHeight)
                        .clipToBounds()
                        .background(palette.stageBackground)
                        .pointerInput(activeEngine, swipeDownThresholdPx) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                when (activeEngine.gameState) {
                                    MorningRushGameState.READY -> {
                                        startOrRestartRun(isRestart = false)
                                        waitForUpOrCancellation()
                                    }
                                    MorningRushGameState.PAUSED -> {
                                        activeEngine.resume()
                                        syncHudAndInvalidateCanvas()
                                        waitForUpOrCancellation()
                                    }
                                    MorningRushGameState.GAME_OVER -> {
                                        startOrRestartRun(isRestart = true)
                                        waitForUpOrCancellation()
                                    }
                                    MorningRushGameState.RUNNING -> {
                                        val downY = down.position.y
                                        var switchedToSlide = false
                                        accessibleSlideTimerSec = 0f

                                        if (activeEngine.onJumpPress()) {
                                            tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                            renderTick += 1L
                                        }

                                        while (true) {
                                            val event = awaitPointerEvent(PointerEventPass.Main)
                                            val activeChange = event.changes.firstOrNull { it.id == down.id }
                                                ?: event.changes.firstOrNull()
                                            if (activeChange == null || !activeChange.pressed) {
                                                break
                                            }
                                            if (!switchedToSlide && activeChange.position.y - downY >= swipeDownThresholdPx) {
                                                switchedToSlide = true
                                                activeEngine.onJumpRelease(applyVariableCut = false)
                                                if (activeEngine.onDuckPress()) {
                                                    tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                                }
                                                syncHudAndInvalidateCanvas()
                                            }
                                        }

                                        activeEngine.onJumpRelease(applyVariableCut = !switchedToSlide)
                                        if (switchedToSlide) {
                                            activeEngine.onDuckRelease()
                                            syncHudAndInvalidateCanvas()
                                        }
                                    }
                                }
                            }
                        }
                        .semantics {
                            contentDescription = when (hudState.gameState) {
                                MorningRushGameState.READY -> "Morning Rush game canvas, ready to sprint"
                                MorningRushGameState.RUNNING -> "Morning Rush game canvas, tap to jump or swipe down to slide"
                                MorningRushGameState.PAUSED -> "Morning Rush game canvas, paused, tap to resume"
                                MorningRushGameState.GAME_OVER -> "Morning Rush game canvas, run ended, tap to retry"
                            }
                        }
                        .testTag("runner_canvas")
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        if (renderTick < 0L) return@Canvas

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
                            reducedMotion = reducedMotion,
                            landingImpactVelocity = activeEngine.player.lastLandingImpactVelocity,
                            currentSpeed = activeEngine.currentSpeed,
                            gameOverElapsedSec = gameOverElapsedSec,
                            closeCallTimerSec = activeEngine.closeCallTimerSec,
                            notePickupFlashSec = activeEngine.notePickupFlashSec,
                            milestoneMeters = activeEngine.activeMilestoneMeters,
                            milestoneTimerSec = activeEngine.milestoneTimerSec,
                            bus = activeEngine.bus
                        )

                        drawMorningRushScene(
                            config = config,
                            gameState = activeEngine.gameState,
                            playerY = activeEngine.player.y,
                            obstacles = activeEngine.obstacles,
                            notes = activeEngine.notes,
                            visual = visualFrame,
                            palette = palette,
                            bellPaint = bellPaint,
                            statusPaint = statusPaint,
                            stampPaint = stampPaint
                        )
                    }
                }
                HorizontalDivider(thickness = 2.dp, color = colors.onSurface)
            }

            // Control Row: Sprint / Resume / Retry, or split Slide + Jump while RUNNING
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MorningRushSlideHoldButton(
                                    isSliding = hudState.isDucking,
                                    reducedMotion = reducedMotion,
                                    onSlideDown = {
                                        accessibleSlideTimerSec = 0f
                                        if (activeEngine.onDuckPress()) {
                                            tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                            syncHudAndInvalidateCanvas()
                                        }
                                    },
                                    onSlideUp = {
                                        activeEngine.onDuckRelease()
                                        syncHudAndInvalidateCanvas()
                                    },
                                    onAccessibleClickFallback = {
                                        if (activeEngine.onDuckPress()) {
                                            accessibleSlideTimerSec = 0.42f
                                            tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                            syncHudAndInvalidateCanvas()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                MorningRushJumpHoldButton(
                                    reducedMotion = reducedMotion,
                                    onJumpDown = {
                                        accessibleSlideTimerSec = 0f
                                        if (activeEngine.onJumpPress()) {
                                            tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                            renderTick += 1L
                                        }
                                    },
                                    onJumpUp = { applyCut ->
                                        activeEngine.onJumpRelease(applyVariableCut = applyCut)
                                    },
                                    onDiscreteClickFallback = {
                                        accessibleSlideTimerSec = 0f
                                        if (activeEngine.triggerDiscreteJump()) {
                                            tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                            renderTick += 1L
                                        }
                                    },
                                    modifier = Modifier.weight(1.35f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * CALQ-styled primary action button for Sprint / Resume / Retry.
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

/**
 * Jump button supporting both tap/variable-hold height via pointer down/up and discrete accessibility click.
 */
@Composable
private fun MorningRushJumpHoldButton(
    reducedMotion: Boolean,
    onJumpDown: () -> Unit,
    onJumpUp: (applyVariableCut: Boolean) -> Unit,
    onDiscreteClickFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var handledByPointer by remember { mutableStateOf(false) }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.985f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.pressDurationMs),
        label = "runnerJumpPressScale"
    )

    Button(
        onClick = {
            if (handledByPointer) {
                handledByPointer = false
            } else {
                onDiscreteClickFallback()
            }
        },
        interactionSource = interactionSource,
        shape = CalqShapes.default,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    handledByPointer = true
                    val downTimeNanos = System.nanoTime()
                    onJumpDown()
                    waitForUpOrCancellation()
                    val heldMs = (System.nanoTime() - downTimeNanos) / 1_000_000L
                    onJumpUp(heldMs >= 16L)
                }
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("runner_jump_button")
    ) {
        Icon(
            imageVector = Icons.Default.ArrowUpward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Jump",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

/**
 * Slide / fast-fall hold button with TalkBack/accessibility click fallback.
 */
@Composable
private fun MorningRushSlideHoldButton(
    isSliding: Boolean,
    reducedMotion: Boolean,
    onSlideDown: () -> Unit,
    onSlideUp: () -> Unit,
    onAccessibleClickFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var handledByPointer by remember { mutableStateOf(false) }

    val pressScale by animateFloatAsState(
        targetValue = if ((isPressed || isSliding) && !reducedMotion) 0.985f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.pressDurationMs),
        label = "runnerSlidePressScale"
    )

    OutlinedButton(
        onClick = {
            if (handledByPointer) {
                handledByPointer = false
            } else {
                onAccessibleClickFallback()
            }
        },
        interactionSource = interactionSource,
        shape = CalqShapes.default,
        border = BorderStroke(
            width = if (isSliding) 1.5.dp else CalqSpacing.divider,
            color = if (isSliding) colors.primary else colors.outline
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSliding) colors.primaryContainer else colors.surfaceContainerLow,
            contentColor = if (isSliding) colors.primary else colors.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    handledByPointer = true
                    onSlideDown()
                    waitForUpOrCancellation()
                    onSlideUp()
                }
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("runner_duck_button")
    ) {
        Icon(
            imageVector = Icons.Default.ArrowDownward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Slide",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
