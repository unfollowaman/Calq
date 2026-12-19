package com.example.data.catalog

import com.example.data.CalculationReadiness
import com.example.data.FormulaCategory
import com.example.data.FormulaConstant
import com.example.data.FormulaEntry
import com.example.data.UnitDimension
import com.example.data.VariableDataType
import com.example.data.VariableDefinition
import com.example.data.VariableRole

/**
 * Verified formulas for Arithmetic, Algebra, Logarithms, and Sequences & Series.
 * All original stable IDs (`alg_*`) are preserved verbatim.
 * All Tier 1–3 variables are atomic with explicit unique IDs, roles, and dimensions.
 */
internal object CoreMathFormulas {

    private val eulerConstant = FormulaConstant(
        id = "const_e",
        symbol = "e",
        value = kotlin.math.E,
        description = "Euler's number (≈ 2.718281828459045)",
        isUserEditable = false
    )

    val entries: List<FormulaEntry> = listOf(
        // ==================== ARITHMETIC (9: 5 T1, 1 T2, 1 T3, 2 T4) ====================
        FormulaEntry(
            id = "arith_percentage",
            name = "Percentage Calculation",
            expression = "P = (Part / Whole) × 100",
            plainTextExpression = "P = (Part / Whole) * 100",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("percent formula", "percentage of a number"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("P", "Percentage value (%)", id = "percent_p", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("Part", "Selected portion of the total", id = "part", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("Whole", "Total reference quantity (Whole ≠ 0)", id = "whole", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "Whole ≠ 0")
            ),
            explanation = "Expresses a part as a fraction of a whole scaled to 100. Rearrange as Part = (P / 100) × Whole to find a percentage of a value.",
            conditions = listOf("Whole ≠ 0"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "arith_percent_change",
            name = "Percentage Change",
            expression = "% Change = ((New - Old) / |Old|) × 100",
            plainTextExpression = "% Change = ((New - Old) / abs(Old)) * 100",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("percent increase", "percent decrease", "relative change"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("% Change", "Relative percentage change (positive for increase, negative for decrease)", id = "percent_change", type = VariableDataType.REAL, role = VariableRole.OUTPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("New", "Final or updated value", id = "new_val", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("Old", "Initial reference value (Old ≠ 0)", id = "old_val", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "Old ≠ 0")
            ),
            explanation = "Measures relative increase or decrease from an initial value using |Old| in the denominator. Positive results indicate growth; negative results indicate decline.",
            conditions = listOf("Old ≠ 0"),
            specialCases = listOf("Uses |Old| in denominator so sign always matches direction of change (New - Old)."),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "arith_percent_error",
            name = "Percentage Error",
            expression = "% Error = (|Approx - Exact| / |Exact|) × 100",
            plainTextExpression = "% Error = (abs(Approx - Exact) / abs(Exact)) * 100",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("relative error", "measurement error"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("% Error", "Non-negative percentage deviation from exact value", id = "percent_error", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT, unit = "%", dimension = UnitDimension.PERCENT),
                VariableDefinition("Approx", "Measured or estimated value", id = "approx_val", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("Exact", "Accepted true or theoretical value (Exact ≠ 0)", id = "exact_val", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "Exact ≠ 0")
            ),
            explanation = "Quantifies how far a measured or approximated quantity deviates from the exact value as a non-negative percentage.",
            conditions = listOf("Exact ≠ 0"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "arith_ratio_proportion",
            name = "Cross-Multiplication (Proportion)",
            expression = "a / b = c / d  ⇔  a · d = b · c",
            plainTextExpression = "a / b = c / d <=> a * d = b * c",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("proportion rule", "ratio equality", "rule of three"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "Numerator of first ratio", id = "ratio_a", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("b", "Non-zero denominator of first ratio", id = "ratio_b", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "b ≠ 0"),
                VariableDefinition("c", "Numerator of second ratio", id = "ratio_c", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("d", "Non-zero denominator of second ratio", id = "ratio_d", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "d ≠ 0")
            ),
            explanation = "Two ratios are equivalent when their cross-products are equal. Useful for solving an unknown term in a direct proportion.",
            conditions = listOf("b ≠ 0", "d ≠ 0"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "arith_unit_rate",
            name = "Unit Rate",
            expression = "r = Q / t",
            plainTextExpression = "r = Q / t",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("rate per unit", "average rate"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("r", "Rate per single unit of the denominator quantity", id = "rate_r", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Q", "Total measured quantity", id = "quantity_q", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("t", "Number of base units such as time or items (t ≠ 0)", id = "base_t", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "t ≠ 0")
            ),
            explanation = "Compares a quantity against one unit of another quantity, such as price per item, distance per hour, or output per minute.",
            conditions = listOf("t ≠ 0"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "arith_average_speed",
            name = "Average Speed (Equal Distances)",
            expression = "v_avg = (2 · v₁ · v₂) / (v₁ + v₂)",
            plainTextExpression = "v_avg = (2 * v1 * v2) / (v1 + v2)",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("round trip speed", "harmonic average speed"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("v_avg", "Overall average speed for the combined trip", id = "v_avg", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m/s", dimension = UnitDimension.SPEED),
                VariableDefinition("v₁", "Speed over the first equal distance", id = "v1", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED, restriction = "v₁ > 0"),
                VariableDefinition("v₂", "Speed over the second equal distance", id = "v2", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m/s", dimension = UnitDimension.SPEED, restriction = "v₂ > 0")
            ),
            explanation = "Gives the average speed when two equal-length segments are traveled at different speeds. It is the harmonic mean, not the arithmetic average (v₁ + v₂) / 2.",
            units = "Consistent speed units (m/s, km/h, mph)",
            conditions = listOf("v₁ > 0", "v₂ > 0", "Both segments have equal distance"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "arith_weighted_avg",
            name = "Weighted Average",
            expression = "x̄_w = Σ (wᵢ · xᵢ) / Σ wᵢ",
            plainTextExpression = "x_bar_w = sum(w_i * x_i) / sum(w_i)",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("weighted mean", "GPA formula"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("x̄_w", "Weighted arithmetic average", id = "weighted_mean", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("xᵢ", "Individual data values", id = "values_x", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT),
                VariableDefinition("wᵢ", "Non-negative weights (Σ wᵢ > 0)", id = "weights_w", type = VariableDataType.NUMBER_LIST, role = VariableRole.INPUT, restriction = "wᵢ ≥ 0, Σ wᵢ > 0"),
                VariableDefinition("(xᵢ, wᵢ)", "Paired values and weights", id = "weighted_pairs", type = VariableDataType.PAIRED_NUMBER_LIST, role = VariableRole.INPUT)
            ),
            explanation = "Computes an average in which each observation contributes according to its weight. Reduces to the simple arithmetic mean when all weights are equal.",
            conditions = listOf("wᵢ ≥ 0 for all i", "Σ wᵢ > 0"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "arith_lcm_gcd",
            name = "LCM and GCD Identity",
            expression = "a · b = GCD(a, b) · LCM(a, b)",
            plainTextExpression = "a * b = gcd(a, b) * lcm(a, b)",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("HCF LCM product", "greatest common divisor", "least common multiple"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "First positive integer", id = "int_a", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "a > 0"),
                VariableDefinition("b", "Second positive integer", id = "int_b", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "b > 0"),
                VariableDefinition("GCD(a, b)", "Greatest common divisor (HCF) of a and b", id = "gcd_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT),
                VariableDefinition("LCM(a, b)", "Least common multiple of a and b", id = "lcm_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT),
                VariableDefinition("a · b", "Product of a and b", id = "product_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT)
            ),
            explanation = "Connects the greatest common divisor and least common multiple of any two positive integers. For more than two integers, this simple product identity does not generally hold.",
            conditions = listOf("a and b are positive integers"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "arith_exponent_product",
            name = "Laws of Exponents (Product & Quotient)",
            expression = "aᵐ · aⁿ = aᵐ⁺ⁿ,  aᵐ / aⁿ = aᵐ⁻ⁿ",
            plainTextExpression = "a^m * a^n = a^(m + n), a^m / a^n = a^(m - n)",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("index laws", "exponent rules"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "Common base (a ≠ 0 for quotient rule or non-positive exponents)", id = "base_a", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "a ≠ 0 for division or m, n ≤ 0"),
                VariableDefinition("m", "First exponent", id = "exp_m", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("n", "Second exponent", id = "exp_n", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Multiplying powers with the same base adds exponents; dividing powers with the same non-zero base subtracts exponents.",
            conditions = listOf("a ≠ 0 for the quotient rule", "a ≠ 0 when m ≤ 0 or n ≤ 0"),
            specialCases = listOf("a⁰ = 1 for a ≠ 0", "a⁻ⁿ = 1 / aⁿ for a ≠ 0"),
            displayOrder = 9
        ),

        // ==================== ALGEBRA (12: 2 T1, 4 T2, 6 T4) ====================
        FormulaEntry(
            id = "alg_quadratic",
            name = "Quadratic Formula",
            expression = "x = (-b ± √(b² - 4ac)) / (2a)",
            plainTextExpression = "x = (-b +- sqrt(b^2 - 4*a*c)) / (2*a)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("quadratic roots", "Sridharacharya formula"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "Quadratic coefficient (a ≠ 0)", id = "coeff_a", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "a ≠ 0"),
                VariableDefinition("b", "Linear coefficient", id = "coeff_b", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("c", "Constant term", id = "coeff_c", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x", "Roots (real or complex conjugate pair)", id = "roots_x", type = VariableDataType.COMPLEX, role = VariableRole.OUTPUT),
                VariableDefinition("Δ", "Discriminant b² - 4ac", id = "discriminant", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Finds the exact roots of any quadratic equation ax² + bx + c = 0. The discriminant Δ = b² - 4ac determines whether roots are real or complex.",
            conditions = listOf("a ≠ 0"),
            specialCases = listOf("Δ > 0: two distinct real roots", "Δ = 0: one repeated real root", "Δ < 0: complex conjugate pair"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "alg_discriminant",
            name = "Quadratic Discriminant",
            expression = "Δ = b² - 4ac",
            plainTextExpression = "Δ = b^2 - 4*a*c",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("nature of roots", "delta quadratic"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("Δ", "Discriminant value determining root type", id = "delta", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("Nature", "Root classification", id = "root_nature", type = VariableDataType.EXPRESSION, role = VariableRole.OUTPUT),
                VariableDefinition("a", "Quadratic coefficient (a ≠ 0)", id = "coeff_a", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "a ≠ 0"),
                VariableDefinition("b", "Linear coefficient", id = "coeff_b", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("c", "Constant term", id = "coeff_c", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Classifies the roots of a quadratic equation with real coefficients without solving for them directly.",
            conditions = listOf("a, b, c ∈ ℝ", "a ≠ 0"),
            specialCases = listOf("Δ > 0: two distinct real roots", "Δ = 0: one repeated real root", "Δ < 0: two complex conjugate roots"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "alg_vieta",
            name = "Vieta's Formulas (Quadratic)",
            expression = "r₁ + r₂ = -b / a,  r₁ · r₂ = c / a",
            plainTextExpression = "r1 + r2 = -b / a, r1 * r2 = c / a",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("sum and product of roots", "Viete formulas"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "Quadratic coefficient (a ≠ 0)", id = "coeff_a", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "a ≠ 0"),
                VariableDefinition("b", "Linear coefficient", id = "coeff_b", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("c", "Constant term", id = "coeff_c", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("r₁ + r₂", "Sum of roots (holds for real and complex roots)", id = "root_sum", type = VariableDataType.COMPLEX, role = VariableRole.OUTPUT),
                VariableDefinition("r₁ · r₂", "Product of roots (holds for real and complex roots)", id = "root_product", type = VariableDataType.COMPLEX, role = VariableRole.OUTPUT)
            ),
            explanation = "Relates the sum and product of a quadratic equation's roots directly to its coefficients, valid for both real and complex conjugate roots.",
            conditions = listOf("a ≠ 0"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "alg_diff_squares",
            name = "Difference of Squares",
            expression = "a² - b² = (a - b)(a + b)",
            plainTextExpression = "a^2 - b^2 = (a - b)*(a + b)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("difference of two squares", "factoring identity"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "First term or expression", id = "expr_a", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT),
                VariableDefinition("b", "Second term or expression", id = "expr_b", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT)
            ),
            explanation = "Factors the difference between two squared terms into the product of their difference and sum.",
            displayOrder = 4
        ),
        FormulaEntry(
            id = "alg_binomial_sq",
            name = "Binomial Square",
            expression = "(a + b)² = a² + 2ab + b²",
            plainTextExpression = "(a + b)^2 = a^2 + 2*a*b + b^2",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("square of a sum", "perfect square trinomial"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "First term of the binomial", id = "expr_a", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT),
                VariableDefinition("b", "Second term of the binomial", id = "expr_b", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT)
            ),
            explanation = "Expands the square of a two-term sum. For a difference (a - b)², the middle term becomes -2ab.",
            specialCases = listOf("(a - b)² = a² - 2ab + b²"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "alg_binomial_cube",
            name = "Binomial Cube",
            expression = "(a + b)³ = a³ + 3a²b + 3ab² + b³",
            plainTextExpression = "(a + b)^3 = a^3 + 3*a^2*b + 3*a*b^2 + b^3",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("cube of a sum", "cubic expansion"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "First term of the binomial", id = "expr_a", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT),
                VariableDefinition("b", "Second term of the binomial", id = "expr_b", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT)
            ),
            explanation = "Expands the cube of a binomial sum. For (a - b)³, the signs alternate: a³ - 3a²b + 3ab² - b³.",
            specialCases = listOf("(a - b)³ = a³ - 3a²b + 3ab² - b³"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "alg_sum_diff_cubes",
            name = "Sum & Difference of Cubes",
            expression = "a³ ± b³ = (a ± b)(a² ∓ ab + b²)",
            plainTextExpression = "a^3 +- b^3 = (a +- b)*(a^2 -+ a*b + b^2)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("factoring cubes", "cube identity"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "First term or expression", id = "expr_a", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT),
                VariableDefinition("b", "Second term or expression", id = "expr_b", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT)
            ),
            explanation = "Factors a sum or difference of two cubes. The upper signs correspond to a³ + b³ and the lower signs to a³ - b³.",
            displayOrder = 7
        ),
        FormulaEntry(
            id = "alg_binomial_theorem",
            name = "Binomial Theorem",
            expression = "(a + b)ⁿ = Σ C(n, k) · aⁿ⁻ᵏ · bᵏ  (k = 0 to n)",
            plainTextExpression = "(a + b)^n = sum(k=0..n, C(n, k) * a^(n-k) * b^k)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("binomial expansion", "Pascal expansion"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "First term of the binomial", id = "expr_a", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT),
                VariableDefinition("b", "Second term of the binomial", id = "expr_b", type = VariableDataType.EXPRESSION, role = VariableRole.INPUT),
                VariableDefinition("n", "Non-negative integer exponent", id = "exp_n", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INPUT),
                VariableDefinition("k", "Summation index running from 0 to n", id = "idx_k", type = VariableDataType.NON_NEGATIVE_INTEGER, role = VariableRole.INDEX),
                VariableDefinition("C(n, k)", "Binomial coefficient n! / (k! · (n - k)!)", id = "coeff_cnk", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INTERMEDIATE)
            ),
            explanation = "Generalizes binomial expansion to any non-negative integer power n using binomial coefficients from Pascal's triangle.",
            conditions = listOf("n ∈ {0, 1, 2, …}"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "alg_exponent_power",
            name = "Power of a Power Rule",
            expression = "(aᵐ)ⁿ = aᵐ·ⁿ",
            plainTextExpression = "(a^m)^n = a^(m * n)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("nested exponent", "power rule algebra"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("a", "Base value (a ≠ 0 if m ≤ 0 or n ≤ 0)", id = "base_a", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("m", "Inner exponent", id = "exp_m", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("n", "Outer exponent", id = "exp_n", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Raising an exponential expression to another power multiplies the exponents together. Distinct from aᵐ · aⁿ, which adds them.",
            conditions = listOf("For non-integer exponents, a > 0", "a ≠ 0 when m < 0 or n < 0"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "alg_radical_rule",
            name = "Fractional Exponent Identity",
            expression = "a^(m/n) = ⁿ√(aᵐ)",
            plainTextExpression = "a^(m/n) = root(n, a^m)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("rational exponent", "nth root rule"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("Result", "Evaluated real value of a^(m/n)", id = "radical_result", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("a", "Base (a ≥ 0 for even reduced n; a ≠ 0 for m < 0)", id = "base_a", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("m", "Integer numerator exponent", id = "exp_m", type = VariableDataType.INTEGER, role = VariableRole.INPUT),
                VariableDefinition("n", "Positive integer root index", id = "root_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1")
            ),
            explanation = "Connects rational exponents with radicals: the denominator sets the root index and the numerator sets the power. Odd roots properly preserve negative signs.",
            conditions = listOf("n is a positive integer", "a ≥ 0 for even reduced n in ℝ", "a ≠ 0 when m < 0"),
            displayOrder = 10
        ),
        FormulaEntry(
            id = "alg_det_2x2",
            name = "2×2 Matrix Determinant",
            expression = "det([a, b; c, d]) = a · d - b · c",
            plainTextExpression = "det([[a, b], [c, d]]) = a*d - b*c",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("determinant 2x2", "matrix invertibility"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("det", "Determinant of the 2×2 matrix", id = "det_out", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("a", "Top-left entry", id = "mat_a", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("b", "Top-right entry", id = "mat_b", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("c", "Bottom-left entry", id = "mat_c", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("d", "Bottom-right entry", id = "mat_d", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Computes the determinant of a 2×2 matrix. A matrix is invertible precisely when its determinant is non-zero.",
            specialCases = listOf("det = 0: matrix is singular (non-invertible)"),
            displayOrder = 11
        ),
        FormulaEntry(
            id = "alg_cramer_2x2",
            name = "Cramer's Rule (2×2 Linear System)",
            expression = "x = (e·d - b·f) / (a·d - b·c),  y = (a·f - e·c) / (a·d - b·c)",
            plainTextExpression = "x = (e*d - b*f)/(a*d - b*c), y = (a*f - e*c)/(a*d - b*c)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("simultaneous linear equations", "system of two equations"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "x-coefficient of equation 1 (ax + by = e)", id = "sys_a", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("b", "y-coefficient of equation 1 (ax + by = e)", id = "sys_b", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("e", "Constant term of equation 1", id = "sys_e", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("c", "x-coefficient of equation 2 (cx + dy = f)", id = "sys_c", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("d", "y-coefficient of equation 2 (cx + dy = f)", id = "sys_d", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("f", "Constant term of equation 2", id = "sys_f", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x", "Solution coordinate x", id = "sol_x", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("y", "Solution coordinate y", id = "sol_y", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("det", "Coefficient determinant a·d - b·c", id = "det_out", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Solves a system of two linear equations directly using 2×2 determinants whenever the coefficient determinant ad - bc is non-zero.",
            conditions = listOf("a·d - b·c ≠ 0"),
            specialCases = listOf("det = 0 with zero numerator determinants: infinitely many solutions", "det = 0 otherwise: parallel lines (no solution)"),
            displayOrder = 12
        ),

        // ==================== LOGARITHMS (8: 3 T1, 5 T4) ====================
        FormulaEntry(
            id = "alg_log_base",
            name = "Logarithm Change of Base",
            expression = "log_b(x) = ln(x) / ln(b)",
            plainTextExpression = "log_b(x) = ln(x) / ln(b)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("change of base formula", "base conversion log"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("y", "Calculated value of log_b(x)", id = "log_y", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("x", "Positive argument (x > 0)", id = "log_x", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "x > 0"),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", id = "log_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "b > 0, b ≠ 1")
            ),
            explanation = "Converts a logarithm of any valid base b into natural logarithms (or base-10 logarithms: log₁₀(x) / log₁₀(b)).",
            conditions = listOf("x > 0", "b > 0", "b ≠ 1"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "log_definition",
            name = "Logarithm–Exponent Equivalence",
            expression = "log_b(x) = y  ⇔  bʸ = x",
            plainTextExpression = "log_b(x) = y <=> b^y = x",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("definition of logarithm", "log to exponential form"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", id = "log_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "b > 0, b ≠ 1"),
                VariableDefinition("x", "Positive argument (x > 0)", id = "log_x", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "x > 0"),
                VariableDefinition("y", "Exponent (logarithm result)", id = "log_y", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Defines the logarithm as the inverse operation of exponentiation: y is the power to which base b must be raised to obtain x.",
            conditions = listOf("x > 0", "b > 0", "b ≠ 1"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "log_product_rule",
            name = "Logarithm Product Rule",
            expression = "log_b(x · y) = log_b(x) + log_b(y)",
            plainTextExpression = "log_b(x * y) = log_b(x) + log_b(y)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("log of a product"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("x", "First positive argument", id = "arg_x", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "x > 0"),
                VariableDefinition("y", "Second positive argument", id = "arg_y", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "y > 0"),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", id = "log_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "b > 0, b ≠ 1")
            ),
            explanation = "Turns multiplication inside a logarithm into a sum of logarithms with the same base.",
            conditions = listOf("x > 0", "y > 0", "b > 0", "b ≠ 1"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "log_quotient_rule",
            name = "Logarithm Quotient Rule",
            expression = "log_b(x / y) = log_b(x) - log_b(y)",
            plainTextExpression = "log_b(x / y) = log_b(x) - log_b(y)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("log of a quotient"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("x", "Numerator positive argument", id = "arg_x", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "x > 0"),
                VariableDefinition("y", "Denominator positive argument", id = "arg_y", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "y > 0"),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", id = "log_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "b > 0, b ≠ 1")
            ),
            explanation = "Turns division inside a logarithm into a difference of logarithms with the same base.",
            conditions = listOf("x > 0", "y > 0", "b > 0", "b ≠ 1"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "log_power_rule",
            name = "Logarithm Power Rule",
            expression = "log_b(xᵏ) = k · log_b(x)",
            plainTextExpression = "log_b(x^k) = k * log_b(x)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("log of a power", "bring down exponent"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("x", "Positive argument (x > 0)", id = "arg_x", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "x > 0"),
                VariableDefinition("k", "Real exponent", id = "exp_k", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", id = "log_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "b > 0, b ≠ 1")
            ),
            explanation = "Moves an exponent from inside a logarithm out as a multiplying coefficient, enabling algebraic solutions for unknown exponents.",
            conditions = listOf("x > 0", "b > 0", "b ≠ 1"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "log_natural_identities",
            name = "Natural Log Inverse Identities",
            expression = "ln(eˣ) = x,  e^(ln(x)) = x",
            plainTextExpression = "ln(e^x) = x, e^(ln(x)) = x",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("ln e cancellation", "Euler logarithm identity"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            constants = listOf(eulerConstant),
            variables = listOf(
                VariableDefinition("x", "Real number for ln(eˣ); positive (x > 0) for e^(ln(x))", id = "arg_x", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("e", "Euler's number (≈ 2.71828)", id = "const_e", type = VariableDataType.POSITIVE_REAL, role = VariableRole.CONSTANT, defaultValue = kotlin.math.E, isUserEditable = false)
            ),
            explanation = "Expresses the inverse relationship between the natural logarithm ln and the natural exponential function eˣ.",
            conditions = listOf("x > 0 for e^(ln(x))"),
            specialCases = listOf("ln(1) = 0", "ln(e) = 1"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "log_exp_growth",
            name = "Exponential Growth & Decay",
            expression = "N(t) = N₀ · e^(k·t)",
            plainTextExpression = "N(t) = N0 * e^(k*t)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("continuous growth model", "population growth formula"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(eulerConstant),
            variables = listOf(
                VariableDefinition("N(t)", "Quantity at time t", id = "n_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("N₀", "Initial quantity at t = 0", id = "n_0", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "N₀ > 0"),
                VariableDefinition("k", "Rate constant per unit time (k > 0 growth, k < 0 decay)", id = "rate_k", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("t", "Elapsed time (same time unit as 1/k)", id = "time_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT)
            ),
            explanation = "Models quantities whose rate of change is proportional to their current size, such as populations or radioactive decay. Ensure k and t share compatible time units.",
            conditions = listOf("k and t use matching time units"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "log_half_life",
            name = "Half-Life Formula",
            expression = "N(t) = N₀ · (1 / 2)^(t / T)",
            plainTextExpression = "N(t) = N0 * (1/2)^(t/T)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("radioactive decay", "half life decay"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("N(t)", "Remaining quantity after time t", id = "n_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("N₀", "Initial quantity", id = "n_0", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT),
                VariableDefinition("t", "Elapsed time", id = "elapsed_t", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, dimension = UnitDimension.TIME),
                VariableDefinition("T", "Half-life period (T > 0)", id = "half_life_T", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, dimension = UnitDimension.TIME, restriction = "T > 0")
            ),
            explanation = "Calculates the remaining amount of a decaying substance given its half-life T. Distinct from continuous k-rate form, where T = ln(2) / |k|.",
            conditions = listOf("T > 0", "t and T share compatible time units"),
            displayOrder = 8
        ),

        // ==================== SEQUENCES & SERIES (9: 6 T1, 3 T2) ====================
        FormulaEntry(
            id = "seq_arith_nth",
            name = "Arithmetic Progression nth Term",
            expression = "aₙ = a₁ + (n - 1) · d",
            plainTextExpression = "a_n = a1 + (n - 1) * d",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("AP nth term", "arithmetic sequence formula"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("aₙ", "nth term of the progression", id = "term_an", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("a₁", "First term", id = "term_a1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("n", "Term position (positive integer)", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1"),
                VariableDefinition("d", "Constant common difference", id = "diff_d", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Finds any specific term in an arithmetic sequence where consecutive terms differ by a constant d.",
            conditions = listOf("n ≥ 1, integer"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "alg_arith_series",
            name = "Arithmetic Series Sum",
            expression = "Sₙ = (n / 2) · (a₁ + aₙ)",
            plainTextExpression = "S_n = (n / 2) * (a1 + a_n)",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("AP sum", "sum of arithmetic progression"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("Sₙ", "Sum of the first n terms", id = "sum_sn", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("n", "Number of terms", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1"),
                VariableDefinition("a₁", "First term", id = "term_a1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("aₙ", "nth term, where aₙ = a₁ + (n - 1)d", id = "term_an", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("d", "Common difference (optional alternative to aₙ)", id = "diff_d", type = VariableDataType.REAL, role = VariableRole.INPUT, isOptional = true)
            ),
            explanation = "Computes the sum of a finite arithmetic progression with constant common difference d.",
            conditions = listOf("n ≥ 1, integer"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "seq_geom_nth",
            name = "Geometric Progression nth Term",
            expression = "aₙ = a₁ · rⁿ⁻¹",
            plainTextExpression = "a_n = a1 * r^(n - 1)",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("GP nth term", "geometric sequence formula"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("aₙ", "nth term of the geometric sequence", id = "term_an", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("a₁", "First term", id = "term_a1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Common ratio between consecutive terms", id = "ratio_r", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("n", "Term position (positive integer)", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1")
            ),
            explanation = "Finds any term in a geometric sequence where each term is obtained by multiplying the previous term by constant ratio r.",
            conditions = listOf("n ≥ 1, integer"),
            specialCases = listOf("When r = 0 and n = 1, a₁ is returned (0⁰ convention)."),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "alg_geom_series",
            name = "Geometric Series Sum",
            expression = "Sₙ = a₁ · (1 - rⁿ) / (1 - r),  r ≠ 1",
            plainTextExpression = "S_n = a1 * (1 - r^n) / (1 - r), r != 1",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("GP sum", "finite geometric series"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("Sₙ", "Sum of the first n terms", id = "sum_sn", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("a₁", "First term", id = "term_a1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Common ratio between consecutive terms", id = "ratio_r", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("n", "Number of terms", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1")
            ),
            explanation = "Computes the sum of the first n terms of a geometric sequence. For r = 1, the sum reduces directly to n · a₁.",
            conditions = listOf("n ≥ 1, integer"),
            specialCases = listOf("When r = 1, Sₙ = n · a₁"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "seq_geom_infinite",
            name = "Infinite Geometric Series Sum",
            expression = "S∞ = a₁ / (1 - r),  |r| < 1",
            plainTextExpression = "S_inf = a1 / (1 - r), |r| < 1",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("sum to infinity GP", "convergent geometric series"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("S∞", "Convergent sum of infinitely many terms", id = "sum_inf", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("a₁", "First term", id = "term_a1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("r", "Common ratio with |r| < 1", id = "ratio_r", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "|r| < 1")
            ),
            explanation = "Calculates the exact limit of a geometric series with infinitely many terms when the common ratio lies strictly between -1 and 1. Distinct from the finite sum Sₙ.",
            conditions = listOf("|r| < 1"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "seq_harmonic_mean",
            name = "Harmonic Mean (Two Numbers)",
            expression = "H = (2 · a · b) / (a + b)",
            plainTextExpression = "H = (2 * a * b) / (a + b)",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("HM formula", "harmonic progression mean"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("H", "Harmonic mean of a and b", id = "harmonic_h", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("a", "First non-zero number", id = "num_a", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "a ≠ 0"),
                VariableDefinition("b", "Second non-zero number (a + b ≠ 0)", id = "num_b", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "b ≠ 0, a + b ≠ 0")
            ),
            explanation = "Gives the reciprocal of the arithmetic mean of reciprocals for two values. In general for n positive numbers, H = n / Σ(1 / xᵢ).",
            conditions = listOf("a ≠ 0", "b ≠ 0", "a + b ≠ 0"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "seq_sum_natural",
            name = "Sum of First n Natural Numbers",
            expression = "Σ k = n · (n + 1) / 2",
            plainTextExpression = "sum(k=1..n, k) = n * (n + 1) / 2",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("Gauss sum", "triangular number formula"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("Sₙ", "Exact sum 1 + 2 + … + n", id = "sum_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT),
                VariableDefinition("k", "Dummy summation index running from 1 to n", id = "idx_k", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INDEX),
                VariableDefinition("n", "Count of positive integers summed", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1")
            ),
            explanation = "Computes 1 + 2 + 3 + … + n directly in constant time. Special case of the arithmetic series sum with a₁ = 1 and d = 1.",
            conditions = listOf("n ≥ 1, integer"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "seq_sum_squares",
            name = "Sum of First n Squares",
            expression = "Σ k² = n · (n + 1) · (2n + 1) / 6",
            plainTextExpression = "sum(k=1..n, k^2) = n * (n + 1) * (2*n + 1) / 6",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("sum of squares formula", "square pyramidal number"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("Sₙ", "Exact sum 1² + 2² + … + n²", id = "sum_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT),
                VariableDefinition("k", "Dummy summation index running from 1 to n", id = "idx_k", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INDEX),
                VariableDefinition("n", "Count of squared terms", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1")
            ),
            explanation = "Computes 1² + 2² + 3² + … + n² in closed form without iterating through each term.",
            conditions = listOf("n ≥ 1, integer"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "seq_sum_cubes",
            name = "Sum of First n Cubes",
            expression = "Σ k³ = [n · (n + 1) / 2]²",
            plainTextExpression = "sum(k=1..n, k^3) = (n * (n + 1) / 2)^2",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("Nicomachus theorem", "sum of cubes series"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("Sₙ", "Exact sum 1³ + 2³ + … + n³", id = "sum_out", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.OUTPUT),
                VariableDefinition("k", "Dummy summation index running from 1 to n", id = "idx_k", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INDEX),
                VariableDefinition("n", "Count of cubed terms", id = "count_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 1")
            ),
            explanation = "Computes 1³ + 2³ + 3³ + … + n³, which remarkably equals the square of the sum of the first n natural numbers. Computed with exact BigInteger arithmetic to avoid overflow.",
            conditions = listOf("n ≥ 1, integer"),
            displayOrder = 9
        )
    )
}
