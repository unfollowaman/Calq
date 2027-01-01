package com.example.formula

import com.example.data.catalog.CalculationReadiness
import com.example.data.catalog.FormulaCalculationSpec
import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaInputSchema
import com.example.formula.solvers.AdvancedAndAppliedSolvers
import com.example.formula.solvers.CoreMathSolvers
import com.example.formula.solvers.GeometryAndTrigSolvers

/**
 * Explicit typed solver registry keyed strictly by `(formulaId, modeId)`.
 * Never parses display strings, never uses reflection, and rejects duplicate registrations.
 */
object FormulaSolverRegistry {

    private val allRegistrations: List<FormulaRegistration> =
        CoreMathSolvers.registrations +
            GeometryAndTrigSolvers.registrations +
            AdvancedAndAppliedSolvers.registrations

    private val specsByFormulaId: Map<String, FormulaCalculationSpec>
    private val solversByKey: Map<Pair<String, String>, FormulaSolver>

    init {
        val specMap = LinkedHashMap<String, FormulaCalculationSpec>(allRegistrations.size)
        val solverMap = LinkedHashMap<Pair<String, String>, FormulaSolver>()

        for (reg in allRegistrations) {
            val fid = reg.spec.formulaId
            require(!specMap.containsKey(fid)) { "Duplicate formula registration for '$fid'." }
            require(reg.modeSolvers.isNotEmpty()) { "Formula '$fid' has no registered modes." }
            specMap[fid] = reg.spec

            for (ms in reg.modeSolvers) {
                val key = fid to ms.mode.modeId
                require(!solverMap.containsKey(key)) { "Duplicate solver registration for '$fid' / '${ms.mode.modeId}'." }
                solverMap[key] = ms.solver
            }
        }

        specsByFormulaId = specMap
        solversByKey = solverMap
    }

    val executableFormulaIds: Set<String> get() = specsByFormulaId.keys

    val totalRegisteredModes: Int get() = solversByKey.size

    fun specFor(formulaId: String): FormulaCalculationSpec? = specsByFormulaId[formulaId]

    fun isExecutable(formulaId: String): Boolean = specsByFormulaId.containsKey(formulaId)

    fun readinessFor(formulaId: String): CalculationReadiness =
        specsByFormulaId[formulaId]?.readiness ?: CalculationReadiness.REFERENCE_ONLY

    fun findSolver(formulaId: String, modeId: String): FormulaSolver? = solversByKey[formulaId to modeId]

    /**
     * Executes a typed calculation strictly by `(request.formulaId, request.modeId)`.
     * Never falls back silently to an unrelated solver.
     */
    fun solve(request: FormulaSolveRequest): FormulaCalculationResult {
        val spec = specsByFormulaId[request.formulaId]
            ?: return FormulaCalculationResult.UnsupportedError(
                if (FormulaCatalog.findById(request.formulaId) != null) {
                    "This formula is reference-only and does not have a numeric calculator."
                } else {
                    "Unknown formula ID: '${request.formulaId}'."
                }
            )
        val solver = solversByKey[request.formulaId to request.modeId]
            ?: return FormulaCalculationResult.UnsupportedError(
                "Unknown calculation mode '${request.modeId}' for formula '${request.formulaId}'."
            )
        if (spec.modes.none { it.modeId == request.modeId }) {
            return FormulaCalculationResult.ImplementationError(
                "Mode '${request.modeId}' is registered without a matching spec mode."
            )
        }
        return try {
            solver.solve(request)
        } catch (e: ArithmeticException) {
            FormulaCalculationResult.OverflowError(e.message ?: "Result exceeds numeric range.")
        } catch (e: Exception) {
            FormulaCalculationResult.ImplementationError(e.message ?: "Unexpected solver error.")
        }
    }

    /**
     * Structural self-verification used by unit tests to ensure 100% alignment between
     * FormulaCatalog and FormulaSolverRegistry.
     */
    fun validateAgainstCatalog(): List<String> {
        val errors = mutableListOf<String>()
        val catalogById = FormulaCatalog.allFormulas.associateBy { it.id }

        // Check every registered formula exists in catalogue & every referenced var exists
        for ((fid, spec) in specsByFormulaId) {
            val entry = catalogById[fid]
            if (entry == null) {
                errors.add("Registered solver references unknown formula ID: $fid")
                continue
            }
            if (entry.readiness != spec.readiness) {
                errors.add("Readiness mismatch for $fid: catalog=${entry.readiness}, spec=${spec.readiness}")
            }
            val varIds = entry.variables.map { it.id }.toSet()
            val constIds = entry.constants.map { it.id }.toSet()
            val validIds = varIds + constIds

            for (mode in spec.modes) {
                if (solversByKey[fid to mode.modeId] == null) {
                    errors.add("Missing solver implementation for $fid / ${mode.modeId}")
                }
                for (outId in mode.outputVariableIds) {
                    if (outId !in varIds) {
                        errors.add("Output variable '$outId' missing in catalog for $fid / ${mode.modeId}")
                    }
                }
                for (inp in mode.inputs) {
                    when (inp) {
                        is FormulaInputSchema.Scalar -> {
                            if (inp.variableId !in validIds) {
                                errors.add("Scalar input '${inp.variableId}' missing in catalog for $fid / ${mode.modeId}")
                            }
                        }
                        is FormulaInputSchema.NumberList -> {
                            if (inp.variableId !in varIds) {
                                errors.add("NumberList input '${inp.variableId}' missing in catalog for $fid / ${mode.modeId}")
                            }
                        }
                        is FormulaInputSchema.PairedList -> {
                            if (inp.xVariableId !in varIds || inp.yVariableId !in varIds) {
                                errors.add("PairedList input '${inp.xVariableId}/${inp.yVariableId}' missing in catalog for $fid / ${mode.modeId}")
                            }
                        }
                        is FormulaInputSchema.CoordinatePoint -> {
                            for (comp in inp.components) {
                                if (comp.variableId !in varIds) {
                                    errors.add("Point component '${comp.variableId}' missing in catalog for $fid / ${mode.modeId}")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Check every non-REFERENCE_ONLY catalog formula has a solver
        for (entry in FormulaCatalog.allFormulas) {
            if (entry.readiness != CalculationReadiness.REFERENCE_ONLY && !specsByFormulaId.containsKey(entry.id)) {
                errors.add("Executable formula '${entry.id}' (${entry.readiness}) has no solver registered.")
            }
            if (entry.readiness == CalculationReadiness.REFERENCE_ONLY && specsByFormulaId.containsKey(entry.id)) {
                errors.add("REFERENCE_ONLY formula '${entry.id}' unexpectedly has a solver registered.")
            }
        }

        return errors
    }
}
