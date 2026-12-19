package com.example.data.catalog

import com.example.data.FormulaCategory
import com.example.data.FormulaEntry
import com.example.data.VariableDataType
import com.example.data.VariableDefinition

/**
 * Verified formulas for Arithmetic, Algebra, Logarithms, and Sequences & Series.
 * All original stable IDs (`alg_*`) are preserved verbatim.
 */
internal object CoreMathFormulas {

    val entries: List<FormulaEntry> = listOf(
        // ==================== ARITHMETIC (9) ====================
        FormulaEntry(
            id = "arith_percentage",
            name = "Percentage Calculation",
            expression = "P = (Part / Whole) × 100",
            plainTextExpression = "P = (Part / Whole) * 100",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("percent formula", "percentage of a number"),
            variables = listOf(
                VariableDefinition("P", "Percentage value (%)", type = VariableDataType.REAL, unit = "%"),
                VariableDefinition("Part", "Selected portion of the total", type = VariableDataType.REAL),
                VariableDefinition("Whole", "Total reference quantity (Whole ≠ 0)", type = VariableDataType.REAL, restriction = "Whole ≠ 0")
            ),
            explanation = "Expresses a part as a fraction of a whole scaled to 100. Rearrange as Part = (P / 100) × Whole to find a percentage of a value.",
            conditions = listOf("Whole ≠ 0"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "arith_percent_change",
            name = "Percentage Change",
            expression = "% Change = ((New - Old) / |Old|) × 100",
            plainTextExpression = "percent_change = ((New - Old) / abs(Old)) * 100",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("percent increase", "percent decrease", "relative change"),
            variables = listOf(
                VariableDefinition("New", "Final or updated value", type = VariableDataType.REAL),
                VariableDefinition("Old", "Initial reference value (Old ≠ 0)", type = VariableDataType.REAL, restriction = "Old ≠ 0")
            ),
            explanation = "Measures relative increase or decrease from an initial value. Positive results indicate growth; negative results indicate decline.",
            conditions = listOf("Old ≠ 0"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "arith_percent_error",
            name = "Percentage Error",
            expression = "% Error = (|Approx - Exact| / |Exact|) × 100",
            plainTextExpression = "percent_error = (abs(Approx - Exact) / abs(Exact)) * 100",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("relative error", "measurement error"),
            variables = listOf(
                VariableDefinition("Approx", "Measured or estimated value", type = VariableDataType.REAL),
                VariableDefinition("Exact", "Accepted true or theoretical value (Exact ≠ 0)", type = VariableDataType.REAL, restriction = "Exact ≠ 0")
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
            variables = listOf(
                VariableDefinition("a, c", "Numerators of the two equal ratios", type = VariableDataType.REAL),
                VariableDefinition("b, d", "Non-zero denominators of the ratios", type = VariableDataType.REAL, restriction = "b ≠ 0, d ≠ 0")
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
            variables = listOf(
                VariableDefinition("r", "Rate per single unit of the denominator quantity", type = VariableDataType.REAL),
                VariableDefinition("Q", "Total measured quantity", type = VariableDataType.REAL),
                VariableDefinition("t", "Number of base units such as time or items (t ≠ 0)", type = VariableDataType.REAL, restriction = "t ≠ 0")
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
            variables = listOf(
                VariableDefinition("v_avg", "Overall average speed for the combined trip", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("v₁", "Speed over the first equal distance", type = VariableDataType.POSITIVE_REAL, restriction = "v₁ > 0"),
                VariableDefinition("v₂", "Speed over the second equal distance", type = VariableDataType.POSITIVE_REAL, restriction = "v₂ > 0")
            ),
            explanation = "Gives the average speed when two equal-length segments are traveled at different speeds. It is the harmonic mean, not the arithmetic average (v₁ + v₂) / 2.",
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
            variables = listOf(
                VariableDefinition("x̄_w", "Weighted arithmetic average", type = VariableDataType.REAL),
                VariableDefinition("xᵢ", "Individual data values", type = VariableDataType.REAL),
                VariableDefinition("wᵢ", "Weight assigned to value xᵢ (Σ wᵢ ≠ 0)", type = VariableDataType.NON_NEGATIVE_REAL, restriction = "Σ wᵢ ≠ 0")
            ),
            explanation = "Computes an average in which each observation contributes according to its weight. Reduces to the simple arithmetic mean when all weights are equal.",
            conditions = listOf("Σ wᵢ ≠ 0"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "arith_lcm_gcd",
            name = "LCM and GCD Identity",
            expression = "a · b = GCD(a, b) · LCM(a, b)",
            plainTextExpression = "a * b = gcd(a, b) * lcm(a, b)",
            category = FormulaCategory.ARITHMETIC,
            aliases = listOf("HCF LCM product", "greatest common divisor", "least common multiple"),
            variables = listOf(
                VariableDefinition("a, b", "Two positive integers", type = VariableDataType.POSITIVE_INTEGER, restriction = "a, b > 0"),
                VariableDefinition("GCD(a, b)", "Greatest common divisor (HCF) of a and b", type = VariableDataType.POSITIVE_INTEGER),
                VariableDefinition("LCM(a, b)", "Least common multiple of a and b", type = VariableDataType.POSITIVE_INTEGER)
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
            variables = listOf(
                VariableDefinition("a", "Common base (a ≠ 0 for quotient rule)", type = VariableDataType.REAL, restriction = "a ≠ 0 for division"),
                VariableDefinition("m, n", "Exponents", type = VariableDataType.REAL)
            ),
            explanation = "Multiplying powers with the same base adds exponents; dividing powers with the same non-zero base subtracts exponents.",
            conditions = listOf("a ≠ 0 for the quotient rule"),
            specialCases = listOf("a⁰ = 1 for a ≠ 0", "a⁻ⁿ = 1 / aⁿ for a ≠ 0"),
            displayOrder = 9
        ),

        // ==================== ALGEBRA (12) ====================
        FormulaEntry(
            id = "alg_quadratic",
            name = "Quadratic Formula",
            expression = "x = (-b ± √(b² - 4ac)) / (2a)",
            plainTextExpression = "x = (-b +- sqrt(b^2 - 4*a*c)) / (2*a)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("quadratic roots", "Sridharacharya formula"),
            variables = listOf(
                VariableDefinition("a, b, c", "Real coefficients of ax² + bx + c = 0 (a ≠ 0)", type = VariableDataType.REAL, restriction = "a ≠ 0"),
                VariableDefinition("x", "Roots (solutions) of the quadratic equation", type = VariableDataType.REAL)
            ),
            explanation = "Finds the exact roots of any quadratic equation ax² + bx + c = 0. The discriminant Δ = b² - 4ac determines whether roots are real or complex.",
            conditions = listOf("a ≠ 0"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "alg_discriminant",
            name = "Quadratic Discriminant",
            expression = "Δ = b² - 4ac",
            plainTextExpression = "D = b^2 - 4*a*c",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("nature of roots", "delta quadratic"),
            variables = listOf(
                VariableDefinition("Δ", "Discriminant value determining root type", type = VariableDataType.REAL),
                VariableDefinition("a, b, c", "Real coefficients of ax² + bx + c = 0 (a ≠ 0)", type = VariableDataType.REAL, restriction = "a ≠ 0")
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
            variables = listOf(
                VariableDefinition("r₁, r₂", "Roots of ax² + bx + c = 0", type = VariableDataType.REAL),
                VariableDefinition("a, b, c", "Coefficients of the quadratic (a ≠ 0)", type = VariableDataType.REAL, restriction = "a ≠ 0")
            ),
            explanation = "Relates the sum and product of a quadratic equation's roots directly to its coefficients, allowing quick checking or reconstructing of the equation.",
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
            variables = listOf(
                VariableDefinition("a, b", "Any real or complex expressions", type = VariableDataType.EXPRESSION)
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
            variables = listOf(
                VariableDefinition("a, b", "Terms of the binomial", type = VariableDataType.EXPRESSION)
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
            variables = listOf(
                VariableDefinition("a, b", "Terms of the binomial", type = VariableDataType.EXPRESSION)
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
            variables = listOf(
                VariableDefinition("a, b", "Any real or complex expressions", type = VariableDataType.EXPRESSION)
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
            variables = listOf(
                VariableDefinition("a, b", "Terms of the binomial", type = VariableDataType.EXPRESSION),
                VariableDefinition("n", "Non-negative integer exponent", type = VariableDataType.NON_NEGATIVE_INTEGER),
                VariableDefinition("C(n, k)", "Binomial coefficient n! / (k! · (n - k)!)", type = VariableDataType.POSITIVE_INTEGER)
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
            variables = listOf(
                VariableDefinition("a", "Base value", type = VariableDataType.REAL),
                VariableDefinition("m, n", "Exponents (for real m, n assume a > 0)", type = VariableDataType.REAL)
            ),
            explanation = "Raising an exponential expression to another power multiplies the exponents together. Distinct from aᵐ · aⁿ, which adds them.",
            conditions = listOf("For non-integer exponents, a > 0"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "alg_radical_rule",
            name = "Fractional Exponent Identity",
            expression = "a^(m/n) = ⁿ√(aᵐ)",
            plainTextExpression = "a^(m/n) = root(n, a^m)",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("rational exponent", "nth root rule"),
            variables = listOf(
                VariableDefinition("a", "Base (a ≥ 0 when n is even in real numbers)", type = VariableDataType.REAL),
                VariableDefinition("m", "Integer numerator exponent", type = VariableDataType.INTEGER),
                VariableDefinition("n", "Positive integer root index", type = VariableDataType.POSITIVE_INTEGER, restriction = "n ≥ 1")
            ),
            explanation = "Connects rational exponents with radicals: the denominator sets the root index and the numerator sets the power.",
            conditions = listOf("n is a positive integer", "a ≥ 0 for even n in ℝ"),
            displayOrder = 10
        ),
        FormulaEntry(
            id = "alg_det_2x2",
            name = "2×2 Matrix Determinant",
            expression = "det([a, b; c, d]) = a · d - b · c",
            plainTextExpression = "det([[a, b], [c, d]]) = a*d - b*c",
            category = FormulaCategory.ALGEBRA,
            aliases = listOf("determinant 2x2", "matrix invertibility"),
            variables = listOf(
                VariableDefinition("a, d", "Main diagonal entries", type = VariableDataType.REAL),
                VariableDefinition("b, c", "Anti-diagonal entries", type = VariableDataType.REAL)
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
            variables = listOf(
                VariableDefinition("a, b, c, d", "Coefficients of ax + by = e and cx + dy = f", type = VariableDataType.REAL),
                VariableDefinition("e, f", "Right-hand side constants", type = VariableDataType.REAL),
                VariableDefinition("x, y", "Unique solution coordinates", type = VariableDataType.REAL)
            ),
            explanation = "Solves a system of two linear equations directly using 2×2 determinants whenever the coefficient determinant ad - bc is non-zero.",
            conditions = listOf("a·d - b·c ≠ 0"),
            displayOrder = 12
        ),

        // ==================== LOGARITHMS (8) ====================
        FormulaEntry(
            id = "alg_log_base",
            name = "Logarithm Change of Base",
            expression = "log_b(x) = ln(x) / ln(b)",
            plainTextExpression = "log_b(x) = ln(x) / ln(b)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("change of base formula", "base conversion log"),
            variables = listOf(
                VariableDefinition("x", "Positive argument (x > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "x > 0"),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", type = VariableDataType.POSITIVE_REAL, restriction = "b > 0, b ≠ 1")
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
            variables = listOf(
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", type = VariableDataType.POSITIVE_REAL, restriction = "b > 0, b ≠ 1"),
                VariableDefinition("x", "Positive argument (x > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "x > 0"),
                VariableDefinition("y", "Exponent (logarithm result)", type = VariableDataType.REAL)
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
            variables = listOf(
                VariableDefinition("x, y", "Positive arguments (x > 0, y > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "x > 0, y > 0"),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", type = VariableDataType.POSITIVE_REAL, restriction = "b > 0, b ≠ 1")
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
            variables = listOf(
                VariableDefinition("x, y", "Positive arguments (x > 0, y > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "x > 0, y > 0"),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", type = VariableDataType.POSITIVE_REAL, restriction = "b > 0, b ≠ 1")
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
            variables = listOf(
                VariableDefinition("x", "Positive argument (x > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "x > 0"),
                VariableDefinition("k", "Real exponent", type = VariableDataType.REAL),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)", type = VariableDataType.POSITIVE_REAL, restriction = "b > 0, b ≠ 1")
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
            variables = listOf(
                VariableDefinition("x", "Real number for ln(eˣ); positive (x > 0) for e^(ln(x))", type = VariableDataType.REAL),
                VariableDefinition("e", "Euler's number (≈ 2.71828)", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("N(t)", "Quantity at time t", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("N₀", "Initial quantity at t = 0", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("k", "Rate constant (k > 0 growth, k < 0 decay)", type = VariableDataType.REAL),
                VariableDefinition("t", "Elapsed time", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Models quantities whose rate of change is proportional to their current size, such as populations or radioactive decay.",
            displayOrder = 7
        ),
        FormulaEntry(
            id = "log_half_life",
            name = "Half-Life Formula",
            expression = "N(t) = N₀ · (1 / 2)^(t / T)",
            plainTextExpression = "N(t) = N0 * (1/2)^(t/T)",
            category = FormulaCategory.LOGARITHMS,
            aliases = listOf("radioactive decay", "half life decay"),
            variables = listOf(
                VariableDefinition("N(t)", "Remaining quantity after time t", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("N₀", "Initial quantity", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("t", "Elapsed time", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("T", "Half-life period (T > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "T > 0")
            ),
            explanation = "Calculates the remaining amount of a decaying substance given its half-life T. Distinct from continuous k-rate form, where T = ln(2) / |k|.",
            conditions = listOf("T > 0"),
            displayOrder = 8
        ),

        // ==================== SEQUENCES & SERIES (9) ====================
        FormulaEntry(
            id = "seq_arith_nth",
            name = "Arithmetic Progression nth Term",
            expression = "aₙ = a₁ + (n - 1) · d",
            plainTextExpression = "a_n = a1 + (n - 1) * d",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("AP nth term", "arithmetic sequence formula"),
            variables = listOf(
                VariableDefinition("aₙ", "nth term of the progression", type = VariableDataType.REAL),
                VariableDefinition("a₁", "First term", type = VariableDataType.REAL),
                VariableDefinition("n", "Term position (positive integer)", type = VariableDataType.POSITIVE_INTEGER),
                VariableDefinition("d", "Constant common difference", type = VariableDataType.REAL)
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
            variables = listOf(
                VariableDefinition("Sₙ", "Sum of the first n terms", type = VariableDataType.REAL),
                VariableDefinition("n", "Number of terms", type = VariableDataType.POSITIVE_INTEGER),
                VariableDefinition("a₁", "First term", type = VariableDataType.REAL),
                VariableDefinition("aₙ", "nth term, where aₙ = a₁ + (n - 1)d", type = VariableDataType.REAL)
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
            variables = listOf(
                VariableDefinition("aₙ", "nth term of the geometric sequence", type = VariableDataType.REAL),
                VariableDefinition("a₁", "First term", type = VariableDataType.REAL),
                VariableDefinition("r", "Common ratio between consecutive terms", type = VariableDataType.REAL),
                VariableDefinition("n", "Term position (positive integer)", type = VariableDataType.POSITIVE_INTEGER)
            ),
            explanation = "Finds any term in a geometric sequence where each term is obtained by multiplying the previous term by constant ratio r.",
            conditions = listOf("n ≥ 1, integer"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "alg_geom_series",
            name = "Geometric Series Sum",
            expression = "Sₙ = a₁ · (1 - rⁿ) / (1 - r),  r ≠ 1",
            plainTextExpression = "S_n = a1 * (1 - r^n) / (1 - r), r != 1",
            category = FormulaCategory.SEQUENCES_SERIES,
            aliases = listOf("GP sum", "finite geometric series"),
            variables = listOf(
                VariableDefinition("Sₙ", "Sum of the first n terms", type = VariableDataType.REAL),
                VariableDefinition("a₁", "First term", type = VariableDataType.REAL),
                VariableDefinition("r", "Common ratio between consecutive terms", type = VariableDataType.REAL, restriction = "r ≠ 1"),
                VariableDefinition("n", "Number of terms", type = VariableDataType.POSITIVE_INTEGER)
            ),
            explanation = "Computes the sum of the first n terms of a geometric sequence. For |r| < 1 as n → ∞, the infinite sum converges to a₁ / (1 - r).",
            conditions = listOf("r ≠ 1"),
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
            variables = listOf(
                VariableDefinition("S∞", "Convergent sum of infinitely many terms", type = VariableDataType.REAL),
                VariableDefinition("a₁", "First term", type = VariableDataType.REAL),
                VariableDefinition("r", "Common ratio with |r| < 1", type = VariableDataType.REAL, restriction = "|r| < 1")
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
            variables = listOf(
                VariableDefinition("H", "Harmonic mean of a and b", type = VariableDataType.REAL),
                VariableDefinition("a, b", "Non-zero numbers with a + b ≠ 0", type = VariableDataType.REAL, restriction = "a ≠ 0, b ≠ 0, a + b ≠ 0")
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
            variables = listOf(
                VariableDefinition("k", "Index running from 1 to n", type = VariableDataType.POSITIVE_INTEGER),
                VariableDefinition("n", "Count of positive integers summed", type = VariableDataType.POSITIVE_INTEGER)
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
            variables = listOf(
                VariableDefinition("k", "Index running from 1 to n", type = VariableDataType.POSITIVE_INTEGER),
                VariableDefinition("n", "Count of squared terms", type = VariableDataType.POSITIVE_INTEGER)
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
            variables = listOf(
                VariableDefinition("k", "Index running from 1 to n", type = VariableDataType.POSITIVE_INTEGER),
                VariableDefinition("n", "Count of cubed terms", type = VariableDataType.POSITIVE_INTEGER)
            ),
            explanation = "Computes 1³ + 2³ + 3³ + … + n³, which remarkably equals the square of the sum of the first n natural numbers.",
            conditions = listOf("n ≥ 1, integer"),
            displayOrder = 9
        )
    )
}
