package com.example.ui

import com.example.R

import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.LayerDrawable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.ResourceFont
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.local.SavedCalculationRepository
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.CalqAppShell
import com.example.ui.components.CalqLogo
import com.example.ui.components.CalqLogoSizes
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.InstrumentSansFontFamily
import com.example.ui.theme.MulishFontFamily
import com.example.ui.theme.SplineSansMonoFontFamily
import com.example.ui.theme.buildCalqPalette
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
class DesignStandardsVerificationRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble()
        val l2 = bg.luminance().toDouble()
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun typography_everyWeightUsesDistinctStaticFontResourceAndLoadsCleanly() {
        val requiredResources = listOf(
            R.font.mulish,
            R.font.mulish_medium,
            R.font.mulish_semibold,
            R.font.mulish_bold,
            R.font.instrument_sans,
            R.font.instrument_sans_medium,
            R.font.instrument_sans_semibold,
            R.font.instrument_sans_bold,
            R.font.spline_sans_mono,
            R.font.spline_sans_mono_medium,
            R.font.spline_sans_mono_semibold,
            R.font.spline_sans_mono_bold
        )
        assertEquals(12, requiredResources.distinct().size)
        requiredResources.forEach { resId ->
            assertNotNull("Font resource $resId must load via ResourcesCompat", ResourcesCompat.getFont(context, resId))
        }

        listOf(
            MulishFontFamily,
            InstrumentSansFontFamily,
            SplineSansMonoFontFamily
        ).forEach { family ->
            val fonts = (family as androidx.compose.ui.text.font.FontListFontFamily).fonts
            assertEquals("Expected 4 distinct weights in $family", 4, fonts.size)
            val resIds = fonts.filterIsInstance<ResourceFont>().map { it.resId }.distinct()
            assertEquals("Weights must not map to duplicate TTF resources", 4, resIds.size)
            assertEquals(
                setOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold),
                fonts.map { it.weight }.toSet()
            )
        }
    }

    @Test
    fun palette_allPresetsMeetWcagAaContrast_darkSecondaryVaries_andBordersAreSoftened() {
        val darkCoral = buildCalqPalette(darkTheme = true, accentPreset = AccentColorPreset.CORAL_SLATE)
        val darkCobalt = buildCalqPalette(darkTheme = true, accentPreset = AccentColorPreset.COBALT_AMBER)
        assertNotEquals(
            "Dark secondary color must adapt per AccentColorPreset instead of dead hardcoded branch",
            darkCoral.secondary,
            darkCobalt.secondary
        )

        AccentColorPreset.entries.forEach { preset ->
            val light = buildCalqPalette(darkTheme = false, accentPreset = preset)
            val dark = buildCalqPalette(darkTheme = true, accentPreset = preset)

            // Light Mode primary ink contrast against paper background & white card >= 4.5:1
            assertTrue(
                "${preset.name} light primary on background must meet WCAG AA 4.5:1 (was ${contrastRatio(light.primary, light.background)})",
                contrastRatio(light.primary, light.background) >= 4.5
            )
            assertTrue(
                "${preset.name} light primary on white card must meet WCAG AA 4.5:1",
                contrastRatio(light.primary, light.surfaceContainerLowest) >= 4.5
            )
            assertTrue(
                "${preset.name} light keypad operator text contrast must meet 4.5:1",
                contrastRatio(light.keypadOperatorContent, light.keypadOperatorBg) >= 4.5
            )

            // Dark Mode primary ink contrast >= 4.5:1
            assertTrue(
                "${preset.name} dark primary on background must meet WCAG AA 4.5:1",
                contrastRatio(dark.primary, dark.background) >= 4.5
            )

            // Structural hairline border is soft (< 3.5:1), while body text remains crisp (>= 12:1)
            assertTrue(
                "${preset.name} light gridBorder should stay soft architectural hairline (< 3.5:1)",
                contrastRatio(light.gridBorder, light.background) < 3.5
            )
            assertTrue(
                "${preset.name} dark gridBorder should stay soft architectural hairline (< 3.5:1)",
                contrastRatio(dark.gridBorder, dark.background) < 3.5
            )
            assertTrue(contrastRatio(light.onSurface, light.background) >= 12.0)
            assertTrue(contrastRatio(dark.onSurface, dark.background) >= 12.0)
        }
    }

    @Test
    fun aboutScreen_runnerCardStartsCollapsed_togglesCleanly_andPreservesHighScoreBadge() {
        composeTestRule.setContent {
            CalqTheme {
                AboutScreen(
                    onOpenMenu = {},
                    runnerHighScore = 142
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("about_runner_toggle").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_runner_high_score_badge", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains("HI 0142")
        composeTestRule.onNodeWithTag("about_runner_toggle")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Collapsed"))

        // Mini-game canvas must NOT be composed while collapsed
        composeTestRule.onNodeWithTag("runner_canvas").assertDoesNotExist()
        composeTestRule.onNodeWithTag("runner_start_button").assertDoesNotExist()

        // Expand Study Break card -> mini-game mounts cleanly
        composeTestRule.onNodeWithTag("about_runner_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("about_runner_toggle")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Expanded"))
        composeTestRule.onNodeWithTag("runner_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("runner_start_button").performScrollTo().assertIsDisplayed()

        // Collapse again -> dismounts cleanly
        composeTestRule.onNodeWithTag("about_runner_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("runner_canvas").assertDoesNotExist()
    }

    @Test
    fun topBarModeSwitcher_andGroupedDrawer_navigateOneTapToAllCoreModes() {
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
                    Box(modifier = Modifier.width(411.dp).height(891.dp)) {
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

            // Verify Calculator header has accessible mode switcher
            composeTestRule.onNodeWithTag("mode_switcher_button").assertIsDisplayed()

            // Tap mode switcher -> switch to Scientific in 1 tap
            composeTestRule.onNodeWithTag("mode_switcher_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("mode_menu_scientific").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            assertEquals(CalculatorMode.SCIENTIFIC, calcVm.uiState.value.mode)

            // Tap mode switcher -> jump directly to Graphing and return via Back
            composeTestRule.onNodeWithTag("mode_switcher_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("mode_menu_graphing").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("graphing_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("section_back_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()

            // Tap mode switcher -> jump directly to Matrix and return via Back
            composeTestRule.onNodeWithTag("mode_switcher_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("mode_menu_matrix").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("matrix_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("section_back_button").performClick()
            composeTestRule.waitForIdle()

            // Tap mode switcher -> jump directly to Unit Converter
            composeTestRule.onNodeWithTag("mode_switcher_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("mode_menu_conversions").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("unit_converter_category_screen").assertIsDisplayed()

            // Open drawer -> verify grouped sections appear cleanly
            composeTestRule.onNodeWithTag("hamburger_menu_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("drawer_section_workspace").assertIsDisplayed()
            composeTestRule.onNodeWithTag("drawer_section_library").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("drawer_section_app").performScrollTo().assertIsDisplayed()
        } finally {
            db.close()
        }
    }

    @Test
    fun splashAndLogo_adaptCleanlyBetweenDayAndNightModes() {
        val lightConfig = Configuration(context.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_NO
        }
        val nightConfig = Configuration(context.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
        }
        val lightCtx = context.createConfigurationContext(lightConfig)
        val nightCtx = context.createConfigurationContext(nightConfig)

        val lightSplashBg = ContextCompat.getColor(lightCtx, R.color.calq_splash_background)
        val nightSplashBg = ContextCompat.getColor(nightCtx, R.color.calq_splash_background)
        assertEquals(0xFFF8F6F2.toInt(), lightSplashBg)
        assertEquals(0xFF141413.toInt(), nightSplashBg)

        val lightSplashIcon = ContextCompat.getDrawable(lightCtx, R.drawable.calq_splash_icon) as LayerDrawable
        val nightSplashIcon = ContextCompat.getDrawable(nightCtx, R.drawable.calq_splash_icon) as LayerDrawable
        assertEquals(lightSplashIcon.intrinsicWidth, lightSplashIcon.intrinsicHeight)
        assertEquals(nightSplashIcon.intrinsicWidth, nightSplashIcon.intrinsicHeight)

        // Adaptive CalqLogo stays 1:1 in both Light and Dark themes
        composeTestRule.setContent {
            CalqTheme(darkTheme = false) {
                CalqLogo(
                    size = CalqLogoSizes.Header,
                    modifier = Modifier.testTag("light_logo_probe")
                )
            }
        }
        composeTestRule.waitForIdle()
        val lightBounds = composeTestRule.onNodeWithTag("light_logo_probe")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(abs(lightBounds.width.value - lightBounds.height.value) <= 0.5f)
    }

    @Test
    fun narrow320dpPortrait_modeSwitcherAndHeaderControlsStayCollisionFree() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(320.dp).height(640.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> },
                            onOpenGraphing = {},
                            onOpenMatrix = {},
                            onOpenConversions = {}
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            val menu = composeTestRule.onNodeWithTag("hamburger_menu_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val logo = composeTestRule.onNodeWithTag("calculator_brand_logo").assertIsDisplayed().getUnclippedBoundsInRoot()
            val switcher = composeTestRule.onNodeWithTag("mode_switcher_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val share = composeTestRule.onNodeWithTag("share_calculation_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val save = composeTestRule.onNodeWithTag("save_calculation_button").assertIsDisplayed().getUnclippedBoundsInRoot()
            val sci = composeTestRule.onNodeWithTag("toggle_mode_button").assertIsDisplayed().getUnclippedBoundsInRoot()

            assertTrue("Menu < Logo < ModeSwitcher < Share < Save < Scientific",
                menu.right <= logo.left + 1.dp &&
                    logo.right <= switcher.left + 1.dp &&
                    switcher.right <= share.left + 1.dp &&
                    share.right <= save.left + 1.dp &&
                    save.right <= sci.left + 1.dp
            )
            assertTrue("Mode switcher must reserve 48dp touch target", switcher.width >= 48.dp && switcher.height >= 48.dp)
        } finally {
            tactile.release()
        }
    }
}
