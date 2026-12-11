package com.example

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.math.AngleUnit
import com.example.math.GraphCompileResult
import com.example.math.GraphEvaluator
import com.example.ui.GraphExportPalette
import com.example.ui.GraphPngExporter
import com.example.ui.theme.buildCalqPalette
import com.example.viewmodel.GraphViewport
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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UxRefinementRobolectricTest {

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
}
