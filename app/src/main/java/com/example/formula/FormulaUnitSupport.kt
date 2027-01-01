package com.example.formula

import com.example.data.catalog.UnitDimension
import com.example.math.ConversionCategory
import com.example.math.UnitConverterEngine
import kotlin.math.PI

/**
 * Unit conversion layer scoped exclusively to the Formula Library.
 * Reuses UnitConverterEngine for shared categories and extends it with physics/angle
 * dimensions (FORCE, ENERGY, POWER, DENSITY, ANGLE, FREQUENCY, VOLTAGE, CURRENT,
 * RESISTANCE, ACCELERATION) without altering UnitConverterEngine itself.
 */
object FormulaUnitSupport {

    data class FormulaUnit(
        val id: String,
        val symbol: String,
        val label: String,
        val toBaseFactor: Double
    )

    private val extraUnits: Map<UnitDimension, List<FormulaUnit>> = mapOf(
        UnitDimension.ANGLE to listOf(
            FormulaUnit("rad", "rad", "Radians", 1.0),
            FormulaUnit("deg", "°", "Degrees", PI / 180.0)
        ),
        UnitDimension.ACCELERATION to listOf(
            FormulaUnit("mps2", "m/s²", "m/s²", 1.0),
            FormulaUnit("fts2", "ft/s²", "ft/s²", 0.3048),
            FormulaUnit("g0", "g₀", "Standard g", 9.80665)
        ),
        UnitDimension.FORCE to listOf(
            FormulaUnit("N", "N", "Newtons", 1.0),
            FormulaUnit("kN", "kN", "Kilonewtons", 1000.0),
            FormulaUnit("lbf", "lbf", "Pound-force", 4.4482216152605)
        ),
        UnitDimension.ENERGY to listOf(
            FormulaUnit("J", "J", "Joules", 1.0),
            FormulaUnit("kJ", "kJ", "Kilojoules", 1000.0),
            FormulaUnit("MJ", "MJ", "Megajoules", 1_000_000.0),
            FormulaUnit("cal", "cal", "Calories", 4.184),
            FormulaUnit("kcal", "kcal", "Kilocalories", 4184.0),
            FormulaUnit("Wh", "Wh", "Watt-hours", 3600.0),
            FormulaUnit("kWh", "kWh", "Kilowatt-hours", 3_600_000.0)
        ),
        UnitDimension.POWER to listOf(
            FormulaUnit("W", "W", "Watts", 1.0),
            FormulaUnit("kW", "kW", "Kilowatts", 1000.0),
            FormulaUnit("MW", "MW", "Megawatts", 1_000_000.0),
            FormulaUnit("hp", "hp", "Horsepower", 745.6998715822702)
        ),
        UnitDimension.DENSITY to listOf(
            FormulaUnit("kg_m3", "kg/m³", "kg/m³", 1.0),
            FormulaUnit("g_cm3", "g/cm³", "g/cm³", 1000.0),
            FormulaUnit("g_l", "g/L", "g/L", 1.0)
        ),
        UnitDimension.FREQUENCY to listOf(
            FormulaUnit("Hz", "Hz", "Hertz", 1.0),
            FormulaUnit("kHz", "kHz", "Kilohertz", 1000.0),
            FormulaUnit("MHz", "MHz", "Megahertz", 1_000_000.0),
            FormulaUnit("GHz", "GHz", "Gigahertz", 1_000_000_000.0)
        ),
        UnitDimension.VOLTAGE to listOf(
            FormulaUnit("mV", "mV", "Millivolts", 0.001),
            FormulaUnit("V", "V", "Volts", 1.0),
            FormulaUnit("kV", "kV", "Kilovolts", 1000.0)
        ),
        UnitDimension.CURRENT to listOf(
            FormulaUnit("mA", "mA", "Milliamperes", 0.001),
            FormulaUnit("A", "A", "Amperes", 1.0),
            FormulaUnit("kA", "kA", "Kiloamperes", 1000.0)
        ),
        UnitDimension.RESISTANCE to listOf(
            FormulaUnit("ohm", "Ω", "Ohms", 1.0),
            FormulaUnit("kohm", "kΩ", "Kilohms", 1000.0),
            FormulaUnit("Mohm", "MΩ", "Megohms", 1_000_000.0)
        )
    )

    private fun sharedCategory(dimension: UnitDimension): ConversionCategory? = when (dimension) {
        UnitDimension.LENGTH -> ConversionCategory.LENGTH
        UnitDimension.AREA -> ConversionCategory.AREA
        UnitDimension.VOLUME -> ConversionCategory.VOLUME
        UnitDimension.MASS -> ConversionCategory.MASS
        UnitDimension.TIME -> ConversionCategory.TIME
        UnitDimension.SPEED -> ConversionCategory.SPEED
        else -> null
    }

    /** Base unit id for each dimension (matches SI canonical units used inside solvers). */
    fun baseUnitId(dimension: UnitDimension): String? = when (dimension) {
        UnitDimension.LENGTH -> "m"
        UnitDimension.AREA -> "m2"
        UnitDimension.VOLUME -> "m3"
        UnitDimension.MASS -> "kg"
        UnitDimension.TIME -> "s"
        UnitDimension.SPEED -> "mps"
        UnitDimension.ANGLE -> "rad"
        UnitDimension.ACCELERATION -> "mps2"
        UnitDimension.FORCE -> "N"
        UnitDimension.ENERGY -> "J"
        UnitDimension.POWER -> "W"
        UnitDimension.DENSITY -> "kg_m3"
        UnitDimension.FREQUENCY -> "Hz"
        UnitDimension.VOLTAGE -> "V"
        UnitDimension.CURRENT -> "A"
        UnitDimension.RESISTANCE -> "ohm"
        else -> null
    }

    fun unitsFor(dimension: UnitDimension): List<FormulaUnit> {
        val shared = sharedCategory(dimension)
        if (shared != null) {
            // Normalize volume base to m³ (UnitConverterEngine uses L = 1.0, m³ = 1000 L).
            val baseFactorOverride = if (dimension == UnitDimension.VOLUME) 1000.0 else 1.0
            val allowed = when (dimension) {
                UnitDimension.LENGTH -> setOf("mm", "cm", "m", "km", "in", "ft", "yd", "mi")
                UnitDimension.AREA -> setOf("mm2", "cm2", "m2", "km2", "in2", "ft2")
                UnitDimension.VOLUME -> setOf("ml", "cm3", "l", "m3", "gal")
                UnitDimension.MASS -> setOf("mg", "g", "kg", "t", "oz", "lb")
                UnitDimension.TIME -> setOf("ms", "s", "min", "h", "d", "yr")
                UnitDimension.SPEED -> setOf("mps", "kph", "mph", "fps", "kn")
                else -> emptySet()
            }
            return UnitConverterEngine.unitsForCategory(shared)
                .filter { it.id in allowed }
                .map { u ->
                    FormulaUnit(
                        id = u.id,
                        symbol = u.symbol,
                        label = u.name,
                        toBaseFactor = u.toBaseFactor.toDouble() / baseFactorOverride
                    )
                }
        }
        return extraUnits[dimension].orEmpty()
    }

    fun findUnit(dimension: UnitDimension, unitId: String?): FormulaUnit? {
        if (unitId == null) return null
        return unitsFor(dimension).firstOrNull { it.id == unitId }
    }

    fun symbolFor(dimension: UnitDimension, unitId: String?): String {
        val found = findUnit(dimension, unitId)
        return found?.symbol ?: dimension.baseUnitSymbol
    }

    /** Converts a value from [fromUnitId] into the SI/canonical base unit of [dimension]. */
    fun toBase(value: Double, dimension: UnitDimension, fromUnitId: String?): Double {
        if (fromUnitId == null) return value
        val baseId = baseUnitId(dimension) ?: return value
        if (fromUnitId == baseId) return value
        val unit = findUnit(dimension, fromUnitId) ?: return value
        return FormulaMathHelpers.ensureFinite(value * unit.toBaseFactor, "Unit conversion")
    }

    /** Converts a value from the SI/canonical base unit of [dimension] into [toUnitId]. */
    fun fromBase(value: Double, dimension: UnitDimension, toUnitId: String?): Double {
        if (toUnitId == null) return value
        val baseId = baseUnitId(dimension) ?: return value
        if (toUnitId == baseId) return value
        val unit = findUnit(dimension, toUnitId) ?: return value
        return FormulaMathHelpers.ensureFinite(value / unit.toBaseFactor, "Unit conversion")
    }
}
