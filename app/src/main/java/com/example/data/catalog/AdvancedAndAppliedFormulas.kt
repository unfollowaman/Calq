package com.example.data.catalog

import com.example.data.FormulaCategory
import com.example.data.FormulaEntry
import com.example.data.VariableDataType
import com.example.data.VariableDefinition

/**
 * Verified formulas for Calculus, Statistics, Probability, Commercial Math, and Physics.
 * All original stable IDs (`calc_*`, `prob_*`, `phys_*`) are preserved verbatim.
 */
internal object AdvancedAndAppliedFormulas {

    val entries: List<FormulaEntry> = listOf(
        // ==================== CALCULUS (12) ====================
        FormulaEntry(
            id = "calc_power_deriv",
            name = "Power Rule (Derivative)",
            expression = "d/dx [xⁿ] = n · xⁿ⁻¹",
            plainTextExpression = "d/dx(x^n) = n * x^(n - 1)",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("derivative of x to the n"),
            variables = listOf(
                VariableDefinition("x", "Independent variable", type = VariableDataType.REAL),
                VariableDefinition("n", "Any real constant exponent", type = VariableDataType.REAL)
            ),
            explanation = "Differentiates power functions by multiplying by the exponent and decrementing the exponent by 1.",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "calc_product_rule",
            name = "Product Rule",
            expression = "d/dx [u · v] = u' · v + u · v'",
            plainTextExpression = "d/dx(u * v) = u' * v + u * v'",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("Leibniz product rule"),
            variables = listOf(
                VariableDefinition("u, v", "Differentiable functions of x", type = VariableDataType.FUNCTION),
                VariableDefinition("u', v'", "Derivatives du/dx and dv/dx", type = VariableDataType.FUNCTION)
            ),
            explanation = "Finds the derivative of the product of two differentiable functions.",
            displayOrder = 2
        ),
        FormulaEntry(
            id = "calc_quotient_rule",
            name = "Quotient Rule",
            expression = "d/dx [u / v] = (u' · v - u · v') / v²",
            plainTextExpression = "d/dx(u / v) = (u'*v - u*v') / v^2",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("derivative of a quotient"),
            variables = listOf(
                VariableDefinition("u, v", "Differentiable functions of x (v ≠ 0)", type = VariableDataType.FUNCTION),
                VariableDefinition("u', v'", "Derivatives du/dx and dv/dx", type = VariableDataType.FUNCTION)
            ),
            explanation = "Differentiates the ratio of two differentiable functions wherever the denominator function v(x) is non-zero.",
            conditions = listOf("v(x) ≠ 0"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "calc_chain_rule",
            name = "Chain Rule",
            expression = "d/dx [f(g(x))] = f'(g(x)) · g'(x)",
            plainTextExpression = "d/dx(f(g(x))) = f'(g(x)) * g'(x)",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("composite function derivative"),
            variables = listOf(
                VariableDefinition("f", "Outer differentiable function", type = VariableDataType.FUNCTION),
                VariableDefinition("g", "Inner differentiable function", type = VariableDataType.FUNCTION)
            ),
            explanation = "Computes the derivative of a composite function by multiplying the outer derivative evaluated at g(x) by the inner derivative.",
            displayOrder = 4
        ),
        FormulaEntry(
            id = "calc_exp_log_deriv",
            name = "Exponential & Natural Log Derivatives",
            expression = "d/dx [eˣ] = eˣ,  d/dx [ln(x)] = 1 / x",
            plainTextExpression = "d/dx(e^x) = e^x, d/dx(ln(x)) = 1/x",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("derivative of e^x", "derivative of ln(x)"),
            variables = listOf(
                VariableDefinition("x", "Independent variable (x > 0 for ln(x))", type = VariableDataType.REAL),
                VariableDefinition("e", "Euler's number (≈ 2.71828)", type = VariableDataType.POSITIVE_REAL)
            ),
            explanation = "The natural exponential function equals its own derivative, while the natural logarithm differentiates to 1 / x for positive x.",
            conditions = listOf("x > 0 for d/dx [ln(x)]"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "calc_trig_deriv",
            name = "Sine & Cosine Derivatives",
            expression = "d/dx [sin(x)] = cos(x),  d/dx [cos(x)] = -sin(x)",
            plainTextExpression = "d/dx(sin(x)) = cos(x), d/dx(cos(x)) = -sin(x)",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("trigonometric derivatives"),
            variables = listOf(
                VariableDefinition("x", "Angle measured in radians", type = VariableDataType.ANGLE, unit = "rad")
            ),
            explanation = "Basic derivatives of sine and cosine when the argument x is expressed in radians. Using degrees introduces an extra factor of π / 180.",
            conditions = listOf("x must be in radians"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "calc_power_int",
            name = "Power Rule (Indefinite Integral)",
            expression = "∫ xⁿ dx = xⁿ⁺¹ / (n + 1) + C,  n ≠ -1",
            plainTextExpression = "int(x^n dx) = x^(n + 1) / (n + 1) + C, n != -1",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("antiderivative power rule"),
            variables = listOf(
                VariableDefinition("n", "Real constant exponent (n ≠ -1)", type = VariableDataType.REAL, restriction = "n ≠ -1"),
                VariableDefinition("C", "Constant of integration", type = VariableDataType.REAL)
            ),
            explanation = "Antiderivative of xⁿ. For n = -1, ∫ (1/x) dx = ln|x| + C.",
            conditions = listOf("n ≠ -1"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "calc_reciprocal_int",
            name = "Natural Log Integral",
            expression = "∫ (1 / x) dx = ln|x| + C",
            plainTextExpression = "int(1/x dx) = ln(abs(x)) + C",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("integral of 1/x", "n = -1 power rule case"),
            variables = listOf(
                VariableDefinition("x", "Non-zero independent variable", type = VariableDataType.REAL, restriction = "x ≠ 0"),
                VariableDefinition("C", "Constant of integration", type = VariableDataType.REAL)
            ),
            explanation = "Complements the power rule for integration at the excluded case n = -1. Absolute value ensures validity for both positive and negative intervals not containing 0.",
            conditions = listOf("x ≠ 0"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "calc_exp_int",
            name = "Exponential Integral",
            expression = "∫ e^(a·x) dx = (1 / a) · e^(a·x) + C",
            plainTextExpression = "int(e^(a*x) dx) = (1/a) * e^(a*x) + C",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("integral of e^ax"),
            variables = listOf(
                VariableDefinition("a", "Non-zero constant coefficient", type = VariableDataType.REAL, restriction = "a ≠ 0"),
                VariableDefinition("x", "Independent variable", type = VariableDataType.REAL),
                VariableDefinition("C", "Constant of integration", type = VariableDataType.REAL)
            ),
            explanation = "Integrates a scaled exponential function. For a = 1, ∫ eˣ dx = eˣ + C.",
            conditions = listOf("a ≠ 0"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "calc_by_parts",
            name = "Integration by Parts",
            expression = "∫ u dv = u · v - ∫ v du",
            plainTextExpression = "int(u dv) = u*v - int(v du)",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("IBP formula", "product rule integral"),
            variables = listOf(
                VariableDefinition("u", "Chosen differentiable factor to differentiate", type = VariableDataType.FUNCTION),
                VariableDefinition("dv", "Remaining factor to integrate into v", type = VariableDataType.FUNCTION)
            ),
            explanation = "Reverses the product rule for differentiation to transform a difficult product integral into a simpler one.",
            displayOrder = 10
        ),
        FormulaEntry(
            id = "calc_ftc",
            name = "Fundamental Theorem of Calculus",
            expression = "∫ₐᵇ f(x) dx = F(b) - F(a)",
            plainTextExpression = "int(a..b, f(x) dx) = F(b) - F(a)",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("FTC", "definite integral evaluation"),
            variables = listOf(
                VariableDefinition("f", "Continuous function on [a, b]", type = VariableDataType.FUNCTION),
                VariableDefinition("F", "Any antiderivative of f (F' = f)", type = VariableDataType.FUNCTION),
                VariableDefinition("a, b", "Lower and upper limits of integration", type = VariableDataType.REAL)
            ),
            explanation = "Links differentiation and definite integration, allowing exact evaluation of signed area under a curve.",
            conditions = listOf("f is continuous on [a, b]", "F'(x) = f(x)"),
            displayOrder = 11
        ),
        FormulaEntry(
            id = "calc_taylor",
            name = "Maclaurin Series Expansion",
            expression = "f(x) = Σ [f⁽ⁿ⁾(0) / n!] · xⁿ  (n = 0 to ∞)",
            plainTextExpression = "f(x) = sum(n=0..inf, f^(n)(0) / n! * x^n)",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("Taylor series at zero", "power series approximation"),
            variables = listOf(
                VariableDefinition("f⁽ⁿ⁾(0)", "nth derivative of f evaluated at x = 0", type = VariableDataType.REAL),
                VariableDefinition("n!", "Factorial of non-negative integer n (0! = 1)", type = VariableDataType.POSITIVE_INTEGER),
                VariableDefinition("x", "Point within the radius of convergence", type = VariableDataType.REAL)
            ),
            explanation = "Approximates an infinitely differentiable function around x = 0 as a polynomial power series. General Taylor series replaces 0 with center a and xⁿ with (x - a)ⁿ.",
            conditions = listOf("Valid within the series radius of convergence"),
            displayOrder = 12
        ),

        // ==================== STATISTICS (9) ====================
        FormulaEntry(
            id = "prob_mean",
            name = "Arithmetic Mean",
            expression = "x̄ = (1 / n) · Σ xᵢ",
            plainTextExpression = "x_bar = (1/n) * sum(x_i)",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("average", "sample mean"),
            variables = listOf(
                VariableDefinition("x̄", "Sample arithmetic mean", type = VariableDataType.REAL),
                VariableDefinition("xᵢ", "Individual data values (i = 1 to n)", type = VariableDataType.REAL),
                VariableDefinition("n", "Number of observations", type = VariableDataType.POSITIVE_INTEGER, restriction = "n ≥ 1")
            ),
            explanation = "Measures central tendency by dividing the sum of all data values by the sample count.",
            conditions = listOf("n ≥ 1"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "stat_pop_variance",
            name = "Population Variance",
            expression = "σ² = (1 / N) · Σ (xᵢ - μ)²",
            plainTextExpression = "sigma^2 = (1/N) * sum((x_i - mu)^2)",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("population dispersion", "sigma squared"),
            variables = listOf(
                VariableDefinition("σ²", "Population variance", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("xᵢ", "Each value in the entire population", type = VariableDataType.REAL),
                VariableDefinition("μ", "Population mean", type = VariableDataType.REAL),
                VariableDefinition("N", "Total population size (N ≥ 1)", type = VariableDataType.POSITIVE_INTEGER, restriction = "N ≥ 1")
            ),
            explanation = "Measures average squared deviation from the true mean when data covers the entire population. Distinct from sample variance, which divides by n - 1.",
            conditions = listOf("N ≥ 1"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "stat_sample_variance",
            name = "Sample Variance",
            expression = "s² = Σ (xᵢ - x̄)² / (n - 1)",
            plainTextExpression = "s^2 = sum((x_i - x_bar)^2) / (n - 1)",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("unbiased variance", "Bessel variance"),
            variables = listOf(
                VariableDefinition("s²", "Sample variance", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("xᵢ", "Individual sample observations", type = VariableDataType.REAL),
                VariableDefinition("x̄", "Sample mean", type = VariableDataType.REAL),
                VariableDefinition("n", "Sample size (n > 1)", type = VariableDataType.POSITIVE_INTEGER, restriction = "n > 1")
            ),
            explanation = "Estimates population variance from a subset using Bessel's correction (n - 1). Taking its square root yields the sample standard deviation s.",
            conditions = listOf("n > 1"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "prob_std_dev",
            name = "Sample Standard Deviation",
            expression = "s = √(Σ (xᵢ - x̄)² / (n - 1))",
            plainTextExpression = "s = sqrt(sum((x_i - x_bar)^2) / (n - 1))",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("SD formula", "standard deviation"),
            variables = listOf(
                VariableDefinition("s", "Sample standard deviation", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("xᵢ", "Individual observations", type = VariableDataType.REAL),
                VariableDefinition("x̄", "Sample mean", type = VariableDataType.REAL),
                VariableDefinition("n", "Sample size (n > 1)", type = VariableDataType.POSITIVE_INTEGER, restriction = "n > 1")
            ),
            explanation = "Quantifies spread around the sample mean using Bessel's correction (n - 1) for unbiased variance estimation.",
            conditions = listOf("n > 1"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "stat_z_score",
            name = "Standard Score (Z-Score)",
            expression = "z = (x - μ) / σ",
            plainTextExpression = "z = (x - mu) / sigma",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("standardization", "z value"),
            variables = listOf(
                VariableDefinition("z", "Number of standard deviations from the mean", type = VariableDataType.REAL),
                VariableDefinition("x", "Observed data value", type = VariableDataType.REAL),
                VariableDefinition("μ", "Mean of the distribution", type = VariableDataType.REAL),
                VariableDefinition("σ", "Standard deviation (σ > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "σ > 0")
            ),
            explanation = "Expresses how far a value sits above or below the mean in units of standard deviation, enabling comparison across different scales.",
            conditions = listOf("σ > 0"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "stat_coeff_variation",
            name = "Coefficient of Variation",
            expression = "CV = (s / |x̄|) × 100%",
            plainTextExpression = "CV = (s / abs(x_bar)) * 100%",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("relative standard deviation", "RSD"),
            variables = listOf(
                VariableDefinition("CV", "Unitless relative dispersion (%)", type = VariableDataType.NON_NEGATIVE_REAL, unit = "%"),
                VariableDefinition("s", "Sample standard deviation", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("x̄", "Sample mean (x̄ ≠ 0)", type = VariableDataType.REAL, restriction = "x̄ ≠ 0")
            ),
            explanation = "Compares variability across datasets with different units or widely differing means.",
            conditions = listOf("x̄ ≠ 0"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "stat_iqr",
            name = "Interquartile Range (IQR)",
            expression = "IQR = Q₃ - Q₁",
            plainTextExpression = "IQR = Q3 - Q1",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("middle 50 percent spread", "quartile range"),
            variables = listOf(
                VariableDefinition("IQR", "Spread of the middle 50% of ordered data", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("Q₃", "Third (75th percentile) quartile", type = VariableDataType.REAL),
                VariableDefinition("Q₁", "First (25th percentile) quartile", type = VariableDataType.REAL)
            ),
            explanation = "Measures statistical dispersion robustly against extreme outliers. Values below Q₁ - 1.5·IQR or above Q₃ + 1.5·IQR are commonly flagged as outliers.",
            displayOrder = 7
        ),
        FormulaEntry(
            id = "stat_pearson_r",
            name = "Pearson Correlation Coefficient",
            expression = "r = Σ((xᵢ - x̄)(yᵢ - ȳ)) / √(Σ(xᵢ - x̄)² · Σ(yᵢ - ȳ)²)",
            plainTextExpression = "r = sum((x_i-x_bar)*(y_i-y_bar)) / sqrt(sum((x_i-x_bar)^2) * sum((y_i-y_bar)^2))",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("correlation r", "linear correlation"),
            variables = listOf(
                VariableDefinition("r", "Linear correlation coefficient in [-1, 1]", type = VariableDataType.REAL),
                VariableDefinition("xᵢ, yᵢ", "Paired observations", type = VariableDataType.REAL),
                VariableDefinition("x̄, ȳ", "Sample means of x and y", type = VariableDataType.REAL)
            ),
            explanation = "Measures strength and direction of a linear relationship between two variables. r = +1 is perfect positive correlation, -1 perfect negative, and 0 no linear correlation.",
            conditions = listOf("Both x and y have non-zero variance"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "stat_linear_regression",
            name = "Simple Linear Regression (Slope)",
            expression = "b₁ = Σ((xᵢ - x̄)(yᵢ - ȳ)) / Σ(xᵢ - x̄)²,  ŷ = b₀ + b₁·x",
            plainTextExpression = "b1 = sum((x_i-x_bar)*(y_i-y_bar)) / sum((x_i-x_bar)^2), y_hat = b0 + b1*x",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("least squares line", "best fit slope"),
            variables = listOf(
                VariableDefinition("b₁", "Ordinary least-squares slope", type = VariableDataType.REAL),
                VariableDefinition("b₀", "Intercept, equal to ȳ - b₁ · x̄", type = VariableDataType.REAL),
                VariableDefinition("ŷ", "Predicted y-value for input x", type = VariableDataType.REAL)
            ),
            explanation = "Fits the straight line minimizing the sum of squared vertical residuals between observed values yᵢ and predictions ŷᵢ.",
            conditions = listOf("Σ(xᵢ - x̄)² > 0"),
            displayOrder = 9
        ),

        // ==================== PROBABILITY (10) ====================
        FormulaEntry(
            id = "prob_classical",
            name = "Classical Probability",
            expression = "P(A) = n(A) / n(S)",
            plainTextExpression = "P(A) = n(A) / n(S)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("basic probability", "favorable over total"),
            variables = listOf(
                VariableDefinition("P(A)", "Probability of event A (0 ≤ P(A) ≤ 1)", type = VariableDataType.PROBABILITY),
                VariableDefinition("n(A)", "Number of favorable outcomes", type = VariableDataType.NON_NEGATIVE_INTEGER),
                VariableDefinition("n(S)", "Total number of equally likely outcomes (n(S) > 0)", type = VariableDataType.POSITIVE_INTEGER, restriction = "n(S) > 0")
            ),
            explanation = "Computes the likelihood of an event when all outcomes in sample space S are finite and equally likely.",
            conditions = listOf("n(S) > 0", "All outcomes equally likely"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "prob_complement",
            name = "Complement Rule",
            expression = "P(A') = 1 - P(A)",
            plainTextExpression = "P(not A) = 1 - P(A)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("probability of not A", "at least one rule"),
            variables = listOf(
                VariableDefinition("P(A')", "Probability that event A does not occur", type = VariableDataType.PROBABILITY),
                VariableDefinition("P(A)", "Probability that event A occurs", type = VariableDataType.PROBABILITY)
            ),
            explanation = "Calculates the probability of an event not occurring; especially helpful for 'at least one' problems via 1 - P(none).",
            displayOrder = 2
        ),
        FormulaEntry(
            id = "prob_addition",
            name = "Addition Rule (General)",
            expression = "P(A ∪ B) = P(A) + P(B) - P(A ∩ B)",
            plainTextExpression = "P(A or B) = P(A) + P(B) - P(A and B)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("union probability", "P(A or B)"),
            variables = listOf(
                VariableDefinition("P(A ∪ B)", "Probability that A, B, or both occur", type = VariableDataType.PROBABILITY),
                VariableDefinition("P(A ∩ B)", "Probability that both A and B occur simultaneously", type = VariableDataType.PROBABILITY)
            ),
            explanation = "Subtracts the overlap to prevent double-counting outcomes shared by both events. For mutually exclusive events, P(A ∩ B) = 0.",
            specialCases = listOf("Mutually exclusive: P(A ∪ B) = P(A) + P(B)"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "prob_conditional",
            name = "Conditional Probability",
            expression = "P(A|B) = P(A ∩ B) / P(B),  P(B) > 0",
            plainTextExpression = "P(A|B) = P(A and B) / P(B), P(B) > 0",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("probability given B"),
            variables = listOf(
                VariableDefinition("P(A|B)", "Probability of A given that B has occurred", type = VariableDataType.PROBABILITY),
                VariableDefinition("P(A ∩ B)", "Joint probability of A and B", type = VariableDataType.PROBABILITY),
                VariableDefinition("P(B)", "Probability of conditioning event B (> 0)", type = VariableDataType.PROBABILITY, restriction = "P(B) > 0")
            ),
            explanation = "Restricts the sample space to outcomes where B holds. For independent events, P(A|B) = P(A) and P(A ∩ B) = P(A)·P(B).",
            conditions = listOf("P(B) > 0"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "prob_bayes",
            name = "Bayes' Theorem",
            expression = "P(A|B) = P(B|A) · P(A) / P(B),  P(B) > 0",
            plainTextExpression = "P(A|B) = P(B|A) * P(A) / P(B), P(B) > 0",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("Bayes rule", "posterior probability"),
            variables = listOf(
                VariableDefinition("P(A|B)", "Posterior probability of A given B", type = VariableDataType.PROBABILITY),
                VariableDefinition("P(B|A)", "Likelihood of B given A", type = VariableDataType.PROBABILITY),
                VariableDefinition("P(A), P(B)", "Prior probabilities of events A and B", type = VariableDataType.PROBABILITY, restriction = "P(B) > 0")
            ),
            explanation = "Updates the probability of a hypothesis A based on observed evidence B.",
            conditions = listOf("P(B) > 0"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "prob_permutations",
            name = "Permutations",
            expression = "P(n, r) = n! / (n - r)!",
            plainTextExpression = "P(n, r) = n! / (n - r)!",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("nPr formula", "ordered arrangements"),
            variables = listOf(
                VariableDefinition("n", "Total number of distinct items", type = VariableDataType.NON_NEGATIVE_INTEGER),
                VariableDefinition("r", "Number of ordered items selected (0 ≤ r ≤ n)", type = VariableDataType.NON_NEGATIVE_INTEGER, restriction = "0 ≤ r ≤ n")
            ),
            explanation = "Counts ordered arrangements of r items chosen without replacement from n distinct items.",
            conditions = listOf("0 ≤ r ≤ n", "n, r are integers"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "prob_combinations",
            name = "Combinations",
            expression = "C(n, r) = n! / (r! · (n - r)!)",
            plainTextExpression = "C(n, r) = n! / (r! * (n - r)!)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("nCr formula", "binomial coefficient", "n choose r"),
            variables = listOf(
                VariableDefinition("n", "Total number of distinct items", type = VariableDataType.NON_NEGATIVE_INTEGER),
                VariableDefinition("r", "Number of items selected regardless of order (0 ≤ r ≤ n)", type = VariableDataType.NON_NEGATIVE_INTEGER, restriction = "0 ≤ r ≤ n")
            ),
            explanation = "Counts unordered subsets of size r selected without replacement from n distinct items.",
            conditions = listOf("0 ≤ r ≤ n", "n, r are integers"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "prob_expected_value",
            name = "Expected Value (Discrete)",
            expression = "E[X] = Σ xᵢ · P(X = xᵢ)",
            plainTextExpression = "E[X] = sum(x_i * P(X = x_i))",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("mathematical expectation", "mean of random variable"),
            variables = listOf(
                VariableDefinition("E[X]", "Long-run probability-weighted average outcome", type = VariableDataType.REAL),
                VariableDefinition("xᵢ", "Possible numeric outcomes of random variable X", type = VariableDataType.REAL),
                VariableDefinition("P(X = xᵢ)", "Probability of outcome xᵢ (sums to 1)", type = VariableDataType.PROBABILITY)
            ),
            explanation = "Computes the theoretical mean value of a discrete random variable across infinitely many repeated trials.",
            conditions = listOf("Σ P(X = xᵢ) = 1"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "prob_binomial_dist",
            name = "Binomial Probability Distribution",
            expression = "P(X = k) = C(n, k) · pᵏ · (1 - p)ⁿ⁻ᵏ",
            plainTextExpression = "P(X = k) = C(n, k) * p^k * (1 - p)^(n - k)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("binomial PMF", "Bernoulli trials"),
            variables = listOf(
                VariableDefinition("n", "Number of independent Bernoulli trials", type = VariableDataType.NON_NEGATIVE_INTEGER),
                VariableDefinition("k", "Exact number of successes (0 ≤ k ≤ n)", type = VariableDataType.NON_NEGATIVE_INTEGER, restriction = "0 ≤ k ≤ n"),
                VariableDefinition("p", "Constant probability of success per trial", type = VariableDataType.PROBABILITY, restriction = "0 ≤ p ≤ 1")
            ),
            explanation = "Gives the probability of obtaining exactly k successes in n independent trials with constant success probability p. Mean is n·p and variance is n·p·(1 - p).",
            conditions = listOf("0 ≤ k ≤ n", "0 ≤ p ≤ 1"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "prob_poisson_dist",
            name = "Poisson Probability Distribution",
            expression = "P(X = k) = (λᵏ · e⁻λ) / k!",
            plainTextExpression = "P(X = k) = (lambda^k * e^(-lambda)) / k!",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("Poisson PMF", "event count distribution"),
            variables = listOf(
                VariableDefinition("λ", "Average expected event count per interval (λ > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "λ > 0"),
                VariableDefinition("k", "Observed non-negative integer event count", type = VariableDataType.NON_NEGATIVE_INTEGER),
                VariableDefinition("e", "Euler's number (≈ 2.71828)", type = VariableDataType.POSITIVE_REAL)
            ),
            explanation = "Models the probability of k rare, independent events occurring in a fixed interval of time or space at average rate λ. Both its mean and variance equal λ.",
            conditions = listOf("λ > 0", "k ∈ {0, 1, 2, …}"),
            displayOrder = 10
        ),

        // ==================== COMMERCIAL MATH (9) ====================
        FormulaEntry(
            id = "fin_simple_interest",
            name = "Simple Interest",
            expression = "I = P · r · t,  A = P · (1 + r · t)",
            plainTextExpression = "I = P*r*t, A = P*(1 + r*t)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("SI formula", "principal rate time"),
            variables = listOf(
                VariableDefinition("I", "Total simple interest earned or paid", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("A", "Total accumulated amount (P + I)", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("P", "Initial principal amount", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Annual interest rate as a decimal", type = VariableDataType.REAL),
                VariableDefinition("t", "Time period in years", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Computes interest strictly on the original principal without compounding previous interest.",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "fin_compound_interest",
            name = "Compound Interest",
            expression = "A = P · (1 + r / n)^(n · t)",
            plainTextExpression = "A = P * (1 + r/n)^(n*t)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("CI formula", "compounded amount"),
            variables = listOf(
                VariableDefinition("A", "Final accumulated amount (Principal + Interest)", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("P", "Initial principal", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Nominal annual interest rate as a decimal", type = VariableDataType.REAL),
                VariableDefinition("n", "Compounding periods per year (n ≥ 1)", type = VariableDataType.POSITIVE_INTEGER, restriction = "n ≥ 1"),
                VariableDefinition("t", "Number of years", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Calculates final value when interest is reinvested n times each year. Total compound interest earned is CI = A - P.",
            conditions = listOf("n ≥ 1"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "fin_continuous_compound",
            name = "Continuous Compounding",
            expression = "A = P · e^(r · t)",
            plainTextExpression = "A = P * e^(r*t)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("PERT formula", "continuously compounded interest"),
            variables = listOf(
                VariableDefinition("A", "Accumulated amount", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("P", "Initial principal", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Continuous annual rate as a decimal", type = VariableDataType.REAL),
                VariableDefinition("t", "Time in years", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Limiting case of compound interest as compounding frequency n approaches infinity.",
            displayOrder = 3
        ),
        FormulaEntry(
            id = "fin_profit_loss_pct",
            name = "Profit & Loss Percentage",
            expression = "Profit % = ((SP - CP) / CP) × 100",
            plainTextExpression = "profit_pct = ((SP - CP) / CP) * 100",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("markup percentage", "loss percent"),
            variables = listOf(
                VariableDefinition("SP", "Selling price", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("CP", "Cost price (CP > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "CP > 0")
            ),
            explanation = "Measures profit relative to cost price (also called markup % on cost). A negative result indicates a loss percentage of (CP - SP) / CP × 100.",
            conditions = listOf("CP > 0"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "fin_gross_margin",
            name = "Gross Profit Margin",
            expression = "Margin % = ((Revenue - Cost) / Revenue) × 100",
            plainTextExpression = "margin_pct = ((Revenue - Cost) / Revenue) * 100",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("profit margin", "sales margin"),
            variables = listOf(
                VariableDefinition("Revenue", "Selling price or total sales revenue (> 0)", type = VariableDataType.POSITIVE_REAL, restriction = "Revenue > 0"),
                VariableDefinition("Cost", "Cost of goods sold", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Expresses profit as a share of selling price/revenue. Distinct from Profit/Markup %, which divides by cost instead of revenue.",
            conditions = listOf("Revenue > 0"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "fin_discount",
            name = "Discount & Sale Price",
            expression = "Sale Price = MP · (1 - d / 100)",
            plainTextExpression = "sale_price = MP * (1 - d/100)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("marked price discount", "net price formula"),
            variables = listOf(
                VariableDefinition("MP", "Marked (original list) price", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("d", "Discount percentage (%)", type = VariableDataType.NON_NEGATIVE_REAL, unit = "%")
            ),
            explanation = "Calculates the final price after applying a percentage discount d% to the marked price. Discount amount is MP × (d / 100).",
            conditions = listOf("0 ≤ d ≤ 100 for non-negative sale price"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "fin_cagr",
            name = "Compound Annual Growth Rate (CAGR)",
            expression = "CAGR = (EV / BV)^(1 / n) - 1",
            plainTextExpression = "CAGR = (EV / BV)^(1/n) - 1",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("annualized return", "geometric growth rate"),
            variables = listOf(
                VariableDefinition("EV", "Ending investment value (> 0)", type = VariableDataType.POSITIVE_REAL, restriction = "EV > 0"),
                VariableDefinition("BV", "Beginning investment value (> 0)", type = VariableDataType.POSITIVE_REAL, restriction = "BV > 0"),
                VariableDefinition("n", "Number of years (n > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "n > 0")
            ),
            explanation = "Finds the smoothed constant annual return rate required for an investment to grow from BV to EV over n years.",
            conditions = listOf("BV > 0", "EV > 0", "n > 0"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "fin_emi",
            name = "Loan Payment (EMI) Formula",
            expression = "EMI = P · r · (1 + r)ⁿ / ((1 + r)ⁿ - 1)",
            plainTextExpression = "EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("amortization payment", "monthly installment", "PMT formula"),
            variables = listOf(
                VariableDefinition("EMI", "Fixed periodic payment amount", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("P", "Loan principal borrowed", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Periodic interest rate (annual rate / 12 for monthly)", type = VariableDataType.POSITIVE_REAL, restriction = "r > 0"),
                VariableDefinition("n", "Total number of installment periods", type = VariableDataType.POSITIVE_INTEGER, restriction = "n ≥ 1")
            ),
            explanation = "Calculates the constant payment per period that fully amortizes a loan over n installments at periodic rate r. If r = 0, EMI = P / n.",
            conditions = listOf("r > 0", "n ≥ 1"),
            specialCases = listOf("When r = 0, EMI = P / n"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "fin_present_value",
            name = "Present Value (Single Lump Sum)",
            expression = "PV = FV / (1 + r)ⁿ",
            plainTextExpression = "PV = FV / (1 + r)^n",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("discounted cash flow", "time value of money"),
            variables = listOf(
                VariableDefinition("PV", "Equivalent value today", type = VariableDataType.REAL),
                VariableDefinition("FV", "Future cash flow amount", type = VariableDataType.REAL),
                VariableDefinition("r", "Discount rate per period (r > -1)", type = VariableDataType.REAL, restriction = "r > -1"),
                VariableDefinition("n", "Number of compounding periods", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Discounts a future lump-sum value back to today's purchasing power using periodic discount rate r.",
            conditions = listOf("r > -1"),
            displayOrder = 9
        ),

        // ==================== PHYSICS (14) ====================
        FormulaEntry(
            id = "phys_kinematics_v",
            name = "Final Velocity (Constant Acceleration)",
            expression = "v = v₀ + a · t",
            plainTextExpression = "v = v0 + a*t",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("first equation of motion", "velocity time equation"),
            variables = listOf(
                VariableDefinition("v", "Final velocity", type = VariableDataType.REAL, unit = "m/s"),
                VariableDefinition("v₀", "Initial velocity", type = VariableDataType.REAL, unit = "m/s"),
                VariableDefinition("a", "Constant acceleration", type = VariableDataType.REAL, unit = "m/s²"),
                VariableDefinition("t", "Elapsed time", type = VariableDataType.NON_NEGATIVE_REAL, unit = "s")
            ),
            explanation = "Determines instantaneous velocity after time t under uniform linear acceleration.",
            units = "v, v₀: m/s, a: m/s², t: s",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "phys_kinematics",
            name = "Kinematic Displacement",
            expression = "s = v₀ · t + (1 / 2) · a · t²",
            plainTextExpression = "s = v0*t + 0.5*a*t^2",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("second equation of motion", "position time equation"),
            variables = listOf(
                VariableDefinition("s", "Displacement", type = VariableDataType.REAL, unit = "m"),
                VariableDefinition("v₀", "Initial velocity", type = VariableDataType.REAL, unit = "m/s"),
                VariableDefinition("a", "Constant acceleration", type = VariableDataType.REAL, unit = "m/s²"),
                VariableDefinition("t", "Elapsed time", type = VariableDataType.NON_NEGATIVE_REAL, unit = "s")
            ),
            explanation = "Determines displacement under constant linear acceleration over time interval t.",
            units = "s: m, v₀: m/s, a: m/s², t: s",
            displayOrder = 2
        ),
        FormulaEntry(
            id = "phys_kinematics_v2",
            name = "Velocity–Displacement Equation",
            expression = "v² = v₀² + 2 · a · s",
            plainTextExpression = "v^2 = v0^2 + 2*a*s",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("third equation of motion", "time-independent kinematics"),
            variables = listOf(
                VariableDefinition("v", "Final velocity", type = VariableDataType.REAL, unit = "m/s"),
                VariableDefinition("v₀", "Initial velocity", type = VariableDataType.REAL, unit = "m/s"),
                VariableDefinition("a", "Constant acceleration", type = VariableDataType.REAL, unit = "m/s²"),
                VariableDefinition("s", "Net displacement", type = VariableDataType.REAL, unit = "m")
            ),
            explanation = "Relates velocity, acceleration, and displacement directly without needing elapsed time t.",
            units = "v, v₀: m/s, a: m/s², s: m",
            displayOrder = 3
        ),
        FormulaEntry(
            id = "phys_newton2",
            name = "Newton's Second Law",
            expression = "F = m · a",
            plainTextExpression = "F = m * a",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("force equals mass times acceleration", "F=ma"),
            variables = listOf(
                VariableDefinition("F", "Net force acting on the object", type = VariableDataType.REAL, unit = "N"),
                VariableDefinition("m", "Mass of the object", type = VariableDataType.POSITIVE_REAL, unit = "kg"),
                VariableDefinition("a", "Acceleration produced", type = VariableDataType.REAL, unit = "m/s²")
            ),
            explanation = "States that the net force on an object equals its mass multiplied by its acceleration.",
            units = "F: N (kg·m/s²), m: kg, a: m/s²",
            displayOrder = 4
        ),
        FormulaEntry(
            id = "phys_momentum",
            name = "Linear Momentum",
            expression = "p = m · v",
            plainTextExpression = "p = m * v",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("classical momentum"),
            variables = listOf(
                VariableDefinition("p", "Linear momentum", type = VariableDataType.REAL, unit = "kg·m/s"),
                VariableDefinition("m", "Mass of the object", type = VariableDataType.POSITIVE_REAL, unit = "kg"),
                VariableDefinition("v", "Velocity of the object", type = VariableDataType.REAL, unit = "m/s")
            ),
            explanation = "Quantifies an object's motion as the product of mass and velocity; conserved in isolated collisions without external net force.",
            units = "p: kg·m/s, m: kg, v: m/s",
            displayOrder = 5
        ),
        FormulaEntry(
            id = "phys_work",
            name = "Mechanical Work",
            expression = "W = F · d · cos(θ)",
            plainTextExpression = "W = F * d * cos(theta)",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("work done by constant force"),
            variables = listOf(
                VariableDefinition("W", "Mechanical work transferred", type = VariableDataType.REAL, unit = "J"),
                VariableDefinition("F", "Magnitude of constant applied force", type = VariableDataType.NON_NEGATIVE_REAL, unit = "N"),
                VariableDefinition("d", "Magnitude of displacement", type = VariableDataType.NON_NEGATIVE_REAL, unit = "m"),
                VariableDefinition("θ", "Angle between force and displacement vectors", type = VariableDataType.ANGLE)
            ),
            explanation = "Calculates energy transferred by a constant force acting over a displacement. Zero when force is perpendicular to displacement (θ = 90°).",
            units = "W: J (N·m), F: N, d: m",
            displayOrder = 6
        ),
        FormulaEntry(
            id = "phys_kinetic",
            name = "Kinetic Energy",
            expression = "KE = (1 / 2) · m · v²",
            plainTextExpression = "KE = 0.5 * m * v^2",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("translational kinetic energy"),
            variables = listOf(
                VariableDefinition("KE", "Translational kinetic energy", type = VariableDataType.NON_NEGATIVE_REAL, unit = "J"),
                VariableDefinition("m", "Mass of the object", type = VariableDataType.POSITIVE_REAL, unit = "kg"),
                VariableDefinition("v", "Speed of the object", type = VariableDataType.REAL, unit = "m/s")
            ),
            explanation = "Quantifies the energy possessed by a moving body due to its motion.",
            units = "KE: J (Joules), m: kg, v: m/s",
            displayOrder = 7
        ),
        FormulaEntry(
            id = "phys_potential",
            name = "Gravitational Potential Energy",
            expression = "PE = m · g · h",
            plainTextExpression = "PE = m * g * h",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("GPE formula", "potential energy"),
            variables = listOf(
                VariableDefinition("PE", "Gravitational potential energy", type = VariableDataType.REAL, unit = "J"),
                VariableDefinition("m", "Mass of the object", type = VariableDataType.POSITIVE_REAL, unit = "kg"),
                VariableDefinition("g", "Gravitational acceleration (≈ 9.81 m/s² near Earth's surface)", type = VariableDataType.POSITIVE_REAL, unit = "m/s²"),
                VariableDefinition("h", "Height above the reference level", type = VariableDataType.REAL, unit = "m")
            ),
            explanation = "Calculates stored energy due to an object's elevation in a uniform gravitational field.",
            units = "PE: J, m: kg, g: m/s², h: m",
            displayOrder = 8
        ),
        FormulaEntry(
            id = "phys_power",
            name = "Mechanical Power",
            expression = "P = W / t  =  F · v",
            plainTextExpression = "P = W / t = F * v",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("rate of work", "watts formula"),
            variables = listOf(
                VariableDefinition("P", "Power (rate of energy transfer)", type = VariableDataType.REAL, unit = "W"),
                VariableDefinition("W", "Work done", type = VariableDataType.REAL, unit = "J"),
                VariableDefinition("t", "Time interval (t > 0)", type = VariableDataType.POSITIVE_REAL, unit = "s", restriction = "t > 0"),
                VariableDefinition("F, v", "Force and collinear velocity", type = VariableDataType.REAL)
            ),
            explanation = "Measures how quickly work is done or energy is transferred. Instantaneous mechanical power equals F · v when force aligns with velocity.",
            units = "P: W (J/s), W: J, t: s, F: N, v: m/s",
            conditions = listOf("t > 0"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "phys_gravitation",
            name = "Newton's Law of Gravitation",
            expression = "F = G · (m₁ · m₂) / r²",
            plainTextExpression = "F = G * (m1 * m2) / r^2",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("universal gravitation", "gravity force"),
            variables = listOf(
                VariableDefinition("F", "Gravitational attraction force", type = VariableDataType.POSITIVE_REAL, unit = "N"),
                VariableDefinition("G", "Gravitational constant (≈ 6.674×10⁻¹¹ N·m²/kg²)", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("m₁, m₂", "Masses of the two bodies", type = VariableDataType.POSITIVE_REAL, unit = "kg"),
                VariableDefinition("r", "Center-to-center distance (r > 0)", type = VariableDataType.POSITIVE_REAL, unit = "m", restriction = "r > 0")
            ),
            explanation = "Quantifies the mutual attractive force between any two point masses or spherically symmetric bodies.",
            units = "F: N, m₁/m₂: kg, r: m",
            conditions = listOf("r > 0"),
            displayOrder = 10
        ),
        FormulaEntry(
            id = "phys_density",
            name = "Density Formula",
            expression = "ρ = m / V",
            plainTextExpression = "rho = m / V",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("mass density", "specific mass"),
            variables = listOf(
                VariableDefinition("ρ", "Material density", type = VariableDataType.POSITIVE_REAL, unit = "kg/m³"),
                VariableDefinition("m", "Mass of the substance", type = VariableDataType.NON_NEGATIVE_REAL, unit = "kg"),
                VariableDefinition("V", "Volume occupied (V > 0)", type = VariableDataType.POSITIVE_REAL, unit = "m³", restriction = "V > 0")
            ),
            explanation = "Relates mass to volume for a homogeneous material; determines whether objects float or sink relative to a surrounding fluid.",
            units = "ρ: kg/m³ (or g/cm³), m: kg, V: m³",
            conditions = listOf("V > 0"),
            displayOrder = 11
        ),
        FormulaEntry(
            id = "phys_ohm",
            name = "Ohm's Law",
            expression = "V = I · R",
            plainTextExpression = "V = I * R",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("voltage current resistance"),
            variables = listOf(
                VariableDefinition("V", "Electrical potential difference (voltage)", type = VariableDataType.REAL, unit = "V"),
                VariableDefinition("I", "Electric current", type = VariableDataType.REAL, unit = "A"),
                VariableDefinition("R", "Electrical resistance", type = VariableDataType.NON_NEGATIVE_REAL, unit = "Ω")
            ),
            explanation = "Relates voltage across an ohmic conductor to the current flowing through it and its resistance.",
            units = "V: V (Volts), I: A (Amperes), R: Ω (Ohms)",
            displayOrder = 12
        ),
        FormulaEntry(
            id = "phys_electric_power",
            name = "Electrical Power",
            expression = "P = V · I  =  I² · R  =  V² / R",
            plainTextExpression = "P = V*I = I^2*R = V^2/R",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("Joule heating", "circuit power"),
            variables = listOf(
                VariableDefinition("P", "Electrical power dissipated or delivered", type = VariableDataType.NON_NEGATIVE_REAL, unit = "W"),
                VariableDefinition("V", "Voltage across the component", type = VariableDataType.REAL, unit = "V"),
                VariableDefinition("I", "Electric current", type = VariableDataType.REAL, unit = "A"),
                VariableDefinition("R", "Resistance (R > 0 for V² / R)", type = VariableDataType.POSITIVE_REAL, unit = "Ω")
            ),
            explanation = "Computes electrical power in DC resistive circuits by combining P = V · I with Ohm's Law (V = I · R).",
            units = "P: W, V: V, I: A, R: Ω",
            conditions = listOf("R > 0 when using V² / R"),
            displayOrder = 13
        ),
        FormulaEntry(
            id = "phys_wave",
            name = "Wave Speed Equation",
            expression = "v = f · λ",
            plainTextExpression = "v = f * lambda",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("frequency wavelength speed"),
            variables = listOf(
                VariableDefinition("v", "Wave propagation speed", type = VariableDataType.POSITIVE_REAL, unit = "m/s"),
                VariableDefinition("f", "Frequency of the wave", type = VariableDataType.POSITIVE_REAL, unit = "Hz"),
                VariableDefinition("λ", "Wavelength", type = VariableDataType.POSITIVE_REAL, unit = "m")
            ),
            explanation = "Connects the speed of a periodic wave to its frequency and wavelength.",
            units = "v: m/s, f: Hz (s⁻¹), λ: m",
            displayOrder = 14
        )
    )
}
