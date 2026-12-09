package com.example.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class ConversionCategory(val displayName: String) {
    LENGTH("Length"),
    AREA("Area"),
    VOLUME("Volume"),
    MASS("Mass / Weight"),
    TEMPERATURE("Temperature"),
    TIME("Time"),
    SPEED("Speed")
}

data class ConversionUnit(
    val id: String,
    val name: String,
    val symbol: String,
    val category: ConversionCategory,
    /** Factor to convert 1 of this unit into the category base unit (unused for Temperature). */
    val toBaseFactor: BigDecimal
)

sealed class ConversionResult {
    data class Success(
        val numericValue: Double,
        val rawCanonical: String
    ) : ConversionResult()

    data class Error(val message: String) : ConversionResult()
}

/**
 * Pure, UI-independent, offline unit conversion engine using BigDecimal arithmetic
 * to eliminate IEEE-754 accumulated rounding errors.
 */
object UnitConverterEngine {

    private val MC = MathContext(15, RoundingMode.HALF_UP)

    private val lengthUnits = listOf(
        ConversionUnit("mm", "Millimeter", "mm", ConversionCategory.LENGTH, BigDecimal("0.001")),
        ConversionUnit("cm", "Centimeter", "cm", ConversionCategory.LENGTH, BigDecimal("0.01")),
        ConversionUnit("m", "Meter", "m", ConversionCategory.LENGTH, BigDecimal.ONE),
        ConversionUnit("km", "Kilometer", "km", ConversionCategory.LENGTH, BigDecimal("1000")),
        ConversionUnit("in", "Inch", "in", ConversionCategory.LENGTH, BigDecimal("0.0254")),
        ConversionUnit("ft", "Foot", "ft", ConversionCategory.LENGTH, BigDecimal("0.3048")),
        ConversionUnit("yd", "Yard", "yd", ConversionCategory.LENGTH, BigDecimal("0.9144")),
        ConversionUnit("mi", "Mile", "mi", ConversionCategory.LENGTH, BigDecimal("1609.344")),
        ConversionUnit("nmi", "Nautical Mile", "nmi", ConversionCategory.LENGTH, BigDecimal("1852"))
    )

    private val areaUnits = listOf(
        ConversionUnit("mm2", "Square Millimeter", "mm²", ConversionCategory.AREA, BigDecimal("0.000001")),
        ConversionUnit("cm2", "Square Centimeter", "cm²", ConversionCategory.AREA, BigDecimal("0.0001")),
        ConversionUnit("m2", "Square Meter", "m²", ConversionCategory.AREA, BigDecimal.ONE),
        ConversionUnit("ha", "Hectare", "ha", ConversionCategory.AREA, BigDecimal("10000")),
        ConversionUnit("km2", "Square Kilometer", "km²", ConversionCategory.AREA, BigDecimal("1000000")),
        ConversionUnit("in2", "Square Inch", "in²", ConversionCategory.AREA, BigDecimal("0.00064516")),
        ConversionUnit("ft2", "Square Foot", "ft²", ConversionCategory.AREA, BigDecimal("0.09290304")),
        ConversionUnit("ac", "Acre", "ac", ConversionCategory.AREA, BigDecimal("4046.8564224")),
        ConversionUnit("mi2", "Square Mile", "mi²", ConversionCategory.AREA, BigDecimal("2589988.110336"))
    )

    private val volumeUnits = listOf(
        ConversionUnit("ml", "Milliliter", "mL", ConversionCategory.VOLUME, BigDecimal("0.001")),
        ConversionUnit("cl", "Centiliter", "cL", ConversionCategory.VOLUME, BigDecimal("0.01")),
        ConversionUnit("l", "Liter", "L", ConversionCategory.VOLUME, BigDecimal.ONE),
        ConversionUnit("cm3", "Cubic Centimeter", "cm³", ConversionCategory.VOLUME, BigDecimal("0.001")),
        ConversionUnit("m3", "Cubic Meter", "m³", ConversionCategory.VOLUME, BigDecimal("1000")),
        ConversionUnit("tsp", "US Teaspoon", "tsp", ConversionCategory.VOLUME, BigDecimal("0.00492892159375")),
        ConversionUnit("tbsp", "US Tablespoon", "tbsp", ConversionCategory.VOLUME, BigDecimal("0.01478676478125")),
        ConversionUnit("floz", "US Fluid Ounce", "fl oz", ConversionCategory.VOLUME, BigDecimal("0.0295735295625")),
        ConversionUnit("cup", "US Cup", "cup", ConversionCategory.VOLUME, BigDecimal("0.2365882365")),
        ConversionUnit("pt", "US Pint", "pt", ConversionCategory.VOLUME, BigDecimal("0.473176473")),
        ConversionUnit("qt", "US Quart", "qt", ConversionCategory.VOLUME, BigDecimal("0.946352946")),
        ConversionUnit("gal", "US Gallon", "gal", ConversionCategory.VOLUME, BigDecimal("3.785411784"))
    )

    private val massUnits = listOf(
        ConversionUnit("mg", "Milligram", "mg", ConversionCategory.MASS, BigDecimal("0.000001")),
        ConversionUnit("g", "Gram", "g", ConversionCategory.MASS, BigDecimal("0.001")),
        ConversionUnit("kg", "Kilogram", "kg", ConversionCategory.MASS, BigDecimal.ONE),
        ConversionUnit("t", "Metric Ton", "t", ConversionCategory.MASS, BigDecimal("1000")),
        ConversionUnit("oz", "Ounce", "oz", ConversionCategory.MASS, BigDecimal("0.028349523125")),
        ConversionUnit("lb", "Pound", "lb", ConversionCategory.MASS, BigDecimal("0.45359237")),
        ConversionUnit("st", "Stone", "st", ConversionCategory.MASS, BigDecimal("6.35029318"))
    )

    private val temperatureUnits = listOf(
        ConversionUnit("c", "Celsius", "°C", ConversionCategory.TEMPERATURE, BigDecimal.ONE),
        ConversionUnit("f", "Fahrenheit", "°F", ConversionCategory.TEMPERATURE, BigDecimal.ONE),
        ConversionUnit("k", "Kelvin", "K", ConversionCategory.TEMPERATURE, BigDecimal.ONE)
    )

    private val timeUnits = listOf(
        ConversionUnit("ms", "Millisecond", "ms", ConversionCategory.TIME, BigDecimal("0.001")),
        ConversionUnit("s", "Second", "s", ConversionCategory.TIME, BigDecimal.ONE),
        ConversionUnit("min", "Minute", "min", ConversionCategory.TIME, BigDecimal("60")),
        ConversionUnit("h", "Hour", "h", ConversionCategory.TIME, BigDecimal("3600")),
        ConversionUnit("d", "Day", "d", ConversionCategory.TIME, BigDecimal("86400")),
        ConversionUnit("wk", "Week", "wk", ConversionCategory.TIME, BigDecimal("604800")),
        ConversionUnit("yr", "Year (365d)", "yr", ConversionCategory.TIME, BigDecimal("31536000"))
    )

    // Base unit for speed is m/s; exact rational factors computed at high precision
    private val speedUnits = listOf(
        ConversionUnit("mps", "Meters per Second", "m/s", ConversionCategory.SPEED, BigDecimal.ONE),
        ConversionUnit("kph", "Kilometers per Hour", "km/h", ConversionCategory.SPEED, BigDecimal("1000").divide(BigDecimal("3600"), MC)),
        ConversionUnit("mph", "Miles per Hour", "mph", ConversionCategory.SPEED, BigDecimal("0.44704")),
        ConversionUnit("fps", "Feet per Second", "ft/s", ConversionCategory.SPEED, BigDecimal("0.3048")),
        ConversionUnit("kn", "Knot", "kn", ConversionCategory.SPEED, BigDecimal("1852").divide(BigDecimal("3600"), MC))
    )

    fun unitsForCategory(category: ConversionCategory): List<ConversionUnit> = when (category) {
        ConversionCategory.LENGTH -> lengthUnits
        ConversionCategory.AREA -> areaUnits
        ConversionCategory.VOLUME -> volumeUnits
        ConversionCategory.MASS -> massUnits
        ConversionCategory.TEMPERATURE -> temperatureUnits
        ConversionCategory.TIME -> timeUnits
        ConversionCategory.SPEED -> speedUnits
    }

    fun defaultPair(category: ConversionCategory): Pair<ConversionUnit, ConversionUnit> = when (category) {
        ConversionCategory.LENGTH -> findUnit("m") to findUnit("ft")
        ConversionCategory.AREA -> findUnit("m2") to findUnit("ft2")
        ConversionCategory.VOLUME -> findUnit("l") to findUnit("gal")
        ConversionCategory.MASS -> findUnit("kg") to findUnit("lb")
        ConversionCategory.TEMPERATURE -> findUnit("c") to findUnit("f")
        ConversionCategory.TIME -> findUnit("h") to findUnit("min")
        ConversionCategory.SPEED -> findUnit("kph") to findUnit("mph")
    }

    fun findUnit(id: String): ConversionUnit {
        return ConversionCategory.entries
            .flatMap { unitsForCategory(it) }
            .first { it.id == id }
    }

    fun convertInput(
        rawInput: String,
        from: ConversionUnit,
        to: ConversionUnit
    ): ConversionResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return ConversionResult.Success(0.0, "0")
        }
        val bdValue = trimmed.toBigDecimalOrNull()
            ?: return ConversionResult.Error("Enter a valid numeric value")

        return convert(bdValue, from, to)
    }

    fun convert(
        value: BigDecimal,
        from: ConversionUnit,
        to: ConversionUnit
    ): ConversionResult {
        if (from.category != to.category) {
            return ConversionResult.Error("Incompatible unit categories")
        }

        if (from.id == to.id) {
            if (from.category == ConversionCategory.TEMPERATURE) {
                validateAbsoluteZero(value, from.id)?.let { return ConversionResult.Error(it) }
            }
            val cleaned = cleanBigDecimal(value)
            return ConversionResult.Success(
                numericValue = cleaned.toDouble(),
                rawCanonical = formatCanonical(cleaned)
            )
        }

        val resultBd: BigDecimal = if (from.category == ConversionCategory.TEMPERATURE) {
            validateAbsoluteZero(value, from.id)?.let { return ConversionResult.Error(it) }
            convertTemperature(value, from.id, to.id)
        } else {
            val baseVal = value.multiply(from.toBaseFactor, MC)
            baseVal.divide(to.toBaseFactor, MC)
        }

        val cleaned = cleanBigDecimal(resultBd)
        val doubleVal = cleaned.toDouble()
        if (doubleVal.isNaN() || doubleVal.isInfinite()) {
            return ConversionResult.Error("Value out of range")
        }

        return ConversionResult.Success(
            numericValue = doubleVal,
            rawCanonical = formatCanonical(cleaned)
        )
    }

    private fun validateAbsoluteZero(value: BigDecimal, unitId: String): String? {
        val kelvin = when (unitId) {
            "k" -> value
            "c" -> value.add(BigDecimal("273.15"))
            "f" -> value.subtract(BigDecimal("32"))
                .multiply(BigDecimal("5"), MC)
                .divide(BigDecimal("9"), MC)
                .add(BigDecimal("273.15"))
            else -> BigDecimal.ZERO
        }
        return if (kelvin < BigDecimal("-0.000001")) {
            "Temperature cannot be below absolute zero (0 K / -273.15 °C)"
        } else {
            null
        }
    }

    private fun convertTemperature(value: BigDecimal, fromId: String, toId: String): BigDecimal {
        val celsius = when (fromId) {
            "c" -> value
            "f" -> value.subtract(BigDecimal("32"))
                .multiply(BigDecimal("5"), MC)
                .divide(BigDecimal("9"), MC)
            "k" -> value.subtract(BigDecimal("273.15"))
            else -> throw IllegalArgumentException("Unknown temperature unit: $fromId")
        }

        return when (toId) {
            "c" -> celsius
            "f" -> celsius.multiply(BigDecimal("9"), MC)
                .divide(BigDecimal("5"), MC)
                .add(BigDecimal("32"))
            "k" -> celsius.add(BigDecimal("273.15"))
            else -> throw IllegalArgumentException("Unknown temperature unit: $toId")
        }
    }

    private fun cleanBigDecimal(value: BigDecimal): BigDecimal {
        val rounded = value.round(MathContext(12, RoundingMode.HALF_UP))
        val stripped = rounded.stripTrailingZeros()
        return if (stripped.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else stripped
    }

    private fun formatCanonical(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
        val d = value.toDouble()
        return MathEngine.formatDisplayNumber(d)
    }
}
