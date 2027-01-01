package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.math.AngleUnit
import com.example.math.GraphCompileResult
import com.example.math.GraphEvaluator
import com.example.math.NumberFormatStyle
import com.example.ui.screens.CalculatorScreen
import com.example.ui.graph.GraphExportPalette
import com.example.ui.graph.GraphPngExporter
import com.example.ui.screens.MatrixScreen
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.buildCalqPalette
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.GraphViewport
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.PlottedFunction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w960dp-h960dp-xxhdpi")
class UxRefinementRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun graphPngExporter_generates3to4PortraitPngAndValidFileProviderShareIntent() {
        val sinCompiled = (GraphEvaluator.compile("sin(x)") as GraphCompileResult.Success).compiled
        val quadCompiled = (GraphEvaluator.compile("0.2x^2 - 2") as GraphCompileResult.Success).compiled
        val hiddenCompiled = (GraphEvaluator.compile("cos(x)") as GraphCompileResult.Success).compiled

        val functions = listOf(
            PlottedFunction(id = "f1", expression = "sin(x)", colorArgb = 0xFFF43F50, isEnabled = true, compiled = sinCompiled),
            PlottedFunction(id = "f2", expression = "0.2x^2 - 2", colorArgb = 0xFF007A63, isEnabled = true, compiled = quadCompiled),
            PlottedFunction(id = "f3", expression = "cos(x)", colorArgb = 0xFF2B59C3, isEnabled = false, compiled = hiddenCompiled)
        )

        val palette = GraphExportPalette.fromCalqColors(
            buildCalqPalette(darkTheme = false, accentPreset = AccentColorPreset.CORAL_SLATE)
        )

        val exportResult = GraphPngExporter.exportToCachePng(
            context = context,
            functions = functions,
            viewport = GraphViewport(centerX = 0.0, centerY = 0.0, xSpan = 20.0),
            angleUnit = AngleUnit.RAD,
            palette = palette
        )

        assertTrue("PNG export should succeed: ${exportResult.exceptionOrNull()}", exportResult.isSuccess)
        val pngFile = exportResult.getOrThrow()
        assertTrue(pngFile.exists())
        assertTrue(pngFile.length() > 0L)
        assertTrue(pngFile.name.endsWith(".png"))

        // Verify exact 3:4 portrait aspect ratio (1200 x 1600)
        val decoded = BitmapFactory.decodeFile(pngFile.absolutePath)
        assertNotNull(decoded)
        assertEquals(GraphPngExporter.EXPORT_WIDTH_PX, decoded.width)
        assertEquals(GraphPngExporter.EXPORT_HEIGHT_PX, decoded.height)
        assertEquals(3 * decoded.height, 4 * decoded.width)
        decoded.recycle()

        // Verify native share chooser wraps ACTION_SEND with image/png and FileProvider content URI
        val chooserIntent = GraphPngExporter.createShareIntent(context, pngFile)
        assertEquals(Intent.ACTION_CHOOSER, chooserIntent.action)
        @Suppress("DEPRECATION")
        val targetIntent = chooserIntent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull(targetIntent)
        assertEquals(Intent.ACTION_SEND, targetIntent!!.action)
        assertEquals("image/png", targetIntent.type)
        assertTrue((targetIntent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        @Suppress("DEPRECATION")
        val streamUri = targetIntent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        assertNotNull(streamUri)
        assertEquals("content", streamUri!!.scheme)
        assertTrue(streamUri.authority!!.endsWith(".fileprovider"))

        pngFile.delete()
    }

    @Test
    fun dataStorePreferences_persistsSystemThemeAndMigratesLegacyBooleanSafely() = runTest {
        val prefsFile = File(context.cacheDir, "test_theme_${UUID.randomUUID()}.preferences_pb")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) { prefsFile }

            // 1. Seed ONLY the legacy boolean key `is_dark_theme = true` (simulating upgrade from older app version)
            dataStore.edit { it[booleanPreferencesKey("is_dark_theme")] = true }

            val repo = DataStorePreferencesRepository(dataStore)
            val migratedDark = repo.userPreferences.first()
            assertEquals(AppThemeMode.DARK, migratedDark.themeMode)
            assertTrue(migratedDark.isDarkTheme)

            // 2. Switch to System theme and verify persistence
            repo.setThemeMode(AppThemeMode.SYSTEM)
            val systemPrefs = repo.userPreferences.first()
            assertEquals(AppThemeMode.SYSTEM, systemPrefs.themeMode)
            assertFalse(systemPrefs.isDarkTheme)

            // 3. Switch to Light theme and verify persistence
            repo.setThemeMode(AppThemeMode.LIGHT)
            val lightPrefs = repo.userPreferences.first()
            assertEquals(AppThemeMode.LIGHT, lightPrefs.themeMode)
            assertFalse(lightPrefs.isDarkTheme)
        } finally {
            scope.cancel()
            prefsFile.delete()
        }
    }

    @Test
    fun landscapeCalculatorHeader_showsOnlyLogoAndBookmark_preservesPortraitAndStateAcrossRotation() {
        val db = Room.inMemoryDatabaseBuilder(context, CalqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val calcVm = CalculatorViewModel(CalculationRepository(db.calculationDao()))
        val tactile = TactileFeedbackManager(context)
        var simulateLandscape by mutableStateOf(true)

        try {
            // Prepare an active expression before rendering landscape
            calcVm.onDigit("2")
            calcVm.onDigit("5")
            calcVm.onOperator("×")
            calcVm.onDigit("4")
            assertEquals(CalculatorMode.STANDARD, calcVm.uiState.value.mode)

            composeTestRule.setContent {
                CalqTheme {
                    Box(
                        modifier = if (simulateLandscape) {
                            Modifier.width(900.dp).height(410.dp)
                        } else {
                            Modifier.width(412.dp).height(915.dp)
                        }
                    ) {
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

            // --- Verify streamlined Landscape header ---
            composeTestRule.onNodeWithTag("calculator_landscape_layout").assertIsDisplayed()
            composeTestRule.onNodeWithTag("calculator_landscape_header").assertIsDisplayed()

            val logoNode = composeTestRule.onNodeWithTag("calculator_brand_logo")
            val bookmarkNode = composeTestRule.onNodeWithTag("save_calculation_button")
            logoNode.assertIsDisplayed().assertContentDescriptionEquals("CALQ")
            bookmarkNode.assertIsDisplayed()

            // Verify square logo aspect ratio and restrained spacing immediately next to bookmark
            val logoBounds = logoNode.getUnclippedBoundsInRoot()
            val bookmarkBounds = bookmarkNode.getUnclippedBoundsInRoot()
            assertTrue(
                "Landscape logo must stay 1:1 square",
                abs(logoBounds.width.value - logoBounds.height.value) <= 0.5f
            )
            assertTrue("Bookmark must sit to the right of logo", bookmarkBounds.left >= logoBounds.right)
            assertTrue(
                "Spacing between logo and bookmark should remain compact (got ${bookmarkBounds.left - logoBounds.right})",
                (bookmarkBounds.left - logoBounds.right) <= 16.dp
            )

            // Verify full Landscape parity controls are present and mode dropdown/expand button stays hidden
            composeTestRule.onNodeWithTag("share_calculation_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("hamburger_menu_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("toggle_angle_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_inverse").assertIsDisplayed()
            composeTestRule.onNodeWithTag("toggle_mode_button").assertDoesNotExist()

            // Verify Scientific + Standard keypads are both automatically visible in Landscape
            composeTestRule.onNodeWithTag("key_sin").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_cos").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_sqrt").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_pi").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_7").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_equals").assertIsDisplayed()

            // Verify bookmark button is enabled for a valid active calculation
            bookmarkNode.assertIsEnabled()

            // Perform a live calculation step in Landscape (25 × 4 + 5 = 105)
            composeTestRule.onNodeWithTag("key_add").performClick()
            composeTestRule.onNodeWithTag("key_5").performClick()
            composeTestRule.waitForIdle()
            assertEquals("25 × 4 + 5", calcVm.uiState.value.expression)
            assertEquals("105", calcVm.uiState.value.primaryResultText)

            // --- Rotate back to Portrait and verify Portrait header is 100% intact & state preserved ---
            simulateLandscape = false
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
            val portraitLogoBounds = composeTestRule.onNodeWithTag("calculator_brand_logo")
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            val portraitShareBounds = composeTestRule.onNodeWithTag("share_calculation_button")
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            val portraitBookmarkBounds = composeTestRule.onNodeWithTag("save_calculation_button")
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            val portraitSciBounds = composeTestRule.onNodeWithTag("toggle_mode_button")
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            val portraitMenuBounds = composeTestRule.onNodeWithTag("hamburger_menu_button")
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            assertTrue(
                "Portrait header order must be Hamburger < Logo < Share < Save < Scientific",
                portraitMenuBounds.left < portraitLogoBounds.left &&
                    portraitLogoBounds.left < portraitShareBounds.left &&
                    portraitShareBounds.left < portraitBookmarkBounds.left &&
                    portraitBookmarkBounds.left < portraitSciBounds.left
            )
            composeTestRule.onNodeWithTag("toggle_angle_button").assertIsDisplayed()
            composeTestRule.onNodeWithTag("mode_menu_standard").assertDoesNotExist()

            // Persisted mode and active calculation state must remain intact
            assertEquals(CalculatorMode.STANDARD, calcVm.uiState.value.mode)
            assertEquals("25 × 4 + 5", calcVm.uiState.value.expression)
            assertEquals("105", calcVm.uiState.value.primaryResultText)
        } finally {
            tactile.release()
            db.close()
        }
    }

    @Test
    fun matrixScreen_verticalScrollComputesAndReveals4x4ResultCleanly() {
        val matrixVm = MatrixViewModel()
        composeTestRule.setContent {
            CalqTheme {
                Box(modifier = Modifier.width(412.dp).height(840.dp)) {
                    MatrixScreen(
                        viewModel = matrixVm,
                        numberFormat = NumberFormatStyle.STANDARD,
                        onOpenMenu = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("matrix_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("matrix_scroll_list").assertIsDisplayed()

        // Switch to 4x4 matrices (tall layout requiring auto-scroll to reveal result)
        composeTestRule.onNodeWithTag("matrix_quick_size_4").performClick()
        composeTestRule.waitForIdle()

        // Scroll to Compute button and trigger computation
        composeTestRule.onNodeWithTag("matrix_compute_button")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        // Result card must be composed immediately and visible after smooth reveal
        composeTestRule.onNodeWithTag("matrix_result_card")
            .performScrollTo()
            .assertIsDisplayed()
        assertEquals(1L, matrixVm.uiState.value.computeEventId)
    }
}

