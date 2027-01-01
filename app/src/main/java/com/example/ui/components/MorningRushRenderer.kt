package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.ActiveObstacle
import com.example.game.CollectibleNote
import com.example.game.MorningRushConfig
import com.example.game.MorningRushGameState
import com.example.game.ObstacleFamily
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Compose Canvas renderer for Morning Rush — Late Student Runner.
 *
 * All artwork is drawn in virtual scene coordinates (390 × 216) and clipped strictly to the
 * virtual viewport so obstacles and effects never bleed outside the game frame on any screen size.
 */
internal fun DrawScope.drawMorningRushScene(
    config: MorningRushConfig,
    gameState: MorningRushGameState,
    playerY: Float,
    obstacles: List<ActiveObstacle>,
    notes: List<CollectibleNote>,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette,
    bellPaint: Paint,
    statusPaint: Paint,
    stampPaint: Paint
) {
    val virtualW = config.worldWidth
    val virtualH = config.worldHeight
    val groundY = config.groundY

    val sx = size.width / virtualW
    val sy = size.height / virtualH

    clipRect {
        scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
            // 1. CALQ dotted paper sky + dawn progression + multi-layer parallax + road plane
            drawEnvironmentAndRoad(
                virtualW = virtualW,
                virtualH = virtualH,
                groundY = groundY,
                isRunning = gameState == MorningRushGameState.RUNNING,
                visual = visual,
                palette = palette
            )

            // 2. Grounded obstacles drawn on the road before the bus so bus tires visibly roll over them
            for (i in 0 until obstacles.size) {
                val ob = obstacles[i]
                if (!ob.family.isAirborne) {
                    drawMorningRushObstacle(
                        obstacle = ob,
                        visual = visual,
                        palette = palette
                    )
                }
            }

            // 3. Modern lead school coach riding over bumps with two-axle suspension & pitch
            drawDestinationSchoolBus(
                config = config,
                groundY = groundY,
                gameState = gameState,
                visual = visual,
                palette = palette
            )

            // 4. Restrained top-left bell cue (stays clear of jump apex & airborne obstacles)
            drawBellCue(
                isRunning = gameState == MorningRushGameState.RUNNING,
                palette = palette,
                bellPaint = bellPaint
            )

            // 5. Collectible loose-leaf study notes (+5m bonus)
            for (i in 0 until notes.size) {
                val note = notes[i]
                if (!note.collected) {
                    drawCollectibleNote(
                        note = note,
                        visual = visual,
                        palette = palette
                    )
                }
            }

            // 6. Airborne obstacles drawn cleanly in foreground sky ahead of the bus
            for (i in 0 until obstacles.size) {
                val ob = obstacles[i]
                if (ob.family.isAirborne) {
                    drawMorningRushObstacle(
                        obstacle = ob,
                        visual = visual,
                        palette = palette
                    )
                }
            }

            // 6. Refined student runner with squash-stretch, slide pose, grounded shadow & dust
            drawMorningRushStudent(
                x = config.playerX,
                y = playerY,
                groundY = groundY,
                visual = visual,
                palette = palette
            )

            // 7. Restrained milestone stamp & close-call ink tags
            drawKineticFeedbackCues(
                playerX = config.playerX,
                playerY = playerY,
                virtualW = virtualW,
                visual = visual,
                palette = palette,
                stampPaint = stampPaint
            )

            // 8. Subtle non-obstructive state banner in upper sky when READY / PAUSED / GAME_OVER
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
    isRunning: Boolean,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    // Stage base paper backdrop
    drawRect(
        color = palette.stageBackground,
        topLeft = Offset.Zero,
        size = Size(virtualW, virtualH)
    )

    // Gradual warm dawn wash above horizon as distance climbs
    val dawnAlpha = (0.18f + visual.dawnProgress * 0.82f).coerceIn(0.18f, 1f)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, palette.stageDawnTint.copy(alpha = palette.stageDawnTint.alpha * dawnAlpha)),
            startY = 18f,
            endY = groundY
        ),
        topLeft = Offset(0f, 18f),
        size = Size(virtualW, groundY - 18f)
    )

    // Signature CALQ dotted paper sky (very faint parallax drift at 0.12x speed)
    val dotSpacing = 22f
    val dotDrift = (visual.totalTravelVu * 0.12f) % dotSpacing
    var dy = 14f
    while (dy < groundY - 12f) {
        var dx = -dotDrift + 8f
        while (dx < virtualW) {
            if (dx >= 0f) {
                drawCircle(
                    color = palette.paperDot,
                    radius = 0.85f,
                    center = Offset(dx, dy)
                )
            }
            dx += dotSpacing
        }
        dy += dotSpacing
    }

    // Far parallax layer (0.15x speed): quiet clouds + distant campus clocktower / gables
    val farPitch = 260f
    val farOffset = (visual.totalTravelVu * 0.15f) % farPitch
    var fx = -farOffset
    while (fx < virtualW + farPitch) {
        // Minimalist chalk-line clouds
        drawRoundRect(
            color = palette.parallaxFar,
            topLeft = Offset(fx + 38f, 36f),
            size = Size(40f, 9f),
            cornerRadius = CornerRadius(4.5f, 4.5f)
        )
        drawRoundRect(
            color = palette.parallaxFar,
            topLeft = Offset(fx + 165f, 46f),
            size = Size(32f, 7.5f),
            cornerRadius = CornerRadius(3.8f, 3.8f)
        )

        // Distant campus silhouette (low contrast so obstacles stay 100% foreground sharp)
        val campusBaseY = groundY - 4f
        drawRect(
            color = palette.parallaxFar,
            topLeft = Offset(fx + 62f, campusBaseY - 26f),
            size = Size(42f, 26f)
        )
        // School clocktower
        drawRect(
            color = palette.parallaxFar,
            topLeft = Offset(fx + 77f, campusBaseY - 44f),
            size = Size(12f, 18f)
        )
        drawCircle(
            color = palette.stageBackground.copy(alpha = 0.7f),
            radius = 2.6f,
            center = Offset(fx + 83f, campusBaseY - 36f)
        )
        // Neighboring peaked rooftop
        val roofPath = Path().apply {
            moveTo(fx + 190f, campusBaseY)
            lineTo(fx + 190f, campusBaseY - 18f)
            lineTo(fx + 210f, campusBaseY - 28f)
            lineTo(fx + 230f, campusBaseY - 18f)
            lineTo(fx + 230f, campusBaseY)
            close()
        }
        drawPath(roofPath, color = palette.parallaxFar)

        fx += farPitch
    }

    // Mid parallax layer (0.38x speed): minimalist sidewalk streetlamps & hedges
    val midPitch = 148f
    val midOffset = (visual.totalTravelVu * 0.38f) % midPitch
    val sidewalkTop = groundY - 4f
    var mx = -midOffset
    while (mx < virtualW + midPitch) {
        val postX = mx + 34f
        drawLine(
            color = palette.parallaxMid,
            start = Offset(postX, sidewalkTop),
            end = Offset(postX, sidewalkTop - 36f),
            strokeWidth = 1.4f
        )
        drawLine(
            color = palette.parallaxMid,
            start = Offset(postX, sidewalkTop - 36f),
            end = Offset(postX + 7f, sidewalkTop - 36f),
            strokeWidth = 1.3f,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = palette.parallaxMid,
            topLeft = Offset(postX + 5.5f, sidewalkTop - 34.8f),
            size = Size(4.2f, 2.2f),
            cornerRadius = CornerRadius(1f, 1f)
        )

        // Small rounded campus bush silhouette
        drawRoundRect(
            color = palette.parallaxMid,
            topLeft = Offset(mx + 92f, sidewalkTop - 8f),
            size = Size(20f, 8f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        mx += midPitch
    }

    // Speed-sensitive atmospheric wind streaks when pace picks up
    if (isRunning && !visual.reducedMotion && visual.speedProgress > 0.18f) {
        val streakAlpha = ((visual.speedProgress - 0.18f) * 0.34f).coerceIn(0f, 0.28f)
        val streakPhase = (visual.totalTravelVu * 1.15f) % 190f
        for (idx in 0..2) {
            val sx = virtualW - ((streakPhase + idx * 68f) % (virtualW + 60f))
            val sy = 56f + idx * 28f
            val len = 14f + visual.speedProgress * 18f
            drawLine(
                color = palette.outlineMuted.copy(alpha = streakAlpha),
                start = Offset(sx, sy),
                end = Offset(sx + len, sy),
                strokeWidth = 1.0f,
                cap = StrokeCap.Round
            )
        }
    }

    // Sidewalk curb band just behind road line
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

    // Primary crisp road ground line
    drawLine(
        color = palette.outline,
        start = Offset(0f, groundY),
        end = Offset(virtualW, groundY),
        strokeWidth = MorningRushStrokes.ROAD_HORIZON
    )

    // Road lane dashes scrolling continuously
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
    config: MorningRushConfig,
    groundY: Float,
    gameState: MorningRushGameState,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val isRunning = gameState == MorningRushGameState.RUNNING
    val bx = config.busX
    val bw = config.busWidth
    val bh = config.busHeight
    val wheelR = config.busWheelRadius
    val s = bw / 90f
    val sy = bh / 36f
    val by = groundY - wheelR - bh

    val rearWheelX = config.busRearWheelX
    val frontWheelX = config.busFrontWheelX

    // 1. Soft chassis ground contact shadow reacting subtly to average ride height over bumps
    val bodyLift = (-visual.busBodyOffsetY).coerceAtLeast(0f)
    val shadowAlpha = (0.34f - bodyLift * 0.015f).coerceIn(0.14f, 0.34f)
    val shadowInset = (bodyLift * 0.45f).coerceAtMost(6f)
    drawOval(
        color = palette.outlineMuted.copy(alpha = shadowAlpha),
        topLeft = Offset(bx + 6f * s + shadowInset, groundY - 1.5f),
        size = Size(bw - 10f * s - shadowInset * 2f, 3.6f * sy)
    )

    // 2. Restrained exhaust rings trailing rear bumper (bouncing subtly with rear chassis suspension)
    val rearBounceY = visual.busBodyOffsetY + (visual.busPitchDeg * 0.35f)
    if (!visual.reducedMotion) {
        val puffPhase = if (isRunning) (visual.roadDashOffsetVu / MorningRushVisualFrame.ROAD_DASH_PITCH) else 0.25f
        val p1X = bx - 6f * s - puffPhase * 6f
        val p1Y = by + bh - 4.5f * sy + rearBounceY - puffPhase * 3f
        val p2X = bx - 14f * s - puffPhase * 8f
        val p2Y = by + bh - 8.5f * sy + rearBounceY - puffPhase * 4f
        drawCircle(
            color = palette.outlineMuted.copy(alpha = 0.32f),
            radius = 2.2f * s,
            center = Offset(p1X, p1Y),
            style = Stroke(width = 1.05f)
        )
        drawCircle(
            color = palette.outlineMuted.copy(alpha = 0.18f),
            radius = 3.1f * s,
            center = Offset(p2X, p2Y),
            style = Stroke(width = 1.05f)
        )
    }

    // 3. Sprung coach body riding on two-axle suspension pitch + vertical offset
    val busPivot = Offset(bx + bw * 0.5f, by + bh)
    withTransform({
        translate(left = 0f, top = visual.busBodyOffsetY)
        rotate(degrees = visual.busPitchDeg, pivot = busPivot)
    }) {
        // Low-profile aerodynamic HVAC / AC roof pod
        drawRoundRect(
            color = palette.fillSecondary,
            topLeft = Offset(bx + 18f * s, by - 3.6f * sy),
            size = Size(30f * s, 3.6f * sy),
            cornerRadius = CornerRadius(1.8f * s, 1.8f * sy)
        )
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.72f),
            topLeft = Offset(bx + 18f * s, by - 3.6f * sy),
            size = Size(30f * s, 3.6f * sy),
            cornerRadius = CornerRadius(1.8f * s, 1.8f * sy),
            style = Stroke(width = 1.15f)
        )
        drawLine(
            color = palette.outlineMuted.copy(alpha = 0.65f),
            start = Offset(bx + 23f * s, by - 1.8f * sy),
            end = Offset(bx + 43f * s, by - 1.8f * sy),
            strokeWidth = 1.1f,
            cap = StrokeCap.Round
        )

        // Sleek illuminated front destination header housing
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.88f),
            topLeft = Offset(bx + bw - 26f * s, by - 3.4f * sy),
            size = Size(16f * s, 3.4f * sy),
            cornerRadius = CornerRadius(1.4f * s, 1.4f * sy)
        )
        drawCircle(
            color = palette.accent,
            radius = 1.1f * s,
            center = Offset(bx + bw - 23.2f * s, by - 1.7f * sy)
        )
        drawLine(
            color = palette.fillPrimary.copy(alpha = 0.92f),
            start = Offset(bx + bw - 20.5f * s, by - 1.7f * sy),
            end = Offset(bx + bw - 12.5f * s, by - 1.7f * sy),
            strokeWidth = 1.35f,
            cap = StrokeCap.Round
        )

        // Main modern aerodynamic coach silhouette
        val busPath = Path().apply {
            moveTo(bx + 5.0f * s, by)
            lineTo(bx + bw - 12.5f * s, by)
            quadraticTo(bx + bw - 7.5f * s, by, bx + bw - 5.5f * s, by + 4.5f * sy)
            lineTo(bx + bw - 0.8f * s, by + 17.5f * sy)
            lineTo(bx + bw, by + bh - 2.5f * sy)
            quadraticTo(bx + bw, by + bh, bx + bw - 2.5f * s, by + bh)
            lineTo(bx + 2.5f * s, by + bh)
            quadraticTo(bx, by + bh, bx, by + bh - 2.5f * sy)
            lineTo(bx, by + 5.0f * sy)
            quadraticTo(bx, by, bx + 5.0f * s, by)
            close()
        }
        drawPath(busPath, color = palette.busBody)

        // Subtle lower skirt paneling + crimson CALQ coach livery inside clipped body silhouette
        clipPath(busPath) {
            drawRect(
                color = palette.fillSecondary.copy(alpha = 0.72f),
                topLeft = Offset(bx, by + bh - 11.5f * sy),
                size = Size(bw, 11.5f * sy)
            )
            // Tapered modern crimson beltline stripe sweeping diagonally at rear quarter
            val liveryPath = Path().apply {
                moveTo(bx, by + 20.0f * sy)
                lineTo(bx + 15.0f * s, by + 20.0f * sy)
                lineTo(bx + 21.0f * s, by + 23.2f * sy)
                lineTo(bx + bw, by + 23.2f * sy)
                lineTo(bx + bw, by + 26.4f * sy)
                lineTo(bx + 19.5f * s, by + 26.4f * sy)
                lineTo(bx + 13.5f * s, by + 23.4f * sy)
                lineTo(bx, by + 23.4f * sy)
                close()
            }
            drawPath(liveryPath, color = palette.accent.copy(alpha = 0.90f))
        }

        // Outer crisp coach outline
        drawPath(
            busPath,
            color = palette.outline.copy(alpha = 0.88f),
            style = Stroke(width = MorningRushStrokes.BUS * 1.15f, join = StrokeJoin.Round)
        )

        // Flush panoramic glass window ribbon + mullions + diagonal glass sheen
        val glassLeft = bx + 5.5f * s
        val glassTop = by + 5.2f * sy
        val glassW = 48.0f * s
        val glassH = 12.0f * sy
        drawRoundRect(
            color = palette.busWindow,
            topLeft = Offset(glassLeft, glassTop),
            size = Size(glassW, glassH),
            cornerRadius = CornerRadius(2.0f * s, 2.0f * sy)
        )
        val sheenColor = palette.outlineMuted.copy(alpha = 0.16f)
        for (idx in 0..2) {
            val sx = glassLeft + (6f + idx * 16f) * s
            drawLine(
                color = sheenColor,
                start = Offset(sx, glassTop + glassH - 1.5f * sy),
                end = Offset(sx + 5.5f * s, glassTop + 1.5f * sy),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
        }
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.82f),
            topLeft = Offset(glassLeft, glassTop),
            size = Size(glassW, glassH),
            cornerRadius = CornerRadius(2.0f * s, 2.0f * sy),
            style = Stroke(width = 1.25f)
        )
        // Slim window mullions dividing ribbon into 3 crisp passenger bays
        drawLine(
            color = palette.outline.copy(alpha = 0.78f),
            start = Offset(glassLeft + 16f * s, glassTop),
            end = Offset(glassLeft + 16f * s, glassTop + glassH),
            strokeWidth = 1.5f
        )
        drawLine(
            color = palette.outline.copy(alpha = 0.78f),
            start = Offset(glassLeft + 32f * s, glassTop),
            end = Offset(glassLeft + 32f * s, glassTop + glassH),
            strokeWidth = 1.5f
        )

        // Bi-fold flush transit passenger door
        val doorLeft = bx + 57.0f * s
        val doorTop = by + 5.2f * sy
        val doorW = 11.0f * s
        val doorH = 26.5f * sy
        drawRoundRect(
            color = palette.fillPrimary,
            topLeft = Offset(doorLeft, doorTop),
            size = Size(doorW, doorH),
            cornerRadius = CornerRadius(1.5f * s, 1.5f * sy)
        )
        drawRect(
            color = palette.busWindow,
            topLeft = Offset(doorLeft + 1.4f * s, doorTop + 1.4f * sy),
            size = Size(doorW - 2.8f * s, 11.2f * sy)
        )
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.82f),
            topLeft = Offset(doorLeft, doorTop),
            size = Size(doorW, doorH),
            cornerRadius = CornerRadius(1.5f * s, 1.5f * sy),
            style = Stroke(width = 1.25f)
        )
        drawLine(
            color = palette.outline.copy(alpha = 0.72f),
            start = Offset(doorLeft + doorW * 0.5f, doorTop + 0.5f * sy),
            end = Offset(doorLeft + doorW * 0.5f, doorTop + doorH - 0.5f * sy),
            strokeWidth = 1.1f
        )

        // Wrap-around raked panoramic front windshield + subtle driver steering hint
        val windshield = Path().apply {
            moveTo(bx + 71.5f * s, by + 4.4f * sy)
            lineTo(bx + bw - 10.5f * s, by + 4.4f * sy)
            lineTo(bx + bw - 3.0f * s, by + 18.0f * sy)
            lineTo(bx + 71.5f * s, by + 18.0f * sy)
            close()
        }
        drawPath(windshield, color = palette.busWindow)
        drawLine(
            color = palette.outlineMuted.copy(alpha = 0.22f),
            start = Offset(bx + 74f * s, by + 16.5f * sy),
            end = Offset(bx + bw - 12f * s, by + 5.8f * sy),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = palette.outline.copy(alpha = 0.65f),
            start = Offset(bx + 74.5f * s, by + 17.5f * sy),
            end = Offset(bx + 77.5f * s, by + 13.8f * sy),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round
        )
        drawPath(
            windshield,
            color = palette.outline.copy(alpha = 0.84f),
            style = Stroke(width = 1.25f, join = StrokeJoin.Round)
        )

        // Sleek aerodynamic side-view mirror extending from front A-pillar
        drawLine(
            color = palette.outline.copy(alpha = 0.85f),
            start = Offset(bx + bw - 4.0f * s, by + 14.5f * sy),
            end = Offset(bx + bw + 2.8f * s, by + 13.2f * sy),
            strokeWidth = 1.3f,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = palette.outline,
            topLeft = Offset(bx + bw + 1.5f * s, by + 12.2f * sy),
            size = Size(2.4f * s, 4.6f * sy),
            cornerRadius = CornerRadius(0.9f * s, 0.9f * sy)
        )

        // Taillight (bright crimson flare on GAME_OVER brake stop) + modern LED headlight + sculpted bumpers
        val tailAlpha = if (gameState == MorningRushGameState.GAME_OVER) 1f else 0.88f
        drawRoundRect(
            color = palette.accent.copy(alpha = tailAlpha),
            topLeft = Offset(bx - 1.0f * s, by + 23.0f * sy),
            size = Size(2.8f * s, 5.5f * sy),
            cornerRadius = CornerRadius(0.9f * s, 0.9f * sy)
        )
        drawRoundRect(
            color = palette.fillPrimary,
            topLeft = Offset(bx + bw - 3.6f * s, by + 25.5f * sy),
            size = Size(4.2f * s, 3.2f * sy),
            cornerRadius = CornerRadius(1.0f * s, 1.0f * sy)
        )
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.82f),
            topLeft = Offset(bx + bw - 3.6f * s, by + 25.5f * sy),
            size = Size(4.2f * s, 3.2f * sy),
            cornerRadius = CornerRadius(1.0f * s, 1.0f * sy),
            style = Stroke(width = 1.05f)
        )
        // Front & rear lower bumper caps
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.88f),
            topLeft = Offset(bx - 1.6f * s, by + bh - 3.2f * sy),
            size = Size(5.5f * s, 3.0f * sy),
            cornerRadius = CornerRadius(1.0f * s, 1.0f * sy)
        )
        drawRoundRect(
            color = palette.outline.copy(alpha = 0.88f),
            topLeft = Offset(bx + bw - 4.0f * s, by + bh - 3.2f * sy),
            size = Size(5.4f * s, 3.0f * sy),
            cornerRadius = CornerRadius(1.0f * s, 1.0f * sy)
        )

        // Dark recessed wheel-well arches attached to chassis so lifted tires tuck cleanly inside
        val archRadius = wheelR + 2.2f
        val archCenterY = by + bh
        val archXs = floatArrayOf(rearWheelX, frontWheelX)
        for (i in archXs.indices) {
            val ax = archXs[i]
            drawArc(
                color = palette.roadSurface,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(ax - archRadius, archCenterY - archRadius),
                size = Size(archRadius * 2f, archRadius * 2f)
            )
            drawArc(
                color = palette.outline.copy(alpha = 0.82f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(ax - archRadius, archCenterY - archRadius),
                size = Size(archRadius * 2f, archRadius * 2f),
                style = Stroke(width = 1.45f)
            )
        }
    }

    // 4. Articulated tires tracking actual bumps underneath front & rear axles
    val wheelXs = floatArrayOf(rearWheelX, frontWheelX)
    val wheelLifts = floatArrayOf(visual.busRearWheelLift, visual.busFrontWheelLift)
    for (i in wheelXs.indices) {
        val wx = wheelXs[i]
        val wy = groundY - wheelR - wheelLifts[i]

        drawCircle(color = palette.outline.copy(alpha = 0.92f), radius = wheelR, center = Offset(wx, wy))
        drawCircle(color = palette.fillSecondary, radius = wheelR * 0.54f, center = Offset(wx, wy))
        if (!visual.reducedMotion && isRunning) {
            val spokeR = wheelR * 0.42f
            val angle = visual.busWheelAngleRad.toDouble()
            val s1x = cos(angle).toFloat() * spokeR
            val s1y = sin(angle).toFloat() * spokeR
            val s2x = cos(angle + Math.PI * 0.5).toFloat() * spokeR
            val s2y = sin(angle + Math.PI * 0.5).toFloat() * spokeR
            drawLine(
                color = palette.outlineMuted,
                start = Offset(wx - s1x, wy - s1y),
                end = Offset(wx + s1x, wy + s1y),
                strokeWidth = 1.15f
            )
            drawLine(
                color = palette.outlineMuted,
                start = Offset(wx - s2x, wy - s2y),
                end = Offset(wx + s2x, wy + s2y),
                strokeWidth = 1.15f
            )
        }
        drawCircle(color = palette.outline, radius = 1.8f, center = Offset(wx, wy))
    }
}

private fun DrawScope.drawBellCue(
    isRunning: Boolean,
    palette: MorningRushPalette,
    bellPaint: Paint
) {
    val dotCenter = Offset(14f, 16.5f)
    drawCircle(
        color = if (isRunning) palette.accent else palette.outlineMuted,
        radius = 2.4f,
        center = dotCenter
    )
    drawContext.canvas.nativeCanvas.drawText("BELL IN 00:12", 21f, 20f, bellPaint)
}

/**
 * Draws a crisp folded study-note sheet placed along jump parabolas or slide paths.
 */
private fun DrawScope.drawCollectibleNote(
    note: CollectibleNote,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val bobOffset = if (visual.reducedMotion) {
        0f
    } else {
        sin(((visual.totalTravelVu * 0.08f) + note.id * 1.3f).toDouble()).toFloat() * 1.8f
    }
    val cx = note.x
    val cy = note.y + bobOffset
    val w = 10f
    val h = 12f
    val left = cx - w / 2f
    val top = cy - h / 2f

    // Subtle soft aura behind note sheet
    drawCircle(
        color = palette.accentSoft,
        radius = 8.5f,
        center = Offset(cx, cy)
    )

    // Folded dog-ear loose-leaf sheet
    val sheetPath = Path().apply {
        moveTo(left, top)
        lineTo(left + w - 3f, top)
        lineTo(left + w, top + 3f)
        lineTo(left + w, top + h)
        lineTo(left, top + h)
        close()
    }
    drawPath(sheetPath, color = palette.fillPrimary)
    drawPath(
        sheetPath,
        color = palette.outline,
        style = Stroke(width = MorningRushStrokes.DETAIL, join = StrokeJoin.Round)
    )

    // Red notebook margin & mini ruled lines
    drawLine(
        color = palette.accent,
        start = Offset(left + 2.4f, top + 1.5f),
        end = Offset(left + 2.4f, top + h - 1.5f),
        strokeWidth = 1.0f
    )
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.7f),
        start = Offset(left + 4f, top + 5.2f),
        end = Offset(left + w - 2f, top + 5.2f),
        strokeWidth = 0.85f
    )
    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.7f),
        start = Offset(left + 4f, top + 8.4f),
        end = Offset(left + w - 2f, top + 8.4f),
        strokeWidth = 0.85f
    )
}

/**
 * Draws the refined student character tightly aligned with [MorningRushConfig]'s collision box
 * (`x: playerX - 5 .. playerX + 13`, `y: playerY - 40 .. playerY`, or halved when SLIDING).
 */
private fun DrawScope.drawMorningRushStudent(
    x: Float,
    y: Float,
    groundY: Float,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val posture = visual.posture
    val centerX = x + 3.5f

    // 1. Ground contact oval shadow that scales inversely with height & widens cleanly during slide
    val heightAboveGround = (groundY - y).coerceAtLeast(0f)
    val shadowScale = (1f - (heightAboveGround / 85f)).coerceIn(0.32f, 1f)
    val slideWidthBonus = if (posture == StudentVisualPosture.SLIDING) 7f else 0f
    val shadowWidth = (22f + slideWidthBonus) * shadowScale
    drawOval(
        color = palette.outlineMuted.copy(alpha = 0.25f * shadowScale),
        topLeft = Offset(centerX - shadowWidth / 2f + visual.collisionRecoilX, groundY - 1.2f),
        size = Size(shadowWidth, 2.8f)
    )

    // 2. Proportional landing dust puffs & chalk slide skid streaks
    if (!visual.reducedMotion) {
        if (visual.landingDustProgress in 0.02f..0.95f && posture != StudentVisualPosture.GAME_OVER) {
            val p = visual.landingDustProgress
            val dustAlpha = (1f - p) * 0.42f
            val spread = p * 12f
            drawCircle(
                color = palette.outlineMuted.copy(alpha = dustAlpha),
                radius = 2.6f * (1f - p * 0.4f),
                center = Offset(centerX - 6f - spread, groundY - 1.5f - p * 3.5f)
            )
            drawCircle(
                color = palette.outlineMuted.copy(alpha = dustAlpha),
                radius = 2.2f * (1f - p * 0.4f),
                center = Offset(centerX + 5f + spread * 0.7f, groundY - 1.5f - p * 2.8f)
            )
        }
        if (posture == StudentVisualPosture.SLIDING) {
            drawLine(
                color = palette.outlineMuted.copy(alpha = 0.55f),
                start = Offset(centerX - 18f, groundY - 1.2f),
                end = Offset(centerX - 4f, groundY - 1.2f),
                strokeWidth = 1.4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.accent.copy(alpha = 0.45f),
                start = Offset(centerX - 24f, groundY - 3.6f),
                end = Offset(centerX - 10f, groundY - 3.6f),
                strokeWidth = 1.1f,
                cap = StrokeCap.Round
            )
        }
    }

    // 3. Collision highlight ring on impact
    if (visual.collisionFlashAlpha > 0.01f) {
        drawCircle(
            color = palette.accent.copy(alpha = 0.28f * visual.collisionFlashAlpha),
            radius = 22f + (1f - visual.collisionFlashAlpha) * 6f,
            center = Offset(centerX + visual.collisionRecoilX, y - 22f),
            style = Stroke(width = 2.0f)
        )
    }

    // 4. Apply squash-stretch & kinetic crash recoil anchored cleanly at feet (centerX, y)
    val squashY = visual.squashStretchY
    val squashX = if (squashY > 0.01f) 1f / sqrt(squashY) else 1f
    val pivot = Offset(centerX, y)

    withTransform({
        translate(left = visual.collisionRecoilX, top = 0f)
        rotate(degrees = visual.collisionTumbleDeg, pivot = pivot)
        scale(scaleX = squashX, scaleY = squashY, pivot = pivot)
    }) {
        drawMorningRushStudentBody(
            centerX = centerX,
            y = y,
            visual = visual,
            palette = palette
        )
    }
}

private fun DrawScope.drawMorningRushStudentBody(
    centerX: Float,
    y: Float,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val posture = visual.posture
    val torsoShiftY = visual.landingSettleVu - visual.bodyBobVu
    val lean = visual.forwardLeanVu

    if (posture == StudentVisualPosture.SLIDING) {
        drawSlidingStudentPose(centerX = centerX, y = y, visual = visual, palette = palette)
        return
    }

    // Standard upright / jumping / ready / game_over anchors
    val hipX = centerX - 0.5f
    val hipY = y - 16.5f + torsoShiftY
    val shoulderX = centerX + 0.5f + lean * 0.7f
    val shoulderY = y - 31.5f + torsoShiftY
    val headX = shoulderX + 2.2f + lean * 0.25f
    val headY = shoulderY - 7.4f // Head top = y - 44.5f when standing

    val stride = visual.stridePhaseRad.toDouble()
    val sinS = sin(stride).toFloat()
    val cosS = cos(stride).toFloat()

    val backKnee: Offset
    val backFoot: Offset
    val frontKnee: Offset
    val frontFoot: Offset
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
            val frontLift = (-cosS).coerceAtLeast(0f) * 4.5f
            val backLift = (cosS).coerceAtLeast(0f) * 4.5f

            val fSwing = sinS * 7.5f
            val bSwing = -sinS * 7.5f

            frontKnee = Offset(hipX + 2.0f + fSwing * 0.65f, hipY + 7.5f - frontLift * 0.55f)
            frontFoot = Offset(hipX + 1.0f + fSwing, y - 1.5f - frontLift)

            backKnee = Offset(hipX + 1.0f + bSwing * 0.65f, hipY + 7.5f - backLift * 0.55f)
            backFoot = Offset(hipX + 0.0f + bSwing, y - 1.5f - backLift)

            val fArmSwing = -sinS * 5.2f
            val bArmSwing = sinS * 5.2f

            frontElbow = Offset(shoulderX + 1.5f + fArmSwing * 0.7f, shoulderY + 6.8f)
            frontHand = Offset(shoulderX + 5.8f + fArmSwing, shoulderY + 3.8f)

            backElbow = Offset(shoulderX - 1.5f + bArmSwing * 0.7f, shoulderY + 6.8f)
            backHand = Offset(shoulderX + 2.2f + bArmSwing, shoulderY + 4.6f)
        }
        StudentVisualPosture.JUMP_ASCEND -> {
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
            frontKnee = Offset(hipX + 3.2f, y - 8.5f)
            frontFoot = Offset(hipX + 4.5f, y - 1.5f)
            backKnee = Offset(hipX - 2.8f, y - 8.5f)
            backFoot = Offset(hipX - 4.5f, y - 1.5f)

            frontElbow = Offset(shoulderX + 4.5f, shoulderY + 4.0f)
            frontHand = Offset(shoulderX + 7.8f, shoulderY + 0.5f)
            backElbow = Offset(shoulderX - 5.0f, shoulderY + 4.5f)
            backHand = Offset(shoulderX - 7.5f, shoulderY + 1.5f)
        }
        StudentVisualPosture.SLIDING -> error("Handled above")
    }

    // 1. Trailing scarf behind collar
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
    drawPath(path = scarfPath, color = palette.accent, style = Stroke(width = 2.2f, cap = StrokeCap.Round))

    // 2. Back arm & back leg
    drawLine(palette.backLimb, Offset(shoulderX - 0.5f, shoulderY + 2f), backElbow, strokeWidth = 3.0f, cap = StrokeCap.Round)
    drawLine(palette.backLimb, backElbow, backHand, strokeWidth = 2.8f, cap = StrokeCap.Round)
    drawLine(palette.backLimb, Offset(hipX - 0.5f, hipY), backKnee, strokeWidth = 3.6f, cap = StrokeCap.Round)
    drawLine(palette.backLimb, backKnee, backFoot, strokeWidth = 3.4f, cap = StrokeCap.Round)
    drawStudentShoe(foot = backFoot, fillColor = palette.fillPrimary, outlineColor = palette.outline, accentTrim = false)

    // 3. School backpack
    val packX = shoulderX - 11.8f
    val packY = shoulderY - 0.5f + visual.backpackBounceVu
    val packW = 9.5f
    val packH = 14.5f
    val handlePath = Path().apply {
        moveTo(packX + 2.5f, packY)
        lineTo(packX + 2.5f, packY - 2.6f)
        lineTo(packX + 6.5f, packY - 2.6f)
        lineTo(packX + 6.5f, packY)
    }
    drawPath(handlePath, color = palette.outline, style = Stroke(width = 1.4f, join = StrokeJoin.Round))
    drawRoundRect(color = palette.accent, topLeft = Offset(packX, packY), size = Size(packW, packH), cornerRadius = CornerRadius(2.4f, 2.4f))
    drawRoundRect(color = palette.fillPrimary, topLeft = Offset(packX + 1.4f, packY + 7.2f), size = Size(packW - 3.0f, 5.4f), cornerRadius = CornerRadius(1.2f, 1.2f))
    drawRoundRect(color = palette.outline, topLeft = Offset(packX + 1.4f, packY + 7.2f), size = Size(packW - 3.0f, 5.4f), cornerRadius = CornerRadius(1.2f, 1.2f), style = Stroke(width = MorningRushStrokes.DETAIL))
    drawRoundRect(color = palette.outline, topLeft = Offset(packX, packY), size = Size(packW, packH), cornerRadius = CornerRadius(2.4f, 2.4f), style = Stroke(width = MorningRushStrokes.CHARACTER))

    // 4. Front leg & sneaker
    drawLine(palette.outline, Offset(hipX + 1.2f, hipY), frontKnee, strokeWidth = 3.8f, cap = StrokeCap.Round)
    drawLine(palette.outline, frontKnee, frontFoot, strokeWidth = 3.6f, cap = StrokeCap.Round)
    drawStudentShoe(foot = frontFoot, fillColor = palette.accent, outlineColor = palette.outline, accentTrim = true)

    // 5. School jacket torso & strap
    val torsoPath = Path().apply {
        moveTo(shoulderX - 3.2f, shoulderY - 0.5f)
        lineTo(shoulderX + 5.2f, shoulderY + 0.5f)
        lineTo(hipX + 4.4f, hipY + 1.2f)
        lineTo(hipX - 4.0f, hipY + 1.2f)
        close()
    }
    drawPath(torsoPath, color = palette.outline)
    val collarPath = Path().apply {
        moveTo(shoulderX + 0.8f, shoulderY + 0.2f)
        lineTo(shoulderX + 4.6f, shoulderY + 0.6f)
        lineTo(shoulderX + 2.8f, shoulderY + 5.2f)
        close()
    }
    drawPath(collarPath, color = palette.fillPrimary)
    drawLine(color = palette.accent, start = Offset(shoulderX - 1.2f, shoulderY + 0.8f), end = Offset(hipX - 1.8f, hipY - 1.0f), strokeWidth = 1.9f, cap = StrokeCap.Round)

    // 6. Front bent arm & hand
    drawLine(palette.outline, Offset(shoulderX + 2.0f, shoulderY + 2.5f), frontElbow, strokeWidth = 3.1f, cap = StrokeCap.Round)
    drawLine(palette.outline, frontElbow, frontHand, strokeWidth = 2.9f, cap = StrokeCap.Round)
    drawCircle(color = palette.fillPrimary, radius = 1.9f, center = frontHand)
    drawCircle(color = palette.outline, radius = 1.9f, center = frontHand, style = Stroke(width = 1.3f))

    // 7. Student head & hair
    val headRadius = 5.6f
    drawCircle(color = palette.fillPrimary, radius = headRadius, center = Offset(headX, headY))
    drawCircle(color = palette.outline, radius = headRadius, center = Offset(headX, headY), style = Stroke(width = MorningRushStrokes.CHARACTER))
    drawArc(
        color = palette.outline,
        startAngle = 152f,
        sweepAngle = 212f,
        useCenter = true,
        topLeft = Offset(headX - headRadius - 0.5f, headY - headRadius - 0.8f),
        size = Size(headRadius * 2f + 0.6f, headRadius * 2f)
    )

    if (posture == StudentVisualPosture.GAME_OVER) {
        drawCircle(color = palette.outline, radius = 1.15f, center = Offset(headX + 2.4f, headY - 0.2f))
        drawLine(color = palette.accent, start = Offset(headX + 0.5f, headY - 10.5f), end = Offset(headX + 0.5f, headY - 15.2f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawCircle(color = palette.accent, radius = 1.0f, center = Offset(headX + 0.5f, headY - 8.2f))
    } else {
        drawCircle(color = palette.outline, radius = 1.0f, center = Offset(headX + 2.5f, headY - 0.2f))
    }
}

/**
 * Compact baseball-slide pose keeping visual top strictly beneath [ObstacleFamily.LOW_PAPER_AIRPLANE] (`142f`).
 */
private fun DrawScope.drawSlidingStudentPose(
    centerX: Float,
    y: Float,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val hip = Offset(centerX - 3.5f, y - 5.2f)
    val shoulder = Offset(centerX + 3.2f, y - 13.8f)
    val headCenter = Offset(shoulder.x + 2.4f, y - 20.5f) // top ~ y - 25.8 = 146.2 > 142f

    // Scarf streaming straight back
    val wave = if (visual.reducedMotion) 0f else sin((visual.totalTravelVu * 0.35f).toDouble()).toFloat() * 1.4f
    val scarf = Path().apply {
        moveTo(shoulder.x - 1f, shoulder.y + 0.5f)
        quadraticTo(shoulder.x - 9f, shoulder.y - 1f + wave * 0.4f, shoulder.x - 18f, shoulder.y + 0.5f + wave)
    }
    drawPath(scarf, color = palette.accent, style = Stroke(width = 2.1f, cap = StrokeCap.Round))

    // Back bent leg tucked beneath body
    val backKnee = Offset(hip.x - 4.5f, y - 2.6f)
    val backFoot = Offset(hip.x - 9.2f, y - 1.6f)
    drawLine(palette.backLimb, hip, backKnee, strokeWidth = 3.4f, cap = StrokeCap.Round)
    drawLine(palette.backLimb, backKnee, backFoot, strokeWidth = 3.2f, cap = StrokeCap.Round)
    drawStudentShoe(foot = backFoot, fillColor = palette.fillPrimary, outlineColor = palette.outline, accentTrim = false)

    // Low tucked backpack on upper back
    val packTopLeft = Offset(hip.x - 9.5f, shoulder.y - 1.0f)
    drawRoundRect(color = palette.accent, topLeft = packTopLeft, size = Size(10f, 9f), cornerRadius = CornerRadius(2.2f, 2.2f))
    drawRoundRect(color = palette.outline, topLeft = packTopLeft, size = Size(10f, 9f), cornerRadius = CornerRadius(2.2f, 2.2f), style = Stroke(width = MorningRushStrokes.CHARACTER))

    // Front extended sliding leg forward
    val frontKnee = Offset(hip.x + 7.5f, y - 3.6f)
    val frontFoot = Offset(hip.x + 14.5f, y - 2.0f)
    drawLine(palette.outline, hip, frontKnee, strokeWidth = 3.8f, cap = StrokeCap.Round)
    drawLine(palette.outline, frontKnee, frontFoot, strokeWidth = 3.6f, cap = StrokeCap.Round)
    drawStudentShoe(foot = frontFoot, fillColor = palette.accent, outlineColor = palette.outline, accentTrim = true)

    // Compact reclined torso
    val torsoPath = Path().apply {
        moveTo(shoulder.x - 3f, shoulder.y)
        lineTo(shoulder.x + 4.5f, shoulder.y + 1.2f)
        lineTo(hip.x + 4f, hip.y + 1f)
        lineTo(hip.x - 4f, hip.y + 0.5f)
        close()
    }
    drawPath(torsoPath, color = palette.outline)

    // Trailing arm balancing slide
    val hand = Offset(hip.x - 7.5f, shoulder.y + 6.5f)
    drawLine(palette.outline, Offset(shoulder.x, shoulder.y + 2f), hand, strokeWidth = 2.8f, cap = StrokeCap.Round)
    drawCircle(color = palette.fillPrimary, radius = 1.8f, center = hand)
    drawCircle(color = palette.outline, radius = 1.8f, center = hand, style = Stroke(width = 1.2f))

    // Head tucked forward
    val headR = 5.2f
    drawCircle(color = palette.fillPrimary, radius = headR, center = headCenter)
    drawCircle(color = palette.outline, radius = headR, center = headCenter, style = Stroke(width = MorningRushStrokes.CHARACTER))
    drawArc(
        color = palette.outline,
        startAngle = 152f,
        sweepAngle = 212f,
        useCenter = true,
        topLeft = Offset(headCenter.x - headR - 0.5f, headCenter.y - headR - 0.6f),
        size = Size(headR * 2f + 0.5f, headR * 2f)
    )
    drawCircle(color = palette.outline, radius = 1.0f, center = Offset(headCenter.x + 2.2f, headCenter.y))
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
 * Draws close-call ink micro-callout and 100m milestone stamp banner inside canvas bounds.
 */
private fun DrawScope.drawKineticFeedbackCues(
    playerX: Float,
    playerY: Float,
    virtualW: Float,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette,
    stampPaint: Paint
) {
    if (visual.notePickupAlpha > 0.02f) {
        drawCircle(
            color = palette.accent.copy(alpha = 0.42f * visual.notePickupAlpha),
            radius = 12f + (1f - visual.notePickupAlpha) * 10f,
            center = Offset(playerX + 4f, playerY - 22f),
            style = Stroke(width = 1.5f)
        )
    }

    if (visual.closeCallAlpha > 0.04f) {
        stampPaint.color = android.graphics.Color.argb(
            (visual.closeCallAlpha * 235).toInt().coerceIn(0, 255),
            (palette.accent.red * 255).toInt(),
            (palette.accent.green * 255).toInt(),
            (palette.accent.blue * 255).toInt()
        )
        drawContext.canvas.nativeCanvas.drawText(
            "CLOSE!",
            playerX + 18f,
            (playerY - 46f).coerceAtLeast(38f),
            stampPaint
        )
    }

    if (visual.milestoneMeters > 0 && visual.milestoneAlpha > 0.04f) {
        val label = "${visual.milestoneMeters}m!"
        val textW = stampPaint.measureText(label)
        val badgeW = textW + 14f
        val badgeH = 16f
        val badgeX = virtualW - badgeW - 12f
        val badgeY = 10f
        val alpha = visual.milestoneAlpha.coerceIn(0f, 1f)

        drawRoundRect(
            color = palette.accentSoft.copy(alpha = alpha),
            topLeft = Offset(badgeX, badgeY),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = palette.accent.copy(alpha = alpha),
            topLeft = Offset(badgeX, badgeY),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.15f)
        )
        stampPaint.color = android.graphics.Color.argb(
            (alpha * 255).toInt().coerceIn(0, 255),
            (palette.accent.red * 255).toInt(),
            (palette.accent.green * 255).toInt(),
            (palette.accent.blue * 255).toInt()
        )
        drawContext.canvas.nativeCanvas.drawText(label, badgeX + 7f, badgeY + 11f, stampPaint)
    }
}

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
        ObstacleFamily.PAPER_AIRPLANE -> drawPaperAirplane(x, y, w, h, isLowSweep = false, visual = visual, palette = palette)
        ObstacleFamily.LOW_PAPER_AIRPLANE -> drawPaperAirplane(x, y, w, h, isLowSweep = true, visual = visual, palette = palette)
    }
}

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

    drawPath(bumpPath, color = palette.fillPrimary)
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

    drawPath(bumpPath, color = palette.outline, style = Stroke(width = MorningRushStrokes.OBSTACLE, join = StrokeJoin.Round))
    drawLine(
        color = palette.outline,
        start = Offset(x - 1.5f, y),
        end = Offset(x + w + 1.5f, y),
        strokeWidth = MorningRushStrokes.ROAD_HORIZON,
        cap = StrokeCap.Round
    )
}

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

    drawLine(
        color = palette.outlineMuted.copy(alpha = 0.5f),
        start = Offset(x - 1f, y + 0.8f),
        end = Offset(x + w + 1f, y + 0.8f),
        strokeWidth = 1.6f,
        cap = StrokeCap.Round
    )

    val pageBlock = Path().apply {
        moveTo(x + spineW - 1f, coverFrontY)
        lineTo(x + w - 1f, coverFrontY - 1.5f)
        lineTo(x + w - 2.5f, y)
        lineTo(x + spineW - 1f, y)
        close()
    }
    drawPath(pageBlock, color = palette.fillPrimary)
    drawPath(pageBlock, color = palette.outline, style = Stroke(width = MorningRushStrokes.DETAIL, join = StrokeJoin.Round))
    drawLine(color = palette.outlineMuted.copy(alpha = 0.7f), start = Offset(x + spineW + 1f, y - 4.4f), end = Offset(x + w - 3.5f, y - 5.2f), strokeWidth = 0.9f)
    drawLine(color = palette.outlineMuted.copy(alpha = 0.7f), start = Offset(x + spineW + 1f, y - 2.2f), end = Offset(x + w - 3.5f, y - 2.8f), strokeWidth = 0.9f)

    val spinePath = Path().apply {
        moveTo(x + 1.5f, coverBackY + 4.5f)
        lineTo(x + spineW, coverFrontY)
        lineTo(x + spineW, y)
        lineTo(x + 1.5f, y)
        quadraticTo(x, y - 3.0f, x + 1.5f, coverBackY + 4.5f)
        close()
    }
    drawPath(spinePath, color = palette.outline)

    val topCover = Path().apply {
        moveTo(x + 1.5f, coverBackY + 4.5f)
        lineTo(x + w - 9.5f, coverBackY)
        lineTo(x + w, coverFrontY - 1.5f)
        lineTo(x + spineW, coverFrontY)
        close()
    }
    drawPath(topCover, color = palette.fillSecondary)

    val accentBand = Path().apply {
        moveTo(x + w - 19.5f, coverBackY + 1.4f)
        lineTo(x + w - 13.0f, coverBackY + 0.5f)
        lineTo(x + w - 6.0f, coverFrontY - 1.1f)
        lineTo(x + w - 12.5f, coverFrontY - 0.6f)
        close()
    }
    drawPath(accentBand, color = palette.accent)

    drawLine(color = palette.outline.copy(alpha = 0.75f), start = Offset(x + 11f, coverBackY + 6.0f), end = Offset(x + 23f, coverBackY + 4.6f), strokeWidth = 1.2f, cap = StrokeCap.Round)
    drawPath(topCover, color = palette.outline, style = Stroke(width = MorningRushStrokes.OBSTACLE, join = StrokeJoin.Round))
    drawLine(color = palette.outline, start = Offset(x + 1.5f, y), end = Offset(x + w - 2.0f, y), strokeWidth = MorningRushStrokes.OBSTACLE, cap = StrokeCap.Round)
}

private fun DrawScope.drawPaperAirplane(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    isLowSweep: Boolean,
    visual: MorningRushVisualFrame,
    palette: MorningRushPalette
) {
    val top = y - h
    val nose = Offset(x, top + h * 0.48f)
    val upperTail = Offset(x + w, top)
    val creaseTail = Offset(x + w * 0.84f, top + h * 0.56f)
    val lowerKeel = Offset(x + w * 0.68f, y)
    val innerTuck = Offset(x + w * 0.72f, top + h * 0.64f)

    // Slipstream lines (accented on low-sweep head-height dart so "slide!" is unmistakable)
    val streamOffset = if (visual.reducedMotion) 0f else (visual.roadDashOffsetVu % 12f) * 0.25f
    val streamColor = if (isLowSweep) palette.accent.copy(alpha = 0.68f) else palette.outlineMuted.copy(alpha = 0.45f)
    drawLine(
        color = streamColor,
        start = Offset(x + w + 3.5f + streamOffset, top + 3.5f),
        end = Offset(x + w + (if (isLowSweep) 14.5f else 10.5f) + streamOffset, top + 3.5f),
        strokeWidth = if (isLowSweep) 1.3f else MorningRushStrokes.SUBTLE,
        cap = StrokeCap.Round
    )
    drawLine(
        color = if (isLowSweep) palette.accent.copy(alpha = 0.45f) else palette.outlineMuted.copy(alpha = 0.30f),
        start = Offset(x + w + 5.0f, top + h * 0.68f),
        end = Offset(x + w + 11.5f, top + h * 0.68f),
        strokeWidth = MorningRushStrokes.SUBTLE,
        cap = StrokeCap.Round
    )

    val keelPath = Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(creaseTail.x, creaseTail.y)
        lineTo(lowerKeel.x, lowerKeel.y)
        close()
    }
    drawPath(keelPath, color = palette.fillShaded)
    drawPath(keelPath, color = palette.outline, style = Stroke(width = MorningRushStrokes.DETAIL, join = StrokeJoin.Round))

    val upperWing = Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(upperTail.x, upperTail.y)
        lineTo(creaseTail.x, creaseTail.y)
        close()
    }
    drawPath(upperWing, color = if (isLowSweep) palette.accentSoft else palette.fillPrimary)

    // Wingtip accent line
    drawLine(
        color = palette.accent,
        start = Offset(nose.x + 3.5f, nose.y - 1.5f),
        end = Offset(upperTail.x - 3.0f, upperTail.y + 1.4f),
        strokeWidth = if (isLowSweep) 2.1f else 1.6f,
        cap = StrokeCap.Round
    )

    drawPath(upperWing, color = palette.outline, style = Stroke(width = MorningRushStrokes.OBSTACLE, join = StrokeJoin.Round))
    drawLine(color = palette.outline, start = nose, end = innerTuck, strokeWidth = MorningRushStrokes.DETAIL, cap = StrokeCap.Round)
}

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
