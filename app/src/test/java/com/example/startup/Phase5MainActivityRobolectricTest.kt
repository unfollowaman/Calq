package com.example.startup

import com.example.R
import com.example.MainActivity

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.core.view.WindowCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.DataStorePreferencesRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase5MainActivityRobolectricTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun mainActivity_usesStartingSplashTheme_releasesSplashAndAppliesSavedDarkAccentAndBarsOnFirstLaunch() {
        val repo = DataStorePreferencesRepository(context)
        runBlocking {
            repo.setThemeMode(AppThemeMode.DARK)
            repo.setAccentColor(AccentColorPreset.COBALT_AMBER)
        }

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeRule.waitForIdle()
            scenario.onActivity { activity ->
                val activityInfo = activity.packageManager.getActivityInfo(activity.componentName, 0)
                assertEquals(R.style.Theme_Calq_Starting, activityInfo.themeResource)

                val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                assertFalse(
                    "Dark theme launch must set light status bars false",
                    controller.isAppearanceLightStatusBars
                )
                assertFalse(
                    "Dark theme launch must set light nav bars false",
                    controller.isAppearanceLightNavigationBars
                )
            }
            composeRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
            composeRule.onNodeWithTag("navigation_drawer_sheet").assertDoesNotExist()

            // Verify warm recreate preserves saved dark theme & status bar config cleanly
            scenario.recreate()
            composeRule.waitForIdle()
            scenario.onActivity { activity ->
                val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                assertFalse(controller.isAppearanceLightStatusBars)
            }
            composeRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
        }
    }

    @Test
    fun mainActivity_savedLightAndSystemThemeChanges_applyMatchingSystemBarContrast() {
        val repo = DataStorePreferencesRepository(context)
        runBlocking {
            repo.setThemeMode(AppThemeMode.LIGHT)
            repo.setAccentColor(AccentColorPreset.VIOLET_STEEL)
        }

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeRule.waitForIdle()
            scenario.onActivity { activity ->
                val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                assertTrue(
                    "Light theme launch must set light status bars true",
                    controller.isAppearanceLightStatusBars
                )
            }
            composeRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
        }

        // Switch to SYSTEM theme and toggle system night mode between launches
        runBlocking { repo.setThemeMode(AppThemeMode.SYSTEM) }
        val originalUiMode = context.resources.configuration.uiMode
        try {
            context.resources.configuration.uiMode =
                (originalUiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                    Configuration.UI_MODE_NIGHT_YES

            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                composeRule.waitForIdle()
                scenario.onActivity { activity ->
                    val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    assertFalse(
                        "SYSTEM mode under dark UI_MODE_NIGHT_YES must use dark status bar icons",
                        controller.isAppearanceLightStatusBars
                    )
                }
                composeRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
            }
        } finally {
            context.resources.configuration.uiMode = originalUiMode
        }
    }

    @Test
    @Config(sdk = [28])
    fun mainActivity_api28PreAndroid12CompatSplashTheme_launchesAndRendersCleanly() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeRule.waitForIdle()
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
            composeRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
            composeRule.onNodeWithTag("navigation_drawer_sheet").assertDoesNotExist()
        }
    }
}
