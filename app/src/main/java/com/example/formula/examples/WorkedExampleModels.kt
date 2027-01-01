package com.example.formula.examples

import com.example.data.catalog.AngleUnit
import com.example.formula.SolverValue

/**
 * Pedagogical difficulty level displayed as a restrained badge on each worked example.
 */
enum class ExampleDifficulty(val label: String) {
    BASIC("Basic"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

/**
 * Structured representation of a given quantity or dataset shown in the "Given" block.
 */
data class ExampleVariable(
    val variableId: String,
    val symbol: String,
    val label: String,
    val displayValue: String,
    val unit: String? = null,
    val note: String? = null
)

/**
 * Single sequential derivation step inside a worked example.
 */
data class WorkedExampleStep(
    val stepNumber: Int,
    val title: String,
    val explanation: String,
    val expression: String,
    val substitution: String? = null,
    val intermediateResult: String? = null,
    val unit: String? = null,
    val note: String? = null
)

/**
 * Independently verified expected output matching the formula solver's output variable ID.
 * When [expectedValue] is present, unit tests verify consistency against `FormulaSolverRegistry`.
 */
data class ExpectedExampleOutput(
    val variableId: String,
    val label: String,
    val symbol: String,
    val displayValue: String,
    val expectedValue: SolverValue? = null,
    val unit: String? = null,
    val absTolerance: Double = 1e-6,
    val relTolerance: Double = 1e-5,
    val note: String? = null
)

/**
 * Complete offline Worked Example keyed strictly by stable `(formulaId, modeId)`.
 * Never parsed from display strings and never wired to a second calculation engine.
 */
data class FormulaWorkedExample(
    val id: String,
    val formulaId: String,
    val modeId: String?,
    val title: String,
    val problemStatement: String,
    val difficulty: ExampleDifficulty,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val givenVariables: List<ExampleVariable>,
    val scalarInputs: Map<String, String> = emptyMap(),
    val listInputs: Map<String, List<String>> = emptyMap(),
    val pairedInputs: Map<String, List<Pair<String, String>>> = emptyMap(),
    val inputUnits: Map<String, String> = emptyMap(),
    val outputUnits: Map<String, String> = emptyMap(),
    val assumptions: List<String> = emptyList(),
    val steps: List<WorkedExampleStep>,
    val expectedOutputs: List<ExpectedExampleOutput>,
    val finalAnswerSummary: String,
    val interpretation: String,
    val notes: String? = null,
    val isConceptualOnly: Boolean = false
)

/**
 * Documented rationale for Tier 4 REFERENCE_ONLY formulas intentionally excluded from
 * worked numerical examples.
 */
data class ReferenceExampleExclusion(
    val formulaId: String,
    val reason: String
)

/**
 * Concise immutable builder helper for keeping example catalogue files clean and readable.
 */
internal fun givenVar(
    id: String,
    symbol: String,
    label: String,
    value: String,
    unit: String? = null,
    note: String? = null
) = ExampleVariable(
    variableId = id,
    symbol = symbol,
    label = label,
    displayValue = value,
    unit = unit,
    note = note
)

internal fun step(
    number: Int,
    title: String,
    explanation: String,
    expression: String,
    substitution: String? = null,
    intermediateResult: String? = null,
    unit: String? = null,
    note: String? = null
) = WorkedExampleStep(
    stepNumber = number,
    title = title,
    explanation = explanation,
    expression = expression,
    substitution = substitution,
    intermediateResult = intermediateResult,
    unit = unit,
    note = note
)

internal fun expectScalar(
    id: String,
    label: String,
    symbol: String,
    value: Double,
    display: String,
    unit: String? = null,
    absTol: Double = 1e-6,
    relTol: Double = 1e-5,
    note: String? = null
) = ExpectedExampleOutput(
    variableId = id,
    label = label,
    symbol = symbol,
    displayValue = display,
    expectedValue = SolverValue.Scalar(value),
    unit = unit,
    absTolerance = absTol,
    relTolerance = relTol,
    note = note
)

internal fun expectInt(
    id: String,
    label: String,
    symbol: String,
    value: Long,
    display: String = value.toString(),
    unit: String? = null,
    note: String? = null
) = ExpectedExampleOutput(
    variableId = id,
    label = label,
    symbol = symbol,
    displayValue = display,
    expectedValue = SolverValue.ExactInteger(java.math.BigInteger.valueOf(value), value.toDouble()),
    unit = unit,
    note = note
)

internal fun expectConcept(
    id: String,
    label: String,
    symbol: String,
    display: String,
    unit: String? = null,
    note: String? = null
) = ExpectedExampleOutput(
    variableId = id,
    label = label,
    symbol = symbol,
    displayValue = display,
    expectedValue = null,
    unit = unit,
    note = note
)
