package com.example.formula

import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaCategory
import com.example.data.catalog.FormulaEntry
import com.example.data.catalog.VariableDefinition
import com.example.formula.FormulaCalculationResult
import com.example.formula.OutputItem
import com.example.formula.SolverValue
import com.example.formula.share.FormulaCardVariant
import com.example.formula.share.FormulaShareDataBuilder
import com.example.viewmodel.FormulaCalculatorState
import com.example.viewmodel.PairedInputRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger

class FormulaShareTest {

    @Test
    fun referenceOnlyFormulaAlwaysProducesReferenceCard() {
        val refFormula = FormulaCatalog.allFormulas.firstOrNull { !com.example.formula.FormulaSolverRegistry.isExecutable(it.id) }
        assertNotNull("Expected at least one reference-only formula", refFormula)
        val data = FormulaShareDataBuilder.build(refFormula!!, FormulaCalculatorState.forFormula(refFormula.id))
        assertEquals(FormulaCardVariant.REFERENCE, data.variant)
        assertFalse(data.isInteractive)
        assertEquals(refFormula.name, data.title)
        assertEquals(refFormula.expression, data.displayExpression)
        assertTrue(data.outputs.isEmpty())
        assertTrue(data.inputs.isEmpty())
        assertTrue(data.suggestedFileName.endsWith("_reference.png"))
    }

    @Test
    fun missingOrInvalidOrErrorResultNeverProducesCalculatedCard() {
        val pyth = FormulaCatalog.allFormulas.first { it.id == "geo_pythagorean" }
        val base = FormulaCalculatorState.forFormula(pyth.id)

        // Null state
        assertEquals(FormulaCardVariant.REFERENCE, FormulaShareDataBuilder.build(pyth, null).variant)
        // Fresh empty state
        assertEquals(FormulaCardVariant.REFERENCE, FormulaShareDataBuilder.build(pyth, base).variant)
        // ValidationError
        val valErr = base.copy(result = FormulaCalculationResult.ValidationError("leg_a", "Missing"))
        assertEquals(FormulaCardVariant.REFERENCE, FormulaShareDataBuilder.build(pyth, valErr).variant)
        // DomainError
        val domErr = base.copy(result = FormulaCalculationResult.DomainError("Invalid triangle"))
        assertEquals(FormulaCardVariant.REFERENCE, FormulaShareDataBuilder.build(pyth, domErr).variant)
        // OverflowError
        val ovfErr = base.copy(result = FormulaCalculationResult.OverflowError("Too large"))
        assertEquals(FormulaCardVariant.REFERENCE, FormulaShareDataBuilder.build(pyth, ovfErr).variant)
        // Mismatched formulaId even with Success result
        val stale = base.copy(
            formulaId = "geo_triangle_area",
            result = FormulaCalculationResult.Success(
                listOf(OutputItem("area_a", "Area", "A", SolverValue.Scalar(12.0), "m²"))
            )
        )
        assertEquals(FormulaCardVariant.REFERENCE, FormulaShareDataBuilder.build(pyth, stale).variant)
    }

    @Test
    fun pythagoreanMultiModeSubstitutionsAndUnitsMatchActiveMode() {
        val pyth = FormulaCatalog.allFormulas.first { it.id == "geo_pythagorean" }

        // Mode 1: Find hypotenuse (3, 4 -> 5) in cm
        val hypState0 = FormulaCalculatorState.forFormula(pyth.id).let {
            it.copy(
                scalarInputs = it.scalarInputs + mapOf("leg_a" to "3", "leg_b" to "4"),
                inputUnits = it.inputUnits + mapOf("leg_a" to "cm", "leg_b" to "cm"),
                outputUnits = mapOf("hyp_c" to "cm")
            )
        }
        val hypResult = FormulaCalculatorState.evaluate(hypState0)
        assertTrue(hypResult is FormulaCalculationResult.Success)
        val hypData = FormulaShareDataBuilder.build(pyth, hypState0.copy(result = hypResult))
        assertEquals(FormulaCardVariant.CALCULATED, hypData.variant)
        assertEquals("Find Hypotenuse (c)", hypData.modeLabel)
        assertEquals("cm", hypData.inputs.first { it.symbol == "a" }.unit)
        assertEquals("5", hypData.outputs.first().valueText)
        assertEquals("cm", hypData.outputs.first().unit)
        assertTrue(hypData.steps.any { it.expression.contains("3 cm") && it.expression.contains("4 cm") && it.expression.contains("+") })

        // Mode 2: Find leg a (c = 13, b = 5 -> 12) in m
        val legState0 = FormulaCalculatorState.switchMode(hypState0, "solve_leg_a").let {
            it.copy(
                scalarInputs = it.scalarInputs + mapOf("hyp_c" to "13", "leg_b" to "5"),
                inputUnits = it.inputUnits + mapOf("hyp_c" to "m", "leg_b" to "m"),
                outputUnits = mapOf("leg_a" to "m")
            )
        }
        val legResult = FormulaCalculatorState.evaluate(legState0)
        assertTrue(legResult is FormulaCalculationResult.Success)
        val legData = FormulaShareDataBuilder.build(pyth, legState0.copy(result = legResult))
        assertEquals(FormulaCardVariant.CALCULATED, legData.variant)
        assertEquals("Find Leg (a)", legData.modeLabel)
        assertEquals("12", legData.outputs.first().valueText)
        assertTrue(legData.steps.any { it.expression.contains("13 m") && it.expression.contains("5 m") && it.expression.contains("−") })
    }

    @Test
    fun quadraticComplexRootsAndDiscriminantAreFormattedProperly() {
        val quad = FormulaCatalog.allFormulas.first { it.id == "alg_quadratic" }
        val state0 = FormulaCalculatorState.forFormula(quad.id).let {
            it.copy(scalarInputs = mapOf("coeff_a" to "1", "coeff_b" to "2", "coeff_c" to "5"))
        }
        val res = FormulaCalculatorState.evaluate(state0)
        assertTrue(res is FormulaCalculationResult.Success)
        val data = FormulaShareDataBuilder.build(quad, state0.copy(result = res))
        assertEquals(FormulaCardVariant.CALCULATED, data.variant)
        assertNull(data.modeLabel) // single-mode formula omits redundant mode label
        val rootOut = data.outputs.first { it.symbol == "x" }
        assertNotNull(rootOut.classification)
        assertTrue("Expected complex roots, got ${rootOut.valueText}", rootOut.valueText.contains("i"))
        assertTrue(data.steps.any { it.label == "Equation" })
        assertTrue(data.steps.any { it.label == "Discriminant" && it.expression.contains("-16") })
    }

    @Test
    fun allSolverValueTypesFormatAccurately() {
        assertEquals("42.5", FormulaShareDataBuilder.formatSolverValue(SolverValue.Scalar(42.5)))
        assertEquals("123456789", FormulaShareDataBuilder.formatSolverValue(SolverValue.ExactInteger(BigInteger("123456789"))))
        val hugeInt = BigInteger.TEN.pow(30)
        val hugeFmt = FormulaShareDataBuilder.formatSolverValue(SolverValue.ExactInteger(hugeInt, 1e30))
        assertTrue("Expected digit count for huge integer: $hugeFmt", hugeFmt.contains("31 digits"))
        assertEquals("3 + 4i", FormulaShareDataBuilder.formatSolverValue(SolverValue.Complex(3.0, 4.0)))
        assertEquals("(2, -5)", FormulaShareDataBuilder.formatSolverValue(SolverValue.Point2D(2.0, -5.0)))
        assertEquals("(1, 2, 3)", FormulaShareDataBuilder.formatSolverValue(SolverValue.Point3D(1.0, 2.0, 3.0)))
        val multi = FormulaShareDataBuilder.formatSolverValue(SolverValue.MultiScalar(linkedMapOf("x" to 1.0, "y" to 2.0)))
        assertTrue(multi.contains("x = 1") && multi.contains("y = 2"))
        val roots = FormulaShareDataBuilder.formatSolverValue(
            SolverValue.RootSet("Two real roots", listOf(SolverValue.Scalar(-1.0), SolverValue.Scalar(3.0)))
        )
        assertTrue(roots.contains("Two real roots") && roots.contains("-1") && roots.contains("3"))
        assertEquals("Convergent", FormulaShareDataBuilder.formatSolverValue(SolverValue.TextLabel("Convergent")))
    }

    @Test
    fun structuredListAndPairedListInputsAreCapturedCleanly() {
        val stats = FormulaCatalog.allFormulas.firstOrNull { f ->
            com.example.formula.FormulaSolverRegistry.specFor(f.id)?.modes?.any { m ->
                m.inputs.any { i -> i is com.example.data.catalog.FormulaInputSchema.NumberList }
            } == true
        }
        assertNotNull(stats)
        val base = FormulaCalculatorState.forFormula(stats!!.id)
        val listInput = base.activeMode!!.inputs.filterIsInstance<com.example.data.catalog.FormulaInputSchema.NumberList>().first()
        val filled = base.copy(listInputs = mapOf(listInput.variableId to listOf("10", "20", "30", "40")))
        val res = FormulaCalculatorState.evaluate(filled)
        assertTrue(res is FormulaCalculationResult.Success)
        val data = FormulaShareDataBuilder.build(stats, filled.copy(result = res))
        assertEquals(FormulaCardVariant.CALCULATED, data.variant)
        assertTrue(data.inputs.first().valueText.contains("10, 20, 30, 40"))

        val pairedFormula = FormulaCatalog.allFormulas.firstOrNull { f ->
            com.example.formula.FormulaSolverRegistry.specFor(f.id)?.modes?.any { m ->
                m.inputs.any { it is com.example.data.catalog.FormulaInputSchema.PairedList }
            } == true
        }
        assertNotNull(pairedFormula)
        val pBase = FormulaCalculatorState.forFormula(pairedFormula!!.id)
        val pInput = pBase.activeMode!!.inputs.filterIsInstance<com.example.data.catalog.FormulaInputSchema.PairedList>().first()
        val pFilled = pBase.copy(
            pairedInputs = mapOf(
                pInput.variableId to listOf(
                    PairedInputRow(1, "1", "2"),
                    PairedInputRow(2, "2", "4"),
                    PairedInputRow(3, "3", "6")
                )
            )
        )
        val pRes = FormulaCalculatorState.evaluate(pFilled)
        if (pRes is FormulaCalculationResult.Success) {
            val pData = FormulaShareDataBuilder.build(pairedFormula, pFilled.copy(result = pRes))
            assertEquals(FormulaCardVariant.CALCULATED, pData.variant)
            assertTrue(pData.inputs.first().valueText.contains("(1, 2)"))
        }
    }

    @Test
    fun extremeSyntheticFormulaHandlesLongTitleManyVariablesAndMissingOptionals() {
        val manyVars = (1..20).map { VariableDefinition("x$it", "Variable description number $it for stress testing layout") }
        val longEntry = FormulaEntry(
            id = "test_extreme",
            name = "Very Long Mathematical Theorem Name Designed To Wrap Across Multiple Lines Without Clipping",
            expression = "f(x₁, x₂, …, x₂₀) = ∑ᵢ₌₁²⁰ (αᵢ · xᵢ² + βᵢ · √(xᵢ² + 1)) / (1 + e^(−γᵢ · xᵢ))",
            category = FormulaCategory.CALCULUS,
            variables = manyVars,
            explanation = "A stress-test entry verifying adaptive truncation and clean layout handling with no optional fields.",
            units = null,
            conditions = emptyList(),
            specialCases = emptyList()
        )
        val data = FormulaShareDataBuilder.build(longEntry, null)
        assertEquals(FormulaCardVariant.REFERENCE, data.variant)
        assertEquals(15, data.variables.size) // 14 + "+6" summary row
        assertNull(data.unitsSummary)
        assertTrue(data.variables.last().symbol == "+6")
    }
}
