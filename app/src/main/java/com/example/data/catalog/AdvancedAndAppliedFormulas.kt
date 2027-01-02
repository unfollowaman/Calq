package com.example.data.catalog

import com.example.formula.FormulaMathHelpers

/**
 * Verified formulas for Calculus, Statistics, Probability, Commercial Math, and Physics.
 * All original stable IDs (`calc_*`, `prob_*`, `phys_*`) are preserved verbatim.
 */
internal object AdvancedAndAppliedFormulas {

    val entries: List<FormulaEntry> = buildList {
        addAll(categoryFormulas(FormulaCategory.CALCULUS) {
            formula(
                id = "calc_power_deriv",
                name = "Power Rule (Derivative)",
                expression = "d/dx [xⁿ] = n · xⁿ⁻¹",
                plain = "d/dx(x^n) = n * x^(n - 1)",
                aliases = listOf("derivative of x to the n"),
                conditions = listOf("x ≠ 0 when n < 1"),
                explanation = "Differentiates power functions by multiplying by the exponent and decrementing the exponent by 1."
            ) {
                inp("x", "Independent variable (x ≠ 0 when n < 1)", "var_x")
                inp("n", "Any real constant exponent", "exp_n")
            }
            formula(
                id = "calc_product_rule",
                name = "Product Rule",
                expression = "d/dx [u · v] = u' · v + u · v'",
                plain = "d/dx(u * v) = u' * v + u * v'",
                aliases = listOf("Leibniz product rule"),
                explanation = "Finds the derivative of the product of two differentiable functions."
            ) {
                inp("u", "First differentiable function of x", "fn_u", type = FUNC)
                inp("v", "Second differentiable function of x", "fn_v", type = FUNC)
                mid("u'", "Derivative du/dx", "deriv_u", type = FUNC)
                mid("v'", "Derivative dv/dx", "deriv_v", type = FUNC)
            }
            formula(
                id = "calc_quotient_rule",
                name = "Quotient Rule",
                expression = "d/dx [u / v] = (u' · v - u · v') / v²",
                plain = "d/dx(u / v) = (u'*v - u*v') / v^2",
                aliases = listOf("derivative of a quotient"),
                conditions = listOf("v(x) ≠ 0"),
                explanation = "Differentiates the ratio of two differentiable functions wherever the denominator function v(x) is non-zero."
            ) {
                inp("u", "Numerator differentiable function of x", "fn_u", type = FUNC)
                inp("v", "Denominator differentiable function of x (v ≠ 0)", "fn_v", type = FUNC, rest = "v(x) ≠ 0")
                mid("u'", "Derivative du/dx", "deriv_u", type = FUNC)
                mid("v'", "Derivative dv/dx", "deriv_v", type = FUNC)
            }
            formula(
                id = "calc_chain_rule",
                name = "Chain Rule",
                expression = "d/dx [f(g(x))] = f'(g(x)) · g'(x)",
                plain = "d/dx(f(g(x))) = f'(g(x)) * g'(x)",
                aliases = listOf("composite function derivative"),
                explanation = "Computes the derivative of a composite function by multiplying the outer derivative evaluated at g(x) by the inner derivative."
            ) {
                inp("f", "Outer differentiable function", "fn_f", type = FUNC)
                inp("g", "Inner differentiable function", "fn_g", type = FUNC)
            }
            formula(
                id = "calc_exp_log_deriv",
                name = "Exponential & Natural Log Derivatives",
                expression = "d/dx [eˣ] = eˣ,  d/dx [ln(x)] = 1 / x",
                plain = "d/dx(e^x) = e^x, d/dx(ln(x)) = 1/x",
                aliases = listOf("derivative of e^x", "derivative of ln(x)"),
                conditions = listOf("x > 0 for d/dx [ln(x)]"),
                constants = listOf(CalqFormulaConstants.euler),
                explanation = "The natural exponential function equals its own derivative, while the natural logarithm differentiates to 1 / x for positive x."
            ) {
                inp("x", "Independent variable (x > 0 for ln(x))", "var_x")
                cnst("e", "Euler's number (≈ 2.71828)", "const_e", default = kotlin.math.E)
            }
            formula(
                id = "calc_trig_deriv",
                name = "Sine & Cosine Derivatives",
                expression = "d/dx [sin(x)] = cos(x),  d/dx [cos(x)] = -sin(x)",
                plain = "d/dx(sin(x)) = cos(x), d/dx(cos(x)) = -sin(x)",
                aliases = listOf("trigonometric derivatives"),
                conditions = listOf("x must be in radians"),
                explanation = "Basic derivatives of sine and cosine when the argument x is expressed in radians. Using degrees introduces an extra factor of π / 180."
            ) {
                inp("x", "Angle measured in radians", "angle_x", type = ANGLE, unit = "rad", dim = ANG)
            }
            formula(
                id = "calc_power_int",
                name = "Power Rule (Indefinite Integral)",
                expression = "∫ xⁿ dx = xⁿ⁺¹ / (n + 1) + C,  n ≠ -1",
                plain = "int(x^n dx) = x^(n + 1) / (n + 1) + C, n != -1",
                aliases = listOf("antiderivative power rule"),
                conditions = listOf("n ≠ -1"),
                explanation = "Antiderivative of xⁿ. For n = -1, ∫ (1/x) dx = ln|x| + C."
            ) {
                inp("n", "Real constant exponent (n ≠ -1)", "exp_n", rest = "n ≠ -1")
                cnst("C", "Constant of integration", "const_c", type = REAL)
            }
            formula(
                id = "calc_reciprocal_int",
                name = "Natural Log Integral",
                expression = "∫ (1 / x) dx = ln|x| + C",
                plain = "int(1/x dx) = ln(abs(x)) + C",
                aliases = listOf("integral of 1/x", "n = -1 power rule case"),
                conditions = listOf("x ≠ 0"),
                explanation = "Complements the power rule for integration at the excluded case n = -1. Absolute value ensures validity for both positive and negative intervals not containing 0."
            ) {
                inp("x", "Non-zero independent variable", "var_x", rest = "x ≠ 0")
                cnst("C", "Constant of integration", "const_c", type = REAL)
            }
            formula(
                id = "calc_exp_int",
                name = "Exponential Integral",
                expression = "∫ e^(a·x) dx = (1 / a) · e^(a·x) + C",
                plain = "int(e^(a*x) dx) = (1/a) * e^(a*x) + C",
                aliases = listOf("integral of e^ax"),
                conditions = listOf("a ≠ 0"),
                constants = listOf(CalqFormulaConstants.euler),
                explanation = "Integrates a scaled exponential function. For a = 1, ∫ eˣ dx = eˣ + C."
            ) {
                inp("a", "Non-zero constant coefficient", "coeff_a", rest = "a ≠ 0")
                inp("x", "Independent variable", "var_x")
                cnst("C", "Constant of integration", "const_c", type = REAL)
            }
            formula(
                id = "calc_by_parts",
                name = "Integration by Parts",
                expression = "∫ u dv = u · v - ∫ v du",
                plain = "int(u dv) = u*v - int(v du)",
                aliases = listOf("IBP formula", "product rule integral"),
                explanation = "Reverses the product rule for differentiation to transform a difficult product integral into a simpler one."
            ) {
                inp("u", "Chosen differentiable factor to differentiate", "fn_u", type = FUNC)
                inp("dv", "Remaining differential factor to integrate into v", "diff_dv", type = FUNC)
                mid("v", "Antiderivative ∫ dv", "fn_v", type = FUNC)
                mid("du", "Differential du = u'(x) dx", "diff_du", type = FUNC)
            }
            formula(
                id = "calc_ftc",
                name = "Fundamental Theorem of Calculus",
                expression = "∫ₐᵇ f(x) dx = F(b) - F(a)",
                plain = "int(a..b, f(x) dx) = F(b) - F(a)",
                aliases = listOf("FTC", "definite integral evaluation"),
                conditions = listOf("f is continuous on [a, b]", "F'(x) = f(x)"),
                explanation = "Links differentiation and definite integration, allowing exact evaluation of signed area under a curve."
            ) {
                inp("f", "Continuous function on [a, b]", "fn_f", type = FUNC)
                mid("F", "Any antiderivative of f (F' = f)", "antideriv_F", type = FUNC)
                inp("a", "Lower limit of integration", "limit_a")
                inp("b", "Upper limit of integration", "limit_b")
            }
            formula(
                id = "calc_taylor",
                name = "Maclaurin Series Expansion",
                expression = "f(x) = Σ [f⁽ⁿ⁾(0) / n!] · xⁿ  (n = 0 to ∞)",
                plain = "f(x) = sum(n=0..inf, f^(n)(0) / n! * x^n)",
                aliases = listOf("Taylor series at zero", "power series approximation"),
                conditions = listOf("Valid within the series radius of convergence"),
                explanation = "Approximates an infinitely differentiable function around x = 0 as a polynomial power series. General Taylor series replaces 0 with center a and xⁿ with (x - a)ⁿ."
            ) {
                inp("f⁽ⁿ⁾(0)", "nth derivative of f evaluated at x = 0", "deriv_at_0")
                idx("n", "Non-negative integer summation index (0, 1, 2, …)", "idx_n", type = NONNEG_INT)
                mid("n!", "Factorial of n (0! = 1)", "fact_n", type = POS_INT)
                inp("x", "Point within the radius of convergence", "var_x")
            }
        })
        addAll(categoryFormulas(FormulaCategory.STATISTICS) {
            formula(
                id = "prob_mean",
                name = "Arithmetic Mean",
                expression = "x̄ = (1 / n) · Σ xᵢ",
                plain = "x_bar = (1/n) * sum(x_i)",
                readiness = STRUCTURED,
                aliases = listOf("average", "sample mean"),
                conditions = listOf("n ≥ 1"),
                explanation = "Measures central tendency by dividing the sum of all data values by the sample count."
            ) {
                out("x̄", "Arithmetic mean of the dataset", "mean_x")
                inp("xᵢ", "List of data values", "data_x", type = NUM_LIST)
                mid("n", "Number of observations (computed automatically)", "count_n", type = POS_INT, rest = "n ≥ 1")
            }
            formula(
                id = "stat_pop_variance",
                name = "Population Variance",
                expression = "σ² = (1 / N) · Σ (xᵢ - μ)²",
                plain = "sigma^2 = (1/N) * sum((x_i - mu)^2)",
                readiness = STRUCTURED,
                aliases = listOf("population dispersion", "sigma squared"),
                conditions = listOf("N ≥ 1"),
                explanation = "Measures average squared deviation from the true mean using Welford's algorithm for numerical stability. Distinct from sample variance, which divides by n - 1."
            ) {
                out("σ²", "Population variance", "pop_var", type = NONNEG)
                inp("xᵢ", "Values in the entire population", "data_x", type = NUM_LIST)
                out("μ", "Population mean (derived from dataset)", "mean_mu")
                mid("N", "Total population size (N ≥ 1)", "count_n", type = POS_INT, rest = "N ≥ 1")
            }
            formula(
                id = "stat_sample_variance",
                name = "Sample Variance",
                expression = "s² = Σ (xᵢ - x̄)² / (n - 1)",
                plain = "s^2 = sum((x_i - x_bar)^2) / (n - 1)",
                readiness = STRUCTURED,
                aliases = listOf("unbiased variance", "Bessel variance"),
                conditions = listOf("n > 1"),
                explanation = "Estimates population variance from a subset using Bessel's correction (n - 1) and Welford's online algorithm."
            ) {
                out("s²", "Sample variance", "sample_var", type = NONNEG)
                inp("xᵢ", "Sample observations (at least 2 values)", "data_x", type = NUM_LIST)
                out("x̄", "Sample mean (derived from dataset)", "mean_x")
                mid("n", "Sample size (n > 1)", "count_n", type = POS_INT, rest = "n > 1")
            }
            formula(
                id = "prob_std_dev",
                name = "Sample Standard Deviation",
                expression = "s = √(Σ (xᵢ - x̄)² / (n - 1))",
                plain = "s = sqrt(sum((x_i - x_bar)^2) / (n - 1))",
                readiness = STRUCTURED,
                aliases = listOf("SD formula", "standard deviation"),
                conditions = listOf("n > 1"),
                explanation = "Quantifies spread around the sample mean using Bessel's correction (n - 1) and Welford's numerically stable algorithm."
            ) {
                out("s", "Sample standard deviation", "sample_sd", type = NONNEG)
                out("s²", "Sample variance", "sample_var", type = NONNEG)
                inp("xᵢ", "Sample observations (at least 2 values)", "data_x", type = NUM_LIST)
                out("x̄", "Sample mean (derived from dataset)", "mean_x")
                mid("n", "Sample size (n > 1)", "count_n", type = POS_INT, rest = "n > 1")
            }
            formula(
                id = "stat_z_score",
                name = "Standard Score (Z-Score)",
                expression = "z = (x - μ) / σ",
                plain = "z = (x - mu) / sigma",
                readiness = DIRECT,
                aliases = listOf("standardization", "z value"),
                conditions = listOf("σ > 0"),
                explanation = "Expresses how far a value sits above or below the mean in units of standard deviation, enabling comparison across different scales."
            ) {
                out("z", "Number of standard deviations from the mean", "z_score")
                inp("x", "Observed data value", "obs_x")
                inp("μ", "Mean of the distribution", "mean_mu")
                inp("σ", "Standard deviation (σ > 0)", "std_sigma", type = POS, rest = "σ > 0")
            }
            formula(
                id = "stat_coeff_variation",
                name = "Coefficient of Variation",
                expression = "CV = (s / |x̄|) × 100%",
                plain = "CV = (s / abs(x_bar)) * 100%",
                readiness = DIRECT,
                aliases = listOf("relative standard deviation", "RSD"),
                conditions = listOf("s ≥ 0", "x̄ ≠ 0"),
                explanation = "Compares variability across datasets with different units or widely differing means."
            ) {
                out("CV", "Unitless relative dispersion (%)", "cv_pct", type = NONNEG, unit = "%", dim = PCT)
                inp("s", "Sample standard deviation (s ≥ 0)", "std_s", type = NONNEG)
                inp("x̄", "Sample mean (x̄ ≠ 0)", "mean_x", rest = "x̄ ≠ 0")
            }
            formula(
                id = "stat_iqr",
                name = "Interquartile Range (IQR)",
                expression = "IQR = Q₃ - Q₁",
                plain = "IQR = Q3 - Q1",
                readiness = DIRECT,
                aliases = listOf("middle 50 percent spread", "quartile range"),
                conditions = listOf("Q₃ ≥ Q₁"),
                explanation = "Measures statistical dispersion robustly against extreme outliers. Values below Q₁ - 1.5·IQR or above Q₃ + 1.5·IQR are commonly flagged as outliers."
            ) {
                out("IQR", "Spread of the middle 50% of ordered data", "iqr_out", type = NONNEG)
                inp("Q₁", "First (25th percentile) quartile", "q1")
                inp("Q₃", "Third (75th percentile) quartile (Q₃ ≥ Q₁)", "q3", rest = "Q₃ ≥ Q₁")
                out("Lower Fence", "Outlier lower fence Q₁ - 1.5·IQR", "lower_fence")
                out("Upper Fence", "Outlier upper fence Q₃ + 1.5·IQR", "upper_fence")
            }
            formula(
                id = "stat_pearson_r",
                name = "Pearson Correlation Coefficient",
                expression = "r = Σ((xᵢ - x̄)(yᵢ - ȳ)) / √(Σ(xᵢ - x̄)² · Σ(yᵢ - ȳ)²)",
                plain = "r = sum((x_i-x_bar)*(y_i-y_bar)) / sqrt(sum((x_i-x_bar)^2) * sum((y_i-y_bar)^2))",
                readiness = STRUCTURED,
                aliases = listOf("correlation r", "linear correlation"),
                conditions = listOf("n ≥ 2", "Both x and y have non-zero variance"),
                explanation = "Measures strength and direction of a linear relationship between two variables. r = +1 is perfect positive correlation, -1 perfect negative, and 0 no linear correlation."
            ) {
                out("r", "Linear correlation coefficient in [-1, 1]", "corr_r")
                out("r²", "Coefficient of determination", "r_squared", type = PROB)
                inp("(xᵢ, yᵢ)", "Paired observations (at least 2 pairs)", "xy_pairs", type = PAIRED_LIST)
                inp("xᵢ", "x-values", "data_x", type = NUM_LIST)
                inp("yᵢ", "y-values", "data_y", type = NUM_LIST)
                mid("x̄", "Mean of x", "mean_x")
                mid("ȳ", "Mean of y", "mean_y")
            }
            formula(
                id = "stat_linear_regression",
                name = "Simple Linear Regression (Slope)",
                expression = "b₁ = Σ((xᵢ - x̄)(yᵢ - ȳ)) / Σ(xᵢ - x̄)²,  ŷ = b₀ + b₁·x",
                plain = "b1 = sum((x_i-x_bar)*(y_i-y_bar)) / sum((x_i-x_bar)^2), y_hat = b0 + b1*x",
                readiness = STRUCTURED,
                aliases = listOf("least squares line", "best fit slope"),
                conditions = listOf("n ≥ 2", "Σ(xᵢ - x̄)² > 0"),
                explanation = "Fits the straight line minimizing the sum of squared vertical residuals between observed values yᵢ and predictions ŷᵢ."
            ) {
                inp("(xᵢ, yᵢ)", "Paired observations (at least 2 pairs)", "xy_pairs", type = PAIRED_LIST)
                inp("xᵢ", "Independent x-values", "data_x", type = NUM_LIST)
                inp("yᵢ", "Dependent y-values", "data_y", type = NUM_LIST)
                inp("x", "Optional prediction x-value", "predict_x", opt = true)
                out("b₁", "Ordinary least-squares slope", "slope_b1")
                out("b₀", "Intercept equal to ȳ - b₁ · x̄", "intercept_b0")
                out("r²", "Coefficient of determination (goodness of fit)", "r_squared", type = PROB)
                out("ŷ", "Predicted y-value for optional input x", "y_hat")
            }
        })
        addAll(categoryFormulas(FormulaCategory.PROBABILITY) {
            formula(
                id = "prob_classical",
                name = "Classical Probability",
                expression = "P(A) = n(A) / n(S)",
                readiness = DIRECT,
                aliases = listOf("basic probability", "favorable over total"),
                conditions = listOf("n(S) > 0", "0 ≤ n(A) ≤ n(S)", "All outcomes equally likely"),
                explanation = "Computes the likelihood of an event when all outcomes in sample space S are finite and equally likely."
            ) {
                out("P(A)", "Probability of event A (0 ≤ P(A) ≤ 1)", "p_a", type = PROB)
                inp("n(A)", "Number of favorable outcomes (0 ≤ n(A) ≤ n(S))", "n_a", type = NONNEG_INT, rest = "0 ≤ n(A) ≤ n(S)")
                inp("n(S)", "Total number of equally likely outcomes (n(S) > 0)", "n_s", type = POS_INT, rest = "n(S) > 0")
            }
            formula(
                id = "prob_complement",
                name = "Complement Rule",
                expression = "P(A') = 1 - P(A)",
                plain = "P(not A) = 1 - P(A)",
                readiness = DIRECT,
                aliases = listOf("probability of not A", "at least one rule"),
                conditions = listOf("0 ≤ P(A) ≤ 1"),
                explanation = "Calculates the probability of an event not occurring; especially helpful for 'at least one' problems via 1 - P(none)."
            ) {
                out("P(A')", "Probability that event A does not occur", "p_not_a", type = PROB)
                inp("P(A)", "Probability that event A occurs (0 ≤ P(A) ≤ 1)", "p_a", type = PROB)
            }
            formula(
                id = "prob_addition",
                name = "Addition Rule (General)",
                expression = "P(A ∪ B) = P(A) + P(B) - P(A ∩ B)",
                plain = "P(A or B) = P(A) + P(B) - P(A and B)",
                readiness = SPECIAL,
                aliases = listOf("union probability", "P(A or B)"),
                conditions = listOf("max(0, P(A) + P(B) - 1) ≤ P(A ∩ B) ≤ min(P(A), P(B))"),
                specialCases = listOf("Mutually exclusive: P(A ∩ B) = 0"),
                explanation = "Subtracts the overlap to prevent double-counting outcomes shared by both events. Enforces Fréchet bounds on P(A ∩ B)."
            ) {
                out("P(A ∪ B)", "Probability that A, B, or both occur", "p_a_union_b", type = PROB)
                inp("P(A)", "Probability of event A", "p_a", type = PROB)
                inp("P(B)", "Probability of event B", "p_b", type = PROB)
                inp("P(A ∩ B)", "Probability that both A and B occur simultaneously", "p_a_intersect_b", type = PROB)
            }
            formula(
                id = "prob_conditional",
                name = "Conditional Probability",
                expression = "P(A|B) = P(A ∩ B) / P(B),  P(B) > 0",
                plain = "P(A|B) = P(A and B) / P(B), P(B) > 0",
                readiness = DIRECT,
                aliases = listOf("probability given B"),
                conditions = listOf("P(B) > 0", "0 ≤ P(A ∩ B) ≤ P(B)"),
                explanation = "Restricts the sample space to outcomes where B holds. For independent events, P(A|B) = P(A) and P(A ∩ B) = P(A)·P(B)."
            ) {
                out("P(A|B)", "Probability of A given that B has occurred", "p_a_given_b", type = PROB)
                inp("P(A ∩ B)", "Joint probability of A and B (≤ P(B))", "p_a_intersect_b", type = PROB)
                inp("P(B)", "Probability of conditioning event B (> 0)", "p_b", type = PROB, rest = "P(B) > 0")
            }
            formula(
                id = "prob_bayes",
                name = "Bayes' Theorem",
                expression = "P(A|B) = P(B|A) · P(A) / P(B),  P(B) > 0",
                plain = "P(A|B) = P(B|A) * P(A) / P(B), P(B) > 0",
                readiness = DIRECT,
                aliases = listOf("Bayes rule", "posterior probability"),
                conditions = listOf("P(B) > 0", "P(B|A) · P(A) ≤ P(B)"),
                explanation = "Updates the probability of a hypothesis A based on observed evidence B. Enforces P(B|A)·P(A) ≤ P(B)."
            ) {
                out("P(A|B)", "Posterior probability of A given B", "p_a_given_b", type = PROB)
                inp("P(B|A)", "Likelihood of B given A", "p_b_given_a", type = PROB)
                inp("P(A)", "Prior probability of event A", "p_a", type = PROB)
                inp("P(B)", "Marginal probability of evidence B (> 0)", "p_b", type = PROB, rest = "P(B) > 0")
            }
            formula(
                id = "prob_permutations",
                name = "Permutations",
                expression = "P(n, r) = n! / (n - r)!",
                readiness = SPECIAL,
                aliases = listOf("nPr formula", "ordered arrangements"),
                conditions = listOf("0 ≤ r ≤ n", "n, r are integers"),
                explanation = "Counts ordered arrangements of r items chosen without replacement from n distinct items using exact BigInteger arithmetic."
            ) {
                out("P(n, r)", "Number of ordered arrangements", "perm_out", type = POS_INT)
                inp("n", "Total number of distinct items", "count_n", type = NONNEG_INT)
                inp("r", "Number of ordered items selected (0 ≤ r ≤ n)", "count_r", type = NONNEG_INT, rest = "0 ≤ r ≤ n")
            }
            formula(
                id = "prob_combinations",
                name = "Combinations",
                expression = "C(n, r) = n! / (r! · (n - r)!)",
                plain = "C(n, r) = n! / (r! * (n - r)!)",
                readiness = SPECIAL,
                aliases = listOf("nCr formula", "binomial coefficient", "n choose r"),
                conditions = listOf("0 ≤ r ≤ n", "n, r are integers"),
                explanation = "Counts unordered subsets of size r selected without replacement from n distinct items using exact overflow-free arithmetic."
            ) {
                out("C(n, r)", "Number of unordered subsets", "comb_out", type = POS_INT)
                inp("n", "Total number of distinct items", "count_n", type = NONNEG_INT)
                inp("r", "Number of items selected regardless of order (0 ≤ r ≤ n)", "count_r", type = NONNEG_INT, rest = "0 ≤ r ≤ n")
            }
            formula(
                id = "prob_expected_value",
                name = "Expected Value (Discrete)",
                expression = "E[X] = Σ xᵢ · P(X = xᵢ)",
                plain = "E[X] = sum(x_i * P(X = x_i))",
                readiness = STRUCTURED,
                aliases = listOf("mathematical expectation", "mean of random variable"),
                conditions = listOf("Each pᵢ ∈ [0, 1]", "Σ P(X = xᵢ) = 1"),
                explanation = "Computes the theoretical mean value (and variance) of a discrete random variable across infinitely many repeated trials."
            ) {
                out("E[X]", "Long-run probability-weighted average outcome", "expected_x")
                out("Var(X)", "Variance of the discrete random variable", "var_x", type = NONNEG)
                inp("(xᵢ, pᵢ)", "Paired outcomes and probabilities (Σ pᵢ = 1)", "xp_pairs", type = PAIRED_LIST)
                inp("xᵢ", "Possible numeric outcomes of random variable X", "outcomes_x", type = NUM_LIST)
                inp("P(X = xᵢ)", "Probability of outcome xᵢ (sums to 1)", "probs_p", type = NUM_LIST)
            }
            formula(
                id = "prob_binomial_dist",
                name = "Binomial Probability Distribution",
                expression = "P(X = k) = C(n, k) · pᵏ · (1 - p)ⁿ⁻ᵏ",
                plain = "P(X = k) = C(n, k) * p^k * (1 - p)^(n - k)",
                readiness = SPECIAL,
                aliases = listOf("binomial PMF", "Bernoulli trials"),
                conditions = listOf("0 ≤ k ≤ n", "0 ≤ p ≤ 1"),
                explanation = "Gives the probability of obtaining exactly k successes in n independent trials using overflow-free log-space lgamma arithmetic."
            ) {
                out("P(X = k)", "Exact probability of k successes", "pmf_out", type = PROB)
                out("μ", "Mean number of successes (n · p)", "mean_out", type = NONNEG)
                out("σ²", "Variance (n · p · (1 - p))", "var_out", type = NONNEG)
                inp("n", "Number of independent Bernoulli trials", "trials_n", type = NONNEG_INT)
                inp("k", "Exact number of successes (0 ≤ k ≤ n)", "successes_k", type = NONNEG_INT, rest = "0 ≤ k ≤ n")
                inp("p", "Constant probability of success per trial", "prob_p", type = PROB, rest = "0 ≤ p ≤ 1")
            }
            formula(
                id = "prob_poisson_dist",
                name = "Poisson Probability Distribution",
                expression = "P(X = k) = (λᵏ · e⁻λ) / k!",
                plain = "P(X = k) = (lambda^k * e^(-lambda)) / k!",
                readiness = SPECIAL,
                aliases = listOf("Poisson PMF", "event count distribution"),
                conditions = listOf("λ > 0", "k ∈ {0, 1, 2, …}"),
                constants = listOf(CalqFormulaConstants.euler),
                explanation = "Models the probability of k rare, independent events occurring in a fixed interval at average rate λ, evaluated safely in log-space."
            ) {
                out("P(X = k)", "Probability of observing exactly k events", "pmf_out", type = PROB)
                inp("λ", "Average expected event count per interval (λ > 0)", "lambda", type = POS, rest = "λ > 0")
                inp("k", "Observed non-negative integer event count", "events_k", type = NONNEG_INT)
                cnst("e", "Euler's number (≈ 2.71828)", "const_e", default = kotlin.math.E)
            }
        })
        addAll(categoryFormulas(FormulaCategory.COMMERCIAL_MATH) {
            formula(
                id = "fin_simple_interest",
                name = "Simple Interest",
                expression = "I = P · r · t,  A = P · (1 + r · t)",
                plain = "I = P*r*t, A = P*(1 + r*t)",
                readiness = SPECIAL,
                aliases = listOf("SI formula", "principal rate time"),
                explanation = "Computes interest strictly on the original principal without compounding previous interest. Enter annual rate as a percentage (e.g., 5 for 5%; internally r = 0.05)."
            ) {
                out("I", "Total simple interest earned or paid", "interest_i")
                out("A", "Total accumulated amount (P + I)", "amount_a")
                inp("P", "Initial principal amount", "principal_p", type = POS)
                inp("r", "Annual interest rate (% per year, e.g. 5 for 5%)", "rate_r_pct", unit = "%", dim = PCT)
                inp("t", "Time period in years", "time_t", type = NONNEG, unit = "yr")
            }
            formula(
                id = "fin_compound_interest",
                name = "Compound Interest",
                expression = "A = P · (1 + r / n)^(n · t)",
                plain = "A = P * (1 + r/n)^(n*t)",
                readiness = DIRECT,
                aliases = listOf("CI formula", "compounded amount"),
                conditions = listOf("n ≥ 1", "1 + r_decimal / n > 0"),
                explanation = "Calculates final value when interest is reinvested n times each year. Enter annual rate as a percentage (e.g., 6 for 6%). Requires 1 + (r/100)/n > 0."
            ) {
                out("A", "Final accumulated amount (Principal + Interest)", "amount_a", type = POS)
                out("CI", "Total compound interest earned (A - P)", "interest_ci")
                inp("P", "Initial principal", "principal_p", type = POS)
                inp("r", "Nominal annual interest rate (% per year, e.g. 6 for 6%)", "rate_r_pct", unit = "%", dim = PCT)
                inp("n", "Compounding periods per year (n ≥ 1)", "periods_n", type = POS_INT, rest = "n ≥ 1")
                inp("t", "Number of years", "time_t", type = NONNEG, unit = "yr")
            }
            formula(
                id = "fin_continuous_compound",
                name = "Continuous Compounding",
                expression = "A = P · e^(r · t)",
                plain = "A = P * e^(r*t)",
                readiness = DIRECT,
                aliases = listOf("PERT formula", "continuously compounded interest"),
                constants = listOf(CalqFormulaConstants.euler),
                explanation = "Limiting case of compound interest as compounding frequency n approaches infinity. Enter annual rate as a percentage (e.g., 5 for 5%)."
            ) {
                out("A", "Accumulated amount", "amount_a", type = POS)
                inp("P", "Initial principal", "principal_p", type = POS)
                inp("r", "Continuous annual rate (% per year, e.g. 5 for 5%)", "rate_r_pct", unit = "%", dim = PCT)
                inp("t", "Time in years", "time_t", type = NONNEG, unit = "yr")
            }
            formula(
                id = "fin_profit_loss_pct",
                name = "Profit & Loss Percentage",
                expression = "Profit % = ((SP - CP) / CP) × 100",
                plain = "profit_pct = ((SP - CP) / CP) * 100",
                readiness = DIRECT,
                aliases = listOf("markup percentage", "loss percent"),
                conditions = listOf("CP > 0"),
                explanation = "Measures profit relative to cost price (also called markup % on cost). A negative result indicates a loss percentage of (CP - SP) / CP × 100."
            ) {
                out("Profit %", "Signed profit/loss percentage relative to cost", "profit_pct", unit = "%", dim = PCT)
                out("Profit", "Absolute profit or loss (SP - CP)", "profit_abs")
                inp("SP", "Selling price", "selling_price", type = NONNEG)
                inp("CP", "Cost price (CP > 0)", "cost_price", type = POS, rest = "CP > 0")
            }
            formula(
                id = "fin_gross_margin",
                name = "Gross Profit Margin",
                expression = "Margin % = ((Revenue - Cost) / Revenue) × 100",
                plain = "margin_pct = ((Revenue - Cost) / Revenue) * 100",
                readiness = DIRECT,
                aliases = listOf("profit margin", "sales margin"),
                conditions = listOf("Revenue > 0"),
                explanation = "Expresses profit as a share of selling price/revenue. Distinct from Profit/Markup %, which divides by cost instead of revenue."
            ) {
                out("Margin %", "Gross margin percentage of revenue", "margin_pct", unit = "%", dim = PCT)
                out("Gross Profit", "Revenue minus Cost", "gross_profit")
                inp("Revenue", "Selling price or total sales revenue (> 0)", "revenue", type = POS, rest = "Revenue > 0")
                inp("Cost", "Cost of goods sold", "cost", type = NONNEG)
            }
            formula(
                id = "fin_discount",
                name = "Discount & Sale Price",
                expression = "Sale Price = MP · (1 - d / 100)",
                plain = "sale_price = MP * (1 - d/100)",
                readiness = DIRECT,
                aliases = listOf("marked price discount", "net price formula"),
                conditions = listOf("0 ≤ d ≤ 100 for non-negative sale price"),
                explanation = "Calculates the final price after applying a percentage discount d% to the marked price. Discount amount is MP × (d / 100)."
            ) {
                out("Sale Price", "Final net price after discount", "sale_price")
                out("Discount", "Discount amount MP × (d / 100)", "discount_amt", type = NONNEG)
                inp("MP", "Marked (original list) price", "marked_price", type = NONNEG)
                inp("d", "Discount percentage (%)", "discount_pct", type = NONNEG, unit = "%", dim = PCT)
            }
            formula(
                id = "fin_cagr",
                name = "Compound Annual Growth Rate (CAGR)",
                expression = "CAGR = (EV / BV)^(1 / n) - 1",
                plain = "CAGR = (EV / BV)^(1/n) - 1",
                readiness = DIRECT,
                aliases = listOf("annualized return", "geometric growth rate"),
                conditions = listOf("BV > 0", "EV > 0", "n > 0"),
                explanation = "Finds the smoothed constant annual return rate required for an investment to grow from BV to EV over n years. Computed via expm1(ln(EV / BV) / n) for high precision."
            ) {
                out("CAGR", "Annualized growth rate (%)", "cagr_pct", unit = "%", dim = PCT)
                inp("EV", "Ending investment value (> 0)", "ending_val", type = POS, rest = "EV > 0")
                inp("BV", "Beginning investment value (> 0)", "beginning_val", type = POS, rest = "BV > 0")
                inp("n", "Number of years (n > 0)", "years_n", type = POS, rest = "n > 0")
            }
            formula(
                id = "fin_emi",
                name = "Loan Payment (EMI) Formula",
                expression = "EMI = P · r · (1 + r)ⁿ / ((1 + r)ⁿ - 1)",
                plain = "EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)",
                readiness = SPECIAL,
                aliases = listOf("amortization payment", "monthly installment", "PMT formula"),
                conditions = listOf("r ≥ 0 (periodic rate %)", "n ≥ 1"),
                specialCases = listOf("When r = 0, EMI = P / n"),
                explanation = "Calculates the constant payment per period that fully amortizes a loan over n installments at periodic rate r. Uses expm1/log1p for small rates and handles r = 0 directly (EMI = P / n)."
            ) {
                out("EMI", "Fixed periodic payment amount", "emi_out", type = POS)
                out("Total Paid", "Total paid over n installments (EMI × n)", "total_paid", type = POS)
                out("Total Interest", "Total interest paid (Total Paid - P)", "total_interest", type = NONNEG)
                inp("P", "Loan principal borrowed", "principal_p", type = POS)
                inp("r", "Periodic interest rate (% per period; e.g. 0.75 for 9% annual / 12)", "rate_r_pct", type = NONNEG, unit = "%", dim = PCT, rest = "r ≥ 0")
                inp("n", "Total number of installment periods", "periods_n", type = POS_INT, rest = "n ≥ 1")
            }
            formula(
                id = "fin_present_value",
                name = "Present Value (Single Lump Sum)",
                expression = "PV = FV / (1 + r)ⁿ",
                plain = "PV = FV / (1 + r)^n",
                readiness = SPECIAL,
                aliases = listOf("discounted cash flow", "time value of money"),
                conditions = listOf("r > -100% (1 + r_decimal > 0)", "n ≥ 0"),
                explanation = "Discounts a future lump-sum value back to today's purchasing power using periodic discount rate r (% per period)."
            ) {
                out("PV", "Equivalent value today", "pv_out")
                inp("FV", "Future cash flow amount", "fv_in")
                inp("r", "Discount rate per period (% per period, r > -100%)", "rate_r_pct", unit = "%", dim = PCT, rest = "r > -100%")
                inp("n", "Number of compounding periods (n ≥ 0)", "periods_n", type = NONNEG)
            }
        })
        addAll(categoryFormulas(FormulaCategory.PHYSICS) {
            formula(
                id = "phys_kinematics_v",
                name = "Final Velocity (Constant Acceleration)",
                expression = "v = v₀ + a · t",
                plain = "v = v0 + a*t",
                readiness = DIRECT,
                aliases = listOf("first equation of motion", "velocity time equation"),
                units = "v, v₀: m/s, a: m/s², t: s",
                explanation = "Determines instantaneous velocity after time t under uniform linear acceleration."
            ) {
                out("v", "Final velocity", "vel_v", unit = "m/s", dim = SPEED)
                inp("v₀", "Initial velocity", "vel_v0", unit = "m/s", dim = SPEED)
                inp("a", "Constant acceleration", "accel_a", unit = "m/s²", dim = ACCEL)
                inp("t", "Elapsed time", "time_t", type = NONNEG, unit = "s", dim = TIME)
            }
            formula(
                id = "phys_kinematics",
                name = "Kinematic Displacement",
                expression = "s = v₀ · t + (1 / 2) · a · t²",
                plain = "s = v0*t + 0.5*a*t^2",
                readiness = DIRECT,
                aliases = listOf("second equation of motion", "position time equation"),
                units = "s: m, v₀: m/s, a: m/s², t: s",
                explanation = "Determines displacement under constant linear acceleration over time interval t."
            ) {
                out("s", "Displacement", "disp_s", unit = "m", dim = LEN)
                inp("v₀", "Initial velocity", "vel_v0", unit = "m/s", dim = SPEED)
                inp("a", "Constant acceleration", "accel_a", unit = "m/s²", dim = ACCEL)
                inp("t", "Elapsed time", "time_t", type = NONNEG, unit = "s", dim = TIME)
            }
            formula(
                id = "phys_kinematics_v2",
                name = "Velocity–Displacement Equation",
                expression = "v² = v₀² + 2 · a · s",
                plain = "v^2 = v0^2 + 2*a*s",
                readiness = SPECIAL,
                aliases = listOf("third equation of motion", "time-independent kinematics"),
                units = "v, v₀: m/s, a: m/s², s: m",
                conditions = listOf("v₀² + 2·a·s ≥ 0 for real final velocity"),
                explanation = "Relates velocity, acceleration, and displacement directly without needing elapsed time t. Reports both ± velocity branches when solving for v."
            ) {
                out("v", "Final velocity (±√(v₀² + 2as))", "vel_v", unit = "m/s", dim = SPEED)
                inp("v₀", "Initial velocity", "vel_v0", unit = "m/s", dim = SPEED)
                inp("a", "Constant acceleration", "accel_a", unit = "m/s²", dim = ACCEL)
                inp("s", "Net displacement", "disp_s", unit = "m", dim = LEN)
            }
            formula(
                id = "phys_newton2",
                name = "Newton's Second Law",
                expression = "F = m · a",
                plain = "F = m * a",
                readiness = DIRECT,
                aliases = listOf("force equals mass times acceleration", "F=ma"),
                units = "F: N (kg·m/s²), m: kg, a: m/s²",
                explanation = "States that the net force on an object equals its mass multiplied by its acceleration."
            ) {
                out("F", "Net force acting on the object", "force_f", unit = "N", dim = FORCE)
                inp("m", "Mass of the object", "mass_m", type = POS, unit = "kg", dim = MASS)
                inp("a", "Acceleration produced", "accel_a", unit = "m/s²", dim = ACCEL)
            }
            formula(
                id = "phys_momentum",
                name = "Linear Momentum",
                expression = "p = m · v",
                plain = "p = m * v",
                readiness = DIRECT,
                aliases = listOf("classical momentum"),
                units = "p: kg·m/s, m: kg, v: m/s",
                explanation = "Quantifies an object's motion as the product of mass and velocity; conserved in isolated collisions without external net force."
            ) {
                out("p", "Linear momentum", "momentum_p", unit = "kg·m/s")
                inp("m", "Mass of the object", "mass_m", type = POS, unit = "kg", dim = MASS)
                inp("v", "Velocity of the object", "vel_v", unit = "m/s", dim = SPEED)
            }
            formula(
                id = "phys_work",
                name = "Mechanical Work",
                expression = "W = F · d · cos(θ)",
                plain = "W = F * d * cos(theta)",
                readiness = SPECIAL,
                aliases = listOf("work done by constant force"),
                units = "W: J (N·m), F: N, d: m",
                explanation = "Calculates energy transferred by a constant force acting over a displacement. Zero when force is perpendicular to displacement (θ = 90°)."
            ) {
                out("W", "Mechanical work transferred", "work_w", unit = "J", dim = ENERGY)
                inp("F", "Magnitude of constant applied force", "force_f", type = NONNEG, unit = "N", dim = FORCE)
                inp("d", "Magnitude of displacement", "disp_d", type = NONNEG, unit = "m", dim = LEN)
                inp("θ", "Angle between force and displacement vectors", "angle_theta", type = ANGLE, dim = ANG)
            }
            formula(
                id = "phys_kinetic",
                name = "Kinetic Energy",
                expression = "KE = (1 / 2) · m · v²",
                plain = "KE = 0.5 * m * v^2",
                readiness = DIRECT,
                aliases = listOf("translational kinetic energy"),
                units = "KE: J (Joules), m: kg, v: m/s",
                explanation = "Quantifies the energy possessed by a moving body due to its motion."
            ) {
                out("KE", "Translational kinetic energy", "kinetic_e", type = NONNEG, unit = "J", dim = ENERGY)
                inp("m", "Mass of the object", "mass_m", type = POS, unit = "kg", dim = MASS)
                inp("v", "Speed magnitude of the object (v ≥ 0)", "speed_v", type = NONNEG, unit = "m/s", dim = SPEED)
            }
            formula(
                id = "phys_potential",
                name = "Gravitational Potential Energy",
                expression = "PE = m · g · h",
                plain = "PE = m * g * h",
                readiness = SPECIAL,
                aliases = listOf("GPE formula", "potential energy"),
                units = "PE: J, m: kg, g: m/s², h: m",
                constants = listOf(CalqFormulaConstants.gravity),
                explanation = "Calculates stored energy due to an object's elevation in a uniform gravitational field."
            ) {
                out("PE", "Gravitational potential energy", "potential_e", unit = "J", dim = ENERGY)
                inp("m", "Mass of the object", "mass_m", type = POS, unit = "kg", dim = MASS)
                cnst("g", "Gravitational acceleration (defaults to 9.80665 m/s², editable)", "const_g", unit = "m/s²", dim = ACCEL, default = FormulaMathHelpers.STANDARD_GRAVITY, editable = true)
                inp("h", "Height above the reference level", "height_h", unit = "m", dim = LEN)
            }
            formula(
                id = "phys_power",
                name = "Mechanical Power",
                expression = "P = W / t  =  F · v",
                plain = "P = W / t = F * v",
                readiness = SPECIAL,
                aliases = listOf("rate of work", "watts formula"),
                units = "P: W (J/s), W: J, t: s, F: N, v: m/s",
                conditions = listOf("t > 0 for W / t mode"),
                explanation = "Measures how quickly work is done or energy is transferred. Switch modes between P = W / t and P = F · v."
            ) {
                out("P", "Power (rate of energy transfer)", "power_p", unit = "W", dim = POWER)
                inp("W", "Work done", "work_w", unit = "J", dim = ENERGY)
                inp("t", "Time interval (t > 0)", "time_t", type = POS, unit = "s", dim = TIME, rest = "t > 0")
                inp("F", "Applied force", "force_f", unit = "N", dim = FORCE)
                inp("v", "Collinear velocity", "vel_v", unit = "m/s", dim = SPEED)
            }
            formula(
                id = "phys_gravitation",
                name = "Newton's Law of Gravitation",
                expression = "F = G · (m₁ · m₂) / r²",
                plain = "F = G * (m1 * m2) / r^2",
                readiness = SPECIAL,
                aliases = listOf("universal gravitation", "gravity force"),
                units = "F: N, m₁/m₂: kg, r: m",
                conditions = listOf("r > 0"),
                constants = listOf(CalqFormulaConstants.bigG),
                explanation = "Quantifies the mutual attractive force between any two point masses or spherically symmetric bodies using CODATA 2018 gravitational constant G."
            ) {
                out("F", "Gravitational attraction force", "force_f", type = POS, unit = "N", dim = FORCE)
                cnst("G", "Gravitational constant (6.67430 × 10⁻¹¹ N·m²/kg², CODATA 2018)", "const_G", unit = "N·m²/kg²", default = FormulaMathHelpers.GRAVITATIONAL_CONSTANT)
                inp("m₁", "Mass of first body", "mass_m1", type = POS, unit = "kg", dim = MASS)
                inp("m₂", "Mass of second body", "mass_m2", type = POS, unit = "kg", dim = MASS)
                inp("r", "Center-to-center distance (r > 0)", "dist_r", type = POS, unit = "m", dim = LEN, rest = "r > 0")
            }
            formula(
                id = "phys_density",
                name = "Density Formula",
                expression = "ρ = m / V",
                plain = "rho = m / V",
                readiness = DIRECT,
                aliases = listOf("mass density", "specific mass"),
                units = "ρ: kg/m³ (or g/cm³), m: kg, V: m³",
                conditions = listOf("V > 0"),
                explanation = "Relates mass to volume for a homogeneous material; determines whether objects float or sink relative to a surrounding fluid."
            ) {
                out("ρ", "Material density", "density_rho", type = NONNEG, unit = "kg/m³", dim = DENSITY)
                inp("m", "Mass of the substance", "mass_m", type = NONNEG, unit = "kg", dim = MASS)
                inp("V", "Volume occupied (V > 0)", "volume_v", type = POS, unit = "m³", dim = VOL, rest = "V > 0")
            }
            formula(
                id = "phys_ohm",
                name = "Ohm's Law",
                expression = "V = I · R",
                plain = "V = I * R",
                readiness = DIRECT,
                aliases = listOf("voltage current resistance"),
                units = "V: V (Volts), I: A (Amperes), R: Ω (Ohms)",
                explanation = "Relates voltage across an ohmic conductor to the current flowing through it and its resistance."
            ) {
                out("V", "Electrical potential difference (voltage)", "voltage_v", unit = "V", dim = VOLT)
                inp("I", "Electric current", "current_i", unit = "A", dim = CURR)
                inp("R", "Electrical resistance (R > 0 when solving for I)", "resistance_r", type = NONNEG, unit = "Ω", dim = RES)
            }
            formula(
                id = "phys_electric_power",
                name = "Electrical Power",
                expression = "P = V · I  =  I² · R  =  V² / R",
                plain = "P = V*I = I^2*R = V^2/R",
                readiness = SPECIAL,
                aliases = listOf("Joule heating", "circuit power"),
                units = "P: W, V: V, I: A, R: Ω",
                conditions = listOf("R > 0 when using V² / R"),
                explanation = "Computes electrical power in DC resistive circuits by combining P = V · I with Ohm's Law (V = I · R)."
            ) {
                out("P", "Electrical power dissipated or delivered", "power_p", type = NONNEG, unit = "W", dim = POWER)
                inp("V", "Voltage across the component", "voltage_v", unit = "V", dim = VOLT)
                inp("I", "Electric current", "current_i", unit = "A", dim = CURR)
                inp("R", "Resistance (R > 0 for V² / R)", "resistance_r", type = POS, unit = "Ω", dim = RES)
            }
            formula(
                id = "phys_wave",
                name = "Wave Speed Equation",
                expression = "v = f · λ",
                plain = "v = f * lambda",
                readiness = DIRECT,
                aliases = listOf("frequency wavelength speed"),
                units = "v: m/s, f: Hz (s⁻¹), λ: m",
                explanation = "Connects the speed of a periodic wave to its frequency and wavelength."
            ) {
                out("v", "Wave propagation speed", "vel_v", type = POS, unit = "m/s", dim = SPEED)
                inp("f", "Frequency of the wave", "freq_f", type = POS, unit = "Hz", dim = FREQ)
                inp("λ", "Wavelength", "wavelength_lambda", type = POS, unit = "m", dim = LEN)
            }
        })
    }
}
