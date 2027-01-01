package com.example.data.catalog

/**
 * Stable formula categories for CALQ's Formula Library.
 * Enum constant names for original categories are preserved where unchanged.
 * Ordering and UI display are driven purely by [displayOrder] and catalogue metadata.
 */
enum class FormulaCategory(
    val id: String,
    val displayName: String,
    val description: String,
    val displayOrder: Int,
    val iconKey: String
) {
    ARITHMETIC(
        id = "arithmetic",
        displayName = "Arithmetic",
        description = "Percentages, ratios, proportions, weighted averages, and exponent basics.",
        displayOrder = 1,
        iconKey = "percent"
    ),
    ALGEBRA(
        id = "algebra",
        displayName = "Algebra",
        description = "Equations, factoring, polynomials, radicals, and 2x2 linear systems.",
        displayOrder = 2,
        iconKey = "functions"
    ),
    LOGARITHMS(
        id = "logarithms",
        displayName = "Logarithms",
        description = "Logarithm laws, base conversion, and exponential growth or decay.",
        displayOrder = 3,
        iconKey = "superscript"
    ),
    SEQUENCES_SERIES(
        id = "sequences_series",
        displayName = "Sequences & Series",
        description = "Arithmetic, geometric, and harmonic progressions and finite sums.",
        displayOrder = 4,
        iconKey = "format_list_numbered"
    ),
    GEOMETRY(
        id = "geometry",
        displayName = "Geometry",
        description = "Two-dimensional plane figures, triangles, circles, and polygons.",
        displayOrder = 5,
        iconKey = "change_history"
    ),
    MENSURATION(
        id = "mensuration",
        displayName = "Mensuration",
        description = "Three-dimensional surface area and volume formulas.",
        displayOrder = 6,
        iconKey = "view_in_ar"
    ),
    TRIGONOMETRY(
        id = "trigonometry",
        displayName = "Trigonometry",
        description = "Identities, angle formulas, conversions, and triangle laws.",
        displayOrder = 7,
        iconKey = "waves"
    ),
    COORDINATE_GEOMETRY(
        id = "coordinate_geometry",
        displayName = "Coordinate Geometry",
        description = "Cartesian lines, distances, midpoints, circles, and conic sections.",
        displayOrder = 8,
        iconKey = "grid_on"
    ),
    CALCULUS(
        id = "calculus",
        displayName = "Calculus",
        description = "Differentiation rules, integration techniques, and series expansions.",
        displayOrder = 9,
        iconKey = "timeline"
    ),
    STATISTICS(
        id = "statistics",
        displayName = "Statistics",
        description = "Measures of center, dispersion, correlation, and linear regression.",
        displayOrder = 10,
        iconKey = "bar_chart"
    ),
    PROBABILITY(
        id = "probability",
        displayName = "Probability",
        description = "Combinatorics, conditional probability, and discrete distributions.",
        displayOrder = 11,
        iconKey = "casino"
    ),
    COMMERCIAL_MATH(
        id = "commercial_math",
        displayName = "Commercial Math",
        description = "Interest, compounding, discounts, margins, CAGR, and loan payments.",
        displayOrder = 12,
        iconKey = "account_balance"
    ),
    PHYSICS(
        id = "physics",
        displayName = "Physics",
        description = "Kinematics, mechanics, energy, gravitation, electricity, and waves.",
        displayOrder = 13,
        iconKey = "bolt"
    );

    companion object {
        private val byId: Map<String, FormulaCategory> = entries.associateBy { it.id }

        val ordered: List<FormulaCategory> = entries.sortedBy { it.displayOrder }

        fun fromId(id: String): FormulaCategory? = byId[id]
    }
}

/**
 * Semantic variable types used for typed input generation and domain validation.
 */
enum class VariableDataType {
    REAL,
    POSITIVE_REAL,
    NON_NEGATIVE_REAL,
    INTEGER,
    NON_NEGATIVE_INTEGER,
    POSITIVE_INTEGER,
    ANGLE,
    FUNCTION,
    COORDINATE_POINT,
    PROBABILITY,
    EXPRESSION,
    NUMBER_LIST,
    PAIRED_NUMBER_LIST,
    COMPLEX
}

/**
 * Role a symbol plays inside a formula so constants, intermediates, and dummy
 * indices are never exposed as ordinary required user inputs.
 */
enum class VariableRole {
    INPUT,
    OUTPUT,
    CONSTANT,
    INTERMEDIATE,
    INDEX
}

/**
 * Calculation readiness tier mapped across all 139 catalogue entries.
 */
enum class CalculationReadiness(val displayLabel: String) {
    DIRECT_NUMERIC("Interactive"),
    NUMERIC_SPECIAL("Interactive · Multi-mode"),
    STRUCTURED_INPUT("Interactive · Structured"),
    REFERENCE_ONLY("Reference only")
}

/**
 * Physical or mathematical unit dimension for compatible unit conversion.
 */
enum class UnitDimension(val baseUnitSymbol: String) {
    NONE(""),
    LENGTH("m"),
    AREA("m²"),
    VOLUME("m³"),
    MASS("kg"),
    TIME("s"),
    SPEED("m/s"),
    ACCELERATION("m/s²"),
    FORCE("N"),
    ENERGY("J"),
    POWER("W"),
    DENSITY("kg/m³"),
    ANGLE("rad"),
    FREQUENCY("Hz"),
    VOLTAGE("V"),
    CURRENT("A"),
    RESISTANCE("Ω"),
    PERCENT("%"),
    RATE_PER_TIME("1/s"),
    CURRENCY("")
}

/**
 * Angle measurement mode for trigonometric and circular-geometry solvers.
 */
enum class AngleUnit(val label: String, val symbol: String) {
    DEG("DEG", "°"),
    RAD("RAD", "rad")
}

/**
 * Explicit metadata for mathematical and physical constants used in formulas.
 */
data class FormulaConstant(
    val id: String,
    val symbol: String,
    val value: Double,
    val unit: String? = null,
    val dimension: UnitDimension = UnitDimension.NONE,
    val description: String,
    val isUserEditable: Boolean = false
)

/**
 * Describes a single atomic variable, output, constant, intermediate, or index.
 * Positional `(symbol, description)` construction remains backwards-compatible.
 */
data class VariableDefinition(
    val symbol: String,
    val description: String,
    val id: String = deriveVariableId(symbol),
    val type: VariableDataType = VariableDataType.REAL,
    val unit: String? = null,
    val restriction: String? = null,
    val role: VariableRole = VariableRole.INPUT,
    val dimension: UnitDimension = UnitDimension.NONE,
    val defaultValue: Double? = null,
    val isOptional: Boolean = false,
    val isUserEditable: Boolean = true,
    val helperText: String? = null
)

/**
 * Typed input schemas driving dynamic Compose form controls and validation.
 */
sealed interface FormulaInputSchema {
    val variableId: String
    val label: String
    val helperText: String?

    data class Scalar(
        override val variableId: String,
        override val label: String,
        val symbol: String,
        val type: VariableDataType = VariableDataType.REAL,
        val dimension: UnitDimension = UnitDimension.NONE,
        val unitLabel: String? = null,
        val required: Boolean = true,
        val defaultConstant: Double? = null,
        val requiresAngleUnit: Boolean = false,
        override val helperText: String? = null
    ) : FormulaInputSchema

    data class NumberList(
        override val variableId: String,
        override val label: String,
        val symbol: String,
        val minSize: Int = 1,
        val elementType: VariableDataType = VariableDataType.REAL,
        override val helperText: String? = null
    ) : FormulaInputSchema

    data class PairedList(
        override val variableId: String,
        val xVariableId: String,
        val yVariableId: String,
        override val label: String,
        val xLabel: String,
        val yLabel: String,
        val minSize: Int = 1,
        val yElementType: VariableDataType = VariableDataType.REAL,
        val requirePositiveYSum: Boolean = false,
        val requireUnitYSum: Boolean = false,
        override val helperText: String? = null
    ) : FormulaInputSchema

    data class CoordinatePoint(
        override val variableId: String,
        override val label: String,
        val symbol: String,
        val components: List<Scalar>,
        override val helperText: String? = null
    ) : FormulaInputSchema
}

/**
 * Represents one explicit executable calculation mode within a formula.
 */
data class SolverMode(
    val modeId: String,
    val label: String,
    val inputs: List<FormulaInputSchema>,
    val outputVariableIds: List<String>,
    val requiresAngleUnit: Boolean = false,
    val description: String? = null,
    val specialCaseNotes: List<String> = emptyList()
)

/**
 * Typed executable calculation specification keyed by stable [formulaId].
 * Strictly separated from human-readable display expressions.
 */
data class FormulaCalculationSpec(
    val formulaId: String,
    val readiness: CalculationReadiness,
    val modes: List<SolverMode>,
    val supportsUnitConversion: Boolean = false,
    val constants: List<FormulaConstant> = emptyList(),
    val notes: List<String> = emptyList()
)

/**
 * Metadata placeholder for step-by-step worked examples.
 */
data class WorkedExampleStep(
    val stepNumber: Int,
    val instruction: String,
    val expression: String
)

data class WorkedExample(
    val id: String,
    val title: String,
    val givenValues: Map<String, String>,
    val steps: List<WorkedExampleStep>,
    val finalResult: String
)

/**
 * Scalable immutable formula record serving as CALQ's long-term catalogue schema.
 * Display notation (`expression`) is kept strictly separate from `plainTextExpression`
 * and executable `calculationSpec`.
 */
data class FormulaEntry(
    val id: String,
    val name: String,
    val expression: String,
    val category: FormulaCategory,
    val variables: List<VariableDefinition>,
    val explanation: String,
    val units: String? = null,
    val aliases: List<String> = emptyList(),
    val plainTextExpression: String = expression,
    val shortDescription: String = extractFirstSentence(explanation),
    val conditions: List<String> = emptyList(),
    val specialCases: List<String> = emptyList(),
    val constants: List<FormulaConstant> = emptyList(),
    val readiness: CalculationReadiness = CalculationReadiness.REFERENCE_ONLY,
    val calculationSpec: FormulaCalculationSpec? = null,
    val workedExamples: List<WorkedExample> = emptyList(),
    val displayOrder: Int = 0
) {
    val categoryId: String get() = category.id
}

private val COMMON_ABBREVIATIONS = setOf("e.g.", "i.e.", "etc.", "vs.", "approx.", "eq.", "no.")

/**
 * Safely extracts the first full sentence from [text] without splitting on decimal
 * numbers (e.g. `9.81`, `0.5`) or common abbreviations (e.g. `e.g.`, `i.e.`).
 */
internal fun extractFirstSentence(text: String): String {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return ""
    var i = 0
    while (i < trimmed.length) {
        val ch = trimmed[i]
        if (ch == '.' || ch == '!' || ch == '?') {
            val isEnd = i == trimmed.lastIndex
            val nextIsSpace = i + 1 < trimmed.length && trimmed[i + 1].isWhitespace()
            val prevIsDigit = i > 0 && trimmed[i - 1].isDigit()
            val nextIsDigit = i + 1 < trimmed.length && trimmed[i + 1].isDigit()
            val isDecimal = ch == '.' && prevIsDigit && nextIsDigit
            val isAbbrev = ch == '.' && COMMON_ABBREVIATIONS.any { abbr ->
                val start = i + 1 - abbr.length
                start >= 0 && trimmed.substring(start, i + 1).equals(abbr, ignoreCase = true)
            }
            if (!isDecimal && !isAbbrev && (isEnd || nextIsSpace)) {
                return trimmed.substring(0, i + 1).trim()
            }
        }
        i++
    }
    return trimmed
}

/**
 * Legacy deterministic normalizer kept only as default for non-colliding display-only
 * symbols. All executable formulas and previously colliding variables MUST specify
 * explicit `id` values.
 */
internal fun deriveVariableId(symbol: String): String {
    val normalized = symbol
        .replace("₀", "0").replace("₁", "1").replace("₂", "2").replace("₃", "3")
        .replace("ₙ", "n").replace("ᵢ", "i").replace("ₖ", "k").replace("ₓ", "x")
        .replace("θ", "theta").replace("α", "alpha").replace("β", "beta")
        .replace("λ", "lambda").replace("μ", "mu").replace("σ", "sigma")
        .replace("ρ", "rho").replace("Δ", "delta").replace("π", "pi")
        .replace("x̄", "x_bar").replace("ȳ", "y_bar").replace("ŷ", "y_hat")
        .replace("∪", "_union_").replace("∩", "_intersect_").replace("|", "_given_")
        .replace("'", "_prime")
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
    return normalized.ifEmpty { "var" }
}
