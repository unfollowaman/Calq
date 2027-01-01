package com.example.startup

import android.animation.ValueAnimator
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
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
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.ui.CalqAppShell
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
    fun appShell_drawerOpensFlatWithoutPageUnfoldOrViewportScalingAndClosesCleanly() {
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

            composeTestRule.onNodeWithTag("paper_unfold_perspective_container").assertDoesNotExist()
            composeTestRule.onNodeWithTag("paper_unfold_viewport_container").assertDoesNotExist()
            composeTestRule.onNodeWithTag("paper_unfold_crease_shadow").assertDoesNotExist()
            composeTestRule.onNodeWithTag("paper_unfold_edge_shadow").assertDoesNotExist()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsNotDisplayed()

            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()
            val openBounds = composeTestRule.onNodeWithTag("navigation_drawer_sheet").getUnclippedBoundsInRoot()
            assertEquals(0f, openBounds.left.value, 1f)
            assertEquals(320f, openBounds.right.value, 1f)

            composeTestRule.onNodeWithTag("navigation_drawer_sheet").performTouchInput {
                swipeLeft(startX = 500f, endX = 40f)
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsNotDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    fun appShell_reducedMotionSnapsFlatDrawerOpenAndClosed() {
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

            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()

            composeTestRule.onNodeWithTag("drawer_close_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsNotDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    fun appShell_leftEdgeSwipeDoesNotOpenDrawer_onlyHamburgerTapOpensIt() {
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

            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsNotDisplayed()

            // Swipe right starting from the left edge over the calculator screen
            composeTestRule.onNodeWithTag("calculator_portrait_layout").performTouchInput {
                swipeRight(startX = 2f, endX = 450f)
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsNotDisplayed()

            // Explicit tap on the hamburger icon opens the drawer
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()
        } finally {
            db.close()
        }
    }
}
