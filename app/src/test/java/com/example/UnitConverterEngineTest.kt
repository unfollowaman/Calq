package com.example

import com.example.math.ConversionCategory
import com.example.math.ConversionResult
import com.example.math.UnitConverterEngine
import com.example.viewmodel.UnitConverterViewModel
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class UnitConverterEngineTest {

    private fun assertConversion(
        value: String,
        fromId: String,
        toId: String,
        expected: Double,
        delta: Double = 1e-6
    ) {
        val from = UnitConverterEngine.findUnit(fromId)
        val to = UnitConverterEngine.findUnit(toId)
        val result = UnitConverterEngine.convert(BigDecimal(value), from, to)
        assertTrue("Expected Success, got $result", result is ConversionResult.Success)
        assertEquals(expected, (result as ConversionResult.Success).numericValue, delta)
    }

    @Test
    fun testAllSevenCategoriesHaveUnits() {
        assertEquals(7, ConversionCategory.entries.size)
        ConversionCategory.entries.forEach { cat ->
            assertTrue("Category $cat must have >= 3 units", UnitConverterEngine.unitsForCategory(cat).size >= 3)
        }
    }

    @Test
    fun testLengthConversions() {
        assertConversion("1", "km", "m", 1000.0)
        assertConversion("100", "cm", "m", 1.0)
        assertConversion("1", "mi", "ft", 5280.0, 1e-4)
        assertConversion("1", "in", "cm", 2.54)
        assertConversion("1", "yd", "ft", 3.0)
    }

    @Test
    fun testAreaConversions() {
        assertConversion("1", "km2", "m2", 1_000_000.0)
        assertConversion("1", "ha", "m2", 10_000.0)
        assertConversion("1", "ft2", "in2", 144.0, 1e-4)
        assertConversion("1", "ac", "ft2", 43560.0, 1e-2)
    }

    @Test
    fun testVolumeConversions() {
        assertConversion("1", "l", "ml", 1000.0)
        assertConversion("1", "m3", "l", 1000.0)
        assertConversion("1", "gal", "qt", 4.0, 1e-4)
        assertConversion("1", "cup", "floz", 8.0, 1e-4)
    }

    @Test
    fun testMassConversions() {
        assertConversion("1", "kg", "g", 1000.0)
        assertConversion("1", "t", "kg", 1000.0)
        assertConversion("1", "lb", "oz", 16.0, 1e-4)
        assertConversion("1", "st", "lb", 14.0, 1e-4)
    }

    @Test
    fun testTemperatureOffsetConversions() {
        assertConversion("0", "c", "f", 32.0)
        assertConversion("100", "c", "f", 212.0)
        assertConversion("-40", "c", "f", -40.0)
        assertConversion("32", "f", "c", 0.0)
        assertConversion("212", "f", "c", 100.0)
        assertConversion("0", "c", "k", 273.15)
        assertConversion("273.15", "k", "c", 0.0)
        assertConversion("373.15", "k", "f", 212.0)
    }

    @Test
    fun testTemperatureBelowAbsoluteZeroRejected() {
        val k = UnitConverterEngine.findUnit("k")
        val c = UnitConverterEngine.findUnit("c")
        val f = UnitConverterEngine.findUnit("f")

        assertTrue(UnitConverterEngine.convert(BigDecimal("-1"), k, c) is ConversionResult.Error)
        assertTrue(UnitConverterEngine.convert(BigDecimal("-274"), c, k) is ConversionResult.Error)
        assertTrue(UnitConverterEngine.convert(BigDecimal("-460"), f, c) is ConversionResult.Error)
    }

    @Test
    fun testTimeConversions() {
        assertConversion("1", "h", "min", 60.0)
        assertConversion("1", "h", "s", 3600.0)
        assertConversion("1", "wk", "d", 7.0)
        assertConversion("1", "yr", "d", 365.0)
    }

    @Test
    fun testSpeedConversions() {
        assertConversion("36", "kph", "mps", 10.0)
        assertConversion("10", "mps", "kph", 36.0)
        assertConversion("60", "mph", "fps", 88.0, 1e-4)
        assertConversion("1", "kn", "kph", 1.852, 1e-4)
    }

    @Test
    fun testInvalidInputAndSwapInViewModel() {
        val vm = UnitConverterViewModel()
        vm.selectCategory(ConversionCategory.TEMPERATURE)
        vm.onInputChanged("100")
        assertEquals("212", vm.uiState.value.outputRaw)

        vm.swapUnits()
        // Now 100 °F -> °C ≈ 37.7777777778
        assertEquals("f", vm.uiState.value.sourceUnit.id)
        assertEquals("c", vm.uiState.value.targetUnit.id)
        assertEquals(37.7777777778, vm.uiState.value.outputRaw.toDouble(), 1e-5)

        vm.onInputChanged("abc")
        assertNotNull(vm.uiState.value.errorMessage)
    }
}
