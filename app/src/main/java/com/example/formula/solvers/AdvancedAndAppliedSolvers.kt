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
import com.example.formula.FormulaSolveRequest
import com.example.formula.OutputItem
import com.example.formula.SolverValue
import com.example.formula.solvers.SolverDsl.executeSafe
import com.example.formula.solvers.SolverDsl.optScalar
import com.example.formula.solvers.SolverDsl.reqList
import com.example.formula.solvers.SolverDsl.reqNonNegative
import com.example.formula.solvers.SolverDsl.reqNonNegativeInt
import com.example.formula.solvers.SolverDsl.reqNonZero
import com.example.formula.solvers.SolverDsl.reqPairedList
import com.example.formula.solvers.SolverDsl.reqPositive
import com.example.formula.solvers.SolverDsl.reqPositiveInt
import com.example.formula.solvers.SolverDsl.reqProbability
import com.example.formula.solvers.SolverDsl.reqScalar
import com.example.formula.solvers.SolverDsl.scalarInput
import com.example.formula.solvers.SolverDsl.scalarOutput
import com.example.formula.solvers.SolverDsl.success
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.expm1
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Explicit Kotlin solvers for Statistics (9), Probability (10), Commercial Math (9),
 * and Physics (14). Total: 42 executable formulas.
 */
internal object AdvancedAndAppliedSolvers {

    private val eulerConst = FormulaConstant(
        id = "const_e",
        symbol = "e",
        value = FormulaMathHelpers.EULER_E,
        description = "Euler's number (≈ 2.7182818)",
        isUserEditable = false
    )

    private val gravityConst = FormulaConstant(
        id = "const_g",
        symbol = "g",
        value = FormulaMathHelpers.STANDARD_GRAVITY,
        unit = "m/s²",
        dimension = UnitDimension.ACCELERATION,
        description = "Standard Earth gravitational acceleration (9.80665 m/s²)",
        isUserEditable = true
    )

    private val bigGConst = FormulaConstant(
        id = "const_G",
        symbol = "G",
        value = FormulaMathHelpers.GRAVITATIONAL_CONSTANT,
        unit = "N·m²/kg²",
        description = "Universal gravitational constant (CODATA 2018: 6.67430 × 10⁻¹¹ N·m²/kg²)",
        isUserEditable = false
    )

    val registrations: List<FormulaRegistration> = listOf(
        // ==================== STATISTICS (9 executable: 3 T1, 6 T3) ====================
        singleMode(
            formulaId = "prob_mean",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                FormulaInputSchema.NumberList(
                    variableId = "data_x",
                    label = "Data values (xᵢ)",
                    symbol = "xᵢ",
                    minSize = 1,
                    helperText = "Enter or paste comma/newline-separated numbers"
                )
            ),
            outputIds = listOf("mean_x")
        ) { req ->
            val values = reqList(req, "data_x", "Data values", minSize = 1)
            val stats = FormulaMathHelpers.welfordStats(values)
            success(scalarOutput(req, "mean_x", "Arithmetic Mean", "x̄", stats.mean, note = "n = ${stats.count}"))
        },

        singleMode(
            formulaId = "stat_pop_variance",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                FormulaInputSchema.NumberList(
                    variableId = "data_x",
                    label = "Population values (xᵢ)",
                    symbol = "xᵢ",
                    minSize = 1,
                    helperText = "Computed via Welford's online algorithm"
                )
            ),
            outputIds = listOf("pop_var", "mean_mu")
        ) { req ->
            val values = reqList(req, "data_x", "Population values", minSize = 1)
            val stats = FormulaMathHelpers.welfordStats(values)
            success(
                scalarOutput(req, "pop_var", "Population Variance", "σ²", stats.popVariance, note = "N = ${stats.count}"),
                scalarOutput(req, "mean_mu", "Population Mean", "μ", stats.mean)
            )
        },

        singleMode(
            formulaId = "stat_sample_variance",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                FormulaInputSchema.NumberList(
                    variableId = "data_x",
                    label = "Sample observations (xᵢ)",
                    symbol = "xᵢ",
                    minSize = 2,
                    helperText = "Requires at least 2 observations (n - 1 denominator)"
                )
            ),
            outputIds = listOf("sample_var", "mean_x")
        ) { req ->
            val values = reqList(req, "data_x", "Sample observations", minSize = 2)
            val stats = FormulaMathHelpers.welfordStats(values)
            val sVar = stats.sampleVariance ?: throw DomainFailureException("Sample variance requires at least 2 data points.")
            success(
                scalarOutput(req, "sample_var", "Sample Variance", "s²", sVar, note = "n = ${stats.count}, Bessel (n - 1)"),
                scalarOutput(req, "mean_x", "Sample Mean", "x̄", stats.mean)
            )
        },

        singleMode(
            formulaId = "prob_std_dev",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                FormulaInputSchema.NumberList(
                    variableId = "data_x",
                    label = "Sample observations (xᵢ)",
                    symbol = "xᵢ",
                    minSize = 2,
                    helperText = "Requires at least 2 observations"
                )
            ),
            outputIds = listOf("sample_sd", "sample_var", "mean_x")
        ) { req ->
            val values = reqList(req, "data_x", "Sample observations", minSize = 2)
            val stats = FormulaMathHelpers.welfordStats(values)
            val sVar = stats.sampleVariance ?: throw DomainFailureException("Sample SD requires at least 2 data points.")
            val sSd = stats.sampleStdDev ?: throw DomainFailureException("Sample SD requires at least 2 data points.")
            success(
                scalarOutput(req, "sample_sd", "Sample Std Dev", "s", sSd, note = "n = ${stats.count}"),
                scalarOutput(req, "sample_var", "Sample Variance", "s²", sVar),
                scalarOutput(req, "mean_x", "Sample Mean", "x̄", stats.mean)
            )
        },

        singleMode(
            formulaId = "stat_z_score",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("obs_x", "Observed value x", "x"),
                scalarInput("mean_mu", "Distribution mean μ", "μ"),
                scalarInput("std_sigma", "Standard deviation σ (> 0)", "σ", VariableDataType.POSITIVE_REAL)
            ),
            outputIds = listOf("z_score")
        ) { req ->
            val x = reqScalar(req, "obs_x", "x")
            val mu = reqScalar(req, "mean_mu", "μ")
            val sigma = reqPositive(req, "std_sigma", "σ")
            success(scalarOutput(req, "z_score", "Z-Score", "z", (x - mu) / sigma))
        },

        singleMode(
            formulaId = "stat_coeff_variation",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("std_s", "Standard deviation s (≥ 0)", "s", VariableDataType.NON_NEGATIVE_REAL),
                scalarInput("mean_x", "Sample mean x̄ (≠ 0)", "x̄")
            ),
            outputIds = listOf("cv_pct")
        ) { req ->
            val s = reqNonNegative(req, "std_s", "s")
            val mean = reqNonZero(req, "mean_x", "x̄")
            success(scalarOutput(req, "cv_pct", "Coefficient of Variation", "CV", (s / abs(mean)) * 100.0, defaultUnit = "%"))
        },

        singleMode(
            formulaId = "stat_iqr",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("q1", "First quartile Q₁", "Q₁"),
                scalarInput("q3", "Third quartile Q₃ (≥ Q₁)", "Q₃")
            ),
            outputIds = listOf("iqr_out", "lower_fence", "upper_fence")
        ) { req ->
            val q1 = reqScalar(req, "q1", "Q₁")
            val q3 = reqScalar(req, "q3", "Q₃")
            if (q3 < q1) throw DomainFailureException("Third quartile Q₃ must be greater than or equal to Q₁.")
            val iqr = q3 - q1
            success(
                scalarOutput(req, "iqr_out", "Interquartile Range", "IQR", iqr),
                scalarOutput(req, "lower_fence", "Lower Outlier Fence", "Q₁-1.5·IQR", q1 - 1.5 * iqr),
                scalarOutput(req, "upper_fence", "Upper Outlier Fence", "Q₃+1.5·IQR", q3 + 1.5 * iqr)
            )
        },

        singleMode(
            formulaId = "stat_pearson_r",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                FormulaInputSchema.PairedList(
                    variableId = "xy_pairs",
                    xVariableId = "data_x",
                    yVariableId = "data_y",
                    label = "Paired Observations (xᵢ, yᵢ)",
                    xLabel = "xᵢ",
                    yLabel = "yᵢ",
                    minSize = 2,
                    helperText = "At least 2 pairs with non-zero variance in both x and y"
                )
            ),
            outputIds = listOf("corr_r", "r_squared")
        ) { req ->
            val (xs, ys) = reqPairedList(req, "xy_pairs", "data_x", "data_y", "Paired observations", minSize = 2)
            val statsX = FormulaMathHelpers.welfordStats(xs)
            val statsY = FormulaMathHelpers.welfordStats(ys)
            if (statsX.m2 == 0.0 || statsY.m2 == 0.0) {
                throw DomainFailureException("Pearson r is undefined when either x or y has zero variance (constant values).")
            }
            var cov = 0.0
            for (i in xs.indices) cov += (xs[i] - statsX.mean) * (ys[i] - statsY.mean)
            val r = (cov / sqrt(statsX.m2 * statsY.m2)).coerceIn(-1.0, 1.0)
            success(
                scalarOutput(req, "corr_r", "Pearson Correlation", "r", r),
                scalarOutput(req, "r_squared", "Coefficient of Determination", "r²", r * r)
            )
        },

        singleMode(
            formulaId = "stat_linear_regression",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                FormulaInputSchema.PairedList(
                    variableId = "xy_pairs",
                    xVariableId = "data_x",
                    yVariableId = "data_y",
                    label = "Paired Data (xᵢ, yᵢ)",
                    xLabel = "xᵢ",
                    yLabel = "yᵢ",
                    minSize = 2,
                    helperText = "At least 2 pairs with non-zero variance in x"
                ),
                scalarInput("predict_x", "Predict ŷ at x (optional)", "x", required = false)
            ),
            outputIds = listOf("slope_b1", "intercept_b0", "r_squared", "y_hat")
        ) { req ->
            val (xs, ys) = reqPairedList(req, "xy_pairs", "data_x", "data_y", "Paired data", minSize = 2)
            val statsX = FormulaMathHelpers.welfordStats(xs)
            val statsY = FormulaMathHelpers.welfordStats(ys)
            if (statsX.m2 == 0.0) {
                throw DomainFailureException("Regression slope is undefined when all x values are identical (Σ(xᵢ - x̄)² = 0).")
            }
            var sxy = 0.0
            for (i in xs.indices) sxy += (xs[i] - statsX.mean) * (ys[i] - statsY.mean)
            val b1 = sxy / statsX.m2
            val b0 = statsY.mean - b1 * statsX.mean
            val r2 = if (statsY.m2 == 0.0) 1.0 else ((sxy * sxy) / (statsX.m2 * statsY.m2)).coerceIn(0.0, 1.0)
            val px = optScalar(req, "predict_x")
            val outputs = mutableListOf(
                scalarOutput(req, "slope_b1", "Slope", "b₁", b1),
                scalarOutput(req, "intercept_b0", "Intercept", "b₀", b0),
                scalarOutput(req, "r_squared", "R-squared", "r²", r2)
            )
            if (px != null) {
                outputs.add(scalarOutput(req, "y_hat", "Prediction at x = ${FormulaMathHelpers.formatDouble(px)}", "ŷ", b0 + b1 * px))
            }
            FormulaCalculationResult.Success(outputs)
        },

        // ==================== PROBABILITY (10 executable: 4 T1, 5 T2, 1 T3) ====================
        singleMode(
            formulaId = "prob_classical",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("n_a", "Favorable outcomes n(A)", "n(A)", VariableDataType.NON_NEGATIVE_INTEGER),
                scalarInput("n_s", "Total outcomes n(S) (> 0)", "n(S)", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("p_a")
        ) { req ->
            val nA = reqNonNegativeInt(req, "n_a", "n(A)")
            val nS = reqPositiveInt(req, "n_s", "n(S)")
            if (nA > nS) throw DomainFailureException("Favorable outcomes n(A) cannot exceed total outcomes n(S).")
            val p = nA.toDouble() / nS.toDouble()
            success(scalarOutput(req, "p_a", "Probability P(A)", "P(A)", p, note = "${FormulaMathHelpers.formatDouble(p * 100.0)}%"))
        },

        singleMode(
            formulaId = "prob_complement",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("p_a", "Probability P(A) [0–1]", "P(A)", VariableDataType.PROBABILITY)
            ),
            outputIds = listOf("p_not_a")
        ) { req ->
            val pA = reqProbability(req, "p_a", "P(A)")
            success(scalarOutput(req, "p_not_a", "Complement P(A')", "P(A')", 1.0 - pA))
        },

        singleMode(
            formulaId = "prob_addition",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("p_a", "P(A) [0–1]", "P(A)", VariableDataType.PROBABILITY),
                scalarInput("p_b", "P(B) [0–1]", "P(B)", VariableDataType.PROBABILITY),
                scalarInput("p_a_intersect_b", "P(A ∩ B) overlap", "P(A∩B)", VariableDataType.PROBABILITY)
            ),
            outputIds = listOf("p_a_union_b")
        ) { req ->
            val pA = reqProbability(req, "p_a", "P(A)")
            val pB = reqProbability(req, "p_b", "P(B)")
            val pAB = reqProbability(req, "p_a_intersect_b", "P(A ∩ B)")
            val minOverlap = maxOf(0.0, pA + pB - 1.0)
            val maxOverlap = minOf(pA, pB)
            if (pAB < minOverlap - 1e-12 || pAB > maxOverlap + 1e-12) {
                throw DomainFailureException(
                    "Invalid overlap P(A ∩ B): Fréchet bounds require ${FormulaMathHelpers.formatDouble(minOverlap)} ≤ P(A ∩ B) ≤ ${FormulaMathHelpers.formatDouble(maxOverlap)}."
                )
            }
            val union = (pA + pB - pAB).coerceIn(0.0, 1.0)
            success(scalarOutput(req, "p_a_union_b", "Union P(A ∪ B)", "P(A∪B)", union))
        },

        singleMode(
            formulaId = "prob_conditional",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("p_a_intersect_b", "Joint P(A ∩ B)", "P(A∩B)", VariableDataType.PROBABILITY),
                scalarInput("p_b", "Conditioning P(B) (> 0)", "P(B)", VariableDataType.PROBABILITY)
            ),
            outputIds = listOf("p_a_given_b")
        ) { req ->
            val pAB = reqProbability(req, "p_a_intersect_b", "P(A ∩ B)")
            val pB = reqProbability(req, "p_b", "P(B)")
            if (pB == 0.0) throw DomainFailureException("Conditioning probability P(B) must be strictly greater than 0.")
            if (pAB > pB + 1e-12) throw DomainFailureException("Joint probability P(A ∩ B) cannot exceed P(B).")
            val result = (pAB / pB).coerceIn(0.0, 1.0)
            success(scalarOutput(req, "p_a_given_b", "Conditional P(A|B)", "P(A|B)", result))
        },

        singleMode(
            formulaId = "prob_bayes",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("p_b_given_a", "Likelihood P(B|A)", "P(B|A)", VariableDataType.PROBABILITY),
                scalarInput("p_a", "Prior P(A)", "P(A)", VariableDataType.PROBABILITY),
                scalarInput("p_b", "Evidence P(B) (> 0)", "P(B)", VariableDataType.PROBABILITY)
            ),
            outputIds = listOf("p_a_given_b")
        ) { req ->
            val pBgA = reqProbability(req, "p_b_given_a", "P(B|A)")
            val pA = reqProbability(req, "p_a", "P(A)")
            val pB = reqProbability(req, "p_b", "P(B)")
            if (pB == 0.0) throw DomainFailureException("Evidence probability P(B) must be strictly greater than 0.")
            val joint = pBgA * pA
            if (joint > pB + 1e-12) {
                throw DomainFailureException("Inconsistent probabilities: P(B|A)·P(A) = ${FormulaMathHelpers.formatDouble(joint)} exceeds P(B).")
            }
            success(scalarOutput(req, "p_a_given_b", "Posterior P(A|B)", "P(A|B)", (joint / pB).coerceIn(0.0, 1.0)))
        },

        singleMode(
            formulaId = "prob_permutations",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("count_n", "Total items n (≥ 0)", "n", VariableDataType.NON_NEGATIVE_INTEGER),
                scalarInput("count_r", "Selected r (0 ≤ r ≤ n)", "r", VariableDataType.NON_NEGATIVE_INTEGER)
            ),
            outputIds = listOf("perm_out")
        ) { req ->
            val n = reqNonNegativeInt(req, "count_n", "n")
            val r = reqNonNegativeInt(req, "count_r", "r")
            if (r > n) throw DomainFailureException("Selected count r cannot exceed total items n (requires 0 ≤ r ≤ n).")
            val exact = FormulaMathHelpers.permutationsExact(n, r)
            success(OutputItem("perm_out", "Permutations P(n, r)", "P(n,r)", SolverValue.ExactInteger(exact, exact.toDouble())))
        },

        singleMode(
            formulaId = "prob_combinations",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("count_n", "Total items n (≥ 0)", "n", VariableDataType.NON_NEGATIVE_INTEGER),
                scalarInput("count_r", "Selected r (0 ≤ r ≤ n)", "r", VariableDataType.NON_NEGATIVE_INTEGER)
            ),
            outputIds = listOf("comb_out")
        ) { req ->
            val n = reqNonNegativeInt(req, "count_n", "n")
            val r = reqNonNegativeInt(req, "count_r", "r")
            if (r > n) throw DomainFailureException("Selected count r cannot exceed total items n (requires 0 ≤ r ≤ n).")
            val exact = FormulaMathHelpers.combinationsExact(n, r)
            success(OutputItem("comb_out", "Combinations C(n, r)", "C(n,r)", SolverValue.ExactInteger(exact, exact.toDouble())))
        },

        singleMode(
            formulaId = "prob_expected_value",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                FormulaInputSchema.PairedList(
                    variableId = "xp_pairs",
                    xVariableId = "outcomes_x",
                    yVariableId = "probs_p",
                    label = "Outcomes & Probabilities",
                    xLabel = "Outcome (xᵢ)",
                    yLabel = "P(X = xᵢ)",
                    minSize = 1,
                    yElementType = VariableDataType.PROBABILITY,
                    requireUnitYSum = true,
                    helperText = "Probabilities must be in [0, 1] and sum to 1"
                )
            ),
            outputIds = listOf("expected_x", "var_x")
        ) { req ->
            val (xs, ps) = reqPairedList(req, "xp_pairs", "outcomes_x", "probs_p", "Outcomes & Probabilities", minSize = 1)
            var pSum = 0.0
            for (i in ps.indices) {
                if (ps[i] < 0.0 || ps[i] > 1.0) {
                    throw FieldValidationException("xp_pairs", "Probability at row ${i + 1} must be in [0, 1].")
                }
                pSum += ps[i]
            }
            if (abs(pSum - 1.0) > 1e-4) {
                throw DomainFailureException("Probabilities must sum to 1 (current sum = ${FormulaMathHelpers.formatDouble(pSum)}).")
            }
            var mean = 0.0
            for (i in xs.indices) mean += xs[i] * ps[i]
            var variance = 0.0
            for (i in xs.indices) {
                val diff = xs[i] - mean
                variance += diff * diff * ps[i]
            }
            success(
                scalarOutput(req, "expected_x", "Expected Value E[X]", "E[X]", mean),
                scalarOutput(req, "var_x", "Variance Var(X)", "Var(X)", variance.coerceAtLeast(0.0))
            )
        },

        singleMode(
            formulaId = "prob_binomial_dist",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("trials_n", "Trials n (≥ 0)", "n", VariableDataType.NON_NEGATIVE_INTEGER),
                scalarInput("successes_k", "Successes k (0 ≤ k ≤ n)", "k", VariableDataType.NON_NEGATIVE_INTEGER),
                scalarInput("prob_p", "Success probability p [0–1]", "p", VariableDataType.PROBABILITY)
            ),
            outputIds = listOf("pmf_out", "mean_out", "var_out")
        ) { req ->
            val nLong = reqNonNegativeInt(req, "trials_n", "n")
            val kLong = reqNonNegativeInt(req, "successes_k", "k")
            if (nLong > Int.MAX_VALUE || kLong > Int.MAX_VALUE) throw OverflowFailureException("n or k exceeds integer limit.")
            val n = nLong.toInt()
            val k = kLong.toInt()
            if (k > n) throw DomainFailureException("Successes k cannot exceed number of trials n.")
            val p = reqProbability(req, "prob_p", "p")
            val pmf = FormulaMathHelpers.binomialPmf(n, k, p)
            val mean = n * p
            val variance = n * p * (1.0 - p)
            success(
                scalarOutput(req, "pmf_out", "Probability P(X = k)", "P(X=k)", pmf, note = "Log-space exact"),
                scalarOutput(req, "mean_out", "Mean (n·p)", "μ", mean),
                scalarOutput(req, "var_out", "Variance (n·p·(1-p))", "σ²", variance)
            )
        },

        singleMode(
            formulaId = "prob_poisson_dist",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(eulerConst),
            inputs = listOf(
                scalarInput("lambda", "Average rate λ (> 0)", "λ", VariableDataType.POSITIVE_REAL),
                scalarInput("events_k", "Event count k (≥ 0)", "k", VariableDataType.NON_NEGATIVE_INTEGER)
            ),
            outputIds = listOf("pmf_out")
        ) { req ->
            val lambda = reqPositive(req, "lambda", "λ")
            val kLong = reqNonNegativeInt(req, "events_k", "k")
            if (kLong > Int.MAX_VALUE) throw OverflowFailureException("k exceeds integer limit.")
            val pmf = FormulaMathHelpers.poissonPmf(lambda, kLong.toInt())
            success(scalarOutput(req, "pmf_out", "Probability P(X = k)", "P(X=k)", pmf, note = "Log-space exact"))
        },

        // ==================== COMMERCIAL MATH (9 executable: 6 T1, 3 T2) ====================
        singleMode(
            formulaId = "fin_simple_interest",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("principal_p", "Principal P", "P", VariableDataType.POSITIVE_REAL),
                scalarInput("rate_r_pct", "Annual rate r (%)", "r", unitLabel = "%", dimension = UnitDimension.PERCENT, helperText = "e.g., enter 5 for 5%"),
                scalarInput("time_t", "Time t (years)", "t", VariableDataType.NON_NEGATIVE_REAL, unitLabel = "yr")
            ),
            outputIds = listOf("interest_i", "amount_a")
        ) { req ->
            val p = reqPositive(req, "principal_p", "Principal P")
            val r = reqScalar(req, "rate_r_pct", "Annual rate (%)") / 100.0
            val t = reqNonNegative(req, "time_t", "Time t")
            val interest = p * r * t
            val amount = p + interest
            success(
                scalarOutput(req, "interest_i", "Simple Interest", "I", interest),
                scalarOutput(req, "amount_a", "Total Amount", "A", amount)
            )
        },

        singleMode(
            formulaId = "fin_compound_interest",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("principal_p", "Principal P", "P", VariableDataType.POSITIVE_REAL),
                scalarInput("rate_r_pct", "Annual rate r (%)", "r", unitLabel = "%", dimension = UnitDimension.PERCENT, helperText = "e.g., enter 6 for 6%"),
                scalarInput("periods_n", "Compounds/year n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER),
                scalarInput("time_t", "Time t (years)", "t", VariableDataType.NON_NEGATIVE_REAL, unitLabel = "yr")
            ),
            outputIds = listOf("amount_a", "interest_ci")
        ) { req ->
            val p = reqPositive(req, "principal_p", "Principal P")
            val r = reqScalar(req, "rate_r_pct", "Annual rate (%)") / 100.0
            val n = reqPositiveInt(req, "periods_n", "Compounds/year n")
            val t = reqNonNegative(req, "time_t", "Time t")
            val base = 1.0 + r / n.toDouble()
            if (base <= 0.0) throw DomainFailureException("Growth factor 1 + r/n must be positive (requires r > -${n * 100}%).")
            val amount = p * exp(n.toDouble() * t * Math.log1p(r / n.toDouble()))
            success(
                scalarOutput(req, "amount_a", "Final Amount", "A", amount),
                scalarOutput(req, "interest_ci", "Compound Interest", "CI", amount - p)
            )
        },

        singleMode(
            formulaId = "fin_continuous_compound",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(eulerConst),
            inputs = listOf(
                scalarInput("principal_p", "Principal P", "P", VariableDataType.POSITIVE_REAL),
                scalarInput("rate_r_pct", "Annual rate r (%)", "r", unitLabel = "%", dimension = UnitDimension.PERCENT, helperText = "e.g., enter 5 for 5%"),
                scalarInput("time_t", "Time t (years)", "t", VariableDataType.NON_NEGATIVE_REAL, unitLabel = "yr")
            ),
            outputIds = listOf("amount_a")
        ) { req ->
            val p = reqPositive(req, "principal_p", "Principal P")
            val r = reqScalar(req, "rate_r_pct", "Annual rate (%)") / 100.0
            val t = reqNonNegative(req, "time_t", "Time t")
            val exponent = r * t
            if (exponent > 709.0) throw OverflowFailureException("Continuous compounding factor overflows numeric range.")
            success(scalarOutput(req, "amount_a", "Accumulated Amount", "A", p * exp(exponent)))
        },

        singleMode(
            formulaId = "fin_profit_loss_pct",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("selling_price", "Selling Price (SP)", "SP", VariableDataType.NON_NEGATIVE_REAL),
                scalarInput("cost_price", "Cost Price (CP > 0)", "CP", VariableDataType.POSITIVE_REAL)
            ),
            outputIds = listOf("profit_pct", "profit_abs")
        ) { req ->
            val sp = reqNonNegative(req, "selling_price", "Selling Price")
            val cp = reqPositive(req, "cost_price", "Cost Price")
            val profit = sp - cp
            val pct = (profit / cp) * 100.0
            val note = when {
                profit > 0.0 -> "Profit"
                profit < 0.0 -> "Loss"
                else -> "Break-even"
            }
            success(
                scalarOutput(req, "profit_pct", "Profit / Loss %", "Profit%", pct, defaultUnit = "%", note = note),
                scalarOutput(req, "profit_abs", "Net Profit / Loss", "SP-CP", profit)
            )
        },

        singleMode(
            formulaId = "fin_gross_margin",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("revenue", "Revenue (> 0)", "Rev", VariableDataType.POSITIVE_REAL),
                scalarInput("cost", "Cost of goods sold", "Cost", VariableDataType.NON_NEGATIVE_REAL)
            ),
            outputIds = listOf("margin_pct", "gross_profit")
        ) { req ->
            val rev = reqPositive(req, "revenue", "Revenue")
            val cost = reqNonNegative(req, "cost", "Cost")
            val profit = rev - cost
            val margin = (profit / rev) * 100.0
            success(
                scalarOutput(req, "margin_pct", "Gross Margin %", "Margin%", margin, defaultUnit = "%"),
                scalarOutput(req, "gross_profit", "Gross Profit", "Profit", profit)
            )
        },

        singleMode(
            formulaId = "fin_discount",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("marked_price", "Marked Price (MP)", "MP", VariableDataType.NON_NEGATIVE_REAL),
                scalarInput("discount_pct", "Discount d (%)", "d", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.PERCENT, "%")
            ),
            outputIds = listOf("sale_price", "discount_amt")
        ) { req ->
            val mp = reqNonNegative(req, "marked_price", "Marked Price")
            val d = reqNonNegative(req, "discount_pct", "Discount %")
            val discountAmt = mp * (d / 100.0)
            val salePrice = mp - discountAmt
            val warnings = if (d > 100.0) listOf("Discount exceeds 100%, resulting in a negative sale price.") else emptyList()
            success(
                scalarOutput(req, "sale_price", "Sale Price", "Sale", salePrice),
                scalarOutput(req, "discount_amt", "Discount Amount", "Disc", discountAmt),
                warnings = warnings
            )
        },

        singleMode(
            formulaId = "fin_cagr",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("ending_val", "Ending Value (EV > 0)", "EV", VariableDataType.POSITIVE_REAL),
                scalarInput("beginning_val", "Beginning Value (BV > 0)", "BV", VariableDataType.POSITIVE_REAL),
                scalarInput("years_n", "Years n (> 0)", "n", VariableDataType.POSITIVE_REAL)
            ),
            outputIds = listOf("cagr_pct")
        ) { req ->
            val ev = reqPositive(req, "ending_val", "Ending Value")
            val bv = reqPositive(req, "beginning_val", "Beginning Value")
            val n = reqPositive(req, "years_n", "Years n")
            val cagr = expm1(ln(ev / bv) / n) * 100.0
            success(scalarOutput(req, "cagr_pct", "CAGR", "CAGR", cagr, defaultUnit = "%"))
        },

        singleMode(
            formulaId = "fin_emi",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("principal_p", "Loan principal P", "P", VariableDataType.POSITIVE_REAL),
                scalarInput("rate_r_pct", "Periodic rate r (%)", "r", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.PERCENT, "%", helperText = "Monthly rate % (annual ÷ 12); enter 0 for 0% loan"),
                scalarInput("periods_n", "Installments n (≥ 1)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("emi_out", "total_paid", "total_interest")
        ) { req ->
            val p = reqPositive(req, "principal_p", "Principal P")
            val r = reqNonNegative(req, "rate_r_pct", "Periodic rate (%)") / 100.0
            val n = reqPositiveInt(req, "periods_n", "Installments n")
            val emi = if (r == 0.0) {
                p / n.toDouble()
            } else {
                // Stable computation via expm1(n * log1p(r)) avoiding cancellation for tiny r
                val logFactor = n.toDouble() * Math.log1p(r)
                if (logFactor > 709.0) {
                    // For huge n*r, (1+r)^n / ((1+r)^n - 1) -> 1
                    p * r
                } else {
                    val denom = expm1(logFactor)
                    p * r * (1.0 + denom) / denom
                }
            }
            val totalPaid = emi * n.toDouble()
            val totalInterest = (totalPaid - p).coerceAtLeast(0.0)
            val note = if (r == 0.0) "Zero-interest case: EMI = P / n" else null
            success(
                scalarOutput(req, "emi_out", "Periodic Payment (EMI)", "EMI", emi, note = note),
                scalarOutput(req, "total_paid", "Total Amount Paid", "Total", totalPaid),
                scalarOutput(req, "total_interest", "Total Interest Paid", "Interest", totalInterest)
            )
        },

        singleMode(
            formulaId = "fin_present_value",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            inputs = listOf(
                scalarInput("fv_in", "Future value FV", "FV"),
                scalarInput("rate_r_pct", "Discount rate r (%)", "r", unitLabel = "%", dimension = UnitDimension.PERCENT, helperText = "Must be > -100%"),
                scalarInput("periods_n", "Periods n (≥ 0)", "n", VariableDataType.NON_NEGATIVE_REAL)
            ),
            outputIds = listOf("pv_out")
        ) { req ->
            val fv = reqScalar(req, "fv_in", "Future value FV")
            val r = reqScalar(req, "rate_r_pct", "Discount rate (%)") / 100.0
            val n = reqNonNegative(req, "periods_n", "Periods n")
            if (r <= -1.0) throw DomainFailureException("Discount rate r must be strictly greater than -100% (1 + r > 0).")
            val pv = fv * exp(-n * Math.log1p(r))
            success(scalarOutput(req, "pv_out", "Present Value", "PV", pv))
        },

        // ==================== PHYSICS (14 executable: 8 T1, 6 T2) ====================
        singleMode(
            formulaId = "phys_kinematics_v",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("vel_v0", "Initial velocity v₀", "v₀", dimension = UnitDimension.SPEED, unitLabel = "m/s"),
                scalarInput("accel_a", "Acceleration a", "a", dimension = UnitDimension.ACCELERATION, unitLabel = "m/s²"),
                scalarInput("time_t", "Time t (≥ 0)", "t", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.TIME, "s")
            ),
            outputIds = listOf("vel_v")
        ) { req ->
            val v0 = reqScalar(req, "vel_v0", "v₀", UnitDimension.SPEED)
            val a = reqScalar(req, "accel_a", "a", UnitDimension.ACCELERATION)
            val t = reqNonNegative(req, "time_t", "t", UnitDimension.TIME)
            success(scalarOutput(req, "vel_v", "Final Velocity", "v", v0 + a * t, UnitDimension.SPEED))
        },

        singleMode(
            formulaId = "phys_kinematics",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("vel_v0", "Initial velocity v₀", "v₀", dimension = UnitDimension.SPEED, unitLabel = "m/s"),
                scalarInput("accel_a", "Acceleration a", "a", dimension = UnitDimension.ACCELERATION, unitLabel = "m/s²"),
                scalarInput("time_t", "Time t (≥ 0)", "t", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.TIME, "s")
            ),
            outputIds = listOf("disp_s")
        ) { req ->
            val v0 = reqScalar(req, "vel_v0", "v₀", UnitDimension.SPEED)
            val a = reqScalar(req, "accel_a", "a", UnitDimension.ACCELERATION)
            val t = reqNonNegative(req, "time_t", "t", UnitDimension.TIME)
            success(scalarOutput(req, "disp_s", "Displacement", "s", v0 * t + 0.5 * a * t * t, UnitDimension.LENGTH))
        },

        singleMode(
            formulaId = "phys_kinematics_v2",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("vel_v0", "Initial velocity v₀", "v₀", dimension = UnitDimension.SPEED, unitLabel = "m/s"),
                scalarInput("accel_a", "Acceleration a", "a", dimension = UnitDimension.ACCELERATION, unitLabel = "m/s²"),
                scalarInput("disp_s", "Displacement s", "s", dimension = UnitDimension.LENGTH, unitLabel = "m")
            ),
            outputIds = listOf("vel_v")
        ) { req ->
            val v0 = reqScalar(req, "vel_v0", "v₀", UnitDimension.SPEED)
            val a = reqScalar(req, "accel_a", "a", UnitDimension.ACCELERATION)
            val s = reqScalar(req, "disp_s", "s", UnitDimension.LENGTH)
            val v2 = v0 * v0 + 2.0 * a * s
            if (v2 < 0.0) throw DomainFailureException("v₀² + 2·a·s = ${FormulaMathHelpers.formatDouble(v2)} < 0; no real final velocity exists.")
            val vMag = sqrt(v2)
            if (vMag == 0.0) {
                success(scalarOutput(req, "vel_v", "Final Velocity", "v", 0.0, UnitDimension.SPEED))
            } else {
                val targetUnitId = req.outputUnits["vel_v"]
                val convertedMag = com.example.formula.FormulaUnitSupport.fromBase(vMag, UnitDimension.SPEED, targetUnitId)
                val unitSymbol = com.example.formula.FormulaUnitSupport.symbolFor(UnitDimension.SPEED, targetUnitId)
                success(
                    OutputItem(
                        "vel_v", "Final Velocity (± branches)", "v",
                        SolverValue.RootSet("±√(v₀² + 2as)", listOf(SolverValue.Scalar(convertedMag), SolverValue.Scalar(-convertedMag))),
                        unit = unitSymbol
                    )
                )
            }
        },

        singleMode(
            formulaId = "phys_newton2",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("mass_m", "Mass m", "m", VariableDataType.POSITIVE_REAL, UnitDimension.MASS, "kg"),
                scalarInput("accel_a", "Acceleration a", "a", dimension = UnitDimension.ACCELERATION, unitLabel = "m/s²")
            ),
            outputIds = listOf("force_f")
        ) { req ->
            val m = reqPositive(req, "mass_m", "Mass m", UnitDimension.MASS)
            val a = reqScalar(req, "accel_a", "Acceleration a", UnitDimension.ACCELERATION)
            success(scalarOutput(req, "force_f", "Net Force", "F", m * a, UnitDimension.FORCE))
        },

        singleMode(
            formulaId = "phys_momentum",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("mass_m", "Mass m", "m", VariableDataType.POSITIVE_REAL, UnitDimension.MASS, "kg"),
                scalarInput("vel_v", "Velocity v", "v", dimension = UnitDimension.SPEED, unitLabel = "m/s")
            ),
            outputIds = listOf("momentum_p")
        ) { req ->
            val m = reqPositive(req, "mass_m", "Mass m", UnitDimension.MASS)
            val v = reqScalar(req, "vel_v", "Velocity v", UnitDimension.SPEED)
            success(scalarOutput(req, "momentum_p", "Linear Momentum", "p", m * v, defaultUnit = "kg·m/s"))
        },

        singleMode(
            formulaId = "phys_work",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            requiresAngleUnit = true,
            inputs = listOf(
                scalarInput("force_f", "Force F", "F", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.FORCE, "N"),
                scalarInput("disp_d", "Displacement d", "d", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("angle_theta", "Angle θ", "θ", requiresAngleUnit = true)
            ),
            outputIds = listOf("work_w")
        ) { req ->
            val f = reqNonNegative(req, "force_f", "Force F", UnitDimension.FORCE)
            val d = reqNonNegative(req, "disp_d", "Displacement d", UnitDimension.LENGTH)
            val theta = reqScalar(req, "angle_theta", "Angle θ")
            val work = f * d * FormulaMathHelpers.cosSafe(theta, req.angleUnit)
            success(scalarOutput(req, "work_w", "Mechanical Work", "W", work, UnitDimension.ENERGY))
        },

        singleMode(
            formulaId = "phys_kinetic",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("mass_m", "Mass m", "m", VariableDataType.POSITIVE_REAL, UnitDimension.MASS, "kg"),
                scalarInput("speed_v", "Speed v (≥ 0)", "v", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.SPEED, "m/s")
            ),
            outputIds = listOf("kinetic_e")
        ) { req ->
            val m = reqPositive(req, "mass_m", "Mass m", UnitDimension.MASS)
            val v = reqNonNegative(req, "speed_v", "Speed v", UnitDimension.SPEED)
            success(scalarOutput(req, "kinetic_e", "Kinetic Energy", "KE", 0.5 * m * v * v, UnitDimension.ENERGY))
        },

        singleMode(
            formulaId = "phys_potential",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            constants = listOf(gravityConst),
            inputs = listOf(
                scalarInput("mass_m", "Mass m", "m", VariableDataType.POSITIVE_REAL, UnitDimension.MASS, "kg"),
                scalarInput("const_g", "Gravity g (editable)", "g", VariableDataType.POSITIVE_REAL, UnitDimension.ACCELERATION, "m/s²", defaultConstant = FormulaMathHelpers.STANDARD_GRAVITY),
                scalarInput("height_h", "Height h", "h", dimension = UnitDimension.LENGTH, unitLabel = "m")
            ),
            outputIds = listOf("potential_e")
        ) { req ->
            val m = reqPositive(req, "mass_m", "Mass m", UnitDimension.MASS)
            val g = reqPositive(req, "const_g", "Gravity g", UnitDimension.ACCELERATION, defaultValue = FormulaMathHelpers.STANDARD_GRAVITY)
            val h = reqScalar(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "potential_e", "Potential Energy", "PE", m * g * h, UnitDimension.ENERGY))
        },

        multiMode(
            formulaId = "phys_power",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            modes = listOf(
                modeDef(
                    modeId = "work_over_time",
                    label = "P = W / t",
                    inputs = listOf(
                        scalarInput("work_w", "Work W", "W", dimension = UnitDimension.ENERGY, unitLabel = "J"),
                        scalarInput("time_t", "Time t (> 0)", "t", VariableDataType.POSITIVE_REAL, UnitDimension.TIME, "s")
                    ),
                    outputIds = listOf("power_p")
                ) { req ->
                    val w = reqScalar(req, "work_w", "Work W", UnitDimension.ENERGY)
                    val t = reqPositive(req, "time_t", "Time t", UnitDimension.TIME)
                    success(scalarOutput(req, "power_p", "Mechanical Power", "P", w / t, UnitDimension.POWER))
                },
                modeDef(
                    modeId = "force_times_velocity",
                    label = "P = F · v",
                    inputs = listOf(
                        scalarInput("force_f", "Force F", "F", dimension = UnitDimension.FORCE, unitLabel = "N"),
                        scalarInput("vel_v", "Velocity v", "v", dimension = UnitDimension.SPEED, unitLabel = "m/s")
                    ),
                    outputIds = listOf("power_p")
                ) { req ->
                    val f = reqScalar(req, "force_f", "Force F", UnitDimension.FORCE)
                    val v = reqScalar(req, "vel_v", "Velocity v", UnitDimension.SPEED)
                    success(scalarOutput(req, "power_p", "Mechanical Power", "P", f * v, UnitDimension.POWER))
                }
            )
        ),

        singleMode(
            formulaId = "phys_gravitation",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            constants = listOf(bigGConst),
            inputs = listOf(
                scalarInput("mass_m1", "Mass m₁", "m₁", VariableDataType.POSITIVE_REAL, UnitDimension.MASS, "kg"),
                scalarInput("mass_m2", "Mass m₂", "m₂", VariableDataType.POSITIVE_REAL, UnitDimension.MASS, "kg"),
                scalarInput("dist_r", "Distance r (> 0)", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("force_f")
        ) { req ->
            val m1 = reqPositive(req, "mass_m1", "Mass m₁", UnitDimension.MASS)
            val m2 = reqPositive(req, "mass_m2", "Mass m₂", UnitDimension.MASS)
            val r = reqPositive(req, "dist_r", "Distance r", UnitDimension.LENGTH)
            // Compute in log space to prevent intermediate overflow/underflow for astronomical masses
            val force = exp(ln(FormulaMathHelpers.GRAVITATIONAL_CONSTANT) + ln(m1) + ln(m2) - 2.0 * ln(r))
            success(scalarOutput(req, "force_f", "Gravitational Force", "F", force, UnitDimension.FORCE))
        },

        singleMode(
            formulaId = "phys_density",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("mass_m", "Mass m (≥ 0)", "m", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.MASS, "kg"),
                scalarInput("volume_v", "Volume V (> 0)", "V", VariableDataType.POSITIVE_REAL, UnitDimension.VOLUME, "m³")
            ),
            outputIds = listOf("density_rho")
        ) { req ->
            val m = reqNonNegative(req, "mass_m", "Mass m", UnitDimension.MASS)
            val v = reqPositive(req, "volume_v", "Volume V", UnitDimension.VOLUME)
            success(scalarOutput(req, "density_rho", "Density", "ρ", m / v, UnitDimension.DENSITY))
        },

        multiMode(
            formulaId = "phys_ohm",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            modes = listOf(
                modeDef(
                    modeId = "solve_voltage",
                    label = "Find V = I · R",
                    inputs = listOf(
                        scalarInput("current_i", "Current I", "I", dimension = UnitDimension.CURRENT, unitLabel = "A"),
                        scalarInput("resistance_r", "Resistance R (≥ 0)", "R", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.RESISTANCE, "Ω")
                    ),
                    outputIds = listOf("voltage_v")
                ) { req ->
                    val i = reqScalar(req, "current_i", "Current I", UnitDimension.CURRENT)
                    val r = reqNonNegative(req, "resistance_r", "Resistance R", UnitDimension.RESISTANCE)
                    success(scalarOutput(req, "voltage_v", "Voltage", "V", i * r, UnitDimension.VOLTAGE))
                },
                modeDef(
                    modeId = "solve_current",
                    label = "Find I = V / R",
                    inputs = listOf(
                        scalarInput("voltage_v", "Voltage V", "V", dimension = UnitDimension.VOLTAGE, unitLabel = "V"),
                        scalarInput("resistance_r", "Resistance R (> 0)", "R", VariableDataType.POSITIVE_REAL, UnitDimension.RESISTANCE, "Ω")
                    ),
                    outputIds = listOf("current_i")
                ) { req ->
                    val v = reqScalar(req, "voltage_v", "Voltage V", UnitDimension.VOLTAGE)
                    val r = reqPositive(req, "resistance_r", "Resistance R", UnitDimension.RESISTANCE)
                    success(scalarOutput(req, "current_i", "Current", "I", v / r, UnitDimension.CURRENT))
                },
                modeDef(
                    modeId = "solve_resistance",
                    label = "Find R = V / I",
                    inputs = listOf(
                        scalarInput("voltage_v", "Voltage V", "V", dimension = UnitDimension.VOLTAGE, unitLabel = "V"),
                        scalarInput("current_i", "Current I (≠ 0)", "I", dimension = UnitDimension.CURRENT, unitLabel = "A")
                    ),
                    outputIds = listOf("resistance_r")
                ) { req ->
                    val v = reqScalar(req, "voltage_v", "Voltage V", UnitDimension.VOLTAGE)
                    val i = reqNonZero(req, "current_i", "Current I", UnitDimension.CURRENT)
                    val r = v / i
                    if (r < 0.0) throw DomainFailureException("For passive ohmic resistance, V and I must share the same sign (R ≥ 0).")
                    success(scalarOutput(req, "resistance_r", "Resistance", "R", r, UnitDimension.RESISTANCE))
                }
            )
        ),

        multiMode(
            formulaId = "phys_electric_power",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            modes = listOf(
                modeDef(
                    modeId = "vi",
                    label = "P = V · I",
                    inputs = listOf(
                        scalarInput("voltage_v", "Voltage V", "V", dimension = UnitDimension.VOLTAGE, unitLabel = "V"),
                        scalarInput("current_i", "Current I", "I", dimension = UnitDimension.CURRENT, unitLabel = "A")
                    ),
                    outputIds = listOf("power_p")
                ) { req ->
                    val v = reqScalar(req, "voltage_v", "Voltage V", UnitDimension.VOLTAGE)
                    val i = reqScalar(req, "current_i", "Current I", UnitDimension.CURRENT)
                    success(scalarOutput(req, "power_p", "Electrical Power", "P", v * i, UnitDimension.POWER))
                },
                modeDef(
                    modeId = "i2r",
                    label = "P = I² · R",
                    inputs = listOf(
                        scalarInput("current_i", "Current I", "I", dimension = UnitDimension.CURRENT, unitLabel = "A"),
                        scalarInput("resistance_r", "Resistance R (≥ 0)", "R", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.RESISTANCE, "Ω")
                    ),
                    outputIds = listOf("power_p")
                ) { req ->
                    val i = reqScalar(req, "current_i", "Current I", UnitDimension.CURRENT)
                    val r = reqNonNegative(req, "resistance_r", "Resistance R", UnitDimension.RESISTANCE)
                    success(scalarOutput(req, "power_p", "Electrical Power", "P", i * i * r, UnitDimension.POWER))
                },
                modeDef(
                    modeId = "v2r",
                    label = "P = V² / R",
                    inputs = listOf(
                        scalarInput("voltage_v", "Voltage V", "V", dimension = UnitDimension.VOLTAGE, unitLabel = "V"),
                        scalarInput("resistance_r", "Resistance R (> 0)", "R", VariableDataType.POSITIVE_REAL, UnitDimension.RESISTANCE, "Ω")
                    ),
                    outputIds = listOf("power_p")
                ) { req ->
                    val v = reqScalar(req, "voltage_v", "Voltage V", UnitDimension.VOLTAGE)
                    val r = reqPositive(req, "resistance_r", "Resistance R", UnitDimension.RESISTANCE)
                    success(scalarOutput(req, "power_p", "Electrical Power", "P", (v * v) / r, UnitDimension.POWER))
                }
            )
        ),

        singleMode(
            formulaId = "phys_wave",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("freq_f", "Frequency f (> 0)", "f", VariableDataType.POSITIVE_REAL, UnitDimension.FREQUENCY, "Hz"),
                scalarInput("wavelength_lambda", "Wavelength λ (> 0)", "λ", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("vel_v")
        ) { req ->
            val f = reqPositive(req, "freq_f", "Frequency f", UnitDimension.FREQUENCY)
            val lambda = reqPositive(req, "wavelength_lambda", "Wavelength λ", UnitDimension.LENGTH)
            success(scalarOutput(req, "vel_v", "Wave Speed", "v", f * lambda, UnitDimension.SPEED))
        }
    )

    private fun modeDef(
        modeId: String,
        label: String,
        inputs: List<FormulaInputSchema>,
        outputIds: List<String>,
        requiresAngleUnit: Boolean = false,
        block: (FormulaSolveRequest) -> FormulaCalculationResult
    ): FormulaModeRegistration {
        val mode = SolverMode(
            modeId = modeId,
            label = label,
            inputs = inputs,
            outputVariableIds = outputIds,
            requiresAngleUnit = requiresAngleUnit
        )
        return FormulaModeRegistration(mode = mode, solver = { req -> executeSafe { block(req) } })
    }

    private fun singleMode(
        formulaId: String,
        readiness: CalculationReadiness,
        inputs: List<FormulaInputSchema>,
        outputIds: List<String>,
        supportsUnitConversion: Boolean = false,
        constants: List<FormulaConstant> = emptyList(),
        requiresAngleUnit: Boolean = false,
        block: (FormulaSolveRequest) -> FormulaCalculationResult
    ): FormulaRegistration {
        val reg = modeDef("default", "Calculate", inputs, outputIds, requiresAngleUnit, block)
        return FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = formulaId,
                readiness = readiness,
                modes = listOf(reg.mode),
                supportsUnitConversion = supportsUnitConversion,
                constants = constants
            ),
            modeSolvers = listOf(reg)
        )
    }

    private fun multiMode(
        formulaId: String,
        readiness: CalculationReadiness,
        modes: List<FormulaModeRegistration>,
        supportsUnitConversion: Boolean = false,
        constants: List<FormulaConstant> = emptyList(),
        requiresAngleUnit: Boolean = false
    ): FormulaRegistration {
        val specModes = modes.map { it.mode.copy(requiresAngleUnit = it.mode.requiresAngleUnit || requiresAngleUnit) }
        return FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = formulaId,
                readiness = readiness,
                modes = specModes,
                supportsUnitConversion = supportsUnitConversion,
                constants = constants
            ),
            modeSolvers = modes
        )
    }
}
