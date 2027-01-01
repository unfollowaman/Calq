package com.example.game

import com.example.data.preferences.AccentColorPreset
import com.example.game.MorningRushConfig
import com.example.game.MorningRushEngine
import com.example.game.MorningRushGameState
import com.example.game.ObstacleFamily
import com.example.ui.components.MorningRushPalette
import com.example.ui.components.MorningRushVisualFrame
import com.example.ui.components.StudentVisualPosture
import com.example.ui.theme.StitchBackgroundLight
import com.example.ui.theme.StitchOnSurfaceLight
import com.example.ui.theme.buildCalqPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Pure-JVM unit tests validating Phase 2 visual-frame kinematics, posture transitions,
 * reduced-motion clamping, CALQ palette alignment, and visual-to-collision geometry invariants.
 */
class MorningRushVisualTest {

    @Test
    fun visualFrame_transitionsThroughAllStudentPosturesAcrossRealJumpArc() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config, randomFactory = { Random(17) })

        // READY posture
        val readyFrame = MorningRushVisualFrame.compute(
            gameState = engine.gameState,
            player = engine.player,
            distanceMetersFloat = engine.distanceMetersFloat,
            config = config,
            landingSettleProgress = 0f,
            collisionFlashAlpha = 0f,
            reducedMotion = false
        )
        assertEquals(StudentVisualPosture.READY, readyFrame.posture)
        assertEquals(0f, readyFrame.bodyBobVu, 0.0001f)

        // RUNNING posture
        engine.startNewRun()
        engine.setObstaclesForTesting(emptyList())
        engine.step(0.08f)
        val runningFrame = MorningRushVisualFrame.compute(
            gameState = engine.gameState,
            player = engine.player,
            distanceMetersFloat = engine.distanceMetersFloat,
            config = config,
            landingSettleProgress = 0f,
            collisionFlashAlpha = 0f,
            reducedMotion = false
        )
        assertEquals(StudentVisualPosture.RUNNING, runningFrame.posture)
        assertTrue(runningFrame.roadDashOffsetVu in 0f..MorningRushVisualFrame.ROAD_DASH_PITCH)

        // Full jump arc -> must observe ASCEND, APEX, and DESCEND postures in sequence
        assertTrue(engine.triggerDiscreteJump())
        val seenJumpPostures = mutableListOf<StudentVisualPosture>()
        repeat(60) {
            engine.step(0.012f)
            val frame = MorningRushVisualFrame.compute(
                gameState = engine.gameState,
                player = engine.player,
                distanceMetersFloat = engine.distanceMetersFloat,
                config = config,
                landingSettleProgress = 0f,
                collisionFlashAlpha = 0f,
                reducedMotion = false
            )
            if (seenJumpPostures.lastOrNull() != frame.posture) {
                seenJumpPostures.add(frame.posture)
            }
        }

        assertTrue("Expected JUMP_ASCEND in $seenJumpPostures", seenJumpPostures.contains(StudentVisualPosture.JUMP_ASCEND))
        assertTrue("Expected JUMP_APEX in $seenJumpPostures", seenJumpPostures.contains(StudentVisualPosture.JUMP_APEX))
        assertTrue("Expected JUMP_DESCEND in $seenJumpPostures", seenJumpPostures.contains(StudentVisualPosture.JUMP_DESCEND))
        assertEquals("Should return to RUNNING on landing", StudentVisualPosture.RUNNING, seenJumpPostures.last())
    }

    @Test
    fun visualFrame_reducedMotionSuppressesCosmeticOscillationsWithoutAlteringPosture() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config, randomFactory = { Random(33) })
        engine.startNewRun()
        engine.setObstaclesForTesting(emptyList())
        engine.step(0.16f)

        val reduced = MorningRushVisualFrame.compute(
            gameState = engine.gameState,
            player = engine.player,
            distanceMetersFloat = engine.distanceMetersFloat,
            config = config,
            landingSettleProgress = 0.5f,
            collisionFlashAlpha = 0.9f,
            reducedMotion = true
        )

        assertEquals(StudentVisualPosture.RUNNING, reduced.posture)
        assertEquals(0f, reduced.bodyBobVu, 0.0001f)
        assertEquals(0f, reduced.backpackBounceVu, 0.0001f)
        assertEquals(0f, reduced.landingSettleVu, 0.0001f)
        assertEquals(0f, reduced.busWheelAngleRad, 0.0001f)
        assertEquals(0f, reduced.collisionFlashAlpha, 0.0001f)
        assertTrue(reduced.reducedMotion)
    }

    @Test
    fun palette_usesWarmCreamBackgroundDeepInkAndCalqAccentInLightTheme() {
        val lightCalq = buildCalqPalette(darkTheme = false, accentPreset = AccentColorPreset.CORAL_SLATE)
        val lightGame = MorningRushPalette.fromCalqColors(lightCalq)

        assertEquals(StitchBackgroundLight, lightGame.stageBackground)
        assertEquals(StitchOnSurfaceLight, lightGame.outline)
        assertEquals(lightCalq.accent, lightGame.accent)

        val darkCalq = buildCalqPalette(darkTheme = true, accentPreset = AccentColorPreset.CORAL_SLATE)
        val darkGame = MorningRushPalette.fromCalqColors(darkCalq)
        assertEquals(darkCalq.onSurface, darkGame.outline)
        assertEquals(darkCalq.accent, darkGame.accent)
    }

    @Test
    fun visualGeometry_alignsWithCollisionBoundsAndClearsViewportWithoutClipping() {
        val config = MorningRushConfig()

        // 1. All 3 obstacle families' tightened collision bounds remain strictly inside visual bounds
        for (family in ObstacleFamily.entries) {
            val spec = config.specFor(family)
            val bounds = spec.collisionBoundsAt(x = 100f)
            assertTrue("$family collision left inside visual", bounds.left >= 100f)
            assertTrue("$family collision right inside visual", bounds.right <= 100f + spec.visualWidth)
            assertTrue("$family collision top inside visual", bounds.top >= spec.bottomY - spec.visualHeight)
            assertTrue("$family collision bottom inside visual", bounds.bottom <= spec.bottomY)
        }

        // 2. Standing student visual top (groundY - 44.5) stays cleanly below airborne airplane bottom (120)
        val standingVisualHeadTop = config.groundY - 44.5f
        val airplaneVisualBottom = config.specFor(ObstacleFamily.PAPER_AIRPLANE).bottomY
        assertTrue(
            "Standing visual head top ($standingVisualHeadTop) must sit visually below airborne airplane ($airplaneVisualBottom)",
            standingVisualHeadTop > airplaneVisualBottom + 5f
        )

        // 3. Peak jump visual head top remains safely below the quiet top status band (y <= 30) and inside canvas
        val peakPlayerY = config.groundY - config.jumpPeakHeight
        val peakVisualHeadTop = peakPlayerY - 44.5f
        assertTrue(
            "Peak jump head top ($peakVisualHeadTop) must stay comfortably inside canvas and clear of top band",
            peakVisualHeadTop > 35f
        )

        // 4. GAME_OVER posture maps directly from engine state and applies kinetic recoil unless reducedMotion
        val gameOverFrame = MorningRushVisualFrame.compute(
            gameState = MorningRushGameState.GAME_OVER,
            player = MorningRushEngine(config = config).player,
            distanceMetersFloat = 42f,
            config = config,
            landingSettleProgress = 0f,
            collisionFlashAlpha = 1f,
            reducedMotion = false,
            gameOverElapsedSec = 0.24f
        )
        assertEquals(StudentVisualPosture.GAME_OVER, gameOverFrame.posture)
        assertEquals(1f, gameOverFrame.collisionFlashAlpha, 0.0001f)
        assertTrue(gameOverFrame.collisionRecoilX < 0f)
        assertTrue(gameOverFrame.collisionTumbleDeg < 0f)

        val reducedGameOver = MorningRushVisualFrame.compute(
            gameState = MorningRushGameState.GAME_OVER,
            player = MorningRushEngine(config = config).player,
            distanceMetersFloat = 42f,
            config = config,
            landingSettleProgress = 0.5f,
            collisionFlashAlpha = 1f,
            reducedMotion = true,
            gameOverElapsedSec = 0.24f,
            closeCallTimerSec = 0.4f,
            notePickupFlashSec = 0.3f
        )
        assertEquals(0f, reducedGameOver.collisionRecoilX, 0.0001f)
        assertEquals(0f, reducedGameOver.collisionTumbleDeg, 0.0001f)
        assertEquals(0f, reducedGameOver.landingDustProgress, 0.0001f)
        assertEquals(1f, reducedGameOver.squashStretchY, 0.0001f)
        assertEquals(0f, reducedGameOver.closeCallAlpha, 0.0001f)
        assertEquals(0f, reducedGameOver.notePickupAlpha, 0.0001f)
    }

    @Test
    fun visualFrame_slidingPostureClearsLowPaperAirplaneAndComputesSquashStretch() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config)
        engine.startNewRun()
        engine.setObstaclesForTesting(emptyList())
        assertTrue(engine.onDuckPress())
        engine.step(0.016f)

        val slideFrame = MorningRushVisualFrame.compute(
            gameState = engine.gameState,
            player = engine.player,
            distanceMetersFloat = engine.distanceMetersFloat,
            config = config,
            landingSettleProgress = 0f,
            collisionFlashAlpha = 0f,
            reducedMotion = false
        )
        assertEquals(StudentVisualPosture.SLIDING, slideFrame.posture)
        assertTrue("Slide should slightly compress vertical squash factor", slideFrame.squashStretchY < 1f)

        val lowPlaneBottom = config.specFor(ObstacleFamily.LOW_PAPER_AIRPLANE).bottomY
        val slidingVisualHeadTop = config.groundY - 25.8f
        assertTrue(
            "Sliding visual head top ($slidingVisualHeadTop) must pass cleanly beneath low airplane bottom ($lowPlaneBottom)",
            slidingVisualHeadTop > lowPlaneBottom + 2f
        )
    }

    @Test
    fun visualFrame_mapsBusSuspensionAndRespectsReducedMotion() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config)
        engine.startNewRun()
        engine.setObstaclesForTesting(
            listOf(ActiveObstacle(id = 88L, spec = config.specFor(ObstacleFamily.SPEED_BREAKER), x = config.busFrontWheelX - 8f))
        )
        repeat(4) { engine.step(0.016f) }

        val activeFrame = MorningRushVisualFrame.compute(
            gameState = engine.gameState,
            player = engine.player,
            distanceMetersFloat = engine.distanceMetersFloat,
            config = config,
            landingSettleProgress = 0f,
            collisionFlashAlpha = 0f,
            reducedMotion = false,
            bus = engine.bus
        )
        assertTrue("Front wheel lift must propagate to visual frame", activeFrame.busFrontWheelLift > 1f)
        assertTrue("Bus chassis must rise over bump", activeFrame.busBodyOffsetY < 0f)
        assertTrue("Bus pitch must tilt nose up", activeFrame.busPitchDeg < 0f)

        val reducedFrame = MorningRushVisualFrame.compute(
            gameState = engine.gameState,
            player = engine.player,
            distanceMetersFloat = engine.distanceMetersFloat,
            config = config,
            landingSettleProgress = 0f,
            collisionFlashAlpha = 0f,
            reducedMotion = true,
            bus = engine.bus
        )
        assertEquals(0f, reducedFrame.busBodyOffsetY, 0.0001f)
        assertEquals(0f, reducedFrame.busPitchDeg, 0.0001f)
        assertEquals(0f, reducedFrame.busRearWheelLift, 0.0001f)
        assertEquals(0f, reducedFrame.busFrontWheelLift, 0.0001f)

        // Larger 1.5x modern bus remains strictly inside world viewport
        assertEquals(135f, config.busWidth, 0.01f)
        assertEquals(54f, config.busHeight, 0.01f)
        assertTrue(config.busX + config.busWidth <= config.worldWidth)
    }
}
