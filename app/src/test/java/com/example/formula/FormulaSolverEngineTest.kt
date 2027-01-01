package com.example.formula

import com.example.data.catalog.AngleUnit
import com.example.data.catalog.CalculationReadiness
import com.example.data.catalog.FormulaCatalog
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaSolveRequest
import com.example.formula.FormulaSolverRegistry
import com.example.formula.SolverValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import kotlin.math.PI
import kotlin.math.abs

class FormulaSolverEngineTest {

    // ==================== Registry & Structural Integrity ====================

    @Test
    fun registryMatchesCatalogWithZeroErrorsAndExactTierCounts() {
        val errors = FormulaSolverRegistry.validateAgainstCatalog()
        assertTrue("Registry/Catalog mismatches:\n${errors.joinToString("\n")}", errors.isEmpty())
        assertEquals(103, FormulaSolverRegistry.executableFormulaIds.size)

        val execByTier = FormulaSolverRegistry.executableFormulaIds
            .map { FormulaSolverRegistry.readinessFor(it) }
            .groupingBy { it }
            .eachCount()
        assertEquals(52, execByTier[CalculationReadiness.DIRECT_NUMERIC])
        assertEquals(37, execByTier[CalculationReadiness.NUMERIC_SPECIAL])
        assertEquals(14, execByTier[CalculationReadiness.STRUCTURED_INPUT])

        // All 36 reference-only formulas must return UnsupportedError
        val refOnly = FormulaCatalog.allFormulas.filter { it.readiness == CalculationReadiness.REFERENCE_ONLY }
        assertEquals(36, refOnly.size)
        refOnly.forEach { entry ->
            assertFalse("${entry.id} should not be executable", FormulaSolverRegistry.isExecutable(entry.id))
            val res = FormulaSolverRegistry.solve(FormulaSolveRequest(formulaId = entry.id, modeId = "default"))
            assertTrue("${entry.id} should return UnsupportedError, got $res", res is FormulaCalculationResult.UnsupportedError)
        }
    }

    @Test
    fun unknownFormulaAndUnknownModeReturnUnsupportedError() {
        val unknownF = FormulaSolverRegistry.solve(FormulaSolveRequest(formulaId = "does_not_exist", modeId = "default"))
        assertTrue(unknownF is FormulaCalculationResult.UnsupportedError)

        val unknownM = FormulaSolverRegistry.solve(FormulaSolveRequest("geo_pythagorean", modeId = "invalid_mode"))
        assertTrue(unknownM is FormulaCalculationResult.UnsupportedError)
    }

    // ==================== Numerical Stability Helper Tests ====================

    @Test
    fun stabilityHelpersBehaveCorrectlyAtBoundaries() {
        // realNthRoot & rationalPower
        assertEquals(-2.0, FormulaMathHelpers.realNthRoot(-8.0, 3), 1e-12)
        assertEquals(4.0, FormulaMathHelpers.rationalPower(-8.0, 2, 3), 1e-12)
        assertEquals(-32.0, FormulaMathHelpers.rationalPower(-8.0, 5, 3), 1e-12)

        // logGamma / binomial / poisson for large n / lambda (> 170)
        val binomLarge = FormulaMathHelpers.binomialPmf(200, 100, 0.5)
        assertTrue("Expected finite positive binom(200,100,0.5), got $binomLarge", binomLarge.isFinite() && binomLarge > 0.05 && binomLarge < 0.06)
        val poissonLarge = FormulaMathHelpers.poissonPmf(150.0, 150)
        assertTrue("Expected finite positive poisson(150,150), got $poissonLarge", poissonLarge.isFinite() && poissonLarge > 0.03 && poissonLarge < 0.035)

        // Welford stats with large offset (no catastrophic cancellation)
        val offsetStats = FormulaMathHelpers.welfordStats(listOf(1e9 + 1.0, 1e9 + 2.0, 1e9 + 3.0))
        assertEquals(1e9 + 2.0, offsetStats.mean, 1e-6)
        assertEquals(1.0, offsetStats.sampleVariance!!, 1e-9)

        // Kahan Heron for thin needle triangle (1e8, 1e8, 2) -> area ≈ 1e8
        val needleArea = FormulaMathHelpers.heronAreaStable(1e8, 1e8, 2.0)
        assertEquals(1e8, needleArea, 1.0)

        // Citardauq quadratic stability (x^2 - 1e8*x + 1 = 0 -> small root ≈ 1e-8)
        val qSol = FormulaMathHelpers.solveQuadraticStable(1.0, -1e8, 1.0) as FormulaMathHelpers.QuadraticSolution.TwoReal
        assertEquals(1e-8, minOf(qSol.x1, qSol.x2), 1e-18)
        assertEquals(1e8, maxOf(qSol.x1, qSol.x2), 1e-2)

        // tan singularities in DEG and RAD
        assertTrue(FormulaMathHelpers.isTanSingular(90.0, AngleUnit.DEG))
        assertTrue(FormulaMathHelpers.isTanSingular(270.0, AngleUnit.DEG))
        assertTrue(FormulaMathHelpers.isTanSingular(PI / 2.0, AngleUnit.RAD))
        assertFalse(FormulaMathHelpers.isTanSingular(45.0, AngleUnit.DEG))

        // Exact BigInteger helpers
        assertEquals(BigInteger.valueOf(6), FormulaMathHelpers.gcdExact(BigInteger.valueOf(48), BigInteger.valueOf(18)))
        assertEquals(BigInteger.valueOf(144), FormulaMathHelpers.lcmExact(BigInteger.valueOf(48), BigInteger.valueOf(18)))
        assertEquals(BigInteger.valueOf(3025), FormulaMathHelpers.sumCubesExact(BigInteger.TEN))
    }

    // ==================== All 103 Executable Solvers (Known Values + Modes) ====================

    @Test
    fun all25CoreMathSolversAndModesWorkAccurately() {
        val tested = mutableSetOf<String>()

        // Arithmetic (7)
        assertScalar("arith_percentage", "solve_percent", mapOf("part" to 25.0, "whole" to 200.0), "percent_p", 12.5); tested += "arith_percentage"
        assertScalar("arith_percentage", "solve_part", mapOf("percent_p" to 12.5, "whole" to 200.0), "part", 25.0)
        assertScalar("arith_percentage", "solve_whole", mapOf("part" to 25.0, "percent_p" to 12.5), "whole", 200.0)
        assertScalar("arith_percent_change", "default", mapOf("new_val" to 120.0, "old_val" to 100.0), "percent_change", 20.0); tested += "arith_percent_change"
        assertScalar("arith_percent_error", "default", mapOf("approx_val" to 9.5, "exact_val" to 10.0), "percent_error", 5.0); tested += "arith_percent_error"
        assertScalar("arith_unit_rate", "default", mapOf("quantity_q" to 150.0, "base_t" to 3.0), "rate_r", 50.0); tested += "arith_unit_rate"
        assertScalar("arith_average_speed", "default", mapOf("v1" to 40.0, "v2" to 60.0), "v_avg", 48.0); tested += "arith_average_speed"
        assertPaired("arith_weighted_avg", "weighted_pairs", listOf(80.0, 90.0) to listOf(1.0, 3.0), "weighted_mean", 87.5); tested += "arith_weighted_avg"
        val gcdRes = solveOk("arith_lcm_gcd", ints = mapOf("int_a" to 12L, "int_b" to 18L)); tested += "arith_lcm_gcd"
        assertEquals(BigInteger.valueOf(6), (gcdRes.output("gcd_out") as SolverValue.ExactInteger).value)
        assertEquals(BigInteger.valueOf(36), (gcdRes.output("lcm_out") as SolverValue.ExactInteger).value)

        // Algebra (6)
        val quadReal = solveOk("alg_quadratic", scalars = mapOf("coeff_a" to 1.0, "coeff_b" to -5.0, "coeff_c" to 6.0)); tested += "alg_quadratic"
        val rootsReal = (quadReal.output("roots_x") as SolverValue.RootSet).roots.map { (it as SolverValue.Scalar).value }.sorted()
        assertEquals(2.0, rootsReal[0], 1e-12); assertEquals(3.0, rootsReal[1], 1e-12)
        val quadComplex = solveOk("alg_quadratic", scalars = mapOf("coeff_a" to 1.0, "coeff_b" to 0.0, "coeff_c" to 4.0))
        val cRoot = (quadComplex.output("roots_x") as SolverValue.RootSet).roots.first() as SolverValue.Complex
        assertEquals(0.0, cRoot.real, 1e-12); assertEquals(2.0, abs(cRoot.imaginary), 1e-12)
        val quadLinear = solveOk("alg_quadratic", scalars = mapOf("coeff_a" to 0.0, "coeff_b" to 2.0, "coeff_c" to -6.0))
        assertTrue(quadLinear.warnings.isNotEmpty())

        assertScalar("alg_discriminant", "default", mapOf("coeff_a" to 1.0, "coeff_b" to 4.0, "coeff_c" to 4.0), "delta", 0.0); tested += "alg_discriminant"
        val vieta = solveOk("alg_vieta", scalars = mapOf("coeff_a" to 2.0, "coeff_b" to -10.0, "coeff_c" to 12.0)); tested += "alg_vieta"
        assertEquals(5.0, (vieta.output("root_sum") as SolverValue.Scalar).value, 1e-12)
        assertEquals(6.0, (vieta.output("root_product") as SolverValue.Scalar).value, 1e-12)
        val rad = solveOk("alg_radical_rule", scalars = mapOf("base_a" to -8.0), ints = mapOf("exp_m" to 2L, "root_n" to 3L)); tested += "alg_radical_rule"
        assertEquals(4.0, (rad.output("radical_result") as SolverValue.Scalar).value, 1e-12)
        assertScalar("alg_det_2x2", "default", mapOf("mat_a" to 3.0, "mat_b" to 8.0, "mat_c" to 4.0, "mat_d" to 6.0), "det_out", -14.0); tested += "alg_det_2x2"
        val cramer = solveOk("alg_cramer_2x2", scalars = mapOf("sys_a" to 2.0, "sys_b" to 1.0, "sys_e" to 5.0, "sys_c" to 1.0, "sys_d" to -1.0, "sys_f" to 1.0)); tested += "alg_cramer_2x2"
        assertEquals(2.0, (cramer.output("sol_x") as SolverValue.Scalar).value, 1e-12)
        assertEquals(1.0, (cramer.output("sol_y") as SolverValue.Scalar).value, 1e-12)
        assertDomainError("alg_cramer_2x2", scalars = mapOf("sys_a" to 1.0, "sys_b" to 2.0, "sys_e" to 3.0, "sys_c" to 2.0, "sys_d" to 4.0, "sys_f" to 6.0))

        // Logarithms (3)
        assertScalar("alg_log_base", "default", mapOf("log_x" to 8.0, "log_b" to 2.0), "log_y", 3.0); tested += "alg_log_base"
        assertScalar("log_exp_growth", "default", mapOf("n_0" to 100.0, "rate_k" to 0.0, "time_t" to 5.0), "n_t", 100.0); tested += "log_exp_growth"
        assertScalar("log_half_life", "default", mapOf("n_0" to 80.0, "elapsed_t" to 6.0, "half_life_T" to 2.0), "n_t", 10.0); tested += "log_half_life"

        // Sequences & Series (9)
        assertScalar("seq_arith_nth", "default", mapOf("term_a1" to 2.0, "diff_d" to 3.0), "term_an", 14.0, ints = mapOf("count_n" to 5L)); tested += "seq_arith_nth"
        assertScalar("alg_arith_series", "from_last_term", mapOf("term_a1" to 1.0, "term_an" to 10.0), "sum_sn", 55.0, ints = mapOf("count_n" to 10L)); tested += "alg_arith_series"
        assertScalar("alg_arith_series", "from_difference", mapOf("term_a1" to 1.0, "diff_d" to 1.0), "sum_sn", 55.0, ints = mapOf("count_n" to 10L))
        assertScalar("seq_geom_nth", "default", mapOf("term_a1" to 3.0, "ratio_r" to 2.0), "term_an", 24.0, ints = mapOf("count_n" to 4L)); tested += "seq_geom_nth"
        assertScalar("alg_geom_series", "default", mapOf("term_a1" to 5.0, "ratio_r" to 1.0), "sum_sn", 20.0, ints = mapOf("count_n" to 4L)); tested += "alg_geom_series"
        assertScalar("alg_geom_series", "default", mapOf("term_a1" to 1.0, "ratio_r" to 2.0), "sum_sn", 15.0, ints = mapOf("count_n" to 4L))
        assertScalar("seq_geom_infinite", "default", mapOf("term_a1" to 1.0, "ratio_r" to 0.5), "sum_inf", 2.0); tested += "seq_geom_infinite"
        assertDomainError("seq_geom_infinite", scalars = mapOf("term_a1" to 1.0, "ratio_r" to 1.0))
        assertScalar("seq_harmonic_mean", "default", mapOf("num_a" to 4.0, "num_b" to 6.0), "harmonic_h", 4.8); tested += "seq_harmonic_mean"
        assertEquals(BigInteger.valueOf(55), (solveOk("seq_sum_natural", ints = mapOf("count_n" to 10L)).output("sum_out") as SolverValue.ExactInteger).value); tested += "seq_sum_natural"
        assertEquals(BigInteger.valueOf(385), (solveOk("seq_sum_squares", ints = mapOf("count_n" to 10L)).output("sum_out") as SolverValue.ExactInteger).value); tested += "seq_sum_squares"
        assertEquals(BigInteger.valueOf(3025), (solveOk("seq_sum_cubes", ints = mapOf("count_n" to 10L)).output("sum_out") as SolverValue.ExactInteger).value); tested += "seq_sum_cubes"

        assertEquals(25, tested.size)
    }

    @Test
    fun all36GeometryMensurationTrigCoordSolversWorkAccurately() {
        val tested = mutableSetOf<String>()

        // Geometry (13)
        assertScalar("geo_pythagorean", "solve_hypotenuse", mapOf("leg_a" to 3.0, "leg_b" to 4.0), "hyp_c", 5.0); tested += "geo_pythagorean"
        assertScalar("geo_pythagorean", "solve_leg_a", mapOf("hyp_c" to 5.0, "leg_b" to 4.0), "leg_a", 3.0)
        assertScalar("geo_pythagorean", "solve_leg_b", mapOf("hyp_c" to 5.0, "leg_a" to 3.0), "leg_b", 4.0)
        assertScalar("geo_triangle_area", "default", mapOf("base_b" to 10.0, "height_h" to 6.0), "area_a", 30.0); tested += "geo_triangle_area"
        assertScalar("geo_heron", "default", mapOf("side_a" to 3.0, "side_b" to 4.0, "side_c" to 5.0), "area_a", 6.0); tested += "geo_heron"
        assertScalar("geo_equilateral_area", "default", mapOf("side_a" to 2.0), "area_A", kotlin.math.sqrt(3.0)); tested += "geo_equilateral_area"
        assertScalar("geo_rectangle_area", "default", mapOf("length_l" to 4.0, "width_w" to 5.0), "area_a", 20.0); tested += "geo_rectangle_area"
        assertScalar("geo_parallelogram_area", "default", mapOf("base_b" to 7.0, "height_h" to 3.0), "area_a", 21.0); tested += "geo_parallelogram_area"
        assertScalar("geo_trapezoid_area", "default", mapOf("base_a" to 4.0, "base_b" to 6.0, "height_h" to 5.0), "area_a", 25.0); tested += "geo_trapezoid_area"
        assertScalar("geo_rhombus_area", "default", mapOf("diag_d1" to 6.0, "diag_d2" to 8.0), "area_a", 24.0); tested += "geo_rhombus_area"
        assertScalar("geo_circle_area", "default", mapOf("radius_r" to 2.0), "area_a", 4.0 * PI); tested += "geo_circle_area"
        assertScalar("geo_circle_circumference", "default", mapOf("radius_r" to 3.0), "circ_c", 6.0 * PI); tested += "geo_circle_circumference"
        assertScalar("geo_sector_area", "default", mapOf("radius_r" to 2.0, "angle_theta" to 90.0), "area_a", PI, angleUnit = AngleUnit.DEG); tested += "geo_sector_area"
        assertScalar("geo_arc_length", "default", mapOf("radius_r" to 2.0, "angle_theta" to PI / 2.0), "arc_l", PI, angleUnit = AngleUnit.RAD); tested += "geo_arc_length"
        assertScalar("geo_polygon_angles", "default", emptyMap(), "sum_s", 540.0, ints = mapOf("sides_n" to 5L)); tested += "geo_polygon_angles"

        // Mensuration (11)
        assertScalar("men_cube_volume_sa", "default", mapOf("edge_a" to 3.0), "volume_v", 27.0); tested += "men_cube_volume_sa"
        assertScalar("men_cuboid_volume_sa", "default", mapOf("length_l" to 2.0, "width_w" to 3.0, "height_h" to 4.0), "volume_v", 24.0); tested += "men_cuboid_volume_sa"
        assertScalar("geo_cylinder_volume", "default", mapOf("radius_r" to 2.0, "height_h" to 5.0), "volume_v", 20.0 * PI); tested += "geo_cylinder_volume"
        assertScalar("men_cylinder_sa", "default", mapOf("radius_r" to 2.0, "height_h" to 3.0), "surface_sa", 20.0 * PI); tested += "men_cylinder_sa"
        assertScalar("men_cone_volume", "default", mapOf("radius_r" to 3.0, "height_h" to 4.0), "volume_v", 12.0 * PI); tested += "men_cone_volume"
        assertScalar("men_cone_sa", "from_height", mapOf("radius_r" to 3.0, "height_h" to 4.0), "slant_l", 5.0); tested += "men_cone_sa"
        assertScalar("men_cone_sa", "from_slant", mapOf("radius_r" to 3.0, "slant_l" to 5.0), "surface_sa", 24.0 * PI)
        assertScalar("geo_sphere_volume", "default", mapOf("radius_r" to 3.0), "volume_v", 36.0 * PI); tested += "geo_sphere_volume"
        assertScalar("men_sphere_sa", "default", mapOf("radius_r" to 2.0), "surface_sa", 16.0 * PI); tested += "men_sphere_sa"
        assertScalar("men_hemisphere_volume_sa", "default", mapOf("radius_r" to 3.0), "surface_tsa", 27.0 * PI); tested += "men_hemisphere_volume_sa"
        assertScalar("men_pyramid_volume", "default", mapOf("base_area_b" to 9.0, "height_h" to 4.0), "volume_v", 12.0); tested += "men_pyramid_volume"
        assertScalar("men_frustum_volume", "default", mapOf("height_h" to 3.0, "radius_R" to 2.0, "radius_r" to 1.0), "volume_v", 7.0 * PI); tested += "men_frustum_volume"

        // Trigonometry (6)
        assertScalar("trig_law_sines", "find_side", mapOf("side_a" to 10.0, "angle_A" to 30.0, "angle_B" to 90.0), "side_b", 20.0, angleUnit = AngleUnit.DEG); tested += "trig_law_sines"
        val ssaAmbig = solveOk("trig_law_sines", "ssa_ambiguous", scalars = mapOf("side_a" to 7.0, "side_b" to 10.0, "angle_A" to 30.0), angleUnit = AngleUnit.DEG)
        assertEquals(2, (ssaAmbig.output("angle_B") as SolverValue.RootSet).roots.size)
        assertScalar("trig_law_cosines", "sas_find_side", mapOf("side_a" to 3.0, "side_b" to 4.0, "angle_C" to 90.0), "side_c", 5.0, angleUnit = AngleUnit.DEG); tested += "trig_law_cosines"
        assertScalar("trig_law_cosines", "sss_find_angle", mapOf("side_a" to 3.0, "side_b" to 4.0, "side_c" to 5.0), "angle_C", 90.0, angleUnit = AngleUnit.DEG)
        assertScalar("trig_triangle_sas_area", "default", mapOf("side_a" to 4.0, "side_b" to 5.0, "angle_C" to 30.0), "area_a", 5.0, angleUnit = AngleUnit.DEG); tested += "trig_triangle_sas_area"
        assertScalar("trig_tan_sum", "default", mapOf("angle_alpha" to 0.0, "angle_beta" to 45.0), "tan_sum_out", 1.0, angleUnit = AngleUnit.DEG); tested += "trig_tan_sum"
        assertDomainError("trig_tan_sum", scalars = mapOf("angle_alpha" to 45.0, "angle_beta" to 45.0), angleUnit = AngleUnit.DEG)
        assertScalar("trig_double_sin", "default", mapOf("angle_theta" to 45.0), "sin_2theta_out", 1.0, angleUnit = AngleUnit.DEG); tested += "trig_double_sin"
        assertScalar("trig_deg_rad", "deg_to_rad", mapOf("theta_deg" to 180.0), "theta_rad", PI); tested += "trig_deg_rad"
        assertScalar("trig_deg_rad", "rad_to_deg", mapOf("theta_rad" to PI), "theta_deg", 180.0)

        // Coordinate Geometry (6)
        assertScalar("coord_distance", "default", mapOf("x1" to 0.0, "y1" to 0.0, "x2" to 3.0, "y2" to 4.0), "dist_d", 5.0); tested += "coord_distance"
        assertScalar("coord_distance_3d", "default", mapOf("x1" to 0.0, "y1" to 0.0, "z1" to 0.0, "x2" to 1.0, "y2" to 2.0, "z2" to 2.0), "dist_d", 3.0); tested += "coord_distance_3d"
        val mid = solveOk("coord_midpoint", scalars = mapOf("x1" to 0.0, "y1" to 2.0, "x2" to 4.0, "y2" to 6.0)); tested += "coord_midpoint"
        assertEquals(SolverValue.Point2D(2.0, 4.0), mid.output("midpoint_m"))
        val sec = solveOk("coord_section", scalars = mapOf("x1" to 0.0, "y1" to 0.0, "x2" to 3.0, "y2" to 6.0, "ratio_m" to 1.0, "ratio_n" to 2.0)); tested += "coord_section"
        val secPt = sec.output("point_p") as SolverValue.Point2D
        assertEquals(1.0, secPt.x, 1e-12); assertEquals(2.0, secPt.y, 1e-12)
        assertScalar("coord_slope", "default", mapOf("x1" to 1.0, "y1" to 2.0, "x2" to 3.0, "y2" to 6.0), "slope_m", 2.0); tested += "coord_slope"
        assertDomainError("coord_slope", scalars = mapOf("x1" to 2.0, "y1" to 1.0, "x2" to 2.0, "y2" to 5.0))
        assertScalar("coord_point_line_dist", "default", mapOf("x0" to 0.0, "y0" to 0.0, "line_a" to 3.0, "line_b" to 4.0, "line_c" to -10.0), "dist_d", 2.0); tested += "coord_point_line_dist"

        assertEquals(36, tested.size)
    }

    @Test
    fun all42AdvancedAndAppliedSolversWorkAccurately() {
        val tested = mutableSetOf<String>()

        // Statistics (9)
        assertList("prob_mean", "data_x", listOf(2.0, 4.0, 6.0), "mean_x", 4.0); tested += "prob_mean"
        assertList("stat_pop_variance", "data_x", listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0), "pop_var", 4.0); tested += "stat_pop_variance"
        assertList("stat_sample_variance", "data_x", listOf(2.0, 4.0, 6.0), "sample_var", 4.0); tested += "stat_sample_variance"
        assertList("prob_std_dev", "data_x", listOf(2.0, 4.0, 6.0), "sample_sd", 2.0); tested += "prob_std_dev"
        assertScalar("stat_z_score", "default", mapOf("obs_x" to 12.0, "mean_mu" to 10.0, "std_sigma" to 2.0), "z_score", 1.0); tested += "stat_z_score"
        assertScalar("stat_coeff_variation", "default", mapOf("std_s" to 5.0, "mean_x" to 20.0), "cv_pct", 25.0); tested += "stat_coeff_variation"
        assertScalar("stat_iqr", "default", mapOf("q1" to 10.0, "q3" to 20.0), "iqr_out", 10.0); tested += "stat_iqr"
        assertPaired("stat_pearson_r", "xy_pairs", listOf(1.0, 2.0, 3.0) to listOf(2.0, 4.0, 6.0), "corr_r", 1.0); tested += "stat_pearson_r"
        val reg = solveOk("stat_linear_regression", pairedLists = mapOf("xy_pairs" to (listOf(1.0, 2.0, 3.0) to listOf(3.0, 5.0, 7.0))), scalars = mapOf("predict_x" to 4.0)); tested += "stat_linear_regression"
        assertEquals(2.0, (reg.output("slope_b1") as SolverValue.Scalar).value, 1e-12)
        assertEquals(1.0, (reg.output("intercept_b0") as SolverValue.Scalar).value, 1e-12)
        assertEquals(9.0, (reg.output("y_hat") as SolverValue.Scalar).value, 1e-12)

        // Probability (10)
        assertScalar("prob_classical", "default", emptyMap(), "p_a", 0.25, ints = mapOf("n_a" to 1L, "n_s" to 4L)); tested += "prob_classical"
        assertScalar("prob_complement", "default", mapOf("p_a" to 0.35), "p_not_a", 0.65); tested += "prob_complement"
        assertScalar("prob_addition", "default", mapOf("p_a" to 0.6, "p_b" to 0.5, "p_a_intersect_b" to 0.2), "p_a_union_b", 0.9); tested += "prob_addition"
        assertDomainError("prob_addition", scalars = mapOf("p_a" to 0.8, "p_b" to 0.8, "p_a_intersect_b" to 0.1)) // violates Fréchet bound
        assertScalar("prob_conditional", "default", mapOf("p_a_intersect_b" to 0.2, "p_b" to 0.5), "p_a_given_b", 0.4); tested += "prob_conditional"
        assertScalar("prob_bayes", "default", mapOf("p_b_given_a" to 0.9, "p_a" to 0.1, "p_b" to 0.3), "p_a_given_b", 0.3); tested += "prob_bayes"
        assertEquals(BigInteger.valueOf(60), (solveOk("prob_permutations", ints = mapOf("count_n" to 5L, "count_r" to 3L)).output("perm_out") as SolverValue.ExactInteger).value); tested += "prob_permutations"
        assertEquals(BigInteger.valueOf(10), (solveOk("prob_combinations", ints = mapOf("count_n" to 5L, "count_r" to 3L)).output("comb_out") as SolverValue.ExactInteger).value); tested += "prob_combinations"
        assertPaired("prob_expected_value", "xp_pairs", listOf(1.0, 2.0, 3.0) to listOf(0.2, 0.5, 0.3), "expected_x", 2.1); tested += "prob_expected_value"
        assertScalar("prob_binomial_dist", "default", mapOf("prob_p" to 0.5), "pmf_out", 0.375, ints = mapOf("trials_n" to 4L, "successes_k" to 2L)); tested += "prob_binomial_dist"
        assertScalar("prob_poisson_dist", "default", mapOf("lambda" to 2.0), "pmf_out", 2.0 * kotlin.math.exp(-2.0), ints = mapOf("events_k" to 1L)); tested += "prob_poisson_dist"

        // Commercial Math (9)
        assertScalar("fin_simple_interest", "default", mapOf("principal_p" to 1000.0, "rate_r_pct" to 5.0, "time_t" to 2.0), "interest_i", 100.0); tested += "fin_simple_interest"
        assertScalar("fin_compound_interest", "default", mapOf("principal_p" to 1000.0, "rate_r_pct" to 10.0, "time_t" to 2.0), "amount_a", 1210.0, ints = mapOf("periods_n" to 1L)); tested += "fin_compound_interest"
        assertScalar("fin_continuous_compound", "default", mapOf("principal_p" to 100.0, "rate_r_pct" to 0.0, "time_t" to 5.0), "amount_a", 100.0); tested += "fin_continuous_compound"
        assertScalar("fin_profit_loss_pct", "default", mapOf("selling_price" to 125.0, "cost_price" to 100.0), "profit_pct", 25.0); tested += "fin_profit_loss_pct"
        assertScalar("fin_gross_margin", "default", mapOf("revenue" to 200.0, "cost" to 120.0), "margin_pct", 40.0); tested += "fin_gross_margin"
        assertScalar("fin_discount", "default", mapOf("marked_price" to 100.0, "discount_pct" to 20.0), "sale_price", 80.0); tested += "fin_discount"
        assertScalar("fin_cagr", "default", mapOf("ending_val" to 400.0, "beginning_val" to 100.0, "years_n" to 2.0), "cagr_pct", 100.0); tested += "fin_cagr"
        assertScalar("fin_emi", "default", mapOf("principal_p" to 1200.0, "rate_r_pct" to 0.0), "emi_out", 100.0, ints = mapOf("periods_n" to 12L)); tested += "fin_emi"
        assertScalar("fin_emi", "default", mapOf("principal_p" to 100000.0, "rate_r_pct" to 1.0), "emi_out", 8884.878868, ints = mapOf("periods_n" to 12L), tol = 1e-4)
        assertScalar("fin_present_value", "default", mapOf("fv_in" to 121.0, "rate_r_pct" to 10.0, "periods_n" to 2.0), "pv_out", 100.0); tested += "fin_present_value"

        // Physics (14)
        assertScalar("phys_kinematics_v", "default", mapOf("vel_v0" to 2.0, "accel_a" to 3.0, "time_t" to 4.0), "vel_v", 14.0); tested += "phys_kinematics_v"
        assertScalar("phys_kinematics", "default", mapOf("vel_v0" to 0.0, "accel_a" to 2.0, "time_t" to 3.0), "disp_s", 9.0); tested += "phys_kinematics"
        val kv2 = solveOk("phys_kinematics_v2", scalars = mapOf("vel_v0" to 0.0, "accel_a" to 2.0, "disp_s" to 4.0)); tested += "phys_kinematics_v2"
        assertEquals(2, (kv2.output("vel_v") as SolverValue.RootSet).roots.size)
        assertScalar("phys_newton2", "default", mapOf("mass_m" to 5.0, "accel_a" to 4.0), "force_f", 20.0); tested += "phys_newton2"
        assertScalar("phys_momentum", "default", mapOf("mass_m" to 3.0, "vel_v" to 7.0), "momentum_p", 21.0); tested += "phys_momentum"
        assertScalar("phys_work", "default", mapOf("force_f" to 10.0, "disp_d" to 5.0, "angle_theta" to 60.0), "work_w", 25.0, angleUnit = AngleUnit.DEG); tested += "phys_work"
        assertScalar("phys_kinetic", "default", mapOf("mass_m" to 2.0, "speed_v" to 5.0), "kinetic_e", 25.0); tested += "phys_kinetic"
        assertScalar("phys_potential", "default", mapOf("mass_m" to 2.0, "height_h" to 10.0), "potential_e", 2.0 * FormulaMathHelpers.STANDARD_GRAVITY * 10.0); tested += "phys_potential"
        assertScalar("phys_power", "work_over_time", mapOf("work_w" to 100.0, "time_t" to 4.0), "power_p", 25.0); tested += "phys_power"
        assertScalar("phys_power", "force_times_velocity", mapOf("force_f" to 5.0, "vel_v" to 6.0), "power_p", 30.0)
        assertScalar("phys_gravitation", "default", mapOf("mass_m1" to 1.0, "mass_m2" to 1.0, "dist_r" to 1.0), "force_f", FormulaMathHelpers.GRAVITATIONAL_CONSTANT, tol = 1e-20); tested += "phys_gravitation"
        assertScalar("phys_density", "default", mapOf("mass_m" to 10.0, "volume_v" to 2.0), "density_rho", 5.0); tested += "phys_density"
        assertScalar("phys_ohm", "solve_voltage", mapOf("current_i" to 2.0, "resistance_r" to 5.0), "voltage_v", 10.0); tested += "phys_ohm"
        assertScalar("phys_ohm", "solve_current", mapOf("voltage_v" to 10.0, "resistance_r" to 5.0), "current_i", 2.0)
        assertScalar("phys_ohm", "solve_resistance", mapOf("voltage_v" to 10.0, "current_i" to 2.0), "resistance_r", 5.0)
        assertScalar("phys_electric_power", "vi", mapOf("voltage_v" to 12.0, "current_i" to 2.0), "power_p", 24.0); tested += "phys_electric_power"
        assertScalar("phys_electric_power", "i2r", mapOf("current_i" to 2.0, "resistance_r" to 6.0), "power_p", 24.0)
        assertScalar("phys_electric_power", "v2r", mapOf("voltage_v" to 12.0, "resistance_r" to 6.0), "power_p", 24.0)
        assertScalar("phys_wave", "default", mapOf("freq_f" to 50.0, "wavelength_lambda" to 2.0), "vel_v", 100.0); tested += "phys_wave"

        assertEquals(42, tested.size)
    }

    @Test
    fun unitConversionBetweenInputsAndOutputsMatchesSI() {
        // 300 cm = 3 m, 4000 mm = 4 m -> hypotenuse = 5 m = 500 cm
        val res = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "geo_pythagorean",
                modeId = "solve_hypotenuse",
                scalars = mapOf("leg_a" to 300.0, "leg_b" to 4000.0),
                inputUnits = mapOf("leg_a" to "cm", "leg_b" to "mm"),
                outputUnits = mapOf("hyp_c" to "cm")
            )
        ) as FormulaCalculationResult.Success
        val hyp = res.output("hyp_c") as SolverValue.Scalar
        assertEquals(500.0, hyp.value, 1e-6)
        assertEquals("cm", res.outputs.first().unit)

        // Volume conversion check: cube with edge 100 cm = 1 m -> volume = 1 m³ = 1000 L
        val volRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "men_cube_volume_sa",
                modeId = "default",
                scalars = mapOf("edge_a" to 100.0),
                inputUnits = mapOf("edge_a" to "cm"),
                outputUnits = mapOf("volume_v" to "l")
            )
        ) as FormulaCalculationResult.Success
        val vol = volRes.output("volume_v") as SolverValue.Scalar
        assertEquals(1000.0, vol.value, 1e-6)
    }

    @Test
    fun compoundAndPhysicsUnitConversionsMatchSI() {
        // Force: 2000 g (2 kg) * 1 g0 (9.80665 m/s^2) = 19.6133 N = 0.0196133 kN
        val fRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_newton2",
                modeId = "default",
                scalars = mapOf("mass_m" to 2000.0, "accel_a" to 1.0),
                inputUnits = mapOf("mass_m" to "g", "accel_a" to "g0"),
                outputUnits = mapOf("force_f" to "kN")
            )
        ) as FormulaCalculationResult.Success
        assertEquals(2.0 * FormulaMathHelpers.STANDARD_GRAVITY / 1000.0, (fRes.output("force_f") as SolverValue.Scalar).value, 1e-9)
        assertEquals("kN", fRes.outputs.first().unit)

        // Work/Energy: 1 kN * 2 km * cos(0) = 2 MJ
        val wRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_work",
                modeId = "default",
                scalars = mapOf("force_f" to 1.0, "disp_d" to 2.0, "angle_theta" to 0.0),
                inputUnits = mapOf("force_f" to "kN", "disp_d" to "km"),
                outputUnits = mapOf("work_w" to "MJ"),
                angleUnit = AngleUnit.DEG
            )
        ) as FormulaCalculationResult.Success
        assertEquals(2.0, (wRes.output("work_w") as SolverValue.Scalar).value, 1e-9)
        assertEquals("MJ", wRes.outputs.first().unit)

        // Power: 3.6 MJ / 1 h = 1000 W = 1 kW
        val pRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_power",
                modeId = "work_over_time",
                scalars = mapOf("work_w" to 3.6, "time_t" to 1.0),
                inputUnits = mapOf("work_w" to "MJ", "time_t" to "h"),
                outputUnits = mapOf("power_p" to "kW")
            )
        ) as FormulaCalculationResult.Success
        assertEquals(1.0, (pRes.output("power_p") as SolverValue.Scalar).value, 1e-9)
        assertEquals("kW", pRes.outputs.first().unit)

        // Density: 1000 g / 1 l = 1000 kg/m^3 = 1 g/cm^3
        val dRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_density",
                modeId = "default",
                scalars = mapOf("mass_m" to 1000.0, "volume_v" to 1.0),
                inputUnits = mapOf("mass_m" to "g", "volume_v" to "l"),
                outputUnits = mapOf("density_rho" to "g_cm3")
            )
        ) as FormulaCalculationResult.Success
        assertEquals(1.0, (dRes.output("density_rho") as SolverValue.Scalar).value, 1e-9)
        assertEquals("g/cm³", dRes.outputs.first().unit)

        // Electrical (Ohm's Law): 500 mA * 2 kohm = 1000 V = 1 kV
        val vRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_ohm",
                modeId = "solve_voltage",
                scalars = mapOf("current_i" to 500.0, "resistance_r" to 2.0),
                inputUnits = mapOf("current_i" to "mA", "resistance_r" to "kohm"),
                outputUnits = mapOf("voltage_v" to "kV")
            )
        ) as FormulaCalculationResult.Success
        assertEquals(1.0, (vRes.output("voltage_v") as SolverValue.Scalar).value, 1e-9)
        assertEquals("kV", vRes.outputs.first().unit)

        // Wave speed: 1 MHz * 300 m = 3e8 m/s
        val waveRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_wave",
                modeId = "default",
                scalars = mapOf("freq_f" to 1.0, "wavelength_lambda" to 300.0),
                inputUnits = mapOf("freq_f" to "MHz", "wavelength_lambda" to "m"),
                outputUnits = mapOf("vel_v" to "kph")
            )
        ) as FormulaCalculationResult.Success
        assertEquals(3e8 * 3.6, (waveRes.output("vel_v") as SolverValue.Scalar).value, 1e-1)
        assertEquals("km/h", waveRes.outputs.first().unit)

        // Momentum: converts inputs (1000 g * 36 km/h) -> 10 kg·m/s (compound output kept canonical)
        val momRes = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_momentum",
                modeId = "default",
                scalars = mapOf("mass_m" to 1000.0, "vel_v" to 36.0),
                inputUnits = mapOf("mass_m" to "g", "vel_v" to "kph")
            )
        ) as FormulaCalculationResult.Success
        assertEquals(10.0, (momRes.output("momentum_p") as SolverValue.Scalar).value, 1e-9)
        assertEquals("kg·m/s", momRes.outputs.first().unit)

        // Kinematics v2 ± RootSet respects output unit conversion (v0=0, a=5 m/s^2, s=10 m -> ±10 m/s = ±36 km/h)
        val kv2Kph = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = "phys_kinematics_v2",
                modeId = "default",
                scalars = mapOf("vel_v0" to 0.0, "accel_a" to 5.0, "disp_s" to 10.0),
                outputUnits = mapOf("vel_v" to "kph")
            )
        ) as FormulaCalculationResult.Success
        val rootSet = kv2Kph.output("vel_v") as SolverValue.RootSet
        val vals = rootSet.roots.map { (it as SolverValue.Scalar).value }.sorted()
        assertEquals(-36.0, vals[0], 1e-9)
        assertEquals(36.0, vals[1], 1e-9)
        assertEquals("km/h", kv2Kph.outputs.first().unit)
    }

    @Test
    fun boundaryAndDomainConstraintValidationAcrossAllCategories() {
        // Arithmetic (single-field zero/non-positive -> ValidationError with fieldId)
        assertRejected("arith_percentage", "solve_percent", mapOf("part" to 5.0, "whole" to 0.0))
        assertRejected("arith_percent_change", scalars = mapOf("new_val" to 10.0, "old_val" to 0.0))
        assertRejected("arith_percent_error", scalars = mapOf("approx_val" to 10.0, "exact_val" to 0.0))
        assertRejected("arith_unit_rate", scalars = mapOf("quantity_q" to 10.0, "base_t" to 0.0))
        assertRejected("arith_average_speed", scalars = mapOf("v1" to 0.0, "v2" to 50.0))

        // Algebra
        assertDomainError("alg_quadratic", scalars = mapOf("coeff_a" to 0.0, "coeff_b" to 0.0, "coeff_c" to 0.0))
        assertDomainError("alg_quadratic", scalars = mapOf("coeff_a" to 0.0, "coeff_b" to 0.0, "coeff_c" to 5.0))
        assertRejected("alg_discriminant", scalars = mapOf("coeff_a" to 0.0, "coeff_b" to 1.0, "coeff_c" to 1.0))
        assertDomainError("alg_cramer_2x2", scalars = mapOf("sys_a" to 1.0, "sys_b" to 2.0, "sys_e" to 3.0, "sys_c" to 2.0, "sys_d" to 4.0, "sys_f" to 5.0))
        assertDomainError("alg_radical_rule", scalars = mapOf("base_a" to 0.0), ints = mapOf("exp_m" to -1L, "root_n" to 2L))
        assertDomainError("alg_radical_rule", scalars = mapOf("base_a" to 0.0), ints = mapOf("exp_m" to 0L, "root_n" to 1L))
        assertDomainError("alg_radical_rule", scalars = mapOf("base_a" to -4.0), ints = mapOf("exp_m" to 1L, "root_n" to 2L))

        // Logarithms & Sequences
        assertDomainError("alg_log_base", scalars = mapOf("log_x" to 10.0, "log_b" to 1.0))
        assertRejected("alg_log_base", scalars = mapOf("log_x" to -1.0, "log_b" to 2.0))
        assertDomainError("seq_geom_infinite", scalars = mapOf("term_a1" to 1.0, "ratio_r" to -1.0))
        assertDomainError("seq_harmonic_mean", scalars = mapOf("num_a" to 5.0, "num_b" to -5.0))

        // Geometry & Mensuration
        assertDomainError("geo_pythagorean", "solve_leg_a", mapOf("hyp_c" to 4.0, "leg_b" to 4.0))
        assertDomainError("geo_pythagorean", "solve_leg_b", mapOf("hyp_c" to 3.0, "leg_a" to 5.0))
        assertDomainError("geo_heron", scalars = mapOf("side_a" to 1.0, "side_b" to 2.0, "side_c" to 3.0))
        assertDomainError("men_cone_sa", "from_slant", mapOf("radius_r" to 5.0, "slant_l" to 4.0))
        val polyErr = FormulaSolverRegistry.solve(FormulaSolveRequest("geo_polygon_angles", modeId = "default", integers = mapOf("sides_n" to 2L)))
        assertTrue("Expected ValidationError for n=2 polygon, got $polyErr", polyErr is FormulaCalculationResult.ValidationError)
        val frustumWarn = solveOk("men_frustum_volume", scalars = mapOf("height_h" to 3.0, "radius_R" to 1.0, "radius_r" to 2.0))
        assertTrue("Expected warning when r > R on frustum", frustumWarn.warnings.isNotEmpty())
        assertEquals(7.0 * PI, (frustumWarn.output("volume_v") as SolverValue.Scalar).value, 1e-9)

        // Trigonometry & Coordinate Geometry
        assertDomainError("trig_law_sines", "find_side", mapOf("side_a" to 10.0, "angle_A" to 100.0, "angle_B" to 90.0), AngleUnit.DEG)
        assertDomainError("trig_law_sines", "ssa_ambiguous", mapOf("side_a" to 2.0, "side_b" to 10.0, "angle_A" to 30.0), AngleUnit.DEG)
        assertDomainError("trig_law_sines", "ssa_ambiguous", mapOf("side_a" to 10.0, "side_b" to 10.0, "angle_A" to 120.0), AngleUnit.DEG)
        val ssaOne = solveOk("trig_law_sines", "ssa_ambiguous", scalars = mapOf("side_a" to 10.0, "side_b" to 5.0, "angle_A" to 30.0), angleUnit = AngleUnit.DEG)
        assertTrue(ssaOne.output("angle_B") is SolverValue.Scalar)
        val ssaRad = solveOk("trig_law_sines", "ssa_ambiguous", scalars = mapOf("side_a" to 7.0, "side_b" to 10.0, "angle_A" to PI / 6.0), angleUnit = AngleUnit.RAD)
        assertEquals(2, (ssaRad.output("angle_B") as SolverValue.RootSet).roots.size)
        assertDomainError("trig_law_cosines", "sss_find_angle", mapOf("side_a" to 1.0, "side_b" to 2.0, "side_c" to 10.0), AngleUnit.DEG)
        assertDomainError("trig_tan_sum", scalars = mapOf("angle_alpha" to PI / 4.0, "angle_beta" to PI / 4.0), angleUnit = AngleUnit.RAD)
        assertDomainError("coord_point_line_dist", scalars = mapOf("x0" to 1.0, "y0" to 2.0, "line_a" to 0.0, "line_b" to 0.0, "line_c" to 5.0))

        // Statistics & Probability
        assertDomainError("stat_iqr", scalars = mapOf("q1" to 25.0, "q3" to 15.0))
        val pearsonConst = FormulaSolverRegistry.solve(
            FormulaSolveRequest("stat_pearson_r", "default", pairedLists = mapOf("xy_pairs" to (listOf(2.0, 2.0, 2.0) to listOf(1.0, 2.0, 3.0))))
        )
        assertTrue(pearsonConst is FormulaCalculationResult.DomainError)
        val regConstX = FormulaSolverRegistry.solve(
            FormulaSolveRequest("stat_linear_regression", "default", pairedLists = mapOf("xy_pairs" to (listOf(5.0, 5.0) to listOf(1.0, 2.0))))
        )
        assertTrue(regConstX is FormulaCalculationResult.DomainError)
        val classicalErr = FormulaSolverRegistry.solve(
            FormulaSolveRequest("prob_classical", "default", integers = mapOf("n_a" to 5L, "n_s" to 4L))
        )
        assertTrue(classicalErr is FormulaCalculationResult.DomainError)
        assertDomainError("prob_conditional", scalars = mapOf("p_a_intersect_b" to 0.6, "p_b" to 0.4))
        assertDomainError("prob_conditional", scalars = mapOf("p_a_intersect_b" to 0.0, "p_b" to 0.0))
        assertDomainError("prob_bayes", scalars = mapOf("p_b_given_a" to 0.9, "p_a" to 0.5, "p_b" to 0.2))
        val evBadSum = FormulaSolverRegistry.solve(
            FormulaSolveRequest("prob_expected_value", "default", pairedLists = mapOf("xp_pairs" to (listOf(1.0, 2.0) to listOf(0.3, 0.3))))
        )
        assertTrue(evBadSum is FormulaCalculationResult.DomainError)

        // Commercial Math & Physics
        assertDomainError("fin_compound_interest", scalars = mapOf("principal_p" to 100.0, "rate_r_pct" to -200.0, "time_t" to 1.0), ints = mapOf("periods_n" to 1L))
        assertDomainError("fin_present_value", scalars = mapOf("fv_in" to 100.0, "rate_r_pct" to -100.0, "periods_n" to 1.0))
        assertRejected("phys_ohm", "solve_current", mapOf("voltage_v" to 5.0, "resistance_r" to 0.0))
        assertDomainError("phys_ohm", "solve_resistance", mapOf("voltage_v" to 10.0, "current_i" to -2.0))
        assertDomainError("phys_kinematics_v2", scalars = mapOf("vel_v0" to 0.0, "accel_a" to -5.0, "disp_s" to 10.0))
    }

    @Test
    fun numericalStabilityOverflowAndSmallDenominatorTests() {
        // Small valid denominators (1e-20) must NOT be rejected
        assertScalar("arith_unit_rate", "default", mapOf("quantity_q" to 1e-18, "base_t" to 1e-20), "rate_r", 100.0, tol = 1e-9)
        assertScalar("arith_percent_error", "default", mapOf("approx_val" to 1.5e-20, "exact_val" to 1e-20), "percent_error", 50.0, tol = 1e-9)
        assertScalar("phys_ohm", "solve_current", mapOf("voltage_v" to 1e-18, "resistance_r" to 1e-20), "current_i", 100.0, tol = 1e-9)

        // alg_radical_rule GCD reduction & negative exponent
        assertScalar("alg_radical_rule", "default", mapOf("base_a" to -8.0), "radical_result", -2.0, ints = mapOf("exp_m" to 2L, "root_n" to 6L))
        assertScalar("alg_radical_rule", "default", mapOf("base_a" to -8.0), "radical_result", -0.5, ints = mapOf("exp_m" to -1L, "root_n" to 3L))

        // Overflow handling (exp(800) and weighted average overflow)
        val expOverflow = FormulaSolverRegistry.solve(
            FormulaSolveRequest("log_exp_growth", "default", scalars = mapOf("n_0" to 1.0, "rate_k" to 800.0, "time_t" to 1.0))
        )
        assertTrue("Expected OverflowError for exp(800), got $expOverflow", expOverflow is FormulaCalculationResult.OverflowError)
        val contOverflow = FormulaSolverRegistry.solve(
            FormulaSolveRequest("fin_continuous_compound", "default", scalars = mapOf("principal_p" to 1.0, "rate_r_pct" to 80000.0, "time_t" to 1.0))
        )
        assertTrue("Expected OverflowError for continuous compound exp(800), got $contOverflow", contOverflow is FormulaCalculationResult.OverflowError)
        val wOverflow = FormulaSolverRegistry.solve(
            FormulaSolveRequest("arith_weighted_avg", "default", pairedLists = mapOf("weighted_pairs" to (listOf(1.0, 2.0) to listOf(1e308, 1e308))))
        )
        assertTrue("Expected OverflowError for sumW overflow, got $wOverflow", wOverflow is FormulaCalculationResult.OverflowError)

        // High-scale overflow-free geometry/trig/hypot
        assertEquals(kotlin.math.sqrt(2.0) * 1e200, FormulaMathHelpers.safeHypot2(1e200, 1e200), 1e186)
        assertEquals(kotlin.math.sqrt(3.0) * 1e200, FormulaMathHelpers.safeHypot3(1e200, 1e200, 1e200), 1e186)
        assertEquals(kotlin.math.sqrt(3.0) * 1e-200, FormulaMathHelpers.safeHypot3(1e-200, 1e-200, 1e-200), 1e-214)
        assertScalar("geo_pythagorean", "solve_leg_a", mapOf("hyp_c" to 5e200, "leg_b" to 3e200), "leg_a", 4e200, tol = 1e186)
        assertScalar("trig_law_cosines", "sss_find_angle", mapOf("side_a" to 1e200, "side_b" to 1e200, "side_c" to 1e200), "angle_C", 60.0, angleUnit = AngleUnit.DEG, tol = 1e-9)

        // Exact BigInteger sum of cubes past Long overflow threshold (~92,000)
        val cubes100k = (solveOk("seq_sum_cubes", ints = mapOf("count_n" to 100_000L)).output("sum_out") as SolverValue.ExactInteger).value
        val expected100k = BigInteger("25000500002500000000")
        assertEquals(expected100k, cubes100k)

        // Large log-space PMFs and boundary probabilities
        val binom1000 = FormulaMathHelpers.binomialPmf(1000, 500, 0.5)
        assertTrue("Expected ~0.025225 for Bin(1000,500,0.5), got $binom1000", binom1000 in 0.025..0.0255)
        assertEquals(1.0, FormulaMathHelpers.binomialPmf(5, 0, 0.0), 0.0)
        assertEquals(0.0, FormulaMathHelpers.binomialPmf(5, 1, 0.0), 0.0)
        assertEquals(1.0, FormulaMathHelpers.binomialPmf(5, 5, 1.0), 0.0)
        val poisson200 = FormulaMathHelpers.poissonPmf(200.0, 200)
        assertTrue("Expected ~0.0282 for Pois(200,200), got $poisson200", poisson200 in 0.027..0.029)

        // EMI tiny rate & huge n*r stability
        val emiTiny = solveOk("fin_emi", scalars = mapOf("principal_p" to 12000.0, "rate_r_pct" to 1e-6), ints = mapOf("periods_n" to 12L))
        assertEquals(1000.0, (emiTiny.output("emi_out") as SolverValue.Scalar).value, 1e-4)
        val emiHuge = solveOk("fin_emi", scalars = mapOf("principal_p" to 1000.0, "rate_r_pct" to 10.0), ints = mapOf("periods_n" to 10_000L))
        assertEquals(100.0, (emiHuge.output("emi_out") as SolverValue.Scalar).value, 1e-9)

        // CAGR near EV == BV
        assertScalar("fin_cagr", "default", mapOf("ending_val" to 1.000001, "beginning_val" to 1.0, "years_n" to 1.0), "cagr_pct", 1e-4, tol = 1e-9)

        // Astronomical gravitation (Sun–Earth ~ 3.542e22 N)
        val sunEarth = (solveOk("phys_gravitation", scalars = mapOf("mass_m1" to 1.989e30, "mass_m2" to 5.972e24, "dist_r" to 1.496e11)).output("force_f") as SolverValue.Scalar).value
        assertEquals(3.542e22, sunEarth, 1e20)

        // Strict integer parser edges
        assertEquals(5L, FormulaMathHelpers.parseStrictInteger("5.0"))
        assertEquals(-3L, FormulaMathHelpers.parseStrictInteger("−3"))
        assertEquals(1000L, FormulaMathHelpers.parseStrictInteger("1,000"))
        assertEquals(100000L, FormulaMathHelpers.parseStrictInteger("1e5"))
        assertEquals(null, FormulaMathHelpers.parseStrictInteger("3.5"))
    }

    @Test
    fun allSolverOutputsAndInputsResolveToCatalogVariableIds() {
        FormulaSolverRegistry.executableFormulaIds.forEach { formulaId ->
            val entry = FormulaCatalog.findById(formulaId)
            assertNotNull("Missing catalog entry for $formulaId", entry)
            val catalogVarIds = entry!!.variables.map { it.id }.toSet()
            val spec = FormulaSolverRegistry.specFor(formulaId)!!
            spec.modes.forEach { mode ->
                mode.outputVariableIds.forEach { outId ->
                    assertTrue("Output '$outId' in $formulaId/${mode.modeId} missing from catalog variables $catalogVarIds", outId in catalogVarIds)
                }
            }
        }
    }

    // ==================== Helpers ====================

    private fun solveOk(
        formulaId: String,
        modeId: String = "default",
        scalars: Map<String, Double> = emptyMap(),
        ints: Map<String, Long> = emptyMap(),
        lists: Map<String, List<Double>> = emptyMap(),
        pairedLists: Map<String, Pair<List<Double>, List<Double>>> = emptyMap(),
        angleUnit: AngleUnit = AngleUnit.DEG
    ): FormulaCalculationResult.Success {
        val result = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = formulaId,
                modeId = modeId,
                scalars = scalars,
                integers = ints,
                numberLists = lists,
                pairedLists = pairedLists,
                angleUnit = angleUnit
            )
        )
        assertTrue("Expected Success for $formulaId/$modeId, got $result", result is FormulaCalculationResult.Success)
        return result as FormulaCalculationResult.Success
    }

    private fun assertScalar(
        formulaId: String,
        modeId: String,
        scalars: Map<String, Double>,
        outputId: String,
        expected: Double,
        ints: Map<String, Long> = emptyMap(),
        angleUnit: AngleUnit = AngleUnit.DEG,
        tol: Double = 1e-9
    ) {
        val res = solveOk(formulaId, modeId, scalars, ints, angleUnit = angleUnit)
        val out = res.output(outputId)
        assertNotNull("Missing output '$outputId' for $formulaId/$modeId", out)
        assertEquals("$formulaId/$modeId.$outputId", expected, (out as SolverValue.Scalar).value, tol)
    }

    private fun assertList(
        formulaId: String,
        listId: String,
        values: List<Double>,
        outputId: String,
        expected: Double,
        tol: Double = 1e-9
    ) {
        val res = solveOk(formulaId, lists = mapOf(listId to values))
        assertEquals(expected, (res.output(outputId) as SolverValue.Scalar).value, tol)
    }

    private fun assertPaired(
        formulaId: String,
        pairId: String,
        pairs: Pair<List<Double>, List<Double>>,
        outputId: String,
        expected: Double,
        tol: Double = 1e-9
    ) {
        val res = solveOk(formulaId, pairedLists = mapOf(pairId to pairs))
        assertEquals(expected, (res.output(outputId) as SolverValue.Scalar).value, tol)
    }

    private fun assertDomainError(
        formulaId: String,
        modeId: String = "default",
        scalars: Map<String, Double>,
        angleUnit: AngleUnit = AngleUnit.DEG,
        ints: Map<String, Long> = emptyMap()
    ) {
        val result = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = formulaId,
                modeId = modeId,
                scalars = scalars,
                integers = ints,
                angleUnit = angleUnit
            )
        )
        assertTrue("Expected DomainError for $formulaId/$modeId, got $result", result is FormulaCalculationResult.DomainError)
    }

    private fun assertRejected(
        formulaId: String,
        modeId: String = "default",
        scalars: Map<String, Double>,
        angleUnit: AngleUnit = AngleUnit.DEG,
        ints: Map<String, Long> = emptyMap()
    ) {
        val result = FormulaSolverRegistry.solve(
            FormulaSolveRequest(
                formulaId = formulaId,
                modeId = modeId,
                scalars = scalars,
                integers = ints,
                angleUnit = angleUnit
            )
        )
        assertTrue(
            "Expected ValidationError or DomainError for $formulaId/$modeId, got $result",
            result is FormulaCalculationResult.ValidationError || result is FormulaCalculationResult.DomainError
        )
    }

    private fun FormulaCalculationResult.Success.output(id: String): SolverValue? =
        outputs.firstOrNull { it.variableId == id }?.value
}
