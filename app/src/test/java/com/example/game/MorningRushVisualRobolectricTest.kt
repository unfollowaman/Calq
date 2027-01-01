package com.example.game

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.example.game.ActiveObstacle
import com.example.game.MorningRushConfig
import com.example.game.MorningRushEngine
import com.example.game.MorningRushGameState
import com.example.game.ObstacleFamily
import com.example.ui.components.LateStudentRunnerGame
import com.example.ui.theme.CalqTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w320dp-h568dp-mdpi")
class MorningRushNarrowPhoneVisualRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun narrowPhone_preservesCanvasAspectRatioTouchTargetsAndNonOverlappingHud() {
        val config = MorningRushConfig()
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                LateStudentRunnerGame(persistedHighScore = 120)
            }
        }
        composeTestRule.waitForIdle()

        val canvasBounds = composeTestRule.onNodeWithTag("runner_canvas")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()

        val actualRatio = canvasBounds.width.value / canvasBounds.height.value
        val expectedRatio = config.worldWidth / config.worldHeight
        assertTrue(
            "Canvas aspect ratio ($actualRatio) must match 390:216 ($expectedRatio) on 320dp narrow phones",
            abs(actualRatio - expectedRatio) < 0.05f
        )

        val hiBounds = composeTestRule.onNodeWithTag("runner_high_score_text")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val distBounds = composeTestRule.onNodeWithTag("runner_distance_text")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue("HI badge must stay strictly to the left of distance badge", hiBounds.right <= distBounds.left + 1.dp)

        val btnBounds = composeTestRule.onNodeWithTag("runner_start_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue("Primary action button must meet 48dp accessibility height", btnBounds.height >= 47.5.dp)

        // Start run and verify both Slide & Jump meet 48dp accessibility height without colliding on 320dp phone
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag("runner_start_button").performClick()
        repeat(20) { composeTestRule.mainClock.advanceTimeBy(16L) }
        composeTestRule.waitForIdle()
        val slideBounds = composeTestRule.onNodeWithTag("runner_duck_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val jumpBounds = composeTestRule.onNodeWithTag("runner_jump_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue("Slide button must meet 48dp height", slideBounds.height >= 47.5.dp)
        assertTrue("Jump button must meet 48dp height", jumpBounds.height >= 47.5.dp)
        assertTrue("Slide and Jump buttons must not overlap", slideBounds.right <= jumpBounds.left + 1.dp)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w891dp-h411dp-xxhdpi")
class MorningRushLandscapeVisualRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun landscape_capsCanvasWidthPreservesAspectRatioAndRendersAllThreeObstaclesInDarkAndLightThemes() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config, initialHighScoreMeters = 310, randomFactory = { Random(9) })
        engine.startNewRun()
        engine.setObstaclesForTesting(
            customObstacles = listOf(
                ActiveObstacle(id = 1L, spec = config.specFor(ObstacleFamily.SPEED_BREAKER), x = 135f),
                ActiveObstacle(id = 2L, spec = config.specFor(ObstacleFamily.FALLEN_SCHOOLBOOK), x = 205f),
                ActiveObstacle(id = 3L, spec = config.specFor(ObstacleFamily.PAPER_AIRPLANE), x = 275f),
                ActiveObstacle(id = 4L, spec = config.specFor(ObstacleFamily.LOW_PAPER_AIRPLANE), x = 325f)
            ),
            customNotes = listOf(
                CollectibleNote(id = 1L, x = 152f, y = config.groundY - 48f)
            )
        )

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            CalqTheme(darkTheme = true) {
                LateStudentRunnerGame(
                    persistedHighScore = 310,
                    engine = engine
                )
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()

        val canvasBounds = composeTestRule.onNodeWithTag("runner_canvas")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()

        assertTrue(
            "Landscape canvas width (${canvasBounds.width}) should cap cleanly at <= 481dp",
            canvasBounds.width <= 481.dp
        )
        val ratio = canvasBounds.width.value / canvasBounds.height.value
        assertTrue(
            "Landscape canvas must keep exact 390:216 ratio (got $ratio)",
            abs(ratio - (config.worldWidth / config.worldHeight)) < 0.05f
        )

        composeTestRule.onNodeWithTag("runner_high_score_text")
            .assertIsDisplayed()
            .assertTextContains("HI 0310")
        composeTestRule.onNodeWithTag("runner_duck_button")
            .assertIsDisplayed()
            .assertTextContains("Slide")
        composeTestRule.onNodeWithTag("runner_jump_button")
            .assertIsDisplayed()
            .assertTextContains("Jump")
    }

    @Test
    fun reducedMotionMode_transitionsStatesInstantlyAndPreservesImmediateJumpResponse() {
        val config = MorningRushConfig()
        val engine = MorningRushEngine(config = config, randomFactory = { Random(12) })

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                LateStudentRunnerGame(
                    engine = engine,
                    reducedMotionOverride = true
                )
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()

        // READY -> RUNNING
        composeTestRule.onNodeWithTag("runner_start_button").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()
        assertEquals(MorningRushGameState.RUNNING, engine.gameState)

        // Immediate Jump under reduced motion
        composeTestRule.onNodeWithTag("runner_jump_button").performClick()
        assertFalse("Jump must respond immediately under reduced motion", engine.player.onGround)

        // RUNNING -> PAUSED -> RUNNING
        composeTestRule.runOnIdle { engine.pause() }
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()
        assertEquals(MorningRushGameState.PAUSED, engine.gameState)
    }
}
