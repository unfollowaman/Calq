package com.example.game

/**
 * High-level gameplay states for Morning Rush — Late Student Runner.
 */
enum class MorningRushGameState {
    /** Waiting to begin; no obstacle motion or distance accumulation. */
    READY,
    /** Active endless run. */
    RUNNING,
    /** Safely suspended (e.g., app moved to background); freezes all simulation and timers. */
    PAUSED,
    /** Collision occurred; simulation stopped until restarted. */
    GAME_OVER
}

/**
 * Progressive difficulty stages driven by active gameplay distance.
 */
enum class MorningRushStage(
    val minDistanceMeters: Float,
    val reactionMarginSeconds: Float
) {
    /** Stage 1: Speed breakers only, low speed, generous spacing. */
    LEARNING(minDistanceMeters = 0f, reactionMarginSeconds = 0.65f),

    /** Stage 2: Introduces wider fallen schoolbooks alongside speed breakers. */
    GROUND_VARIATION(minDistanceMeters = 60f, reactionMarginSeconds = 0.55f),

    /** Stage 3: Introduces airborne paper airplanes (high & low variants). */
    AIRBORNE_VARIATION(minDistanceMeters = 150f, reactionMarginSeconds = 0.46f),

    /** Stage 4: All four obstacle families eligible with controlled spacing and speed ceiling. */
    ENDLESS_PROGRESSION(minDistanceMeters = 260f, reactionMarginSeconds = 0.36f);

    companion object {
        fun forDistance(distanceMeters: Float): MorningRushStage = when {
            distanceMeters >= ENDLESS_PROGRESSION.minDistanceMeters -> ENDLESS_PROGRESSION
            distanceMeters >= AIRBORNE_VARIATION.minDistanceMeters -> AIRBORNE_VARIATION
            distanceMeters >= GROUND_VARIATION.minDistanceMeters -> GROUND_VARIATION
            else -> LEARNING
        }
    }
}

/**
 * Distinct obstacle families in Morning Rush.
 */
enum class ObstacleFamily(
    val requiresJump: Boolean,
    val isAirborne: Boolean,
    val requiresDuck: Boolean = false
) {
    /** Introductory ground speed breaker — easy to clear with a jump. */
    SPEED_BREAKER(requiresJump = true, isAirborne = false, requiresDuck = false),

    /** Wider ground-level fallen schoolbook / pencil case — requires a jump. */
    FALLEN_SCHOOLBOOK(requiresJump = true, isAirborne = false, requiresDuck = false),

    /** High airborne flying paper airplane — safe to run underneath, collides if player jumps into it. */
    PAPER_AIRPLANE(requiresJump = false, isAirborne = true, requiresDuck = false),

    /** Low-sweeping paper airplane at head height — collides with standing/jumping players, cleared by sliding/ducking. */
    LOW_PAPER_AIRPLANE(requiresJump = false, isAirborne = true, requiresDuck = true)
}

/**
 * Axis-aligned collision bounds in virtual world coordinates (origin top-left, +Y downward).
 */
data class CollisionBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)

    fun intersects(other: CollisionBounds): Boolean =
        left < other.right &&
            right > other.left &&
            top < other.bottom &&
            bottom > other.top
}

/**
 * Declarative obstacle specification separating artwork footprint from gameplay collision bounds.
 */
data class ObstacleSpec(
    val family: ObstacleFamily,
    val visualWidth: Float,
    val visualHeight: Float,
    val bottomY: Float,
    val collisionInsetLeft: Float,
    val collisionInsetTop: Float,
    val collisionInsetRight: Float,
    val collisionInsetBottom: Float
) {
    val collisionWidth: Float get() = visualWidth - collisionInsetLeft - collisionInsetRight
    val collisionHeight: Float get() = visualHeight - collisionInsetTop - collisionInsetBottom

    fun collisionBoundsAt(x: Float): CollisionBounds = CollisionBounds(
        left = x + collisionInsetLeft,
        top = bottomY - visualHeight + collisionInsetTop,
        right = x + visualWidth - collisionInsetRight,
        bottom = bottomY - collisionInsetBottom
    )
}

/**
 * Live obstacle instance updated in-place to avoid per-frame object allocations.
 */
class ActiveObstacle(
    val id: Long,
    val spec: ObstacleSpec,
    var x: Float
) {
    val family: ObstacleFamily get() = spec.family
    val visualWidth: Float get() = spec.visualWidth
    val visualHeight: Float get() = spec.visualHeight
    val bottomY: Float get() = spec.bottomY

    var evaluatedCloseCall: Boolean = false

    fun collisionBounds(): CollisionBounds = spec.collisionBoundsAt(x)

    fun isOffScreen(cullMargin: Float = 28f): Boolean = x + visualWidth < -cullMargin
}

/**
 * Lightweight collectible study-note sheet placed along jump parabolas or slide corridors.
 */
class CollectibleNote(
    val id: Long,
    var x: Float,
    val y: Float,
    var collected: Boolean = false
) {
    fun collisionBounds(): CollisionBounds = CollisionBounds(
        left = x - 8f,
        top = y - 9f,
        right = x + 8f,
        bottom = y + 9f
    )

    fun isOffScreen(cullMargin: Float = 24f): Boolean = x < -cullMargin
}

/**
 * Mutable player physics state kept inside the simulation engine (no per-frame Compose allocations).
 */
class PlayerPhysicsState(
    var y: Float,
    var velocityY: Float = 0f,
    var onGround: Boolean = true,
    var isDucking: Boolean = false,
    var lastLandingImpactVelocity: Float = 0f,
    var wasFastFalling: Boolean = false
)

/**
 * Mutable two-axle suspension state for the lead school bus as it drives over grounded obstacles.
 * Positive [rearWheelLift] / [frontWheelLift] lifts a tire upward onto a bump crest.
 * [chassisRearY] / [chassisFrontY] track sprung body offsets relative to flat rest (negative = up).
 */
class BusPhysicsState(
    var rearWheelLift: Float = 0f,
    var frontWheelLift: Float = 0f,
    var chassisRearY: Float = 0f,
    var chassisFrontY: Float = 0f,
    var chassisRearVy: Float = 0f,
    var chassisFrontVy: Float = 0f
) {
    val bodyOffsetY: Float get() = (chassisRearY + chassisFrontY) * 0.5f

    fun pitchDegrees(wheelbase: Float): Float {
        if (wheelbase <= 1f) return 0f
        return (kotlin.math.atan2((chassisFrontY - chassisRearY).toDouble(), wheelbase.toDouble()) *
            (180.0 / kotlin.math.PI)).toFloat()
    }

    fun reset() {
        rearWheelLift = 0f
        frontWheelLift = 0f
        chassisRearY = 0f
        chassisFrontY = 0f
        chassisRearVy = 0f
        chassisFrontVy = 0f
    }
}

/**
 * Lightweight HUD snapshot emitted only when discrete UI values change.
 */
data class MorningRushHudState(
    val gameState: MorningRushGameState = MorningRushGameState.READY,
    val distanceMeters: Int = 0,
    val highScoreMeters: Int = 0,
    val stage: MorningRushStage = MorningRushStage.LEARNING,
    val sessionId: Long = 0L,
    val notesCollected: Int = 0,
    val activeMilestoneMeters: Int = 0,
    val closeCallCount: Int = 0,
    val isDucking: Boolean = false
)
