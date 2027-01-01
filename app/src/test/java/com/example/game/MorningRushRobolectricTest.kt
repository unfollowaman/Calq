package com.example.game

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.down
import androidx.compose.ui.test.up
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.game.ActiveObstacle
import com.example.game.MorningRushConfig
import com.example.game.MorningRushEngine
import com.example.game.MorningRushGameState
import com.example.game.ObstacleFamily
import com.example.ui.screens.AboutScreen
import com.example.ui.components.LateStudentRunnerGame
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.random.Random

private class TestLifecycleOwner(initialState: Lifecycle.State = Lifecycle.State.RESUMED) : LifecycleOwner {
    val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry

    init {
        registry.currentState = initialState
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
class MorningRushRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun dataStore_persistsRunnerHighScoreAcrossRestarts_andNeverDecreases() = runTest {
        val file = File(tempFolder.root, "morning_rush_high_score.preferences_pb")

        // Session 1: write high score 142, then attempt lower write 80 (must keep 142)
        val scope1 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store1 = PreferenceDataStoreFactory.create(scope = scope1) { file }
        val repo1 = DataStorePreferencesRepository(store1)

        assertEquals(0, repo1.userPreferences.first().runnerHighScore)
        repo1.setRunnerHighScore(142)
        assertEquals(142, repo1.userPreferences.first().runnerHighScore)
        repo1.setRunnerHighScore(80)
        assertEquals(142, repo1.userPreferences.first().runnerHighScore)
        scope1.cancel()

        // Session 2: reopen DataStore file simulating app restart
        val scope2 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store2 = PreferenceDataStoreFactory.create(scope = scope2) { file }
        val repo2 = DataStorePreferencesRepository(store2)

        assertEquals(
            "High score must survive app restart via DataStore",
            142,
            repo2.userPreferences.first().runnerHighScore
        )
        repo2.setRunnerHighScore(215)
        assertEquals(215, repo2.userPreferences.first().runnerHighScore)
        scope2.cancel()
    }

    @Test
    fun settingsViewModel_updatesRunnerHighScoreMonotonically() = runTest(testDispatcher) {
        val repo = InMemoryPreferencesRepository()
        val vm = SettingsViewModel(repo)

        vm.updateRunnerHighScore(75)
        testScheduler.advanceUntilIdle()
        assertEquals(75, repo.userPreferences.first().runnerHighScore)

        vm.updateRunnerHighScore(40)
        testScheduler.advanceUntilIdle()
        assertEquals(75, repo.userPreferences.first().runnerHighScore)
    }

    @Test
    fun runnerGameUi_singleJumpControlLifecyclePauseResumeAndRetryFlow() {
        val lifecycleOwner = TestLifecycleOwner(Lifecycle.State.RESUMED)
        val savedScores = mutableListOf<Int>()
        val config = MorningRushConfig()
        val engine = MorningRushEngine(
            config = config,
            initialHighScoreMeters = 25,
            randomFactory = { Random(55) },
            onHighScoreUpdated = { savedScores.add(it) }
        )

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides lifecycleOwner) {
                CalqTheme {
                    LateStudentRunnerGame(
                        persistedHighScore = 25,
                        onHighScoreUpdated = { savedScores.add(it) },
                        engine = engine
                    )
                }
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()

        // READY state: shows Sprint button and initial HI 0025 badge
        composeTestRule.onNodeWithTag("runner_high_score_text")
            .assertIsDisplayed()
            .assertTextContains("HI 0025")
        composeTestRule.onNodeWithTag("runner_start_button")
            .assertIsDisplayed()
            .assertTextContains("Sprint")

        // Start run -> transitions to RUNNING with Jump and Slide controls
        composeTestRule.onNodeWithTag("runner_start_button").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()

        assertEquals(MorningRushGameState.RUNNING, engine.gameState)
        composeTestRule.onNodeWithTag("runner_jump_button")
            .assertIsDisplayed()
            .assertTextContains("Jump")
        composeTestRule.onNodeWithTag("runner_duck_button")
            .assertIsDisplayed()
            .assertTextContains("Slide")

        // Press and release Slide -> player ducks while held and recovers on release
        composeTestRule.onNodeWithTag("runner_duck_button").performTouchInput {
            down(center)
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        assertTrue("Player must be ducking while Slide is pressed", engine.player.isDucking)
        composeTestRule.onNodeWithTag("runner_duck_button").performTouchInput {
            up()
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        assertFalse("Player must stand back up when Slide is released", engine.player.isDucking)

        // Tap Jump -> player launches off ground
        composeTestRule.onNodeWithTag("runner_jump_button").performClick()
        assertFalse("Player should be airborne after tapping Jump", engine.player.onGround)

        // Dispatch ON_PAUSE lifecycle event -> engine pauses cleanly and shows Resume button
        composeTestRule.runOnIdle {
            lifecycleOwner.registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()

        assertEquals(MorningRushGameState.PAUSED, engine.gameState)
        val pausedDistance = engine.distanceMetersFloat
        composeTestRule.onNodeWithTag("runner_resume_button")
            .assertIsDisplayed()
            .assertTextContains("Resume")

        // Advance frames while paused -> distance stays completely frozen
        repeat(5) { composeTestRule.mainClock.advanceTimeBy(16L) }
        assertEquals(pausedDistance, engine.distanceMetersFloat, 0.0001f)

        // Resume -> back to RUNNING
        composeTestRule.runOnIdle {
            lifecycleOwner.registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        composeTestRule.onNodeWithTag("runner_resume_button").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()
        assertEquals(MorningRushGameState.RUNNING, engine.gameState)

        // Advance until student lands from jump, then force deterministic grounded collision -> GAME_OVER & Retry
        repeat(55) { composeTestRule.mainClock.advanceTimeBy(16L) }
        composeTestRule.waitForIdle()
        assertTrue("Student should finish jump arc and land cleanly", engine.player.onGround)

        composeTestRule.runOnIdle {
            engine.setObstaclesForTesting(
                listOf(ActiveObstacle(id = 999L, spec = config.specFor(ObstacleFamily.SPEED_BREAKER), x = 55f))
            )
        }
        repeat(10) { composeTestRule.mainClock.advanceTimeBy(16L) }
        composeTestRule.waitForIdle()

        assertEquals(MorningRushGameState.GAME_OVER, engine.gameState)
        composeTestRule.onNodeWithTag("runner_start_button")
            .assertIsDisplayed()
            .assertTextContains("Retry")

        // Tap Retry -> restarts cleanly into RUNNING and preserves high score >= 25
        composeTestRule.onNodeWithTag("runner_start_button").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()

        assertEquals(MorningRushGameState.RUNNING, engine.gameState)
        assertTrue(engine.highScoreMeters >= 25)
    }

    @Test
    fun aboutScreen_preservesAllExistingSectionsAndDisplaysPersistedHighScore() {
        composeTestRule.setContent {
            CalqTheme {
                AboutScreen(
                    onOpenMenu = {},
                    runnerHighScore = 88,
                    onRunnerHighScoreChanged = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("about_brand_logo").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_version_text").assertExists()
        composeTestRule.onNodeWithTag("about_licenses_button").assertExists()
        composeTestRule.onNodeWithTag("about_acknowledgments_button").assertExists()

        // Morning Rush is always open by default and immediately playable
        composeTestRule.onNodeWithTag("about_runner_toggle").assertDoesNotExist()
        composeTestRule.onNodeWithTag("about_runner_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("late_student_runner_section")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("runner_high_score_text")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("HI 0088")
        composeTestRule.onNodeWithTag("runner_start_button")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("Sprint")
    }
}
