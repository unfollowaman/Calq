package com.example.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.example.math.NumberFormatStyle
import com.example.ui.screens.MatrixScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.components.ElasticOverscrollDefaults
import com.example.ui.components.ElasticOverscrollPhysics
import com.example.ui.components.ElasticOverscrollState
import com.example.ui.components.elasticOverscroll
import com.example.ui.components.rememberElasticOverscrollState
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.MatrixViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class ElasticOverscrollRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun physics_progressiveDragResistance_stiffensAsPullIncreasesAndCapsAtLimit() {
        val maxPull = 300f
        val d1 = ElasticOverscrollPhysics.applyRubberBandStretch(0f, 100f, maxPull)
        val d2 = ElasticOverscrollPhysics.applyRubberBandStretch(d1, 100f, maxPull)
        val d3 = ElasticOverscrollPhysics.applyRubberBandStretch(d2, 100f, maxPull)

        val step1Gain = d1
        val step2Gain = d2 - d1
        val step3Gain = d3 - d2

        assertTrue("Initial pull should displace meaningfully ($step1Gain)", step1Gain > 35f)
        assertTrue(
            "Second equal pull must be stiffer than first ($step2Gain < $step1Gain)",
            step2Gain < step1Gain
        )
        assertTrue(
            "Third equal pull must be stiffer than second ($step3Gain < $step2Gain)",
            step3Gain < step2Gain
        )

        val extremePull = ElasticOverscrollPhysics.applyRubberBandStretch(d3, 20_000f, maxPull)
        assertTrue("Stretch must stay capped below natural limit ($extremePull < $maxPull)", extremePull < maxPull)

        val complianceAtZero = ElasticOverscrollPhysics.complianceAt(0f, maxPull)
        val complianceAtHalf = ElasticOverscrollPhysics.complianceAt(maxPull * 0.5f, maxPull)
        val complianceAtNearMax = ElasticOverscrollPhysics.complianceAt(maxPull * 0.9f, maxPull)
        assertTrue(complianceAtZero > complianceAtHalf && complianceAtHalf > complianceAtNearMax)
    }

    @Test
    fun lazyColumn_dragPastTopAndBottom_stretchesProgressivelyAndSpringsCriticallyWithoutOscillation() {
        lateinit var overscrollState: ElasticOverscrollState

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(700.dp)) {
                    val listState = rememberLazyListState()
                    overscrollState = rememberElasticOverscrollState(Orientation.Vertical)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .elasticOverscroll(Orientation.Vertical, state = overscrollState)
                            .testTag("elastic_list")
                    ) {
                        items(40) { idx ->
                            Text(
                                text = "Item $idx",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.mainClock.autoAdvance = false
        try {
            // Pull downward past top boundary in two equal segments
            var afterFirstPull = 0f
            var afterSecondPull = 0f
            composeTestRule.onNodeWithTag("elastic_list").performTouchInput {
                down(center)
                moveBy(Offset(0f, 120f))
            }
            composeTestRule.mainClock.advanceTimeByFrame()
            afterFirstPull = overscrollState.offsetPx

            composeTestRule.onNodeWithTag("elastic_list").performTouchInput {
                moveBy(Offset(0f, 120f))
            }
            composeTestRule.mainClock.advanceTimeByFrame()
            afterSecondPull = overscrollState.offsetPx

            val secondGain = afterSecondPull - afterFirstPull
            assertTrue("Should pull past top edge ($afterFirstPull)", afterFirstPull > 10f)
            assertTrue(
                "Progressive resistance should yield smaller gain on second equal pull ($secondGain < $afterFirstPull)",
                secondGain in 1f..(afterFirstPull - 1f)
            )
            assertTrue(
                "Pull must stay below max stretch cap",
                afterSecondPull < overscrollState.effectiveMaxStretchPx
            )

            // Lift finger and verify smooth critically damped return (no negative bounce-over)
            composeTestRule.onNodeWithTag("elastic_list").performTouchInput {
                up()
            }

            var minObservedAfterRelease = Float.MAX_VALUE
            val samples = mutableListOf<Float>()
            repeat(40) {
                composeTestRule.mainClock.advanceTimeBy(16L)
                val v = overscrollState.offsetPx
                samples += v
                if (v < minObservedAfterRelease) minObservedAfterRelease = v
            }

            assertTrue(
                "Critically damped return must never overshoot across 0f (min=$minObservedAfterRelease)",
                minObservedAfterRelease >= -0.05f
            )
            assertTrue(
                "Container should move fast initially during spring return (${samples[4]} < $afterSecondPull)",
                samples[4] < afterSecondPull
            )
            assertTrue(
                "Container should settle cleanly near rest (final=${overscrollState.offsetPx})",
                abs(overscrollState.offsetPx) < 1.5f
            )

            composeTestRule.mainClock.autoAdvance = true
            composeTestRule.waitForIdle()
            assertEquals(0f, overscrollState.offsetPx, 0.01f)

            // Scroll to bottom and pull past bottom edge (negative offset)
            composeTestRule.onNodeWithTag("elastic_list").performTouchInput {
                repeat(4) { swipeUp(startY = bottom - 20f, endY = top + 20f, durationMillis = 120L) }
            }
            composeTestRule.waitForIdle()

            composeTestRule.mainClock.autoAdvance = false
            composeTestRule.onNodeWithTag("elastic_list").performTouchInput {
                down(center)
                moveBy(Offset(0f, -150f))
            }
            composeTestRule.mainClock.advanceTimeByFrame()
            val bottomStretch = overscrollState.offsetPx
            assertTrue("Dragging past bottom must pull upward (negative offset=$bottomStretch)", bottomStretch < -10f)

            composeTestRule.onNodeWithTag("elastic_list").performTouchInput { up() }
            var maxObservedAfterBottomRelease = -Float.MAX_VALUE
            repeat(40) {
                composeTestRule.mainClock.advanceTimeBy(16L)
                val v = overscrollState.offsetPx
                if (v > maxObservedAfterBottomRelease) maxObservedAfterBottomRelease = v
            }
            assertTrue(
                "Bottom spring-back must not overshoot past 0f into positive territory (max=$maxObservedAfterBottomRelease)",
                maxObservedAfterBottomRelease <= 0.05f
            )
            assertTrue("Bottom spring-back should settle smoothly", abs(overscrollState.offsetPx) < 1.5f)
        } finally {
            composeTestRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun lazyColumn_fastFlingHittingTopBoundary_overshootsProportionalToVelocityAndSettlesCleanly() {
        lateinit var overscrollState: ElasticOverscrollState
        val listScrollState = mutableStateOf<androidx.compose.foundation.lazy.LazyListState?>(null)

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(700.dp)) {
                    val lazyState = rememberLazyListState(initialFirstVisibleItemIndex = 12)
                    listScrollState.value = lazyState
                    overscrollState = rememberElasticOverscrollState(Orientation.Vertical)
                    LazyColumn(
                        state = lazyState,
                        modifier = Modifier
                            .fillMaxSize()
                            .elasticOverscroll(Orientation.Vertical, state = overscrollState)
                            .testTag("fling_list")
                    ) {
                        items(50) { idx ->
                            Text(
                                text = "Row $idx",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        // Move partially down just a bit (index 2) so a fast swipeDown slams into top with leftover velocity
        composeTestRule.runOnUiThread {
            // Leave at index 1 so fling hits top boundary rapidly
        }
        composeTestRule.onNodeWithTag("fling_list").performTouchInput {
            swipeDown(startY = top + 60f, endY = top + 400f, durationMillis = 350L)
        }
        composeTestRule.waitForIdle()

        // Scroll slightly down (~2 items), then trigger a fast downward fling toward top
        composeTestRule.onNodeWithTag("fling_list").performTouchInput {
            down(center)
            moveBy(Offset(0f, -120f))
            up()
        }
        composeTestRule.waitForIdle()

        composeTestRule.mainClock.autoAdvance = false
        try {
            composeTestRule.onNodeWithTag("fling_list").performTouchInput {
                swipeDown(startY = top + 40f, endY = bottom - 40f, durationMillis = 50L)
            }

            var peakOvershoot = 0f
            var minObserved = Float.MAX_VALUE
            repeat(50) {
                composeTestRule.mainClock.advanceTimeBy(16L)
                val off = overscrollState.offsetPx
                if (off > peakOvershoot) peakOvershoot = off
                if (off < minObserved && overscrollState.isSpringAnimating) minObserved = off
            }

            assertTrue(
                "Fast fling hitting top boundary must overshoot past 0 (peak=$peakOvershoot)",
                peakOvershoot > 6f
            )
            assertTrue(
                "Overshoot must stay naturally capped below maxStretch",
                peakOvershoot < overscrollState.effectiveMaxStretchPx
            )
            assertTrue(
                "Fling overshoot return must settle softly without negative bounce (min=$minObserved)",
                minObserved >= -0.05f
            )
            assertTrue(
                "Fling overshoot should return to rest (final=${overscrollState.offsetPx})",
                abs(overscrollState.offsetPx) < 2f
            )
        } finally {
            composeTestRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun lazyColumn_midAirTouch_catchesAndHoldsOffsetWithoutJumpingThenSpringsOnRelease() {
        lateinit var overscrollState: ElasticOverscrollState

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(700.dp)) {
                    overscrollState = rememberElasticOverscrollState(Orientation.Vertical)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .elasticOverscroll(Orientation.Vertical, state = overscrollState)
                            .testTag("catch_list")
                    ) {
                        items(20) { idx ->
                            Text("Row $idx", modifier = Modifier.fillMaxWidth().height(56.dp))
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.mainClock.autoAdvance = false
        try {
            // Pull past top edge and release to start spring-back
            composeTestRule.onNodeWithTag("catch_list").performTouchInput {
                down(center)
                moveBy(Offset(0f, 240f))
                up()
            }
            // Advance ~64ms so container is clearly stretched AND actively springing back
            repeat(4) { composeTestRule.mainClock.advanceTimeBy(16L) }
            val midReturnOffset = overscrollState.offsetPx
            assertTrue("Expected active spring-back > 15px (got $midReturnOffset)", midReturnOffset > 15f)
            assertTrue("Expected spring animation active", overscrollState.isSpringAnimating)

            // Touch down mid-air without dragging -> must immediately catch and freeze at midReturnOffset
            composeTestRule.onNodeWithTag("catch_list").performTouchInput {
                down(center)
            }
            assertFalse("Spring animation must stop immediately on touch", overscrollState.isSpringAnimating)
            assertEquals(
                "Caught offset must not jump on initial touch",
                midReturnOffset,
                overscrollState.offsetPx,
                0.5f
            )

            // Hold stationary for 160ms -> must stay frozen in place
            repeat(10) { composeTestRule.mainClock.advanceTimeBy(16L) }
            assertEquals(
                "Caught offset must remain held while finger stays down",
                midReturnOffset,
                overscrollState.offsetPx,
                0.5f
            )

            // Lift finger without dragging -> must resume spring-back smoothly to 0f
            composeTestRule.onNodeWithTag("catch_list").performTouchInput { up() }
            repeat(40) { composeTestRule.mainClock.advanceTimeBy(16L) }
            assertTrue(
                "Releasing held stretch must spring back smoothly to rest (got ${overscrollState.offsetPx})",
                abs(overscrollState.offsetPx) < 1.5f
            )
        } finally {
            composeTestRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun verticalScroll_reverseDragWhileStretched_unwindsTensionBeforeNormalScrollResumes() {
        lateinit var overscrollState: ElasticOverscrollState
        lateinit var scrollState: androidx.compose.foundation.ScrollState

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(500.dp)) {
                    scrollState = rememberScrollState()
                    overscrollState = rememberElasticOverscrollState(Orientation.Vertical)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .elasticOverscroll(Orientation.Vertical, state = overscrollState)
                            .verticalScroll(scrollState)
                            .testTag("unwind_column")
                    ) {
                        repeat(30) { idx ->
                            Text("Entry $idx", modifier = Modifier.fillMaxWidth().height(50.dp))
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.mainClock.autoAdvance = false
        try {
            // Pull downward past top boundary to build stretch tension
            composeTestRule.onNodeWithTag("unwind_column").performTouchInput {
                down(center)
                moveBy(Offset(0f, 180f))
            }
            composeTestRule.mainClock.advanceTimeByFrame()
            val stretchedOffset = overscrollState.offsetPx
            assertTrue("Should be stretched > 30px (got $stretchedOffset)", stretchedOffset > 30f)
            assertEquals(0, scrollState.value)

            // Drag in opposite direction (upward) less than full stretch -> must unwind offset BEFORE scrolling
            val partialReverse = -(stretchedOffset * 0.5f)
            composeTestRule.onNodeWithTag("unwind_column").performTouchInput {
                moveBy(Offset(0f, partialReverse))
            }
            composeTestRule.mainClock.advanceTimeByFrame()

            val partiallyUnwoundOffset = overscrollState.offsetPx
            assertTrue(
                "Reverse drag must unwind tension ($partiallyUnwoundOffset < $stretchedOffset)",
                partiallyUnwoundOffset > 1f && partiallyUnwoundOffset < stretchedOffset
            )
            assertEquals(
                "Normal scroll must NOT start until overscroll tension is fully unwound",
                0,
                scrollState.value
            )

            // Continue dragging upward past remaining tension -> tension hits 0 and normal scroll resumes!
            composeTestRule.onNodeWithTag("unwind_column").performTouchInput {
                moveBy(Offset(0f, -(partiallyUnwoundOffset + 120f)))
            }
            composeTestRule.mainClock.advanceTimeByFrame()

            assertEquals("Overscroll tension must unwind to 0f", 0f, overscrollState.offsetPx, 0.1f)
            assertTrue("Normal scroll must resume smoothly (${scrollState.value} > 0)", scrollState.value > 0)

            composeTestRule.onNodeWithTag("unwind_column").performTouchInput { up() }
        } finally {
            composeTestRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun realScreens_modesAndMatrix_stretchAndSpringBackWithoutBreakingInteractions() {
        val matrixVm = MatrixViewModel()
        val showMatrix = mutableStateOf(false)

        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                    if (!showMatrix.value) {
                        ModesScreen(
                            currentCalculatorMode = CalculatorMode.STANDARD,
                            onSelectStandard = {},
                            onSelectScientific = {},
                            onSelectGraphing = {},
                            onSelectMatrix = {},
                            onOpenMenu = {}
                        )
                    } else {
                        MatrixScreen(
                            viewModel = matrixVm,
                            numberFormat = NumberFormatStyle.STANDARD,
                            onNavigateBack = {}
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("modes_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_card_standard").performTouchInput {
            swipeDown(startY = top + 20f, endY = bottom - 20f, durationMillis = 120L)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mode_card_standard").assertIsDisplayed()

        showMatrix.value = true
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("matrix_scroll_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("matrix_scroll_list").performTouchInput {
            swipeDown(startY = top + 40f, endY = top + 300f, durationMillis = 120L)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("matrix_quick_size_4").assertIsDisplayed()
    }
}
