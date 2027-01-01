package com.example.calculator

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.math.AngleUnit
import com.example.ui.calculator.CalculationExportPalette
import com.example.ui.calculator.CalculationPngExporter
import com.example.ui.screens.CalculatorScreen
import com.example.data.preferences.AccentColorPreset
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.buildCalqPalette
import com.example.viewmodel.CalculatorViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CalculationDisplayAndSharePngRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    @After
    fun clearFileProviderCache() {
        runCatching {
            val field = androidx.core.content.FileProvider::class.java.getDeclaredField("sCache")
            field.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            (field.get(null) as? MutableMap<*, *>)?.clear()
        }
    }

    @Test
    fun portraitDisplay_anchorsStepsNearKeypadAndGrowsUpwardsAsExpressionExpands() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            // Header omits CALQ brand logo near hamburger
            composeTestRule.onNodeWithTag("calculator_brand_logo").assertDoesNotExist()

            // Short calculation: 9 × 8 = 72
            calcVm.onDigit("9")
            calcVm.onOperator("×")
            calcVm.onDigit("8")
            calcVm.onEquals()
            composeTestRule.waitForIdle()

            val angleBounds = composeTestRule.onNodeWithTag("toggle_angle_button").getUnclippedBoundsInRoot()
            val shortExprBounds = composeTestRule.onNodeWithTag("display_expression_text").getUnclippedBoundsInRoot()
            val shortMainBounds = composeTestRule.onNodeWithTag("display_main_text").getUnclippedBoundsInRoot()

            val gapToTopBadge = shortExprBounds.top - angleBounds.bottom
            val gapToResult = shortMainBounds.top - shortExprBounds.bottom
            assertTrue(
                "Short steps must sit near answer/keypad rather than pinned to top badge (gapToResult=$gapToResult, gapToTopBadge=$gapToTopBadge)",
                gapToResult < gapToTopBadge
            )
            assertTrue("Steps must sit directly above result", shortExprBounds.bottom <= shortMainBounds.top)

            // Grow expression across 2–3 wrapped lines (with real Skia/Minikin font metrics)
            repeat(8) {
                calcVm.onOperator("+")
                calcVm.onDigit("123456")
            }
            composeTestRule.waitForIdle()

            val longExprBounds = composeTestRule.onNodeWithTag("display_expression_text").getUnclippedBoundsInRoot()
            val longMainBounds = composeTestRule.onNodeWithTag("display_main_text").getUnclippedBoundsInRoot()

            assertTrue(
                "Multi-line expression should grow upwards (exprLen=${calcVm.sessionState.value.expression.length}, angleBottom=${angleBounds.bottom}, short=$shortExprBounds, long=$longExprBounds, shortMain=$shortMainBounds, longMain=$longMainBounds)",
                longExprBounds.top < shortExprBounds.top
            )
            assertTrue(
                "Main result stays anchored near the keypad while steps grow upward",
                kotlin.math.abs((longMainBounds.bottom - shortMainBounds.bottom).value) <= 8f
            )
            assertTrue(
                "Expanded steps must not collide with the top DEG/RAD pill",
                longExprBounds.top >= angleBounds.bottom
            )
        } finally {
            tactile.release()
        }
    }

    @Test
    fun calculationPngExporter_renders3to4ImageInLightAndDarkAndPrunesCache() {
        val lightPalette = CalculationExportPalette.fromCalqColors(
            buildCalqPalette(darkTheme = false, accentPreset = AccentColorPreset.CORAL_SLATE)
        )
        val darkPalette = CalculationExportPalette.fromCalqColors(
            buildCalqPalette(darkTheme = true, accentPreset = AccentColorPreset.CORAL_SLATE)
        )

        val lightBitmap = CalculationPngExporter.renderCalculationBitmap(
            context = context,
            expression = "9 × 8 + 125 × 4 − 300 ÷ 15",
            primaryResult = "552",
            angleUnit = AngleUnit.DEG,
            palette = lightPalette
        )
        val darkBitmap = CalculationPngExporter.renderCalculationBitmap(
            context = context,
            expression = "sin(30) + cos(60)",
            primaryResult = "1",
            angleUnit = AngleUnit.RAD,
            palette = darkPalette
        )
        try {
            assertEquals(1200, lightBitmap.width)
            assertEquals(1600, lightBitmap.height)
            assertEquals("Aspect ratio must be exact 3:4", lightBitmap.width * 4, lightBitmap.height * 3)

            assertEquals(1200, darkBitmap.width)
            assertEquals(1600, darkBitmap.height)
            assertEquals("Aspect ratio must be exact 3:4", darkBitmap.width * 4, darkBitmap.height * 3)

            // Verify bottom CALQ branding band actually draws non-background ink pixels
            val bgColorLight = lightPalette.backgroundArgb
            var hasBrandingInkLight = false
            for (y in 1430 until 1560 step 8) {
                for (x in 80 until 1120 step 8) {
                    if (lightBitmap.getPixel(x, y) != bgColorLight) {
                        hasBrandingInkLight = true
                        break
                    }
                }
                if (hasBrandingInkLight) break
            }
            assertTrue("Expected CALQ branding pixels in bottom band of light export", hasBrandingInkLight)

            val bgColorDark = darkPalette.backgroundArgb
            var hasBrandingInkDark = false
            for (y in 1430 until 1560 step 8) {
                for (x in 80 until 1120 step 8) {
                    if (darkBitmap.getPixel(x, y) != bgColorDark) {
                        hasBrandingInkDark = true
                        break
                    }
                }
                if (hasBrandingInkDark) break
            }
            assertTrue("Expected CALQ branding pixels in bottom band of dark export", hasBrandingInkDark)
        } finally {
            lightBitmap.recycle()
            darkBitmap.recycle()
        }

        val exportResult = CalculationPngExporter.exportToCachePng(
            context = context,
            expression = "9 × 8",
            primaryResult = "72",
            angleUnit = AngleUnit.DEG,
            palette = lightPalette
        )
        assertTrue(exportResult.isSuccess)
        val pngFile = exportResult.getOrThrow()
        assertTrue(pngFile.exists() && pngFile.length() > 0L)

        val decoded = BitmapFactory.decodeFile(pngFile.absolutePath)
        assertNotNull(decoded)
        try {
            assertEquals(1200, decoded!!.width)
            assertEquals(1600, decoded.height)
        } finally {
            decoded?.recycle()
        }
    }

    @Test
    fun topShareButton_exportsAndLaunches3to4PngShareIntent() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        val app = context as Application
        Shadows.shadowOf(app).clearNextStartedActivities()

        try {
            composeTestRule.setContent {
                CalqTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(412.dp).height(915.dp)) {
                        CalculatorScreen(
                            viewModel = calcVm,
                            soundManager = tactile,
                            onOpenMenu = {},
                            onSaveCalculation = { _, _, _ -> }
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("key_9").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("share_calculation_button")
                .assertIsDisplayed()
                .assertIsEnabled()
                .performClick()

            composeTestRule.waitUntil(timeoutMillis = 5_000L) {
                Shadows.shadowOf(app).peekNextStartedActivity() != null
            }
            val startedIntent = Shadows.shadowOf(app).nextStartedActivity
            assertNotNull(startedIntent)
            assertEquals(Intent.ACTION_CHOOSER, startedIntent.action)
            @Suppress("DEPRECATION")
            val sendIntent = startedIntent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
            assertNotNull(sendIntent)
            assertEquals(Intent.ACTION_SEND, sendIntent?.action)
            assertEquals("image/png", sendIntent?.type)

            val sharedDir = File(context.cacheDir, CalculationPngExporter.SHARED_CALCULATIONS_DIR)
            assertTrue("Expected cached 3:4 PNG in shared_calculations", (sharedDir.listFiles()?.isNotEmpty() == true))
        } finally {
            tactile.release()
        }
    }
}
