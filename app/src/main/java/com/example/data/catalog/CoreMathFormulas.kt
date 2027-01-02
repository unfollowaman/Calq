package com.example.data.catalog

/**
 * Verified formulas for Arithmetic, Algebra, Logarithms, and Sequences & Series.
 * All original stable IDs (`alg_*`) are preserved verbatim.
 * All Tier 1–3 variables are atomic with explicit unique IDs, roles, and dimensions.
 */
internal object CoreMathFormulas {

    val entries: List<FormulaEntry> = buildList {
        addAll(categoryFormulas(FormulaCategory.ARITHMETIC) {
            formula(
                id = "arith_percentage",
                name = "Percentage Calculation",
                expression = "P = (Part / Whole) × 100",
                plain = "P = (Part / Whole) * 100",
                readiness = DIRECT,
                aliases = listOf("percent formula", "percentage of a number"),
                conditions = listOf("Whole ≠ 0"),
                explanation = "Expresses a part as a fraction of a whole scaled to 100. Rearrange as Part = (P / 100) × Whole to find a percentage of a value."
            ) {
                out("P", "Percentage value (%)", "percent_p", unit = "%", dim = PCT)
                inp("Part", "Selected portion of the total", "part")
                inp("Whole", "Total reference quantity (Whole ≠ 0)", "whole", rest = "Whole ≠ 0")
            }
            formula(
                id = "arith_percent_change",
                name = "Percentage Change",
                expression = "% Change = ((New - Old) / |Old|) × 100",
                plain = "% Change = ((New - Old) / abs(Old)) * 100",
                readiness = DIRECT,
                aliases = listOf("percent increase", "percent decrease", "relative change"),
                conditions = listOf("Old ≠ 0"),
                specialCases = listOf("Uses |Old| in denominator so sign always matches direction of change (New - Old)."),
                explanation = "Measures relative increase or decrease from an initial value using |Old| in the denominator. Positive results indicate growth; negative results indicate decline."
            ) {
                out("% Change", "Relative percentage change (positive for increase, negative for decrease)", "percent_change", unit = "%", dim = PCT)
                inp("New", "Final or updated value", "new_val")
                inp("Old", "Initial reference value (Old ≠ 0)", "old_val", rest = "Old ≠ 0")
            }
            formula(
                id = "arith_percent_error",
                name = "Percentage Error",
                expression = "% Error = (|Approx - Exact| / |Exact|) × 100",
                plain = "% Error = (abs(Approx - Exact) / abs(Exact)) * 100",
                readiness = DIRECT,
                aliases = listOf("relative error", "measurement error"),
                conditions = listOf("Exact ≠ 0"),
                explanation = "Quantifies how far a measured or approximated quantity deviates from the exact value as a non-negative percentage."
            ) {
                out("% Error", "Non-negative percentage deviation from exact value", "percent_error", type = NONNEG, unit = "%", dim = PCT)
                inp("Approx", "Measured or estimated value", "approx_val")
                inp("Exact", "Accepted true or theoretical value (Exact ≠ 0)", "exact_val", rest = "Exact ≠ 0")
            }
            formula(
                id = "arith_ratio_proportion",
                name = "Cross-Multiplication (Proportion)",
                expression = "a / b = c / d  ⇔  a · d = b · c",
                plain = "a / b = c / d <=> a * d = b * c",
                aliases = listOf("proportion rule", "ratio equality", "rule of three"),
                conditions = listOf("b ≠ 0", "d ≠ 0"),
                explanation = "Two ratios are equivalent when their cross-products are equal. Useful for solving an unknown term in a direct proportion."
            ) {
                inp("a", "Numerator of first ratio", "ratio_a")
                inp("b", "Non-zero denominator of first ratio", "ratio_b", rest = "b ≠ 0")
                inp("c", "Numerator of second ratio", "ratio_c")
                inp("d", "Non-zero denominator of second ratio", "ratio_d", rest = "d ≠ 0")
            }
            formula(
                id = "arith_unit_rate",
                name = "Unit Rate",
                expression = "r = Q / t",
                readiness = DIRECT,
                aliases = listOf("rate per unit", "average rate"),
                conditions = listOf("t ≠ 0"),
                explanation = "Compares a quantity against one unit of another quantity, such as price per item, distance per hour, or output per minute."
            ) {
                out("r", "Rate per single unit of the denominator quantity", "rate_r")
                inp("Q", "Total measured quantity", "quantity_q")
                inp("t", "Number of base units such as time or items (t ≠ 0)", "base_t", rest = "t ≠ 0")
            }
            formula(
                id = "arith_average_speed",
                name = "Average Speed (Equal Distances)",
                expression = "v_avg = (2 · v₁ · v₂) / (v₁ + v₂)",
                plain = "v_avg = (2 * v1 * v2) / (v1 + v2)",
                readiness = DIRECT,
                aliases = listOf("round trip speed", "harmonic average speed"),
                units = "Consistent speed units (m/s, km/h, mph)",
                conditions = listOf("v₁ > 0", "v₂ > 0", "Both segments have equal distance"),
                explanation = "Gives the average speed when two equal-length segments are traveled at different speeds. It is the harmonic mean, not the arithmetic average (v₁ + v₂) / 2."
            ) {
                out("v_avg", "Overall average speed for the combined trip", "v_avg", type = POS, unit = "m/s", dim = SPEED)
                inp("v₁", "Speed over the first equal distance", "v1", type = POS, unit = "m/s", dim = SPEED, rest = "v₁ > 0")
                inp("v₂", "Speed over the second equal distance", "v2", type = POS, unit = "m/s", dim = SPEED, rest = "v₂ > 0")
            }
            formula(
                id = "arith_weighted_avg",
                name = "Weighted Average",
                expression = "x̄_w = Σ (wᵢ · xᵢ) / Σ wᵢ",
                plain = "x_bar_w = sum(w_i * x_i) / sum(w_i)",
                readiness = STRUCTURED,
                aliases = listOf("weighted mean", "GPA formula"),
                conditions = listOf("wᵢ ≥ 0 for all i", "Σ wᵢ > 0"),
                explanation = "Computes an average in which each observation contributes according to its weight. Reduces to the simple arithmetic mean when all weights are equal."
            ) {
                out("x̄_w", "Weighted arithmetic average", "weighted_mean")
                inp("xᵢ", "Individual data values", "values_x", type = NUM_LIST)
                inp("wᵢ", "Non-negative weights (Σ wᵢ > 0)", "weights_w", type = NUM_LIST, rest = "wᵢ ≥ 0, Σ wᵢ > 0")
                inp("(xᵢ, wᵢ)", "Paired values and weights", "weighted_pairs", type = PAIRED_LIST)
            }
            formula(
                id = "arith_lcm_gcd",
                name = "LCM and GCD Identity",
                expression = "a · b = GCD(a, b) · LCM(a, b)",
                plain = "a * b = gcd(a, b) * lcm(a, b)",
                readiness = SPECIAL,
                aliases = listOf("HCF LCM product", "greatest common divisor", "least common multiple"),
                conditions = listOf("a and b are positive integers"),
                explanation = "Connects the greatest common divisor and least common multiple of any two positive integers. For more than two integers, this simple product identity does not generally hold."
            ) {
                inp("a", "First positive integer", "int_a", type = POS_INT, rest = "a > 0")
                inp("b", "Second positive integer", "int_b", type = POS_INT, rest = "b > 0")
                out("GCD(a, b)", "Greatest common divisor (HCF) of a and b", "gcd_out", type = POS_INT)
                out("LCM(a, b)", "Least common multiple of a and b", "lcm_out", type = POS_INT)
                out("a · b", "Product of a and b", "product_out", type = POS_INT)
            }
            formula(
                id = "arith_exponent_product",
                name = "Laws of Exponents (Product & Quotient)",
                expression = "aᵐ · aⁿ = aᵐ⁺ⁿ,  aᵐ / aⁿ = aᵐ⁻ⁿ",
                plain = "a^m * a^n = a^(m + n), a^m / a^n = a^(m - n)",
                aliases = listOf("index laws", "exponent rules"),
                conditions = listOf("a ≠ 0 for the quotient rule", "a ≠ 0 when m ≤ 0 or n ≤ 0"),
                specialCases = listOf("a⁰ = 1 for a ≠ 0", "a⁻ⁿ = 1 / aⁿ for a ≠ 0"),
                explanation = "Multiplying powers with the same base adds exponents; dividing powers with the same non-zero base subtracts exponents."
            ) {
                inp("a", "Common base (a ≠ 0 for quotient rule or non-positive exponents)", "base_a", rest = "a ≠ 0 for division or m, n ≤ 0")
                inp("m", "First exponent", "exp_m")
                inp("n", "Second exponent", "exp_n")
            }
        })
        addAll(categoryFormulas(FormulaCategory.ALGEBRA) {
            formula(
                id = "alg_quadratic",
                name = "Quadratic Formula",
                expression = "x = (-b ± √(b² - 4ac)) / (2a)",
                plain = "x = (-b +- sqrt(b^2 - 4*a*c)) / (2*a)",
                readiness = SPECIAL,
                aliases = listOf("quadratic roots", "Sridharacharya formula"),
                conditions = listOf("a ≠ 0"),
                specialCases = listOf("Δ > 0: two distinct real roots", "Δ = 0: one repeated real root", "Δ < 0: complex conjugate pair"),
                explanation = "Finds the exact roots of any quadratic equation ax² + bx + c = 0. The discriminant Δ = b² - 4ac determines whether roots are real or complex."
            ) {
                inp("a", "Quadratic coefficient (a ≠ 0)", "coeff_a", rest = "a ≠ 0")
                inp("b", "Linear coefficient", "coeff_b")
                inp("c", "Constant term", "coeff_c")
                out("x", "Roots (real or complex conjugate pair)", "roots_x", type = COMPLEX)
                out("Δ", "Discriminant b² - 4ac", "discriminant")
            }
            formula(
                id = "alg_discriminant",
                name = "Quadratic Discriminant",
                expression = "Δ = b² - 4ac",
                plain = "Δ = b^2 - 4*a*c",
                readiness = DIRECT,
                aliases = listOf("nature of roots", "delta quadratic"),
                conditions = listOf("a, b, c ∈ ℝ", "a ≠ 0"),
                specialCases = listOf("Δ > 0: two distinct real roots", "Δ = 0: one repeated real root", "Δ < 0: two complex conjugate roots"),
                explanation = "Classifies the roots of a quadratic equation with real coefficients without solving for them directly."
            ) {
                out("Δ", "Discriminant value determining root type", "delta")
                out("Nature", "Root classification", "root_nature", type = EXPR)
                inp("a", "Quadratic coefficient (a ≠ 0)", "coeff_a", rest = "a ≠ 0")
                inp("b", "Linear coefficient", "coeff_b")
                inp("c", "Constant term", "coeff_c")
            }
            formula(
                id = "alg_vieta",
                name = "Vieta's Formulas (Quadratic)",
                expression = "r₁ + r₂ = -b / a,  r₁ · r₂ = c / a",
                plain = "r1 + r2 = -b / a, r1 * r2 = c / a",
                readiness = SPECIAL,
                aliases = listOf("sum and product of roots", "Viete formulas"),
                conditions = listOf("a ≠ 0"),
                explanation = "Relates the sum and product of a quadratic equation's roots directly to its coefficients, valid for both real and complex conjugate roots."
            ) {
                inp("a", "Quadratic coefficient (a ≠ 0)", "coeff_a", rest = "a ≠ 0")
                inp("b", "Linear coefficient", "coeff_b")
                inp("c", "Constant term", "coeff_c")
                out("r₁ + r₂", "Sum of roots (holds for real and complex roots)", "root_sum", type = COMPLEX)
                out("r₁ · r₂", "Product of roots (holds for real and complex roots)", "root_product", type = COMPLEX)
            }
            formula(
                id = "alg_diff_squares",
                name = "Difference of Squares",
                expression = "a² - b² = (a - b)(a + b)",
                plain = "a^2 - b^2 = (a - b)*(a + b)",
                aliases = listOf("difference of two squares", "factoring identity"),
                explanation = "Factors the difference between two squared terms into the product of their difference and sum."
            ) {
                inp("a", "First term or expression", "expr_a", type = EXPR)
                inp("b", "Second term or expression", "expr_b", type = EXPR)
            }
            formula(
                id = "alg_binomial_sq",
                name = "Binomial Square",
                expression = "(a + b)² = a² + 2ab + b²",
                plain = "(a + b)^2 = a^2 + 2*a*b + b^2",
                aliases = listOf("square of a sum", "perfect square trinomial"),
                specialCases = listOf("(a - b)² = a² - 2ab + b²"),
                explanation = "Expands the square of a two-term sum. For a difference (a - b)², the middle term becomes -2ab."
            ) {
                inp("a", "First term of the binomial", "expr_a", type = EXPR)
                inp("b", "Second term of the binomial", "expr_b", type = EXPR)
            }
            formula(
                id = "alg_binomial_cube",
                name = "Binomial Cube",
                expression = "(a + b)³ = a³ + 3a²b + 3ab² + b³",
                plain = "(a + b)^3 = a^3 + 3*a^2*b + 3*a*b^2 + b^3",
                aliases = listOf("cube of a sum", "cubic expansion"),
                specialCases = listOf("(a - b)³ = a³ - 3a²b + 3ab² - b³"),
                explanation = "Expands the cube of a binomial sum. For (a - b)³, the signs alternate: a³ - 3a²b + 3ab² - b³."
            ) {
                inp("a", "First term of the binomial", "expr_a", type = EXPR)
                inp("b", "Second term of the binomial", "expr_b", type = EXPR)
            }
            formula(
                id = "alg_sum_diff_cubes",
                name = "Sum & Difference of Cubes",
                expression = "a³ ± b³ = (a ± b)(a² ∓ ab + b²)",
                plain = "a^3 +- b^3 = (a +- b)*(a^2 -+ a*b + b^2)",
                aliases = listOf("factoring cubes", "cube identity"),
                explanation = "Factors a sum or difference of two cubes. The upper signs correspond to a³ + b³ and the lower signs to a³ - b³."
            ) {
                inp("a", "First term or expression", "expr_a", type = EXPR)
                inp("b", "Second term or expression", "expr_b", type = EXPR)
            }
            formula(
                id = "alg_binomial_theorem",
                name = "Binomial Theorem",
                expression = "(a + b)ⁿ = Σ C(n, k) · aⁿ⁻ᵏ · bᵏ  (k = 0 to n)",
                plain = "(a + b)^n = sum(k=0..n, C(n, k) * a^(n-k) * b^k)",
                aliases = listOf("binomial expansion", "Pascal expansion"),
                conditions = listOf("n ∈ {0, 1, 2, …}"),
                explanation = "Generalizes binomial expansion to any non-negative integer power n using binomial coefficients from Pascal's triangle."
            ) {
                inp("a", "First term of the binomial", "expr_a", type = EXPR)
                inp("b", "Second term of the binomial", "expr_b", type = EXPR)
                inp("n", "Non-negative integer exponent", "exp_n", type = NONNEG_INT)
                idx("k", "Summation index running from 0 to n", "idx_k", type = NONNEG_INT)
                mid("C(n, k)", "Binomial coefficient n! / (k! · (n - k)!)", "coeff_cnk", type = POS_INT)
            }
            formula(
                id = "alg_exponent_power",
                name = "Power of a Power Rule",
                expression = "(aᵐ)ⁿ = aᵐ·ⁿ",
                plain = "(a^m)^n = a^(m * n)",
                aliases = listOf("nested exponent", "power rule algebra"),
                conditions = listOf("For non-integer exponents, a > 0", "a ≠ 0 when m < 0 or n < 0"),
                explanation = "Raising an exponential expression to another power multiplies the exponents together. Distinct from aᵐ · aⁿ, which adds them."
            ) {
                inp("a", "Base value (a ≠ 0 if m ≤ 0 or n ≤ 0)", "base_a")
                inp("m", "Inner exponent", "exp_m")
                inp("n", "Outer exponent", "exp_n")
            }
            formula(
                id = "alg_radical_rule",
                name = "Fractional Exponent Identity",
                expression = "a^(m/n) = ⁿ√(aᵐ)",
                plain = "a^(m/n) = root(n, a^m)",
                readiness = SPECIAL,
                aliases = listOf("rational exponent", "nth root rule"),
                conditions = listOf("n is a positive integer", "a ≥ 0 for even reduced n in ℝ", "a ≠ 0 when m < 0"),
                explanation = "Connects rational exponents with radicals: the denominator sets the root index and the numerator sets the power. Odd roots properly preserve negative signs."
            ) {
                out("Result", "Evaluated real value of a^(m/n)", "radical_result")
                inp("a", "Base (a ≥ 0 for even reduced n; a ≠ 0 for m < 0)", "base_a")
                inp("m", "Integer numerator exponent", "exp_m", type = INT)
                inp("n", "Positive integer root index", "root_n", type = POS_INT, rest = "n ≥ 1")
            }
            formula(
                id = "alg_det_2x2",
                name = "2×2 Matrix Determinant",
                expression = "det([a, b; c, d]) = a · d - b · c",
                plain = "det([[a, b], [c, d]]) = a*d - b*c",
                readiness = DIRECT,
                aliases = listOf("determinant 2x2", "matrix invertibility"),
                specialCases = listOf("det = 0: matrix is singular (non-invertible)"),
                explanation = "Computes the determinant of a 2×2 matrix. A matrix is invertible precisely when its determinant is non-zero."
            ) {
                out("det", "Determinant of the 2×2 matrix", "det_out")
                inp("a", "Top-left entry", "mat_a")
                inp("b", "Top-right entry", "mat_b")
                inp("c", "Bottom-left entry", "mat_c")
                inp("d", "Bottom-right entry", "mat_d")
            }
            formula(
                id = "alg_cramer_2x2",
                name = "Cramer's Rule (2×2 Linear System)",
                expression = "x = (e·d - b·f) / (a·d - b·c),  y = (a·f - e·c) / (a·d - b·c)",
                plain = "x = (e*d - b*f)/(a*d - b*c), y = (a*f - e*c)/(a*d - b*c)",
                readiness = SPECIAL,
                aliases = listOf("simultaneous linear equations", "system of two equations"),
                conditions = listOf("a·d - b·c ≠ 0"),
                specialCases = listOf("det = 0 with zero numerator determinants: infinitely many solutions", "det = 0 otherwise: parallel lines (no solution)"),
                explanation = "Solves a system of two linear equations directly using 2×2 determinants whenever the coefficient determinant ad - bc is non-zero."
            ) {
                inp("a", "x-coefficient of equation 1 (ax + by = e)", "sys_a")
                inp("b", "y-coefficient of equation 1 (ax + by = e)", "sys_b")
                inp("e", "Constant term of equation 1", "sys_e")
                inp("c", "x-coefficient of equation 2 (cx + dy = f)", "sys_c")
                inp("d", "y-coefficient of equation 2 (cx + dy = f)", "sys_d")
                inp("f", "Constant term of equation 2", "sys_f")
                out("x", "Solution coordinate x", "sol_x")
                out("y", "Solution coordinate y", "sol_y")
                out("det", "Coefficient determinant a·d - b·c", "det_out")
            }
        })
        addAll(categoryFormulas(FormulaCategory.LOGARITHMS) {
            formula(
                id = "alg_log_base",
                name = "Logarithm Change of Base",
                expression = "log_b(x) = ln(x) / ln(b)",
                readiness = DIRECT,
                aliases = listOf("change of base formula", "base conversion log"),
                conditions = listOf("x > 0", "b > 0", "b ≠ 1"),
                explanation = "Converts a logarithm of any valid base b into natural logarithms (or base-10 logarithms: log₁₀(x) / log₁₀(b))."
            ) {
                out("y", "Calculated value of log_b(x)", "log_y")
                inp("x", "Positive argument (x > 0)", "log_x", type = POS, rest = "x > 0")
                inp("b", "Positive base (b > 0, b ≠ 1)", "log_b", type = POS, rest = "b > 0, b ≠ 1")
            }
            formula(
                id = "log_definition",
                name = "Logarithm–Exponent Equivalence",
                expression = "log_b(x) = y  ⇔  bʸ = x",
                plain = "log_b(x) = y <=> b^y = x",
                aliases = listOf("definition of logarithm", "log to exponential form"),
                conditions = listOf("x > 0", "b > 0", "b ≠ 1"),
                explanation = "Defines the logarithm as the inverse operation of exponentiation: y is the power to which base b must be raised to obtain x."
            ) {
                inp("b", "Positive base (b > 0, b ≠ 1)", "log_b", type = POS, rest = "b > 0, b ≠ 1")
                inp("x", "Positive argument (x > 0)", "log_x", type = POS, rest = "x > 0")
                out("y", "Exponent (logarithm result)", "log_y")
            }
            formula(
                id = "log_product_rule",
                name = "Logarithm Product Rule",
                expression = "log_b(x · y) = log_b(x) + log_b(y)",
                plain = "log_b(x * y) = log_b(x) + log_b(y)",
                aliases = listOf("log of a product"),
                conditions = listOf("x > 0", "y > 0", "b > 0", "b ≠ 1"),
                explanation = "Turns multiplication inside a logarithm into a sum of logarithms with the same base."
            ) {
                inp("x", "First positive argument", "arg_x", type = POS, rest = "x > 0")
                inp("y", "Second positive argument", "arg_y", type = POS, rest = "y > 0")
                inp("b", "Positive base (b > 0, b ≠ 1)", "log_b", type = POS, rest = "b > 0, b ≠ 1")
            }
            formula(
                id = "log_quotient_rule",
                name = "Logarithm Quotient Rule",
                expression = "log_b(x / y) = log_b(x) - log_b(y)",
                aliases = listOf("log of a quotient"),
                conditions = listOf("x > 0", "y > 0", "b > 0", "b ≠ 1"),
                explanation = "Turns division inside a logarithm into a difference of logarithms with the same base."
            ) {
                inp("x", "Numerator positive argument", "arg_x", type = POS, rest = "x > 0")
                inp("y", "Denominator positive argument", "arg_y", type = POS, rest = "y > 0")
                inp("b", "Positive base (b > 0, b ≠ 1)", "log_b", type = POS, rest = "b > 0, b ≠ 1")
            }
            formula(
                id = "log_power_rule",
                name = "Logarithm Power Rule",
                expression = "log_b(xᵏ) = k · log_b(x)",
                plain = "log_b(x^k) = k * log_b(x)",
                aliases = listOf("log of a power", "bring down exponent"),
                conditions = listOf("x > 0", "b > 0", "b ≠ 1"),
                explanation = "Moves an exponent from inside a logarithm out as a multiplying coefficient, enabling algebraic solutions for unknown exponents."
            ) {
                inp("x", "Positive argument (x > 0)", "arg_x", type = POS, rest = "x > 0")
                inp("k", "Real exponent", "exp_k")
                inp("b", "Positive base (b > 0, b ≠ 1)", "log_b", type = POS, rest = "b > 0, b ≠ 1")
            }
            formula(
                id = "log_natural_identities",
                name = "Natural Log Inverse Identities",
                expression = "ln(eˣ) = x,  e^(ln(x)) = x",
                plain = "ln(e^x) = x, e^(ln(x)) = x",
                aliases = listOf("ln e cancellation", "Euler logarithm identity"),
                conditions = listOf("x > 0 for e^(ln(x))"),
                specialCases = listOf("ln(1) = 0", "ln(e) = 1"),
                constants = listOf(CalqFormulaConstants.euler),
                explanation = "Expresses the inverse relationship between the natural logarithm ln and the natural exponential function eˣ."
            ) {
                inp("x", "Real number for ln(eˣ); positive (x > 0) for e^(ln(x))", "arg_x")
                cnst("e", "Euler's number (≈ 2.71828)", "const_e", default = kotlin.math.E)
            }
            formula(
                id = "log_exp_growth",
                name = "Exponential Growth & Decay",
                expression = "N(t) = N₀ · e^(k·t)",
                plain = "N(t) = N0 * e^(k*t)",
                readiness = DIRECT,
                aliases = listOf("continuous growth model", "population growth formula"),
                conditions = listOf("k and t use matching time units"),
                constants = listOf(CalqFormulaConstants.euler),
                explanation = "Models quantities whose rate of change is proportional to their current size, such as populations or radioactive decay. Ensure k and t share compatible time units."
            ) {
                out("N(t)", "Quantity at time t", "n_t", type = NONNEG)
                inp("N₀", "Initial quantity at t = 0", "n_0", type = POS, rest = "N₀ > 0")
                inp("k", "Rate constant per unit time (k > 0 growth, k < 0 decay)", "rate_k")
                inp("t", "Elapsed time (same time unit as 1/k)", "time_t", type = NONNEG)
            }
            formula(
                id = "log_half_life",
                name = "Half-Life Formula",
                expression = "N(t) = N₀ · (1 / 2)^(t / T)",
                plain = "N(t) = N0 * (1/2)^(t/T)",
                readiness = DIRECT,
                aliases = listOf("radioactive decay", "half life decay"),
                conditions = listOf("T > 0", "t and T share compatible time units"),
                explanation = "Calculates the remaining amount of a decaying substance given its half-life T. Distinct from continuous k-rate form, where T = ln(2) / |k|."
            ) {
                out("N(t)", "Remaining quantity after time t", "n_t", type = NONNEG)
                inp("N₀", "Initial quantity", "n_0", type = POS)
                inp("t", "Elapsed time", "elapsed_t", type = NONNEG, dim = TIME)
                inp("T", "Half-life period (T > 0)", "half_life_T", type = POS, dim = TIME, rest = "T > 0")
            }
        })
        addAll(categoryFormulas(FormulaCategory.SEQUENCES_SERIES) {
            formula(
                id = "seq_arith_nth",
                name = "Arithmetic Progression nth Term",
                expression = "aₙ = a₁ + (n - 1) · d",
                plain = "a_n = a1 + (n - 1) * d",
                readiness = DIRECT,
                aliases = listOf("AP nth term", "arithmetic sequence formula"),
                conditions = listOf("n ≥ 1, integer"),
                explanation = "Finds any specific term in an arithmetic sequence where consecutive terms differ by a constant d."
            ) {
                out("aₙ", "nth term of the progression", "term_an")
                inp("a₁", "First term", "term_a1")
                inp("n", "Term position (positive integer)", "count_n", type = POS_INT, rest = "n ≥ 1")
                inp("d", "Constant common difference", "diff_d")
            }
            formula(
                id = "alg_arith_series",
                name = "Arithmetic Series Sum",
                expression = "Sₙ = (n / 2) · (a₁ + aₙ)",
                plain = "S_n = (n / 2) * (a1 + a_n)",
                readiness = DIRECT,
                aliases = listOf("AP sum", "sum of arithmetic progression"),
                conditions = listOf("n ≥ 1, integer"),
                explanation = "Computes the sum of a finite arithmetic progression with constant common difference d."
            ) {
                out("Sₙ", "Sum of the first n terms", "sum_sn")
                inp("n", "Number of terms", "count_n", type = POS_INT, rest = "n ≥ 1")
                inp("a₁", "First term", "term_a1")
                inp("aₙ", "nth term, where aₙ = a₁ + (n - 1)d", "term_an")
                inp("d", "Common difference (optional alternative to aₙ)", "diff_d", opt = true)
            }
            formula(
                id = "seq_geom_nth",
                name = "Geometric Progression nth Term",
                expression = "aₙ = a₁ · rⁿ⁻¹",
                plain = "a_n = a1 * r^(n - 1)",
                readiness = DIRECT,
                aliases = listOf("GP nth term", "geometric sequence formula"),
                conditions = listOf("n ≥ 1, integer"),
                specialCases = listOf("When r = 0 and n = 1, a₁ is returned (0⁰ convention)."),
                explanation = "Finds any term in a geometric sequence where each term is obtained by multiplying the previous term by constant ratio r."
            ) {
                out("aₙ", "nth term of the geometric sequence", "term_an")
                inp("a₁", "First term", "term_a1")
                inp("r", "Common ratio between consecutive terms", "ratio_r")
                inp("n", "Term position (positive integer)", "count_n", type = POS_INT, rest = "n ≥ 1")
            }
            formula(
                id = "alg_geom_series",
                name = "Geometric Series Sum",
                expression = "Sₙ = a₁ · (1 - rⁿ) / (1 - r),  r ≠ 1",
                plain = "S_n = a1 * (1 - r^n) / (1 - r), r != 1",
                readiness = SPECIAL,
                aliases = listOf("GP sum", "finite geometric series"),
                conditions = listOf("n ≥ 1, integer"),
                specialCases = listOf("When r = 1, Sₙ = n · a₁"),
                explanation = "Computes the sum of the first n terms of a geometric sequence. For r = 1, the sum reduces directly to n · a₁."
            ) {
                out("Sₙ", "Sum of the first n terms", "sum_sn")
                inp("a₁", "First term", "term_a1")
                inp("r", "Common ratio between consecutive terms", "ratio_r")
                inp("n", "Number of terms", "count_n", type = POS_INT, rest = "n ≥ 1")
            }
            formula(
                id = "seq_geom_infinite",
                name = "Infinite Geometric Series Sum",
                expression = "S∞ = a₁ / (1 - r),  |r| < 1",
                plain = "S_inf = a1 / (1 - r), |r| < 1",
                readiness = SPECIAL,
                aliases = listOf("sum to infinity GP", "convergent geometric series"),
                conditions = listOf("|r| < 1"),
                explanation = "Calculates the exact limit of a geometric series with infinitely many terms when the common ratio lies strictly between -1 and 1. Distinct from the finite sum Sₙ."
            ) {
                out("S∞", "Convergent sum of infinitely many terms", "sum_inf")
                inp("a₁", "First term", "term_a1")
                inp("r", "Common ratio with |r| < 1", "ratio_r", rest = "|r| < 1")
            }
            formula(
                id = "seq_harmonic_mean",
                name = "Harmonic Mean (Two Numbers)",
                expression = "H = (2 · a · b) / (a + b)",
                plain = "H = (2 * a * b) / (a + b)",
                readiness = DIRECT,
                aliases = listOf("HM formula", "harmonic progression mean"),
                conditions = listOf("a ≠ 0", "b ≠ 0", "a + b ≠ 0"),
                explanation = "Gives the reciprocal of the arithmetic mean of reciprocals for two values. In general for n positive numbers, H = n / Σ(1 / xᵢ)."
            ) {
                out("H", "Harmonic mean of a and b", "harmonic_h")
                inp("a", "First non-zero number", "num_a", rest = "a ≠ 0")
                inp("b", "Second non-zero number (a + b ≠ 0)", "num_b", rest = "b ≠ 0, a + b ≠ 0")
            }
            formula(
                id = "seq_sum_natural",
                name = "Sum of First n Natural Numbers",
                expression = "Σ k = n · (n + 1) / 2",
                plain = "sum(k=1..n, k) = n * (n + 1) / 2",
                readiness = DIRECT,
                aliases = listOf("Gauss sum", "triangular number formula"),
                conditions = listOf("n ≥ 1, integer"),
                explanation = "Computes 1 + 2 + 3 + … + n directly in constant time. Special case of the arithmetic series sum with a₁ = 1 and d = 1."
            ) {
                out("Sₙ", "Exact sum 1 + 2 + … + n", "sum_out", type = POS_INT)
                idx("k", "Dummy summation index running from 1 to n", "idx_k", type = POS_INT)
                inp("n", "Count of positive integers summed", "count_n", type = POS_INT, rest = "n ≥ 1")
            }
            formula(
                id = "seq_sum_squares",
                name = "Sum of First n Squares",
                expression = "Σ k² = n · (n + 1) · (2n + 1) / 6",
                plain = "sum(k=1..n, k^2) = n * (n + 1) * (2*n + 1) / 6",
                readiness = DIRECT,
                aliases = listOf("sum of squares formula", "square pyramidal number"),
                conditions = listOf("n ≥ 1, integer"),
                explanation = "Computes 1² + 2² + 3² + … + n² in closed form without iterating through each term."
            ) {
                out("Sₙ", "Exact sum 1² + 2² + … + n²", "sum_out", type = POS_INT)
                idx("k", "Dummy summation index running from 1 to n", "idx_k", type = POS_INT)
                inp("n", "Count of squared terms", "count_n", type = POS_INT, rest = "n ≥ 1")
            }
            formula(
                id = "seq_sum_cubes",
                name = "Sum of First n Cubes",
                expression = "Σ k³ = [n · (n + 1) / 2]²",
                plain = "sum(k=1..n, k^3) = (n * (n + 1) / 2)^2",
                readiness = SPECIAL,
                aliases = listOf("Nicomachus theorem", "sum of cubes series"),
                conditions = listOf("n ≥ 1, integer"),
                explanation = "Computes 1³ + 2³ + 3³ + … + n³, which remarkably equals the square of the sum of the first n natural numbers. Computed with exact BigInteger arithmetic to avoid overflow."
            ) {
                out("Sₙ", "Exact sum 1³ + 2³ + … + n³", "sum_out", type = POS_INT)
                idx("k", "Dummy summation index running from 1 to n", "idx_k", type = POS_INT)
                inp("n", "Count of cubed terms", "count_n", type = POS_INT, rest = "n ≥ 1")
            }
        })
    }
}
