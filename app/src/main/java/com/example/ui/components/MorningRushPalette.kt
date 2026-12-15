package com.example.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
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
 * Preserves warm cream/off-white paper background, crisp deep-black outlines, and restrained red accents
 * in light mode while adapting cleanly to CALQ's dark theme.
 */
@Immutable
data class MorningRushPalette(
    val stageBackground: Color,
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
                stageBackground = colors.background,          // Warm cream #F8F6F2
                roadSurface = colors.surfaceContainerLow,     // Subtle warm asphalt #F3F0EA
                roadDash = colors.onSurfaceVariant.copy(alpha = 0.60f),
                outline = colors.onSurface,                   // Deep ink #111111
                outlineMuted = colors.onSurfaceVariant,       // Muted slate #5C5A56
                fillPrimary = colors.surfaceContainerLowest,  // Crisp paper white #FFFFFF
                fillSecondary = colors.surfaceContainer,      // Warm neutral #ECE8E0
                fillShaded = colors.surfaceContainerHigh,     // Soft fold shadow #E4DFD6
                accent = colors.accent,                       // Restrained CALQ red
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
 * Pure visual jump/running posture phase computed from [PlayerPhysicsState] without modifying physics.
 */
enum class StudentVisualPosture {
    READY,
    RUNNING,
    JUMP_ASCEND,
    JUMP_APEX,
    JUMP_DESCEND,
    GAME_OVER
}

/**
 * Pure, immutable snapshot of visual animation parameters for the student and environment.
 * Computed deterministically from engine telemetry + visual-only transition timers so tests can
 * validate posture transitions, reduced-motion clamping, and alignment with collision bounds.
 */
@Immutable
data class MorningRushVisualFrame(
    val posture: StudentVisualPosture,
    /** Continuous stride phase in radians driven by actual distance traveled. */
    val stridePhaseRad: Float,
    /** Subtle vertical body bob in virtual units (0 when airborne, stationary, or reduced motion). */
    val bodyBobVu: Float,
    /** Subtle vertical backpack lag/bounce in virtual units (0 when reduced motion). */
    val backpackBounceVu: Float,
    /** Subtle forward lean offset of upper torso in virtual units. */
    val forwardLeanVu: Float,
    /** Brief landing settle compression in virtual units (0..2.0vu, 0 when reduced motion). */
    val landingSettleVu: Float,
    /** Continuous horizontal road dash scroll offset in [0, ROAD_DASH_PITCH). */
    val roadDashOffsetVu: Float,
    /** Bus wheel rotation angle in radians. */
    val busWheelAngleRad: Float,
    /** Collision feedback intensity in [0f, 1f] (decays smoothly over 220ms after impact). */
    val collisionFlashAlpha: Float,
    /** True when Android reduced-motion is active (simplifies non-essential cosmetic oscillations). */
    val reducedMotion: Boolean
) {
    companion object {
        const val ROAD_DASH_PITCH = 36f
        private const val STRIDE_CYCLE_VU = 46f
        private const val APEX_VELOCITY_THRESHOLD = 115f

        /**
         * Derives a deterministic visual animation frame from the read-only engine state.
         * Never mutates simulation physics or collision geometry.
         */
        fun compute(
            gameState: MorningRushGameState,
            player: PlayerPhysicsState,
            distanceMetersFloat: Float,
            config: MorningRushConfig,
            landingSettleProgress: Float,
            collisionFlashAlpha: Float,
            reducedMotion: Boolean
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

            // Two subtle ground-contact bobs per full stride cycle, bounded to <= 1.25vu so posture feels grounded
            val bodyBob = if (posture == StudentVisualPosture.RUNNING && !reducedMotion) {
                abs(sin(stridePhase.toDouble())).toFloat() * 1.25f
            } else {
                0f
            }

            // Backpack lags slightly behind the stride cadence for natural weight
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
                StudentVisualPosture.RUNNING -> 2.0f
                StudentVisualPosture.JUMP_ASCEND -> 2.4f
                StudentVisualPosture.JUMP_APEX -> 1.8f
                StudentVisualPosture.JUMP_DESCEND -> 1.2f
                StudentVisualPosture.GAME_OVER -> -1.0f
            }

            val settleVu = if (reducedMotion || posture != StudentVisualPosture.RUNNING) {
                0f
            } else {
                (sin(landingSettleProgress.coerceIn(0f, 1f) * PI.toFloat()) * 1.9f).coerceIn(0f, 1.9f)
            }

            val roadDashOffset = totalTravelVu % ROAD_DASH_PITCH
            val busWheelAngle = if (reducedMotion) 0f else (totalTravelVu / 6f)

            return MorningRushVisualFrame(
                posture = posture,
                stridePhaseRad = stridePhase,
                bodyBobVu = bodyBob,
                backpackBounceVu = backpackBounce,
                forwardLeanVu = forwardLean,
                landingSettleVu = settleVu,
                roadDashOffsetVu = roadDashOffset,
                busWheelAngleRad = busWheelAngle,
                collisionFlashAlpha = if (reducedMotion) 0f else collisionFlashAlpha.coerceIn(0f, 1f),
                reducedMotion = reducedMotion
            )
        }
    }
}
