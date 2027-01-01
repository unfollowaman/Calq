package com.example.game

import kotlin.random.Random

/**
 * Pure-Kotlin, frame-time-aware gameplay simulation engine for Morning Rush — Late Student Runner.
 *
 * Features:
 * - Zero Android/Compose dependencies (fast, deterministic JVM testing).
 * - Variable jump height (short tap vs full hold), coyote time (~80 ms), and jump buffering (~100 ms).
 * - Asymmetric fall gravity and airborne fast-fall -> slide/duck mechanic.
 * - Collectible loose-leaf study notes (+5m bonus), close-call tracking, and 100m milestones.
 * - Anti-tunneling sub-stepping with clamped frame deltas after lifecycle pauses.
 */
class MorningRushEngine(
    val config: MorningRushConfig = MorningRushConfig(),
    initialHighScoreMeters: Int = 0,
    randomFactory: () -> Random = { Random.Default },
    private val onHighScoreUpdated: (Int) -> Unit = {},
    private val onCollision: () -> Unit = {},
    private val onNoteCollected: () -> Unit = {},
    private val onMilestoneReached: (Int) -> Unit = {}
) {
    private val spawner = MorningRushObstacleSpawner(config = config, randomFactory = randomFactory)

    var gameState: MorningRushGameState = MorningRushGameState.READY
        private set

    var sessionId: Long = 0L
        private set

    var elapsedActiveSeconds: Float = 0f
        private set

    var distanceMetersFloat: Float = 0f
        private set

    val distanceMeters: Int
        get() = distanceMetersFloat.toInt().coerceAtLeast(0)

    var highScoreMeters: Int = initialHighScoreMeters.coerceAtLeast(0)
        private set

    private var persistedHighScoreMeters: Int = initialHighScoreMeters.coerceAtLeast(0)

    var currentSpeed: Float = config.initialSpeed
        private set

    var roadScrollOffset: Float = 0f
        private set

    var notesCollected: Int = 0
        private set

    var closeCallCount: Int = 0
        private set

    var activeMilestoneMeters: Int = 0
        private set

    var milestoneTimerSec: Float = 0f
        private set

    var closeCallTimerSec: Float = 0f
        private set

    var notePickupFlashSec: Float = 0f
        private set

    val currentStage: MorningRushStage
        get() = MorningRushStage.forDistance(distanceMetersFloat)

    val player: PlayerPhysicsState = PlayerPhysicsState(y = config.groundY)
    val bus: BusPhysicsState = BusPhysicsState()

    private val _obstacles: ArrayList<ActiveObstacle> = ArrayList(8)
    val obstacles: List<ActiveObstacle> get() = _obstacles

    private val _notes: ArrayList<CollectibleNote> = ArrayList(8)
    val notes: List<CollectibleNote> get() = _notes

    private var nextObstacleId: Long = 1L
    private var nextNoteId: Long = 1L
    private var pendingSpawnPlan: ObstacleSpawnPlan? = null
    private var distanceUntilNextSpawn: Float = 0f
    private var jumpHeldConsumed: Boolean = false
    private var canCutJumpOnRelease: Boolean = false
    private var coyoteRemainingSec: Float = 0f
    private var jumpBufferRemainingSec: Float = 0f
    private var lastMilestoneBucket: Int = 0
    private var collisionTriggeredForSession: Boolean = false

    init {
        populateReadyShowcase()
    }

    /**
     * Synchronizes an externally loaded persisted high score without ever lowering a higher
     * score already achieved in the current process.
     */
    fun syncPersistedHighScore(persistedMeters: Int) {
        if (persistedMeters > persistedHighScoreMeters) {
            persistedHighScoreMeters = persistedMeters
        }
        if (persistedMeters > highScoreMeters) {
            highScoreMeters = persistedMeters
        }
    }

    /**
     * Persists the current high score if it exceeds the last persisted value.
     */
    fun flushHighScore() {
        if (highScoreMeters > persistedHighScoreMeters) {
            persistedHighScoreMeters = highScoreMeters
            onHighScoreUpdated(highScoreMeters)
        }
    }

    fun hudSnapshot(): MorningRushHudState = MorningRushHudState(
        gameState = gameState,
        distanceMeters = distanceMeters,
        highScoreMeters = highScoreMeters,
        stage = currentStage,
        sessionId = sessionId,
        notesCollected = notesCollected,
        activeMilestoneMeters = if (milestoneTimerSec > 0f) activeMilestoneMeters else 0,
        closeCallCount = closeCallCount,
        isDucking = player.isDucking && player.onGround
    )

    /**
     * Current player collision bounds in virtual scene space (halved vertically when sliding/ducking on ground).
     */
    fun playerCollisionBounds(): CollisionBounds {
        val isSliding = player.onGround && player.isDucking
        val height = if (isSliding) config.duckCollisionHeight else config.playerCollisionHeight
        val width = if (isSliding) {
            config.playerCollisionWidth + config.duckCollisionWidthBonus
        } else {
            config.playerCollisionWidth
        }
        val left = config.playerX + config.playerCollisionOffsetX
        return CollisionBounds(
            left = left,
            top = player.y - height,
            right = left + width,
            bottom = player.y
        )
    }

    /**
     * Begins a fresh run from READY, PAUSED, or GAME_OVER.
     * Increments [sessionId] so any stale coroutine from an earlier session can be discarded.
     * Always preserves [highScoreMeters].
     */
    fun startNewRun() {
        flushHighScore()
        sessionId += 1L
        gameState = MorningRushGameState.RUNNING
        elapsedActiveSeconds = 0f
        distanceMetersFloat = 0f
        currentSpeed = config.initialSpeed
        roadScrollOffset = 0f
        notesCollected = 0
        closeCallCount = 0
        activeMilestoneMeters = 0
        milestoneTimerSec = 0f
        closeCallTimerSec = 0f
        notePickupFlashSec = 0f
        lastMilestoneBucket = 0

        player.y = config.groundY
        player.velocityY = 0f
        player.onGround = true
        player.isDucking = false
        player.lastLandingImpactVelocity = 0f
        player.wasFastFalling = false
        bus.reset()

        jumpHeldConsumed = false
        canCutJumpOnRelease = false
        coyoteRemainingSec = config.coyoteTimeSeconds
        jumpBufferRemainingSec = 0f
        collisionTriggeredForSession = false

        _obstacles.clear()
        _notes.clear()
        spawner.reset()

        // Spawn the opening Stage 1 speed breaker with generous initial lead distance
        val firstPlan = spawner.nextSpawnPlan(
            stage = MorningRushStage.LEARNING,
            currentSpeed = currentSpeed,
            distanceMeters = 0f
        )
        val firstX = config.worldWidth + config.firstObstacleDelayX
        val firstObstacle = ActiveObstacle(
            id = nextObstacleId++,
            spec = firstPlan.spec,
            x = firstX
        )
        _obstacles.add(firstObstacle)

        val spawnX = config.worldWidth + config.spawnLeadX
        val extraLead = (firstX + firstObstacle.visualWidth - spawnX).coerceAtLeast(0f)
        scheduleNextSpawnPlan(precedingSpanFromSpawnX = extraLead)
    }

    /**
     * Alias for [startNewRun] to make restart intent explicit.
     */
    fun restart() {
        startNewRun()
    }

    /**
     * Suspends active gameplay safely (e.g., when app moves to background).
     */
    fun pause(): Boolean {
        if (gameState != MorningRushGameState.RUNNING) return false
        gameState = MorningRushGameState.PAUSED
        jumpHeldConsumed = false
        player.isDucking = false
        flushHighScore()
        return true
    }

    /**
     * Resumes a paused run cleanly without altering position, obstacles, or distance.
     */
    fun resume(): Boolean {
        if (gameState != MorningRushGameState.PAUSED) return false
        gameState = MorningRushGameState.RUNNING
        jumpHeldConsumed = false
        return true
    }

    /**
     * Handles press-down on the Jump input.
     * Supports grounded jump, coyote-time grace window, and pre-landing jump buffering.
     * Enforces one jump per press (no double-jump, no hold-to-repeat).
     */
    fun onJumpPress(): Boolean {
        if (gameState != MorningRushGameState.RUNNING) return false
        if (jumpHeldConsumed) return false

        val canCoyoteJump = !player.onGround && coyoteRemainingSec > 0f
        if (player.onGround || canCoyoteJump) {
            launchJump()
            return true
        }

        // Buffer a late tap just before touchdown so rapid rhythm inputs stay crisp
        if (player.velocityY >= -60f) {
            jumpBufferRemainingSec = config.jumpBufferSeconds
        }
        return false
    }

    /**
     * Handles release of the Jump input.
     * When [applyVariableCut] is true and the student is still ascending rapidly, trims upward
     * velocity for responsive short-hop control over low obstacles.
     */
    fun onJumpRelease(applyVariableCut: Boolean = true) {
        jumpHeldConsumed = false
        if (applyVariableCut &&
            canCutJumpOnRelease &&
            !player.onGround &&
            player.velocityY < config.minJumpReleaseVelocity
        ) {
            player.velocityY = maxOf(
                player.velocityY * config.jumpCutMultiplier,
                config.minJumpReleaseVelocity
            )
            canCutJumpOnRelease = false
        }
    }

    /**
     * Convenience helper for discrete tap/click controls: launches a full clean jump arc.
     */
    fun triggerDiscreteJump(): Boolean {
        val jumped = onJumpPress()
        onJumpRelease(applyVariableCut = false)
        return jumped
    }

    /**
     * Activates grounded slide/duck OR triggers fast-fall if pressed while airborne.
     */
    fun onDuckPress(): Boolean {
        if (gameState != MorningRushGameState.RUNNING) return false
        player.isDucking = true
        jumpBufferRemainingSec = 0f
        if (!player.onGround) {
            player.wasFastFalling = true
            if (player.velocityY < 160f) {
                player.velocityY = 160f
            }
        }
        return true
    }

    /**
     * Releases the slide/duck stance cleanly back to standing stride height.
     */
    fun onDuckRelease() {
        player.isDucking = false
        player.wasFastFalling = false
    }

    /**
     * Advances the simulation by [deltaSeconds] of real elapsed time.
     */
    fun step(deltaSeconds: Float, expectedSessionId: Long = sessionId): Boolean {
        if (expectedSessionId != sessionId) return false
        if (gameState != MorningRushGameState.RUNNING) return false
        if (!deltaSeconds.isFinite() || deltaSeconds <= 0f) return false

        val clampedDelta = deltaSeconds.coerceAtMost(config.maxFrameDeltaSeconds)
        var remaining = clampedDelta
        val maxSubStep = config.physicsSubStepSeconds.coerceAtLeast(0.004f)

        while (remaining > 0f && gameState == MorningRushGameState.RUNNING) {
            val dt = if (remaining > maxSubStep) maxSubStep else remaining
            remaining -= dt
            stepPhysicsSlice(dt)
        }
        return true
    }

    /**
     * Directly injects obstacles for deterministic collision unit testing without bypassing
     * the real collision and physics pipeline.
     */
    internal fun setObstaclesForTesting(
        customObstacles: List<ActiveObstacle>,
        customNotes: List<CollectibleNote> = emptyList()
    ) {
        _obstacles.clear()
        _obstacles.addAll(customObstacles)
        _notes.clear()
        _notes.addAll(customNotes)
        pendingSpawnPlan = null
        distanceUntilNextSpawn = Float.MAX_VALUE
    }

    /**
     * Allows pure-JVM physics tests to simulate stepping off a ledge edge for coyote-time verification.
     */
    internal fun simulateAirborneGraceForTesting() {
        player.onGround = false
        coyoteRemainingSec = config.coyoteTimeSeconds
    }

    private fun launchJump() {
        player.isDucking = false
        player.wasFastFalling = false
        player.y = config.groundY
        player.velocityY = config.jumpVelocity
        player.onGround = false
        jumpHeldConsumed = true
        canCutJumpOnRelease = true
        coyoteRemainingSec = 0f
        jumpBufferRemainingSec = 0f
    }

    private fun stepPhysicsSlice(dt: Float) {
        elapsedActiveSeconds += dt
        val horizontalTravel = currentSpeed * dt
        distanceMetersFloat += horizontalTravel * config.metersPerVirtualUnit
        roadScrollOffset = (roadScrollOffset + horizontalTravel) % 24f
        currentSpeed = config.speedAtDistance(distanceMetersFloat)

        if (milestoneTimerSec > 0f) milestoneTimerSec = (milestoneTimerSec - dt).coerceAtLeast(0f)
        if (closeCallTimerSec > 0f) closeCallTimerSec = (closeCallTimerSec - dt).coerceAtLeast(0f)
        if (notePickupFlashSec > 0f) notePickupFlashSec = (notePickupFlashSec - dt).coerceAtLeast(0f)

        // Update player vertical kinematics with asymmetric descent & fast-fall gravity
        if (player.onGround) {
            coyoteRemainingSec = config.coyoteTimeSeconds
            jumpBufferRemainingSec = 0f
        } else {
            if (coyoteRemainingSec > 0f) {
                coyoteRemainingSec = (coyoteRemainingSec - dt).coerceAtLeast(0f)
            }
            if (jumpBufferRemainingSec > 0f) {
                jumpBufferRemainingSec = (jumpBufferRemainingSec - dt).coerceAtLeast(0f)
            }

            val gravityScale = when {
                player.isDucking -> config.fastFallGravityMultiplier
                player.velocityY > 0f -> config.fallGravityMultiplier
                else -> 1f
            }
            player.velocityY += config.gravity * gravityScale * dt
            player.y += player.velocityY * dt

            if (player.y >= config.groundY) {
                val impactSpeed = player.velocityY.coerceAtLeast(0f)
                player.y = config.groundY
                player.velocityY = 0f
                player.onGround = true
                player.wasFastFalling = false
                player.lastLandingImpactVelocity = impactSpeed
                canCutJumpOnRelease = false
                coyoteRemainingSec = config.coyoteTimeSeconds

                // Fire pre-landing buffered jump if tapped right before touchdown
                if (jumpBufferRemainingSec > 0f && !player.isDucking && !jumpHeldConsumed) {
                    launchJump()
                }
            }
        }

        // Move active obstacles in-place and cull off-screen obstacles without allocating a new list
        var writeIdx = 0
        for (i in 0 until _obstacles.size) {
            val obstacle = _obstacles[i]
            obstacle.x -= horizontalTravel
            if (!obstacle.isOffScreen()) {
                if (writeIdx != i) {
                    _obstacles[writeIdx] = obstacle
                }
                writeIdx += 1
            }
        }
        while (_obstacles.size > writeIdx) {
            _obstacles.removeAt(_obstacles.size - 1)
        }

        // Move collectible notes in-place and cull collected / off-screen notes
        var noteWriteIdx = 0
        for (i in 0 until _notes.size) {
            val note = _notes[i]
            note.x -= horizontalTravel
            if (!note.collected && !note.isOffScreen()) {
                if (noteWriteIdx != i) {
                    _notes[noteWriteIdx] = note
                }
                noteWriteIdx += 1
            }
        }
        while (_notes.size > noteWriteIdx) {
            _notes.removeAt(_notes.size - 1)
        }

        // Advance spawn distance budget continuously
        if (pendingSpawnPlan != null) {
            distanceUntilNextSpawn -= horizontalTravel
            spawnIfReady()
        }

        // Update bus two-axle wheel & suspension bounce across any grounded obstacle beneath its tires
        stepBusSuspension(dt)

        // Deterministic AABB collision & close-call / note collection checks
        val playerBounds = playerCollisionBounds()

        for (i in 0 until _notes.size) {
            val note = _notes[i]
            if (!note.collected && playerBounds.intersects(note.collisionBounds())) {
                note.collected = true
                notesCollected += 1
                distanceMetersFloat += config.noteBonusMeters.toFloat()
                notePickupFlashSec = 0.45f
                onNoteCollected()
            }
        }

        for (i in 0 until _obstacles.size) {
            val ob = _obstacles[i]
            val obBounds = ob.collisionBounds()
            if (playerBounds.intersects(obBounds)) {
                handleCollisionOnce()
                return
            }
            if (!ob.evaluatedCloseCall && obBounds.right < playerBounds.left) {
                ob.evaluatedCloseCall = true
                val verticalMargin = when {
                    ob.family.requiresDuck -> playerBounds.top - obBounds.bottom
                    ob.family.requiresJump -> obBounds.top - playerBounds.bottom
                    else -> Float.MAX_VALUE
                }
                if (verticalMargin >= 0f && verticalMargin <= config.closeCallMarginVu) {
                    closeCallCount += 1
                    closeCallTimerSec = 0.65f
                }
            }
        }

        // Check 100m milestone crossings
        val interval = config.milestoneIntervalMeters
        if (interval > 0) {
            val bucket = distanceMeters / interval
            if (bucket > lastMilestoneBucket) {
                lastMilestoneBucket = bucket
                activeMilestoneMeters = bucket * interval
                milestoneTimerSec = 1.65f
                onMilestoneReached(activeMilestoneMeters)
            }
        }

        val wholeMeters = distanceMeters
        if (wholeMeters > highScoreMeters) {
            highScoreMeters = wholeMeters
        }
    }

    private fun spawnIfReady() {
        val plan = pendingSpawnPlan ?: return
        if (distanceUntilNextSpawn > 0f) return

        val overshoot = -distanceUntilNextSpawn
        val spawnX = config.worldWidth + config.spawnLeadX - overshoot
        val spawned = ActiveObstacle(
            id = nextObstacleId++,
            spec = plan.spec,
            x = spawnX
        )
        _obstacles.add(spawned)

        if (plan.spawnBonusNote) {
            val noteX = spawnX + spawned.visualWidth * 0.5f
            val noteY = when (spawned.family) {
                ObstacleFamily.SPEED_BREAKER -> config.groundY - 48f
                ObstacleFamily.FALLEN_SCHOOLBOOK -> config.groundY - 56f
                ObstacleFamily.LOW_PAPER_AIRPLANE -> config.groundY - 12f
                ObstacleFamily.PAPER_AIRPLANE -> config.groundY - 22f
            }
            _notes.add(CollectibleNote(id = nextNoteId++, x = noteX, y = noteY))
        }

        scheduleNextSpawnPlan(precedingSpanFromSpawnX = (spawned.visualWidth - overshoot).coerceAtLeast(0f))
    }

    private fun scheduleNextSpawnPlan(precedingSpanFromSpawnX: Float) {
        val nextPlan = spawner.nextSpawnPlan(
            stage = currentStage,
            currentSpeed = currentSpeed,
            distanceMeters = distanceMetersFloat
        )
        pendingSpawnPlan = nextPlan
        distanceUntilNextSpawn = precedingSpanFromSpawnX + nextPlan.selectedGap
    }

    private fun stepBusSuspension(dt: Float) {
        val rearTargetLift = computeGroundBumpLiftAt(config.busRearWheelX)
        val frontTargetLift = computeGroundBumpLiftAt(config.busFrontWheelX)

        // Tire tracks road/bump height briskly so wheels visually crest every bump without sinking
        val tireFollowRate = (dt * 34f).coerceIn(0f, 1f)
        bus.rearWheelLift += (rearTargetLift - bus.rearWheelLift) * tireFollowRate
        bus.frontWheelLift += (frontTargetLift - bus.frontWheelLift) * tireFollowRate

        // Heavy-vehicle sprung chassis responds with damped spring oscillation & pitch
        val k = config.busSuspensionStiffness
        val d = config.busSuspensionDamping

        val rearTargetY = -bus.rearWheelLift
        val rearAccel = k * (rearTargetY - bus.chassisRearY) - d * bus.chassisRearVy
        bus.chassisRearVy += rearAccel * dt
        bus.chassisRearY = (bus.chassisRearY + bus.chassisRearVy * dt).coerceIn(-11.5f, 4.5f)

        val frontTargetY = -bus.frontWheelLift
        val frontAccel = k * (frontTargetY - bus.chassisFrontY) - d * bus.chassisFrontVy
        bus.chassisFrontVy += frontAccel * dt
        bus.chassisFrontY = (bus.chassisFrontY + bus.chassisFrontVy * dt).coerceIn(-11.5f, 4.5f)
    }

    private fun computeGroundBumpLiftAt(wheelX: Float): Float {
        var maxLift = 0f
        val tirePad = 3.5f
        for (i in 0 until _obstacles.size) {
            val ob = _obstacles[i]
            if (ob.family.isAirborne) continue

            val startX = ob.x - tirePad
            val span = ob.visualWidth + tirePad * 2f
            if (wheelX >= startX && wheelX <= startX + span && span > 0f) {
                val u = ((wheelX - startX) / span).coerceIn(0f, 1f)
                val profile = kotlin.math.sin(u * kotlin.math.PI).toFloat()
                val peakLift = when (ob.family) {
                    ObstacleFamily.SPEED_BREAKER -> 9.2f
                    ObstacleFamily.FALLEN_SCHOOLBOOK -> 6.4f
                    else -> 0f
                }
                val lift = profile * peakLift
                if (lift > maxLift) {
                    maxLift = lift
                }
            }
        }
        return maxLift
    }

    private fun handleCollisionOnce() {
        if (collisionTriggeredForSession) return
        collisionTriggeredForSession = true
        gameState = MorningRushGameState.GAME_OVER
        jumpHeldConsumed = false
        player.isDucking = false

        val finalScore = distanceMeters
        if (finalScore > highScoreMeters) {
            highScoreMeters = finalScore
        }
        flushHighScore()
        onCollision()
    }

    private fun populateReadyShowcase() {
        _obstacles.clear()
        _notes.clear()
        _obstacles.add(
            ActiveObstacle(
                id = nextObstacleId++,
                spec = config.specFor(ObstacleFamily.SPEED_BREAKER),
                x = 118f
            )
        )
        _obstacles.add(
            ActiveObstacle(
                id = nextObstacleId++,
                spec = config.specFor(ObstacleFamily.FALLEN_SCHOOLBOOK),
                x = 170f
            )
        )
        _obstacles.add(
            ActiveObstacle(
                id = nextObstacleId++,
                spec = config.specFor(ObstacleFamily.PAPER_AIRPLANE),
                x = 204f
            )
        )
        _notes.add(
            CollectibleNote(
                id = nextNoteId++,
                x = 135f,
                y = config.groundY - 48f
            )
        )
    }
}
