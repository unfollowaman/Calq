package com.example.formula.solvers

import com.example.data.catalog.CalculationReadiness
import com.example.data.catalog.FormulaCalculationSpec
import com.example.data.catalog.FormulaConstant
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.SolverMode
import com.example.data.catalog.UnitDimension
import com.example.data.catalog.VariableDataType
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaModeRegistration
import com.example.formula.FormulaRegistration
import com.example.formula.OutputItem
import com.example.formula.SolverValue
import com.example.formula.solvers.SolverDsl.executeSafe
import com.example.formula.solvers.SolverDsl.optScalar
import com.example.formula.solvers.SolverDsl.reqInt
import com.example.formula.solvers.SolverDsl.reqNonNegative
import com.example.formula.solvers.SolverDsl.reqNonZero
import com.example.formula.solvers.SolverDsl.reqPairedList
import com.example.formula.solvers.SolverDsl.reqPositive
import com.example.formula.solvers.SolverDsl.reqPositiveInt
import com.example.formula.solvers.SolverDsl.reqScalar
import com.example.formula.solvers.SolverDsl.scalarInput
import com.example.formula.solvers.SolverDsl.scalarOutput
import com.example.formula.solvers.SolverDsl.success
import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.expm1
import kotlin.math.ln
import kotlin.math.pow

/**
 * Explicit Kotlin solvers for Core Math:
 * - Arithmetic (7 executable: 5 T1, 1 T2, 1 T3)
 * - Algebra (6 executable: 2 T1, 4 T2)
 * - Logarithms (3 executable: 3 T1)
 * - Sequences & Series (9 executable: 6 T1, 3 T2)
 * Total: 25 executable formulas.
 */
internal object CoreMathSolvers {

    private val eulerConst = FormulaConstant(
        id = "const_e",
        symbol = "e",
        value = FormulaMathHelpers.EULER_E,
        description = "Euler's number (≈ 2.7182818)",
        isUserEditable = false
    )

    val registrations: List<FormulaRegistration> = listOf(
        // ==================== ARITHMETIC (7 executable) ====================
        FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = "arith_percentage",
                readiness = CalculationReadiness.DIRECT_NUMERIC,
                modes = listOf(
                    SolverMode(
                        modeId = "solve_percent",
                        label = "Find P (%)",
                        inputs = listOf(
                            scalarInput("part", "Part", "Part"),
                            scalarInput("whole", "Whole (≠ 0)", "Whole", helperText = "Must be non-zero")
                        ),
                        outputVariableIds = listOf("percent_p")
                    ),
                    SolverMode(
                        modeId = "solve_part",
                        label = "Find Part",
                        inputs = listOf(
                            scalarInput("percent_p", "Percentage (%)", "P", unitLabel = "%", dimension = UnitDimension.PERCENT),
                            scalarInput("whole", "Whole", "Whole")
                        ),
                        outputVariableIds = listOf("part")
                    ),
                    SolverMode(
                        modeId = "solve_whole",
                        label = "Find Whole",
                        inputs = listOf(
                            scalarInput("part", "Part", "Part"),
                            scalarInput("percent_p", "Percentage (% ≠ 0)", "P", unitLabel = "%", dimension = UnitDimension.PERCENT)
                        ),
                        outputVariableIds = listOf("whole")
                    )
                )
            ),
            modeSolvers = listOf(
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "solve_percent",
                        label = "Find P (%)",
                        inputs = listOf(
                            scalarInput("part", "Part", "Part"),
                            scalarInput("whole", "Whole (≠ 0)", "Whole")
                        ),
                        outputVariableIds = listOf("percent_p")
                    ),
                    solver = { req ->
                        executeSafe {
                            val part = reqScalar(req, "part", "Part")
                            val whole = reqNonZero(req, "whole", "Whole")
                            val p = (part / whole) * 100.0
                            success(scalarOutput(req, "percent_p", "Percentage", "P", p, defaultUnit = "%"))
                        }
                    }
                ),
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "solve_part",
                        label = "Find Part",
                        inputs = listOf(
                            scalarInput("percent_p", "Percentage (%)", "P", unitLabel = "%", dimension = UnitDimension.PERCENT),
                            scalarInput("whole", "Whole", "Whole")
                        ),
                        outputVariableIds = listOf("part")
                    ),
                    solver = { req ->
                        executeSafe {
                            val p = reqScalar(req, "percent_p", "Percentage (P)")
                            val whole = reqScalar(req, "whole", "Whole")
                            val part = (p / 100.0) * whole
                            success(scalarOutput(req, "part", "Part", "Part", part))
                        }
                    }
                ),
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "solve_whole",
                        label = "Find Whole",
                        inputs = listOf(
                            scalarInput("part", "Part", "Part"),
                            scalarInput("percent_p", "Percentage (% ≠ 0)", "P", unitLabel = "%", dimension = UnitDimension.PERCENT)
                        ),
                        outputVariableIds = listOf("whole")
                    ),
                    solver = { req ->
                        executeSafe {
                            val part = reqScalar(req, "part", "Part")
                            val p = reqNonZero(req, "percent_p", "Percentage (P)")
                            val whole = part / (p / 100.0)
                            success(scalarOutput(req, "whole", "Whole", "Whole", whole))
                        }
                    }
                )
            )
        ),

        FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = "arith_percent_change",
                readiness = CalculationReadiness.DIRECT_NUMERIC,
                modes = listOf(
                    SolverMode(
                        modeId = "default",
                        label = "Calculate % Change",
                        inputs = listOf(
                            scalarInput("new_val", "New value", "New"),
                            scalarInput("old_val", "Old value (≠ 0)", "Old", helperText = "Uses |Old| in denominator")
                        ),
                        outputVariableIds = listOf("percent_change")
                    )
                )
            ),
            modeSolvers = listOf(
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "default",
                        label = "Calculate % Change",
                        inputs = listOf(
                            scalarInput("new_val", "New value", "New"),
                            scalarInput("old_val", "Old value (≠ 0)", "Old")
                        ),
                        outputVariableIds = listOf("percent_change")
                    ),
                    solver = { req ->
                        executeSafe {
                            val newVal = reqScalar(req, "new_val", "New")
                            val oldVal = reqNonZero(req, "old_val", "Old")
                            val pct = ((newVal - oldVal) / abs(oldVal)) * 100.0
                            val dir = when {
                                pct > 0.0 -> "Increase"
                                pct < 0.0 -> "Decrease"
                                else -> "No change"
                            }
                            success(scalarOutput(req, "percent_change", "Percentage Change", "% Change", pct, defaultUnit = "%", note = dir))
                        }
                    }
                )
            )
        ),

        FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = "arith_percent_error",
                readiness = CalculationReadiness.DIRECT_NUMERIC,
                modes = listOf(
                    SolverMode(
                        modeId = "default",
                        label = "Calculate % Error",
                        inputs = listOf(
                            scalarInput("approx_val", "Approximate / Measured", "Approx"),
                            scalarInput("exact_val", "Exact / Accepted (≠ 0)", "Exact")
                        ),
                        outputVariableIds = listOf("percent_error")
                    )
                )
            ),
            modeSolvers = listOf(
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "default",
                        label = "Calculate % Error",
                        inputs = listOf(
                            scalarInput("approx_val", "Approximate / Measured", "Approx"),
                            scalarInput("exact_val", "Exact / Accepted (≠ 0)", "Exact")
                        ),
                        outputVariableIds = listOf("percent_error")
                    ),
                    solver = { req ->
                        executeSafe {
                            val approx = reqScalar(req, "approx_val", "Approx")
                            val exact = reqNonZero(req, "exact_val", "Exact")
                            val err = (abs(approx - exact) / abs(exact)) * 100.0
                            success(scalarOutput(req, "percent_error", "Percentage Error", "% Error", err, defaultUnit = "%"))
                        }
                    }
                )
            )
        ),

        singleModeScalar(
            formulaId = "arith_unit_rate",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("quantity_q", "Total quantity", "Q"),
                scalarInput("base_t", "Base units (t ≠ 0)", "t")
            ),
            outputIds = listOf("rate_r")
        ) { req ->
            val q = reqScalar(req, "quantity_q", "Q")
            val t = reqNonZero(req, "base_t", "t")
            success(scalarOutput(req, "rate_r", "Unit Rate", "r", q / t))
        },

        singleModeScalar(
            formulaId = "arith_average_speed",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("v1", "First segment speed", "v₁", VariableDataType.POSITIVE_REAL, UnitDimension.SPEED, "m/s"),
                scalarInput("v2", "Second segment speed", "v₂", VariableDataType.POSITIVE_REAL, UnitDimension.SPEED, "m/s")
            ),
            outputIds = listOf("v_avg")
        ) { req ->
            val v1 = reqPositive(req, "v1", "v₁", UnitDimension.SPEED)
            val v2 = reqPositive(req, "v2", "v₂", UnitDimension.SPEED)
            // Overflow- and underflow-safe harmonic mean for tiny and huge speeds
            val avg = FormulaMathHelpers.harmonicMean2(v1, v2)
            success(scalarOutput(req, "v_avg", "Average Speed", "v_avg", avg, UnitDimension.SPEED))
        },

        FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = "arith_weighted_avg",
                readiness = CalculationReadiness.STRUCTURED_INPUT,
                modes = listOf(
                    SolverMode(
                        modeId = "default",
                        label = "Calculate Weighted Average",
                        inputs = listOf(
                            FormulaInputSchema.PairedList(
                                variableId = "weighted_pairs",
                                xVariableId = "values_x",
                                yVariableId = "weights_w",
                                label = "Values & Weights",
                                xLabel = "Value (xᵢ)",
                                yLabel = "Weight (wᵢ ≥ 0)",
                                minSize = 1,
                                yElementType = VariableDataType.NON_NEGATIVE_REAL,
                                requirePositiveYSum = true,
                                helperText = "Weights must be non-negative with Σwᵢ > 0"
                            )
                        ),
                        outputVariableIds = listOf("weighted_mean")
                    )
                )
            ),
            modeSolvers = listOf(
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "default",
                        label = "Calculate Weighted Average",
                        inputs = listOf(
                            FormulaInputSchema.PairedList(
                                variableId = "weighted_pairs",
                                xVariableId = "values_x",
                                yVariableId = "weights_w",
                                label = "Values & Weights",
                                xLabel = "Value (xᵢ)",
                                yLabel = "Weight (wᵢ ≥ 0)",
                                minSize = 1,
                                yElementType = VariableDataType.NON_NEGATIVE_REAL,
                                requirePositiveYSum = true
                            )
                        ),
                        outputVariableIds = listOf("weighted_mean")
                    ),
                    solver = { req ->
                        executeSafe {
                            val (xs, ws) = reqPairedList(req, "weighted_pairs", "values_x", "weights_w", "Values & Weights", 1)
                            var sumW = 0.0
                            var sumWX = 0.0
                            for (i in xs.indices) {
                                if (ws[i] < 0.0) throw FieldValidationException("weighted_pairs", "Weights cannot be negative (row ${i + 1}: ${ws[i]}).")
                                sumW += ws[i]
                            }
                            if (sumW <= 0.0) throw DomainFailureException("Sum of weights (Σwᵢ) must be strictly greater than 0.")
                            FormulaMathHelpers.ensureFinite(sumW, "Sum of weights")
                            for (i in xs.indices) {
                                sumWX += (ws[i] / sumW) * xs[i]
                            }
                            success(
                                scalarOutput(req, "weighted_mean", "Weighted Average", "x̄_w", sumWX, note = "Σwᵢ = ${FormulaMathHelpers.formatDouble(sumW)}")
                            )
                        }
                    }
                )
            )
        ),

        singleModeScalar(
            formulaId = "arith_lcm_gcd",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("int_a", "Positive integer a", "a", VariableDataType.POSITIVE_INTEGER),
                scalarInput("int_b", "Positive integer b", "b", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("gcd_out", "lcm_out", "product_out")
        ) { req ->
            val a = BigInteger.valueOf(reqPositiveInt(req, "int_a", "a"))
            val b = BigInteger.valueOf(reqPositiveInt(req, "int_b", "b"))
            val gcd = FormulaMathHelpers.gcdExact(a, b)
            val lcm = FormulaMathHelpers.lcmExact(a, b)
            val prod = a.multiply(b)
            success(
                OutputItem("gcd_out", "GCD (HCF)", "GCD", SolverValue.ExactInteger(gcd, gcd.toDouble())),
                OutputItem("lcm_out", "LCM", "LCM", SolverValue.ExactInteger(lcm, lcm.toDouble())),
                OutputItem("product_out", "Product a · b", "a·b", SolverValue.ExactInteger(prod, prod.toDouble()), note = "Equals GCD × LCM")
            )
        },

        // ==================== ALGEBRA (6 executable) ====================
        singleModeScalar(
            formulaId = "alg_quadratic",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("coeff_a", "Coefficient a (≠ 0)", "a"),
                scalarInput("coeff_b", "Coefficient b", "b"),
                scalarInput("coeff_c", "Constant c", "c")
            ),
            outputIds = listOf("roots_x", "discriminant")
        ) { req ->
            val a = reqScalar(req, "coeff_a", "a")
            val b = reqScalar(req, "coeff_b", "b")
            val c = reqScalar(req, "coeff_c", "c")
            if (a == 0.0) {
                if (b == 0.0) {
                    throw DomainFailureException("Degenerate equation (a = 0, b = 0): ${if (c == 0.0) "infinitely many solutions" else "no solution"}.")
                }
                val linearRoot = -c / b
                return@singleModeScalar success(
                    OutputItem(
                        variableId = "roots_x",
                        label = "Linear Root (a = 0)",
                        symbol = "x",
                        value = SolverValue.RootSet("Linear case (bx + c = 0)", listOf(SolverValue.Scalar(linearRoot)))
                    ),
                    scalarOutput(req, "discriminant", "Discriminant", "Δ", b * b),
                    warnings = listOf("Since a = 0, the equation is linear rather than quadratic.")
                )
            }
            when (val sol = FormulaMathHelpers.solveQuadraticStable(a, b, c)) {
                is FormulaMathHelpers.QuadraticSolution.TwoReal -> success(
                    OutputItem(
                        "roots_x", "Roots", "x",
                        SolverValue.RootSet("Two distinct real roots", listOf(SolverValue.Scalar(sol.x1), SolverValue.Scalar(sol.x2)))
                    ),
                    scalarOutput(req, "discriminant", "Discriminant", "Δ", sol.discriminant)
                )
                is FormulaMathHelpers.QuadraticSolution.RepeatedReal -> success(
                    OutputItem(
                        "roots_x", "Repeated Root", "x",
                        SolverValue.RootSet("One repeated real root", listOf(SolverValue.Scalar(sol.x)))
                    ),
                    scalarOutput(req, "discriminant", "Discriminant", "Δ", 0.0)
                )
                is FormulaMathHelpers.QuadraticSolution.ComplexConjugate -> success(
                    OutputItem(
                        "roots_x", "Complex Roots", "x",
                        SolverValue.RootSet(
                            "Two complex conjugate roots",
                            listOf(
                                SolverValue.Complex(sol.realPart, sol.imagPart),
                                SolverValue.Complex(sol.realPart, -sol.imagPart)
                            )
                        )
                    ),
                    scalarOutput(req, "discriminant", "Discriminant", "Δ", sol.discriminant)
                )
            }
        },

        singleModeScalar(
            formulaId = "alg_discriminant",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("coeff_a", "Coefficient a (≠ 0)", "a"),
                scalarInput("coeff_b", "Coefficient b", "b"),
                scalarInput("coeff_c", "Constant c", "c")
            ),
            outputIds = listOf("delta", "root_nature")
        ) { req ->
            val a = reqNonZero(req, "coeff_a", "a")
            val b = reqScalar(req, "coeff_b", "b")
            val c = reqScalar(req, "coeff_c", "c")
            val d = FormulaMathHelpers.ensureFinite(b * b - 4.0 * a * c, "Discriminant")
            val nature = when {
                d > 0.0 -> "Two distinct real roots"
                d == 0.0 -> "One repeated real root"
                else -> "Two complex conjugate roots"
            }
            success(
                scalarOutput(req, "delta", "Discriminant", "Δ", d),
                OutputItem("root_nature", "Nature of Roots", "Type", SolverValue.TextLabel(nature))
            )
        },

        singleModeScalar(
            formulaId = "alg_vieta",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("coeff_a", "Coefficient a (≠ 0)", "a"),
                scalarInput("coeff_b", "Coefficient b", "b"),
                scalarInput("coeff_c", "Constant c", "c")
            ),
            outputIds = listOf("root_sum", "root_product")
        ) { req ->
            val a = reqNonZero(req, "coeff_a", "a")
            val b = reqScalar(req, "coeff_b", "b")
            val c = reqScalar(req, "coeff_c", "c")
            val sum = -b / a
            val prod = c / a
            val disc = b * b - 4.0 * a * c
            val note = if (disc < 0.0) "Holds for complex conjugate roots (Δ < 0)" else "Real roots"
            success(
                scalarOutput(req, "root_sum", "Sum of Roots", "r₁ + r₂", sum, note = note),
                scalarOutput(req, "root_product", "Product of Roots", "r₁ · r₂", prod, note = note)
            )
        },

        singleModeScalar(
            formulaId = "alg_radical_rule",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("base_a", "Base a", "a"),
                scalarInput("exp_m", "Integer exponent m", "m", VariableDataType.INTEGER),
                scalarInput("root_n", "Positive root index n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("radical_result")
        ) { req ->
            val a = reqScalar(req, "base_a", "a")
            val m = reqInt(req, "exp_m", "m")
            val n = reqPositiveInt(req, "root_n", "n")
            if (m < Int.MIN_VALUE || m > Int.MAX_VALUE || n > Int.MAX_VALUE) {
                throw OverflowFailureException("Exponent or root index exceeds supported integer range.")
            }
            val result = FormulaMathHelpers.rationalPower(a, m.toInt(), n.toInt())
            success(scalarOutput(req, "radical_result", "Result", "a^(m/n)", result))
        },

        singleModeScalar(
            formulaId = "alg_det_2x2",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("mat_a", "Entry a (row 1, col 1)", "a"),
                scalarInput("mat_b", "Entry b (row 1, col 2)", "b"),
                scalarInput("mat_c", "Entry c (row 2, col 1)", "c"),
                scalarInput("mat_d", "Entry d (row 2, col 2)", "d")
            ),
            outputIds = listOf("det_out")
        ) { req ->
            val a = reqScalar(req, "mat_a", "a")
            val b = reqScalar(req, "mat_b", "b")
            val c = reqScalar(req, "mat_c", "c")
            val d = reqScalar(req, "mat_d", "d")
            val det = a * d - b * c
            val note = if (det == 0.0) "Singular matrix (non-invertible)" else "Invertible matrix"
            success(scalarOutput(req, "det_out", "Determinant", "det", det, note = note))
        },

        singleModeScalar(
            formulaId = "alg_cramer_2x2",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("sys_a", "Eq. 1 x-coeff (a)", "a"),
                scalarInput("sys_b", "Eq. 1 y-coeff (b)", "b"),
                scalarInput("sys_e", "Eq. 1 RHS (e)", "e"),
                scalarInput("sys_c", "Eq. 2 x-coeff (c)", "c"),
                scalarInput("sys_d", "Eq. 2 y-coeff (d)", "d"),
                scalarInput("sys_f", "Eq. 2 RHS (f)", "f")
            ),
            outputIds = listOf("sol_x", "sol_y", "det_out")
        ) { req ->
            val a = reqScalar(req, "sys_a", "a")
            val b = reqScalar(req, "sys_b", "b")
            val e = reqScalar(req, "sys_e", "e")
            val c = reqScalar(req, "sys_c", "c")
            val d = reqScalar(req, "sys_d", "d")
            val f = reqScalar(req, "sys_f", "f")
            val det = a * d - b * c
            val detX = e * d - b * f
            val detY = a * f - e * c
            if (det == 0.0) {
                val msg = if (detX == 0.0 && detY == 0.0) {
                    "System has infinitely many solutions (dependent/coincident lines; det = 0)."
                } else {
                    "System has no solution (parallel lines; det = 0)."
                }
                throw DomainFailureException(msg)
            }
            success(
                scalarOutput(req, "sol_x", "Solution x", "x", detX / det),
                scalarOutput(req, "sol_y", "Solution y", "y", detY / det),
                scalarOutput(req, "det_out", "Determinant", "det", det)
            )
        },

        // ==================== LOGARITHMS (3 executable) ====================
        singleModeScalar(
            formulaId = "alg_log_base",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("log_x", "Argument x (> 0)", "x", VariableDataType.POSITIVE_REAL),
                scalarInput("log_b", "Base b (> 0, b ≠ 1)", "b", VariableDataType.POSITIVE_REAL)
            ),
            outputIds = listOf("log_y")
        ) { req ->
            val x = reqPositive(req, "log_x", "x")
            val b = reqPositive(req, "log_b", "b")
            if (b == 1.0) throw DomainFailureException("Logarithm base b cannot equal 1 (ln(1) = 0).")
            if (abs(b - 1.0) < 1e-14) throw DomainFailureException("Logarithm base b is too close to 1 for accurate computation.")
            val y = ln(x) / ln(b)
            success(scalarOutput(req, "log_y", "Logarithm", "log_b(x)", y))
        },

        singleModeScalar(
            formulaId = "log_exp_growth",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(eulerConst),
            inputs = listOf(
                scalarInput("n_0", "Initial quantity N₀", "N₀", VariableDataType.POSITIVE_REAL),
                scalarInput("rate_k", "Rate constant k", "k", helperText = "k > 0 growth, k < 0 decay"),
                scalarInput("time_t", "Elapsed time t", "t", VariableDataType.NON_NEGATIVE_REAL)
            ),
            outputIds = listOf("n_t")
        ) { req ->
            val n0 = reqPositive(req, "n_0", "N₀")
            val k = reqScalar(req, "rate_k", "k")
            val t = reqNonNegative(req, "time_t", "t")
            val exponent = k * t
            if (exponent > 709.0) throw OverflowFailureException("Exponential term e^(k·t) overflows numeric range.")
            val nt = n0 * exp(exponent)
            success(scalarOutput(req, "n_t", "Quantity N(t)", "N(t)", nt))
        },

        singleModeScalar(
            formulaId = "log_half_life",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("n_0", "Initial quantity N₀", "N₀", VariableDataType.POSITIVE_REAL),
                scalarInput("elapsed_t", "Elapsed time t", "t", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.TIME, "s"),
                scalarInput("half_life_T", "Half-life period T (> 0)", "T", VariableDataType.POSITIVE_REAL, UnitDimension.TIME, "s")
            ),
            outputIds = listOf("n_t")
        ) { req ->
            val n0 = reqPositive(req, "n_0", "N₀")
            val t = reqNonNegative(req, "elapsed_t", "t", UnitDimension.TIME)
            val halfLife = reqPositive(req, "half_life_T", "T", UnitDimension.TIME)
            val remaining = n0 * 0.5.pow(t / halfLife)
            success(scalarOutput(req, "n_t", "Remaining Quantity", "N(t)", remaining))
        },

        // ==================== SEQUENCES & SERIES (9 executable) ====================
        singleModeScalar(
            formulaId = "seq_arith_nth",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("term_a1", "First term a₁", "a₁"),
                scalarInput("count_n", "Term position n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER),
                scalarInput("diff_d", "Common difference d", "d")
            ),
            outputIds = listOf("term_an")
        ) { req ->
            val a1 = reqScalar(req, "term_a1", "a₁")
            val n = reqPositiveInt(req, "count_n", "n")
            val d = reqScalar(req, "diff_d", "d")
            val an = a1 + (n - 1L).toDouble() * d
            success(scalarOutput(req, "term_an", "nth Term", "aₙ", an))
        },

        FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = "alg_arith_series",
                readiness = CalculationReadiness.DIRECT_NUMERIC,
                modes = listOf(
                    SolverMode(
                        modeId = "from_last_term",
                        label = "Using a₁ and aₙ",
                        inputs = listOf(
                            scalarInput("count_n", "Number of terms n", "n", VariableDataType.POSITIVE_INTEGER),
                            scalarInput("term_a1", "First term a₁", "a₁"),
                            scalarInput("term_an", "Last term aₙ", "aₙ")
                        ),
                        outputVariableIds = listOf("sum_sn")
                    ),
                    SolverMode(
                        modeId = "from_difference",
                        label = "Using a₁ and d",
                        inputs = listOf(
                            scalarInput("count_n", "Number of terms n", "n", VariableDataType.POSITIVE_INTEGER),
                            scalarInput("term_a1", "First term a₁", "a₁"),
                            scalarInput("diff_d", "Common difference d", "d")
                        ),
                        outputVariableIds = listOf("sum_sn")
                    )
                )
            ),
            modeSolvers = listOf(
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "from_last_term",
                        label = "Using a₁ and aₙ",
                        inputs = listOf(
                            scalarInput("count_n", "Number of terms n", "n", VariableDataType.POSITIVE_INTEGER),
                            scalarInput("term_a1", "First term a₁", "a₁"),
                            scalarInput("term_an", "Last term aₙ", "aₙ")
                        ),
                        outputVariableIds = listOf("sum_sn")
                    ),
                    solver = { req ->
                        executeSafe {
                            val n = reqPositiveInt(req, "count_n", "n")
                            val a1 = reqScalar(req, "term_a1", "a₁")
                            val an = reqScalar(req, "term_an", "aₙ")
                            val sum = (n.toDouble() / 2.0) * (a1 + an)
                            success(scalarOutput(req, "sum_sn", "Series Sum", "Sₙ", sum))
                        }
                    }
                ),
                FormulaModeRegistration(
                    mode = SolverMode(
                        modeId = "from_difference",
                        label = "Using a₁ and d",
                        inputs = listOf(
                            scalarInput("count_n", "Number of terms n", "n", VariableDataType.POSITIVE_INTEGER),
                            scalarInput("term_a1", "First term a₁", "a₁"),
                            scalarInput("diff_d", "Common difference d", "d")
                        ),
                        outputVariableIds = listOf("sum_sn")
                    ),
                    solver = { req ->
                        executeSafe {
                            val n = reqPositiveInt(req, "count_n", "n")
                            val a1 = reqScalar(req, "term_a1", "a₁")
                            val d = reqScalar(req, "diff_d", "d")
                            val sum = (n.toDouble() / 2.0) * (2.0 * a1 + (n - 1L).toDouble() * d)
                            success(scalarOutput(req, "sum_sn", "Series Sum", "Sₙ", sum))
                        }
                    }
                )
            )
        ),

        singleModeScalar(
            formulaId = "seq_geom_nth",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("term_a1", "First term a₁", "a₁"),
                scalarInput("ratio_r", "Common ratio r", "r"),
                scalarInput("count_n", "Term position n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("term_an")
        ) { req ->
            val a1 = reqScalar(req, "term_a1", "a₁")
            val r = reqScalar(req, "ratio_r", "r")
            val n = reqPositiveInt(req, "count_n", "n")
            val an = if (n == 1L) a1 else a1 * r.pow((n - 1L).toDouble())
            success(scalarOutput(req, "term_an", "nth Term", "aₙ", an))
        },

        singleModeScalar(
            formulaId = "alg_geom_series",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("term_a1", "First term a₁", "a₁"),
                scalarInput("ratio_r", "Common ratio r", "r"),
                scalarInput("count_n", "Number of terms n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("sum_sn")
        ) { req ->
            val a1 = reqScalar(req, "term_a1", "a₁")
            val r = reqScalar(req, "ratio_r", "r")
            val n = reqPositiveInt(req, "count_n", "n")
            val sum = when {
                r == 1.0 -> a1 * n.toDouble()
                r > 0.0 && abs(r - 1.0) < 1e-4 -> {
                    // Stable cancellation-free evaluation using expm1 / log1p
                    val delta = r - 1.0
                    a1 * expm1(n.toDouble() * Math.log1p(delta)) / delta
                }
                else -> a1 * (1.0 - r.pow(n.toDouble())) / (1.0 - r)
            }
            val note = if (r == 1.0) "Special case r = 1: Sₙ = n · a₁" else null
            success(scalarOutput(req, "sum_sn", "Series Sum", "Sₙ", sum, note = note))
        },

        singleModeScalar(
            formulaId = "seq_geom_infinite",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("term_a1", "First term a₁", "a₁"),
                scalarInput("ratio_r", "Common ratio r (|r| < 1)", "r", helperText = "Strictly between -1 and 1")
            ),
            outputIds = listOf("sum_inf")
        ) { req ->
            val a1 = reqScalar(req, "term_a1", "a₁")
            val r = reqScalar(req, "ratio_r", "r")
            if (abs(r) >= 1.0) {
                throw DomainFailureException("Infinite geometric series diverges when |r| ≥ 1 (got r = ${FormulaMathHelpers.formatDouble(r)}).")
            }
            val sum = a1 / (1.0 - r)
            success(scalarOutput(req, "sum_inf", "Sum to Infinity", "S∞", sum))
        },

        singleModeScalar(
            formulaId = "seq_harmonic_mean",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("num_a", "Number a (≠ 0)", "a"),
                scalarInput("num_b", "Number b (≠ 0, a + b ≠ 0)", "b")
            ),
            outputIds = listOf("harmonic_h")
        ) { req ->
            val a = reqNonZero(req, "num_a", "a")
            val b = reqNonZero(req, "num_b", "b")
            if (a + b == 0.0) throw DomainFailureException("Harmonic mean is undefined when a + b = 0.")
            val h = FormulaMathHelpers.harmonicMean2(a, b)
            success(scalarOutput(req, "harmonic_h", "Harmonic Mean", "H", h))
        },

        singleModeScalar(
            formulaId = "seq_sum_natural",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("count_n", "Count n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("sum_out")
        ) { req ->
            val n = BigInteger.valueOf(reqPositiveInt(req, "count_n", "n"))
            val exact = FormulaMathHelpers.sumNaturalExact(n)
            success(OutputItem("sum_out", "Sum Σk", "Sₙ", SolverValue.ExactInteger(exact, exact.toDouble())))
        },

        singleModeScalar(
            formulaId = "seq_sum_squares",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("count_n", "Count n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("sum_out")
        ) { req ->
            val n = BigInteger.valueOf(reqPositiveInt(req, "count_n", "n"))
            val exact = FormulaMathHelpers.sumSquaresExact(n)
            success(OutputItem("sum_out", "Sum Σk²", "Sₙ", SolverValue.ExactInteger(exact, exact.toDouble())))
        },

        singleModeScalar(
            formulaId = "seq_sum_cubes",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("count_n", "Count n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("sum_out")
        ) { req ->
            val n = BigInteger.valueOf(reqPositiveInt(req, "count_n", "n"))
            val exact = FormulaMathHelpers.sumCubesExact(n)
            success(OutputItem("sum_out", "Sum Σk³", "Sₙ", SolverValue.ExactInteger(exact, exact.toDouble()), note = "Exact BigInteger arithmetic"))
        }
    )

    private fun singleModeScalar(
        formulaId: String,
        readiness: CalculationReadiness,
        inputs: List<FormulaInputSchema>,
        outputIds: List<String>,
        supportsUnitConversion: Boolean = false,
        constants: List<FormulaConstant> = emptyList(),
        requiresAngleUnit: Boolean = false,
        block: (com.example.formula.FormulaSolveRequest) -> FormulaCalculationResult
    ): FormulaRegistration {
        val mode = SolverMode(
            modeId = "default",
            label = "Calculate",
            inputs = inputs,
            outputVariableIds = outputIds,
            requiresAngleUnit = requiresAngleUnit
        )
        return FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = formulaId,
                readiness = readiness,
                modes = listOf(mode),
                supportsUnitConversion = supportsUnitConversion,
                constants = constants
            ),
            modeSolvers = listOf(
                FormulaModeRegistration(mode = mode, solver = { req -> executeSafe { block(req) } })
            )
        )
    }
}
