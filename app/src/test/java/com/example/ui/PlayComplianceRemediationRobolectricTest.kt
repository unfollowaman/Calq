package com.example.ui

import com.example.R

import android.content.Context
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.ui.screens.AboutScreen
import com.example.ui.graph.GraphPngExporter
import com.example.ui.theme.CalqTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class PlayComplianceRemediationRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tactileFeedbackManager_doesNotWriteWavCacheOnInitWhenSoundDisabled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cacheDir = context.cacheDir
        cacheDir.listFiles { _, name -> name.startsWith("click_") && name.endsWith(".wav") }
            ?.forEach { it.delete() }

        val manager = TactileFeedbackManager(context)
        try {
            val wavFiles = cacheDir.listFiles { _, name -> name.startsWith("click_") && name.endsWith(".wav") }
                ?.toList() ?: emptyList()
            assertTrue("Expected zero WAV files synthesized when sound defaults to OFF", wavFiles.isEmpty())
        } finally {
            manager.release()
        }
    }

    @Test
    fun graphPngExporter_pruneCache_removesExpiredAndExcessFiles() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.cacheDir, "test_graph_prune_${System.nanoTime()}").apply { mkdirs() }
        try {
            val nowMs = 10_000_000L
            val expiredFile = File(tempDir, "expired.png").apply {
                writeText("old")
                setLastModified(nowMs - GraphPngExporter.MAX_CACHE_AGE_MS - 1_000L)
            }
            val freshFiles = (1..8).map { idx ->
                File(tempDir, "fresh_$idx.png").apply {
                    writeText("f$idx")
                    setLastModified(nowMs - idx * 1_000L)
                }
            }

            GraphPngExporter.pruneCache(
                dir = tempDir,
                nowMs = nowMs,
                maxFiles = GraphPngExporter.MAX_CACHED_FILES,
                maxAgeMs = GraphPngExporter.MAX_CACHE_AGE_MS
            )

            assertFalse("Expired cache file should be deleted", expiredFile.exists())
            val remaining = tempDir.listFiles()?.toList() ?: emptyList()
            assertEquals("Fresh cache count should be capped at MAX_CACHED_FILES", GraphPngExporter.MAX_CACHED_FILES, remaining.size)
            assertTrue("Newest file must remain", freshFiles.first().exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun adaptiveIcons_includeMonochromeLayerOnApi33Plus() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val launcher = ContextCompat.getDrawable(context, R.mipmap.ic_launcher) as? AdaptiveIconDrawable
        val roundLauncher = ContextCompat.getDrawable(context, R.mipmap.ic_launcher_round) as? AdaptiveIconDrawable

        assertNotNull("Launcher icon must resolve as AdaptiveIconDrawable", launcher)
        assertNotNull("Round launcher icon must resolve as AdaptiveIconDrawable", roundLauncher)
        assertNotNull("Adaptive launcher icon must define monochrome layer", launcher!!.monochrome)
        assertNotNull("Round adaptive launcher icon must define monochrome layer", roundLauncher!!.monochrome)
    }

    @Test
    fun aboutScreen_privacyNoticeRow_opensOfflinePrivacyDialog() {
        composeTestRule.setContent {
            CalqTheme {
                AboutScreen(onOpenMenu = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("about_privacy_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("CALQ operates completely offline", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Close").performClick()
        composeTestRule.waitForIdle()
    }
}
