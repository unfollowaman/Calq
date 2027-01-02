package com.example.data.catalog

import com.example.formula.FormulaMathHelpers

@DslMarker
internal annotation class FormulaCatalogDsl

/**
 * Shared immutable physical & mathematical constants reused across formula catalogue files.
 */
internal object CalqFormulaConstants {
    val pi = FormulaConstant(
        id = "const_pi",
        symbol = "π",
        value = kotlin.math.PI,
        description = "Ratio of a circle's circumference to its diameter (≈ 3.141592653589793)",
        isUserEditable = false
    )

    val euler = FormulaConstant(
        id = "const_e",
        symbol = "e",
        value = kotlin.math.E,
        description = "Euler's number (≈ 2.718281828459045)",
        isUserEditable = false
    )

    val gravity = FormulaConstant(
        id = "const_g",
        symbol = "g",
        value = FormulaMathHelpers.STANDARD_GRAVITY,
        unit = "m/s²",
        dimension = UnitDimension.ACCELERATION,
        description = "Standard Earth gravitational acceleration (9.80665 m/s²)",
        isUserEditable = true
    )

    val bigG = FormulaConstant(
        id = "const_G",
        symbol = "G",
        value = FormulaMathHelpers.GRAVITATIONAL_CONSTANT,
        unit = "N·m²/kg²",
        dimension = UnitDimension.NONE,
        description = "Universal gravitational constant (CODATA 2018: 6.67430 × 10⁻¹¹ N·m²/kg²)",
        isUserEditable = false
    )
}

@FormulaCatalogDsl
internal class VariableScope {
    val variables = mutableListOf<VariableDefinition>()

    // Concise type & dimension aliases scoped strictly to formula definitions.
    val REAL = VariableDataType.REAL
    val POS = VariableDataType.POSITIVE_REAL
    val NONNEG = VariableDataType.NON_NEGATIVE_REAL
    val INT = VariableDataType.INTEGER
    val NONNEG_INT = VariableDataType.NON_NEGATIVE_INTEGER
    val POS_INT = VariableDataType.POSITIVE_INTEGER
    val ANGLE = VariableDataType.ANGLE
    val FUNC = VariableDataType.FUNCTION
    val POINT = VariableDataType.COORDINATE_POINT
    val PROB = VariableDataType.PROBABILITY
    val EXPR = VariableDataType.EXPRESSION
    val NUM_LIST = VariableDataType.NUMBER_LIST
    val PAIRED_LIST = VariableDataType.PAIRED_NUMBER_LIST
    val COMPLEX = VariableDataType.COMPLEX

    val NONE = UnitDimension.NONE
    val LEN = UnitDimension.LENGTH
    val AREA = UnitDimension.AREA
    val VOL = UnitDimension.VOLUME
    val MASS = UnitDimension.MASS
    val TIME = UnitDimension.TIME
    val SPEED = UnitDimension.SPEED
    val ACCEL = UnitDimension.ACCELERATION
    val FORCE = UnitDimension.FORCE
    val ENERGY = UnitDimension.ENERGY
    val POWER = UnitDimension.POWER
    val DENSITY = UnitDimension.DENSITY
    val ANG = UnitDimension.ANGLE
    val FREQ = UnitDimension.FREQUENCY
    val VOLT = UnitDimension.VOLTAGE
    val CURR = UnitDimension.CURRENT
    val RES = UnitDimension.RESISTANCE
    val PCT = UnitDimension.PERCENT
    val RATE = UnitDimension.RATE_PER_TIME
    val CURRENCY = UnitDimension.CURRENCY

    fun inp(
        sym: String,
        desc: String,
        id: String = deriveVariableId(sym),
        type: VariableDataType = REAL,
        unit: String? = null,
        dim: UnitDimension = NONE,
        rest: String? = null,
        default: Double? = null,
        opt: Boolean = false,
        editable: Boolean = true,
        helper: String? = null
    ) {
        variables += VariableDefinition(
            symbol = sym,
            description = desc,
            id = id,
            type = type,
            unit = unit,
            restriction = rest,
            role = VariableRole.INPUT,
            dimension = dim,
            defaultValue = default,
            isOptional = opt,
            isUserEditable = editable,
            helperText = helper
        )
    }

    fun out(
        sym: String,
        desc: String,
        id: String = deriveVariableId(sym),
        type: VariableDataType = REAL,
        unit: String? = null,
        dim: UnitDimension = NONE,
        rest: String? = null
    ) {
        variables += VariableDefinition(
            symbol = sym,
            description = desc,
            id = id,
            type = type,
            unit = unit,
            restriction = rest,
            role = VariableRole.OUTPUT,
            dimension = dim
        )
    }

    fun mid(
        sym: String,
        desc: String,
        id: String = deriveVariableId(sym),
        type: VariableDataType = REAL,
        unit: String? = null,
        dim: UnitDimension = NONE,
        rest: String? = null
    ) {
        variables += VariableDefinition(
            symbol = sym,
            description = desc,
            id = id,
            type = type,
            unit = unit,
            restriction = rest,
            role = VariableRole.INTERMEDIATE,
            dimension = dim
        )
    }

    fun cnst(
        sym: String,
        desc: String,
        id: String = deriveVariableId(sym),
        type: VariableDataType = POS,
        unit: String? = null,
        dim: UnitDimension = NONE,
        default: Double? = null,
        editable: Boolean = false
    ) {
        variables += VariableDefinition(
            symbol = sym,
            description = desc,
            id = id,
            type = type,
            unit = unit,
            role = VariableRole.CONSTANT,
            dimension = dim,
            defaultValue = default,
            isUserEditable = editable
        )
    }

    fun idx(
        sym: String,
        desc: String,
        id: String = deriveVariableId(sym),
        type: VariableDataType = INT,
        rest: String? = null
    ) {
        variables += VariableDefinition(
            symbol = sym,
            description = desc,
            id = id,
            type = type,
            restriction = rest,
            role = VariableRole.INDEX
        )
    }
}

@FormulaCatalogDsl
internal class CategoryFormulaScope(private val category: FormulaCategory) {
    val entries = mutableListOf<FormulaEntry>()
    private var nextDisplayOrder = 1

    val DIRECT = CalculationReadiness.DIRECT_NUMERIC
    val SPECIAL = CalculationReadiness.NUMERIC_SPECIAL
    val STRUCTURED = CalculationReadiness.STRUCTURED_INPUT
    val REF = CalculationReadiness.REFERENCE_ONLY

    fun formula(
        id: String,
        name: String,
        expression: String,
        plain: String = expression,
        readiness: CalculationReadiness = CalculationReadiness.REFERENCE_ONLY,
        aliases: List<String> = emptyList(),
        units: String? = null,
        conditions: List<String> = emptyList(),
        specialCases: List<String> = emptyList(),
        constants: List<FormulaConstant> = emptyList(),
        explanation: String,
        displayOrder: Int = nextDisplayOrder++,
        vars: VariableScope.() -> Unit
    ) {
        val varScope = VariableScope().apply(vars)
        entries += FormulaEntry(
            id = id,
            name = name,
            expression = expression,
            plainTextExpression = plain,
            category = category,
            variables = varScope.variables,
            explanation = explanation,
            units = units,
            aliases = aliases,
            conditions = conditions,
            specialCases = specialCases,
            constants = constants,
            readiness = readiness,
            displayOrder = displayOrder
        )
        nextDisplayOrder = displayOrder + 1
    }
}

internal fun categoryFormulas(
    category: FormulaCategory,
    block: CategoryFormulaScope.() -> Unit
): List<FormulaEntry> = CategoryFormulaScope(category).apply(block).entries
