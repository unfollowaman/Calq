package com.example.ui

import com.example.R

import android.content.Context
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.LayerDrawable
import android.util.DisplayMetrics
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.core.content.ContextCompat
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.CalqAppShell
import com.example.ui.components.CalqLogo
import com.example.ui.components.CalqLogoSizes
import com.example.ui.theme.CalqTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
class CalqBrandingRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun officialLogoResource_exists_decodesCleanly_andIsExact432Square() {
        val baseContext = ApplicationProvider.getApplicationContext<Context>()

        val options = BitmapFactory.Options().apply { inScaled = false }
        val bitmap = BitmapFactory.decodeResource(baseContext.resources, R.drawable.ic_launcher_foreground, options)
        assertNotNull("ic_launcher_foreground must decode cleanly", bitmap)
        assertEquals("Expected exact 432px width", 432, bitmap.width)
        assertEquals("Expected exact 432px height", 432, bitmap.height)
        assertEquals("Logo must keep 1:1 aspect ratio", bitmap.width, bitmap.height)

        val drawable = ContextCompat.getDrawable(baseContext, R.drawable.ic_launcher_foreground)
        assertNotNull("Drawable lookup for R.drawable.ic_launcher_foreground must succeed", drawable)
    }

    @Test
    fun adaptiveLauncherAndSplashResources_useNewUploadedIconAndBlackBackground() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val foreground = ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)
        assertNotNull(foreground)
        assertEquals(foreground!!.intrinsicWidth, foreground.intrinsicHeight)

        val backgroundColor = ContextCompat.getColor(context, R.color.ic_launcher_background)
        assertEquals(0xFF000000.toInt(), backgroundColor)

        val launcher = ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
        assertNotNull(launcher)
        assertTrue("ic_launcher should resolve as AdaptiveIconDrawable on API 33", launcher is AdaptiveIconDrawable)
        val adaptive = launcher as AdaptiveIconDrawable
        assertNotNull(adaptive.background)
        assertNotNull(adaptive.foreground)

        val roundLauncher = ContextCompat.getDrawable(context, R.mipmap.ic_launcher_round)
        assertNotNull(roundLauncher)
        assertTrue("ic_launcher_round should resolve as AdaptiveIconDrawable on API 33", roundLauncher is AdaptiveIconDrawable)

        val splashIcon = ContextCompat.getDrawable(context, R.drawable.calq_splash_icon)
        assertNotNull("Android 12+ splash icon drawable must exist", splashIcon)
        assertTrue(splashIcon is LayerDrawable)
        val splashLayer = splashIcon as LayerDrawable
        assertEquals(splashLayer.intrinsicWidth, splashLayer.intrinsicHeight)
        val density = context.resources.displayMetrics.density
        assertEquals((288f * density).toInt(), splashLayer.intrinsicWidth)
        assertEquals((144f * density).toInt(), splashLayer.getLayerWidth(1))
        assertEquals((144f * density).toInt(), splashLayer.getLayerHeight(1))
    }

    @Test
    fun calqLogo_rendersAcrossAllRequiredDisplaySizes_preservingSquareAspectRatio() {
        val sizes = listOf(
            32.dp,
            40.dp,
            48.dp,
            64.dp,
            80.dp,
            96.dp,
            120.dp,
            160.dp
        )

        composeTestRule.setContent {
            CalqTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    sizes.forEach { size ->
                        CalqLogo(
                            size = size,
                            contentDescription = "CALQ ${size.value.toInt()}",
                            modifier = Modifier.testTag("logo_${size.value.toInt()}")
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        sizes.forEach { size ->
            val node = composeTestRule.onNodeWithTag("logo_${size.value.toInt()}")
            node.performScrollTo()
            node.assertIsDisplayed()
            node.assertWidthIsEqualTo(size)
            node.assertHeightIsEqualTo(size)
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue(
                "Logo at $size must remain 1:1 square",
                abs(bounds.width.value - bounds.height.value) <= 0.5f
            )
        }
    }

    @Test
    fun calqLogo_constrainedParent_neverOverflowsAndStaysSquare() {
        composeTestRule.setContent {
            CalqTheme {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(90.dp)
                ) {
                    CalqLogo(
                        size = 120.dp,
                        modifier = Modifier.testTag("constrained_logo")
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val bounds = composeTestRule.onNodeWithTag("constrained_logo").getUnclippedBoundsInRoot()
        assertTrue("Width ${bounds.width} must not exceed 44.dp parent", bounds.width <= 44.5.dp)
        assertTrue("Height ${bounds.height} must not exceed 44.dp square fit", bounds.height <= 44.5.dp)
        assertTrue(
            "Constrained logo must keep 1:1 aspect ratio",
            abs(bounds.width.value - bounds.height.value) <= 0.5f
        )
    }

    @Test
    fun calqLogo_accessibilitySemantics_primaryAndDecorative() {
        composeTestRule.setContent {
            CalqTheme {
                Column {
                    CalqLogo(
                        size = CalqLogoSizes.Header,
                        contentDescription = "CALQ",
                        modifier = Modifier.testTag("primary_logo")
                    )
                    CalqLogo(
                        size = CalqLogoSizes.Compact,
                        contentDescription = null,
                        modifier = Modifier.testTag("decorative_logo")
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("primary_logo")
            .assertIsDisplayed()
            .assertContentDescriptionEquals("CALQ")

        composeTestRule.onNodeWithTag("decorative_logo")
            .assertExists()
    }

    @Test
    fun calculatorScreen_omitsHeaderLogoNearHamburger_preservingControls() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()))
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme {
                    CalculatorScreen(
                        viewModel = calcVm,
                        soundManager = tactile,
                        onOpenMenu = {},
                        onSaveCalculation = { _, _, _ -> }
                    )
                }
            }
            composeTestRule.waitForIdle()

            val menuNode = composeTestRule.onNodeWithTag("hamburger_menu_button")
            val switcherNode = composeTestRule.onNodeWithTag("mode_switcher_button")
            val shareNode = composeTestRule.onNodeWithTag("share_calculation_button")
            val saveNode = composeTestRule.onNodeWithTag("save_calculation_button")
            val sciNode = composeTestRule.onNodeWithTag("toggle_mode_button")

            composeTestRule.onNodeWithTag("calculator_brand_logo").assertDoesNotExist()
            menuNode.assertIsDisplayed()
            switcherNode.assertIsDisplayed()
            shareNode.assertIsDisplayed()
            saveNode.assertIsDisplayed()
            sciNode.assertIsDisplayed()

            val menuLeft = menuNode.getUnclippedBoundsInRoot().left
            val switcherLeft = switcherNode.getUnclippedBoundsInRoot().left
            val shareLeft = shareNode.getUnclippedBoundsInRoot().left
            val saveLeft = saveNode.getUnclippedBoundsInRoot().left
            val sciLeft = sciNode.getUnclippedBoundsInRoot().left

            assertTrue(
                "Header order must be Hamburger < ModeSwitcher < Share < Save < Scientific",
                menuLeft < switcherLeft && switcherLeft < shareLeft && shareLeft < saveLeft && saveLeft < sciLeft
            )
        } finally {
            tactile.release()
            db.close()
        }
    }

    @Test
    fun aboutScreen_displaysOfficialLogo_andPreservesExistingRows() {
        composeTestRule.setContent {
            CalqTheme {
                AboutScreen(onOpenMenu = {})
            }
        }
        composeTestRule.waitForIdle()

        val logo = composeTestRule.onNodeWithTag("about_brand_logo")
        logo.assertIsDisplayed()
        logo.assertContentDescriptionEquals("CALQ")
        logo.assertWidthIsEqualTo(CalqLogoSizes.About)
        logo.assertHeightIsEqualTo(CalqLogoSizes.About)

        composeTestRule.onNodeWithTag("about_version_text").assertExists()
        composeTestRule.onNodeWithTag("about_licenses_button").assertExists()
        composeTestRule.onNodeWithTag("about_acknowledgments_button").assertExists()
    }

    @Test
    fun appShell_drawerAndNavigation_displaysOfficialLogoAcrossCalculatorDrawerAndAbout() {
        val context = ApplicationProvider.getApplicationContext<Context>()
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

            // Top bar omits the CALQ icon near the hamburger menu
            composeTestRule.onNodeWithTag("calculator_brand_logo").assertDoesNotExist()

            // Open navigation drawer and verify drawer brand logo
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()

            val drawerLogo = composeTestRule.onNodeWithTag("drawer_brand_logo")
            drawerLogo.assertIsDisplayed()
            drawerLogo.assertWidthIsEqualTo(CalqLogoSizes.Drawer)
            drawerLogo.assertHeightIsEqualTo(CalqLogoSizes.Drawer)

            // Navigate to About via drawer and verify About screen logo
            composeTestRule.onNodeWithTag("drawer_item_about")
                .performScrollTo()
                .performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("about_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("about_brand_logo").assertIsDisplayed()
        } finally {
            db.close()
        }
    }
}
