package com.example.viewmodel

import com.example.data.catalog.AngleUnit
import com.example.data.catalog.FormulaCalculationSpec
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.SolverMode
import com.example.data.catalog.UnitDimension
import com.example.data.catalog.VariableDataType
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaSolveRequest
import com.example.formula.FormulaSolverRegistry
import com.example.formula.FormulaUnitSupport

/**
 * Editable UI row for a paired list `(x, y)` structured input.
 */
data class PairedInputRow(
    val id: Int,
    val xText: String = "",
    val yText: String = ""
)

/**
 * Pure immutable state for the active formula's interactive calculator panel.
 */
data class FormulaCalculatorState(
    val formulaId: String? = null,
    val spec: FormulaCalculationSpec? = null,
    val activeModeId: String = "default",
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val scalarInputs: Map<String, String> = emptyMap(),
    val listInputs: Map<String, List<String>> = emptyMap(),
    val pairedInputs: Map<String, List<PairedInputRow>> = emptyMap(),
    val inputUnits: Map<String, String> = emptyMap(),
    val outputUnits: Map<String, String> = emptyMap(),
    val result: FormulaCalculationResult? = null,
    val nextRowId: Int = 100
) {
    val activeMode: SolverMode?
        get() = spec?.modes?.firstOrNull { it.modeId == activeModeId } ?: spec?.modes?.firstOrNull()

    companion object {
        fun forFormula(formulaId: String?): FormulaCalculatorState {
            if (formulaId == null) return FormulaCalculatorState()
            val spec = FormulaSolverRegistry.specFor(formulaId)
                ?: return FormulaCalculatorState(formulaId = formulaId, spec = null)
            val firstMode = spec.modes.first()
            return buildInitialState(formulaId, spec, firstMode, AngleUnit.DEG)
        }

        fun switchMode(state: FormulaCalculatorState, modeId: String): FormulaCalculatorState {
            val spec = state.spec ?: return state
            val targetMode = spec.modes.firstOrNull { it.modeId == modeId } ?: return state
            val initialized = buildInitialState(state.formulaId ?: spec.formulaId, spec, targetMode, state.angleUnit)
            // Preserve any matching user-entered values across modes for ergonomic switching
            return initialized.copy(
                scalarInputs = initialized.scalarInputs + state.scalarInputs.filterKeys { it in initialized.scalarInputs },
                inputUnits = initialized.inputUnits + state.inputUnits.filterKeys { it in initialized.inputUnits }
            )
        }

        private fun buildInitialState(
            formulaId: String,
            spec: FormulaCalculationSpec,
            mode: SolverMode,
            angleUnit: AngleUnit
        ): FormulaCalculatorState {
            val scalars = linkedMapOf<String, String>()
            val lists = linkedMapOf<String, List<String>>()
            val pairs = linkedMapOf<String, List<PairedInputRow>>()
            val inUnits = linkedMapOf<String, String>()
            val outUnits = linkedMapOf<String, String>()
            var rowId = 1

            for (inp in mode.inputs) {
                when (inp) {
                    is FormulaInputSchema.Scalar -> {
                        scalars[inp.variableId] = inp.defaultConstant?.let { FormulaMathHelpers.formatDouble(it) } ?: ""
                        if (spec.supportsUnitConversion && inp.dimension != UnitDimension.NONE) {
                            FormulaUnitSupport.baseUnitId(inp.dimension)?.let { inUnits[inp.variableId] = it }
                        }
                    }
                    is FormulaInputSchema.CoordinatePoint -> {
                        for (comp in inp.components) {
                            scalars[comp.variableId] = ""
                        }
                    }
                    is FormulaInputSchema.NumberList -> {
                        val initialCount = maxOf(inp.minSize, 3)
                        lists[inp.variableId] = List(initialCount) { "" }
                    }
                    is FormulaInputSchema.PairedList -> {
                        val initialCount = maxOf(inp.minSize, 3)
                        pairs[inp.variableId] = List(initialCount) { PairedInputRow(id = rowId++) }
                    }
                }
            }

            return FormulaCalculatorState(
                formulaId = formulaId,
                spec = spec,
                activeModeId = mode.modeId,
                angleUnit = angleUnit,
                scalarInputs = scalars,
                listInputs = lists,
                pairedInputs = pairs,
                inputUnits = inUnits,
                outputUnits = outUnits,
                result = null,
                nextRowId = rowId + 1
            )
        }

        /** Builds a typed [FormulaSolveRequest] from current text fields and runs [FormulaSolverRegistry.solve]. */
        fun evaluate(state: FormulaCalculatorState): FormulaCalculationResult {
            val spec = state.spec
                ?: return FormulaCalculationResult.UnsupportedError("This formula is reference-only.")
            val mode = state.activeMode
                ?: return FormulaCalculationResult.UnsupportedError("No calculation mode available.")

            val scalars = linkedMapOf<String, Double>()
            val integers = linkedMapOf<String, Long>()
            val numberLists = linkedMapOf<String, List<Double>>()
            val pairedLists = linkedMapOf<String, Pair<List<Double>, List<Double>>>()
            val effectiveInputUnits = state.inputUnits.toMutableMap()

            for (inp in mode.inputs) {
                when (inp) {
                    is FormulaInputSchema.Scalar -> {
                        val raw = state.scalarInputs[inp.variableId].orEmpty().trim()
                        if (raw.isEmpty()) {
                            if (inp.defaultConstant != null) {
                                scalars[inp.variableId] = inp.defaultConstant
                                // defaultConstant is always expressed in SI base units, so do not
                                // apply a user-selected non-base unit override to it.
                                effectiveInputUnits.remove(inp.variableId)
                                continue
                            }
                            if (!inp.required) continue
                            return FormulaCalculationResult.ValidationError(
                                fieldId = inp.variableId,
                                message = "Enter a value for ${inp.label}."
                            )
                        }
                        if (isIntegerType(inp.type)) {
                            val parsed = FormulaMathHelpers.parseStrictInteger(raw)
                                ?: return FormulaCalculationResult.ValidationError(
                                    fieldId = inp.variableId,
                                    message = "${inp.label} must be a whole integer."
                                )
                            integers[inp.variableId] = parsed
                            scalars[inp.variableId] = parsed.toDouble()
                        } else {
                            val parsed = FormulaMathHelpers.parseStrictNumber(raw)
                                ?: return FormulaCalculationResult.ValidationError(
                                    fieldId = inp.variableId,
                                    message = "Enter a valid number for ${inp.label}."
                                )
                            scalars[inp.variableId] = parsed
                        }
                    }
                    is FormulaInputSchema.CoordinatePoint -> {
                        for (comp in inp.components) {
                            val raw = state.scalarInputs[comp.variableId].orEmpty().trim()
                            if (raw.isEmpty()) {
                                return FormulaCalculationResult.ValidationError(
                                    fieldId = comp.variableId,
                                    message = "Enter ${comp.label}."
                                )
                            }
                            val parsed = FormulaMathHelpers.parseStrictNumber(raw)
                                ?: return FormulaCalculationResult.ValidationError(
                                    fieldId = comp.variableId,
                                    message = "Enter a valid number for ${comp.label}."
                                )
                            scalars[comp.variableId] = parsed
                        }
                    }
                    is FormulaInputSchema.NumberList -> {
                        val rows = state.listInputs[inp.variableId].orEmpty()
                        val parsedList = mutableListOf<Double>()
                        for ((idx, text) in rows.withIndex()) {
                            val t = text.trim()
                            if (t.isEmpty()) continue
                            val num = FormulaMathHelpers.parseStrictNumber(t)
                                ?: return FormulaCalculationResult.ValidationError(
                                    fieldId = inp.variableId,
                                    message = "Invalid number in ${inp.label} at item ${idx + 1}: \"$t\"."
                                )
                            parsedList.add(num)
                        }
                        if (parsedList.size < inp.minSize) {
                            return FormulaCalculationResult.ValidationError(
                                fieldId = inp.variableId,
                                message = "${inp.label} needs at least ${inp.minSize} valid number(s) (currently ${parsedList.size})."
                            )
                        }
                        numberLists[inp.variableId] = parsedList
                    }
                    is FormulaInputSchema.PairedList -> {
                        val rows = state.pairedInputs[inp.variableId].orEmpty()
                        val xs = mutableListOf<Double>()
                        val ys = mutableListOf<Double>()
                        for ((idx, row) in rows.withIndex()) {
                            val xt = row.xText.trim()
                            val yt = row.yText.trim()
                            if (xt.isEmpty() && yt.isEmpty()) continue
                            if (xt.isEmpty() || yt.isEmpty()) {
                                return FormulaCalculationResult.ValidationError(
                                    fieldId = inp.variableId,
                                    message = "Row ${idx + 1} in ${inp.label} is incomplete — enter both values or remove the row."
                                )
                            }
                            val xv = FormulaMathHelpers.parseStrictNumber(xt)
                                ?: return FormulaCalculationResult.ValidationError(
                                    fieldId = inp.variableId,
                                    message = "Invalid ${inp.xLabel} at row ${idx + 1}: \"$xt\"."
                                )
                            val yv = FormulaMathHelpers.parseStrictNumber(yt)
                                ?: return FormulaCalculationResult.ValidationError(
                                    fieldId = inp.variableId,
                                    message = "Invalid ${inp.yLabel} at row ${idx + 1}: \"$yt\"."
                                )
                            xs.add(xv)
                            ys.add(yv)
                        }
                        if (xs.size < inp.minSize) {
                            return FormulaCalculationResult.ValidationError(
                                fieldId = inp.variableId,
                                message = "${inp.label} needs at least ${inp.minSize} complete pair(s) (currently ${xs.size})."
                            )
                        }
                        pairedLists[inp.variableId] = xs to ys
                    }
                }
            }

            val request = FormulaSolveRequest(
                formulaId = spec.formulaId,
                modeId = mode.modeId,
                scalars = scalars,
                integers = integers,
                numberLists = numberLists,
                pairedLists = pairedLists,
                angleUnit = state.angleUnit,
                inputUnits = effectiveInputUnits,
                outputUnits = state.outputUnits
            )
            return FormulaSolverRegistry.solve(request)
        }

        private fun isIntegerType(type: VariableDataType): Boolean =
            type == VariableDataType.INTEGER ||
                type == VariableDataType.NON_NEGATIVE_INTEGER ||
                type == VariableDataType.POSITIVE_INTEGER
    }
}
