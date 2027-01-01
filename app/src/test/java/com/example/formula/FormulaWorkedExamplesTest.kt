package com.example.formula

import com.example.data.catalog.AngleUnit
import com.example.data.catalog.CalculationReadiness
import com.example.data.catalog.FormulaCatalog
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaSolverRegistry
import com.example.formula.SolverValue
import com.example.formula.examples.WorkedExampleCatalog
import com.example.viewmodel.FormulaLibraryViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class FormulaWorkedExamplesTest {

    @Test
    fun catalogAndRegistryAlignment_passesWithZeroErrors() {
        val errors = WorkedExampleCatalog.validateAgainstCatalogAndRegistry()
        assertTrue(
            "WorkedExampleCatalog validation errors:\n${errors.joinToString("\n")}",
            errors.isEmpty()
        )
    }

    @Test
    fun coverageCounts_matchAll103ExecutableAnd36ReferenceOnly() {
        assertEquals(103, FormulaSolverRegistry.executableFormulaIds.size)
        assertEquals(103, WorkedExampleCatalog.coveredExecutableFormulaIds.size)
        assertEquals(
            FormulaSolverRegistry.executableFormulaIds,
            WorkedExampleCatalog.coveredExecutableFormulaIds
        )

        val refOnlyIds = FormulaCatalog.allFormulas
            .filter { it.readiness == CalculationReadiness.REFERENCE_ONLY }
            .map { it.id }
            .toSet()
        assertEquals(36, refOnlyIds.size)

        val conceptIds = WorkedExampleCatalog.coveredConceptualFormulaIds
        val excludedIds = WorkedExampleCatalog.referenceExclusions.map { it.formulaId }.toSet()
        assertEquals(20, conceptIds.size)
        assertEquals(16, excludedIds.size)
        assertEquals(refOnlyIds, conceptIds + excludedIds)
        assertTrue((conceptIds intersect excludedIds).isEmpty())
    }

    @Test
    fun allMultiModeFormulas_haveExamplesCoveringEveryMode() {
        val multiModeFormulas = FormulaSolverRegistry.executableFormulaIds
            .mapNotNull { FormulaSolverRegistry.specFor(it) }
            .filter { it.modes.size > 1 }

        assertTrue("Expected multiple multi-mode formulas", multiModeFormulas.size >= 7)
        for (spec in multiModeFormulas) {
            val exampleModes = WorkedExampleCatalog.forFormula(spec.formulaId)
                .mapNotNull { it.modeId }
                .toSet()
            for (mode in spec.modes) {
                assertTrue(
                    "Multi-mode formula '${spec.formulaId}' missing example for mode '${mode.modeId}'. Covered: $exampleModes",
                    mode.modeId in exampleModes
                )
            }
        }
    }

    @Test
    fun everyExecutableWorkedExample_matchesSolverOutputWithinTolerance() {
        val executableExamples = WorkedExampleCatalog.allExamples.filter { !it.isConceptualOnly }
        assertTrue("Expected >= 110 executable examples", executableExamples.size >= 110)

        for (ex in executableExamples) {
            val req = WorkedExampleCatalog.toSolveRequest(ex)
            val result = FormulaSolverRegistry.solve(req)
            assertTrue(
                "Example '${ex.id}' (${ex.formulaId}/${ex.modeId}) failed solver execution: $result",
                result is FormulaCalculationResult.Success
            )
            val success = result as FormulaCalculationResult.Success
            val actualById = success.outputs.associateBy { it.variableId }

            for (expected in ex.expectedOutputs) {
                val actualItem = actualById[expected.variableId]
                assertNotNull(
                    "Example '${ex.id}': missing output '${expected.variableId}'. Actual: ${actualById.keys}",
                    actualItem
                )
                val expectedVal = expected.expectedValue ?: continue
                assertSolverValueMatches(
                    context = "${ex.id}.${expected.variableId}",
                    expected = expectedVal,
                    actual = actualItem!!.value,
                    absTol = expected.absTolerance,
                    relTol = expected.relTolerance
                )
                if (expected.unit != null) {
                    assertEquals(
                        "Unit mismatch for '${ex.id}.${expected.variableId}'",
                        expected.unit,
                        actualItem.unit
                    )
                }
            }
        }
    }

    @Test
    fun specialCases_realRepeatedComplexQuadratic_andZeroInterestEmi() {
        val quadExamples = WorkedExampleCatalog.forFormula("alg_quadratic")
        assertEquals(3, quadExamples.size)

        val emiExamples = WorkedExampleCatalog.forFormula("fin_emi")
        assertEquals(2, emiExamples.size)

        val geomExamples = WorkedExampleCatalog.forFormula("alg_geom_series")
        assertEquals(2, geomExamples.size)

        val sectorExamples = WorkedExampleCatalog.forFormula("geo_sector_area")
        assertEquals(setOf(AngleUnit.DEG, AngleUnit.RAD), sectorExamples.map { it.angleUnit }.toSet())
    }

    @Test
    fun viewModel_browsingExamplesDoesNotOverwriteUserInputs_explicitApplyLoadsState() {
        val vm = FormulaLibraryViewModel()
        vm.openFormulaById("geo_pythagorean")
        vm.onScalarInputChanged("leg_a", "99")
        vm.onScalarInputChanged("leg_b", "120")

        // Expanding and switching examples must NEVER overwrite user inputs
        vm.toggleExamplesExpanded()
        assertTrue(vm.uiState.value.isExamplesExpanded)
        val legBEx = WorkedExampleCatalog.findById("ex_geo_pythagorean_leg_b")!!
        vm.selectWorkedExample(legBEx.id)

        assertEquals("solve_hypotenuse", vm.uiState.value.calculatorState.activeModeId)
        assertEquals("99", vm.uiState.value.calculatorState.scalarInputs["leg_a"])
        assertEquals("120", vm.uiState.value.calculatorState.scalarInputs["leg_b"])
        assertNull(vm.uiState.value.lastLoadedExampleId)

        // Explicit "Try this example" populates mode, units, inputs, and evaluates
        vm.applyWorkedExampleToCalculator(legBEx)
        val calc = vm.uiState.value.calculatorState
        assertEquals("solve_leg_b", calc.activeModeId)
        assertEquals("10", calc.scalarInputs["hyp_c"])
        assertEquals("6", calc.scalarInputs["leg_a"])
        assertEquals("cm", calc.inputUnits["hyp_c"])
        assertEquals("cm", calc.outputUnits["leg_b"])
        assertEquals(legBEx.id, vm.uiState.value.lastLoadedExampleId)

        val res = calc.result as FormulaCalculationResult.Success
        val legBOut = res.outputs.first { it.variableId == "leg_b" }
        assertEquals(8.0, (legBOut.value as SolverValue.Scalar).value, 1e-6)
        assertEquals("cm", legBOut.unit)
    }

    @Test
    fun viewModel_ignoresApplyForConceptualOnlyExample() {
        val vm = FormulaLibraryViewModel()
        vm.openFormulaById("calc_power_deriv")
        val concept = WorkedExampleCatalog.forFormula("calc_power_deriv").first()
        assertTrue(concept.isConceptualOnly)

        vm.applyWorkedExampleToCalculator(concept)
        assertNull(vm.uiState.value.lastLoadedExampleId)
        assertNull(vm.uiState.value.calculatorState.spec)
    }

    @Test
    fun applyToCalculator_loadsStructuredListAndPairedInputs() {
        val linregEx = WorkedExampleCatalog.findById("ex_stat_linreg")!!
        val state = WorkedExampleCatalog.applyToCalculator(linregEx, evaluateImmediately = true)
        assertEquals(5, state.pairedInputs["xy_pairs"]?.size)
        assertEquals("6", state.scalarInputs["predict_x"])
        val res = state.result as FormulaCalculationResult.Success
        val yHat = res.outputs.first { it.variableId == "y_hat" }
        assertEquals(5.8, (yHat.value as SolverValue.Scalar).value, 1e-5)

        val sdEx = WorkedExampleCatalog.findById("ex_stat_std_dev")!!
        val sdState = WorkedExampleCatalog.applyToCalculator(sdEx, evaluateImmediately = true)
        assertEquals(listOf("10", "12", "14", "16", "18"), sdState.listInputs["data_x"])
        assertTrue(sdState.result is FormulaCalculationResult.Success)
    }

    private fun assertSolverValueMatches(
        context: String,
        expected: SolverValue,
        actual: SolverValue,
        absTol: Double,
        relTol: Double
    ) {
        when {
            expected is SolverValue.Scalar && actual is SolverValue.Scalar -> {
                val diff = abs(expected.value - actual.value)
                val allowed = maxOf(absTol, relTol * abs(expected.value))
                assertTrue(
                    "$context scalar mismatch: expected=${expected.value}, actual=${actual.value}, diff=$diff, allowed=$allowed",
                    diff <= allowed
                )
            }
            expected is SolverValue.ExactInteger && actual is SolverValue.ExactInteger -> {
                assertEquals("$context exact integer mismatch", expected.value, actual.value)
            }
            expected is SolverValue.Complex && actual is SolverValue.Complex -> {
                assertEquals("$context complex real mismatch", expected.real, actual.real, absTol)
                assertEquals("$context complex imag mismatch", expected.imaginary, actual.imaginary, absTol)
            }
            expected is SolverValue.Point2D && actual is SolverValue.Point2D -> {
                assertEquals("$context point x mismatch", expected.x, actual.x, absTol)
                assertEquals("$context point y mismatch", expected.y, actual.y, absTol)
            }
            expected is SolverValue.Point3D && actual is SolverValue.Point3D -> {
                assertEquals("$context point x mismatch", expected.x, actual.x, absTol)
                assertEquals("$context point y mismatch", expected.y, actual.y, absTol)
                assertEquals("$context point z mismatch", expected.z, actual.z, absTol)
            }
            expected is SolverValue.TextLabel && actual is SolverValue.TextLabel -> {
                assertEquals("$context label mismatch", expected.text, actual.text)
            }
            expected is SolverValue.RootSet && actual is SolverValue.RootSet -> {
                assertEquals("$context RootSet count mismatch", expected.roots.size, actual.roots.size)
                for (i in expected.roots.indices) {
                    assertSolverValueMatches("$context.root[$i]", expected.roots[i], actual.roots[i], absTol, relTol)
                }
            }
            else -> throw AssertionError("$context type mismatch: expected=$expected, actual=$actual")
        }
    }
}
