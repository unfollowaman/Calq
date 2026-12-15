package com.example.game

import kotlin.random.Random

/**
 * Decision emitted by [MorningRushObstacleSpawner] describing the next obstacle to place
 * and the exact safe horizontal gap (trailing edge of previous -> leading edge of next).
 */
data class ObstacleSpawnPlan(
    val spec: ObstacleSpec,
    val minSafeGap: Float,
    val selectedGap: Float
)

/**
 * Speed-aware, fairness-first obstacle generator inspired by Chrome Dino.
 *
 * Guarantees:
 * - Progression stage eligibility (Stage 1: Speed breaker; Stage 2: +Schoolbook; Stage 3: +Airplane; Stage 4: Endless).
 * - Purposeful first-appearance introduction when entering Stage 2 and Stage 3.
 * - Speed- and jump-duration-aware minimum spacing so the player can always land, react, and act.
 * - No unavoidable ground-to-airplane or airplane-to-ground traps.
 * - Repetition limit so identical obstacles do not spam continuously.
 * - Deterministic reproducibility when given a seeded [Random].
 */
class MorningRushObstacleSpawner(
    private val config: MorningRushConfig = MorningRushConfig(),
    private val randomFactory: () -> Random = { Random.Default }
) {
    private var random: Random = randomFactory()
    private var lastSpawnedFamily: ObstacleFamily? = null
    private var consecutiveSameCount: Int = 0
    private var introducedSchoolbook: Boolean = false
    private var introducedAirplane: Boolean = false

    fun reset() {
        random = randomFactory()
        lastSpawnedFamily = null
        consecutiveSameCount = 0
        introducedSchoolbook = false
        introducedAirplane = false
    }

    /**
     * Returns the obstacle families eligible for spawning at [stage].
     */
    fun eligibleFamilies(stage: MorningRushStage): List<ObstacleFamily> = when (stage) {
        MorningRushStage.LEARNING -> listOf(ObstacleFamily.SPEED_BREAKER)
        MorningRushStage.GROUND_VARIATION -> listOf(
            ObstacleFamily.SPEED_BREAKER,
            ObstacleFamily.FALLEN_SCHOOLBOOK
        )
        MorningRushStage.AIRBORNE_VARIATION,
        MorningRushStage.ENDLESS_PROGRESSION -> listOf(
            ObstacleFamily.SPEED_BREAKER,
            ObstacleFamily.FALLEN_SCHOOLBOOK,
            ObstacleFamily.PAPER_AIRPLANE
        )
    }

    /**
     * Computes the minimum theoretically playable horizontal gap (from the trailing edge of
     * [previousFamily] to the leading edge of [nextFamily]) at [currentSpeed] and [stage].
     */
    fun computeMinimumSafeGap(
        previousFamily: ObstacleFamily?,
        nextFamily: ObstacleFamily,
        currentSpeed: Float,
        stage: MorningRushStage,
        distanceMeters: Float
    ): Float {
        val reactionSec = config.reactionMarginSeconds(stage, distanceMeters)
        val jumpSpan = currentSpeed * config.jumpAirTimeSeconds
        val playerW = config.playerCollisionWidth

        if (previousFamily == null) {
            return (currentSpeed * reactionSec).coerceAtLeast(config.firstObstacleDelayX)
        }

        return when {
            // Ground -> Ground: full jump clearance + safe landing + reaction time before next takeoff
            previousFamily.requiresJump && nextFamily.requiresJump -> {
                jumpSpan + currentSpeed * reactionSec + playerW * 0.6f
            }

            // Ground -> Airplane: player jumping over ground obstacle must fully land and settle
            // before reaching the airplane so staying grounded underneath is always safe
            previousFamily.requiresJump && nextFamily.isAirborne -> {
                jumpSpan + currentSpeed * (reactionSec + config.postJumpToAirExtraSeconds) + playerW
            }

            // Airplane -> Ground: player must pass completely clear of airplane tail while grounded
            // and still have full reaction time before jumping over the next ground obstacle
            previousFamily.isAirborne && nextFamily.requiresJump -> {
                playerW + currentSpeed * (reactionSec + config.postAirToJumpExtraSeconds)
            }

            // Airplane -> Airplane: comfortable readable separation
            else -> {
                playerW + currentSpeed * (reactionSec + 0.35f)
            }
        }
    }

    /**
     * Selects the next obstacle and its speed-aware safe spacing for the current gameplay state.
     */
    fun nextSpawnPlan(
        stage: MorningRushStage,
        currentSpeed: Float,
        distanceMeters: Float
    ): ObstacleSpawnPlan {
        val nextFamily = chooseNextFamily(stage)
        val minSafeGap = computeMinimumSafeGap(
            previousFamily = lastSpawnedFamily,
            nextFamily = nextFamily,
            currentSpeed = currentSpeed,
            stage = stage,
            distanceMeters = distanceMeters
        )

        val progress = (distanceMeters / config.maxSpeedDistanceMeters).coerceIn(0f, 1f)
        val varianceRatio = config.maxGapVarianceRatio -
            (config.maxGapVarianceRatio - config.minGapVarianceRatio) * progress
        val extraRandomGap = minSafeGap * varianceRatio * random.nextFloat()
        val selectedGap = minSafeGap + extraRandomGap

        if (nextFamily == lastSpawnedFamily) {
            consecutiveSameCount += 1
        } else {
            lastSpawnedFamily = nextFamily
            consecutiveSameCount = 1
        }
        if (nextFamily == ObstacleFamily.FALLEN_SCHOOLBOOK) introducedSchoolbook = true
        if (nextFamily == ObstacleFamily.PAPER_AIRPLANE) introducedAirplane = true

        return ObstacleSpawnPlan(
            spec = config.specFor(nextFamily),
            minSafeGap = minSafeGap,
            selectedGap = selectedGap
        )
    }

    private fun chooseNextFamily(stage: MorningRushStage): ObstacleFamily {
        val eligible = eligibleFamilies(stage)
        if (eligible.size == 1) return eligible[0]

        // Purposeful first introduction when reaching Stage 2 (schoolbook)
        if (stage == MorningRushStage.GROUND_VARIATION && !introducedSchoolbook) {
            return ObstacleFamily.FALLEN_SCHOOLBOOK
        }

        // Purposeful first introduction when reaching Stage 3 (airplane).
        // Never force an airplane on the very first beat if the prior obstacle was already a wide
        // schoolbook without letting Stage 3 breathe, unless it's already safe (minSafeGap guarantees landing).
        if (stage == MorningRushStage.AIRBORNE_VARIATION && !introducedAirplane) {
            return ObstacleFamily.PAPER_AIRPLANE
        }

        // Enforce repetition cap so identical obstacles cannot appear repeatedly
        val candidates = if (
            lastSpawnedFamily != null &&
            consecutiveSameCount >= config.maxConsecutiveSameObstacle
        ) {
            eligible.filter { it != lastSpawnedFamily }
        } else {
            eligible
        }

        // Stage-tuned weighted selection (strongly discourages immediate back-to-back repeats)
        var totalWeight = 0f
        val weights = FloatArray(candidates.size)
        for (i in candidates.indices) {
            val fam = candidates[i]
            val baseWeight = when (stage) {
                MorningRushStage.LEARNING -> 1f
                MorningRushStage.GROUND_VARIATION -> when (fam) {
                    ObstacleFamily.SPEED_BREAKER -> 0.55f
                    ObstacleFamily.FALLEN_SCHOOLBOOK -> 0.45f
                    ObstacleFamily.PAPER_AIRPLANE -> 0f
                }
                MorningRushStage.AIRBORNE_VARIATION -> when (fam) {
                    ObstacleFamily.SPEED_BREAKER -> 0.34f
                    ObstacleFamily.FALLEN_SCHOOLBOOK -> 0.28f
                    ObstacleFamily.PAPER_AIRPLANE -> 0.38f
                }
                MorningRushStage.ENDLESS_PROGRESSION -> when (fam) {
                    ObstacleFamily.SPEED_BREAKER -> 0.34f
                    ObstacleFamily.FALLEN_SCHOOLBOOK -> 0.34f
                    ObstacleFamily.PAPER_AIRPLANE -> 0.32f
                }
            }
            val repeatPenalty = if (fam == lastSpawnedFamily) 0.30f else 1.0f
            val w = baseWeight * repeatPenalty
            weights[i] = w
            totalWeight += w
        }

        val pick = random.nextFloat() * totalWeight
        var cumulative = 0f
        for (i in candidates.indices) {
            cumulative += weights[i]
            if (pick <= cumulative) {
                return candidates[i]
            }
        }
        return candidates.last()
    }
}
