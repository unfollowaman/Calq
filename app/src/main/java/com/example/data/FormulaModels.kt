package com.example.data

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
 * Semantic variable types prepared for future interactive solvers and input validation.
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
    EXPRESSION
}

/**
 * Describes a single variable or symbol group appearing in a formula.
 * Positional `(symbol, description)` construction remains backwards-compatible.
 */
data class VariableDefinition(
    val symbol: String,
    val description: String,
    val id: String = deriveVariableId(symbol),
    val type: VariableDataType = VariableDataType.REAL,
    val unit: String? = null,
    val restriction: String? = null
)

/**
 * Metadata placeholder for future executable formula solvers.
 * Strictly separated from human-readable display expressions.
 */
data class FormulaCalculationSpec(
    val targetVariableId: String,
    val inputVariableIds: List<String>,
    val formulaKey: String,
    val supportsUnitConversion: Boolean = false
)

/**
 * Metadata placeholder for future step-by-step worked examples.
 * Not rendered in Phase 1.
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
 * and any future executable `calculationSpec`.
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
    val shortDescription: String = explanation.substringBefore(".").let { first ->
        if (first.length < explanation.length) "$first." else first
    },
    val conditions: List<String> = emptyList(),
    val specialCases: List<String> = emptyList(),
    val calculationSpec: FormulaCalculationSpec? = null,
    val workedExamples: List<WorkedExample> = emptyList(),
    val displayOrder: Int = 0
) {
    val categoryId: String get() = category.id
}

internal fun deriveVariableId(symbol: String): String {
    val normalized = symbol
        .replace("₀", "0").replace("₁", "1").replace("₂", "2").replace("₃", "3")
        .replace("ₙ", "n").replace("ᵢ", "i").replace("ₖ", "k").replace("ₓ", "x")
        .replace("θ", "theta").replace("α", "alpha").replace("β", "beta")
        .replace("λ", "lambda").replace("μ", "mu").replace("σ", "sigma")
        .replace("ρ", "rho").replace("Δ", "delta").replace("π", "pi")
        .replace("x̄", "x_bar").replace("ȳ", "y_bar").replace("ŷ", "y_hat")
        .replace("'", "_prime")
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
    return normalized.ifEmpty { "var" }
}
