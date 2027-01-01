package com.example.startup

import com.example.MainActivity

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class MainActivityStartupRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_startupThemeReadiness_unblocksPreDrawAndRendersCalculator() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("calculator_portrait_layout").assertIsDisplayed()
        composeRule.onNodeWithTag("calculator_display").assertIsDisplayed()
    }
}
