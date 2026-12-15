package com.example.game

import kotlin.random.Random

/**
 * Pure-Kotlin, frame-time-aware gameplay simulation engine for Morning Rush — Late Student Runner.
 *
 * Designed for:
 * - Zero Android/Compose dependencies (fast, deterministic JVM testing).
 * - Minimal per-frame allocations (reuses active obstacle list and updates positions in-place).
 * - Anti-tunneling sub-stepping with clamped frame deltas after lifecycle pauses.
 * - Strict single-jump-per-press semantics (no airborne double-jump, no hold-to-auto-jump).
 * - Endless run with smooth speed progression up to [MorningRushConfig.maxSpeed].
 * - Single-fire collision handling and safe session-ID isolation across restarts.
 */
class MorningRushEngine(
    val config: MorningRushConfig = MorningRushConfig(),
    initialHighScoreMeters: Int = 0,
    randomFactory: () -> Random = { Random.Default },
    private val onHighScoreUpdated: (Int) -> Unit = {},
    private val onCollision: () -> Unit = {}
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

    val currentStage: MorningRushStage
        get() = MorningRushStage.forDistance(distanceMetersFloat)

    val player: PlayerPhysicsState = PlayerPhysicsState(y = config.groundY)

    private val _obstacles: ArrayList<ActiveObstacle> = ArrayList(8)
    val obstacles: List<ActiveObstacle> get() = _obstacles

    private var nextObstacleId: Long = 1L
    private var pendingSpawnPlan: ObstacleSpawnPlan? = null
    private var distanceUntilNextSpawn: Float = 0f
    private var jumpHeldConsumed: Boolean = false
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
        sessionId = sessionId
    )

    /**
     * Current player collision bounds in virtual scene space (inset inside visual artwork).
     */
    fun playerCollisionBounds(): CollisionBounds {
        val left = config.playerX + config.playerCollisionOffsetX
        return CollisionBounds(
            left = left,
            top = player.y - config.playerCollisionHeight,
            right = left + config.playerCollisionWidth,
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
        player.y = config.groundY
        player.velocityY = 0f
        player.onGround = true
        jumpHeldConsumed = false
        collisionTriggeredForSession = false

        _obstacles.clear()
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
     * Does nothing if not currently [MorningRushGameState.RUNNING].
     */
    fun pause(): Boolean {
        if (gameState != MorningRushGameState.RUNNING) return false
        gameState = MorningRushGameState.PAUSED
        jumpHeldConsumed = false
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
     * Enforces one jump per valid grounded press (no double-jump, no hold-to-repeat).
     * Returns true if a jump was initiated.
     */
    fun onJumpPress(): Boolean {
        if (gameState != MorningRushGameState.RUNNING) return false
        if (!player.onGround || jumpHeldConsumed) return false

        player.velocityY = config.jumpVelocity
        player.onGround = false
        jumpHeldConsumed = true
        return true
    }

    /**
     * Handles release of the Jump input so the next grounded press can trigger a jump.
     */
    fun onJumpRelease() {
        jumpHeldConsumed = false
    }

    /**
     * Convenience helper for discrete tap/click controls (e.g., Compose Button onClick).
     */
    fun triggerDiscreteJump(): Boolean {
        val jumped = onJumpPress()
        onJumpRelease()
        return jumped
    }

    /**
     * Advances the simulation by [deltaSeconds] of real elapsed time.
     *
     * - Ignores non-positive or non-finite deltas.
     * - No-ops when not [MorningRushGameState.RUNNING] (READY, PAUSED, GAME_OVER).
     * - Rejects calls tagged with a stale [expectedSessionId].
     * - Clamps oversized frame deltas and sub-steps physics to prevent collision tunneling.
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
     * Directly injects an obstacle for deterministic collision unit testing without bypassing
     * the real collision and physics pipeline.
     */
    internal fun setObstaclesForTesting(customObstacles: List<ActiveObstacle>) {
        _obstacles.clear()
        _obstacles.addAll(customObstacles)
        pendingSpawnPlan = null
        distanceUntilNextSpawn = Float.MAX_VALUE
    }

    private fun stepPhysicsSlice(dt: Float) {
        elapsedActiveSeconds += dt
        val horizontalTravel = currentSpeed * dt
        distanceMetersFloat += horizontalTravel * config.metersPerVirtualUnit
        roadScrollOffset = (roadScrollOffset + horizontalTravel) % 24f
        currentSpeed = config.speedAtDistance(distanceMetersFloat)

        // Live high-score tracking while running (flushed to persistence on collision/pause/dispose)
        val wholeMeters = distanceMeters
        if (wholeMeters > highScoreMeters) {
            highScoreMeters = wholeMeters
        }

        // Update player vertical kinematics (semi-implicit Euler with consistent ground clamp)
        if (!player.onGround) {
            player.velocityY += config.gravity * dt
            player.y += player.velocityY * dt
            if (player.y >= config.groundY) {
                player.y = config.groundY
                player.velocityY = 0f
                player.onGround = true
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

        // Advance spawn distance budget continuously (immune to off-screen culling on wide gaps)
        if (pendingSpawnPlan != null) {
            distanceUntilNextSpawn -= horizontalTravel
            spawnIfReady()
        }

        // Deterministic AABB collision detection using tightened player & obstacle collision bounds
        val playerBounds = playerCollisionBounds()
        for (i in 0 until _obstacles.size) {
            if (playerBounds.intersects(_obstacles[i].collisionBounds())) {
                handleCollisionOnce()
                return
            }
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

    private fun handleCollisionOnce() {
        if (collisionTriggeredForSession) return
        collisionTriggeredForSession = true
        gameState = MorningRushGameState.GAME_OVER
        jumpHeldConsumed = false

        val finalScore = distanceMeters
        if (finalScore > highScoreMeters) {
            highScoreMeters = finalScore
        }
        flushHighScore()
        onCollision()
    }

    private fun populateReadyShowcase() {
        _obstacles.clear()
        _obstacles.add(
            ActiveObstacle(
                id = nextObstacleId++,
                spec = config.specFor(ObstacleFamily.SPEED_BREAKER),
                x = 132f
            )
        )
        _obstacles.add(
            ActiveObstacle(
                id = nextObstacleId++,
                spec = config.specFor(ObstacleFamily.FALLEN_SCHOOLBOOK),
                x = 198f
            )
        )
        _obstacles.add(
            ActiveObstacle(
                id = nextObstacleId++,
                spec = config.specFor(ObstacleFamily.PAPER_AIRPLANE),
                x = 246f
            )
        )
    }
}
