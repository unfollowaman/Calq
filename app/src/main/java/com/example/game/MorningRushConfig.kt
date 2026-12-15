package com.example.game

/**
 * Centralized, easily tunable gameplay configuration for Morning Rush — Late Student Runner.
 *
 * All coordinates are expressed in virtual scene units (390 × 216), and all velocities and
 * accelerations are expressed per real second so simulation behaviour is frame-rate independent.
 */
data class MorningRushConfig(
    // Virtual world geometry (matches existing 390:216 scene canvas)
    val worldWidth: Float = 390f,
    val worldHeight: Float = 216f,
    val groundY: Float = 172f,
    val playerX: Float = 54f,

    // Player collision bounds (inset inside visible student illustration so cosmetic edges never cause false hits)
    val playerCollisionOffsetX: Float = -5f,
    val playerCollisionWidth: Float = 18f,
    val playerCollisionHeight: Float = 40f,

    // Player vertical jump physics (consistent height ~71.3vu and airtime ~0.588s at all running speeds)
    val jumpVelocity: Float = -485f,
    val gravity: Float = 1650f,

    // Speed progression curve (smooth ease-out from initialSpeed to hard maxSpeed ceiling)
    val initialSpeed: Float = 235f,
    val maxSpeed: Float = 415f,
    val maxSpeedDistanceMeters: Float = 750f,

    // Distance scaling: virtual horizontal units -> gameplay meters
    val metersPerVirtualUnit: Float = 0.030f,

    // Obstacle spawning & fairness controls
    val spawnLeadX: Float = 28f,
    val firstObstacleDelayX: Float = 70f,
    val maxConsecutiveSameObstacle: Int = 2,
    val postJumpToAirExtraSeconds: Float = 0.24f,
    val postAirToJumpExtraSeconds: Float = 0.14f,
    val maxGapVarianceRatio: Float = 0.42f,
    val minGapVarianceRatio: Float = 0.26f,
    val endlessMinReactionSeconds: Float = 0.34f,

    // Frame-time stability & anti-tunneling sub-stepping
    val maxFrameDeltaSeconds: Float = 0.050f,
    val physicsSubStepSeconds: Float = 0.016f,

    // Obstacle family definitions (distinct dimensions and tightened collision bounds)
    val obstacleSpecs: Map<ObstacleFamily, ObstacleSpec> = defaultObstacleSpecs(groundY = 172f)
) {
    /** Total airborne duration of a full jump in seconds: T = 2 * |v0| / g. */
    val jumpAirTimeSeconds: Float
        get() = (2f * -jumpVelocity) / gravity

    /** Peak jump height above ground in virtual units: H = v0^2 / (2 * g). */
    val jumpPeakHeight: Float
        get() = (jumpVelocity * jumpVelocity) / (2f * gravity)

    fun specFor(family: ObstacleFamily): ObstacleSpec =
        requireNotNull(obstacleSpecs[family]) { "Missing ObstacleSpec for $family" }

    /**
     * Smooth ease-out quadratic speed curve from [initialSpeed] up to [maxSpeed].
     * Never drops below [initialSpeed] and never exceeds [maxSpeed].
     */
    fun speedAtDistance(distanceMeters: Float): Float {
        if (distanceMeters <= 0f) return initialSpeed
        val progress = (distanceMeters / maxSpeedDistanceMeters).coerceIn(0f, 1f)
        val eased = 1f - (1f - progress) * (1f - progress)
        return (initialSpeed + (maxSpeed - initialSpeed) * eased).coerceIn(initialSpeed, maxSpeed)
    }

    /**
     * Reaction-time margin shrinks smoothly with stage/distance while staying strictly above
     * [endlessMinReactionSeconds] so high-speed runs remain fair and playable.
     */
    fun reactionMarginSeconds(stage: MorningRushStage, distanceMeters: Float): Float {
        if (stage != MorningRushStage.ENDLESS_PROGRESSION) {
            return stage.reactionMarginSeconds
        }
        val extraDist = (distanceMeters - MorningRushStage.ENDLESS_PROGRESSION.minDistanceMeters).coerceAtLeast(0f)
        val progress = (extraDist / 600f).coerceIn(0f, 1f)
        val start = MorningRushStage.ENDLESS_PROGRESSION.reactionMarginSeconds
        return (start - (start - endlessMinReactionSeconds) * progress)
            .coerceAtLeast(endlessMinReactionSeconds)
    }

    companion object {
        fun defaultObstacleSpecs(groundY: Float = 172f): Map<ObstacleFamily, ObstacleSpec> = mapOf(
            // A. Speed breaker: low, narrow introductory ground obstacle
            ObstacleFamily.SPEED_BREAKER to ObstacleSpec(
                family = ObstacleFamily.SPEED_BREAKER,
                visualWidth = 34f,
                visualHeight = 14f,
                bottomY = groundY,
                collisionInsetLeft = 5f,
                collisionInsetTop = 3f,
                collisionInsetRight = 5f,
                collisionInsetBottom = 0f
            ),
            // B. Fallen schoolbook / pencil case: ground obstacle with wider collision profile
            ObstacleFamily.FALLEN_SCHOOLBOOK to ObstacleSpec(
                family = ObstacleFamily.FALLEN_SCHOOLBOOK,
                visualWidth = 48f,
                visualHeight = 18f,
                bottomY = groundY,
                collisionInsetLeft = 4f,
                collisionInsetTop = 3f,
                collisionInsetRight = 4f,
                collisionInsetBottom = 0f
            ),
            // C. Flying paper airplane: airborne obstacle with 14vu guaranteed standing clearance underneath
            // Standing player top = groundY - 40 = 132; airplane collision bottom = groundY - 54 = 118.
            ObstacleFamily.PAPER_AIRPLANE to ObstacleSpec(
                family = ObstacleFamily.PAPER_AIRPLANE,
                visualWidth = 34f,
                visualHeight = 14f,
                bottomY = groundY - 52f,
                collisionInsetLeft = 4f,
                collisionInsetTop = 3f,
                collisionInsetRight = 4f,
                collisionInsetBottom = 2f
            )
        )
    }
}
