package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.ActiveObstacle
import com.example.game.MorningRushConfig
import com.example.game.MorningRushGameState
import com.example.game.ObstacleFamily
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure Compose Canvas renderer for Morning Rush — Late Student Runner.
 *
 * All artwork is drawn in virtual scene coordinates (390 × 216) and clipped strictly to the
 * virtual viewport so obstacles and effects never bleed outside the game frame on any screen size.
 * Visual coordinates stay tightly aligned with [MorningRushConfig] collision bounds without
 * altering any physics or collision rules.
 */
internal fun DrawScope.drawMorningRushScene(
    config: MorningRushConfig,
    gameState: MorningRushGameState,
    playerY: Float,
    obstacles: List<ActiveObstacle>,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette,
    bellPaint: Paint,
    statusPaint: Paint
) {
    val virtualW = config.worldWidth
    val virtualH = config.worldHeight
    val groundY = config.groundY

    val sx = size.width / virtualW
    val sy = size.height / virtualH

    clipRect {
        scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
            // 1. Warm cream/off-white backdrop + clean road plane
            drawEnvironmentAndRoad(
                virtualW = virtualW,
                virtualH = virtualH,
                groundY = groundY,
                visual = visual,
                palette = palette
            )

            // 2. Destination school bus (visually recognizable yet subordinate to player)
            drawDestinationSchoolBus(
                virtualW = virtualW,
                groundY = groundY,
                isRunning = gameState == MorningRushGameState.RUNNING,
                visual = visual,
                palette = palette
            )

            // 3. Restrained top-left bell cue (stays clear of jump apex & airborne obstacles)
            drawBellCue(
                isRunning = gameState == MorningRushGameState.RUNNING,
                palette = palette,
                bellPaint = bellPaint
            )

            // 4. Obstacles (3 distinct geometric illustrations grounded or airborne)
            for (i in 0 until obstacles.size) {
                drawMorningRushObstacle(
                    obstacle = obstacles[i],
                    visual = visual,
                    palette = palette
                )
            }

            // 5. Refined student runner aligned to collision bounds
            drawMorningRushStudent(
                x = config.playerX,
                y = playerY,
                groundY = groundY,
                visual = visual,
                palette = palette
            )

            // 6. Subtle non-obstructive state banner in upper sky when READY / PAUSED / GAME_OVER
            if (gameState != MorningRushGameState.RUNNING) {
                drawQuietStatePill(
                    virtualW = virtualW,
                    gameState = gameState,
                    palette = palette,
                    statusPaint = statusPaint
                )
            }
        }
    }
}

private fun DrawScope.drawEnvironmentAndRoad(
    virtualW: Float,
    virtualH: Float,
    groundY: Float,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    // Stage backdrop
    drawRect(
        color = palette.stageBackground,
        topLeft = Offset.Zero,
        size = Size(virtualW, virtualH)
    )

    // Subtle sidewalk curb band just behind road line for crisp depth without clutter
    drawRect(
        color = palette.fillSecondary.copy(alpha = 0.55f),
        topLeft = Offset(0f, groundY - 4f),
        size = Size(virtualW, 4f)
    )
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.35f),
        start = Offset(0f, groundY - 4f),
        end = Offset(virtualW, groundY - 4f),
        strokeWidth = 0.9f
    )

    // Road plane below groundY
    drawRect(
        color = palette.roadSurface,
        topLeft = Offset(0f, groundY),
        size = Size(virtualW, virtualH - groundY)
    )

    // Primary crisp road ground line (every ground obstacle rests flush on y = groundY)
    drawLine(
        color = palette.outline,
        start = Offset(0f, groundY),
        end = Offset(virtualW, groundY),
        strokeWidth = MorningRushStrokes.ROAD_HORIZON
    )

    // Consistent, cleanly proportioned road lane dashes scrolling continuously
    val pitch = MorningRushVisualFrame.ROAD_DASH_PITCH
    val dashLen = 14f
    val laneY = groundY + 15f
    var dx = -visual.roadDashOffsetVu
    while (dx < virtualW + dashLen) {
        drawRoundRect(
            color = palette.roadDash,
            topLeft = Offset(dx, laneY),
            size = Size(dashLen, 2.2f),
            cornerRadius = CornerRadius(1.1f, 1.1f)
        )
        dx += pitch
    }

    // Quiet lower road shoulder hairline
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.30f),
        start = Offset(0f, virtualH - 12f),
        end = Offset(virtualW, virtualH - 12f),
        strokeWidth = 1.0f
    )
}

private fun DrawScope.drawDestinationSchoolBus(
    virtualW: Float,
    groundY: Float,
    isRunning: Boolean,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val bx = virtualW - 84f
    val bw = 72f
    val bh = 30f
    // Bottom of bus body sits 6vu above groundY so wheel rims (r = 5.5f) touch groundY flush
    val by = groundY - bh - 5.5f

    // Subtle ground contact shadow beneath wheels
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.45f),
        start = Offset(bx + 6f, groundY + 0.5f),
        end = Offset(bx + bw - 4f, groundY + 0.5f),
        strokeWidth = 1.4f,
        cap = StrokeCap.Round
    )

    // Restrained exhaust rings (only subtle, omitted under reduced motion)
    if (!visual.reducedMotion) {
        val puffPhase = if (isRunning) (visual.roadDashOffsetVu / MorningRushVisualFrame.ROAD_DASH_PITCH) else 0.25f
        val p1X = bx - 6f - puffPhase * 5f
        val p1Y = by + bh - 4f - puffPhase * 2f
        val p2X = bx - 13f - puffPhase * 6f
        val p2Y = by + bh - 7f - puffPhase * 3f
        drawCircle(
            color = palette.outlineMuted.copy(alpha = 0.32f),
            radius = 2.0f,
            center = Offset(p1X, p1Y),
            style = Stroke(width = 1.0f)
        )
        drawCircle(
            color = palette.outlineMuted.copy(alpha = 0.20f),
            radius = 2.8f,
            center = Offset(p2X, p2Y),
            style = Stroke(width = 1.0f)
        )
    }

    // Small roof destination sign
    drawRoundRect(
        color = palette.outlineMuted,
        topLeft = Offset(bx + 42f, by - 3.5f),
        size = Size(16f, 3.5f),
        cornerRadius = CornerRadius(1.2f, 1.2f)
    )

    // Clean flat school bus silhouette (muted outline weight so student remains focal hero)
    val busPath = Path().apply {
        moveTo(bx + 3.5f, by)
        lineTo(bx + bw - 10f, by)
        lineTo(bx + bw - 1.5f, by + 13.5f)
        lineTo(bx + bw, by + bh - 2f)
        lineTo(bx + bw - 2f, by + bh)
        lineTo(bx + 2f, by + bh)
        lineTo(bx, by + bh - 2f)
        lineTo(bx, by + 3.5f)
        quadraticTo(bx, by, bx + 3.5f, by)
        close()
    }
    drawPath(busPath, color = palette.busBody)
    drawPath(
        busPath,
        color = palette.outline.copy(alpha = 0.82f),
        style = Stroke(width = MorningRushStrokes.BUS, join = StrokeJoin.Round)
    )

    // Restrained CALQ red beltline stripe
    drawRect(
        color = palette.accent.copy(alpha = 0.85f),
        topLeft = Offset(bx + 1f, by + 17.5f),
        size = Size(bw - 2f, 3.4f)
    )

    // 3 crisp passenger windows
    val windowWidth = 9.5f
    val windowHeight = 8.5f
    val windowTop = by + 5.5f
    val windowXs = floatArrayOf(bx + 5f, bx + 17.5f, bx + 30f)
    for (i in windowXs.indices) {
        val wx = windowXs[i]
        drawRoundRect(
            color = palette.busWindow,
            topLeft = Offset(wx, windowTop),
            size = Size(windowWidth, windowHeight),
            cornerRadius = CornerRadius(1.2f, 1.2f)
        )
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.78f),
            topLeft = Offset(wx, windowTop),
            size = Size(windowWidth, windowHeight),
            cornerRadius = CornerRadius(1.2f, 1.2f),
            style = Stroke(width = 1.1f)
        )
    }

    // Folding entry door
    drawRect(
        color = palette.busWindow,
        topLeft = Offset(bx + 43f, by + 5.5f),
        size = Size(9f, 23f)
    )
    drawRect(
        color = palette.outline.copy(alpha = 0.78f),
        topLeft = Offset(bx + 43f, by + 5.5f),
        size = Size(9f, 23f),
        style = Stroke(width = 1.1f)
    )
    drawLine(
        color = palette.outline.copy(alpha = 0.78f),
        start = Offset(bx + 47.5f, by + 5.5f),
        end = Offset(bx + 47.5f, by + 28.5f),
        strokeWidth = 1.0f
    )

    // Slanted windshield
    val windshield = Path().apply {
        moveTo(bx + 55f, by + 4.5f)
        lineTo(bx + bw - 10.5f, by + 4.5f)
        lineTo(bx + bw - 3.5f, by + 14f)
        lineTo(bx + 55f, by + 14f)
        close()
    }
    drawPath(windshield, color = palette.busWindow)
    drawPath(
        windshield,
        color = palette.outline.copy(alpha = 0.78f),
        style = Stroke(width = 1.1f, join = StrokeJoin.Round)
    )

    // Rear taillight, front headlight & bumpers
    drawRect(color = palette.accent, topLeft = Offset(bx - 0.8f, by + 20f), size = Size(2.2f, 4.5f))
    drawRect(color = palette.fillPrimary, topLeft = Offset(bx + bw - 2.8f, by + 21.5f), size = Size(3.2f, 3.2f))
    drawRect(
        color = palette.outline.copy(alpha = 0.78f),
        topLeft = Offset(bx + bw - 2.8f, by + 21.5f),
        size = Size(3.2f, 3.2f),
        style = Stroke(width = 0.9f)
    )
    drawRect(color = palette.outline.copy(alpha = 0.8f), topLeft = Offset(bx - 1.5f, by + bh - 2.5f), size = Size(4f, 2.5f))
    drawRect(color = palette.outline.copy(alpha = 0.8f), topLeft = Offset(bx + bw - 2.5f, by + bh - 2.5f), size = Size(4f, 2.5f))

    // Wheels resting cleanly on groundY with subtle rotation tick
    val wheelCenterY = groundY - 5.5f
    val wheelXs = floatArrayOf(bx + 15.5f, bx + 55.5f)
    for (i in wheelXs.indices) {
        val wx = wheelXs[i]
        drawCircle(color = palette.outline.copy(alpha = 0.88f), radius = 5.5f, center = Offset(wx, wheelCenterY))
        drawCircle(color = palette.busWindow, radius = 2.6f, center = Offset(wx, wheelCenterY))
        if (isRunning && !visual.reducedMotion) {
            val spokeX = cos(visual.busWheelAngleRad.toDouble()).toFloat() * 2.0f
            val spokeY = sin(visual.busWheelAngleRad.toDouble()).toFloat() * 2.0f
            drawLine(
                color = palette.outlineMuted,
                start = Offset(wx - spokeX, wheelCenterY - spokeY),
                end = Offset(wx + spokeX, wheelCenterY + spokeY),
                strokeWidth = 0.9f
            )
        }
        drawCircle(color = palette.outline, radius = 1.0f, center = Offset(wx, wheelCenterY))
    }
}

private fun DrawScope.drawBellCue(
    isRunning: Boolean,
    palette: MorningRushPalette,
    bellPaint: Paint
) {
    // Minimal top-left bell indicator matching CALQ typography & restrained red accent
    val dotCenter = Offset(14f, 16.5f)
    drawCircle(
        color = if (isRunning) palette.accent else palette.outlineMuted,
        radius = 2.4f,
        center = dotCenter
    )
    drawContext.canvas.nativeCanvas.drawText("BELL IN 00:12", 21f, 20f, bellPaint)
}

/**
 * Draws the refined student character tightly aligned with [MorningRushConfig]'s collision box
 * (`x: playerX - 5 .. playerX + 13`, `y: playerY - 40 .. playerY`).
 *
 * Standing visual height is ~44.5vu (head top at `playerY - 44.5f = 127.5f`), leaving clear visual
 * breathing room under the airborne `PAPER_AIRPLANE` (`bottomY = 120f`) while feet plant flush
 * on `groundY = 172f`.
 */
private fun DrawScope.drawMorningRushStudent(
    x: Float,
    y: Float,
    groundY: Float,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val posture = visual.posture
    val centerX = x + 3.5f // Centers character squarely inside collision bounds (49..67, center 58)

    // Subtle ground contact oval that shrinks naturally as student jumps higher
    val heightAboveGround = (groundY - y).coerceAtLeast(0f)
    val shadowScale = (1f - (heightAboveGround / 85f)).coerceIn(0.35f, 1f)
    val shadowWidth = 22f * shadowScale
    drawOval(
        color = palette.outlineMuted.copy(alpha = 0.24f * shadowScale),
        topLeft = Offset(centerX - shadowWidth / 2f, groundY - 1.2f),
        size = Size(shadowWidth, 2.8f)
    )

    // Subtle collision highlight ring on impact (fades quickly; static small mark under reduced motion)
    if (visual.collisionFlashAlpha > 0.01f) {
        drawCircle(
            color = palette.accent.copy(alpha = 0.28f * visual.collisionFlashAlpha),
            radius = 22f + (1f - visual.collisionFlashAlpha) * 6f,
            center = Offset(centerX, y - 22f),
            style = Stroke(width = 2.0f)
        )
    }

    // Upper-body vertical offset from natural stride bob + landing settle (feet stay pinned to y)
    val torsoShiftY = visual.landingSettleVu - visual.bodyBobVu
    val lean = visual.forwardLeanVu

    // Key anatomical anchors (in virtual units relative to (centerX, y))
    val hipX = centerX - 0.5f
    val hipY = y - 16.5f + torsoShiftY
    val shoulderX = centerX + 0.5f + lean * 0.7f
    val shoulderY = y - 31.5f + torsoShiftY
    val headX = shoulderX + 2.2f + lean * 0.25f
    val headY = shoulderY - 7.4f // Head top = y - 44.5f when standing

    // Compute smooth limb endpoints by posture (natural kinematics, zero erratic flailing)
    val stride = visual.stridePhaseRad.toDouble()
    val sinS = sin(stride).toFloat()
    val cosS = cos(stride).toFloat()

    // Legs: (kneeX, kneeY, footX, footY)
    val backKnee: Offset
    val backFoot: Offset
    val frontKnee: Offset
    val frontFoot: Offset
    // Arms: (elbowX, elbowY, handX, handY)
    val backElbow: Offset
    val backHand: Offset
    val frontElbow: Offset
    val frontHand: Offset

    when (posture) {
        StudentVisualPosture.READY -> {
            backKnee = Offset(hipX - 2.5f, y - 8.5f)
            backFoot = Offset(hipX - 5.0f, y - 1.5f)
            frontKnee = Offset(hipX + 4.0f, y - 8.5f)
            frontFoot = Offset(hipX + 5.0f, y - 1.5f)

            backElbow = Offset(shoulderX - 4.5f, shoulderY + 6.5f)
            backHand = Offset(shoulderX - 1.5f, shoulderY + 11.5f)
            frontElbow = Offset(shoulderX + 4.5f, shoulderY + 6.0f)
            frontHand = Offset(shoulderX + 8.5f, shoulderY + 3.0f)
        }
        StudentVisualPosture.RUNNING -> {
            // Smooth articulated running stride: lift foot only on forward swing, plant on back swing
            val frontLift = (-cosS).coerceAtLeast(0f) * 4.5f
            val backLift = (cosS).coerceAtLeast(0f) * 4.5f

            val fSwing = sinS * 7.5f
            val bSwing = -sinS * 7.5f

            frontKnee = Offset(hipX + 2.0f + fSwing * 0.65f, hipY + 7.5f - frontLift * 0.55f)
            frontFoot = Offset(hipX + 1.0f + fSwing, y - 1.5f - frontLift)

            backKnee = Offset(hipX + 1.0f + bSwing * 0.65f, hipY + 7.5f - backLift * 0.55f)
            backFoot = Offset(hipX + 0.0f + bSwing, y - 1.5f - backLift)

            // Arms swing cleanly in natural opposition to legs
            val fArmSwing = -sinS * 5.2f
            val bArmSwing = sinS * 5.2f

            frontElbow = Offset(shoulderX + 1.5f + fArmSwing * 0.7f, shoulderY + 6.8f)
            frontHand = Offset(shoulderX + 5.8f + fArmSwing, shoulderY + 3.8f)

            backElbow = Offset(shoulderX - 1.5f + bArmSwing * 0.7f, shoulderY + 6.8f)
            backHand = Offset(shoulderX + 2.2f + bArmSwing, shoulderY + 4.6f)
        }
        StudentVisualPosture.JUMP_ASCEND -> {
            // Crisp athletic take-off: lead knee driven up, trail leg extended cleanly
            frontKnee = Offset(hipX + 6.8f, hipY + 3.8f)
            frontFoot = Offset(hipX + 5.5f, y - 5.2f)
            backKnee = Offset(hipX - 4.2f, hipY + 7.5f)
            backFoot = Offset(hipX - 8.5f, y - 2.0f)

            frontElbow = Offset(shoulderX + 5.5f, shoulderY + 3.0f)
            frontHand = Offset(shoulderX + 9.2f, shoulderY - 1.5f)
            backElbow = Offset(shoulderX - 5.5f, shoulderY + 5.5f)
            backHand = Offset(shoulderX - 8.0f, shoulderY + 9.5f)
        }
        StudentVisualPosture.JUMP_APEX -> {
            // Balanced mid-air tuck for clean visual clearance over obstacles
            frontKnee = Offset(hipX + 6.0f, hipY + 4.5f)
            frontFoot = Offset(hipX + 4.0f, y - 4.8f)
            backKnee = Offset(hipX - 3.0f, hipY + 6.0f)
            backFoot = Offset(hipX - 7.0f, y - 4.0f)

            frontElbow = Offset(shoulderX + 5.0f, shoulderY + 4.2f)
            frontHand = Offset(shoulderX + 8.8f, shoulderY + 0.5f)
            backElbow = Offset(shoulderX - 4.8f, shoulderY + 5.5f)
            backHand = Offset(shoulderX - 6.8f, shoulderY + 8.5f)
        }
        StudentVisualPosture.JUMP_DESCEND -> {
            // Legs reaching cleanly downward preparing for smooth landing
            frontKnee = Offset(hipX + 4.5f, hipY + 7.5f)
            frontFoot = Offset(hipX + 5.5f, y - 1.2f)
            backKnee = Offset(hipX - 2.5f, hipY + 7.8f)
            backFoot = Offset(hipX - 4.8f, y - 1.8f)

            frontElbow = Offset(shoulderX + 4.2f, shoulderY + 5.8f)
            frontHand = Offset(shoulderX + 7.5f, shoulderY + 3.2f)
            backElbow = Offset(shoulderX - 4.2f, shoulderY + 6.2f)
            backHand = Offset(shoulderX - 5.8f, shoulderY + 9.8f)
        }
        StudentVisualPosture.GAME_OVER -> {
            // Upright startled stop posture
            frontKnee = Offset(hipX + 3.2f, y - 8.5f)
            frontFoot = Offset(hipX + 4.5f, y - 1.5f)
            backKnee = Offset(hipX - 2.8f, y - 8.5f)
            backFoot = Offset(hipX - 4.5f, y - 1.5f)

            frontElbow = Offset(shoulderX + 4.5f, shoulderY + 4.0f)
            frontHand = Offset(shoulderX + 7.8f, shoulderY + 0.5f)
            backElbow = Offset(shoulderX - 5.0f, shoulderY + 4.5f)
            backHand = Offset(shoulderX - 7.5f, shoulderY + 1.5f)
        }
    }

    // --- 1. Trailing restrained-red scarf/ribbon behind collar ---
    val scarfWave = if (posture == StudentVisualPosture.RUNNING && !visual.reducedMotion) {
        sin((stride * 1.0) - 0.8).toFloat() * 1.8f
    } else {
        0f
    }
    val scarfPath = Path().apply {
        moveTo(shoulderX - 1f, shoulderY + 1.0f)
        quadraticTo(
            shoulderX - 7.5f,
            shoulderY + 0.5f + scarfWave * 0.5f,
            shoulderX - 13.5f,
            shoulderY + 2.8f + scarfWave
        )
    }
    drawPath(
        path = scarfPath,
        color = palette.accent,
        style = Stroke(width = 2.2f, cap = StrokeCap.Round)
    )

    // --- 2. Back arm & back leg (muted tone for clear figure-ground limb separation) ---
    drawLine(palette.backLimb, Offset(shoulderX - 0.5f, shoulderY + 2f), backElbow, strokeWidth = 3.0f, cap = StrokeCap.Round)
    drawLine(palette.backLimb, backElbow, backHand, strokeWidth = 2.8f, cap = StrokeCap.Round)

    drawLine(palette.backLimb, Offset(hipX - 0.5f, hipY), backKnee, strokeWidth = 3.6f, cap = StrokeCap.Round)
    drawLine(palette.backLimb, backKnee, backFoot, strokeWidth = 3.4f, cap = StrokeCap.Round)
    drawStudentShoe(
        foot = backFoot,
        fillColor = palette.fillPrimary,
        outlineColor = palette.outline,
        accentTrim = false
    )

    // --- 3. School backpack (clearly visible, structured silhouette, subtle stride bounce) ---
    val packX = shoulderX - 11.8f
    val packY = shoulderY - 0.5f + visual.backpackBounceVu
    val packW = 9.5f
    val packH = 14.5f

    // Top carry handle loop
    val handlePath = Path().apply {
        moveTo(packX + 2.5f, packY)
        lineTo(packX + 2.5f, packY - 2.6f)
        lineTo(packX + 6.5f, packY - 2.6f)
        lineTo(packX + 6.5f, packY)
    }
    drawPath(handlePath, color = palette.outline, style = Stroke(width = 1.4f, join = StrokeJoin.Round))

    // Main backpack body (warm neutral/cream with red top flap accent for instant recognition)
    drawRoundRect(
        color = palette.accent,
        topLeft = Offset(packX, packY),
        size = Size(packW, packH),
        cornerRadius = CornerRadius(2.4f, 2.4f)
    )
    // Lower pocket block in crisp cream
    drawRoundRect(
        color = palette.fillPrimary,
        topLeft = Offset(packX + 1.4f, packY + 7.2f),
        size = Size(packW - 3.0f, 5.4f),
        cornerRadius = CornerRadius(1.2f, 1.2f)
    )
    drawRoundRect(
        color = palette.outline,
        topLeft = Offset(packX + 1.4f, packY + 7.2f),
        size = Size(packW - 3.0f, 5.4f),
        cornerRadius = CornerRadius(1.2f, 1.2f),
        style = Stroke(width = MorningRushStrokes.DETAIL)
    )
    // Backpack outer contour
    drawRoundRect(
        color = palette.outline,
        topLeft = Offset(packX, packY),
        size = Size(packW, packH),
        cornerRadius = CornerRadius(2.4f, 2.4f),
        style = Stroke(width = MorningRushStrokes.CHARACTER)
    )

    // --- 4. Front leg & sneaker (deep black ink + small red sneaker accent) ---
    drawLine(palette.outline, Offset(hipX + 1.2f, hipY), frontKnee, strokeWidth = 3.8f, cap = StrokeCap.Round)
    drawLine(palette.outline, frontKnee, frontFoot, strokeWidth = 3.6f, cap = StrokeCap.Round)
    drawStudentShoe(
        foot = frontFoot,
        fillColor = palette.accent,
        outlineColor = palette.outline,
        accentTrim = true
    )

    // --- 5. Structured school jacket torso + collar + backpack shoulder strap ---
    val torsoPath = Path().apply {
        moveTo(shoulderX - 3.2f, shoulderY - 0.5f)
        lineTo(shoulderX + 5.2f, shoulderY + 0.5f)
        lineTo(hipX + 4.4f, hipY + 1.2f)
        lineTo(hipX - 4.0f, hipY + 1.2f)
        close()
    }
    drawPath(torsoPath, color = palette.outline)

    // Crisp shirt collar V-inset
    val collarPath = Path().apply {
        moveTo(shoulderX + 0.8f, shoulderY + 0.2f)
        lineTo(shoulderX + 4.6f, shoulderY + 0.6f)
        lineTo(shoulderX + 2.8f, shoulderY + 5.2f)
        close()
    }
    drawPath(collarPath, color = palette.fillPrimary)

    // Backpack shoulder strap crossing jacket front
    drawLine(
        color = palette.accent,
        start = Offset(shoulderX - 1.2f, shoulderY + 0.8f),
        end = Offset(hipX - 1.8f, hipY - 1.0f),
        strokeWidth = 1.9f,
        cap = StrokeCap.Round
    )

    // --- 6. Front bent arm + hand ---
    drawLine(palette.outline, Offset(shoulderX + 2.0f, shoulderY + 2.5f), frontElbow, strokeWidth = 3.1f, cap = StrokeCap.Round)
    drawLine(palette.outline, frontElbow, frontHand, strokeWidth = 2.9f, cap = StrokeCap.Round)
    drawCircle(color = palette.fillPrimary, radius = 1.9f, center = frontHand)
    drawCircle(
        color = palette.outline,
        radius = 1.9f,
        center = frontHand,
        style = Stroke(width = 1.3f)
    )

    // --- 7. Clean student head, swept hair silhouette & focused expression ---
    val headRadius = 5.6f
    drawCircle(color = palette.fillPrimary, radius = headRadius, center = Offset(headX, headY))
    drawCircle(
        color = palette.outline,
        radius = headRadius,
        center = Offset(headX, headY),
        style = Stroke(width = MorningRushStrokes.CHARACTER)
    )

    // Neat geometric hair cap + small forward fringe
    drawArc(
        color = palette.outline,
        startAngle = 152f,
        sweepAngle = 212f,
        useCenter = true,
        topLeft = Offset(headX - headRadius - 0.5f, headY - headRadius - 0.8f),
        size = Size(headRadius * 2f + 0.6f, headRadius * 2f)
    )

    // Focused eye (or startled dot on GAME_OVER)
    if (posture == StudentVisualPosture.GAME_OVER) {
        drawCircle(color = palette.outline, radius = 1.15f, center = Offset(headX + 2.4f, headY - 0.2f))
        // Minimal restrained red collision cue above head (no messy particles)
        drawLine(
            color = palette.accent,
            start = Offset(headX + 0.5f, headY - 10.5f),
            end = Offset(headX + 0.5f, headY - 15.2f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = palette.accent,
            radius = 1.0f,
            center = Offset(headX + 0.5f, headY - 8.2f)
        )
    } else {
        drawCircle(color = palette.outline, radius = 1.0f, center = Offset(headX + 2.5f, headY - 0.2f))
    }
}

private fun DrawScope.drawStudentShoe(
    foot: Offset,
    fillColor: Color,
    outlineColor: Color,
    accentTrim: Boolean
) {
    val shoeW = 6.8f
    val shoeH = 3.2f
    val topLeft = Offset(foot.x - 1.8f, foot.y - 1.6f)
    drawRoundRect(
        color = fillColor,
        topLeft = topLeft,
        size = Size(shoeW, shoeH),
        cornerRadius = CornerRadius(1.2f, 1.2f)
    )
    if (accentTrim) {
        // Crisp sole strip for clear ground contact readability
        drawLine(
            color = outlineColor,
            start = Offset(topLeft.x + 0.5f, topLeft.y + shoeH),
            end = Offset(topLeft.x + shoeW - 0.5f, topLeft.y + shoeH),
            strokeWidth = 1.1f
        )
    }
    drawRoundRect(
        color = outlineColor,
        topLeft = topLeft,
        size = Size(shoeW, shoeH),
        cornerRadius = CornerRadius(1.2f, 1.2f),
        style = Stroke(width = 1.35f)
    )
}

/**
 * Draws each of the three Morning Rush obstacle families with distinct, unmistakable silhouettes
 * matching their exact visual dimensions (`visualWidth × visualHeight` anchored at `bottomY`).
 */
private fun DrawScope.drawMorningRushObstacle(
    obstacle: ActiveObstacle,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val x = obstacle.x
    val y = obstacle.bottomY
    val w = obstacle.visualWidth
    val h = obstacle.visualHeight

    when (obstacle.family) {
        ObstacleFamily.SPEED_BREAKER -> drawSpeedBreaker(x, y, w, h, palette)
        ObstacleFamily.FALLEN_SCHOOLBOOK -> drawFallenSchoolbook(x, y, w, h, palette)
        ObstacleFamily.PAPER_AIRPLANE -> drawPaperAirplane(x, y, w, h, visual, palette)
    }
}

/**
 * A. Speed Breaker: low-profile rounded-trapezoidal road speed bump grounded flush on the asphalt
 * with crisp black outline and restrained CALQ red diagonal hazard markings.
 */
private fun DrawScope.drawSpeedBreaker(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    palette: MorningRushPalette
) {
    val bumpPath = Path().apply {
        moveTo(x, y)
        lineTo(x + 5.5f, y - h + 3.2f)
        quadraticTo(x + w * 0.5f, y - h - 2.4f, x + w - 5.5f, y - h + 3.2f)
        lineTo(x + w, y)
        close()
    }

    // Cream road-bump body
    drawPath(bumpPath, color = palette.fillPrimary)

    // Clipped diagonal restrained-red safety stripes inside the bump silhouette
    clipPath(bumpPath) {
        val stripeW = 5.2f
        val s1 = Path().apply {
            moveTo(x + 7.5f, y)
            lineTo(x + 12.5f, y - h - 2f)
            lineTo(x + 12.5f + stripeW, y - h - 2f)
            lineTo(x + 7.5f + stripeW, y)
            close()
        }
        val s2 = Path().apply {
            moveTo(x + 19.5f, y)
            lineTo(x + 24.5f, y - h - 2f)
            lineTo(x + 24.5f + stripeW, y - h - 2f)
            lineTo(x + 19.5f + stripeW, y)
            close()
        }
        drawPath(s1, color = palette.accent)
        drawPath(s2, color = palette.accent)
    }

    // Crisp outline & grounded road base seam
    drawPath(
        bumpPath,
        color = palette.outline,
        style = Stroke(width = MorningRushStrokes.OBSTACLE, join = StrokeJoin.Round)
    )
    drawLine(
        color = palette.outline,
        start = Offset(x - 1.5f, y),
        end = Offset(x + w + 1.5f, y),
        strokeWidth = MorningRushStrokes.ROAD_HORIZON,
        cap = StrokeCap.Round
    )
}

/**
 * B. Fallen Schoolbook: recognizable hardcover textbook lying directly on the road in clean
 * slightly tilted 2.5D perspective — visible cream page block, page lines, dark spine, cover
 * with restrained CALQ red accent band, and grounded base shadow.
 */
private fun DrawScope.drawFallenSchoolbook(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    palette: MorningRushPalette
) {
    val top = y - h
    val spineW = 8.5f
    val coverBackY = top + 1.0f
    val coverFrontY = y - 6.8f

    // Subtle grounding contact line directly along the road surface
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.5f),
        start = Offset(x - 1f, y + 0.8f),
        end = Offset(x + w + 1f, y + 0.8f),
        strokeWidth = 1.6f,
        cap = StrokeCap.Round
    )

    // 1. Cream page block resting directly on y = groundY
    val pageBlock = Path().apply {
        moveTo(x + spineW - 1f, coverFrontY)
        lineTo(x + w - 1f, coverFrontY - 1.5f)
        lineTo(x + w - 2.5f, y)
        lineTo(x + spineW - 1f, y)
        close()
    }
    drawPath(pageBlock, color = palette.fillPrimary)
    drawPath(
        pageBlock,
        color = palette.outline,
        style = Stroke(width = MorningRushStrokes.DETAIL, join = StrokeJoin.Round)
    )
    // Two crisp horizontal page-edge lines
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.7f),
        start = Offset(x + spineW + 1f, y - 4.4f),
        end = Offset(x + w - 3.5f, y - 5.2f),
        strokeWidth = 0.9f
    )
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.7f),
        start = Offset(x + spineW + 1f, y - 2.2f),
        end = Offset(x + w - 3.5f, y - 2.8f),
        strokeWidth = 0.9f
    )

    // 2. Book spine on the left resting flush on groundY
    val spinePath = Path().apply {
        moveTo(x + 1.5f, coverBackY + 4.5f)
        lineTo(x + spineW, coverFrontY)
        lineTo(x + spineW, y)
        lineTo(x + 1.5f, y)
        quadraticTo(x, y - 3.0f, x + 1.5f, coverBackY + 4.5f)
        close()
    }
    drawPath(spinePath, color = palette.outline)

    // 3. Slightly angled top hardcover lying flat across the pages
    val topCover = Path().apply {
        moveTo(x + 1.5f, coverBackY + 4.5f)
        lineTo(x + w - 9.5f, coverBackY)
        lineTo(x + w, coverFrontY - 1.5f)
        lineTo(x + spineW, coverFrontY)
        close()
    }
    drawPath(topCover, color = palette.fillSecondary)

    // Restrained red textbook cover band / bookmark stripe
    val accentBand = Path().apply {
        moveTo(x + w - 19.5f, coverBackY + 1.4f)
        lineTo(x + w - 13.0f, coverBackY + 0.5f)
        lineTo(x + w - 6.0f, coverFrontY - 1.1f)
        lineTo(x + w - 12.5f, coverFrontY - 0.6f)
        close()
    }
    drawPath(accentBand, color = palette.accent)

    // Small minimal title lines on cover
    drawLine(
        color = palette.outline.copy(alpha = 0.75f),
        start = Offset(x + 11f, coverBackY + 6.0f),
        end = Offset(x + 23f, coverBackY + 4.6f),
        strokeWidth = 1.2f,
        cap = StrokeCap.Round
    )

    // Crisp outer hardcover stroke
    drawPath(
        topCover,
        color = palette.outline,
        style = Stroke(width = MorningRushStrokes.OBSTACLE, join = StrokeJoin.Round)
    )

    // Grounded bottom cover edge along road
    drawLine(
        color = palette.outline,
        start = Offset(x + 1.5f, y),
        end = Offset(x + w - 2.0f, y),
        strokeWidth = MorningRushStrokes.OBSTACLE,
        cap = StrokeCap.Round
    )
}

/**
 * C. Paper Airplane: crisp folded-paper geometric dart flying left at airborne height (`bottomY = 120f`),
 * with distinct cream upper wing, soft shaded inner fold, central crease, restrained red edge accent,
 * and subtle flight slipstream lines to communicate airborne travel unmistakably.
 */
private fun DrawScope.drawPaperAirplane(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val top = y - h
    val nose = Offset(x, top + h * 0.48f)
    val upperTail = Offset(x + w, top)
    val creaseTail = Offset(x + w * 0.84f, top + h * 0.56f)
    val lowerKeel = Offset(x + w * 0.68f, y)
    val innerTuck = Offset(x + w * 0.72f, top + h * 0.64f)

    // Subtle airborne slipstream dashes behind the tail (static/minimal under reduced motion)
    val streamOffset = if (visual.reducedMotion) 0f else (visual.roadDashOffsetVu % 12f) * 0.25f
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.45f),
        start = Offset(x + w + 3.5f + streamOffset, top + 3.5f),
        end = Offset(x + w + 10.5f + streamOffset, top + 3.5f),
        strokeWidth = MorningRushStrokes.SUBTLE,
        cap = StrokeCap.Round
    )
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.30f),
        start = Offset(x + w + 5.0f, top + h * 0.68f),
        end = Offset(x + w + 10.0f, top + h * 0.68f),
        strokeWidth = MorningRushStrokes.SUBTLE,
        cap = StrokeCap.Round
    )

    // 1. Shaded underside keel fold (flat depth without gradients)
    val keelPath = Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(creaseTail.x, creaseTail.y)
        lineTo(lowerKeel.x, lowerKeel.y)
        close()
    }
    drawPath(keelPath, color = palette.fillShaded)
    drawPath(
        keelPath,
        color = palette.outline,
        style = Stroke(width = MorningRushStrokes.DETAIL, join = StrokeJoin.Round)
    )

    // 2. Main upper folded paper wing in crisp cream
    val upperWing = Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(upperTail.x, upperTail.y)
        lineTo(creaseTail.x, creaseTail.y)
        close()
    }
    drawPath(upperWing, color = palette.fillPrimary)

    // Restrained red wingtip detail along the leading/top edge
    drawLine(
        color = palette.accent,
        start = Offset(nose.x + 4.5f, nose.y - 1.5f),
        end = Offset(upperTail.x - 3.5f, upperTail.y + 1.4f),
        strokeWidth = 1.6f,
        cap = StrokeCap.Round
    )

    // 3. Outer folded contour + crisp central crease line
    drawPath(
        upperWing,
        color = palette.outline,
        style = Stroke(width = MorningRushStrokes.OBSTACLE, join = StrokeJoin.Round)
    )
    drawLine(
        color = palette.outline,
        start = nose,
        end = innerTuck,
        strokeWidth = MorningRushStrokes.DETAIL,
        cap = StrokeCap.Round
    )
}

/**
 * Draws an understated flat CALQ state indicator pill in the quiet upper-center sky area
 * (y = 10..30), strictly clear of the student, obstacles, and school bus.
 */
private fun DrawScope.drawQuietStatePill(
    virtualW: Float,
    gameState: MorningRushGameState,
    palette: MorningRushPalette,
    statusPaint: Paint
) {
    val label = when (gameState) {
        MorningRushGameState.READY -> "READY TO SPRINT"
        MorningRushGameState.PAUSED -> "PAUSED"
        MorningRushGameState.GAME_OVER -> "MISSED THE BUS"
        MorningRushGameState.RUNNING -> return
    }

    val textWidth = statusPaint.measureText(label)
    val pillW = textWidth + 18f
    val pillH = 18f
    val pillX = (virtualW - pillW) / 2f
    val pillY = 10f

    drawRoundRect(
        color = palette.statusBadgeBg,
        topLeft = Offset(pillX, pillY),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = if (gameState == MorningRushGameState.GAME_OVER) palette.accent else palette.statusBadgeBorder,
        topLeft = Offset(pillX, pillY),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 1.15f)
    )

    val textX = pillX + (pillW - textWidth) / 2f
    val textY = pillY + 12.2f
    drawContext.canvas.nativeCanvas.drawText(label, textX, textY, statusPaint)
}

internal fun createMorningRushPaint(
    colorArgb: Int,
    textSizePx: Float,
    bold: Boolean = true
): Paint = Paint().apply {
    isAntiAlias = true
    color = colorArgb
    textSize = textSizePx
    typeface = Typeface.create(Typeface.MONOSPACE, if (bold) Typeface.BOLD else Typeface.NORMAL)
}
