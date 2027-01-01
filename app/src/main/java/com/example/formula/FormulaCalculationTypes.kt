package com.example.formula

import com.example.data.catalog.AngleUnit
import com.example.data.catalog.FormulaCalculationSpec
import com.example.data.catalog.SolverMode
import java.math.BigInteger

/**
 * Typed runtime input payload passed to a [FormulaSolver].
 */
data class FormulaSolveRequest(
    val formulaId: String,
    val modeId: String,
    val scalars: Map<String, Double> = emptyMap(),
    val integers: Map<String, Long> = emptyMap(),
    val numberLists: Map<String, List<Double>> = emptyMap(),
    val pairedLists: Map<String, Pair<List<Double>, List<Double>>> = emptyMap(),
    val points: Map<String, List<Double>> = emptyMap(),
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val inputUnits: Map<String, String> = emptyMap(),
    val outputUnits: Map<String, String> = emptyMap(),
    val constantOverrides: Map<String, Double> = emptyMap()
)

/**
 * Typed mathematical output value — avoids forcing multi-output, complex, point,
 * or classification results into a single string.
 */
sealed interface SolverValue {
    data class Scalar(val value: Double) : SolverValue
    data class ExactInteger(val value: BigInteger, val approxDouble: Double? = null) : SolverValue
    data class Complex(val real: Double, val imaginary: Double) : SolverValue
    data class Point2D(val x: Double, val y: Double) : SolverValue
    data class Point3D(val x: Double, val y: Double, val z: Double) : SolverValue
    data class MultiScalar(val values: Map<String, Double>) : SolverValue
    data class RootSet(val classification: String, val roots: List<SolverValue>) : SolverValue
    data class TextLabel(val text: String) : SolverValue

    fun toDisplayString(): String = when (this) {
        is Scalar -> FormulaMathHelpers.formatDouble(value)
        is ExactInteger -> {
            val exact = value.toString()
            if (exact.length <= 24) exact
            else approxDouble?.let { "${FormulaMathHelpers.formatDouble(it)} (≈ ${exact.length} digits)" }
                ?: "${exact.take(10)}… (${exact.length} digits)"
        }
        is Complex -> FormulaMathHelpers.formatComplex(real, imaginary)
        is Point2D -> "(${FormulaMathHelpers.formatDouble(x)}, ${FormulaMathHelpers.formatDouble(y)})"
        is Point3D -> "(${FormulaMathHelpers.formatDouble(x)}, ${FormulaMathHelpers.formatDouble(y)}, ${FormulaMathHelpers.formatDouble(z)})"
        is MultiScalar -> values.entries.joinToString(", ") { "${it.key} = ${FormulaMathHelpers.formatDouble(it.value)}" }
        is RootSet -> "$classification: ${roots.joinToString(" , ") { it.toDisplayString() }}"
        is TextLabel -> text
    }
}

/**
 * Structured output item preserving stable variable ID, raw typed value, unit, and optional note.
 */
data class OutputItem(
    val variableId: String,
    val label: String,
    val symbol: String,
    val value: SolverValue,
    val unit: String? = null,
    val note: String? = null
)

/**
 * Sealed result distinguishing mathematical invalidity from numeric overflow,
 * validation issues, unsupported operations, and internal errors.
 */
sealed interface FormulaCalculationResult {
    data class Success(
        val outputs: List<OutputItem>,
        val warnings: List<String> = emptyList()
    ) : FormulaCalculationResult {
        val primaryOutput: OutputItem get() = outputs.first()
    }

    data class ValidationError(
        val fieldId: String? = null,
        val message: String
    ) : FormulaCalculationResult

    data class DomainError(
        val message: String
    ) : FormulaCalculationResult

    data class OverflowError(
        val message: String
    ) : FormulaCalculationResult

    data class UnsupportedError(
        val message: String
    ) : FormulaCalculationResult

    data class ImplementationError(
        val message: String
    ) : FormulaCalculationResult
}

/**
 * Pure Kotlin solver contract for a specific `(formulaId, modeId)`.
 */
fun interface FormulaSolver {
    fun solve(request: FormulaSolveRequest): FormulaCalculationResult
}

/**
 * Explicit registration pairing a calculation spec mode with its Kotlin solver.
 */
data class FormulaModeRegistration(
    val mode: SolverMode,
    val solver: FormulaSolver
)

/**
 * Explicit registration binding one formula's calculation spec and all of its mode solvers.
 */
data class FormulaRegistration(
    val spec: FormulaCalculationSpec,
    val modeSolvers: List<FormulaModeRegistration>
)
