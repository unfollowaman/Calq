package com.example.formula.examples

import com.example.data.catalog.CalculationReadiness
import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.VariableDataType
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaSolveRequest
import com.example.formula.FormulaSolverRegistry
import com.example.formula.FormulaUnitSupport
import com.example.viewmodel.FormulaCalculatorState
import com.example.viewmodel.PairedInputRow

/**
 * Single offline source of truth for Phase 3 Worked Examples across CALQ's Formula Library.
 * Strictly keyed by stable `(formulaId, modeId)`. Never parses display expressions and
 * never bypasses `FormulaSolverRegistry`.
 */
object WorkedExampleCatalog {

    val allExamples: List<FormulaWorkedExample> =
        CoreMathWorkedExamples.examples +
            GeometryAndTrigWorkedExamples.examples +
            AdvancedAndAppliedWorkedExamples.examples

    private val byId: Map<String, FormulaWorkedExample>
    private val byFormulaId: Map<String, List<FormulaWorkedExample>>

    /**
     * Explicit documented rationale for the 16 Tier 4 REFERENCE_ONLY formulas that do not
     * currently ship with a conceptual worked example (the other 20 T4 formulas include
     * conceptual-only illustrations marked `isConceptualOnly = true`).
     */
    val referenceExclusions: List<ReferenceExampleExclusion> = listOf(
        ReferenceExampleExclusion("alg_sum_diff_cubes", "Pure symbolic factoring pattern; requires algebraic expression manipulation."),
        ReferenceExampleExclusion("alg_binomial_theorem", "General n-term symbolic expansion; covered concretely by Binomial Square and Cube."),
        ReferenceExampleExclusion("alg_exponent_power", "Symbolic exponent identity directly parallel to Product & Quotient exponent law."),
        ReferenceExampleExclusion("log_quotient_rule", "Symbolic logarithm identity directly symmetric to the illustrated Logarithm Product Rule."),
        ReferenceExampleExclusion("log_natural_identities", "Symbolic inverse-function identity (ln(eˣ) = x, e^(ln x) = x)."),
        ReferenceExampleExclusion("trig_tangent_secant_id", "Symbolic identity derived immediately by dividing Pythagorean Identity by cos²(θ)."),
        ReferenceExampleExclusion("trig_cot_cosec_id", "Symbolic identity derived immediately by dividing Pythagorean Identity by sin²(θ)."),
        ReferenceExampleExclusion("trig_cos_sum", "Angle-addition identity structurally parallel to the illustrated Sine Angle Addition."),
        ReferenceExampleExclusion("trig_double_cos", "Symbolic identity derived from Cosine Angle Addition with α = β = θ."),
        ReferenceExampleExclusion("coord_ellipse_eq", "Implicit conic equation better explored visually than via scalar step-by-step arithmetic."),
        ReferenceExampleExclusion("calc_quotient_rule", "Symbolic differentiation rule parallel to the illustrated Product Rule."),
        ReferenceExampleExclusion("calc_exp_log_deriv", "Standard elementary derivative reference pair requiring symbolic notation."),
        ReferenceExampleExclusion("calc_trig_deriv", "Standard cyclic trigonometric derivative reference pair."),
        ReferenceExampleExclusion("calc_reciprocal_int", "Special-case antiderivative complement to the illustrated Power Rule Integral."),
        ReferenceExampleExclusion("calc_by_parts", "Multi-choice symbolic integration technique depending on u/dv selection."),
        ReferenceExampleExclusion("calc_taylor", "Infinite power-series expansion requiring higher-order symbolic derivatives.")
    )

    init {
        val idMap = LinkedHashMap<String, FormulaWorkedExample>(allExamples.size)
        val grouped = LinkedHashMap<String, MutableList<FormulaWorkedExample>>()
        for (ex in allExamples) {
            require(!idMap.containsKey(ex.id)) { "Duplicate worked example ID: '${ex.id}'." }
            idMap[ex.id] = ex
            grouped.getOrPut(ex.formulaId) { mutableListOf() }.add(ex)
        }
        byId = idMap
        byFormulaId = grouped.mapValues { it.value.toList() }
    }

    val coveredFormulaIds: Set<String> get() = byFormulaId.keys

    val coveredExecutableFormulaIds: Set<String>
        get() = byFormulaId.keys.filter { FormulaSolverRegistry.isExecutable(it) }.toSet()

    val coveredConceptualFormulaIds: Set<String>
        get() = byFormulaId.keys.filter { !FormulaSolverRegistry.isExecutable(it) }.toSet()

    fun forFormula(formulaId: String): List<FormulaWorkedExample> =
        byFormulaId[formulaId].orEmpty()

    fun findById(exampleId: String): FormulaWorkedExample? = byId[exampleId]

    /**
     * Converts an executable [FormulaWorkedExample] into a typed [FormulaSolveRequest]
     * for consistency verification against `FormulaSolverRegistry`.
     */
    fun toSolveRequest(example: FormulaWorkedExample): FormulaSolveRequest {
        require(!example.isConceptualOnly) {
            "Conceptual example '${example.id}' cannot be executed against FormulaSolverRegistry."
        }
        val modeId = requireNotNull(example.modeId) {
            "Executable example '${example.id}' must specify a non-null modeId."
        }
        val spec = requireNotNull(FormulaSolverRegistry.specFor(example.formulaId)) {
            "Formula '${example.formulaId}' has no registered solver spec."
        }
        val mode = requireNotNull(spec.modes.firstOrNull { it.modeId == modeId }) {
            "Mode '$modeId' not found for formula '${example.formulaId}'."
        }

        val scalars = linkedMapOf<String, Double>()
        val integers = linkedMapOf<String, Long>()
        val numberLists = linkedMapOf<String, List<Double>>()
        val pairedLists = linkedMapOf<String, Pair<List<Double>, List<Double>>>()

        for (inp in mode.inputs) {
            when (inp) {
                is FormulaInputSchema.Scalar -> {
                    val raw = example.scalarInputs[inp.variableId]
                    if (raw != null) {
                        if (isIntegerType(inp.type)) {
                            val parsed = requireNotNull(FormulaMathHelpers.parseStrictInteger(raw)) {
                                "Invalid integer '$raw' for ${inp.variableId} in '${example.id}'."
                            }
                            integers[inp.variableId] = parsed
                            scalars[inp.variableId] = parsed.toDouble()
                        } else {
                            val parsed = requireNotNull(FormulaMathHelpers.parseStrictNumber(raw)) {
                                "Invalid number '$raw' for ${inp.variableId} in '${example.id}'."
                            }
                            scalars[inp.variableId] = parsed
                        }
                    } else if (inp.required && inp.defaultConstant == null) {
                        error("Missing required scalar input '${inp.variableId}' in '${example.id}'.")
                    }
                }
                is FormulaInputSchema.CoordinatePoint -> {
                    for (comp in inp.components) {
                        val raw = requireNotNull(example.scalarInputs[comp.variableId]) {
                            "Missing coordinate input '${comp.variableId}' in '${example.id}'."
                        }
                        scalars[comp.variableId] = requireNotNull(FormulaMathHelpers.parseStrictNumber(raw)) {
                            "Invalid coordinate '$raw' for ${comp.variableId} in '${example.id}'."
                        }
                    }
                }
                is FormulaInputSchema.NumberList -> {
                    val rows = requireNotNull(example.listInputs[inp.variableId]) {
                        "Missing list input '${inp.variableId}' in '${example.id}'."
                    }
                    numberLists[inp.variableId] = rows.map {
                        requireNotNull(FormulaMathHelpers.parseStrictNumber(it)) {
                            "Invalid list number '$it' in '${example.id}'."
                        }
                    }
                }
                is FormulaInputSchema.PairedList -> {
                    val rows = requireNotNull(example.pairedInputs[inp.variableId]) {
                        "Missing paired input '${inp.variableId}' in '${example.id}'."
                    }
                    val xs = rows.map {
                        requireNotNull(FormulaMathHelpers.parseStrictNumber(it.first)) {
                            "Invalid paired x '${it.first}' in '${example.id}'."
                        }
                    }
                    val ys = rows.map {
                        requireNotNull(FormulaMathHelpers.parseStrictNumber(it.second)) {
                            "Invalid paired y '${it.second}' in '${example.id}'."
                        }
                    }
                    pairedLists[inp.variableId] = xs to ys
                }
            }
        }

        return FormulaSolveRequest(
            formulaId = example.formulaId,
            modeId = modeId,
            scalars = scalars,
            integers = integers,
            numberLists = numberLists,
            pairedLists = pairedLists,
            angleUnit = example.angleUnit,
            inputUnits = example.inputUnits,
            outputUnits = example.outputUnits
        )
    }

    /**
     * Explicitly populates a fresh [FormulaCalculatorState] from an executable example's
     * inputs, mode, angle unit, and input/output unit selections.
     * Clears any stale previous result until the user taps Calculate (or evaluates).
     */
    fun applyToCalculator(
        example: FormulaWorkedExample,
        evaluateImmediately: Boolean = false
    ): FormulaCalculatorState {
        require(!example.isConceptualOnly && example.modeId != null) {
            "Cannot load conceptual-only example '${example.id}' into calculator."
        }
        val base = FormulaCalculatorState.forFormula(example.formulaId)
        val switched = FormulaCalculatorState.switchMode(base, example.modeId)

        var nextRowId = switched.nextRowId
        val nextPairs = switched.pairedInputs.toMutableMap()
        for ((pairId, rows) in example.pairedInputs) {
            nextPairs[pairId] = rows.map { (x, y) ->
                PairedInputRow(id = nextRowId++, xText = x, yText = y)
            }
        }

        val populated = switched.copy(
            angleUnit = example.angleUnit,
            scalarInputs = switched.scalarInputs + example.scalarInputs,
            listInputs = switched.listInputs + example.listInputs,
            pairedInputs = nextPairs,
            inputUnits = switched.inputUnits + example.inputUnits,
            outputUnits = switched.outputUnits + example.outputUnits,
            nextRowId = nextRowId,
            result = null
        )

        return if (evaluateImmediately) {
            populated.copy(result = FormulaCalculatorState.evaluate(populated))
        } else {
            populated
        }
    }

    /**
     * Full structural validator executed by unit tests to guarantee alignment between
     * `WorkedExampleCatalog`, `FormulaCatalog`, and `FormulaSolverRegistry`.
     */
    fun validateAgainstCatalogAndRegistry(): List<String> {
        val errors = mutableListOf<String>()
        val catalogById = FormulaCatalog.allFormulas.associateBy { it.id }

        // 1. Check every executable formula has >= 1 worked example
        for (fid in FormulaSolverRegistry.executableFormulaIds) {
            val exList = byFormulaId[fid].orEmpty()
            if (exList.none { !it.isConceptualOnly }) {
                errors.add("Executable formula '$fid' has no executable worked example.")
            }
        }

        // 2. Check every example entry structurally
        for (ex in allExamples) {
            val entry = catalogById[ex.formulaId]
            if (entry == null) {
                errors.add("Example '${ex.id}' references unknown formulaId '${ex.formulaId}'.")
                continue
            }
            if (ex.title.isBlank() || ex.problemStatement.isBlank() || ex.finalAnswerSummary.isBlank()) {
                errors.add("Example '${ex.id}' has blank required text field(s).")
            }
            if (ex.steps.isEmpty()) {
                errors.add("Example '${ex.id}' has no derivation steps.")
            } else {
                val numbers = ex.steps.map { it.stepNumber }
                if (numbers != (1..ex.steps.size).toList()) {
                    errors.add("Example '${ex.id}' steps are not sequentially numbered 1..${ex.steps.size}: $numbers")
                }
            }
            if (ex.expectedOutputs.isEmpty()) {
                errors.add("Example '${ex.id}' has no expected outputs.")
            }

            if (entry.readiness == CalculationReadiness.REFERENCE_ONLY) {
                if (!ex.isConceptualOnly) {
                    errors.add("REFERENCE_ONLY formula '${ex.formulaId}' example '${ex.id}' must set isConceptualOnly = true.")
                }
                if (ex.modeId != null) {
                    errors.add("Conceptual example '${ex.id}' must have modeId = null.")
                }
            } else {
                if (ex.isConceptualOnly) {
                    errors.add("Executable formula '${ex.formulaId}' example '${ex.id}' must not be marked conceptual-only.")
                }
                val spec = FormulaSolverRegistry.specFor(ex.formulaId)
                val mode = spec?.modes?.firstOrNull { it.modeId == ex.modeId }
                if (mode == null) {
                    errors.add("Example '${ex.id}' references invalid mode '${ex.modeId}' for '${ex.formulaId}'.")
                } else {
                    // Verify input & output unit IDs exist in FormulaUnitSupport when specified
                    for (inp in mode.inputs) {
                        if (inp is FormulaInputSchema.Scalar) {
                            val unitId = ex.inputUnits[inp.variableId]
                            if (unitId != null && inp.dimension != com.example.data.catalog.UnitDimension.NONE) {
                                val validIds = FormulaUnitSupport.unitsFor(inp.dimension).map { it.id }.toSet()
                                if (unitId !in validIds) {
                                    errors.add("Example '${ex.id}' uses invalid input unit '$unitId' for '${inp.variableId}' (${inp.dimension}).")
                                }
                            }
                        }
                    }
                    // Verify expected output IDs match solver mode outputs
                    val validOutIds = mode.outputVariableIds.toSet()
                    for (eo in ex.expectedOutputs) {
                        if (eo.variableId !in validOutIds) {
                            errors.add("Example '${ex.id}' expected output '${eo.variableId}' not in mode outputs $validOutIds.")
                        }
                    }
                }
            }
        }

        // 3. Check every T4 formula is either conceptually covered OR explicitly excluded
        val excludedIds = referenceExclusions.map { it.formulaId }.toSet()
        if (excludedIds.size != referenceExclusions.size) {
            errors.add("Duplicate entries found in referenceExclusions.")
        }
        for (entry in FormulaCatalog.allFormulas) {
            if (entry.readiness == CalculationReadiness.REFERENCE_ONLY) {
                val hasConcept = byFormulaId[entry.id].orEmpty().any { it.isConceptualOnly }
                val hasExclusion = entry.id in excludedIds
                if (hasConcept && hasExclusion) {
                    errors.add("REFERENCE_ONLY formula '${entry.id}' is both covered and excluded.")
                } else if (!hasConcept && !hasExclusion) {
                    errors.add("REFERENCE_ONLY formula '${entry.id}' is neither conceptually covered nor listed in referenceExclusions.")
                }
            }
        }
        for (excl in referenceExclusions) {
            val entry = catalogById[excl.formulaId]
            if (entry == null || entry.readiness != CalculationReadiness.REFERENCE_ONLY) {
                errors.add("Exclusion '${excl.formulaId}' does not reference a valid REFERENCE_ONLY formula.")
            }
            if (excl.reason.isBlank()) {
                errors.add("Exclusion '${excl.formulaId}' has a blank reason.")
            }
        }

        return errors
    }

    private fun isIntegerType(type: VariableDataType): Boolean =
        type == VariableDataType.INTEGER ||
            type == VariableDataType.NON_NEGATIVE_INTEGER ||
            type == VariableDataType.POSITIVE_INTEGER
}
