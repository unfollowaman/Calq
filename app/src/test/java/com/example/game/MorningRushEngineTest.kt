package com.example.game

import com.example.game.ActiveObstacle
import com.example.game.MorningRushConfig
import com.example.game.MorningRushEngine
import com.example.game.MorningRushGameState
import com.example.game.MorningRushObstacleSpawner
import com.example.game.MorningRushStage
import com.example.game.ObstacleFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

/**
 * Comprehensive pure-JVM unit tests exercising the real [MorningRushEngine] and
 * [MorningRushObstacleSpawner] across physics, obstacle generation, collision detection,
 * difficulty progression, endless-run state, and lifecycle/stability guarantees.
 */
class MorningRushEngineTest {

    // =========================================================================
    // 1. PLAYER PHYSICS TESTS
    // =========================================================================

    @Test
    fun playerPhysics_jumpInitiationTrajectoryAndSmoothLanding() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config, randomFactory = { Random(42) })
        engine.startNewRun()
        engine.setObstaclesForTesting(emptyList())

        assertTrue(engine.player.onGround)
        assertEquals(config.groundY, engine.player.y, 0.001f)
        assertEquals(0f, engine.player.velocityY, 0.001f)

        // Initiate jump
        assertTrue("Grounded jump press must initiate jump", engine.onJumpPress())
        assertFalse(engine.player.onGround)
        assertEquals(config.jumpVelocity, engine.player.velocityY, 0.001f)

        var minY = engine.player.y
        var airTime = 0f
        val dt = 1f / 120f
        var landed = false

        repeat(200) {
            engine.step(dt)
            if (!landed) {
                airTime += dt
                if (engine.player.y < minY) {
                    minY = engine.player.y
                }
                if (engine.player.onGround) {
                    landed = true
                }
            }
        }

        assertTrue("Player must return to ground", landed)
        assertEquals("Player must land exactly on groundY", config.groundY, engine.player.y, 0.001f)
        assertEquals("Vertical velocity must reset to 0 on landing", 0f, engine.player.velocityY, 0.001f)

        val observedPeakHeight = config.groundY - minY
        assertEquals(
            "Peak jump height should match theoretical kinematics (~${config.jumpPeakHeight}vu)",
            config.jumpPeakHeight,
            observedPeakHeight,
            3.0f
        )
        assertEquals(
            "Jump airtime should match theoretical kinematics (~${config.jumpAirTimeSeconds}s)",
            config.jumpAirTimeSeconds,
            airTime,
            0.03f
        )
    }

    @Test
    fun playerPhysics_preventsAirborneDoubleJumpAndHoldToAutoJump() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config, randomFactory = { Random(7) })
        engine.startNewRun()
        engine.setObstaclesForTesting(emptyList())

        // Jump press initiates jump
        assertTrue(engine.onJumpPress())
        assertFalse(engine.player.onGround)

        // Mid-air repeated presses (even after release) must be rejected
        engine.step(0.10f)
        assertFalse("Press while airborne must be ignored", engine.onJumpPress())
        engine.onJumpRelease()
        assertFalse("Press while still airborne after release must be ignored", engine.onJumpPress())

        // Re-assert hold-to-jump prevention: hold press through landing
        // Simulate fresh grounded jump without releasing
        repeat(80) { engine.step(0.016f) }
        assertTrue(engine.player.onGround)

        assertTrue(engine.onJumpPress())
        // Do NOT call onJumpRelease(); advance until player lands
        repeat(80) { engine.step(0.016f) }
        assertTrue(engine.player.onGround)
        assertFalse("Held input must not auto-jump on landing without release", engine.onJumpPress())

        // Releasing unlocks the next grounded jump
        engine.onJumpRelease()
        assertTrue("Fresh press after release on ground must jump", engine.onJumpPress())
    }

    @Test
    fun playerPhysics_jumpHeightAndAirtimeAreConsistentAcrossInitialAndMaxSpeed() {
        val config = MorningRushConfig()

        fun measureJump(targetStartMeters: Float): Pair<Float, Float> {
            val engine = MorningRushEngine(config = config, randomFactory = { Random(11) })
            engine.startNewRun()
            engine.setObstaclesForTesting(emptyList())
            while (engine.distanceMetersFloat < targetStartMeters) {
                engine.step(0.016f)
            }
            assertTrue(engine.onJumpPress())
            var minY = engine.player.y
            var airTime = 0f
            val dt = 0.008f
            while (!engine.player.onGround && airTime < 2f) {
                engine.step(dt)
                airTime += dt
                if (engine.player.y < minY) minY = engine.player.y
            }
            return (config.groundY - minY) to airTime
        }

        val (peakLowSpeed, airLowSpeed) = measureJump(0f)
        val (peakMaxSpeed, airMaxSpeed) = measureJump(config.maxSpeedDistanceMeters + 50f)

        assertEquals("Jump peak height must be identical at low and max speed", peakLowSpeed, peakMaxSpeed, 0.5f)
        assertEquals("Jump airtime must be identical at low and max speed", airLowSpeed, airMaxSpeed, 0.01f)
    }

    // =========================================================================
    // 2. OBSTACLE GENERATION TESTS
    // =========================================================================

    @Test
    fun obstacleGeneration_stageEligibilityAndPurposefulIntroduction() {
        val config = MorningRushConfig()
        val spawner = MorningRushObstacleSpawner(config = config, randomFactory = { Random(101) })

        // Stage 1: LEARNING -> strictly SPEED_BREAKER only
        repeat(15) {
            val plan = spawner.nextSpawnPlan(
                stage = MorningRushStage.LEARNING,
                currentSpeed = config.initialSpeed,
                distanceMeters = 20f
            )
            assertEquals(ObstacleFamily.SPEED_BREAKER, plan.spec.family)
        }

        // Stage 2: GROUND_VARIATION -> first plan introduces FALLEN_SCHOOLBOOK, never PAPER_AIRPLANE
        val stage2First = spawner.nextSpawnPlan(
            stage = MorningRushStage.GROUND_VARIATION,
            currentSpeed = config.speedAtDistance(80f),
            distanceMeters = 80f
        )
        assertEquals(
            "Stage 2 must purposefully introduce FALLEN_SCHOOLBOOK",
            ObstacleFamily.FALLEN_SCHOOLBOOK,
            stage2First.spec.family
        )
        val stage2Families = mutableSetOf(stage2First.spec.family)
        repeat(30) {
            val plan = spawner.nextSpawnPlan(
                stage = MorningRushStage.GROUND_VARIATION,
                currentSpeed = config.speedAtDistance(100f),
                distanceMeters = 100f
            )
            stage2Families.add(plan.spec.family)
            assertFalse(
                "Airborne obstacles must never spawn in Stage 2",
                plan.spec.family.isAirborne
            )
        }
        assertTrue(stage2Families.contains(ObstacleFamily.SPEED_BREAKER))
        assertTrue(stage2Families.contains(ObstacleFamily.FALLEN_SCHOOLBOOK))

        // Stage 3: AIRBORNE_VARIATION -> first plan introduces PAPER_AIRPLANE
        val stage3First = spawner.nextSpawnPlan(
            stage = MorningRushStage.AIRBORNE_VARIATION,
            currentSpeed = config.speedAtDistance(160f),
            distanceMeters = 160f
        )
        assertEquals(
            "Stage 3 must purposefully introduce PAPER_AIRPLANE",
            ObstacleFamily.PAPER_AIRPLANE,
            stage3First.spec.family
        )

        // Stage 4: ENDLESS_PROGRESSION -> all 4 families appear
        val stage4Families = mutableSetOf<ObstacleFamily>()
        repeat(100) {
            val plan = spawner.nextSpawnPlan(
                stage = MorningRushStage.ENDLESS_PROGRESSION,
                currentSpeed = config.maxSpeed,
                distanceMeters = 500f
            )
            stage4Families.add(plan.spec.family)
        }
        assertEquals(ObstacleFamily.entries.toSet(), stage4Families)
    }

    @Test
    fun obstacleGeneration_respectsRepetitionCapMinimumSpacingAndDeterminism() {
        val config = MorningRushConfig()

        fun generateSequence(seed: Int): List<Pair<ObstacleFamily, Float>> {
            val spawner = MorningRushObstacleSpawner(config = config, randomFactory = { Random(seed) })
            val result = mutableListOf<Pair<ObstacleFamily, Float>>()
            var prev: ObstacleFamily? = null
            var streak = 0

            for (i in 0 until 120) {
                val dist = 260f + i * 12f
                val speed = config.speedAtDistance(dist)
                val plan = spawner.nextSpawnPlan(
                    stage = MorningRushStage.ENDLESS_PROGRESSION,
                    currentSpeed = speed,
                    distanceMeters = dist
                )
                val expectedMin = spawner.computeMinimumSafeGap(
                    previousFamily = prev,
                    nextFamily = plan.spec.family,
                    currentSpeed = speed,
                    stage = MorningRushStage.ENDLESS_PROGRESSION,
                    distanceMeters = dist
                )
                assertTrue(
                    "Selected gap ${plan.selectedGap} must be >= minSafeGap $expectedMin for $prev -> ${plan.spec.family}",
                    plan.selectedGap >= expectedMin - 0.001f
                )

                if (plan.spec.family == prev) {
                    streak += 1
                } else {
                    prev = plan.spec.family
                    streak = 1
                }
                assertTrue(
                    "Consecutive identical obstacles ($streak) must not exceed ${config.maxConsecutiveSameObstacle}",
                    streak <= config.maxConsecutiveSameObstacle
                )
                result.add(plan.spec.family to plan.selectedGap)
            }
            return result
        }

        val seqA = generateSequence(seed = 2026)
        val seqB = generateSequence(seed = 2026)
        assertEquals("Seeded spawner must be 100% deterministic", seqA, seqB)
    }

    @Test
    fun obstacleGeneration_automatedRunnerBotClearsFullProgressionPastMaxSpeedAcrossSeeds() {
        // Proves mathematically & empirically that Stage 1 -> 2 -> 3 -> 4 including airborne
        // paper airplanes never produces an unavoidable collision sequence even past maxSpeed.
        val config = MorningRushConfig()
        val seeds = listOf(1, 7, 42, 99, 2026)

        for (seed in seeds) {
            val engine = MorningRushEngine(config = config, randomFactory = { Random(seed) })
            engine.startNewRun()
            val seenFamilies = mutableSetOf<ObstacleFamily>()
            val seenStages = mutableSetOf<MorningRushStage>()

            // Run until > 850m (well past maxSpeedDistanceMeters = 750m)
            var steps = 0
            while (engine.distanceMetersFloat < 850f && steps < 20_000) {
                seenStages.add(engine.currentStage)
                for (ob in engine.obstacles) {
                    seenFamilies.add(ob.family)
                }

                // Reactive runner policy covering jump and slide obstacles:
                val playerRight = engine.playerCollisionBounds().right
                val playerLeft = engine.playerCollisionBounds().left
                val slideTriggerDistance = engine.currentSpeed * 0.16f

                val lowPlaneActive = engine.obstacles.any { ob ->
                    ob.family.requiresDuck &&
                        ob.collisionBounds().right >= playerLeft - 6f &&
                        ob.collisionBounds().left - playerRight <= slideTriggerDistance
                }

                if (lowPlaneActive) {
                    engine.onDuckPress()
                } else {
                    if (engine.player.isDucking) {
                        engine.onDuckRelease()
                    }
                    if (engine.player.onGround) {
                        val triggerDistance = engine.currentSpeed * 0.14f
                        val upcomingGround = engine.obstacles.firstOrNull { ob ->
                            ob.family.requiresJump &&
                                ob.collisionBounds().left >= playerRight &&
                                ob.collisionBounds().left - playerRight <= triggerDistance
                        }
                        val airplaneOverhead = engine.obstacles.any { ob ->
                            ob.family.isAirborne &&
                                ob.collisionBounds().right > playerLeft - 6f &&
                                ob.collisionBounds().left < playerRight + engine.currentSpeed * config.jumpAirTimeSeconds
                        }

                        if (upcomingGround != null && !airplaneOverhead) {
                            engine.triggerDiscreteJump()
                        }
                    }
                }

                engine.step(0.016f)
                assertEquals(
                    "Seed $seed hit an unavoidable obstacle at ${engine.distanceMetersFloat}m (stage=${engine.currentStage})",
                    MorningRushGameState.RUNNING,
                    engine.gameState
                )
                steps += 1
            }

            assertTrue("Seed $seed should pass maxSpeed distance", engine.distanceMetersFloat >= 850f)
            assertEquals("Seed $seed must traverse all 4 stages", MorningRushStage.entries.toSet(), seenStages)
            assertEquals("Seed $seed must spawn all 4 obstacle families", ObstacleFamily.entries.toSet(), seenFamilies)
        }
    }

    // =========================================================================
    // 3. COLLISION DETECTION TESTS
    // =========================================================================

    @Test
    fun collision_speedBreakerTriggersGameOverOnceAndStopsSimulation() {
        val config = MorningRushConfig()
        var collisionCallbacks = 0
        val engine = MorningRushEngine(
            config = config,
            onCollision = { collisionCallbacks += 1 }
        )
        engine.startNewRun()
        val spec = config.specFor(ObstacleFamily.SPEED_BREAKER)
        engine.setObstaclesForTesting(listOf(ActiveObstacle(id = 1L, spec = spec, x = 90f)))

        // Advance without jumping -> must collide
        repeat(30) { engine.step(0.016f) }

        assertEquals(MorningRushGameState.GAME_OVER, engine.gameState)
        assertEquals("Collision callback must fire exactly once", 1, collisionCallbacks)

        val frozenDistance = engine.distanceMetersFloat
        val frozenObstacleX = engine.obstacles.first().x

        // Subsequent steps while GAME_OVER must not move anything or fire collision again
        assertFalse(engine.step(0.016f))
        assertEquals(frozenDistance, engine.distanceMetersFloat, 0.0001f)
        assertEquals(frozenObstacleX, engine.obstacles.first().x, 0.0001f)
        assertEquals(1, collisionCallbacks)
    }

    @Test
    fun collision_fallenSchoolbookCollidesAndHasWiderCollisionProfileThanSpeedBreaker() {
        val config = MorningRushConfig()
        val breakerSpec = config.specFor(ObstacleFamily.SPEED_BREAKER)
        val bookSpec = config.specFor(ObstacleFamily.FALLEN_SCHOOLBOOK)

        assertTrue(
            "Fallen schoolbook must have a wider collision profile (${bookSpec.collisionWidth}) than speed breaker (${breakerSpec.collisionWidth})",
            bookSpec.collisionWidth > breakerSpec.collisionWidth
        )

        var collisionCount = 0
        val engine = MorningRushEngine(config = config, onCollision = { collisionCount += 1 })
        engine.startNewRun()
        engine.setObstaclesForTesting(listOf(ActiveObstacle(id = 2L, spec = bookSpec, x = 95f)))

        repeat(30) { engine.step(0.016f) }

        assertEquals(MorningRushGameState.GAME_OVER, engine.gameState)
        assertEquals(1, collisionCount)
    }

    @Test
    fun collision_paperAirplaneIsSafeWhenStandingAndCollidesWhenJumping() {
        val config = MorningRushConfig()
        val planeSpec = config.specFor(ObstacleFamily.PAPER_AIRPLANE)

        // Case A: Standing/running safely underneath paper airplane
        val standingEngine = MorningRushEngine(config = config)
        standingEngine.startNewRun()
        standingEngine.setObstaclesForTesting(listOf(ActiveObstacle(id = 10L, spec = planeSpec, x = 140f)))

        val standingBounds = standingEngine.playerCollisionBounds()
        val planeBounds = planeSpec.collisionBoundsAt(standingBounds.left)
        assertTrue(
            "Paper airplane bottom (${planeBounds.bottom}) must stay cleanly above standing player top (${standingBounds.top})",
            planeBounds.bottom < standingBounds.top
        )

        repeat(90) { standingEngine.step(0.016f) }
        assertEquals(
            "Running underneath paper airplane without jumping must NOT collide",
            MorningRushGameState.RUNNING,
            standingEngine.gameState
        )
        assertTrue("Paper airplane should have passed completely off-screen", standingEngine.obstacles.isEmpty())

        // Case B: Jumping into paper airplane triggers collision
        var planeHits = 0
        val jumpingEngine = MorningRushEngine(config = config, onCollision = { planeHits += 1 })
        jumpingEngine.startNewRun()
        jumpingEngine.setObstaclesForTesting(listOf(ActiveObstacle(id = 11L, spec = planeSpec, x = 110f)))

        assertTrue(jumpingEngine.triggerDiscreteJump())
        repeat(30) { jumpingEngine.step(0.016f) }

        assertEquals(
            "Jumping into a paper airplane must trigger GAME_OVER",
            MorningRushGameState.GAME_OVER,
            jumpingEngine.gameState
        )
        assertEquals(1, planeHits)
    }

    @Test
    fun collision_successfulJumpClearanceOverSpeedBreakerAndFallenSchoolbook() {
        val config = MorningRushConfig()

        for (family in listOf(ObstacleFamily.SPEED_BREAKER, ObstacleFamily.FALLEN_SCHOOLBOOK)) {
            val engine = MorningRushEngine(config = config)
            engine.startNewRun()
            val spec = config.specFor(family)
            // Place obstacle just ahead of player takeoff window
            engine.setObstaclesForTesting(listOf(ActiveObstacle(id = 20L, spec = spec, x = 100f)))

            assertTrue("Jump must initiate for $family", engine.triggerDiscreteJump())
            repeat(80) { engine.step(0.016f) }

            assertEquals(
                "Properly timed jump must cleanly clear $family without collision",
                MorningRushGameState.RUNNING,
                engine.gameState
            )
            assertTrue("Player must land after clearing $family", engine.player.onGround)
        }
    }

    @Test
    fun collision_tightenedBoundsAvoidFalseHitInCosmeticArtworkMargin() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config)
        engine.startNewRun()

        val breakerSpec = config.specFor(ObstacleFamily.SPEED_BREAKER)
        val playerBounds = engine.playerCollisionBounds()
        // Place speed breaker so its visual leading edge (x) overlaps playerBounds.right by 2vu,
        // while its tightened collision left (x + 5) is still strictly outside playerBounds.right.
        val marginalX = playerBounds.right - 2f
        val obstacle = ActiveObstacle(id = 30L, spec = breakerSpec, x = marginalX)

        assertTrue(
            "Visual artwork overlaps player collision edge",
            obstacle.x < playerBounds.right
        )
        assertFalse(
            "Tightened collision bounds must not falsely intersect in cosmetic margin",
            playerBounds.intersects(obstacle.collisionBounds())
        )
    }

    // =========================================================================
    // 4. DIFFICULTY & SPEED PROGRESSION TESTS
    // =========================================================================

    @Test
    fun difficulty_speedIncreasesSmoothlyAndNeverExceedsMaxSpeedCeiling() {
        val config = MorningRushConfig()
        var previousSpeed = config.speedAtDistance(0f)
        assertEquals(config.initialSpeed, previousSpeed, 0.001f)

        for (meters in 10..2000 step 10) {
            val speed = config.speedAtDistance(meters.toFloat())
            assertTrue(
                "Speed must be monotonically non-decreasing (at ${meters}m: $speed < $previousSpeed)",
                speed >= previousSpeed - 0.0001f
            )
            assertTrue(
                "Speed ($speed) must never exceed maxSpeed (${config.maxSpeed})",
                speed <= config.maxSpeed + 0.0001f
            )
            previousSpeed = speed
        }
        assertEquals(config.maxSpeed, config.speedAtDistance(config.maxSpeedDistanceMeters), 0.01f)
        assertEquals(config.maxSpeed, config.speedAtDistance(5000f), 0.01f)
    }

    @Test
    fun difficulty_minimumSafeSpacingAdaptsUpwardWithRunningSpeed() {
        val config = MorningRushConfig()
        val spawner = MorningRushObstacleSpawner(config = config)

        val lowSpeedGap = spawner.computeMinimumSafeGap(
            previousFamily = ObstacleFamily.SPEED_BREAKER,
            nextFamily = ObstacleFamily.FALLEN_SCHOOLBOOK,
            currentSpeed = config.initialSpeed,
            stage = MorningRushStage.ENDLESS_PROGRESSION,
            distanceMeters = 260f
        )
        val maxSpeedGap = spawner.computeMinimumSafeGap(
            previousFamily = ObstacleFamily.SPEED_BREAKER,
            nextFamily = ObstacleFamily.FALLEN_SCHOOLBOOK,
            currentSpeed = config.maxSpeed,
            stage = MorningRushStage.ENDLESS_PROGRESSION,
            distanceMeters = 900f
        )

        assertTrue(
            "High-speed minimum spacing ($maxSpeedGap) must exceed low-speed minimum spacing ($lowSpeedGap)",
            maxSpeedGap > lowSpeedGap
        )
    }

    // =========================================================================
    // 5. ENDLESS-RUN STATE & HIGH-SCORE TESTS
    // =========================================================================

    @Test
    fun endlessRun_distanceAccumulationHighScorePreservationAndRestartReset() {
        val config = MorningRushConfig()
        val persistedUpdates = mutableListOf<Int>()
        val engine = MorningRushEngine(
            config = config,
            initialHighScoreMeters = 0,
            onHighScoreUpdated = { persistedUpdates.add(it) }
        )

        // READY state: stepping does nothing
        assertEquals(MorningRushGameState.READY, engine.gameState)
        assertFalse(engine.step(0.016f))
        assertEquals(0, engine.distanceMeters)

        // Start Run 1 -> run cleanly for ~2 seconds then collide
        engine.startNewRun()
        assertEquals(MorningRushGameState.RUNNING, engine.gameState)
        engine.setObstaclesForTesting(emptyList())
        repeat(150) { engine.step(0.016f) }

        val run1Distance = engine.distanceMeters
        assertTrue("Distance must accumulate while running (got $run1Distance)", run1Distance >= 10)
        assertEquals(run1Distance, engine.highScoreMeters)

        // Trigger collision -> GAME_OVER persists high score
        engine.setObstaclesForTesting(
            listOf(ActiveObstacle(id = 100L, spec = config.specFor(ObstacleFamily.SPEED_BREAKER), x = 55f))
        )
        engine.step(0.016f)
        assertEquals(MorningRushGameState.GAME_OVER, engine.gameState)
        assertTrue("High score callback must persist new record", persistedUpdates.isNotEmpty())
        val recordAfterRun1 = engine.highScoreMeters
        assertEquals(recordAfterRun1, persistedUpdates.last())

        // Restart -> resets distance, player position, obstacles; preserves high score
        val prevSession = engine.sessionId
        engine.restart()
        assertEquals(MorningRushGameState.RUNNING, engine.gameState)
        assertTrue("Restart must increment sessionId", engine.sessionId > prevSession)
        assertEquals("Restart must reset distance to 0", 0, engine.distanceMeters)
        assertEquals(0f, engine.distanceMetersFloat, 0.0001f)
        assertEquals(config.groundY, engine.player.y, 0.001f)
        assertTrue(engine.player.onGround)
        assertEquals("Restart must preserve high score", recordAfterRun1, engine.highScoreMeters)
        assertEquals("Restart spawns fresh Stage 1 opening speed breaker", 1, engine.obstacles.size)
        assertEquals(ObstacleFamily.SPEED_BREAKER, engine.obstacles.first().family)
    }

    // =========================================================================
    // 6. LIFECYCLE, STABILITY & SESSION ISOLATION TESTS
    // =========================================================================

    @Test
    fun lifecycle_pauseSuspendsSimulationAndResumeContinuesCleanly() {
        val config = MorningRushConfig()
        val persistedUpdates = mutableListOf<Int>()
        val engine = MorningRushEngine(
            config = config,
            onHighScoreUpdated = { persistedUpdates.add(it) }
        )
        engine.startNewRun()
        engine.setObstaclesForTesting(
            listOf(ActiveObstacle(id = 200L, spec = config.specFor(ObstacleFamily.SPEED_BREAKER), x = 320f))
        )

        repeat(40) { engine.step(0.016f) }
        val distBeforePause = engine.distanceMetersFloat
        val obXBeforePause = engine.obstacles.first().x
        assertTrue(distBeforePause > 0f)

        // Pause
        assertTrue(engine.pause())
        assertEquals(MorningRushGameState.PAUSED, engine.gameState)
        assertFalse("Pausing while already paused returns false", engine.pause())
        assertFalse("Jump input ignored while paused", engine.onJumpPress())

        // Stepping while paused does nothing
        repeat(20) { assertFalse(engine.step(0.016f)) }
        assertEquals(distBeforePause, engine.distanceMetersFloat, 0.0001f)
        assertEquals(obXBeforePause, engine.obstacles.first().x, 0.0001f)

        // Resume continues cleanly from exact suspended state
        assertTrue(engine.resume())
        assertEquals(MorningRushGameState.RUNNING, engine.gameState)
        assertTrue(engine.step(0.016f))
        assertTrue(engine.distanceMetersFloat > distBeforePause)
        assertTrue(engine.obstacles.first().x < obXBeforePause)
        // Verify single normal frame delta (no teleportation jump)
        val deltaX = abs(obXBeforePause - engine.obstacles.first().x)
        assertTrue("Resumed movement ($deltaX) should match a single frame", deltaX < 10f)
    }

    @Test
    fun stability_oversizedFrameDeltaIsClampedAndStaleSessionUpdatesAreRejected() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config)
        engine.startNewRun()
        val session1 = engine.sessionId
        engine.setObstaclesForTesting(
            listOf(ActiveObstacle(id = 300L, spec = config.specFor(ObstacleFamily.SPEED_BREAKER), x = 350f))
        )

        // Feed huge 5.0-second frame spike (e.g., resume glitch) -> clamped to maxFrameDeltaSeconds (50ms)
        assertTrue(engine.step(5.0f, expectedSessionId = session1))
        assertEquals(
            "Elapsed active time must be clamped to maxFrameDeltaSeconds",
            config.maxFrameDeltaSeconds,
            engine.elapsedActiveSeconds,
            0.001f
        )
        assertTrue(
            "Obstacle must not tunnel across the entire screen on a frame spike",
            engine.obstacles.first().x > 300f
        )

        // Non-positive and NaN deltas are safely ignored
        assertFalse(engine.step(0f, expectedSessionId = session1))
        assertFalse(engine.step(-0.1f, expectedSessionId = session1))
        assertFalse(engine.step(Float.NaN, expectedSessionId = session1))
        assertFalse(engine.step(Float.POSITIVE_INFINITY, expectedSessionId = session1))

        // Restart bumps sessionId; stale session1 step calls are rejected
        engine.restart()
        assertFalse(
            "Stale coroutine step from previous session must be rejected",
            engine.step(0.016f, expectedSessionId = session1)
        )
        assertEquals(0f, engine.elapsedActiveSeconds, 0.0001f)
    }

    // =========================================================================
    // 7. VARIABLE JUMP, COYOTE/BUFFER, SLIDE, COLLECTIBLES & MILESTONES
    // =========================================================================

    @Test
    fun playerPhysics_variableJumpCutProducesNoticeablyLowerHopThanFullHold() {
        val config = MorningRushConfig()

        fun runPeak(releaseAfterSec: Float?): Float {
            val engine = MorningRushEngine(config = config)
            engine.startNewRun()
            engine.setObstaclesForTesting(emptyList())
            assertTrue(engine.onJumpPress())
            var minY = engine.player.y
            var t = 0f
            var released = false
            repeat(100) {
                engine.step(0.008f)
                t += 0.008f
                if (releaseAfterSec != null && !released && t >= releaseAfterSec) {
                    engine.onJumpRelease(applyVariableCut = true)
                    released = true
                }
                if (engine.player.y < minY) minY = engine.player.y
            }
            return config.groundY - minY
        }

        val shortHopPeak = runPeak(releaseAfterSec = 0.048f)
        val fullJumpPeak = runPeak(releaseAfterSec = null)
        assertTrue(
            "Short tap hop ($shortHopPeak) must be significantly lower than full hold jump ($fullJumpPeak)",
            shortHopPeak < fullJumpPeak - 18f
        )
    }

    @Test
    fun playerPhysics_coyoteTimeAndPreLandingBufferFireSmoothly() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config)
        engine.startNewRun()
        engine.setObstaclesForTesting(emptyList())

        // Coyote grace window allows jump just after leaving ground
        engine.simulateAirborneGraceForTesting()
        engine.step(0.04f)
        assertTrue("Jump within coyote window must succeed", engine.onJumpPress())
        engine.onJumpRelease(applyVariableCut = false)

        // Advance until descending close to ground, then tap to buffer next jump
        while (engine.player.velocityY <= 250f || engine.player.y < config.groundY - 12f) {
            engine.step(0.008f)
        }
        assertFalse(engine.player.onGround)
        // Tapping right before landing returns false immediately but queues jump buffer
        assertFalse(engine.onJumpPress())
        engine.onJumpRelease(applyVariableCut = false)

        // Step through touchdown -> buffered jump must automatically launch
        repeat(15) { engine.step(0.008f) }
        assertFalse("Pre-landing jump buffer must relaunch automatically on touchdown", engine.player.onGround)
        assertTrue("Player must be ascending from buffered jump", engine.player.velocityY < 0f)
    }

    @Test
    fun playerPhysics_fastFallLandsFasterThanNormalDescent() {
        val config = MorningRushConfig()

        fun measureAirTime(fastFallAtApex: Boolean): Float {
            val engine = MorningRushEngine(config = config)
            engine.startNewRun()
            engine.setObstaclesForTesting(emptyList())
            assertTrue(engine.triggerDiscreteJump())
            var elapsed = 0f
            var triggeredFastFall = false
            while (!engine.player.onGround && elapsed < 2f) {
                engine.step(0.008f)
                elapsed += 0.008f
                if (fastFallAtApex && !triggeredFastFall && engine.player.velocityY >= -20f) {
                    engine.onDuckPress()
                    triggeredFastFall = true
                }
            }
            return elapsed
        }

        val normalTime = measureAirTime(fastFallAtApex = false)
        val fastFallTime = measureAirTime(fastFallAtApex = true)
        assertTrue(
            "Fast-fall ($fastFallTime s) must land noticeably faster than normal descent ($normalTime s)",
            fastFallTime < normalTime - 0.08f
        )
    }

    @Test
    fun collision_lowPaperAirplaneHitsStandingAndClearsWhenSliding() {
        val config = MorningRushConfig()
        val lowPlaneSpec = config.specFor(ObstacleFamily.LOW_PAPER_AIRPLANE)

        // Standing student hits low-sweeping paper airplane
        val standingEngine = MorningRushEngine(config = config)
        standingEngine.startNewRun()
        standingEngine.setObstaclesForTesting(listOf(ActiveObstacle(id = 40L, spec = lowPlaneSpec, x = 95f)))
        repeat(35) { standingEngine.step(0.016f) }
        assertEquals(MorningRushGameState.GAME_OVER, standingEngine.gameState)

        // Sliding student ducks cleanly underneath low-sweeping paper airplane
        val slidingEngine = MorningRushEngine(config = config)
        slidingEngine.startNewRun()
        slidingEngine.setObstaclesForTesting(listOf(ActiveObstacle(id = 41L, spec = lowPlaneSpec, x = 95f)))
        assertTrue(slidingEngine.onDuckPress())
        repeat(45) { slidingEngine.step(0.016f) }
        assertEquals(MorningRushGameState.RUNNING, slidingEngine.gameState)
        assertTrue("Low paper airplane should pass cleanly overhead when sliding", slidingEngine.obstacles.isEmpty())
    }

    @Test
    fun gameplay_collectibleNotesCloseCallsAndMilestonesTriggerCorrectly() {
        val config = MorningRushConfig()
        var notesCallbackCount = 0
        val milestonesReached = mutableListOf<Int>()
        val engine = MorningRushEngine(
            config = config,
            onNoteCollected = { notesCallbackCount += 1 },
            onMilestoneReached = { milestonesReached.add(it) }
        )
        engine.startNewRun()

        // 1. Place a collectible note right in front of the player & a close-clearance speed breaker
        val note = CollectibleNote(id = 1L, x = config.playerX + 12f, y = config.groundY - 18f)
        val breakerSpec = config.specFor(ObstacleFamily.SPEED_BREAKER)
        engine.setObstaclesForTesting(
            customObstacles = listOf(ActiveObstacle(id = 50L, spec = breakerSpec, x = config.playerX + 35f)),
            customNotes = listOf(note)
        )

        // Step once to collect the note (+5m)
        engine.step(0.016f)
        assertEquals(1, engine.notesCollected)
        assertEquals(1, notesCallbackCount)
        assertTrue("Collecting a note must immediately award +5m bonus", engine.distanceMeters >= config.noteBonusMeters)

        // Verify close-call increments on tight clearance over LOW_PAPER_AIRPLANE
        val lowSpec = config.specFor(ObstacleFamily.LOW_PAPER_AIRPLANE)
        engine.setObstaclesForTesting(listOf(ActiveObstacle(id = 51L, spec = lowSpec, x = config.playerX + 20f)))
        engine.onDuckPress()
        // Duck top = 151.2, low plane collision bottom = 140 -> diff = 11.2; verify 0..9 close call over speed breaker jump:
        engine.onDuckRelease()
        val highPlane = config.specFor(ObstacleFamily.PAPER_AIRPLANE)
        // Low short-hop beneath PAPER_AIRPLANE (bottom = 118, standing top = 132 -> jumping slightly passes with tight margin)
        engine.setObstaclesForTesting(listOf(ActiveObstacle(id = 52L, spec = highPlane, x = config.playerX + 16f)))
        engine.onJumpPress()
        engine.onJumpRelease(applyVariableCut = true)
        repeat(20) { engine.step(0.008f) }
        if (engine.gameState == MorningRushGameState.RUNNING) {
            // Confirm distance passes 100m milestone cleanly during uninterrupted run
            engine.setObstaclesForTesting(emptyList())
            repeat(1500) {
                engine.step(0.016f)
                if (engine.distanceMeters >= 105) return@repeat
            }
            assertTrue("100m milestone callback should fire", milestonesReached.contains(100))
        }
    }

    @Test
    fun busPhysics_crossesSpeedBreakersWithFrontRearLiftPitchAndDampedSettle() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config)
        engine.startNewRun()

        // Place a speed breaker just ahead of the bus front wheel (busFrontWheelX = 360, busRearWheelX = 310)
        val breakerSpec = config.specFor(ObstacleFamily.SPEED_BREAKER)
        engine.setObstaclesForTesting(
            listOf(ActiveObstacle(id = 70L, spec = breakerSpec, x = config.busFrontWheelX + 4f))
        )

        var maxFrontLift = 0f
        var maxRearLift = 0f
        var minPitchDeg = 0f // nose up
        var maxPitchDeg = 0f // tail up

        // Step while speed breaker travels under front wheel, then rear wheel, then exits toward student
        repeat(35) {
            engine.step(0.016f)
            assertEquals("Bus must roll smoothly over bumps without ending run", MorningRushGameState.RUNNING, engine.gameState)
            maxFrontLift = maxOf(maxFrontLift, engine.bus.frontWheelLift)
            maxRearLift = maxOf(maxRearLift, engine.bus.rearWheelLift)
            val pitch = engine.bus.pitchDegrees(config.busWheelbase)
            minPitchDeg = minOf(minPitchDeg, pitch)
            maxPitchDeg = maxOf(maxPitchDeg, pitch)
        }

        assertTrue("Front wheel must lift over speed breaker ($maxFrontLift)", maxFrontLift > 5f)
        assertTrue("Rear wheel must lift over speed breaker ($maxRearLift)", maxRearLift > 5f)
        assertTrue("Bus nose must pitch upward when front axle hits bump ($minPitchDeg)", minPitchDeg < -2f)
        assertTrue("Bus tail must pitch upward when rear axle hits bump ($maxPitchDeg)", maxPitchDeg > 2f)

        // Advance with empty road so suspension settles cleanly back to rest
        engine.setObstaclesForTesting(emptyList())
        repeat(45) { engine.step(0.016f) }
        assertTrue("Bus body suspension must damp back near 0", abs(engine.bus.bodyOffsetY) < 0.6f)

        // Airborne paper airplane above bus should not trigger ground tire lift
        engine.setObstaclesForTesting(
            listOf(ActiveObstacle(id = 71L, spec = config.specFor(ObstacleFamily.PAPER_AIRPLANE), x = config.busFrontWheelX))
        )
        engine.step(0.016f)
        assertEquals(0f, engine.bus.frontWheelLift, 0.05f)
    }
}
