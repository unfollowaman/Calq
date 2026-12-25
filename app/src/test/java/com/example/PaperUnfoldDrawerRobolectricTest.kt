package com.example

import android.animation.ValueAnimator
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CalculationRepository
import com.example.data.CalqDatabase
import com.example.data.FormulaBookmarkRepository
import com.example.data.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.ui.CalqAppShell
import com.example.ui.components.DrawerPaperUnfoldEasing
import com.example.ui.components.PaperUnfoldCameraDistanceKey
import com.example.ui.components.PaperUnfoldContentAlphaKey
import com.example.ui.components.PaperUnfoldCreaseAlphaKey
import com.example.ui.components.PaperUnfoldPivotXKey
import com.example.ui.components.PaperUnfoldPivotYKey
import com.example.ui.components.PaperUnfoldRotationYKey
import com.example.ui.components.PaperUnfoldScrimAlphaKey
import com.example.ui.components.PaperUnfoldViewportScaleKey
import com.example.ui.components.computeAngularVelocityDegPerSec
import com.example.ui.components.computePaperUnfoldFrame
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xxhdpi")
class PaperUnfoldDrawerRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        setAnimatorDurationScale(1f)
    }

    @After
    fun tearDown() {
        setAnimatorDurationScale(1f)
    }

    private fun setAnimatorDurationScale(scale: Float) {
        ReflectionHelpers.callStaticMethod<Unit>(
            ValueAnimator::class.java,
            "setDurationScale",
            ReflectionHelpers.ClassParameter.from(Float::class.javaPrimitiveType, scale)
        )
    }

    @Test
    fun paperUnfoldFrame_mapsAngleCreaseScrimAndCurvePhysicsAccurately() {
        val folded = computePaperUnfoldFrame(-95f)
        assertEquals(-95f, folded.rotationYDeg, 0.001f)
        assertEquals(0f, folded.openProgress, 0.001f)
        assertEquals(0f, folded.visibilityAlpha, 0.001f)
        assertEquals(0f, folded.contentAlpha, 0.001f)
        assertEquals(1f, folded.viewportScale, 0.001f)
        assertEquals(0f, folded.outerEdgeShadowAlpha, 0.001f)
        assertEquals(CalqMotion.drawerMaxCreaseAlpha, folded.creaseAlpha, 0.001f)
        assertEquals(0f, folded.scrimAlpha, 0.001f)
        assertEquals(16f, folded.cameraDistanceMultiplier, 0.001f)

        // Entry alpha fades smoothly across -92deg..-82deg as paper clears the left bezel
        val clearingBezel = computePaperUnfoldFrame(-87f)
        assertEquals(0.5f, clearingBezel.visibilityAlpha, 0.001f)
        val pastEntry = computePaperUnfoldFrame(-82f)
        assertEquals(1f, pastEntry.visibilityAlpha, 0.001f)

        val halfway = computePaperUnfoldFrame(-47.5f)
        assertEquals(0.5f, halfway.openProgress, 0.001f)
        assertEquals(CalqMotion.drawerMaxCreaseAlpha * 0.5f, halfway.creaseAlpha, 0.001f)
        assertEquals(CalqMotion.drawerMaxScrimAlpha * 0.5f, halfway.scrimAlpha, 0.001f)
        assertEquals(0.65f, halfway.contentAlpha, 0.001f)
        assertTrue(halfway.outerEdgeShadowAlpha > 0.2f)
        assertTrue(halfway.viewportScale < 1f && halfway.viewportScale > 0.985f)

        val open = computePaperUnfoldFrame(0f)
        assertEquals(0f, open.rotationYDeg, 0.001f)
        assertEquals(1f, open.openProgress, 0.001f)
        assertEquals(0f, open.creaseAlpha, 0.001f)
        assertEquals(1f, open.contentAlpha, 0.001f)
        assertEquals(0f, open.contentOffsetXDp, 0.001f)
        assertEquals(0.985f, open.viewportScale, 0.001f)
        assertEquals(CalqMotion.drawerMaxScrimAlpha, open.scrimAlpha, 0.001f)

        // Reduced motion keeps background viewport static
        val reducedMid = computePaperUnfoldFrame(-47.5f, reducedMotion = true)
        assertEquals(1f, reducedMid.viewportScale, 0.001f)
        assertEquals(0f, reducedMid.viewportOffsetXDp, 0.001f)

        // Angular velocity mapping preserves gesture direction & reasonable bounded magnitude
        val flingOpenDegSec = computeAngularVelocityDegPerSec(velocityPxPerSec = 1920f, drawerWidthPx = 960f)
        assertEquals(190f, flingOpenDegSec, 0.1f)
        val clampedFlick = computeAngularVelocityDegPerSec(velocityPxPerSec = 50000f, drawerWidthPx = 960f)
        assertEquals(1200f, clampedFlick, 0.1f)

        // Crisp deceleration curve: cubic-bezier(0.22, 1, 0.36, 1) opens fast and never overshoots 1.0
        val earlyProgress = DrawerPaperUnfoldEasing.transform(0.3f)
        assertTrue("Expected crisp early unfold (> 0.65), was $earlyProgress", earlyProgress > 0.65f)
        assertTrue("Expected no rubbery overshoot (<= 1.0), was $earlyProgress", earlyProgress <= 1f)
        assertEquals(1f, DrawerPaperUnfoldEasing.transform(1f), 0.0001f)
        assertTrue(CalqMotion.drawerFoldDurationMs < CalqMotion.drawerUnfoldDurationMs)
    }

    @Test
    fun appShell_drawerUnfoldsIn3DPerspectiveFromMinus95ToZeroAndFoldsBackOnScrimTap() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalqAppShell(
                            calculatorViewModel = calcVm,
                            settingsViewModel = settingsVm,
                            savedCalculationsViewModel = savedVm,
                            unitConverterViewModel = converterVm,
                            formulaLibraryViewModel = formulaVm,
                            graphingViewModel = graphVm,
                            matrixViewModel = matrixVm
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            val perspectiveNode = composeTestRule.onNodeWithTag("paper_unfold_perspective_container")
            val viewportNode = composeTestRule.onNodeWithTag("paper_unfold_viewport_container")
            val closedSemantics = perspectiveNode.fetchSemanticsNode().config
            assertEquals(-95f, closedSemantics[PaperUnfoldRotationYKey], 0.01f)
            assertEquals(0f, closedSemantics[PaperUnfoldPivotXKey], 0.001f)
            assertEquals(0.5f, closedSemantics[PaperUnfoldPivotYKey], 0.001f)
            assertEquals(
                16f * composeTestRule.density.density,
                closedSemantics[PaperUnfoldCameraDistanceKey],
                0.05f
            )
            assertEquals(CalqMotion.drawerMaxCreaseAlpha, closedSemantics[PaperUnfoldCreaseAlphaKey], 0.01f)
            assertEquals(0f, closedSemantics[PaperUnfoldScrimAlphaKey], 0.01f)
            assertEquals(1f, viewportNode.fetchSemanticsNode().config[PaperUnfoldViewportScaleKey], 0.001f)
            composeTestRule.onNodeWithTag("paper_unfold_scrim").assertDoesNotExist()
            composeTestRule.onNodeWithTag("paper_unfold_edge_shadow").assertDoesNotExist()

            val closedBounds = composeTestRule.onNodeWithTag("navigation_drawer_sheet").getUnclippedBoundsInRoot()
            assertEquals(0f, closedBounds.left.value, 1f)

            // Pause autoAdvance to inspect mid-swing 3D rotation, pinned left edge, fading crease shadow, edge shadow, and viewport recess
            composeTestRule.mainClock.autoAdvance = false
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.mainClock.advanceTimeBy(140L)

            val midSemantics = perspectiveNode.fetchSemanticsNode().config
            val midAngle = midSemantics[PaperUnfoldRotationYKey]
            val midCrease = midSemantics[PaperUnfoldCreaseAlphaKey]
            val midScrim = midSemantics[PaperUnfoldScrimAlphaKey]
            val midViewportScale = viewportNode.fetchSemanticsNode().config[PaperUnfoldViewportScaleKey]
            assertTrue("Expected mid-unfold rotationY in (-95, 0), was $midAngle", midAngle > -95f && midAngle < 0f)
            assertTrue("Expected crease shadow fading below max during unfold, was $midCrease", midCrease > 0f && midCrease < CalqMotion.drawerMaxCreaseAlpha)
            assertTrue("Expected scrim fading in during unfold, was $midScrim", midScrim > 0f && midScrim < CalqMotion.drawerMaxScrimAlpha)
            assertTrue("Expected viewport depth recess mid-unfold, was $midViewportScale", midViewportScale < 1f)
            composeTestRule.onNodeWithTag("paper_unfold_crease_shadow").assertExists()
            composeTestRule.onNodeWithTag("paper_unfold_edge_shadow").assertExists()

            val midBounds = composeTestRule.onNodeWithTag("navigation_drawer_sheet").getUnclippedBoundsInRoot()
            assertTrue("Left hinge edge must stay pinned at x=0dp (was ${midBounds.left})", kotlin.math.abs(midBounds.left.value) <= 1f)

            // Finish unfold (~420ms total)
            composeTestRule.mainClock.advanceTimeBy(350L)
            composeTestRule.mainClock.autoAdvance = true
            composeTestRule.waitForIdle()

            val openSemantics = perspectiveNode.fetchSemanticsNode().config
            assertEquals(0f, openSemantics[PaperUnfoldRotationYKey], 0.01f)
            assertEquals(0f, openSemantics[PaperUnfoldCreaseAlphaKey], 0.001f)
            assertEquals(1f, openSemantics[PaperUnfoldContentAlphaKey], 0.001f)
            assertEquals(CalqMotion.drawerMaxScrimAlpha, openSemantics[PaperUnfoldScrimAlphaKey], 0.01f)
            assertEquals(0.985f, viewportNode.fetchSemanticsNode().config[PaperUnfoldViewportScaleKey], 0.001f)
            composeTestRule.onNodeWithTag("paper_unfold_crease_shadow").assertDoesNotExist()
            composeTestRule.onNodeWithTag("paper_unfold_edge_shadow").assertExists()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()

            val openBounds = composeTestRule.onNodeWithTag("navigation_drawer_sheet").getUnclippedBoundsInRoot()
            assertEquals(0f, openBounds.left.value, 1f)
            assertEquals(320f, openBounds.right.value, 1f)

            // Tap backdrop scrim to fold shut (~300ms)
            composeTestRule.mainClock.autoAdvance = false
            composeTestRule.onNodeWithTag("paper_unfold_scrim").performClick()
            composeTestRule.mainClock.advanceTimeBy(340L)
            composeTestRule.mainClock.autoAdvance = true
            composeTestRule.waitForIdle()

            val reClosedSemantics = perspectiveNode.fetchSemanticsNode().config
            assertEquals(-95f, reClosedSemantics[PaperUnfoldRotationYKey], 0.01f)
            assertEquals(0f, reClosedSemantics[PaperUnfoldScrimAlphaKey], 0.01f)
            composeTestRule.onNodeWithTag("paper_unfold_scrim").assertDoesNotExist()
        } finally {
            composeTestRule.mainClock.autoAdvance = true
            db.close()
        }
    }

    @Test
    fun appShell_leftEdgeSwipeUnfoldsDrawerAndLeftSwipeFoldsClose() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalqAppShell(
                            calculatorViewModel = calcVm,
                            settingsViewModel = settingsVm,
                            savedCalculationsViewModel = savedVm,
                            unitConverterViewModel = converterVm,
                            formulaLibraryViewModel = formulaVm,
                            graphingViewModel = graphVm,
                            matrixViewModel = matrixVm
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            val perspectiveNode = composeTestRule.onNodeWithTag("paper_unfold_perspective_container")

            // Swipe right from left bezel to unfold drawer
            composeTestRule.onNodeWithTag("calculator_portrait_layout").performTouchInput {
                swipeRight(startX = 4f, endX = 520f)
            }
            composeTestRule.waitForIdle()
            assertEquals(0f, perspectiveNode.fetchSemanticsNode().config[PaperUnfoldRotationYKey], 0.01f)
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()

            // Swipe left across drawer to fold shut back to -95deg
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").performTouchInput {
                swipeLeft(startX = 500f, endX = 40f)
            }
            composeTestRule.waitForIdle()
            assertEquals(-95f, perspectiveNode.fetchSemanticsNode().config[PaperUnfoldRotationYKey], 0.01f)
        } finally {
            db.close()
        }
    }

    @Test
    fun appShell_reducedMotionSnapsPaperUnfoldInstantaneously() {
        setAnimatorDurationScale(0f)
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        val prefsRepo = InMemoryPreferencesRepository()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()), prefsRepo)
        val settingsVm = SettingsViewModel(prefsRepo)
        val savedVm = SavedCalculationsViewModel(SavedCalculationRepository(db.savedCalculationDao()))
        val converterVm = UnitConverterViewModel()
        val formulaVm = FormulaLibraryViewModel(FormulaBookmarkRepository(db.formulaBookmarkDao()))
        val graphVm = GraphingViewModel(prefsRepo)
        val matrixVm = MatrixViewModel()

        try {
            composeTestRule.setContent {
                CalqTheme {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalqAppShell(
                            calculatorViewModel = calcVm,
                            settingsViewModel = settingsVm,
                            savedCalculationsViewModel = savedVm,
                            unitConverterViewModel = converterVm,
                            formulaLibraryViewModel = formulaVm,
                            graphingViewModel = graphVm,
                            matrixViewModel = matrixVm
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            val perspectiveNode = composeTestRule.onNodeWithTag("paper_unfold_perspective_container")
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals(0f, perspectiveNode.fetchSemanticsNode().config[PaperUnfoldRotationYKey], 0.01f)

            composeTestRule.onNodeWithTag("drawer_close_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals(-95f, perspectiveNode.fetchSemanticsNode().config[PaperUnfoldRotationYKey], 0.01f)
        } finally {
            db.close()
        }
    }
}
