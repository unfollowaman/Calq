package com.example

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.data.preferences.AppThemeMode
import com.example.math.AngleUnit
import com.example.math.GraphCompileResult
import com.example.math.GraphEvaluator
import com.example.math.MathEngine
import com.example.math.SaveValidationResult
import com.example.ui.GraphPngExporter
import com.example.ui.MatrixResultScrollEasing
import com.example.ui.computeMatrixResultTargetScrollPx
import com.example.ui.computeResultScrollDurationMs
import com.example.ui.computeSignToggleTextFieldValue
import com.example.ui.isCalculatorLandscapeViewport
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.PlottedFunction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UxRefinementUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // -------------------------------------------------------------------------
    // Phase 1: 2-Row Display Hierarchy & Division-by-Zero Undefined Handling
    // -------------------------------------------------------------------------

    @Test
    fun calculatorDisplay_multiStepExpression_showsLiveResultNeverLastOperand() = runTest {
        val vm = CalculatorViewModel()
        // Enter: 25 × 4 + 60 ÷ 3 -> 100 + 20 = 120 (last operand is "3", must NOT be primaryResultText)
        vm.onDigit("2")
        vm.onDigit("5")
        assertEquals("25", vm.uiState.value.expression)
        assertEquals("25", vm.uiState.value.primaryResultText)

        vm.onOperator("×")
        // Incomplete trailing operator stays neutral, never falsely presenting operand as new answer
        assertEquals("25 × ", vm.uiState.value.expression)
        assertEquals("", vm.uiState.value.primaryResultText)

        vm.onDigit("4")
        assertEquals("100", vm.uiState.value.primaryResultText)

        vm.onOperator("+")
        assertEquals("", vm.uiState.value.primaryResultText)

        vm.onDigit("6")
        vm.onDigit("0")
        assertEquals("160", vm.uiState.value.primaryResultText)

        vm.onOperator("÷")
        assertEquals("", vm.uiState.value.primaryResultText)

        vm.onDigit("3")
        assertEquals("25 × 4 + 60 ÷ 3", vm.uiState.value.expression)
        assertEquals("120", vm.uiState.value.primaryResultText)
        assertNotEquals("3", vm.uiState.value.primaryResultText)

        vm.onEquals()
        advanceUntilIdle()
        assertEquals("120", vm.uiState.value.primaryResultText)
        assertFalse(vm.uiState.value.isResultErrorState)
    }

    @Test
    fun calculatorDisplay_divisionByZero_showsUndefinedInLivePreviewAndAfterEquals() = runTest {
        val vm = CalculatorViewModel()
        vm.onDigit("5")
        vm.onOperator("÷")
        vm.onDigit("0")

        // Live preview must show Undefined immediately (never "0")
        val liveState = vm.uiState.value
        assertEquals("5 ÷ 0", liveState.expression)
        assertEquals("Undefined", liveState.primaryResultText)
        assertEquals("Not defined in real arithmetic", liveState.primaryResultSupportingText)
        assertTrue(liveState.isResultErrorState)
        assertFalse(liveState.canSaveCalculation)

        // Pressing equals preserves Undefined and fires error event
        vm.onEquals()
        advanceUntilIdle()
        val committedState = vm.uiState.value
        assertTrue(committedState.hasError)
        assertEquals("Undefined", committedState.primaryResultText)
        assertEquals("Not defined in real arithmetic", committedState.primaryResultSupportingText)
        assertEquals(1L, committedState.errorEventId)
        assertEquals(0L, committedState.evaluationEventId)

        // Save validation rejects Undefined
        assertTrue(MathEngine.validateForSaving("5 ÷ 0") is SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("Undefined") is SaveValidationResult.Invalid)

        // Clean recovery on next digit
        vm.onDigit("9")
        assertFalse(vm.uiState.value.hasError)
        assertFalse(vm.uiState.value.isResultErrorState)
        assertEquals("9", vm.uiState.value.primaryResultText)
        assertNull(vm.uiState.value.primaryResultSupportingText)
    }

    @Test
    fun calculatorDisplay_domainErrorsAndTan90_showAccurateLiveErrorNeverOperand() = runTest {
        val vm = CalculatorViewModel()
        vm.onScientificFunction("sqrt")
        vm.onOperator("-") // Wait: unary minus inside sqrt( -> let's test direct MathEngine & VM
        vm.onClear()
        vm.onScientificFunction("tan")
        vm.onDigit("9")
        vm.onDigit("0")
        vm.onParenthesis(false)

        assertEquals("Undefined", vm.uiState.value.primaryResultText)
        assertTrue(vm.uiState.value.isResultErrorState)

        val sqrtNeg = MathEngine.evaluate("√(-4)", AngleUnit.DEG)
        assertTrue(sqrtNeg.isError)
        assertEquals("Domain error", sqrtNeg.formatted)

        val lnZero = MathEngine.evaluate("ln(0)", AngleUnit.DEG)
        assertTrue(lnZero.isError)
        assertEquals("Domain error", lnZero.formatted)
    }

    // -------------------------------------------------------------------------
    // Phase 2: Mechanical Sound Volume Calibration
    // -------------------------------------------------------------------------

    @Test
    fun mechanicalClickAudio_volumeIsRestrainedAndStreamsCapped() {
        assertTrue(TactileFeedbackManager.MECHANICAL_CLICK_VOLUME in 0.15f..0.35f)
        assertTrue(TactileFeedbackManager.MAX_CONCURRENT_STREAMS <= 2)
        SoundKeyType.entries.forEach { keyType ->
            val vol = TactileFeedbackManager.resolvePlaybackVolume(keyType)
            assertTrue("Expected restrained volume for $keyType, got $vol", vol in 0.15f..0.35f)
        }
    }

    // -------------------------------------------------------------------------
    // Phase 3 / Follow-up Phase 1: Matrix Auto-Scroll Continuous Motion & Target Math
    // -------------------------------------------------------------------------

    @Test
    fun matrixResultAutoScroll_durationAndEasingAreNaturalAndDistanceAdaptive() {
        val shortDur = computeResultScrollDurationMs(distancePx = 100f, viewportHeightPx = 1000f)
        val mediumDur = computeResultScrollDurationMs(distancePx = 900f, viewportHeightPx = 1000f)
        val longDur = computeResultScrollDurationMs(distancePx = 1800f, viewportHeightPx = 1000f)

        // Short shifts remain responsive (~460–600ms), substantial scrolls sit in ~700–960ms
        assertTrue("Short shift should not feel sluggish: $shortDur", shortDur in 460..600)
        assertTrue("Substantial scroll should sit in calm 700..960ms band: $mediumDur", mediumDur in 700..960)
        assertTrue("Long scroll should stay capped under 1000ms: $longDur", longDur in 850..960)
        assertTrue(shortDur < mediumDur)
        assertTrue(mediumDur < longDur)

        // Verify natural acceleration (gentle start, no abrupt jump) + monotonic smooth settle (no overshoot)
        assertEquals(0f, MatrixResultScrollEasing.transform(0f), 0.0001f)
        assertEquals(1f, MatrixResultScrollEasing.transform(1f), 0.0001f)
        assertTrue(
            "Start of curve should accelerate gently without initial jump",
            MatrixResultScrollEasing.transform(0.05f) < 0.05f
        )
        var prev = 0f
        for (i in 1..20) {
            val t = i / 20f
            val y = MatrixResultScrollEasing.transform(t)
            assertTrue("Easing must stay within [0, 1] without overshoot at t=$t (got $y)", y in 0f..1f)
            assertTrue("Easing must be monotonically non-decreasing at t=$t", y >= prev)
            prev = y
        }
    }

    @Test
    fun matrixResultAutoScroll_targetPositionCalculation_handlesAllVisibilityAndSizeCases() {
        // 1. Result card already fully visible -> returns null (skip unnecessary scroll)
        assertNull(
            computeMatrixResultTargetScrollPx(
                currentScrollPx = 0,
                maxScrollPx = 800,
                viewportHeightPx = 1000,
                resultTopPx = 500f,
                resultBottomPx = 850f,
                topComfortPx = 16f,
                bottomComfortPx = 24f
            )
        )

        // 2. Result card below viewport (fits inside viewport) -> exact single target revealing card + bottom comfort
        val targetBelow = computeMatrixResultTargetScrollPx(
            currentScrollPx = 0,
            maxScrollPx = 900,
            viewportHeightPx = 1000,
            resultTopPx = 1200f,
            resultBottomPx = 1520f,
            topComfortPx = 16f,
            bottomComfortPx = 24f
        )
        assertEquals(544, targetBelow) // 1520 + 24 - 1000 = 544

        // 3. Tall 4x4 result card taller than compact viewport -> aligns top neatly with top comfort
        val targetTall = computeMatrixResultTargetScrollPx(
            currentScrollPx = 0,
            maxScrollPx = 1500,
            viewportHeightPx = 400,
            resultTopPx = 950f,
            resultBottomPx = 1480f,
            topComfortPx = 16f,
            bottomComfortPx = 24f
        )
        assertEquals(934, targetTall) // 950 - 16 = 934

        // 4. User had scrolled past the result card -> scrolls up cleanly to align card top
        val targetAbove = computeMatrixResultTargetScrollPx(
            currentScrollPx = 1400,
            maxScrollPx = 1600,
            viewportHeightPx = 600,
            resultTopPx = 1100f,
            resultBottomPx = 1380f,
            topComfortPx = 16f,
            bottomComfortPx = 24f
        )
        assertEquals(1084, targetAbove)

        // 5. Trivial sub-2px delta -> no jittery micro-scroll
        assertNull(
            computeMatrixResultTargetScrollPx(
                currentScrollPx = 543,
                maxScrollPx = 900,
                viewportHeightPx = 1000,
                resultTopPx = 1200f,
                resultBottomPx = 1520f,
                topComfortPx = 16f,
                bottomComfortPx = 24f
            )
        )
    }

    @Test
    fun matrixViewModel_rapidComputeIncrementsEventIdMonotonicallyForScrollSuperseding() {
        val vm = MatrixViewModel()
        assertEquals(0L, vm.uiState.value.computeEventId)
        vm.compute()
        val firstId = vm.uiState.value.computeEventId
        vm.compute()
        val secondId = vm.uiState.value.computeEventId
        vm.compute()
        val thirdId = vm.uiState.value.computeEventId

        assertTrue(firstId > 0L)
        assertEquals(firstId + 1L, secondId)
        assertEquals(secondId + 1L, thirdId)
        assertTrue(vm.uiState.value.result != null)
    }

    // -------------------------------------------------------------------------
    // Phase 4: Unit Converter Temperature +/− Cursor Placement
    // -------------------------------------------------------------------------

    @Test
    fun unitConverterSignToggle_placesCursorImmediatelyAfterMinusSign() {
        // Empty -> "-" : cursor must land at index 1 (-|) so user can type digits immediately
        val fromEmpty = computeSignToggleTextFieldValue(
            previous = TextFieldValue(text = "", selection = TextRange(0)),
            nextText = "-"
        )
        assertEquals("-", fromEmpty.text)
        assertEquals(TextRange(1), fromEmpty.selection)

        // "25" -> "-25" : cursor lands right after minus sign (-|25)
        val fromPositive = computeSignToggleTextFieldValue(
            previous = TextFieldValue(text = "25", selection = TextRange(2)),
            nextText = "-25"
        )
        assertEquals("-25", fromPositive.text)
        assertEquals(TextRange(1), fromPositive.selection)

        // "-25" -> "25" (cursor at end 3 -> shifts cleanly to 2)
        val removeFromEnd = computeSignToggleTextFieldValue(
            previous = TextFieldValue(text = "-25", selection = TextRange(3)),
            nextText = "25"
        )
        assertEquals("25", removeFromEnd.text)
        assertEquals(TextRange(2), removeFromEnd.selection)

        // "-" -> "" : cursor returns to 0
        val removeOnlyMinus = computeSignToggleTextFieldValue(
            previous = TextFieldValue(text = "-", selection = TextRange(1)),
            nextText = ""
        )
        assertEquals("", removeOnlyMinus.text)
        assertEquals(TextRange(0), removeOnlyMinus.selection)
    }

    // -------------------------------------------------------------------------
    // Phase 5: Graph Export Visible Curve Filtering
    // -------------------------------------------------------------------------

    @Test
    fun graphExporter_includesOnlyVisibleCompiledCurves() {
        val sinCompiled = (GraphEvaluator.compile("sin(x)") as GraphCompileResult.Success).compiled
        val cosCompiled = (GraphEvaluator.compile("cos(x)") as GraphCompileResult.Success).compiled
        val functions = listOf(
            PlottedFunction(id = "1", expression = "sin(x)", colorArgb = 0xFFF43F50, isEnabled = true, compiled = sinCompiled),
            PlottedFunction(id = "2", expression = "cos(x)", colorArgb = 0xFF007A63, isEnabled = false, compiled = cosCompiled),
            PlottedFunction(id = "3", expression = "bad(", colorArgb = 0xFF2B59C3, isEnabled = true, compiled = null)
        )

        val visible = GraphPngExporter.visibleFunctions(functions)
        assertEquals(1, visible.size)
        assertEquals("sin(x)", visible.first().expression)
    }

    // -------------------------------------------------------------------------
    // Phase 6: Responsive Landscape Viewport Classification
    // -------------------------------------------------------------------------

    @Test
    fun calculatorLandscapeViewport_classifiesByAspectRatioAndWidth() {
        // Portrait phone -> false
        assertFalse(isCalculatorLandscapeViewport(maxWidth = 412.dp, maxHeight = 915.dp))
        // Landscape phone -> true
        assertTrue(isCalculatorLandscapeViewport(maxWidth = 915.dp, maxHeight = 412.dp))
        // Compact landscape phone -> true
        assertTrue(isCalculatorLandscapeViewport(maxWidth = 640.dp, maxHeight = 360.dp))
        // Landscape tablet -> true
        assertTrue(isCalculatorLandscapeViewport(maxWidth = 1280.dp, maxHeight = 800.dp))
        // Split-screen narrow landscape window -> stays portrait layout cleanly
        assertFalse(isCalculatorLandscapeViewport(maxWidth = 480.dp, maxHeight = 360.dp))

        // Portrait mode preference in ViewModel is never altered by landscape check
        val vm = CalculatorViewModel()
        assertEquals(CalculatorMode.STANDARD, vm.uiState.value.mode)
    }

    // -------------------------------------------------------------------------
    // Phase 7: System Theme Resolution
    // -------------------------------------------------------------------------

    @Test
    fun appThemeMode_resolvesLightDarkAndSystemCorrectly() {
        assertFalse(AppThemeMode.LIGHT.resolveDarkTheme(systemInDarkTheme = false))
        assertFalse(AppThemeMode.LIGHT.resolveDarkTheme(systemInDarkTheme = true))

        assertTrue(AppThemeMode.DARK.resolveDarkTheme(systemInDarkTheme = false))
        assertTrue(AppThemeMode.DARK.resolveDarkTheme(systemInDarkTheme = true))

        assertFalse(AppThemeMode.SYSTEM.resolveDarkTheme(systemInDarkTheme = false))
        assertTrue(AppThemeMode.SYSTEM.resolveDarkTheme(systemInDarkTheme = true))
    }
}
