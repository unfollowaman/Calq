package com.example.data.catalog

import com.example.data.CalculationReadiness
import com.example.data.FormulaCategory
import com.example.data.FormulaConstant
import com.example.data.FormulaEntry
import com.example.data.UnitDimension
import com.example.data.VariableDataType
import com.example.data.VariableDefinition
import com.example.data.VariableRole
import com.example.formula.FormulaMathHelpers

/**
 * Verified formulas for Calculus, Statistics, Probability, Commercial Math, and Physics.
 * All original stable IDs (`calc_*`, `prob_*`, `phys_*`) are preserved verbatim.
 */
internal object AdvancedAndAppliedFormulas {

    private val eulerConstant = FormulaConstant(
        id = "const_e",
        symbol = "e",
        value = kotlin.math.E,
        description = "Euler's number (≈ 2.718281828459045)",
        isUserEditable = false
    )

    private val gravityConstant = FormulaConstant(
        id = "const_g",
        symbol = "g",
        value = FormulaMathHelpers.STANDARD_GRAVITY,
        unit = "m/s²",
        dimension = UnitDimension.ACCELERATION,
        description = "Standard Earth gravitational acceleration (9.80665 m/s²)",
        isUserEditable = true
    )

    private val bigGConstant = FormulaConstant(
        id = "const_G",
        symbol = "G",
        value = FormulaMathHelpers.GRAVITATIONAL_CONSTANT,
        unit = "N·m²/kg²",
        dimension = UnitDimension.NONE,
        description = "Universal gravitational constant (CODATA 2018: 6.67430 × 10⁻¹¹ N·m²/kg²)",
        isUserEditable = false
    )

    val entries: List<FormulaEntry> = listOf(
        // ==================== CALCULUS (12: all T4) ====================
        FormulaEntry(
            id = "calc_power_deriv",
            name = "Power Rule (Derivative)",
            expression = "d/dx [xⁿ] = n · xⁿ⁻¹",
            plainTextExpression = "d/dx(x^n) = n * x^(n - 1)",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("derivative of x to the n"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("x", "Independent variable (x ≠ 0 when n < 1)", id = "var_x", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("n", "Any real constant exponent", id = "exp_n", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Differentiates power functions by multiplying by the exponent and decrementing the exponent by 1.",
            conditions = listOf("x ≠ 0 when n < 1"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "calc_product_rule",
            name = "Product Rule",
            expression = "d/dx [u · v] = u' · v + u · v'",
            plainTextExpression = "d/dx(u * v) = u' * v + u * v'",
            category = FormulaCategory.CALCULUS,
            aliases = listOf("Leibniz product rule"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("u", "First differentiable function of x", id = "fn_u", type = VariableDataType.FUNCTION, role = VariableRole.INPUT),
                VariableDefinition("v", "Second differentiable function of x", id = "fn_v", type = VariableDataType.FUNCTION, role = VariableRole.INPUT),
                VariableDefinition("u'", "Derivative du/dx", id = "deriv_u", type = VariableDataType.FUNCTION, role = VariableRole.INTERMEDIATE),
                VariableDefinition("v'", "Derivative dv/dx", id = "deriv_v", type = VariableDataType.FUNCTION, role = VariableRole.INTERMEDIATE)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("u", "Numerator differentiable function of x", id = "fn_u", type = VariableDataType.FUNCTION, role = VariableRole.INPUT),
                VariableDefinition("v", "Denominator differentiable function of x (v ≠ 0)", id = "fn_v", type = VariableDataType.FUNCTION, role = VariableRole.INPUT, restriction = "v(x) ≠ 0"),
                VariableDefinition("u'", "Derivative du/dx", id = "deriv_u", type = VariableDataType.FUNCTION, role = VariableRole.INTERMEDIATE),
                VariableDefinition("v'", "Derivative dv/dx", id = "deriv_v", type = VariableDataType.FUNCTION, role = VariableRole.INTERMEDIATE)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("f", "Outer differentiable function", id = "fn_f", type = VariableDataType.FUNCTION, role = VariableRole.INPUT),
                VariableDefinition("g", "Inner differentiable function", id = "fn_g", type = VariableDataType.FUNCTION, role = VariableRole.INPUT)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            constants = listOf(eulerConstant),
            variables = listOf(
                VariableDefinition("x", "Independent variable (x > 0 for ln(x))", id = "var_x", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("e", "Euler's number (≈ 2.71828)", id = "const_e", type = VariableDataType.POSITIVE_REAL, role = VariableRole.CONSTANT, defaultValue = kotlin.math.E, isUserEditable = false)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("x", "Angle measured in radians", id = "angle_x", type = VariableDataType.ANGLE, role = VariableRole.INPUT, unit = "rad", dimension = UnitDimension.ANGLE)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("n", "Real constant exponent (n ≠ -1)", id = "exp_n", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "n ≠ -1"),
                VariableDefinition("C", "Constant of integration", id = "const_c", type = VariableDataType.REAL, role = VariableRole.CONSTANT)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("x", "Non-zero independent variable", id = "var_x", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "x ≠ 0"),
                VariableDefinition("C", "Constant of integration", id = "const_c", type = VariableDataType.REAL, role = VariableRole.CONSTANT)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            constants = listOf(eulerConstant),
            variables = listOf(
                VariableDefinition("a", "Non-zero constant coefficient", id = "coeff_a", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "a ≠ 0"),
                VariableDefinition("x", "Independent variable", id = "var_x", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("C", "Constant of integration", id = "const_c", type = VariableDataType.REAL, role = VariableRole.CONSTANT)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("u", "Chosen differentiable factor to differentiate", id = "fn_u", type = VariableDataType.FUNCTION, role = VariableRole.INPUT),
                VariableDefinition("dv", "Remaining differential factor to integrate into v", id = "diff_dv", type = VariableDataType.FUNCTION, role = VariableRole.INPUT),
                VariableDefinition("v", "Antiderivative ∫ dv", id = "fn_v", type = VariableDataType.FUNCTION, role = VariableRole.INTERMEDIATE),
                VariableDefinition("du", "Differential du = u'(x) dx", id = "diff_du", type = VariableDataType.FUNCTION, role = VariableRole.INTERMEDIATE)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("f", "Continuous function on [a, b]", id = "fn_f", type = VariableDataType.FUNCTION, role = VariableRole.INPUT),
                VariableDefinition("F", "Any antiderivative of f (F' = f)", id = "antideriv_F", type = VariableDataType.FUNCTION, role = VariableRole.INTERMEDIATE),
                VariableDefinition("a", "Lower limit of integration", id = "limit_a", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("b", "Upper limit of integration", id = "limit_b", type = VariableDataType.REAL, role = VariableRole.INPUT)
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
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("f⁽ⁿ⁾(0)", "nth derivative of f evaluated at x = 0", id = "deriv_at_0", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("n", "Non-negative integer summation index (0, 1, 2, …)", id = "idx_n", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INDEX),
                VariableDefinition("n!", "Factorial of n (0! = 1)", id = "fact_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INTERMEDIATE),
                VariableDefinition("x", "Point within the radius of convergence", id = "var_x", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Approximates an infinitely differentiable function around x = 0 as a polynomial power series. General Taylor series replaces 0 with center a and xⁿ with (x - a)ⁿ.",
            conditions = listOf("Valid within the series radius of convergence"),
            displayOrder = 12
        ),

        // ==================== STATISTICS (9: 3 T1, 6 T3) ====================
        FormulaEntry(
            id = "prob_mean",
            name = "Arithmetic Mean",
            expression = "x̄ = (1 / n) · Σ xᵢ",
            plainTextExpression = "x_bar = (1/n) * sum(x_i)",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("average", "sample mean"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("x̄", "Arithmetic mean of the dataset", id = "mean_x", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("xᵢ", "List of data values", id = "data_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("n", "Number of observations (computed automatically)", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INTERMEDIATE, restriction = "n ≥ 1")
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
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("σ²", "Population variance", id = "pop_var", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("xᵢ", "Values in the entire population", id = "data_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("μ", "Population mean (derived from dataset)", id = "mean_mu", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("N", "Total population size (N ≥ 1)", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INTERMEDIATE, restriction = "N ≥ 1")
            ),
            explanation = "Measures average squared deviation from the true mean using Welford's algorithm for numerical stability. Distinct from sample variance, which divides by n - 1.",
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
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("s²", "Sample variance", id = "sample_var", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("xᵢ", "Sample observations (at least 2 values)", id = "data_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("x̄", "Sample mean (derived from dataset)", id = "mean_x", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("n", "Sample size (n > 1)", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INTERMEDIATE, restriction = "n > 1")
            ),
            explanation = "Estimates population variance from a subset using Bessel's correction (n - 1) and Welford's online algorithm.",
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
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("s", "Sample standard deviation", id = "sample_sd", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("s²", "Sample variance", id = "sample_var", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("xᵢ", "Sample observations (at least 2 values)", id = "data_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("x̄", "Sample mean (derived from dataset)", id = "mean_x", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("n", "Sample size (n > 1)", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INTERMEDIATE, restriction = "n > 1")
            ),
            explanation = "Quantifies spread around the sample mean using Bessel's correction (n - 1) and Welford's numerically stable algorithm.",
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("z", "Number of standard deviations from the mean", id = "z_score", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("x", "Observed data value", id = "obs_x", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("μ", "Mean of the distribution", id = "mean_mu", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("σ", "Standard deviation (σ > 0)", id = "std_sigma", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "σ > 0")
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("CV", "Unitless relative dispersion (%)", id = "cv_pct", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("s", "Sample standard deviation (s ≥ 0)", id = "std_s", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("x̄", "Sample mean (x̄ ≠ 0)", id = "mean_x", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "x̄ ≠ 0")
            ),
            explanation = "Compares variability across datasets with different units or widely differing means.",
            conditions = listOf("s ≥ 0", "x̄ ≠ 0"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "stat_iqr",
            name = "Interquartile Range (IQR)",
            expression = "IQR = Q₃ - Q₁",
            plainTextExpression = "IQR = Q3 - Q1",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("middle 50 percent spread", "quartile range"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("IQR", "Spread of the middle 50% of ordered data", id = "iqr_out", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Q₁", "First (25th percentile) quartile", id = "q1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("Q₃", "Third (75th percentile) quartile (Q₃ ≥ Q₁)", id = "q3", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "Q₃ ≥ Q₁"),
                VariableDefinition("Lower Fence", "Outlier lower fence Q₁ - 1.5·IQR", id = "lower_fence", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Upper Fence", "Outlier upper fence Q₃ + 1.5·IQR", id = "upper_fence", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Measures statistical dispersion robustly against extreme outliers. Values below Q₁ - 1.5·IQR or above Q₃ + 1.5·IQR are commonly flagged as outliers.",
            conditions = listOf("Q₃ ≥ Q₁"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "stat_pearson_r",
            name = "Pearson Correlation Coefficient",
            expression = "r = Σ((xᵢ - x̄)(yᵢ - ȳ)) / √(Σ(xᵢ - x̄)² · Σ(yᵢ - ȳ)²)",
            plainTextExpression = "r = sum((x_i-x_bar)*(y_i-y_bar)) / sqrt(sum((x_i-x_bar)^2) * sum((y_i-y_bar)^2))",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("correlation r", "linear correlation"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("r", "Linear correlation coefficient in [-1, 1]", id = "corr_r", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("r²", "Coefficient of determination", id = "r_squared", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("(xᵢ, yᵢ)", "Paired observations (at least 2 pairs)", id = "xy_pairs", type = VariableDataType.PAIRED_NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("xᵢ", "x-values", id = "data_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("yᵢ", "y-values", id = "data_y", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("x̄", "Mean of x", id = "mean_x", type = VariableDataType.REAL, role = VariableRole.INTERMEDIATE),
                VariableDefinition("ȳ", "Mean of y", id = "mean_y", type = VariableDataType.REAL, role = VariableRole.INTERMEDIATE)
            ),
            explanation = "Measures strength and direction of a linear relationship between two variables. r = +1 is perfect positive correlation, -1 perfect negative, and 0 no linear correlation.",
            conditions = listOf("n ≥ 2", "Both x and y have non-zero variance"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "stat_linear_regression",
            name = "Simple Linear Regression (Slope)",
            expression = "b₁ = Σ((xᵢ - x̄)(yᵢ - ȳ)) / Σ(xᵢ - x̄)²,  ŷ = b₀ + b₁·x",
            plainTextExpression = "b1 = sum((x_i-x_bar)*(y_i-y_bar)) / sum((x_i-x_bar)^2), y_hat = b0 + b1*x",
            category = FormulaCategory.STATISTICS,
            aliases = listOf("least squares line", "best fit slope"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("(xᵢ, yᵢ)", "Paired observations (at least 2 pairs)", id = "xy_pairs", type = VariableDataType.PAIRED_NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("xᵢ", "Independent x-values", id = "data_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("yᵢ", "Dependent y-values", id = "data_y", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("x", "Optional prediction x-value", id = "predict_x", type = VariableDataType.REAL, role = VariableRole.INPUT, isOptional = true),
                VariableDefinition("b₁", "Ordinary least-squares slope", id = "slope_b1", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("b₀", "Intercept equal to ȳ - b₁ · x̄", id = "intercept_b0", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("r²", "Coefficient of determination (goodness of fit)", id = "r_squared", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("ŷ", "Predicted y-value for optional input x", id = "y_hat", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Fits the straight line minimizing the sum of squared vertical residuals between observed values yᵢ and predictions ŷᵢ.",
            conditions = listOf("n ≥ 2", "Σ(xᵢ - x̄)² > 0"),
            displayOrder = 9
        ),

        // ==================== PROBABILITY (10: 4 T1, 5 T2, 1 T3) ====================
        FormulaEntry(
            id = "prob_classical",
            name = "Classical Probability",
            expression = "P(A) = n(A) / n(S)",
            plainTextExpression = "P(A) = n(A) / n(S)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("basic probability", "favorable over total"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("P(A)", "Probability of event A (0 ≤ P(A) ≤ 1)", id = "p_a", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("n(A)", "Number of favorable outcomes (0 ≤ n(A) ≤ n(S))", id = "n_a", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT, restriction = "0 ≤ n(A) ≤ n(S)"),
                VariableDefinition("n(S)", "Total number of equally likely outcomes (n(S) > 0)", id = "n_s", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n(S) > 0")
            ),
            explanation = "Computes the likelihood of an event when all outcomes in sample space S are finite and equally likely.",
            conditions = listOf("n(S) > 0", "0 ≤ n(A) ≤ n(S)", "All outcomes equally likely"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "prob_complement",
            name = "Complement Rule",
            expression = "P(A') = 1 - P(A)",
            plainTextExpression = "P(not A) = 1 - P(A)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("probability of not A", "at least one rule"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("P(A')", "Probability that event A does not occur", id = "p_not_a", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("P(A)", "Probability that event A occurs (0 ≤ P(A) ≤ 1)", id = "p_a", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT)
            ),
            explanation = "Calculates the probability of an event not occurring; especially helpful for 'at least one' problems via 1 - P(none).",
            conditions = listOf("0 ≤ P(A) ≤ 1"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "prob_addition",
            name = "Addition Rule (General)",
            expression = "P(A ∪ B) = P(A) + P(B) - P(A ∩ B)",
            plainTextExpression = "P(A or B) = P(A) + P(B) - P(A and B)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("union probability", "P(A or B)"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("P(A ∪ B)", "Probability that A, B, or both occur", id = "p_a_union_b", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("P(A)", "Probability of event A", id = "p_a", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT),
                VariableDefinition("P(B)", "Probability of event B", id = "p_b", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT),
                VariableDefinition("P(A ∩ B)", "Probability that both A and B occur simultaneously", id = "p_a_intersect_b", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT)
            ),
            explanation = "Subtracts the overlap to prevent double-counting outcomes shared by both events. Enforces Fréchet bounds on P(A ∩ B).",
            conditions = listOf("max(0, P(A) + P(B) - 1) ≤ P(A ∩ B) ≤ min(P(A), P(B))"),
            specialCases = listOf("Mutually exclusive: P(A ∩ B) = 0"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "prob_conditional",
            name = "Conditional Probability",
            expression = "P(A|B) = P(A ∩ B) / P(B),  P(B) > 0",
            plainTextExpression = "P(A|B) = P(A and B) / P(B), P(B) > 0",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("probability given B"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("P(A|B)", "Probability of A given that B has occurred", id = "p_a_given_b", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("P(A ∩ B)", "Joint probability of A and B (≤ P(B))", id = "p_a_intersect_b", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT),
                VariableDefinition("P(B)", "Probability of conditioning event B (> 0)", id = "p_b", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT, restriction = "P(B) > 0")
            ),
            explanation = "Restricts the sample space to outcomes where B holds. For independent events, P(A|B) = P(A) and P(A ∩ B) = P(A)·P(B).",
            conditions = listOf("P(B) > 0", "0 ≤ P(A ∩ B) ≤ P(B)"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "prob_bayes",
            name = "Bayes' Theorem",
            expression = "P(A|B) = P(B|A) · P(A) / P(B),  P(B) > 0",
            plainTextExpression = "P(A|B) = P(B|A) * P(A) / P(B), P(B) > 0",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("Bayes rule", "posterior probability"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("P(A|B)", "Posterior probability of A given B", id = "p_a_given_b", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("P(B|A)", "Likelihood of B given A", id = "p_b_given_a", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT),
                VariableDefinition("P(A)", "Prior probability of event A", id = "p_a", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT),
                VariableDefinition("P(B)", "Marginal probability of evidence B (> 0)", id = "p_b", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT, restriction = "P(B) > 0")
            ),
            explanation = "Updates the probability of a hypothesis A based on observed evidence B. Enforces P(B|A)·P(A) ≤ P(B).",
            conditions = listOf("P(B) > 0", "P(B|A) · P(A) ≤ P(B)"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "prob_permutations",
            name = "Permutations",
            expression = "P(n, r) = n! / (n - r)!",
            plainTextExpression = "P(n, r) = n! / (n - r)!",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("nPr formula", "ordered arrangements"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("P(n, r)", "Number of ordered arrangements", id = "perm_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT),
                VariableDefinition("n", "Total number of distinct items", id = "count_n", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT),
                VariableDefinition("r", "Number of ordered items selected (0 ≤ r ≤ n)", id = "count_r", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT, restriction = "0 ≤ r ≤ n")
            ),
            explanation = "Counts ordered arrangements of r items chosen without replacement from n distinct items using exact BigInteger arithmetic.",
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("C(n, r)", "Number of unordered subsets", id = "comb_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT),
                VariableDefinition("n", "Total number of distinct items", id = "count_n", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT),
                VariableDefinition("r", "Number of items selected regardless of order (0 ≤ r ≤ n)", id = "count_r", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT, restriction = "0 ≤ r ≤ n")
            ),
            explanation = "Counts unordered subsets of size r selected without replacement from n distinct items using exact overflow-free arithmetic.",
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
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("E[X]", "Long-run probability-weighted average outcome", id = "expected_x", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Var(X)", "Variance of the discrete random variable", id = "var_x", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("(xᵢ, pᵢ)", "Paired outcomes and probabilities (Σ pᵢ = 1)", id = "xp_pairs", type = VariableDataType.PAIRED_NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("xᵢ", "Possible numeric outcomes of random variable X", id = "outcomes_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("P(X = xᵢ)", "Probability of outcome xᵢ (sums to 1)", id = "probs_p", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT)
            ),
            explanation = "Computes the theoretical mean value (and variance) of a discrete random variable across infinitely many repeated trials.",
            conditions = listOf("Each pᵢ ∈ [0, 1]", "Σ P(X = xᵢ) = 1"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "prob_binomial_dist",
            name = "Binomial Probability Distribution",
            expression = "P(X = k) = C(n, k) · pᵏ · (1 - p)ⁿ⁻ᵏ",
            plainTextExpression = "P(X = k) = C(n, k) * p^k * (1 - p)^(n - k)",
            category = FormulaCategory.PROBABILITY,
            aliases = listOf("binomial PMF", "Bernoulli trials"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("P(X = k)", "Exact probability of k successes", id = "pmf_out", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("μ", "Mean number of successes (n · p)", id = "mean_out", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("σ²", "Variance (n · p · (1 - p))", id = "var_out", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("n", "Number of independent Bernoulli trials", id = "trials_n", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT),
                VariableDefinition("k", "Exact number of successes (0 ≤ k ≤ n)", id = "successes_k", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT, restriction = "0 ≤ k ≤ n"),
                VariableDefinition("p", "Constant probability of success per trial", id = "prob_p", type = VariableDataType.PROBABILITY, role = VariableRole.INPUT, restriction = "0 ≤ p ≤ 1")
            ),
            explanation = "Gives the probability of obtaining exactly k successes in n independent trials using overflow-free log-space lgamma arithmetic.",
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(eulerConstant),
            variables = listOf(
                VariableDefinition("P(X = k)", "Probability of observing exactly k events", id = "pmf_out", type = VariableDataType.PROBABILITY, role = VariableRole.OUTPUT),
                VariableDefinition("λ", "Average expected event count per interval (λ > 0)", id = "lambda", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "λ > 0"),
                VariableDefinition("k", "Observed non-negative integer event count", id = "events_k", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT),
                VariableDefinition("e", "Euler's number (≈ 2.71828)", id = "const_e", type = VariableDataType.POSITIVE_REAL, role = VariableRole.CONSTANT, defaultValue = kotlin.math.E, isUserEditable = false)
            ),
            explanation = "Models the probability of k rare, independent events occurring in a fixed interval at average rate λ, evaluated safely in log-space.",
            conditions = listOf("λ > 0", "k ∈ {0, 1, 2, …}"),
            displayOrder = 10
        ),

        // ==================== COMMERCIAL MATH (9: 6 T1, 3 T2) ====================
        FormulaEntry(
            id = "fin_simple_interest",
            name = "Simple Interest",
            expression = "I = P · r · t,  A = P · (1 + r · t)",
            plainTextExpression = "I = P*r*t, A = P*(1 + r*t)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("SI formula", "principal rate time"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("I", "Total simple interest earned or paid", id = "interest_i", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("A", "Total accumulated amount (P + I)", id = "amount_a", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("P", "Initial principal amount", id = "principal_p", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Annual interest rate (% per year, e.g. 5 for 5%)", id = "rate_r_pct", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("t", "Time period in years", id = "time_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "yr")
            ),
            explanation = "Computes interest strictly on the original principal without compounding previous interest. Enter annual rate as a percentage (e.g., 5 for 5%; internally r = 0.05).",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "fin_compound_interest",
            name = "Compound Interest",
            expression = "A = P · (1 + r / n)^(n · t)",
            plainTextExpression = "A = P * (1 + r/n)^(n*t)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("CI formula", "compounded amount"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("A", "Final accumulated amount (Principal + Interest)", id = "amount_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("CI", "Total compound interest earned (A - P)", id = "interest_ci", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("P", "Initial principal", id = "principal_p", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Nominal annual interest rate (% per year, e.g. 6 for 6%)", id = "rate_r_pct", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("n", "Compounding periods per year (n ≥ 1)", id = "periods_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1"),
                VariableDefinition("t", "Number of years", id = "time_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "yr")
            ),
            explanation = "Calculates final value when interest is reinvested n times each year. Enter annual rate as a percentage (e.g., 6 for 6%). Requires 1 + (r/100)/n > 0.",
            conditions = listOf("n ≥ 1", "1 + r_decimal / n > 0"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "fin_continuous_compound",
            name = "Continuous Compounding",
            expression = "A = P · e^(r · t)",
            plainTextExpression = "A = P * e^(r*t)",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("PERT formula", "continuously compounded interest"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(eulerConstant),
            variables = listOf(
                VariableDefinition("A", "Accumulated amount", id = "amount_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("P", "Initial principal", id = "principal_p", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Continuous annual rate (% per year, e.g. 5 for 5%)", id = "rate_r_pct", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("t", "Time in years", id = "time_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "yr")
            ),
            explanation = "Limiting case of compound interest as compounding frequency n approaches infinity. Enter annual rate as a percentage (e.g., 5 for 5%).",
            displayOrder = 3
        ),
        FormulaEntry(
            id = "fin_profit_loss_pct",
            name = "Profit & Loss Percentage",
            expression = "Profit % = ((SP - CP) / CP) × 100",
            plainTextExpression = "profit_pct = ((SP - CP) / CP) * 100",
            category = FormulaCategory.COMMERCIAL_MATH,
            aliases = listOf("markup percentage", "loss percent"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("Profit %", "Signed profit/loss percentage relative to cost", id = "profit_pct", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("Profit", "Absolute profit or loss (SP - CP)", id = "profit_abs", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("SP", "Selling price", id = "selling_price", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("CP", "Cost price (CP > 0)", id = "cost_price", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "CP > 0")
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("Margin %", "Gross margin percentage of revenue", id = "margin_pct", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("Gross Profit", "Revenue minus Cost", id = "gross_profit", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Revenue", "Selling price or total sales revenue (> 0)", id = "revenue", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "Revenue > 0"),
                VariableDefinition("Cost", "Cost of goods sold", id = "cost", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT)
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("Sale Price", "Final net price after discount", id = "sale_price", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Discount", "Discount amount MP × (d / 100)", id = "discount_amt", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("MP", "Marked (original list) price", id = "marked_price", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("d", "Discount percentage (%)", id = "discount_pct", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "%", dimension = UnitDimension.PERCENT)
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("CAGR", "Annualized growth rate (%)", id = "cagr_pct", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("EV", "Ending investment value (> 0)", id = "ending_val", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "EV > 0"),
                VariableDefinition("BV", "Beginning investment value (> 0)", id = "beginning_val", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "BV > 0"),
                VariableDefinition("n", "Number of years (n > 0)", id = "years_n", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "n > 0")
            ),
            explanation = "Finds the smoothed constant annual return rate required for an investment to grow from BV to EV over n years. Computed via expm1(ln(EV / BV) / n) for high precision.",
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("EMI", "Fixed periodic payment amount", id = "emi_out", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Total Paid", "Total paid over n installments (EMI × n)", id = "total_paid", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Total Interest", "Total interest paid (Total Paid - P)", id = "total_interest", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("P", "Loan principal borrowed", id = "principal_p", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Periodic interest rate (% per period; e.g. 0.75 for 9% annual / 12)", id = "rate_r_pct", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "%", dimension = UnitDimension.PERCENT, restriction = "r ≥ 0"),
                VariableDefinition("n", "Total number of installment periods", id = "periods_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1")
            ),
            explanation = "Calculates the constant payment per period that fully amortizes a loan over n installments at periodic rate r. Uses expm1/log1p for small rates and handles r = 0 directly (EMI = P / n).",
            conditions = listOf("r ≥ 0 (periodic rate %)", "n ≥ 1"),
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("PV", "Equivalent value today", id = "pv_out", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("FV", "Future cash flow amount", id = "fv_in", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Discount rate per period (% per period, r > -100%)", id = "rate_r_pct", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "%", dimension = UnitDimension.PERCENT, restriction = "r > -100%"),
                VariableDefinition("n", "Number of compounding periods (n ≥ 0)", id = "periods_n", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT)
            ),
            explanation = "Discounts a future lump-sum value back to today's purchasing power using periodic discount rate r (% per period).",
            conditions = listOf("r > -100% (1 + r_decimal > 0)", "n ≥ 0"),
            displayOrder = 9
        ),

        // ==================== PHYSICS (14: 8 T1, 6 T2) ====================
        FormulaEntry(
            id = "phys_kinematics_v",
            name = "Final Velocity (Constant Acceleration)",
            expression = "v = v₀ + a · t",
            plainTextExpression = "v = v0 + a*t",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("first equation of motion", "velocity time equation"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("v", "Final velocity", id = "vel_v", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "m/s", dimension = UnitDimension.SPEED),
                VariableDefinition("v₀", "Initial velocity", id = "vel_v0", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED),
                VariableDefinition("a", "Constant acceleration", id = "accel_a", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s²", dimension = UnitDimension.ACCELERATION),
                VariableDefinition("t", "Elapsed time", id = "time_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "s", dimension = UnitDimension.TIME)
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("s", "Displacement", id = "disp_s", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("v₀", "Initial velocity", id = "vel_v0", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED),
                VariableDefinition("a", "Constant acceleration", id = "accel_a", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s²", dimension = UnitDimension.ACCELERATION),
                VariableDefinition("t", "Elapsed time", id = "time_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "s", dimension = UnitDimension.TIME)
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("v", "Final velocity (±√(v₀² + 2as))", id = "vel_v", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "m/s", dimension = UnitDimension.SPEED),
                VariableDefinition("v₀", "Initial velocity", id = "vel_v0", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED),
                VariableDefinition("a", "Constant acceleration", id = "accel_a", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s²", dimension = UnitDimension.ACCELERATION),
                VariableDefinition("s", "Net displacement", id = "disp_s", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Relates velocity, acceleration, and displacement directly without needing elapsed time t. Reports both ± velocity branches when solving for v.",
            units = "v, v₀: m/s, a: m/s², s: m",
            conditions = listOf("v₀² + 2·a·s ≥ 0 for real final velocity"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "phys_newton2",
            name = "Newton's Second Law",
            expression = "F = m · a",
            plainTextExpression = "F = m * a",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("force equals mass times acceleration", "F=ma"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("F", "Net force acting on the object", id = "force_f", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "N", dimension = UnitDimension.FORCE),
                VariableDefinition("m", "Mass of the object", id = "mass_m", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "kg", dimension = UnitDimension.MASS),
                VariableDefinition("a", "Acceleration produced", id = "accel_a", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s²", dimension = UnitDimension.ACCELERATION)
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("p", "Linear momentum", id = "momentum_p", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "kg·m/s"),
                VariableDefinition("m", "Mass of the object", id = "mass_m", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "kg", dimension = UnitDimension.MASS),
                VariableDefinition("v", "Velocity of the object", id = "vel_v", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED)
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("W", "Mechanical work transferred", id = "work_w", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "J", dimension = UnitDimension.ENERGY),
                VariableDefinition("F", "Magnitude of constant applied force", id = "force_f", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "N", dimension = UnitDimension.FORCE),
                VariableDefinition("d", "Magnitude of displacement", id = "disp_d", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("θ", "Angle between force and displacement vectors", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE)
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("KE", "Translational kinetic energy", id = "kinetic_e", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT, unit = "J", dimension = UnitDimension.ENERGY),
                VariableDefinition("m", "Mass of the object", id = "mass_m", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "kg", dimension = UnitDimension.MASS),
                VariableDefinition("v", "Speed magnitude of the object (v ≥ 0)", id = "speed_v", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED)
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(gravityConstant),
            variables = listOf(
                VariableDefinition("PE", "Gravitational potential energy", id = "potential_e", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "J", dimension = UnitDimension.ENERGY),
                VariableDefinition("m", "Mass of the object", id = "mass_m", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "kg", dimension = UnitDimension.MASS),
                VariableDefinition("g", "Gravitational acceleration (defaults to 9.80665 m/s², editable)", id = "const_g", type = VariableDataType.POSITIVE_REAL, role = VariableRole.CONSTANT, unit = "m/s²", dimension = UnitDimension.ACCELERATION, defaultValue = FormulaMathHelpers.STANDARD_GRAVITY, isUserEditable = true),
                VariableDefinition("h", "Height above the reference level", id = "height_h", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("P", "Power (rate of energy transfer)", id = "power_p", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "W", dimension = UnitDimension.POWER),
                VariableDefinition("W", "Work done", id = "work_w", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "J", dimension = UnitDimension.ENERGY),
                VariableDefinition("t", "Time interval (t > 0)", id = "time_t", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "s", dimension = UnitDimension.TIME, restriction = "t > 0"),
                VariableDefinition("F", "Applied force", id = "force_f", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "N", dimension = UnitDimension.FORCE),
                VariableDefinition("v", "Collinear velocity", id = "vel_v", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED)
            ),
            explanation = "Measures how quickly work is done or energy is transferred. Switch modes between P = W / t and P = F · v.",
            units = "P: W (J/s), W: J, t: s, F: N, v: m/s",
            conditions = listOf("t > 0 for W / t mode"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "phys_gravitation",
            name = "Newton's Law of Gravitation",
            expression = "F = G · (m₁ · m₂) / r²",
            plainTextExpression = "F = G * (m1 * m2) / r^2",
            category = FormulaCategory.PHYSICS,
            aliases = listOf("universal gravitation", "gravity force"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(bigGConstant),
            variables = listOf(
                VariableDefinition("F", "Gravitational attraction force", id = "force_f", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "N", dimension = UnitDimension.FORCE),
                VariableDefinition("G", "Gravitational constant (6.67430 × 10⁻¹¹ N·m²/kg², CODATA 2018)", id = "const_G", type = VariableDataType.POSITIVE_REAL, role = VariableRole.CONSTANT, unit = "N·m²/kg²", defaultValue = FormulaMathHelpers.GRAVITATIONAL_CONSTANT, isUserEditable = false),
                VariableDefinition("m₁", "Mass of first body", id = "mass_m1", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "kg", dimension = UnitDimension.MASS),
                VariableDefinition("m₂", "Mass of second body", id = "mass_m2", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "kg", dimension = UnitDimension.MASS),
                VariableDefinition("r", "Center-to-center distance (r > 0)", id = "dist_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH, restriction = "r > 0")
            ),
            explanation = "Quantifies the mutual attractive force between any two point masses or spherically symmetric bodies using CODATA 2018 gravitational constant G.",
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("ρ", "Material density", id = "density_rho", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT, unit = "kg/m³", dimension = UnitDimension.DENSITY),
                VariableDefinition("m", "Mass of the substance", id = "mass_m", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "kg", dimension = UnitDimension.MASS),
                VariableDefinition("V", "Volume occupied (V > 0)", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m³", dimension = UnitDimension.VOLUME, restriction = "V > 0")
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("V", "Electrical potential difference (voltage)", id = "voltage_v", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "V", dimension = UnitDimension.VOLTAGE),
                VariableDefinition("I", "Electric current", id = "current_i", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "A", dimension = UnitDimension.CURRENT),
                VariableDefinition("R", "Electrical resistance (R > 0 when solving for I)", id = "resistance_r", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "Ω", dimension = UnitDimension.RESISTANCE)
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
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("P", "Electrical power dissipated or delivered", id = "power_p", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT, unit = "W", dimension = UnitDimension.POWER),
                VariableDefinition("V", "Voltage across the component", id = "voltage_v", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "V", dimension = UnitDimension.VOLTAGE),
                VariableDefinition("I", "Electric current", id = "current_i", type = VariableDataType.REAL, role = VariableRole.INPUT, unit = "A", dimension = UnitDimension.CURRENT),
                VariableDefinition("R", "Resistance (R > 0 for V² / R)", id = "resistance_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "Ω", dimension = UnitDimension.RESISTANCE)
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
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("v", "Wave propagation speed", id = "vel_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m/s", dimension = UnitDimension.SPEED),
                VariableDefinition("f", "Frequency of the wave", id = "freq_f", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "Hz", dimension = UnitDimension.FREQUENCY),
                VariableDefinition("λ", "Wavelength", id = "wavelength_lambda", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Connects the speed of a periodic wave to its frequency and wavelength.",
            units = "v: m/s, f: Hz (s⁻¹), λ: m",
            displayOrder = 14
        )
    )
}
