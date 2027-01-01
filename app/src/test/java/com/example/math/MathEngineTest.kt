package com.example.math

import com.example.math.AngleUnit
import com.example.math.MathEngine
import org.junit.Assert.*
import org.junit.Test

class MathEngineTest {

    @Test
    fun testBasicArithmetic() {
        assertEquals("7", MathEngine.evaluate("3 + 4").formatted)
        assertEquals("2", MathEngine.evaluate("5 - 3").formatted)
        assertEquals("42", MathEngine.evaluate("6 × 7").formatted)
        assertEquals("4", MathEngine.evaluate("12 ÷ 3").formatted)
        assertEquals("-1", MathEngine.evaluate("2 - 3").formatted)
    }

    @Test
    fun testOrderOfOperations() {
        assertEquals("14", MathEngine.evaluate("2 + 3 × 4").formatted)
        assertEquals("20", MathEngine.evaluate("(2 + 3) × 4").formatted)
        assertEquals("11", MathEngine.evaluate("3 + 4 × 2").formatted)
        assertEquals("7", MathEngine.evaluate("10 - 6 ÷ 2").formatted)
    }

    @Test
    fun testFloatingPointPrecision() {
        val res = MathEngine.evaluate("0.1 + 0.2")
        assertEquals("0.3", res.formatted)
        assertEquals(0.3, res.value, 1e-9)
    }

    @Test
    fun testCommercialPercentages() {
        // Commercial addition: 100 + 15% = 115
        assertEquals("115", MathEngine.evaluate("100 + 15%").formatted)
        // Commercial subtraction: 100 - 20% = 80
        assertEquals("80", MathEngine.evaluate("100 - 20%").formatted)
        // Standard multiplication: 200 × 10% = 20
        assertEquals("20", MathEngine.evaluate("200 × 10%").formatted)
        // Standalone percentage: 50% = 0.5
        assertEquals("0.5", MathEngine.evaluate("50%").formatted)
    }

    @Test
    fun testImplicitMultiplication() {
        // 2(3) = 6
        assertEquals("6", MathEngine.evaluate("2(3)").formatted)
        // (2+3)(4+5) = 5 * 9 = 45
        assertEquals("45", MathEngine.evaluate("(2+3)(4+5)").formatted)
        // 2π
        val piRes = MathEngine.evaluate("2π")
        assertEquals(2 * Math.PI, piRes.value, 1e-5)
        // 4sin(30)
        assertEquals("2", MathEngine.evaluate("4sin(30)").formatted)
    }

    @Test
    fun testAutoBalanceParentheses() {
        assertEquals("5", MathEngine.evaluate("(2 + 3").formatted)
        assertEquals("25", MathEngine.evaluate("((2 + 3) * (4 + 1").formatted)
        assertEquals("0.5", MathEngine.evaluate("sin(30").formatted)
    }

    @Test
    fun testScientificFunctionsDeg() {
        assertEquals("0.5", MathEngine.evaluate("sin(30)", AngleUnit.DEG).formatted)
        assertEquals("0.5", MathEngine.evaluate("cos(60)", AngleUnit.DEG).formatted)
        assertEquals("1", MathEngine.evaluate("tan(45)", AngleUnit.DEG).formatted)
        assertEquals("0", MathEngine.evaluate("sin(180)", AngleUnit.DEG).formatted)
        assertEquals("0", MathEngine.evaluate("cos(90)", AngleUnit.DEG).formatted)

        // Inverse
        assertEquals("30", MathEngine.evaluate("asin(0.5)", AngleUnit.DEG).formatted)
        assertEquals("60", MathEngine.evaluate("acos(0.5)", AngleUnit.DEG).formatted)
        assertEquals("45", MathEngine.evaluate("atan(1)", AngleUnit.DEG).formatted)
    }

    @Test
    fun testScientificFunctionsRad() {
        val piOver2 = Math.PI / 2.0
        assertEquals("1", MathEngine.evaluate("sin($piOver2)", AngleUnit.RAD).formatted)
    }

    @Test
    fun testPowersAndRoots() {
        assertEquals("8", MathEngine.evaluate("2^3").formatted)
        assertEquals("81", MathEngine.evaluate("3^4").formatted)
        assertEquals("4", MathEngine.evaluate("√(16)").formatted)
        assertEquals("5", MathEngine.evaluate("sqrt(25)").formatted)
        assertEquals("3", MathEngine.evaluate("cbrt(27)").formatted)
    }

    @Test
    fun testFactorial() {
        assertEquals("120", MathEngine.evaluate("5!").formatted)
        assertEquals("1", MathEngine.evaluate("0!").formatted)
        assertEquals("1", MathEngine.evaluate("1!").formatted)
        assertEquals("720", MathEngine.evaluate("6!").formatted)
    }

    @Test
    fun testLogAndLn() {
        assertEquals("2", MathEngine.evaluate("log(100)").formatted)
        assertEquals("3", MathEngine.evaluate("log(1000)").formatted)
        assertEquals("1", MathEngine.evaluate("ln(e)").formatted)
    }

    @Test
    fun testDivisionByZero() {
        val res = MathEngine.evaluate("5 ÷ 0")
        assertTrue(res.isError)
        assertEquals("Undefined", res.formatted)
        assertEquals("Not defined in real arithmetic", res.errorMessage)
    }

    @Test
    fun testComplexExpression() {
        // (10 + 2) × 3 - 2^4 + 5! = 12 * 3 - 16 + 120 = 36 - 16 + 120 = 140
        assertEquals("140", MathEngine.evaluate("(10 + 2) × 3 - 2^4 + 5!").formatted)
    }

    @Test
    fun testUnaryMinusPrecedenceAndNestedNegatives() {
        assertEquals("0.125", MathEngine.evaluate("2^-3").formatted)
        assertEquals("0.125", MathEngine.evaluate("2^(-3)").formatted)
        assertEquals("-6", MathEngine.evaluate("2*-3").formatted)
        assertEquals("-6", MathEngine.evaluate("2*(-3)").formatted)
        assertEquals("5", MathEngine.evaluate("2--3").formatted)
        assertEquals("-4", MathEngine.evaluate("-2^2").formatted)
        assertEquals("4", MathEngine.evaluate("(-2)^2").formatted)
        assertEquals("5", MathEngine.evaluate("--5").formatted)
        assertEquals("-5", MathEngine.evaluate("-(2 + 3)").formatted)
        assertEquals("117", MathEngine.evaluate("5! - 3").formatted)
        assertEquals("-10", MathEngine.evaluate("2 + -3 * 4").formatted)
        assertEquals("0.0625", MathEngine.evaluate("2^-2^2").formatted)
    }

    @Test
    fun testAsciiPiSupportAndUnknownIdentifierRejection() {
        assertEquals(Math.PI, MathEngine.evaluate("pi").value, 1e-9)
        assertEquals(Math.PI, MathEngine.evaluate("PI").value, 1e-9)
        assertEquals(2 * Math.PI, MathEngine.evaluate("2pi").value, 1e-9)
        assertEquals(10 * Math.PI, MathEngine.evaluate("2*pi*5").value, 1e-9)
        assertEquals(10 * Math.PI, MathEngine.evaluate("2pi5").value, 1e-9)
        assertEquals(10 * Math.PI, MathEngine.evaluate("2π5").value, 1e-9)
        assertEquals("1", MathEngine.evaluate("sin(pi/2)", AngleUnit.RAD).formatted)
        assertEquals("-1", MathEngine.evaluate("cos(PI)", AngleUnit.RAD).formatted)

        // Unknown identifiers must be rejected cleanly
        assertTrue(MathEngine.evaluate("foo(5)").isError)
        assertTrue(MathEngine.evaluate("2*x").isError)
        assertTrue(MathEngine.evaluate("2pix").isError)
    }

    @Test
    fun testSaveValidationRejectsIncompleteAndMalformedExpressions() {
        assertTrue(MathEngine.validateForSaving("") is com.example.math.SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("   ") is com.example.math.SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("12 +") is com.example.math.SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("sin(") is com.example.math.SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("5 *") is com.example.math.SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("5 ÷ 0") is com.example.math.SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("10^400") is com.example.math.SaveValidationResult.Invalid)
        assertTrue(MathEngine.validateForSaving("Error") is com.example.math.SaveValidationResult.Invalid)

        val validPi = MathEngine.validateForSaving("2*pi*5", AngleUnit.RAD)
        assertTrue(validPi is com.example.math.SaveValidationResult.Valid)
        val payload = validPi as com.example.math.SaveValidationResult.Valid
        assertEquals(10 * Math.PI, payload.canonicalResult.toDouble(), 1e-6)

        val validPow = MathEngine.validateForSaving("2^-3", AngleUnit.DEG)
        assertTrue(validPow is com.example.math.SaveValidationResult.Valid)
        assertEquals("0.125", (validPow as com.example.math.SaveValidationResult.Valid).canonicalResult)
    }
}
