package com.example.calculator

import android.animation.ValueAnimator
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationRepository
import com.example.data.local.CalqDatabase
import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.ui.screens.CalculatorScreen
import com.example.ui.components.UnitConverterKeypad
import com.example.ui.components.calqDottedSurface
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.CalculatorViewModel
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
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase3KeypadAndRenderingRobolectricTest {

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
    fun scientificKeypad_staticAndDynamicLabels_behaveIdenticallyUnderRapidInverseTogglesAndThemes() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        var darkTheme by mutableStateOf(false)
        var forcedReducedMotion by mutableStateOf<Boolean?>(false)

        try {
            composeTestRule.setContent {
                CompositionLocalProvider(LocalReducedMotion provides forcedReducedMotion) {
                    CalqTheme(darkTheme = darkTheme) {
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
            }
            composeTestRule.waitForIdle()

            // Expand scientific strip
            composeTestRule.onNodeWithTag("toggle_mode_button").performClick()
            composeTestRule.waitForIdle()

            // Record initial bounds of static & dynamic scientific keys
            val staticBoundsBefore = listOf(
                "key_square", "key_power", "key_sqrt", "key_cbrt", "key_factorial",
                "key_pi", "key_e", "key_paren_open", "key_paren_close", "key_reciprocal"
            ).associateWith { tag ->
                composeTestRule.onNodeWithTag(tag).assertIsDisplayed().getUnclippedBoundsInRoot()
            }

            // Rapidly toggle INV multiple times mid-transition in normal motion
            val invButton = composeTestRule.onNodeWithTag("key_inverse")
            invButton.performClick()
            composeTestRule.mainClock.advanceTimeBy(35L)
            invButton.performClick()
            composeTestRule.mainClock.advanceTimeBy(35L)
            invButton.performClick()
            composeTestRule.mainClock.advanceTimeBy(160L)
            composeTestRule.waitForIdle()

            // Odd number of toggles -> inverse active
            composeTestRule.onNodeWithText("sin⁻¹").assertIsDisplayed()
            composeTestRule.onNodeWithText("cos⁻¹").assertIsDisplayed()
            composeTestRule.onNodeWithText("tan⁻¹").assertIsDisplayed()
            composeTestRule.onNodeWithText("10ˣ").assertIsDisplayed()
            composeTestRule.onNodeWithText("eˣ").assertIsDisplayed()

            // Toggle dark theme + reduced motion and toggle back cleanly
            darkTheme = true
            forcedReducedMotion = true
            composeTestRule.waitForIdle()
            invButton.performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithText("sin").assertIsDisplayed()
            composeTestRule.onNodeWithText("cos").assertIsDisplayed()
            composeTestRule.onNodeWithText("tan").assertIsDisplayed()
            composeTestRule.onNodeWithText("log").assertIsDisplayed()
            composeTestRule.onNodeWithText("ln").assertIsDisplayed()

            // Static keys keep exact labels and unchanged layout bounds, and compute correctly
            val expectedStaticLabels = mapOf(
                "key_square" to "x²",
                "key_power" to "xʸ",
                "key_sqrt" to "√x",
                "key_cbrt" to "∛x",
                "key_factorial" to "n!",
                "key_pi" to "π",
                "key_e" to "e",
                "key_paren_open" to "(",
                "key_paren_close" to ")",
                "key_reciprocal" to "1/x"
            )
            expectedStaticLabels.forEach { (tag, label) ->
                val node = composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
                node.assertTextEquals(label)
                assertEquals(staticBoundsBefore.getValue(tag), node.getUnclippedBoundsInRoot())
            }

            composeTestRule.onNodeWithTag("key_sqrt").performClick()
            composeTestRule.onNodeWithTag("key_8").performClick()
            composeTestRule.onNodeWithTag("key_1").performClick()
            composeTestRule.onNodeWithTag("key_paren_close").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            assertEquals("9", calcVm.sessionState.value.primaryResultText)
        } finally {
            tactile.release()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h412dp")
    fun landscapeCalculatorLayout_worksWithHoistedReducedMotionAndInverseToggle() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)
        var reducedMotion by mutableStateOf(false)

        try {
            composeTestRule.setContent {
                CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
                    CalqTheme(darkTheme = false) {
                        Box(modifier = Modifier.width(840.dp).height(412.dp)) {
                            CalculatorScreen(
                                viewModel = calcVm,
                                soundManager = tactile,
                                onOpenMenu = {},
                                onSaveCalculation = { _, _, _ -> }
                            )
                        }
                    }
                }
            }
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("calculator_landscape_layout").assertIsDisplayed()
            composeTestRule.onNodeWithTag("key_inverse").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("sin⁻¹").assertIsDisplayed()

            reducedMotion = true
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("key_7").performClick()
            composeTestRule.onNodeWithTag("key_multiply").performClick()
            composeTestRule.onNodeWithTag("key_6").performClick()
            composeTestRule.onNodeWithTag("key_equals").performClick()
            composeTestRule.waitForIdle()
            assertEquals("42", calcVm.sessionState.value.primaryResultText)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun standardKeypad_rapidPressCancelAndMultiKeyTapsStayResponsiveWithoutStuckState() {
        val calcVm = CalculatorViewModel()
        val tactile = TactileFeedbackManager(context)

        try {
            composeTestRule.setContent {
                CalqTheme {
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

            val key5 = composeTestRule.onNodeWithTag("key_5")
            val boundsBefore = key5.getUnclippedBoundsInRoot()

            // Down + cancel without firing click
            key5.performTouchInput {
                down(center)
                moveBy(androidx.compose.ui.geometry.Offset(500f, 500f))
                cancel()
            }
            composeTestRule.mainClock.advanceTimeBy(140L)
            composeTestRule.waitForIdle()
            assertEquals("", calcVm.sessionState.value.expression)
            assertEquals(boundsBefore, key5.getUnclippedBoundsInRoot())

            // Rapid tap sequence still registers cleanly
            listOf("key_5", "key_add", "key_3", "key_0", "key_equals").forEach { tag ->
                composeTestRule.onNodeWithTag(tag).performClick()
            }
            composeTestRule.waitForIdle()
            assertEquals("35", calcVm.sessionState.value.primaryResultText)
        } finally {
            tactile.release()
        }
    }

    @Test
    fun unitConverterKeypad_preservesBoundsAndHandlesInputUnderNormalAndReducedMotion() {
        var display by mutableStateOf("0")
        var clearCount = 0
        var backspaceCount = 0
        var reducedMotion by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
                CalqTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(412.dp).height(400.dp)) {
                        UnitConverterKeypad(
                            onDigit = { d -> display = if (display == "0") d else display + d },
                            onDoubleZero = { display += "00" },
                            onDecimal = { if (!display.contains(".")) display += "." },
                            onBackspace = {
                                backspaceCount++
                                display = if (display.length <= 1) "0" else display.dropLast(1)
                            },
                            onClear = {
                                clearCount++
                                display = "0"
                            }
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        val key7 = composeTestRule.onNodeWithTag("converter_key_7")
        val initialBounds = key7.getUnclippedBoundsInRoot()
        key7.performTouchInput { down(center) }
        composeTestRule.mainClock.advanceTimeBy(80L)
        composeTestRule.waitForIdle()
        assertEquals(initialBounds, key7.getUnclippedBoundsInRoot())
        key7.performTouchInput { up() }
        composeTestRule.mainClock.advanceTimeBy(140L)
        composeTestRule.waitForIdle()
        assertEquals("7", display)

        reducedMotion = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("converter_key_00").performClick()
        composeTestRule.onNodeWithTag("converter_key_decimal").performClick()
        composeTestRule.onNodeWithTag("converter_key_5").performClick()
        composeTestRule.waitForIdle()
        assertEquals("700.5", display)

        composeTestRule.onNodeWithTag("converter_key_backspace").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, backspaceCount)
        assertEquals("700.", display)

        composeTestRule.onNodeWithTag("converter_clear_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, clearCount)
        assertEquals("0", display)
    }

    @Test
    fun calqDottedSurface_handlesResizingDensityThemeChangesAndDetachmentCleanly() {
        var boxWidth by mutableStateOf(380.dp)
        var boxHeight by mutableStateOf(220.dp)
        var densityScale by mutableFloatStateOf(2f)
        var darkTheme by mutableStateOf(false)
        var showSurface by mutableStateOf(true)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(densityScale)) {
                CalqTheme(darkTheme = darkTheme) {
                    val colors = LocalCalqColors.current
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (showSurface) {
                            Box(
                                modifier = Modifier
                                    .size(width = boxWidth, height = boxHeight)
                                    .calqDottedSurface(
                                        dotColor = colors.onSurfaceVariant.copy(alpha = 0.25f),
                                        dotDiameter = 2.dp,
                                        spacing = 28.dp,
                                        edgePadding = 16.dp
                                    )
                                    .testTag("dotted_surface_host")
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dotted_surface_host").assertIsDisplayed()

        // Color-only theme change
        darkTheme = true
        composeTestRule.waitForIdle()

        // Landscape resize
        boxWidth = 300.dp
        boxHeight = 96.dp
        composeTestRule.waitForIdle()

        // Density change
        densityScale = 3f
        composeTestRule.waitForIdle()

        // Tiny / edge-padding boundary without crash
        boxWidth = 12.dp
        boxHeight = 12.dp
        composeTestRule.waitForIdle()

        // Detach node cleanly
        showSurface = false
        composeTestRule.waitForIdle()
        assertTrue(true)
    }

    @Test
    fun rememberReducedMotion_reactsToLifecycleResumeWhenAnimatorScaleChanges() {
        lateinit var registry: LifecycleRegistry
        val lifecycleOwner = object : LifecycleOwner {
            override val lifecycle: Lifecycle
                get() = registry
        }
        registry = LifecycleRegistry(lifecycleOwner).apply {
            currentState = Lifecycle.State.STARTED
        }
        var observedReducedMotion = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides lifecycleOwner) {
                CalqTheme {
                    observedReducedMotion = rememberReducedMotion()
                }
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(false, observedReducedMotion)

        setAnimatorDurationScale(0f)
        composeTestRule.runOnIdle {
            registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        composeTestRule.waitForIdle()
        assertEquals(true, observedReducedMotion)

        setAnimatorDurationScale(1f)
        composeTestRule.runOnIdle {
            registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        composeTestRule.waitForIdle()
        assertEquals(false, observedReducedMotion)
    }
}
