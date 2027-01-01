package com.example.ui

import android.animation.ValueAnimator
import android.content.Context
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.ui.CalqAppShell
import com.example.ui.components.computeHamburgerMorphGeometry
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
class HamburgerMorphTest {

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
    fun squishAndRotateGeometry_pullsOuterBarsToCenterFadesMiddleAndRotatesToX() {
        val start = computeHamburgerMorphGeometry(0f)
        assertEquals(-1f, start.topOffsetFactor, 0.0001f)
        assertEquals(1f, start.bottomOffsetFactor, 0.0001f)
        assertEquals(1f, start.middleAlpha, 0.0001f)
        assertEquals(1f, start.middleScaleX, 0.0001f)
        assertEquals(0f, start.topRotationDeg, 0.0001f)
        assertEquals(0f, start.bottomRotationDeg, 0.0001f)

        val midSquish = computeHamburgerMorphGeometry(0.225f)
        assertTrue(midSquish.topOffsetFactor > -1f && midSquish.topOffsetFactor < 0f)
        assertTrue(midSquish.bottomOffsetFactor < 1f && midSquish.bottomOffsetFactor > 0f)
        assertTrue(midSquish.middleAlpha in 0.01f..0.99f)
        assertEquals(0f, midSquish.topRotationDeg, 0.0001f)

        val squished = computeHamburgerMorphGeometry(0.45f)
        assertEquals(0f, squished.topOffsetFactor, 0.0001f)
        assertEquals(0f, squished.bottomOffsetFactor, 0.0001f)
        assertEquals(0f, squished.middleAlpha, 0.0001f)
        assertTrue(squished.topRotationDeg > 0f && squished.topRotationDeg < 45f)

        val end = computeHamburgerMorphGeometry(1f)
        assertEquals(0f, end.topOffsetFactor, 0.0001f)
        assertEquals(0f, end.bottomOffsetFactor, 0.0001f)
        assertEquals(0f, end.middleAlpha, 0.0001f)
        assertEquals(45f, end.topRotationDeg, 0.0001f)
        assertEquals(-45f, end.bottomRotationDeg, 0.0001f)
    }

    @Test
    fun appShell_hamburgerMenuMorphsOnDrawerOpenAndRevertsOnClose() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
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
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("hamburger_menu_button")
                .assertIsDisplayed()
                .assertContentDescriptionEquals("Open Navigation Menu")
                .performClick()

            composeTestRule.mainClock.advanceTimeBy(CalqMotion.hamburgerMorphDurationMs.toLong() + 80L)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("navigation_drawer_sheet").assertIsDisplayed()
            composeTestRule.onNodeWithTag("hamburger_menu_button")
                .assertContentDescriptionEquals("Close Navigation Menu")
            composeTestRule.onNodeWithTag("drawer_close_button")
                .assertIsDisplayed()
                .performClick()

            composeTestRule.mainClock.advanceTimeBy(CalqMotion.hamburgerMorphDurationMs.toLong() + 80L)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("hamburger_menu_button")
                .assertIsDisplayed()
                .assertContentDescriptionEquals("Open Navigation Menu")
        } finally {
            db.close()
        }
    }

    @Test
    fun appShell_reducedMotionSnapsHamburgerMorphCleanly() {
        setAnimatorDurationScale(0f)
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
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
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("hamburger_menu_button")
                .assertContentDescriptionEquals("Open Navigation Menu")
                .performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("hamburger_menu_button")
                .assertContentDescriptionEquals("Close Navigation Menu")
            composeTestRule.onNodeWithTag("drawer_close_button").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("hamburger_menu_button")
                .assertContentDescriptionEquals("Open Navigation Menu")
        } finally {
            db.close()
        }
    }
}
