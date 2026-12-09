package com.example

import com.example.math.AngleUnit
import com.example.math.GraphCompileResult
import com.example.math.GraphEvaluator
import com.example.viewmodel.GraphingViewModel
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
}
