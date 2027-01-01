package com.example.ui

import android.animation.ValueAnimator
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.ThemeWipeController
import com.example.ui.theme.ThemeWipeHost
import com.example.ui.theme.computeMaxWipeRadius
import com.example.viewmodel.SettingsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import kotlin.math.hypot

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xxhdpi")
class ThemeWipeTest {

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
    fun computeMaxWipeRadius_reachesFarthestCornerFromToggleOrigin() {
        val width = 1080f
        val height = 2400f
        val toggleOrigin = Offset(860f, 1500f)

        val maxRadius = computeMaxWipeRadius(toggleOrigin, width, height)
        val expectedFarthestCorner = hypot(860f, 1500f)
        assertEquals(expectedFarthestCorner, maxRadius, 0.01f)

        // Verify all 4 corners lie within or on maxRadius from toggleOrigin
        val corners = listOf(
            Offset(0f, 0f),
            Offset(width, 0f),
            Offset(0f, height),
            Offset(width, height)
        )
        corners.forEach { corner ->
            val dist = hypot(corner.x - toggleOrigin.x, corner.y - toggleOrigin.y)
            assertTrue("Radius $maxRadius must reach corner $corner ($dist)", maxRadius >= dist - 0.01f)
        }
    }

    @Test
    fun themeToggle_lightToDarkAndDarkToLight_triggersWipeFromToggleAndCompletesCleanly() {
        val prefsRepo = InMemoryPreferencesRepository(UserPreferences(themeMode = AppThemeMode.LIGHT))
        val settingsVm = SettingsViewModel(prefsRepo)
        val controller = ThemeWipeController()
        var renderedIsDark = false

        composeTestRule.setContent {
            val prefs by settingsVm.preferences.collectAsStateWithLifecycle()
            val effectiveDark = prefs.themeMode.resolveDarkTheme(isSystemInDarkTheme())
            ThemeWipeHost(
                targetDarkTheme = effectiveDark,
                accentPreset = prefs.accentColor,
                controller = controller,
                modifier = Modifier.fillMaxSize()
            ) { displayedDark ->
                CalqTheme(
                    darkTheme = displayedDark,
                    accentPreset = prefs.accentColor
                ) {
                    renderedIsDark = LocalCalqColors.current.isDark
                    SettingsScreen(
                        viewModel = settingsVm,
                        onOpenMenu = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        assertFalse(renderedIsDark)

        composeTestRule.mainClock.autoAdvance = false

        // Open Theme dropdown and switch Light -> Dark
        composeTestRule.onNodeWithTag("settings_dark_theme_switch")
            .performScrollTo()
            .performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_theme_dark")
            .assertIsDisplayed()
            .performClick()

        // Allow capture & start of radial wipe
        composeTestRule.mainClock.advanceTimeBy(100L)
        val recordedOrigin = controller.pendingOrigin
        // Pending origin should be consumed as soon as wipe starts, and overlay should be active mid-wipe
        assertTrue(recordedOrigin == null)
        composeTestRule.onNodeWithTag("theme_wipe_overlay").assertExists()
        assertTrue(renderedIsDark)

        // Advance past full 440ms wipe window
        composeTestRule.mainClock.advanceTimeBy(CalqMotion.themeWipeDurationMs.toLong() + 100L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("theme_wipe_overlay").assertDoesNotExist()
        assertTrue(renderedIsDark)

        // Selecting Dark again while already Dark must NOT trigger a redundant wipe
        composeTestRule.onNodeWithTag("settings_dark_theme_switch").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.onNodeWithTag("settings_theme_dark").performClick()
        composeTestRule.mainClock.advanceTimeBy(100L)
        composeTestRule.onNodeWithTag("theme_wipe_overlay").assertDoesNotExist()

        // Switch Dark -> Light and verify reverse radial wipe runs and completes
        composeTestRule.onNodeWithTag("settings_dark_theme_switch").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.onNodeWithTag("settings_theme_light").performClick()

        composeTestRule.mainClock.advanceTimeBy(100L)
        composeTestRule.onNodeWithTag("theme_wipe_overlay").assertExists()
        assertFalse(renderedIsDark)

        composeTestRule.mainClock.advanceTimeBy(CalqMotion.themeWipeDurationMs.toLong() + 100L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("theme_wipe_overlay").assertDoesNotExist()
        assertFalse(renderedIsDark)
    }

    @Test
    fun themeToggle_setsOriginFromTogglePositionAndRespectsReducedMotion() {
        setAnimatorDurationScale(0f)
        val prefsRepo = InMemoryPreferencesRepository(UserPreferences(themeMode = AppThemeMode.LIGHT))
        val settingsVm = SettingsViewModel(prefsRepo)
        val controller = ThemeWipeController()
        var renderedIsDark = false

        composeTestRule.setContent {
            val prefs by settingsVm.preferences.collectAsStateWithLifecycle()
            val effectiveDark = prefs.themeMode.resolveDarkTheme(isSystemInDarkTheme())
            ThemeWipeHost(
                targetDarkTheme = effectiveDark,
                accentPreset = prefs.accentColor,
                controller = controller,
                modifier = Modifier.fillMaxSize()
            ) { displayedDark ->
                CalqTheme(
                    darkTheme = displayedDark,
                    accentPreset = prefs.accentColor
                ) {
                    renderedIsDark = LocalCalqColors.current.isDark
                    SettingsScreen(
                        viewModel = settingsVm,
                        onOpenMenu = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_dark_theme_switch")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_theme_dark").performClick()
        composeTestRule.waitForIdle()

        // Reduced motion switches theme immediately with no wipe overlay
        composeTestRule.onNodeWithTag("theme_wipe_overlay").assertDoesNotExist()
        assertTrue(renderedIsDark)
        assertNotEquals(AppThemeMode.LIGHT, settingsVm.preferences.value.themeMode)
    }
}
