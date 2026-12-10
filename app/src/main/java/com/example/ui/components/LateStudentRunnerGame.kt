package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val VIRTUAL_W = 390f
private const val VIRTUAL_H = 216f
private const val GROUND_Y = 172f
private const val PLAYER_X = 54f

private enum class RunnerObstacleType { BUMP, BACKPACK, DUSTER, BRANCH }

private data class RunnerObstacle(
    val type: RunnerObstacleType,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float
)

private fun initialShowcaseObstacles(): List<RunnerObstacle> = listOf(
    RunnerObstacle(RunnerObstacleType.BUMP, 118f, GROUND_Y, 34f, 14f),
    RunnerObstacle(RunnerObstacleType.BACKPACK, 174f, GROUND_Y, 24f, 28f),
    RunnerObstacle(RunnerObstacleType.DUSTER, 222f, GROUND_Y - 38f, 28f, 13f),
    RunnerObstacle(RunnerObstacleType.BRANCH, 256f, GROUND_Y - 36f, 38f, 18f)
)

private fun spawnObstacle(): RunnerObstacle {
    val type = RunnerObstacleType.entries[Random.nextInt(RunnerObstacleType.entries.size)]
    val x = VIRTUAL_W + 24f
    return when (type) {
        RunnerObstacleType.BACKPACK -> RunnerObstacle(type, x, GROUND_Y, 24f, 28f)
        RunnerObstacleType.BUMP -> RunnerObstacle(type, x, GROUND_Y, 34f, 14f)
        RunnerObstacleType.DUSTER -> RunnerObstacle(type, x, GROUND_Y - 38f, 28f, 13f)
        RunnerObstacleType.BRANCH -> RunnerObstacle(type, x, GROUND_Y - 36f, 44f, 18f)
    }
}

private fun formatMeters(value: Float): String = value.toInt().coerceAtLeast(0).toString().padStart(4, '0')

/**
 * Playable native Jetpack Compose Canvas implementation of the Stitch "Late Student Runner"
 * mini-game on the About screen.
 */
@Composable
fun LateStudentRunnerGame(
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current

    var running by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var frameCount by remember { mutableIntStateOf(0) }
    var distance by remember { mutableFloatStateOf(0f) }
    var bestDistance by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(4.0f) }

    var playerY by remember { mutableFloatStateOf(GROUND_Y) }
    var playerVy by remember { mutableFloatStateOf(0f) }
    var onGround by remember { mutableStateOf(true) }
    var ducking by remember { mutableStateOf(false) }
    var obstacles by remember { mutableStateOf(initialShowcaseObstacles()) }

    fun startGame() {
        running = true
        gameOver = false
        frameCount = 0
        distance = 0f
        speed = 4.0f
        playerY = GROUND_Y
        playerVy = 0f
        onGround = true
        ducking = false
        obstacles = listOf(spawnObstacle())
    }

    fun triggerJump() {
        if (!running) {
            startGame()
        }
        if (onGround) {
            playerVy = -8.8f
            onGround = false
            ducking = false
        }
    }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var lastNanos = 0L
        while (running) {
            withFrameNanos { nowNanos ->
                val dtSteps = if (lastNanos == 0L) {
                    1f
                } else {
                    (((nowNanos - lastNanos) / 1_000_000f) / 16.666f).coerceIn(0.4f, 2.2f)
                }
                lastNanos = nowNanos

                frameCount += 1
                distance += speed * 0.12f * dtSteps
                speed = min(6.8f, 4.0f + distance * 0.004f)

                if (!onGround) {
                    playerVy += 0.5f * dtSteps
                    playerY += playerVy * dtSteps
                    if (playerY >= GROUND_Y) {
                        playerY = GROUND_Y
                        playerVy = 0f
                        onGround = true
                    }
                }

                val moved = obstacles
                    .map { it.copy(x = it.x - speed * dtSteps) }
                    .filter { it.x + it.w > -24f }
                    .toMutableList()

                val last = moved.lastOrNull()
                if (last == null || VIRTUAL_W - last.x > 135f + Random.nextFloat() * 90f) {
                    moved.add(spawnObstacle())
                }
                obstacles = moved

                val pH = if (ducking && onGround) 19f else 44f
                val pLeft = PLAYER_X - 6f
                val pTop = playerY - pH
                val pRight = pLeft + 18f
                val pBottom = playerY

                val collided = moved.any { ob ->
                    val oLeft = ob.x + 2f
                    val oTop = ob.y - ob.h + 2f
                    val oRight = oLeft + ob.w - 4f
                    val oBottom = ob.y
                    pLeft < oRight && pRight > oLeft && pTop < oBottom && pBottom > oTop
                }

                if (collided) {
                    running = false
                    gameOver = true
                    ducking = false
                    if (distance > bestDistance) {
                        bestDistance = distance
                    }
                }
            }
        }
    }

    val inkColor = colors.onSurface
    val mutedColor = colors.onSurfaceVariant
    val accentColor = colors.accent
    val surfaceColor = if (colors.isDark) colors.surfaceContainerLowest else colors.surfaceContainerLowest
    val busBodyColor = colors.surfaceContainerLow

    val bellPaint = remember(accentColor) {
        Paint().apply {
            isAntiAlias = true
            color = accentColor.toArgb()
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }
    val zPaint = remember(inkColor) {
        Paint().apply {
            isAntiAlias = true
            color = inkColor.toArgb()
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("late_student_runner_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header + HI & Distance Score Badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalqSpacing.pageMargin),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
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

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = CalqShapes.sm,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder)
                ) {
                    Text(
                        text = "HI ${formatMeters(bestDistance)}",
                        style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = CalqShapes.sm,
                    color = colors.inverseSurface
                ) {
                    Text(
                        text = "${formatMeters(distance)}m",
                        style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Playable 390:216 Aspect-Ratio Native Compose Canvas
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 2.dp, color = colors.gridBorder)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(VIRTUAL_W / VIRTUAL_H)
                    .background(surfaceColor)
                    .pointerInput(running, gameOver) {
                        detectTapGestures(
                            onTap = {
                                if (gameOver) startGame() else triggerJump()
                            }
                        )
                    }
                    .testTag("runner_canvas")
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val sx = size.width / VIRTUAL_W
                    val sy = size.height / VIRTUAL_H
                    scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
                        drawRect(color = surfaceColor, size = Size(VIRTUAL_W, VIRTUAL_H))
                        drawBackdrop(
                            running = running,
                            frame = frameCount,
                            ink = inkColor,
                            accent = accentColor,
                            surface = surfaceColor,
                            busBody = busBodyColor,
                            exhaustColor = colors.outlineVariant,
                            bellPaint = bellPaint
                        )
                        // Ground strip + scrolling dashes
                        drawRect(color = inkColor, topLeft = Offset(0f, GROUND_Y), size = Size(VIRTUAL_W, 3f))
                        val dashOffset = (frameCount * speed) % 24f
                        var gx = -dashOffset
                        while (gx < VIRTUAL_W) {
                            drawRect(color = mutedColor, topLeft = Offset(gx, GROUND_Y + 9f), size = Size(10f, 2f))
                            gx += 24f
                        }

                        obstacles.forEach { ob ->
                            drawObstacle(ob, inkColor, mutedColor, accentColor, surfaceColor)
                        }
                        drawStudent(
                            x = PLAYER_X,
                            y = playerY,
                            duck = ducking && onGround,
                            running = running,
                            frame = frameCount,
                            ink = inkColor,
                            muted = mutedColor,
                            accent = accentColor,
                            surface = surfaceColor,
                            zPaint = zPaint
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 2.dp, color = colors.gridBorder)
        }

        // Touch Controls Row: Sprint/Retry + Jump + Duck (hold or tap)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalqSpacing.pageMargin),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!running) {
                CalqPrimaryButton(
                    text = if (gameOver) "Retry" else "Sprint",
                    icon = if (gameOver) Icons.Default.Replay else Icons.Default.PlayArrow,
                    onClick = { startGame() },
                    testTag = "runner_start_button",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                CalqPrimaryButton(
                    text = "Jump",
                    icon = Icons.Default.ArrowUpward,
                    onClick = { triggerJump() },
                    testTag = "runner_jump_button",
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CalqShapes.default,
                    color = if (ducking) colors.onSurface else colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    ducking = true
                                    tryAwaitRelease()
                                    ducking = false
                                }
                            )
                        }
                        .testTag("runner_duck_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Hold to Duck",
                            tint = if (ducking) colors.surfaceContainerLowest else colors.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hold Duck",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (ducking) colors.surfaceContainerLowest else colors.onSurface
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawBackdrop(
    running: Boolean,
    frame: Int,
    ink: Color,
    accent: Color,
    surface: Color,
    busBody: Color,
    exhaustColor: Color,
    bellPaint: Paint
) {
    val bx = VIRTUAL_W - 86f
    val bw = 74f
    val bh = 30f
    val by = GROUND_Y - 35f

    // Exhaust puffs
    drawCircle(exhaustColor, radius = 2.5f, center = Offset(bx - 7f, by + bh - 3f))
    drawCircle(exhaustColor, radius = 3.5f, center = Offset(bx - 13f, by + bh - 6f))

    // Roof destination sign
    drawRect(ink, topLeft = Offset(bx + 44f, by - 4f), size = Size(15f, 4f))

    // Bus silhouette
    val busPath = Path().apply {
        moveTo(bx + 4f, by)
        lineTo(bx + bw - 9f, by)
        lineTo(bx + bw - 1f, by + 15f)
        lineTo(bx + bw, by + bh)
        lineTo(bx, by + bh)
        lineTo(bx, by + 4f)
        quadraticTo(bx, by, bx + 4f, by)
        close()
    }
    drawPath(busPath, color = busBody)
    drawPath(busPath, color = ink, style = Stroke(width = 1.75f))

    // Accent beltline stripe
    drawRect(accent, topLeft = Offset(bx + 1f, by + 17f), size = Size(bw - 2f, 4f))

    // 3 Passenger windows
    listOf(bx + 5f, bx + 18f, bx + 31f).forEach { wx ->
        drawRect(surface, topLeft = Offset(wx, by + 5f), size = Size(10f, 9f))
        drawRect(ink, topLeft = Offset(wx, by + 5f), size = Size(10f, 9f), style = Stroke(width = 1.25f))
    }

    // Folding door
    drawRect(surface, topLeft = Offset(bx + 44f, by + 5f), size = Size(9f, 24f))
    drawRect(ink, topLeft = Offset(bx + 44f, by + 5f), size = Size(9f, 24f), style = Stroke(width = 1.25f))
    drawLine(ink, Offset(bx + 48.5f, by + 5f), Offset(bx + 48.5f, by + 29f), strokeWidth = 1.25f)

    // Slanted windshield
    val windshield = Path().apply {
        moveTo(bx + 56f, by + 4f)
        lineTo(bx + bw - 10f, by + 4f)
        lineTo(bx + bw - 3f, by + 15f)
        lineTo(bx + 56f, by + 15f)
        close()
    }
    drawPath(windshield, color = surface)
    drawPath(windshield, color = ink, style = Stroke(width = 1.25f))

    // Lights & bumpers
    drawRect(accent, topLeft = Offset(bx + bw - 3f, by + 21f), size = Size(4f, 4f))
    drawRect(ink, topLeft = Offset(bx + bw - 3f, by + 21f), size = Size(4f, 4f), style = Stroke(width = 1.1f))
    drawRect(accent, topLeft = Offset(bx - 1f, by + 20f), size = Size(2.5f, 5f))
    drawRect(ink, topLeft = Offset(bx - 2f, by + bh - 3f), size = Size(4f, 3f))
    drawRect(ink, topLeft = Offset(bx + bw - 2f, by + bh - 3f), size = Size(4f, 3f))

    // Two detailed wheels
    listOf(bx + 16f, bx + 57f).forEach { wx ->
        drawCircle(ink, radius = 6f, center = Offset(wx, GROUND_Y - 5f))
        drawCircle(surface, radius = 2.8f, center = Offset(wx, GROUND_Y - 5f))
        drawCircle(ink, radius = 1.1f, center = Offset(wx, GROUND_Y - 5f))
    }

    // Urgent bell badge
    drawContext.canvas.nativeCanvas.drawText("BELL IN 00:12", 14f, 22f, bellPaint)

    // Speed lines
    val shift = if (running) ((frame * 3) % 14).toFloat() else 0f
    listOf(GROUND_Y - 38f, GROUND_Y - 26f, GROUND_Y - 14f).forEachIndexed { i, ly ->
        drawLine(
            color = ink,
            start = Offset(8f - (shift % 6f), ly),
            end = Offset(24f + i * 4f - (shift % 6f), ly),
            strokeWidth = 1.5f
        )
    }
}

private fun DrawScope.drawStudent(
    x: Float,
    y: Float,
    duck: Boolean,
    running: Boolean,
    frame: Int,
    ink: Color,
    muted: Color,
    accent: Color,
    surface: Color,
    zPaint: Paint
) {
    val swing = if (running) (sin(frame * 0.4) * 6.5).toFloat() else 5.5f

    if (duck) {
        drawLine(ink, Offset(x + 4f, y - 10f), Offset(x - 2f, y - 3f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(ink, Offset(x + 14f, y - 10f), Offset(x + 20f, y - 3f), strokeWidth = 4f, cap = StrokeCap.Round)

        drawRect(surface, Offset(x - 5f, y - 4f), Size(7f, 4f))
        drawRect(ink, Offset(x - 5f, y - 4f), Size(7f, 4f), style = Stroke(width = 1.75f))
        drawRect(surface, Offset(x + 18f, y - 4f), Size(7f, 4f))
        drawRect(ink, Offset(x + 18f, y - 4f), Size(7f, 4f), style = Stroke(width = 1.75f))

        val torso = Path().apply {
            moveTo(x + 1f, y - 18f)
            lineTo(x + 19f, y - 17f)
            lineTo(x + 17f, y - 9f)
            lineTo(x + 1f, y - 9f)
            close()
        }
        drawPath(torso, color = ink)

        drawRect(accent, Offset(x - 10f, y - 21f), Size(13f, 10f))
        drawRect(ink, Offset(x - 10f, y - 21f), Size(13f, 10f), style = Stroke(width = 1.75f))
        drawRect(ink, Offset(x - 7f, y - 17f), Size(7f, 2f))

        drawCircle(surface, radius = 6.5f, center = Offset(x + 24f, y - 14f))
        drawCircle(ink, radius = 6.5f, center = Offset(x + 24f, y - 14f), style = Stroke(width = 1.75f))
        drawArc(
            color = ink,
            startAngle = 175f,
            sweepAngle = 195f,
            useCenter = true,
            topLeft = Offset(x + 17.5f, y - 21.5f),
            size = Size(12.4f, 12.4f)
        )
        drawLine(ink, Offset(x + 24f, y - 14f), Offset(x + 28f, y - 14f), strokeWidth = 1.6f)
        return
    }

    // Scarf
    val scarf = Path().apply {
        moveTo(x + 4f, y - 35f)
        quadraticTo(x - 5f, y - 34f, x - 14f, y - 31f + if (running) (sin(frame * 0.4) * 3.0).toFloat() else 2f)
    }
    drawPath(scarf, color = accent, style = Stroke(width = 2.5f, cap = StrokeCap.Round))

    // Back arm & leg
    drawLine(muted, Offset(x + 2f, y - 33f), Offset(x - 4f - swing * 0.5f, y - 25f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(muted, Offset(x - 4f - swing * 0.5f, y - 25f), Offset(x + 1f - swing * 0.3f, y - 20f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(muted, Offset(x + 1f, y - 18f), Offset(x - 3f - swing * 0.4f, y - 9f), strokeWidth = 4.2f, cap = StrokeCap.Round)
    drawLine(muted, Offset(x - 3f - swing * 0.4f, y - 9f), Offset(x - 9f - swing, y - 3f), strokeWidth = 4.2f, cap = StrokeCap.Round)
    drawRect(surface, Offset(x - 12f - swing, y - 4f), Size(7f, 4f))
    drawRect(ink, Offset(x - 12f - swing, y - 4f), Size(7f, 4f), style = Stroke(width = 1.6f))

    // Front leg & sneaker
    drawLine(ink, Offset(x + 5f, y - 18f), Offset(x + 10f + swing * 0.5f, y - 9f), strokeWidth = 4.4f, cap = StrokeCap.Round)
    drawLine(ink, Offset(x + 10f + swing * 0.5f, y - 9f), Offset(x + 8f + swing, y - 3f), strokeWidth = 4.4f, cap = StrokeCap.Round)
    drawRect(accent, Offset(x + 7f + swing, y - 4f), Size(8f, 4f))
    drawRect(ink, Offset(x + 7f + swing, y - 4f), Size(8f, 4f), style = Stroke(width = 1.6f))

    // Backpack
    drawRect(accent, Offset(x - 13f, y - 36f), Size(12f, 18f))
    drawRect(ink, Offset(x - 13f, y - 36f), Size(12f, 18f), style = Stroke(width = 1.8f))
    drawRect(surface, Offset(x - 11f, y - 27f), Size(7f, 6f))
    drawRect(ink, Offset(x - 11f, y - 27f), Size(7f, 6f), style = Stroke(width = 1.5f))
    val loop = Path().apply {
        moveTo(x - 9f, y - 36f)
        lineTo(x - 9f, y - 39f)
        lineTo(x - 4f, y - 39f)
        lineTo(x - 4f, y - 36f)
    }
    drawPath(loop, color = ink, style = Stroke(width = 1.6f))

    // Jacket torso + collar + strap
    val torso = Path().apply {
        moveTo(x - 1f, y - 36f)
        lineTo(x + 10f, y - 35f)
        lineTo(x + 8f, y - 17f)
        lineTo(x - 2f, y - 17f)
        close()
    }
    drawPath(torso, color = ink)
    val collar = Path().apply {
        moveTo(x + 5f, y - 35f)
        lineTo(x + 9f, y - 35f)
        lineTo(x + 7f, y - 30f)
        close()
    }
    drawPath(collar, color = surface)
    drawLine(accent, Offset(x + 2f, y - 35f), Offset(x + 1f, y - 20f), strokeWidth = 2f)

    // Front bent arm + hand
    drawLine(ink, Offset(x + 6f, y - 32f), Offset(x + 12f + swing * 0.4f, y - 25f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(ink, Offset(x + 12f + swing * 0.4f, y - 25f), Offset(x + 15f + swing * 0.6f, y - 29f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawCircle(surface, radius = 2.2f, center = Offset(x + 15.5f + swing * 0.6f, y - 29.5f))
    drawCircle(ink, radius = 2.2f, center = Offset(x + 15.5f + swing * 0.6f, y - 29.5f), style = Stroke(width = 1.4f))

    // Head + hair + eye
    drawCircle(surface, radius = 7.2f, center = Offset(x + 6f, y - 44f))
    drawCircle(ink, radius = 7.2f, center = Offset(x + 6f, y - 44f), style = Stroke(width = 1.8f))
    drawArc(
        color = ink,
        startAngle = 155f,
        sweepAngle = 210f,
        useCenter = true,
        topLeft = Offset(x - 2f, y - 52.5f),
        size = Size(14f, 14f)
    )
    drawLine(ink, Offset(x + 7f, y - 44f), Offset(x + 11.5f, y - 44f), strokeWidth = 1.6f)
    drawLine(ink, Offset(x + 8.5f, y - 40f), Offset(x + 10.5f, y - 40f), strokeWidth = 1.6f)

    val bob = (sin(frame * 0.12) * 2.0).toFloat()
    drawContext.canvas.nativeCanvas.drawText("z!", x - 12f, y - 53f - bob, zPaint)
}

private fun DrawScope.drawObstacle(
    ob: RunnerObstacle,
    ink: Color,
    muted: Color,
    accent: Color,
    surface: Color
) {
    when (ob.type) {
        RunnerObstacleType.BACKPACK -> {
            drawRect(ink, Offset(ob.x, ob.y - ob.h), Size(ob.w, ob.h))
            drawRect(accent, Offset(ob.x + 3f, ob.y - ob.h + 5f), Size(ob.w - 6f, 9f))
            val handle = Path().apply {
                moveTo(ob.x + 7f, ob.y - ob.h)
                lineTo(ob.x + 7f, ob.y - ob.h - 4f)
                lineTo(ob.x + 17f, ob.y - ob.h - 4f)
                lineTo(ob.x + 17f, ob.y - ob.h)
            }
            drawPath(handle, color = ink, style = Stroke(width = 2f, join = StrokeJoin.Round))
        }
        RunnerObstacleType.BUMP -> {
            val bumpPath = Path().apply {
                moveTo(ob.x, ob.y)
                quadraticTo(ob.x + ob.w / 2f, ob.y - ob.h * 1.7f, ob.x + ob.w, ob.y)
                close()
            }
            drawPath(bumpPath, color = accent)
            drawPath(bumpPath, color = ink, style = Stroke(width = 2f))
        }
        RunnerObstacleType.DUSTER -> {
            drawRect(surface, Offset(ob.x, ob.y - ob.h), Size(ob.w, ob.h))
            drawRect(ink, Offset(ob.x, ob.y - ob.h), Size(ob.w, ob.h), style = Stroke(width = 2f))
            drawRect(ink, Offset(ob.x, ob.y - 5f), Size(ob.w, 5f))
            drawRect(muted, Offset(ob.x + ob.w + 4f, ob.y - 9f), Size(4f, 4f))
            drawRect(muted, Offset(ob.x + ob.w + 10f, ob.y - 5f), Size(3f, 3f))
        }
        RunnerObstacleType.BRANCH -> {
            drawLine(ink, Offset(ob.x, ob.y - 4f), Offset(ob.x + ob.w, ob.y - 16f), strokeWidth = 2.2f)
            drawCircle(ink, radius = 8f, center = Offset(ob.x + 10f, ob.y - 7f))
            drawCircle(ink, radius = 8f, center = Offset(ob.x + 23f, ob.y - 11f))
        }
    }
}
