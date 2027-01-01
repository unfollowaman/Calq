package com.example.math

import com.example.data.preferences.InMemoryPreferencesRepository
import com.example.math.AngleUnit
import com.example.math.GraphCompileResult
import com.example.math.GraphEvaluator
import com.example.viewmodel.GraphingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI

class GraphEvaluatorTest {

    private fun eval(expr: String, x: Double, unit: AngleUnit = AngleUnit.RAD): Double {
        val result = GraphEvaluator.compile(expr)
        assertTrue("Expected compile success for '$expr', got $result", result is GraphCompileResult.Success)
        return (result as GraphCompileResult.Success).compiled.evaluateAt(x, unit)
    }

    @Test
    fun testPolynomialAndImplicitMultiplication() {
        assertEquals(6.0, eval("x^2 - 3x + 2", 4.0), 1e-9)
        assertEquals(0.0, eval("x^2 - 3x + 2", 1.0), 1e-9)
        assertEquals(0.0, eval("(x - 2)(x + 3)", 2.0), 1e-9)
        assertEquals(12.0, eval("2x(x + 1)", 2.0), 1e-9)
    }

    @Test
    fun testUnaryNegationPrecedence() {
        // -x^2 = -(x^2) = -4 at x = 2
        assertEquals(-4.0, eval("-x^2", 2.0), 1e-9)
        // (-x)^2 = 4 at x = 2
        assertEquals(4.0, eval("(-x)^2", 2.0), 1e-9)
        // 2^-x = 0.25 at x = 2
        assertEquals(0.25, eval("2^-x", 2.0), 1e-9)
        // e^(-x) = 1 at x = 0
        assertEquals(1.0, eval("e^(-x)", 0.0), 1e-9)
    }

    @Test
    fun testTrigonometricFunctionsRadAndDeg() {
        assertEquals(1.0, eval("sin(x)", PI / 2.0, AngleUnit.RAD), 1e-9)
        assertEquals(-1.0, eval("cos(x)", PI, AngleUnit.RAD), 1e-9)
        assertEquals(0.5, eval("sin(x)", 30.0, AngleUnit.DEG), 1e-9)
        assertEquals(1.0, eval("tan(x)", 45.0, AngleUnit.DEG), 1e-9)
    }

    @Test
    fun testDomainErrorsAndDiscontinuitiesReturnNaN() {
        assertTrue(eval("1/x", 0.0).isNaN())
        assertTrue(eval("ln(x)", 0.0).isNaN())
        assertTrue(eval("ln(x)", -5.0).isNaN())
        assertTrue(eval("sqrt(x)", -1.0).isNaN())
        assertTrue(eval("tan(x)", PI / 2.0, AngleUnit.RAD).isNaN())
        assertTrue(eval("asin(x)", 2.0, AngleUnit.RAD).isNaN())
    }

    @Test
    fun testSupportedMathFunctions() {
        assertEquals(3.0, eval("abs(x)", -3.0), 1e-9)
        assertEquals(2.0, eval("cbrt(x)", 8.0), 1e-9)
        assertEquals(2.0, eval("log(x)", 100.0), 1e-9)
        assertEquals(Math.E, eval("exp(x)", 1.0), 1e-9)
    }

    @Test
    fun testUnsupportedExpressionProducesError() {
        assertTrue(GraphEvaluator.compile("").let { it is GraphCompileResult.Error })
        assertTrue(GraphEvaluator.compile("foo(x)").let { it is GraphCompileResult.Error })
        assertTrue(GraphEvaluator.compile("x + * 2").let { it is GraphCompileResult.Error })
        assertTrue(GraphEvaluator.compile("y + z").let { it is GraphCompileResult.Error })
    }

    @Test
    fun testGraphingViewModelMultiFunctionAndViewport() {
        val vm = GraphingViewModel()
        val initialCount = vm.uiState.value.functions.size
        assertTrue(initialCount >= 1)

        vm.onInputChanged("3x - 1")
        vm.addFunction()
        assertEquals(initialCount + 1, vm.uiState.value.functions.size)
        assertNull(vm.uiState.value.inputError)

        val added = vm.uiState.value.functions.last()
        vm.toggleFunctionEnabled(added.id)
        assertFalse(vm.uiState.value.functions.last().isEnabled)

        vm.removeFunction(added.id)
        assertEquals(initialCount, vm.uiState.value.functions.size)

        vm.zoom(0.5)
        assertEquals(10.0, vm.uiState.value.viewport.xSpan, 1e-6)
        vm.pan(2.0, 3.0)
        assertEquals(-2.0, vm.uiState.value.viewport.centerX, 1e-6)
        assertEquals(3.0, vm.uiState.value.viewport.centerY, 1e-6)
        vm.resetViewport()
        assertEquals(0.0, vm.uiState.value.viewport.centerX, 1e-6)
        assertEquals(20.0, vm.uiState.value.viewport.xSpan, 1e-6)
    }

    @Test
    fun testVerticalAsymptotesDetectedEvenWhenZoomedOut() {
        val reciprocal = (GraphEvaluator.compile("1/x") as GraphCompileResult.Success).compiled
        val xPrev = -0.3
        val xCurr = 0.7
        assertTrue(
            "1/x must break across x = 0 even when ySpan is large",
            GraphEvaluator.hasDiscontinuityBetween(
                compiled = reciprocal,
                xPrev = xPrev,
                yPrev = reciprocal.evaluateAt(xPrev, AngleUnit.RAD),
                xCurr = xCurr,
                yCurr = reciprocal.evaluateAt(xCurr, AngleUnit.RAD),
                ySpan = 200.0,
                angleUnit = AngleUnit.RAD
            )
        )

        val tangent = (GraphEvaluator.compile("tan(x)") as GraphCompileResult.Success).compiled
        val tPrev = PI / 2.0 - 0.15
        val tCurr = PI / 2.0 + 0.2
        assertTrue(
            "tan(x) must break across pi/2 even when zoomed out",
            GraphEvaluator.hasDiscontinuityBetween(
                compiled = tangent,
                xPrev = tPrev,
                yPrev = tangent.evaluateAt(tPrev, AngleUnit.RAD),
                xCurr = tCurr,
                yCurr = tangent.evaluateAt(tCurr, AngleUnit.RAD),
                ySpan = 200.0,
                angleUnit = AngleUnit.RAD
            )
        )

        // Smooth zero-crossings must NOT be misclassified as discontinuities
        val cubic = (GraphEvaluator.compile("x^3") as GraphCompileResult.Success).compiled
        assertFalse(
            GraphEvaluator.hasDiscontinuityBetween(
                compiled = cubic,
                xPrev = -0.3,
                yPrev = cubic.evaluateAt(-0.3, AngleUnit.RAD),
                xCurr = 0.7,
                yCurr = cubic.evaluateAt(0.7, AngleUnit.RAD),
                ySpan = 20.0,
                angleUnit = AngleUnit.RAD
            )
        )

        val sine = (GraphEvaluator.compile("sin(x)") as GraphCompileResult.Success).compiled
        assertFalse(
            GraphEvaluator.hasDiscontinuityBetween(
                compiled = sine,
                xPrev = -0.2,
                yPrev = sine.evaluateAt(-0.2, AngleUnit.RAD),
                xCurr = 0.2,
                yCurr = sine.evaluateAt(0.2, AngleUnit.RAD),
                ySpan = 20.0,
                angleUnit = AngleUnit.RAD
            )
        )
    }

    @Test
    fun testCentroidAnchoredZoomKeepsAnchorStationary() {
        val vm = GraphingViewModel()
        // Initial viewport: center = (0, 0), xSpan = 20. Anchor (4, -2) is at relative offset (+0.2, -0.1) of xSpan.
        val anchorX = 4.0
        val anchorY = -2.0
        val initialVp = vm.uiState.value.viewport
        val relXBefore = (anchorX - initialVp.centerX) / initialVp.xSpan
        val relYBefore = (anchorY - initialVp.centerY) / initialVp.xSpan

        vm.zoomAt(factor = 0.5, anchorWorldX = anchorX, anchorWorldY = anchorY)
        val afterVp = vm.uiState.value.viewport
        assertEquals(10.0, afterVp.xSpan, 1e-9)
        assertEquals(relXBefore, (anchorX - afterVp.centerX) / afterVp.xSpan, 1e-9)
        assertEquals(relYBefore, (anchorY - afterVp.centerY) / afterVp.xSpan, 1e-9)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun testGraphingViewModelSynchronizesAngleUnitWithPreferences() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val prefs = InMemoryPreferencesRepository()
            prefs.setAngleUnit(AngleUnit.DEG)

            val vm = GraphingViewModel(prefs)
            testScheduler.advanceUntilIdle()
            assertEquals(AngleUnit.DEG, vm.uiState.value.angleUnit)

            vm.toggleAngleUnit()
            testScheduler.advanceUntilIdle()
            assertEquals(AngleUnit.RAD, vm.uiState.value.angleUnit)
            assertEquals(AngleUnit.RAD, prefs.userPreferences.first().angleUnit)

            prefs.setAngleUnit(AngleUnit.DEG)
            testScheduler.advanceUntilIdle()
            assertEquals(AngleUnit.DEG, vm.uiState.value.angleUnit)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
