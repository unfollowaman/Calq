package com.example.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.game.BusPhysicsState
import com.example.game.MorningRushConfig
import com.example.game.MorningRushGameState
import com.example.game.PlayerPhysicsState
import com.example.ui.theme.CalqThemeColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cohesive minimalist 2D arcade palette for Morning Rush derived strictly from CALQ's theme tokens.
 * Includes paper dot-grid, layered parallax silhouettes, warm dawn sky glow, and collectible ink accents.
 */
@Immutable
data class MorningRushPalette(
    val stageBackground: Color,
    val stageDawnTint: Color,
    val paperDot: Color,
    val parallaxFar: Color,
    val parallaxMid: Color,
    val roadSurface: Color,
    val roadDash: Color,
    val outline: Color,
    val outlineMuted: Color,
    val fillPrimary: Color,
    val fillSecondary: Color,
    val fillShaded: Color,
    val accent: Color,
    val accentSoft: Color,
    val backLimb: Color,
    val busBody: Color,
    val busWindow: Color,
    val statusBadgeBg: Color,
    val statusBadgeBorder: Color,
    val statusBadgeText: Color
) {
    companion object {
        fun fromCalqColors(colors: CalqThemeColors): MorningRushPalette = if (colors.isDark) {
            MorningRushPalette(
                stageBackground = colors.surfaceContainerLowest,
                stageDawnTint = colors.accent.copy(alpha = 0.08f),
                paperDot = colors.onSurfaceVariant.copy(alpha = 0.14f),
                parallaxFar = colors.surfaceContainer,
                parallaxMid = colors.surfaceContainerHigh.copy(alpha = 0.72f),
                roadSurface = colors.surfaceContainerLow,
                roadDash = colors.onSurfaceVariant.copy(alpha = 0.65f),
                outline = colors.onSurface,
                outlineMuted = colors.onSurfaceVariant,
                fillPrimary = colors.surfaceContainer,
                fillSecondary = colors.surfaceContainerHigh,
                fillShaded = colors.surfaceContainerHighest,
                accent = colors.accent,
                accentSoft = colors.accent.copy(alpha = 0.16f),
                backLimb = colors.onSurfaceVariant,
                busBody = colors.surfaceContainerLow,
                busWindow = colors.surfaceContainerLowest,
                statusBadgeBg = colors.surfaceContainerLow,
                statusBadgeBorder = colors.outlineVariant,
                statusBadgeText = colors.onSurface
            )
        } else {
            MorningRushPalette(
                stageBackground = colors.background,              // Warm cream #F8F6F2
                stageDawnTint = Color(0xFFFFD6BA).copy(alpha = 0.24f),
                paperDot = colors.outline.copy(alpha = 0.13f),
                parallaxFar = colors.surfaceContainer.copy(alpha = 0.85f),
                parallaxMid = colors.surfaceContainerHigh.copy(alpha = 0.90f),
                roadSurface = colors.surfaceContainerLow,         // Subtle warm asphalt #F3F0EA
                roadDash = colors.onSurfaceVariant.copy(alpha = 0.60f),
                outline = colors.onSurface,                       // Deep ink #111111
                outlineMuted = colors.onSurfaceVariant,           // Muted slate #5C5A56
                fillPrimary = colors.surfaceContainerLowest,      // Crisp paper white #FFFFFF
                fillSecondary = colors.surfaceContainer,          // Warm neutral #ECE8E0
                fillShaded = colors.surfaceContainerHigh,         // Soft fold shadow #E4DFD6
                accent = colors.accent,                           // Restrained CALQ red
                accentSoft = colors.primaryContainer,
                backLimb = colors.onSurfaceVariant,
                busBody = colors.surfaceContainerLow,
                busWindow = colors.surfaceContainerLowest,
                statusBadgeBg = colors.surfaceContainerLowest,
                statusBadgeBorder = colors.onSurface,
                statusBadgeText = colors.onSurface
            )
        }
    }
}

/**
 * Consistent line weights in virtual canvas units (390 × 216 space) so every character, obstacle,
 * and road detail shares unified graphic weight.
 */
object MorningRushStrokes {
    const val ROAD_HORIZON = 2.0f
    const val CHARACTER = 1.85f
    const val OBSTACLE = 1.75f
    const val BUS = 1.45f
    const val DETAIL = 1.25f
    const val SUBTLE = 1.05f
}

/**
 * Pure visual jump/running/slide posture phase computed from [PlayerPhysicsState] without modifying physics.
 */
enum class StudentVisualPosture {
    READY,
    RUNNING,
    SLIDING,
    JUMP_ASCEND,
    JUMP_APEX,
    JUMP_DESCEND,
    GAME_OVER
}

/**
 * Pure, immutable snapshot of visual animation parameters for the student, parallax layers,
 * collectibles, and kinetic impact cues.
 */
@Immutable
data class MorningRushVisualFrame(
    val posture: StudentVisualPosture,
    /** Continuous distance traveled in virtual units driving stride and parallax scroll. */
    val totalTravelVu: Float,
    /** Continuous stride phase in radians driven by actual distance traveled. */
    val stridePhaseRad: Float,
    /** Subtle vertical body bob in virtual units (0 when airborne, sliding, stationary, or reduced motion). */
    val bodyBobVu: Float,
    /** Subtle vertical backpack lag/bounce in virtual units (0 when reduced motion). */
    val backpackBounceVu: Float,
    /** Subtle forward lean offset of upper torso in virtual units. */
    val forwardLeanVu: Float,
    /** Brief landing settle compression in virtual units (0..2.8vu, 0 when reduced motion). */
    val landingSettleVu: Float,
    /** Subtle proportional squash-and-stretch factor on vertical axis (1.0f = neutral). */
    val squashStretchY: Float,
    /** Normalized landing dust progress in [0f, 1f] during initial landing frame window. */
    val landingDustProgress: Float,
    /** Continuous horizontal road dash scroll offset in [0, ROAD_DASH_PITCH). */
    val roadDashOffsetVu: Float,
    /** Bus wheel rotation angle in radians. */
    val busWheelAngleRad: Float,
    /** Vertical chassis offset in virtual units driven by two-axle bump suspension (negative = up). */
    val busBodyOffsetY: Float,
    /** Chassis pitch angle in degrees (negative = nose up, positive = nose down). */
    val busPitchDeg: Float,
    /** Rear tire upward travel over ground bumps in virtual units. */
    val busRearWheelLift: Float,
    /** Front tire upward travel over ground bumps in virtual units. */
    val busFrontWheelLift: Float,
    /** Normalized speed progression in [0f, 1f] from initialSpeed to maxSpeed. */
    val speedProgress: Float,
    /** Morning-to-bell sky glow progress in [0f, 1f] evolving slowly with distance. */
    val dawnProgress: Float,
    /** Collision feedback intensity in [0f, 1f] (decays smoothly after impact). */
    val collisionFlashAlpha: Float,
    /** Kinetic crash recoil horizontal shift (0 when not crashed or reduced motion). */
    val collisionRecoilX: Float,
    /** Kinetic crash recoil rotation in degrees. */
    val collisionTumbleDeg: Float,
    /** Remaining intensity [0f, 1f] of close-call indicator. */
    val closeCallAlpha: Float,
    /** Remaining intensity [0f, 1f] of note pickup ring. */
    val notePickupAlpha: Float,
    /** Active 100m milestone value (> 0 during stamp banner window). */
    val milestoneMeters: Int,
    /** Remaining intensity [0f, 1f] of milestone ink stamp. */
    val milestoneAlpha: Float,
    /** True when Android reduced-motion is active. */
    val reducedMotion: Boolean
) {
    companion object {
        const val ROAD_DASH_PITCH = 36f
        private const val STRIDE_CYCLE_VU = 46f
        private const val APEX_VELOCITY_THRESHOLD = 115f

        /**
         * Derives a deterministic visual animation frame from the read-only engine state.
         */
        fun compute(
            gameState: MorningRushGameState,
            player: PlayerPhysicsState,
            distanceMetersFloat: Float,
            config: MorningRushConfig,
            landingSettleProgress: Float,
            collisionFlashAlpha: Float,
            reducedMotion: Boolean,
            landingImpactVelocity: Float = player.lastLandingImpactVelocity,
            currentSpeed: Float = config.initialSpeed,
            gameOverElapsedSec: Float = 0f,
            closeCallTimerSec: Float = 0f,
            notePickupFlashSec: Float = 0f,
            milestoneMeters: Int = 0,
            milestoneTimerSec: Float = 0f,
            bus: BusPhysicsState = BusPhysicsState()
        ): MorningRushVisualFrame {
            val totalTravelVu = if (config.metersPerVirtualUnit > 0f) {
                (distanceMetersFloat / config.metersPerVirtualUnit).coerceAtLeast(0f)
            } else {
                0f
            }

            val posture = when (gameState) {
                MorningRushGameState.READY -> StudentVisualPosture.READY
                MorningRushGameState.GAME_OVER -> StudentVisualPosture.GAME_OVER
                MorningRushGameState.PAUSED,
                MorningRushGameState.RUNNING -> when {
                    player.onGround && player.isDucking -> StudentVisualPosture.SLIDING
                    player.onGround -> StudentVisualPosture.RUNNING
                    player.velocityY < -APEX_VELOCITY_THRESHOLD -> StudentVisualPosture.JUMP_ASCEND
                    player.velocityY > APEX_VELOCITY_THRESHOLD -> StudentVisualPosture.JUMP_DESCEND
                    else -> StudentVisualPosture.JUMP_APEX
                }
            }

            val rawPhase = ((totalTravelVu % STRIDE_CYCLE_VU) / STRIDE_CYCLE_VU) * (2f * PI.toFloat())
            val stridePhase = when (posture) {
                StudentVisualPosture.RUNNING -> rawPhase
                StudentVisualPosture.READY -> 0.55f
                else -> rawPhase
            }

            val bodyBob = if (posture == StudentVisualPosture.RUNNING && !reducedMotion) {
                abs(sin(stridePhase.toDouble())).toFloat() * 1.25f
            } else {
                0f
            }

            val backpackBounce = when {
                reducedMotion -> 0f
                posture == StudentVisualPosture.RUNNING -> {
                    ((1f - cos((stridePhase - 0.55f).toDouble()).toFloat()) * 0.65f).coerceIn(0f, 1.35f)
                }
                posture == StudentVisualPosture.JUMP_ASCEND -> 1.4f
                posture == StudentVisualPosture.JUMP_DESCEND -> -1.1f
                else -> 0f
            }

            val forwardLean = when (posture) {
                StudentVisualPosture.READY -> 0.8f
                StudentVisualPosture.RUNNING -> 2.2f
                StudentVisualPosture.SLIDING -> 4.0f
                StudentVisualPosture.JUMP_ASCEND -> 2.6f
                StudentVisualPosture.JUMP_APEX -> 1.8f
                StudentVisualPosture.JUMP_DESCEND -> 1.2f
                StudentVisualPosture.GAME_OVER -> -1.8f
            }

            val impactScale = (landingImpactVelocity / 620f).coerceIn(0.6f, 1.45f)
            val settleSine = sin(landingSettleProgress.coerceIn(0f, 1f) * PI.toFloat())
            val settleVu = if (reducedMotion || !player.onGround) {
                0f
            } else {
                (settleSine * 1.9f * impactScale).coerceIn(0f, 2.8f)
            }

            val squashY = when {
                reducedMotion -> 1f
                posture == StudentVisualPosture.JUMP_ASCEND -> 1.07f
                posture == StudentVisualPosture.JUMP_DESCEND && player.wasFastFalling -> 1.09f
                posture == StudentVisualPosture.SLIDING -> 0.96f
                settleSine > 0.01f && player.onGround -> 1f - (settleSine * 0.08f * impactScale).coerceAtMost(0.11f)
                else -> 1f
            }

            val speedSpan = (config.maxSpeed - config.initialSpeed).coerceAtLeast(1f)
            val speedProgress = ((currentSpeed - config.initialSpeed) / speedSpan).coerceIn(0f, 1f)
            val dawnProgress = (distanceMetersFloat / 500f).coerceIn(0f, 1f)

            val roadDashOffset = totalTravelVu % ROAD_DASH_PITCH
            val busWheelAngle = if (reducedMotion) 0f else (totalTravelVu / 6f)

            // Brief damped crash recoil over ~240ms
            val recoilT = if (gameState == MorningRushGameState.GAME_OVER && !reducedMotion) {
                (gameOverElapsedSec / 0.24f).coerceIn(0f, 1f)
            } else {
                0f
            }
            val easedRecoil = 1f - (1f - recoilT) * (1f - recoilT)
            val collisionRecoilX = if (gameState == MorningRushGameState.GAME_OVER && !reducedMotion) {
                -5.5f * easedRecoil
            } else {
                0f
            }
            val collisionTumbleDeg = if (gameState == MorningRushGameState.GAME_OVER && !reducedMotion) {
                -11f * easedRecoil
            } else {
                0f
            }

            val busBodyOffsetY = if (reducedMotion) 0f else bus.bodyOffsetY
            val busPitchDeg = if (reducedMotion) 0f else bus.pitchDegrees(config.busWheelbase)
            val busRearWheelLift = if (reducedMotion) 0f else bus.rearWheelLift
            val busFrontWheelLift = if (reducedMotion) 0f else bus.frontWheelLift

            return MorningRushVisualFrame(
                posture = posture,
                totalTravelVu = totalTravelVu,
                stridePhaseRad = stridePhase,
                bodyBobVu = bodyBob,
                backpackBounceVu = backpackBounce,
                forwardLeanVu = forwardLean,
                landingSettleVu = settleVu,
                squashStretchY = squashY,
                landingDustProgress = if (reducedMotion) 0f else landingSettleProgress.coerceIn(0f, 1f),
                roadDashOffsetVu = roadDashOffset,
                busWheelAngleRad = busWheelAngle,
                busBodyOffsetY = busBodyOffsetY,
                busPitchDeg = busPitchDeg,
                busRearWheelLift = busRearWheelLift,
                busFrontWheelLift = busFrontWheelLift,
                speedProgress = speedProgress,
                dawnProgress = dawnProgress,
                collisionFlashAlpha = if (reducedMotion) 0f else collisionFlashAlpha.coerceIn(0f, 1f),
                collisionRecoilX = collisionRecoilX,
                collisionTumbleDeg = collisionTumbleDeg,
                closeCallAlpha = if (reducedMotion) 0f else (closeCallTimerSec / 0.65f).coerceIn(0f, 1f),
                notePickupAlpha = if (reducedMotion) 0f else (notePickupFlashSec / 0.45f).coerceIn(0f, 1f),
                milestoneMeters = if (milestoneTimerSec > 0f) milestoneMeters else 0,
                milestoneAlpha = (milestoneTimerSec / 1.65f).coerceIn(0f, 1f),
                reducedMotion = reducedMotion
            )
        }
    }
}
