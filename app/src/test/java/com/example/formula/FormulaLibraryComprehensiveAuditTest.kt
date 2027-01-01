package com.example.formula

import com.example.data.catalog.AngleUnit
import com.example.data.catalog.CalculationReadiness
import com.example.data.local.FormulaBookmarkCompat
import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaCategory
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.UnitDimension
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaSolveRequest
import com.example.formula.FormulaSolverRegistry
import com.example.formula.FormulaUnitSupport
import com.example.formula.SolverValue
import com.example.formula.examples.WorkedExampleCatalog
import com.example.formula.search.FormulaSearchEngine
import com.example.formula.share.FormulaCardVariant
import com.example.formula.share.FormulaShareDataBuilder
import com.example.viewmodel.FormulaCalculatorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Independent comprehensive audit verification suite covering:
 * - All 139 catalogue entries & 13 categories
 * - All 103 executable solvers & every mode against independently derived math
 * - Domain rejections, overflow/underflow safety & unit conversions
 * - All worked examples (consistency, structural validity, isolation)
 * - Search engine normalization, titles with parentheses, typos, ranking & latency
 * - Share card builder accuracy across all 139 formulas & all 8 SolverValue types
 */
class FormulaLibraryComprehensiveAuditTest {

    private fun assertApprox(label: String, expected: Double, actual: Double, relTol: Double = 1e-6, absTol: Double = 1e-9) {
        val diff = abs(expected - actual)
        val bound = maxOf(absTol, abs(expected) * relTol)
        assertTrue(
            "$label: expected $expected, got $actual (diff=$diff > bound=$bound)",
            diff <= bound
        )
    }

    private fun solveOk(
        formulaId: String,
        modeId: String = "default",
        scalars: Map<String, Double> = emptyMap(),
        integers: Map<String, Long> = emptyMap(),
        lists: Map<String, List<Double>> = emptyMap(),
        paired: Map<String, Pair<List<Double>, List<Double>>> = emptyMap(),
        angleUnit: AngleUnit = AngleUnit.DEG,
        inputUnits: Map<String, String> = emptyMap(),
        outputUnits: Map<String, String> = emptyMap()
    ): FormulaCalculationResult.Success {
        val res = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = formulaId,
                modeId = modeId,
                scalars = scalars,
                integers = integers,
                numberLists = lists,
                pairedLists = paired,
                angleUnit = angleUnit,
                inputUnits = inputUnits,
                outputUnits = outputUnits
            )
        )
        assertTrue("$formulaId [$modeId] expected Success, got $res", res is FormulaCalculationResult.Success)
        return res as FormulaCalculationResult.Success
    }

    private fun scalarOut(res: FormulaCalculationResult.Success, id: String): Double {
        val item = res.outputs.firstOrNull { it.variableId == id }
        assertNotNull("Missing output '$id' in ${res.outputs.map { it.variableId }}", item)
        val v = item!!.value
        assertTrue("Expected Scalar for '$id', got $v", v is SolverValue.Scalar)
        return (v as SolverValue.Scalar).value
    }

    private fun exactIntOut(res: FormulaCalculationResult.Success, id: String): BigInteger {
        val item = res.outputs.firstOrNull { it.variableId == id }
        assertNotNull("Missing output '$id'", item)
        val v = item!!.value
        assertTrue("Expected ExactInteger for '$id', got $v", v is SolverValue.ExactInteger)
        return (v as SolverValue.ExactInteger).value
    }

    private fun assertRejected(
        formulaId: String,
        modeId: String = "default",
        scalars: Map<String, Double> = emptyMap(),
        integers: Map<String, Long> = emptyMap(),
        lists: Map<String, List<Double>> = emptyMap(),
        paired: Map<String, Pair<List<Double>, List<Double>>> = emptyMap(),
        angleUnit: AngleUnit = AngleUnit.DEG
    ) {
        val res = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = formulaId,
                modeId = modeId,
                scalars = scalars,
                integers = integers,
                numberLists = lists,
                pairedLists = paired,
                angleUnit = angleUnit
            )
        )
        assertFalse("$formulaId [$modeId] should have rejected invalid inputs, got $res", res is FormulaCalculationResult.Success)
    }

    @Test
    fun auditCatalogue_139Entries_13Categories_38OriginalIds_NoCollisions() {
        val all = FormulaCatalog.allFormulas
        assertEquals("Catalogue must have 139 formulas", 139, all.size)
        assertEquals("All formula IDs must be unique", 139, all.map { it.id }.toSet().size)
        assertEquals("Must have 13 non-empty categories", 13, FormulaCatalog.nonEmptyCategories.size)

        val executable = all.filter { it.readiness != CalculationReadiness.REFERENCE_ONLY }
        val referenceOnly = all.filter { it.readiness == CalculationReadiness.REFERENCE_ONLY }
        assertEquals("Expected 103 executable formulas", 103, executable.size)
        assertEquals("Expected 36 reference-only formulas", 36, referenceOnly.size)

        assertEquals(
            "Expected 52 T1 formulas",
            52,
            all.count { it.readiness == CalculationReadiness.DIRECT_NUMERIC }
        )
        assertEquals(
            "Expected 37 T2 formulas",
            37,
            all.count { it.readiness == CalculationReadiness.NUMERIC_SPECIAL }
        )
        assertEquals(
            "Expected 14 T3 formulas",
            14,
            all.count { it.readiness == CalculationReadiness.STRUCTURED_INPUT }
        )

        // All catalogue entries keep calculationSpec null (registry is authoritative)
        assertTrue(all.all { it.calculationSpec == null })
        // Registry matches executable set exactly
        assertEquals(executable.map { it.id }.toSet(), FormulaSolverRegistry.executableFormulaIds)

        // Check no blank required metadata
        for (entry in all) {
            assertTrue("Blank name in ${entry.id}", entry.name.isNotBlank())
            assertTrue("Blank expression in ${entry.id}", entry.expression.isNotBlank())
            assertTrue("Blank plainTextExpression in ${entry.id}", entry.plainTextExpression.isNotBlank())
            assertTrue("Blank explanation in ${entry.id}", entry.explanation.isNotBlank())
            assertTrue("Empty variables in ${entry.id}", entry.variables.isNotEmpty())
        }

        // Verify bookmark migration keeps valid IDs intact and drops unknown IDs gracefully
        val migrated = FormulaBookmarkCompat.migrateBookmarkIds(
            storedIds = setOf("geo_pythagorean", "alg_quadratic", "nonexistent_legacy_id"),
            validCatalogIds = FormulaCatalog.allFormulaIds
        )
        assertTrue("geo_pythagorean" in migrated.canonicalIds)
        assertTrue("alg_quadratic" in migrated.canonicalIds)
        // Zero-data-loss contract: unknown/custom IDs are retained and flagged in unresolvedIds
        assertTrue("nonexistent_legacy_id" in migrated.canonicalIds)
        assertTrue("nonexistent_legacy_id" in migrated.unresolvedIds)
    }

    @Test
    fun auditAll103SolversAndEveryMode_IndependentMathematicalVerification() {
        // ---- ARITHMETIC (7) ----
        assertApprox("arith_percentage solve_percent", 25.0, scalarOut(solveOk("arith_percentage", "solve_percent", mapOf("part" to 50.0, "whole" to 200.0)), "percent_p"))
        assertApprox("arith_percentage solve_part", 45.0, scalarOut(solveOk("arith_percentage", "solve_part", mapOf("percent_p" to 15.0, "whole" to 300.0)), "part"))
        assertApprox("arith_percentage solve_whole", 400.0, scalarOut(solveOk("arith_percentage", "solve_whole", mapOf("part" to 60.0, "percent_p" to 15.0)), "whole"))
        assertRejected("arith_percentage", "solve_percent", mapOf("part" to 10.0, "whole" to 0.0))
        assertRejected("arith_percentage", "solve_whole", mapOf("part" to 10.0, "percent_p" to 0.0))

        assertApprox("arith_percent_change pos", 25.0, scalarOut(solveOk("arith_percent_change", scalars = mapOf("new_val" to 125.0, "old_val" to 100.0)), "percent_change"))
        assertApprox("arith_percent_change neg old", 50.0, scalarOut(solveOk("arith_percent_change", scalars = mapOf("new_val" to -50.0, "old_val" to -100.0)), "percent_change"))
        assertRejected("arith_percent_change", scalars = mapOf("new_val" to 5.0, "old_val" to 0.0))

        assertApprox("arith_percent_error", 2.0, scalarOut(solveOk("arith_percent_error", scalars = mapOf("approx_val" to 49.0, "exact_val" to 50.0)), "percent_error"))
        assertRejected("arith_percent_error", scalars = mapOf("approx_val" to 1.0, "exact_val" to 0.0))

        assertApprox("arith_unit_rate", 12.5, scalarOut(solveOk("arith_unit_rate", scalars = mapOf("quantity_q" to 100.0, "base_t" to 8.0)), "rate_r"))
        assertRejected("arith_unit_rate", scalars = mapOf("quantity_q" to 10.0, "base_t" to 0.0))

        assertApprox("arith_average_speed", 48.0, scalarOut(solveOk("arith_average_speed", scalars = mapOf("v1" to 40.0, "v2" to 60.0)), "v_avg"))
        assertApprox("arith_average_speed units", 48.0, scalarOut(solveOk("arith_average_speed", scalars = mapOf("v1" to 40.0, "v2" to 60.0), inputUnits = mapOf("v1" to "kph", "v2" to "kph"), outputUnits = mapOf("v_avg" to "kph")), "v_avg"))
        assertApprox("arith_average_speed tiny", 1e-308, scalarOut(solveOk("arith_average_speed", scalars = mapOf("v1" to 1e-308, "v2" to 1e-308)), "v_avg"), relTol = 1e-6, absTol = 1e-314)
        assertRejected("arith_average_speed", scalars = mapOf("v1" to 0.0, "v2" to 10.0))

        assertApprox("arith_weighted_avg", 84.0, scalarOut(solveOk("arith_weighted_avg", paired = mapOf("weighted_pairs" to (listOf(80.0, 90.0) to listOf(3.0, 2.0)))), "weighted_mean"))
        assertRejected("arith_weighted_avg", paired = mapOf("weighted_pairs" to (listOf(80.0, 90.0) to listOf(0.0, 0.0))))

        val gcdRes = solveOk("arith_lcm_gcd", integers = mapOf("int_a" to 48L, "int_b" to 180L))
        assertEquals(BigInteger.valueOf(12), exactIntOut(gcdRes, "gcd_out"))
        assertEquals(BigInteger.valueOf(720), exactIntOut(gcdRes, "lcm_out"))
        assertEquals(BigInteger.valueOf(8640), exactIntOut(gcdRes, "product_out"))

        // ---- ALGEBRA (6) ----
        val qReal = solveOk("alg_quadratic", scalars = mapOf("coeff_a" to 1.0, "coeff_b" to -5.0, "coeff_c" to 6.0))
        val qRoots = qReal.outputs.first { it.variableId == "roots_x" }.value as SolverValue.RootSet
        assertEquals(2, qRoots.roots.size)
        assertApprox("quad r1", 2.0, (qRoots.roots[0] as SolverValue.Scalar).value)
        assertApprox("quad r2", 3.0, (qRoots.roots[1] as SolverValue.Scalar).value)
        val qComplex = solveOk("alg_quadratic", scalars = mapOf("coeff_a" to 1.0, "coeff_b" to 2.0, "coeff_c" to 5.0))
        val qcRoots = qComplex.outputs.first { it.variableId == "roots_x" }.value as SolverValue.RootSet
        assertTrue(qcRoots.roots[0] is SolverValue.Complex)
        assertApprox("quad complex re", -1.0, (qcRoots.roots[0] as SolverValue.Complex).real)
        assertApprox("quad complex im", 2.0, (qcRoots.roots[0] as SolverValue.Complex).imaginary)
        val qLinear = solveOk("alg_quadratic", scalars = mapOf("coeff_a" to 0.0, "coeff_b" to 2.0, "coeff_c" to -8.0))
        assertTrue(qLinear.warnings.isNotEmpty())
        assertApprox("quad linear", 4.0, ((qLinear.outputs.first { it.variableId == "roots_x" }.value as SolverValue.RootSet).roots[0] as SolverValue.Scalar).value)
        assertRejected("alg_quadratic", scalars = mapOf("coeff_a" to 0.0, "coeff_b" to 0.0, "coeff_c" to 5.0))

        val discRes = solveOk("alg_discriminant", scalars = mapOf("coeff_a" to 1.0, "coeff_b" to -4.0, "coeff_c" to 4.0))
        assertApprox("alg_discriminant", 0.0, scalarOut(discRes, "delta"))
        assertTrue(discRes.outputs.first { it.variableId == "root_nature" }.value is SolverValue.TextLabel)

        val vietaRes = solveOk("alg_vieta", scalars = mapOf("coeff_a" to 2.0, "coeff_b" to -10.0, "coeff_c" to 12.0))
        assertApprox("vieta sum", 5.0, scalarOut(vietaRes, "root_sum"))
        assertApprox("vieta prod", 6.0, scalarOut(vietaRes, "root_product"))

        assertApprox("alg_radical_rule odd neg", -2.0, scalarOut(solveOk("alg_radical_rule", scalars = mapOf("base_a" to -8.0), integers = mapOf("exp_m" to 1L, "root_n" to 3L)), "radical_result"))
        assertApprox("alg_radical_rule reduced", -2.0, scalarOut(solveOk("alg_radical_rule", scalars = mapOf("base_a" to -8.0), integers = mapOf("exp_m" to 2L, "root_n" to 6L)), "radical_result"))
        // (-1)^Int.MIN_VALUE = (-1)^(-2147483648) = +1.0 (even exponent); proves Long arithmetic avoids Int overflow
        assertApprox("alg_radical_rule neg1 int_min", 1.0, scalarOut(solveOk("alg_radical_rule", scalars = mapOf("base_a" to -1.0), integers = mapOf("exp_m" to Int.MIN_VALUE.toLong(), "root_n" to 1L)), "radical_result"))
        // 2^Int.MIN_VALUE underflows IEEE 754 Double cleanly with OverflowError (never NaN or wrong sign)
        assertRejected("alg_radical_rule", scalars = mapOf("base_a" to 2.0), integers = mapOf("exp_m" to Int.MIN_VALUE.toLong(), "root_n" to 1L))
        assertRejected("alg_radical_rule", scalars = mapOf("base_a" to -4.0), integers = mapOf("exp_m" to 1L, "root_n" to 2L))
        assertRejected("alg_radical_rule", scalars = mapOf("base_a" to 0.0), integers = mapOf("exp_m" to 0L, "root_n" to 1L))

        assertApprox("alg_det_2x2", -2.0, scalarOut(solveOk("alg_det_2x2", scalars = mapOf("mat_a" to 1.0, "mat_b" to 2.0, "mat_c" to 3.0, "mat_d" to 4.0)), "det_out"))
        val cramerRes = solveOk("alg_cramer_2x2", scalars = mapOf("sys_a" to 2.0, "sys_b" to 1.0, "sys_e" to 5.0, "sys_c" to 1.0, "sys_d" to -1.0, "sys_f" to 1.0))
        assertApprox("cramer x", 2.0, scalarOut(cramerRes, "sol_x"))
        assertApprox("cramer y", 1.0, scalarOut(cramerRes, "sol_y"))
        assertRejected("alg_cramer_2x2", scalars = mapOf("sys_a" to 1.0, "sys_b" to 2.0, "sys_e" to 3.0, "sys_c" to 2.0, "sys_d" to 4.0, "sys_f" to 6.0))

        // ---- LOGARITHMS (3) ----
        assertApprox("alg_log_base", 3.0, scalarOut(solveOk("alg_log_base", scalars = mapOf("log_x" to 8.0, "log_b" to 2.0)), "log_y"))
        assertRejected("alg_log_base", scalars = mapOf("log_x" to 8.0, "log_b" to 1.0))
        assertApprox("log_exp_growth", 100.0 * exp(0.2 * 5.0), scalarOut(solveOk("log_exp_growth", scalars = mapOf("n_0" to 100.0, "rate_k" to 0.2, "time_t" to 5.0)), "n_t"))
        assertApprox("log_half_life", 25.0, scalarOut(solveOk("log_half_life", scalars = mapOf("n_0" to 100.0, "elapsed_t" to 20.0, "half_life_T" to 10.0)), "n_t"))

        // ---- SEQUENCES & SERIES (9) ----
        assertApprox("seq_arith_nth", 29.0, scalarOut(solveOk("seq_arith_nth", scalars = mapOf("term_a1" to 2.0, "diff_d" to 3.0), integers = mapOf("count_n" to 10L)), "term_an"))
        assertApprox("alg_arith_series from_last_term", 5050.0, scalarOut(solveOk("alg_arith_series", "from_last_term", scalars = mapOf("term_a1" to 1.0, "term_an" to 100.0), integers = mapOf("count_n" to 100L)), "sum_sn"))
        assertApprox("alg_arith_series from_difference", 5050.0, scalarOut(solveOk("alg_arith_series", "from_difference", scalars = mapOf("term_a1" to 1.0, "diff_d" to 1.0), integers = mapOf("count_n" to 100L)), "sum_sn"))
        assertApprox("seq_geom_nth", 48.0, scalarOut(solveOk("seq_geom_nth", scalars = mapOf("term_a1" to 3.0, "ratio_r" to 2.0), integers = mapOf("count_n" to 5L)), "term_an"))
        assertApprox("alg_geom_series r=2", 93.0, scalarOut(solveOk("alg_geom_series", scalars = mapOf("term_a1" to 3.0, "ratio_r" to 2.0), integers = mapOf("count_n" to 5L)), "sum_sn"))
        assertApprox("alg_geom_series r=1", 15.0, scalarOut(solveOk("alg_geom_series", scalars = mapOf("term_a1" to 3.0, "ratio_r" to 1.0), integers = mapOf("count_n" to 5L)), "sum_sn"))
        assertApprox("seq_geom_infinite", 2.0, scalarOut(solveOk("seq_geom_infinite", scalars = mapOf("term_a1" to 1.0, "ratio_r" to 0.5)), "sum_inf"))
        assertRejected("seq_geom_infinite", scalars = mapOf("term_a1" to 1.0, "ratio_r" to 1.0))
        assertApprox("seq_harmonic_mean", 4.8, scalarOut(solveOk("seq_harmonic_mean", scalars = mapOf("num_a" to 4.0, "num_b" to 6.0)), "harmonic_h"))
        assertApprox("seq_harmonic_mean tiny", 1e-308, scalarOut(solveOk("seq_harmonic_mean", scalars = mapOf("num_a" to 1e-308, "num_b" to 1e-308)), "harmonic_h"), relTol = 1e-6, absTol = 1e-314)
        assertRejected("seq_harmonic_mean", scalars = mapOf("num_a" to 4.0, "num_b" to -4.0))
        assertEquals(BigInteger.valueOf(5050), exactIntOut(solveOk("seq_sum_natural", integers = mapOf("count_n" to 100L)), "sum_out"))
        assertEquals(BigInteger.valueOf(385), exactIntOut(solveOk("seq_sum_squares", integers = mapOf("count_n" to 10L)), "sum_out"))
        assertEquals(BigInteger.valueOf(3025), exactIntOut(solveOk("seq_sum_cubes", integers = mapOf("count_n" to 10L)), "sum_out"))

        // ---- GEOMETRY (13) ----
        assertApprox("geo_pyth hyp", 5.0, scalarOut(solveOk("geo_pythagorean", "solve_hypotenuse", mapOf("leg_a" to 3.0, "leg_b" to 4.0)), "hyp_c"))
        assertApprox("geo_pyth leg_a", 3.0, scalarOut(solveOk("geo_pythagorean", "solve_leg_a", mapOf("hyp_c" to 5.0, "leg_b" to 4.0)), "leg_a"))
        assertApprox("geo_pyth leg_b", 4.0, scalarOut(solveOk("geo_pythagorean", "solve_leg_b", mapOf("hyp_c" to 5.0, "leg_a" to 3.0)), "leg_b"))
        assertRejected("geo_pythagorean", "solve_leg_a", mapOf("hyp_c" to 3.0, "leg_b" to 4.0))
        assertApprox("geo_triangle_area", 24.0, scalarOut(solveOk("geo_triangle_area", scalars = mapOf("base_b" to 8.0, "height_h" to 6.0)), "area_a"))
        assertApprox("geo_heron", 6.0, scalarOut(solveOk("geo_heron", scalars = mapOf("side_a" to 3.0, "side_b" to 4.0, "side_c" to 5.0)), "area_a"))
        assertRejected("geo_heron", scalars = mapOf("side_a" to 1.0, "side_b" to 2.0, "side_c" to 10.0))
        assertApprox("geo_equilateral_area", sqrt(3.0) * 4.0, scalarOut(solveOk("geo_equilateral_area", scalars = mapOf("side_a" to 4.0)), "area_A"))
        val rectRes = solveOk("geo_rectangle_area", scalars = mapOf("length_l" to 7.0, "width_w" to 3.0))
        assertApprox("geo_rect area", 21.0, scalarOut(rectRes, "area_a"))
        assertApprox("geo_rect perim", 20.0, scalarOut(rectRes, "perim_p"))
        assertApprox("geo_parallelogram_area", 35.0, scalarOut(solveOk("geo_parallelogram_area", scalars = mapOf("base_b" to 7.0, "height_h" to 5.0)), "area_a"))
        assertApprox("geo_trapezoid_area", 24.0, scalarOut(solveOk("geo_trapezoid_area", scalars = mapOf("base_a" to 5.0, "base_b" to 7.0, "height_h" to 4.0)), "area_a"))
        assertApprox("geo_rhombus_area", 24.0, scalarOut(solveOk("geo_rhombus_area", scalars = mapOf("diag_d1" to 6.0, "diag_d2" to 8.0)), "area_a"))
        assertApprox("geo_circle_area", PI * 9.0, scalarOut(solveOk("geo_circle_area", scalars = mapOf("radius_r" to 3.0)), "area_a"))
        assertApprox("geo_circle_circumference", 6.0 * PI, scalarOut(solveOk("geo_circle_circumference", scalars = mapOf("radius_r" to 3.0)), "circ_c"))
        assertApprox("geo_sector_area", 0.5 * 16.0 * (PI / 2.0), scalarOut(solveOk("geo_sector_area", scalars = mapOf("radius_r" to 4.0, "angle_theta" to 90.0), angleUnit = AngleUnit.DEG), "area_a"))
        assertApprox("geo_arc_length", 4.0 * (PI / 2.0), scalarOut(solveOk("geo_arc_length", scalars = mapOf("radius_r" to 4.0, "angle_theta" to 90.0), angleUnit = AngleUnit.DEG), "arc_l"))
        val polyRes = solveOk("geo_polygon_angles", integers = mapOf("sides_n" to 6L))
        assertApprox("geo_polygon sum", 720.0, scalarOut(polyRes, "sum_s"))
        assertApprox("geo_polygon each", 120.0, scalarOut(polyRes, "regular_angle"))
        assertRejected("geo_polygon_angles", integers = mapOf("sides_n" to 2L))

        // ---- MENSURATION (11) ----
        val cube = solveOk("men_cube_volume_sa", scalars = mapOf("edge_a" to 3.0))
        assertApprox("cube V", 27.0, scalarOut(cube, "volume_v"))
        assertApprox("cube SA", 54.0, scalarOut(cube, "surface_sa"))
        val cuboid = solveOk("men_cuboid_volume_sa", scalars = mapOf("length_l" to 2.0, "width_w" to 3.0, "height_h" to 4.0))
        assertApprox("cuboid V", 24.0, scalarOut(cuboid, "volume_v"))
        assertApprox("cuboid SA", 52.0, scalarOut(cuboid, "surface_sa"))
        assertApprox("cyl V", PI * 4.0 * 5.0, scalarOut(solveOk("geo_cylinder_volume", scalars = mapOf("radius_r" to 2.0, "height_h" to 5.0)), "volume_v"))
        assertApprox("cyl SA", 2.0 * PI * 2.0 * 7.0, scalarOut(solveOk("men_cylinder_sa", scalars = mapOf("radius_r" to 2.0, "height_h" to 5.0)), "surface_sa"))
        assertApprox("cone V", PI * 9.0 * 4.0 / 3.0, scalarOut(solveOk("men_cone_volume", scalars = mapOf("radius_r" to 3.0, "height_h" to 4.0)), "volume_v"))
        val coneSaH = solveOk("men_cone_sa", "from_height", scalars = mapOf("radius_r" to 3.0, "height_h" to 4.0))
        assertApprox("cone SA from_height", PI * 3.0 * 8.0, scalarOut(coneSaH, "surface_sa"))
        assertApprox("cone slant", 5.0, scalarOut(coneSaH, "slant_l"))
        assertApprox("cone SA from_slant", PI * 3.0 * 8.0, scalarOut(solveOk("men_cone_sa", "from_slant", scalars = mapOf("radius_r" to 3.0, "slant_l" to 5.0)), "surface_sa"))
        assertRejected("men_cone_sa", "from_slant", scalars = mapOf("radius_r" to 5.0, "slant_l" to 3.0))
        assertApprox("sphere V", (4.0 / 3.0) * PI * 27.0, scalarOut(solveOk("geo_sphere_volume", scalars = mapOf("radius_r" to 3.0)), "volume_v"))
        assertApprox("sphere SA", 4.0 * PI * 9.0, scalarOut(solveOk("men_sphere_sa", scalars = mapOf("radius_r" to 3.0)), "surface_sa"))
        val hemi = solveOk("men_hemisphere_volume_sa", scalars = mapOf("radius_r" to 3.0))
        assertApprox("hemi V", (2.0 / 3.0) * PI * 27.0, scalarOut(hemi, "volume_v"))
        assertApprox("hemi TSA", 3.0 * PI * 9.0, scalarOut(hemi, "surface_tsa"))
        assertApprox("pyramid V", 40.0, scalarOut(solveOk("men_pyramid_volume", scalars = mapOf("base_area_b" to 20.0, "height_h" to 6.0)), "volume_v"))
        assertApprox("frustum V", (PI / 3.0) * 6.0 * (16.0 + 8.0 + 4.0), scalarOut(solveOk("men_frustum_volume", scalars = mapOf("height_h" to 6.0, "radius_R" to 4.0, "radius_r" to 2.0)), "volume_v"))

        // ---- TRIGONOMETRY (6) ----
        val losSide = solveOk("trig_law_sines", "find_side", scalars = mapOf("side_a" to 10.0, "angle_A" to 30.0, "angle_B" to 60.0), angleUnit = AngleUnit.DEG)
        assertApprox("los side_b", 10.0 * sin(PI / 3.0) / sin(PI / 6.0), scalarOut(losSide, "side_b"))
        assertApprox("los angle_C", 90.0, scalarOut(losSide, "angle_C"))
        val losAmb = solveOk("trig_law_sines", "ssa_ambiguous", scalars = mapOf("side_a" to 7.0, "side_b" to 10.0, "angle_A" to 30.0), angleUnit = AngleUnit.DEG)
        val bRoots = losAmb.outputs.first { it.variableId == "angle_B" }.value as SolverValue.RootSet
        assertEquals(2, bRoots.roots.size)
        assertRejected("trig_law_sines", "ssa_ambiguous", scalars = mapOf("side_a" to 3.0, "side_b" to 10.0, "angle_A" to 30.0))

        assertApprox("loc sas", sqrt(9.0 + 16.0 - 24.0 * cos(PI / 3.0)), scalarOut(solveOk("trig_law_cosines", "sas_find_side", scalars = mapOf("side_a" to 3.0, "side_b" to 4.0, "angle_C" to 60.0)), "side_c"))
        assertApprox("loc sss", 90.0, scalarOut(solveOk("trig_law_cosines", "sss_find_angle", scalars = mapOf("side_a" to 3.0, "side_b" to 4.0, "side_c" to 5.0)), "angle_C"))
        assertApprox("sas area", 0.5 * 6.0 * 8.0 * sin(PI / 6.0), scalarOut(solveOk("trig_triangle_sas_area", scalars = mapOf("side_a" to 6.0, "side_b" to 8.0, "angle_C" to 30.0)), "area_a"))
        assertApprox("tan sum", tan(75.0 * PI / 180.0), scalarOut(solveOk("trig_tan_sum", scalars = mapOf("angle_alpha" to 45.0, "angle_beta" to 30.0)), "tan_sum_out"))
        assertRejected("trig_tan_sum", scalars = mapOf("angle_alpha" to 45.0, "angle_beta" to 45.0))
        assertApprox("double sin", sin(PI / 3.0), scalarOut(solveOk("trig_double_sin", scalars = mapOf("angle_theta" to 30.0)), "sin_2theta_out"))
        assertApprox("deg->rad", PI, scalarOut(solveOk("trig_deg_rad", "deg_to_rad", scalars = mapOf("theta_deg" to 180.0)), "theta_rad"))
        assertApprox("rad->deg", 180.0, scalarOut(solveOk("trig_deg_rad", "rad_to_deg", scalars = mapOf("theta_rad" to PI)), "theta_deg"))

        // ---- COORDINATE GEOMETRY (6) ----
        assertApprox("coord_distance", 5.0, scalarOut(solveOk("coord_distance", scalars = mapOf("x1" to 0.0, "y1" to 0.0, "x2" to 3.0, "y2" to 4.0)), "dist_d"))
        assertApprox("coord_distance_3d", 7.0, scalarOut(solveOk("coord_distance_3d", scalars = mapOf("x1" to 0.0, "y1" to 0.0, "z1" to 0.0, "x2" to 2.0, "y2" to 3.0, "z2" to 6.0)), "dist_d"))
        val midPt = solveOk("coord_midpoint", scalars = mapOf("x1" to 1.0, "y1" to 2.0, "x2" to 5.0, "y2" to 6.0)).outputs.first().value as SolverValue.Point2D
        assertApprox("mid x", 3.0, midPt.x); assertApprox("mid y", 4.0, midPt.y)
        val secPt = solveOk("coord_section", scalars = mapOf("x1" to 0.0, "y1" to 0.0, "x2" to 10.0, "y2" to 20.0, "ratio_m" to 1.0, "ratio_n" to 3.0)).outputs.first().value as SolverValue.Point2D
        assertApprox("sec x", 2.5, secPt.x); assertApprox("sec y", 5.0, secPt.y)
        assertApprox("coord_slope", 2.0, scalarOut(solveOk("coord_slope", scalars = mapOf("x1" to 1.0, "y1" to 2.0, "x2" to 4.0, "y2" to 8.0)), "slope_m"))
        assertRejected("coord_slope", scalars = mapOf("x1" to 2.0, "y1" to 0.0, "x2" to 2.0, "y2" to 5.0))
        assertApprox("coord_point_line_dist", 2.0, scalarOut(solveOk("coord_point_line_dist", scalars = mapOf("x0" to 0.0, "y0" to 0.0, "line_a" to 3.0, "line_b" to 4.0, "line_c" to 10.0)), "dist_d"))
        assertRejected("coord_point_line_dist", scalars = mapOf("x0" to 0.0, "y0" to 0.0, "line_a" to 0.0, "line_b" to 0.0, "line_c" to 1.0))

        // ---- STATISTICS (9) ----
        val data = listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0) // mean=5, popVar=4, sampleVar=32/7
        assertApprox("prob_mean", 5.0, scalarOut(solveOk("prob_mean", lists = mapOf("data_x" to data)), "mean_x"))
        assertApprox("stat_pop_variance", 4.0, scalarOut(solveOk("stat_pop_variance", lists = mapOf("data_x" to data)), "pop_var"))
        assertApprox("stat_sample_variance", 32.0 / 7.0, scalarOut(solveOk("stat_sample_variance", lists = mapOf("data_x" to data)), "sample_var"))
        assertApprox("prob_std_dev", sqrt(32.0 / 7.0), scalarOut(solveOk("prob_std_dev", lists = mapOf("data_x" to data)), "sample_sd"))
        assertApprox("stat_z_score", 2.0, scalarOut(solveOk("stat_z_score", scalars = mapOf("obs_x" to 130.0, "mean_mu" to 100.0, "std_sigma" to 15.0)), "z_score"))
        assertApprox("stat_coeff_variation", 20.0, scalarOut(solveOk("stat_coeff_variation", scalars = mapOf("std_s" to 10.0, "mean_x" to 50.0)), "cv_pct"))
        val iqrRes = solveOk("stat_iqr", scalars = mapOf("q1" to 25.0, "q3" to 75.0))
        assertApprox("iqr", 50.0, scalarOut(iqrRes, "iqr_out"))
        assertApprox("lower fence", -50.0, scalarOut(iqrRes, "lower_fence"))
        assertApprox("upper fence", 150.0, scalarOut(iqrRes, "upper_fence"))
        assertApprox("stat_pearson_r", 1.0, scalarOut(solveOk("stat_pearson_r", paired = mapOf("xy_pairs" to (listOf(1.0, 2.0, 3.0) to listOf(2.0, 4.0, 6.0)))), "corr_r"))
        val regRes = solveOk("stat_linear_regression", scalars = mapOf("predict_x" to 4.0), paired = mapOf("xy_pairs" to (listOf(1.0, 2.0, 3.0) to listOf(3.0, 5.0, 7.0))))
        assertApprox("reg b1", 2.0, scalarOut(regRes, "slope_b1"))
        assertApprox("reg b0", 1.0, scalarOut(regRes, "intercept_b0"))
        assertApprox("reg yhat", 9.0, scalarOut(regRes, "y_hat"))

        // ---- PROBABILITY (10) ----
        assertApprox("prob_classical", 0.25, scalarOut(solveOk("prob_classical", integers = mapOf("n_a" to 1L, "n_s" to 4L)), "p_a"))
        assertApprox("prob_complement", 0.3, scalarOut(solveOk("prob_complement", scalars = mapOf("p_a" to 0.7)), "p_not_a"))
        assertApprox("prob_addition", 0.7, scalarOut(solveOk("prob_addition", scalars = mapOf("p_a" to 0.5, "p_b" to 0.4, "p_a_intersect_b" to 0.2)), "p_a_union_b"))
        assertRejected("prob_addition", scalars = mapOf("p_a" to 0.5, "p_b" to 0.4, "p_a_intersect_b" to 0.45))
        assertApprox("prob_conditional", 0.5, scalarOut(solveOk("prob_conditional", scalars = mapOf("p_a_intersect_b" to 0.2, "p_b" to 0.4)), "p_a_given_b"))
        assertApprox("prob_bayes", 0.4, scalarOut(solveOk("prob_bayes", scalars = mapOf("p_b_given_a" to 0.8, "p_a" to 0.25, "p_b" to 0.5)), "p_a_given_b"))
        assertEquals(BigInteger.valueOf(60), exactIntOut(solveOk("prob_permutations", integers = mapOf("count_n" to 5L, "count_r" to 3L)), "perm_out"))
        assertEquals(BigInteger.valueOf(10), exactIntOut(solveOk("prob_combinations", integers = mapOf("count_n" to 5L, "count_r" to 3L)), "comb_out"))
        val evRes = solveOk("prob_expected_value", paired = mapOf("xp_pairs" to (listOf(1.0, 2.0, 3.0) to listOf(0.2, 0.5, 0.3))))
        assertApprox("E[X]", 2.1, scalarOut(evRes, "expected_x"))
        assertApprox("Var(X)", 0.49, scalarOut(evRes, "var_x"))
        assertApprox("prob_binomial_dist", 0.375, scalarOut(solveOk("prob_binomial_dist", integers = mapOf("trials_n" to 4L, "successes_k" to 2L), scalars = mapOf("prob_p" to 0.5)), "pmf_out"), relTol = 1e-6)
        assertApprox("prob_poisson_dist", 4.0 * exp(-2.0) / 2.0, scalarOut(solveOk("prob_poisson_dist", scalars = mapOf("lambda" to 2.0), integers = mapOf("events_k" to 2L)), "pmf_out"))

        // ---- COMMERCIAL MATH (9) ----
        val si = solveOk("fin_simple_interest", scalars = mapOf("principal_p" to 1000.0, "rate_r_pct" to 5.0, "time_t" to 3.0))
        assertApprox("fin_si", 150.0, scalarOut(si, "interest_i"))
        val ci = solveOk("fin_compound_interest", scalars = mapOf("principal_p" to 1000.0, "rate_r_pct" to 10.0, "time_t" to 2.0), integers = mapOf("periods_n" to 1L))
        assertApprox("fin_ci", 1210.0, scalarOut(ci, "amount_a"))
        assertApprox("fin_cont", 1000.0 * exp(0.1), scalarOut(solveOk("fin_continuous_compound", scalars = mapOf("principal_p" to 1000.0, "rate_r_pct" to 5.0, "time_t" to 2.0)), "amount_a"))
        assertApprox("fin_profit_loss_pct", 25.0, scalarOut(solveOk("fin_profit_loss_pct", scalars = mapOf("selling_price" to 125.0, "cost_price" to 100.0)), "profit_pct"))
        assertApprox("fin_gross_margin", 20.0, scalarOut(solveOk("fin_gross_margin", scalars = mapOf("revenue" to 125.0, "cost" to 100.0)), "margin_pct"))
        assertApprox("fin_discount", 80.0, scalarOut(solveOk("fin_discount", scalars = mapOf("marked_price" to 100.0, "discount_pct" to 20.0)), "sale_price"))
        assertApprox("fin_cagr", (2.0.pow(1.0 / 5.0) - 1.0) * 100.0, scalarOut(solveOk("fin_cagr", scalars = mapOf("ending_val" to 200.0, "beginning_val" to 100.0, "years_n" to 5.0)), "cagr_pct"))
        val emi0 = solveOk("fin_emi", scalars = mapOf("principal_p" to 1200.0, "rate_r_pct" to 0.0), integers = mapOf("periods_n" to 12L))
        assertApprox("fin_emi zero rate", 100.0, scalarOut(emi0, "emi_out"))
        val emiR = 0.01
        val emiExpected = 10000.0 * emiR * (1.0 + emiR).pow(12.0) / ((1.0 + emiR).pow(12.0) - 1.0)
        assertApprox("fin_emi 1%/mo", emiExpected, scalarOut(solveOk("fin_emi", scalars = mapOf("principal_p" to 10000.0, "rate_r_pct" to 1.0), integers = mapOf("periods_n" to 12L)), "emi_out"))
        assertApprox("fin_pv", 1000.0 / 1.1.pow(2.0), scalarOut(solveOk("fin_present_value", scalars = mapOf("fv_in" to 1000.0, "rate_r_pct" to 10.0, "periods_n" to 2.0)), "pv_out"))

        // ---- PHYSICS (14) ----
        assertApprox("phys_kinematics_v", 20.0, scalarOut(solveOk("phys_kinematics_v", scalars = mapOf("vel_v0" to 10.0, "accel_a" to 2.0, "time_t" to 5.0)), "vel_v"))
        assertApprox("phys_kinematics", 75.0, scalarOut(solveOk("phys_kinematics", scalars = mapOf("vel_v0" to 10.0, "accel_a" to 2.0, "time_t" to 5.0)), "disp_s"))
        val kv2 = solveOk("phys_kinematics_v2", scalars = mapOf("vel_v0" to 3.0, "accel_a" to 2.0, "disp_s" to 4.0))
        val kv2Roots = kv2.outputs.first().value as SolverValue.RootSet
        assertApprox("phys_kinematics_v2 +", 5.0, (kv2Roots.roots[0] as SolverValue.Scalar).value)
        assertApprox("phys_kinematics_v2 -", -5.0, (kv2Roots.roots[1] as SolverValue.Scalar).value)
        assertApprox("phys_newton2", 20.0, scalarOut(solveOk("phys_newton2", scalars = mapOf("mass_m" to 4.0, "accel_a" to 5.0)), "force_f"))
        assertApprox("phys_momentum", 30.0, scalarOut(solveOk("phys_momentum", scalars = mapOf("mass_m" to 6.0, "vel_v" to 5.0)), "momentum_p"))
        assertApprox("phys_work", 50.0, scalarOut(solveOk("phys_work", scalars = mapOf("force_f" to 10.0, "disp_d" to 10.0, "angle_theta" to 60.0), angleUnit = AngleUnit.DEG), "work_w"))
        assertApprox("phys_kinetic", 50.0, scalarOut(solveOk("phys_kinetic", scalars = mapOf("mass_m" to 4.0, "speed_v" to 5.0)), "kinetic_e"))
        assertApprox("phys_potential", 2.0 * 9.80665 * 10.0, scalarOut(solveOk("phys_potential", scalars = mapOf("mass_m" to 2.0, "height_h" to 10.0)), "potential_e"))
        assertApprox("phys_power W/t", 25.0, scalarOut(solveOk("phys_power", "work_over_time", scalars = mapOf("work_w" to 100.0, "time_t" to 4.0)), "power_p"))
        assertApprox("phys_power Fv", 60.0, scalarOut(solveOk("phys_power", "force_times_velocity", scalars = mapOf("force_f" to 12.0, "vel_v" to 5.0)), "power_p"))
        assertApprox("phys_gravitation", 6.67430e-11 * 100.0 / 4.0, scalarOut(solveOk("phys_gravitation", scalars = mapOf("mass_m1" to 10.0, "mass_m2" to 10.0, "dist_r" to 2.0)), "force_f"))
        assertApprox("phys_density", 500.0, scalarOut(solveOk("phys_density", scalars = mapOf("mass_m" to 1000.0, "volume_v" to 2.0)), "density_rho"))
        assertApprox("phys_ohm V", 12.0, scalarOut(solveOk("phys_ohm", "solve_voltage", scalars = mapOf("current_i" to 2.0, "resistance_r" to 6.0)), "voltage_v"))
        assertApprox("phys_ohm I", 2.0, scalarOut(solveOk("phys_ohm", "solve_current", scalars = mapOf("voltage_v" to 12.0, "resistance_r" to 6.0)), "current_i"))
        assertApprox("phys_ohm R", 6.0, scalarOut(solveOk("phys_ohm", "solve_resistance", scalars = mapOf("voltage_v" to 12.0, "current_i" to 2.0)), "resistance_r"))
        assertRejected("phys_ohm", "solve_resistance", scalars = mapOf("voltage_v" to 12.0, "current_i" to -2.0))
        assertApprox("phys_electric_power VI", 24.0, scalarOut(solveOk("phys_electric_power", "vi", scalars = mapOf("voltage_v" to 12.0, "current_i" to 2.0)), "power_p"))
        assertApprox("phys_electric_power I2R", 24.0, scalarOut(solveOk("phys_electric_power", "i2r", scalars = mapOf("current_i" to 2.0, "resistance_r" to 6.0)), "power_p"))
        assertApprox("phys_electric_power V2R", 24.0, scalarOut(solveOk("phys_electric_power", "v2r", scalars = mapOf("voltage_v" to 12.0, "resistance_r" to 6.0)), "power_p"))
        assertApprox("phys_wave", 340.0, scalarOut(solveOk("phys_wave", scalars = mapOf("freq_f" to 170.0, "wavelength_lambda" to 2.0)), "vel_v"))
    }

    @Test
    fun auditPotentialEnergyClearedConstant_RespectsBaseUnitEvenWhenNonBaseUnitSelected() {
        val state = FormulaCalculatorState.forFormula("phys_potential").copy(
            scalarInputs = mapOf("mass_m" to "2", "const_g" to "", "height_h" to "10"),
            inputUnits = mapOf("mass_m" to "kg", "const_g" to "fts2", "height_h" to "m")
        )
        val result = FormulaCalculatorState.evaluate(state)
        assertTrue("Expected Success, got $result", result is FormulaCalculationResult.Success)
        val pe = scalarOut(result as FormulaCalculationResult.Success, "potential_e")
        assertApprox("Cleared g must default to SI 9.80665 m/s², not 9.80665 ft/s²", 2.0 * 9.80665 * 10.0, pe)
    }

    @Test
    fun auditWorkedExamples_FullStructuralAndRegistryConsistency() {
        val errors = WorkedExampleCatalog.validateAgainstCatalogAndRegistry()
        assertTrue("WorkedExample validation errors:\n${errors.joinToString("\n")}", errors.isEmpty())
        assertEquals(103, WorkedExampleCatalog.coveredExecutableFormulaIds.size)
        assertEquals(20, WorkedExampleCatalog.coveredConceptualFormulaIds.size)
        assertEquals(16, WorkedExampleCatalog.referenceExclusions.size)
        assertEquals(139, WorkedExampleCatalog.coveredExecutableFormulaIds.size + WorkedExampleCatalog.coveredConceptualFormulaIds.size + WorkedExampleCatalog.referenceExclusions.size)

        // Verify every executable worked example runs cleanly through FormulaSolverRegistry
        val executableExamples = WorkedExampleCatalog.allExamples.filter { !it.isConceptualOnly }
        assertTrue("Expected >= 120 executable worked examples, got ${executableExamples.size}", executableExamples.size >= 120)
        for (ex in executableExamples) {
            val req = WorkedExampleCatalog.toSolveRequest(ex)
            val res = FormulaSolverRegistry.solve(req)
            assertTrue("Worked example '${ex.id}' failed to solve: $res", res is FormulaCalculationResult.Success)
        }
    }

    @Test
    fun auditSearchEngine_ParenthesizedTitles_Symbols_Typos_Unicode_AndLatency() {
        // Exact formula titles containing parentheses must be found as top hit!
        val parenTitles = FormulaCatalog.allFormulas.filter { '(' in it.name }
        assertTrue("Expected formulas with parentheses in title", parenTitles.isNotEmpty())
        for (entry in parenTitles) {
            val res = FormulaSearchEngine.search(entry.name)
            assertTrue(
                "Searching exact title '${entry.name}' (${entry.id}) must return it as top hit, got: ${res.entries.take(3).map { it.id }}",
                res.entries.firstOrNull()?.id == entry.id
            )
        }

        // Unicode / Greek / superscript / operators
        assertEquals("geo_circle_area", FormulaSearchEngine.search("πr²").entries.firstOrNull()?.id)
        assertEquals("phys_newton2", FormulaSearchEngine.search("F=ma").entries.firstOrNull()?.id)
        assertTrue(FormulaSearchEngine.search("kg/m³").entries.any { it.id == "phys_density" })

        // Short high-signal queries
        assertTrue(FormulaSearchEngine.search("emi").entries.any { it.id == "fin_emi" })
        assertTrue(FormulaSearchEngine.search("si").entries.any { it.id == "fin_simple_interest" })

        // Typo tolerance
        assertTrue(FormulaSearchEngine.search("pythagorian").entries.any { it.id == "geo_pythagorean" })
        assertTrue(FormulaSearchEngine.search("qudratic").entries.any { it.id == "alg_quadratic" })

        // Unicode crash safety (emoji, combining marks, zero-width, RTL)
        val weirdInputs = listOf("∫₀^∞ e⁻ˣ² dx", "∑(xᵢ-x̄)²", "📐🔺", "\u200B\u200D", "אבג", ")))(((")
        for (q in weirdInputs) {
            FormulaSearchEngine.search(q)
        }

        // Cross-category flag
        val cross = FormulaSearchEngine.search("Pythagorean", category = FormulaCategory.PHYSICS)
        assertTrue(cross.entries.isEmpty())
        assertTrue(cross.hasMatchesOutsideCategory)

        // Latency benchmark across representative queries
        val queries = listOf("pythagorean", "area circle", "πr²", "kg/m³", "qudratic", "loan emi", "standard deviation", "momentum")
        val startNs = System.nanoTime()
        repeat(50) {
            for (q in queries) {
                FormulaSearchEngine.search(q)
            }
        }
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0
        val avgMs = elapsedMs / (50 * queries.size)
        println("AUDIT_SEARCH_BENCH: total=${"%.2f".format(elapsedMs)}ms avg=${"%.3f".format(avgMs)}ms/query (${50 * queries.size} queries)")
        assertTrue("Search average latency too slow: ${avgMs}ms", avgMs < 20.0)
    }

    @Test
    fun auditShareDataBuilder_All139FormulasAndCalculatedHonesty() {
        for (entry in FormulaCatalog.allFormulas) {
            val refData = FormulaShareDataBuilder.build(entry, null)
            assertEquals(FormulaCardVariant.REFERENCE, refData.variant)
            assertEquals(entry.expression, refData.displayExpression)
            assertTrue("Blank filename for ${entry.id}", refData.suggestedFileName.endsWith("_reference.png"))
        }

        // Ensure cleared default constant on phys_potential displays SI base unit m/s² on card
        val clearedState = FormulaCalculatorState.forFormula("phys_potential").copy(
            scalarInputs = mapOf("mass_m" to "2", "const_g" to "", "height_h" to "10"),
            inputUnits = mapOf("mass_m" to "kg", "const_g" to "fts2", "height_h" to "m")
        )
        val res = FormulaCalculatorState.evaluate(clearedState)
        val card = FormulaShareDataBuilder.build(
            FormulaCatalog.findById("phys_potential")!!,
            clearedState.copy(result = res)
        )
        val gInput = card.inputs.firstOrNull { it.symbol == "g" }
        assertNotNull(gInput)
        assertEquals("m/s²", gInput!!.unit)
        assertNull(card.outputs.firstOrNull { it.valueText.contains("NaN") || it.valueText.contains("Infinity") })
    }
}
