package com.example.formula.solvers

import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.UnitDimension
import com.example.data.catalog.VariableDataType
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaSolveRequest
import com.example.formula.FormulaUnitSupport
import com.example.formula.OutputItem
import com.example.formula.SolverValue
import kotlin.math.floor

/**
 * Shared validation and unit-conversion helpers used across modular Formula Library solvers.
 */
internal object SolverDsl {

    fun scalarInput(
        id: String,
        label: String,
        symbol: String,
        type: VariableDataType = VariableDataType.REAL,
        dimension: UnitDimension = UnitDimension.NONE,
        unitLabel: String? = null,
        required: Boolean = true,
        defaultConstant: Double? = null,
        requiresAngleUnit: Boolean = false,
        helperText: String? = null
    ) = FormulaInputSchema.Scalar(
        variableId = id,
        label = label,
        symbol = symbol,
        type = type,
        dimension = dimension,
        unitLabel = unitLabel,
        required = required,
        defaultConstant = defaultConstant,
        requiresAngleUnit = requiresAngleUnit,
        helperText = helperText
    )

    fun point2DInput(
        pointId: String,
        label: String,
        symbol: String,
        xId: String,
        xSym: String,
        yId: String,
        ySym: String
    ) = FormulaInputSchema.CoordinatePoint(
        variableId = pointId,
        label = label,
        symbol = symbol,
        components = listOf(
            scalarInput(xId, "$symbol x-coordinate", xSym, VariableDataType.REAL),
            scalarInput(yId, "$symbol y-coordinate", ySym, VariableDataType.REAL)
        )
    )

    fun point3DInput(
        pointId: String,
        label: String,
        symbol: String,
        xId: String,
        xSym: String,
        yId: String,
        ySym: String,
        zId: String,
        zSym: String
    ) = FormulaInputSchema.CoordinatePoint(
        variableId = pointId,
        label = label,
        symbol = symbol,
        components = listOf(
            scalarInput(xId, "$symbol x-coordinate", xSym, VariableDataType.REAL),
            scalarInput(yId, "$symbol y-coordinate", ySym, VariableDataType.REAL),
            scalarInput(zId, "$symbol z-coordinate", zSym, VariableDataType.REAL)
        )
    )

    /** Reads a finite scalar value, optionally converting from selected unit to SI base. */
    fun reqScalar(
        req: FormulaSolveRequest,
        id: String,
        label: String,
        dimension: UnitDimension = UnitDimension.NONE,
        defaultValue: Double? = null
    ): Double {
        val raw = req.scalars[id]
            ?: req.constantOverrides[id]
            ?: defaultValue
            ?: throw FieldValidationException(id, "Enter a valid number for $label.")
        if (!raw.isFinite()) throw FieldValidationException(id, "$label must be a finite number.")
        val fromUnit = req.inputUnits[id]
        return if (dimension != UnitDimension.NONE && fromUnit != null) {
            FormulaUnitSupport.toBase(raw, dimension, fromUnit)
        } else {
            raw
        }
    }

    fun optScalar(req: FormulaSolveRequest, id: String): Double? {
        val raw = req.scalars[id] ?: return null
        if (!raw.isFinite()) throw FieldValidationException(id, "Optional value must be finite.")
        return raw
    }

    fun reqPositive(
        req: FormulaSolveRequest,
        id: String,
        label: String,
        dimension: UnitDimension = UnitDimension.NONE,
        defaultValue: Double? = null
    ): Double {
        val value = reqScalar(req, id, label, dimension, defaultValue)
        if (value <= 0.0) throw FieldValidationException(id, "$label must be strictly greater than 0.")
        return value
    }

    fun reqNonNegative(
        req: FormulaSolveRequest,
        id: String,
        label: String,
        dimension: UnitDimension = UnitDimension.NONE
    ): Double {
        val value = reqScalar(req, id, label, dimension)
        if (value < 0.0) throw FieldValidationException(id, "$label cannot be negative.")
        return value
    }

    fun reqNonZero(
        req: FormulaSolveRequest,
        id: String,
        label: String,
        dimension: UnitDimension = UnitDimension.NONE
    ): Double {
        val value = reqScalar(req, id, label, dimension)
        if (value == 0.0) throw DomainFailureException("$label cannot be zero (division by zero).")
        return value
    }

    fun reqProbability(req: FormulaSolveRequest, id: String, label: String): Double {
        val value = reqScalar(req, id, label)
        if (value < 0.0 || value > 1.0) {
            throw FieldValidationException(id, "$label must be between 0 and 1.")
        }
        return value
    }

    fun reqInt(req: FormulaSolveRequest, id: String, label: String): Long {
        val fromInt = req.integers[id]
        if (fromInt != null) return fromInt
        val fromScalar = req.scalars[id]
            ?: throw FieldValidationException(id, "Enter an integer for $label.")
        if (!fromScalar.isFinite() || fromScalar != floor(fromScalar)) {
            throw FieldValidationException(id, "$label must be a whole integer.")
        }
        if (fromScalar < Long.MIN_VALUE.toDouble() || fromScalar > Long.MAX_VALUE.toDouble()) {
            throw OverflowFailureException("$label exceeds supported integer range.")
        }
        return fromScalar.toLong()
    }

    fun reqPositiveInt(req: FormulaSolveRequest, id: String, label: String): Long {
        val v = reqInt(req, id, label)
        if (v < 1L) throw FieldValidationException(id, "$label must be a positive integer (≥ 1).")
        return v
    }

    fun reqNonNegativeInt(req: FormulaSolveRequest, id: String, label: String): Long {
        val v = reqInt(req, id, label)
        if (v < 0L) throw FieldValidationException(id, "$label must be a non-negative integer (≥ 0).")
        return v
    }

    fun reqList(req: FormulaSolveRequest, id: String, label: String, minSize: Int = 1): List<Double> {
        val list = req.numberLists[id]
            ?: throw FieldValidationException(id, "Enter values for $label.")
        if (list.size < minSize) {
            throw FieldValidationException(id, "$label requires at least $minSize valid value(s).")
        }
        if (list.any { !it.isFinite() }) {
            throw FieldValidationException(id, "$label contains a non-finite value.")
        }
        return list
    }

    fun reqPairedList(
        req: FormulaSolveRequest,
        pairId: String,
        xId: String,
        yId: String,
        label: String,
        minSize: Int = 1
    ): Pair<List<Double>, List<Double>> {
        val pair = req.pairedLists[pairId]
            ?: run {
                val xs = req.numberLists[xId]
                val ys = req.numberLists[yId]
                if (xs != null && ys != null) xs to ys
                else throw FieldValidationException(pairId, "Enter paired values for $label.")
            }
        val (xs, ys) = pair
        if (xs.size != ys.size) {
            throw FieldValidationException(pairId, "Each row in $label must have both values (got ${xs.size} and ${ys.size}).")
        }
        if (xs.size < minSize) {
            throw FieldValidationException(pairId, "$label requires at least $minSize valid pair(s).")
        }
        if (xs.any { !it.isFinite() } || ys.any { !it.isFinite() }) {
            throw FieldValidationException(pairId, "$label contains invalid non-finite values.")
        }
        return xs to ys
    }

    /** Creates an output item converting from SI base back to requested output unit when specified. */
    fun scalarOutput(
        req: FormulaSolveRequest,
        id: String,
        label: String,
        symbol: String,
        baseValue: Double,
        dimension: UnitDimension = UnitDimension.NONE,
        defaultUnit: String? = null,
        note: String? = null
    ): OutputItem {
        val finite = FormulaMathHelpers.ensureFinite(baseValue, label)
        val requestedUnit = req.outputUnits[id]
        val displayValue = if (dimension != UnitDimension.NONE && requestedUnit != null) {
            FormulaUnitSupport.fromBase(finite, dimension, requestedUnit)
        } else {
            finite
        }
        val unitText = when {
            dimension != UnitDimension.NONE && requestedUnit != null ->
                FormulaUnitSupport.symbolFor(dimension, requestedUnit)
            defaultUnit != null -> defaultUnit
            dimension != UnitDimension.NONE && dimension.baseUnitSymbol.isNotEmpty() ->
                dimension.baseUnitSymbol
            else -> null
        }
        return OutputItem(
            variableId = id,
            label = label,
            symbol = symbol,
            value = SolverValue.Scalar(displayValue),
            unit = unitText,
            note = note
        )
    }

    fun success(vararg items: OutputItem, warnings: List<String> = emptyList()): FormulaCalculationResult.Success =
        FormulaCalculationResult.Success(outputs = items.toList(), warnings = warnings)

    inline fun executeSafe(block: () -> FormulaCalculationResult): FormulaCalculationResult {
        return try {
            block()
        } catch (e: FieldValidationException) {
            FormulaCalculationResult.ValidationError(e.fieldId, e.message ?: "Invalid input.")
        } catch (e: DomainFailureException) {
            FormulaCalculationResult.DomainError(e.message ?: "Mathematical domain error.")
        } catch (e: OverflowFailureException) {
            FormulaCalculationResult.OverflowError(e.message ?: "Result exceeds numeric range.")
        } catch (e: ArithmeticException) {
            FormulaCalculationResult.OverflowError(e.message ?: "Result exceeds numeric range.")
        } catch (e: IllegalArgumentException) {
            FormulaCalculationResult.DomainError(e.message ?: "Invalid mathematical input.")
        } catch (e: Exception) {
            FormulaCalculationResult.ImplementationError(e.message ?: "Unexpected calculation error.")
        }
    }
}

internal class FieldValidationException(val fieldId: String?, message: String) : RuntimeException(message)
internal class DomainFailureException(message: String) : RuntimeException(message)
internal class OverflowFailureException(message: String) : RuntimeException(message)
