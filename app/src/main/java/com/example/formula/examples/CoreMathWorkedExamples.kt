package com.example.formula.examples

import com.example.formula.SolverValue

/**
 * Offline worked examples covering all 25 executable Core Math formulas
 * (Arithmetic 7, Algebra 6, Logarithms 3, Sequences & Series 9),
 * plus 8 conceptual-only illustrations for suitable Tier 4 identities.
 */
internal object CoreMathWorkedExamples {

    val examples: List<FormulaWorkedExample> = workedExamples {
        example(
            id = "ex_arith_percentage_percent",
            formulaId = "arith_percentage",
            modeId = "solve_percent",
            title = "Find what percent 45 is of 180",
            problem = "A student scored 45 points out of a possible 180 points on a midterm exam. What percentage score did the student earn?",
            finalAnswer = "P = 25%",
            interpretation = "The student earned 25% of the available points."
        ) {
            scalar("part", "Part", "Score earned", "45", unit = "points")
            scalar("whole", "Whole", "Total possible points", "180", unit = "points")
            assume("Whole ≠ 0.")
            s("Identify the formula", "Express the part as a fraction of the whole and multiply by 100.", "P = (Part / Whole) × 100")
            s("Substitute known values", "Replace Part with 45 and Whole with 180.", "P = (45 / 180) × 100", sub = "45 / 180 = 0.25", res = "0.25")
            s("Convert decimal to percent", "Multiply the ratio by 100 to obtain the percentage.", "0.25 × 100 = 25", res = "25", unit = "%")
            outScalar("percent_p", "Percentage", "P", 25.0, "25%", unit = "%")
        }
        example(
            id = "ex_arith_percentage_part",
            formulaId = "arith_percentage",
            modeId = "solve_part",
            title = "Find 15% of 240",
            problem = "A restaurant bill totals $240 and you want to leave a 15% tip. How much is the tip?",
            finalAnswer = "Part = 36",
            interpretation = "A 15% tip on a $240 bill is $36."
        ) {
            scalar("percent_p", "P", "Tip percentage", "15", unit = "%")
            scalar("whole", "Whole", "Bill total", "240")
            s("Rearrange for Part", "Convert percentage P to a decimal by dividing by 100.", "Part = (P / 100) × Whole")
            s("Substitute values", "Enter P = 15 and Whole = 240.", "Part = (15 / 100) × 240", sub = "0.15 × 240", res = "0.15")
            s("Multiply", "Compute the product.", "0.15 × 240 = 36", res = "36")
            outScalar("part", "Part", "Part", 36.0, "36")
        }
        example(
            id = "ex_arith_percentage_whole",
            formulaId = "arith_percentage",
            modeId = "solve_whole",
            title = "Find the whole when 30% is 75",
            problem = "Seventy-five participants completed a survey, representing 30% of the invited group. How many people were invited in total?",
            finalAnswer = "Whole = 250",
            interpretation = "A total of 250 people were invited to take the survey."
        ) {
            scalar("part", "Part", "Completed surveys", "75")
            scalar("percent_p", "P", "Completion rate", "30", unit = "%")
            assume("Percentage P ≠ 0.")
            s("Rearrange for Whole", "Divide the part by the percentage in decimal form.", "Whole = Part / (P / 100)")
            s("Convert percent to decimal", "Divide 30 by 100.", "30 / 100 = 0.30", res = "0.30")
            s("Divide", "Compute 75 divided by 0.30.", "75 / 0.30 = 250", res = "250")
            outScalar("whole", "Whole", "Whole", 250.0, "250")
        }
        example(
            id = "ex_arith_percent_change_inc",
            formulaId = "arith_percent_change",
            title = "Price increase from 80 to 100",
            problem = "A textbook's price rises from $80 to $100. Calculate the percentage change.",
            finalAnswer = "+25% (increase)",
            interpretation = "A positive result indicates a 25% price increase relative to the original $80 price."
        ) {
            scalar("new_val", "New", "New price", "100")
            scalar("old_val", "Old", "Original price", "80")
            assume("Old value ≠ 0; denominator uses |Old|.")
            s("Write the formula", "Compare the difference against the magnitude of the original value.", "% Change = ((New - Old) / |Old|) × 100")
            s("Find the change", "Subtract Old from New.", "100 - 80 = 20", res = "20")
            s("Divide and scale", "Divide by |80| and multiply by 100.", "(20 / 80) × 100 = 25", res = "25", unit = "%")
            outScalar("percent_change", "Percentage Change", "% Change", 25.0, "25%", unit = "%", note = "Increase")
        }
        example(
            id = "ex_arith_percent_change_dec",
            formulaId = "arith_percent_change",
            title = "Value decrease from 200 to 150",
            problem = "Monthly energy usage drops from 200 kWh to 150 kWh. What is the percentage change?",
            finalAnswer = "-25% (decrease)",
            interpretation = "Energy usage decreased by 25% compared with the previous month."
        ) {
            scalar("new_val", "New", "New usage", "150", unit = "kWh")
            scalar("old_val", "Old", "Previous usage", "200", unit = "kWh")
            s("Compute signed difference", "Subtract the old value from the new value.", "150 - 200 = -50", res = "-50", unit = "kWh")
            s("Divide by |Old|", "Normalize the change against |200|.", "-50 / 200 = -0.25", res = "-0.25")
            s("Convert to percent", "Multiply by 100.", "-0.25 × 100 = -25", res = "-25", unit = "%")
            outScalar("percent_change", "Percentage Change", "% Change", -25.0, "-25%", unit = "%", note = "Decrease")
        }
        example(
            id = "ex_arith_percent_error",
            formulaId = "arith_percent_error",
            title = "Lab measurement error",
            problem = "A student measures the boiling point of water as 98 °C when the accepted value is 100 °C. What is the percentage error?",
            finalAnswer = "2% error",
            interpretation = "Percentage error is always non-negative because it uses absolute values."
        ) {
            scalar("approx_val", "Approx", "Measured value", "98", unit = "°C")
            scalar("exact_val", "Exact", "Accepted value", "100", unit = "°C")
            assume("Accepted value ≠ 0.")
            s("Find absolute error", "Compute |Measured - Accepted|.", "|98 - 100| = 2", res = "2", unit = "°C")
            s("Divide by |Exact|", "Express error relative to the accepted value.", "2 / |100| = 0.02", res = "0.02")
            s("Multiply by 100", "Convert to a percentage.", "0.02 × 100 = 2", res = "2", unit = "%")
            outScalar("percent_error", "Percentage Error", "% Error", 2.0, "2%", unit = "%")
        }
        example(
            id = "ex_arith_unit_rate",
            formulaId = "arith_unit_rate",
            title = "Fuel efficiency in miles per gallon",
            problem = "A car travels 360 miles using 12 gallons of fuel. Find the unit rate in miles per gallon.",
            finalAnswer = "r = 30 miles per gallon",
            interpretation = "On average, the car covers 30 miles for every single gallon of fuel."
        ) {
            scalar("quantity_q", "Q", "Distance traveled", "360", unit = "mi")
            scalar("base_t", "t", "Fuel consumed", "12", unit = "gal")
            assume("Base units t ≠ 0.")
            s("Write the unit rate formula", "Divide total quantity by total base units.", "r = Q / t")
            s("Substitute and divide", "Divide 360 by 12.", "r = 360 / 12 = 30", res = "30", unit = "mi/gal")
            outScalar("rate_r", "Unit Rate", "r", 30.0, "30")
        }
        example(
            id = "ex_arith_average_speed",
            formulaId = "arith_average_speed",
            title = "Equal-distance round trip",
            problem = "A driver travels to a town at 60 km/h and returns along the same route at 40 km/h. Find the average speed for the entire round trip.",
            difficulty = INTERMEDIATE,
            finalAnswer = "v_avg = 48 km/h",
            interpretation = "The average speed (48 km/h) is lower than the simple mean (50 km/h) because the slower leg takes longer."
        ) {
            scalar("v1", "v₁", "Outbound speed", "60", unit = "km/h")
            scalar("v2", "v₂", "Return speed", "40", unit = "km/h")
            inUnits("v1" to "kph", "v2" to "kph")
            outUnits("v_avg" to "kph")
            assume("Equal distance traveled at each speed; v₁ > 0 and v₂ > 0.")
            s("Use harmonic mean for equal distances", "More time is spent at the slower speed, so average speed is not (60 + 40)/2.", "v_avg = 2·v₁·v₂ / (v₁ + v₂)")
            s("Compute numerator and denominator", "Evaluate 2 × 60 × 40 and 60 + 40.", "Numerator = 4800, Denominator = 100", res = "4800 / 100")
            s("Divide", "Simplify the fraction.", "4800 / 100 = 48", res = "48", unit = "km/h")
            outScalar("v_avg", "Average Speed", "v_avg", 48.0, "48 km/h", unit = "km/h", absTol = 1e-6)
        }
        example(
            id = "ex_arith_weighted_avg",
            formulaId = "arith_weighted_avg",
            title = "Weighted course grade",
            problem = "A student earns 80 on homework (weight 2), 90 on the midterm (weight 3), and 70 on the final exam (weight 5). Calculate the weighted average.",
            finalAnswer = "x̄_w = 78",
            interpretation = "The final exam carries half of the total weight, pulling the overall score below the simple average of 80."
        ) {
            given("values_x", "xᵢ", "Scores", "80, 90, 70")
            given("weights_w", "wᵢ", "Weights", "2, 3, 5")
            pairedIn("weighted_pairs", "80" to "2", "90" to "3", "70" to "5")
            assume("Weights are non-negative and Σwᵢ > 0.")
            s("Multiply each value by its weight", "Compute wᵢ · xᵢ for each category.", "80(2) = 160,  90(3) = 270,  70(5) = 350")
            s("Sum weighted values and weights", "Add both columns separately.", "Σ(wᵢ·xᵢ) = 160 + 270 + 350 = 780;  Σwᵢ = 2 + 3 + 5 = 10", res = "780 / 10")
            s("Divide", "Compute the weighted mean.", "x̄_w = 780 / 10 = 78", res = "78")
            outScalar("weighted_mean", "Weighted Average", "x̄_w", 78.0, "78")
        }
        example(
            id = "ex_arith_lcm_gcd",
            formulaId = "arith_lcm_gcd",
            title = "GCD and LCM of 12 and 18",
            problem = "Find the greatest common divisor (GCD), least common multiple (LCM), and product of 12 and 18.",
            finalAnswer = "GCD = 6, LCM = 36, a·b = 216",
            interpretation = "Verification holds: GCD × LCM = 6 × 36 = 216 = 12 × 18."
        ) {
            scalar("int_a", "a", "First integer", "12")
            scalar("int_b", "b", "Second integer", "18")
            assume("Both a and b are positive integers.")
            s("Factor into primes", "Write the prime factorization of each integer.", "12 = 2² × 3,   18 = 2 × 3²")
            s("Find GCD", "Take the lowest power of each shared prime.", "GCD(12, 18) = 2¹ × 3¹ = 6", res = "6")
            s("Use GCD × LCM = a · b", "Compute the product and divide by GCD.", "a · b = 216;   LCM = 216 / 6 = 36", res = "36")
            outInt("gcd_out", "GCD (HCF)", "GCD", 6)
            outInt("lcm_out", "LCM", "LCM", 36)
            outInt("product_out", "Product a · b", "a·b", 216)
        }
        example(
            id = "ex_alg_quadratic_real",
            formulaId = "alg_quadratic",
            title = "Two distinct real roots",
            problem = "Solve the quadratic equation x² - 5x + 6 = 0.",
            finalAnswer = "x = 2 or x = 3 (Δ = 1)",
            interpretation = "The parabola crosses the x-axis at two distinct points: (2, 0) and (3, 0)."
        ) {
            scalar("coeff_a", "a", "Quadratic coefficient", "1")
            scalar("coeff_b", "b", "Linear coefficient", "-5")
            scalar("coeff_c", "c", "Constant term", "6")
            assume("a ≠ 0 for a true quadratic equation.")
            s("Compute the discriminant", "Evaluate Δ = b² - 4ac.", "Δ = (-5)² - 4(1)(6) = 25 - 24 = 1", res = "1")
            s("Classify the roots", "Since Δ > 0, there are two distinct real roots.", "√Δ = √1 = 1", res = "1")
            s("Apply the quadratic formula", "Compute both branches of (-b ± √Δ) / (2a).", "x = (5 ± 1) / 2  ⇒  x₁ = 3, x₂ = 2", res = "2, 3")
            outExact("roots_x", "Roots", "x", SolverValue.RootSet("Two distinct real roots", listOf(SolverValue.Scalar(2.0), SolverValue.Scalar(3.0))), "x = 2, 3")
            outScalar("discriminant", "Discriminant", "Δ", 1.0, "1")
        }
        example(
            id = "ex_alg_quadratic_repeated",
            formulaId = "alg_quadratic",
            title = "One repeated real root",
            problem = "Solve x² - 6x + 9 = 0.",
            difficulty = INTERMEDIATE,
            finalAnswer = "x = 3 (repeated, Δ = 0)",
            interpretation = "A zero discriminant means the parabola touches the x-axis tangentially at a single point."
        ) {
            scalar("coeff_a", "a", "Quadratic coefficient", "1")
            scalar("coeff_b", "b", "Linear coefficient", "-6")
            scalar("coeff_c", "c", "Constant term", "9")
            s("Evaluate discriminant", "Substitute a = 1, b = -6, c = 9.", "Δ = (-6)² - 4(1)(9) = 36 - 36 = 0", res = "0")
            s("Solve for the vertex root", "When Δ = 0, both roots coincide at -b / (2a).", "x = 6 / 2 = 3", res = "3")
            outExact("roots_x", "Repeated Root", "x", SolverValue.RootSet("One repeated real root", listOf(SolverValue.Scalar(3.0))), "x = 3 (double root)")
            outScalar("discriminant", "Discriminant", "Δ", 0.0, "0")
        }
        example(
            id = "ex_alg_quadratic_complex",
            formulaId = "alg_quadratic",
            title = "Complex conjugate roots",
            problem = "Solve x² + 2x + 5 = 0 over the complex numbers.",
            difficulty = ADVANCED,
            finalAnswer = "x = -1 + 2i, -1 - 2i (Δ = -16)",
            interpretation = "The parabola never crosses the real x-axis; its roots appear as a complex conjugate pair."
        ) {
            scalar("coeff_a", "a", "Quadratic coefficient", "1")
            scalar("coeff_b", "b", "Linear coefficient", "2")
            scalar("coeff_c", "c", "Constant term", "5")
            s("Compute discriminant", "Evaluate Δ = b² - 4ac.", "Δ = 2² - 4(1)(5) = 4 - 20 = -16", res = "-16")
            s("Take square root of negative Δ", "Since Δ < 0, √Δ is purely imaginary.", "√(-16) = 4i", res = "4i")
            s("Divide real and imaginary parts by 2a", "Simplify (-2 ± 4i) / 2.", "x = -1 ± 2i", res = "-1 + 2i, -1 - 2i")
            outExact("roots_x", "Complex Roots", "x", SolverValue.RootSet(
                        "Two complex conjugate roots",
                        listOf(SolverValue.Complex(-1.0, 2.0), SolverValue.Complex(-1.0, -2.0))
                    ), "x = -1 ± 2i")
            outScalar("discriminant", "Discriminant", "Δ", -16.0, "-16")
        }
        example(
            id = "ex_alg_discriminant",
            formulaId = "alg_discriminant",
            title = "Classify roots without solving",
            problem = "Determine the discriminant and nature of the roots for 2x² - 4x + 2 = 0.",
            finalAnswer = "Δ = 0 (one repeated real root)",
            interpretation = "Factoring confirms this: 2(x - 1)² = 0 has the repeated root x = 1."
        ) {
            scalar("coeff_a", "a", "Quadratic coefficient", "2")
            scalar("coeff_b", "b", "Linear coefficient", "-4")
            scalar("coeff_c", "c", "Constant term", "2")
            assume("a ≠ 0.")
            s("Apply Δ = b² - 4ac", "Substitute a = 2, b = -4, c = 2.", "Δ = (-4)² - 4(2)(2) = 16 - 16 = 0", res = "0")
            s("Interpret sign of Δ", "Δ > 0 gives 2 real roots; Δ = 0 gives 1 repeated real root; Δ < 0 gives complex conjugates.", "Δ = 0 ⇒ One repeated real root")
            outScalar("delta", "Discriminant", "Δ", 0.0, "0")
            outExact("root_nature", "Nature of Roots", "Type", SolverValue.TextLabel("One repeated real root"), "One repeated real root")
        }
        example(
            id = "ex_alg_vieta",
            formulaId = "alg_vieta",
            title = "Sum and product of quadratic roots",
            problem = "Without solving for the roots, find the sum and product of the roots of 2x² - 10x + 12 = 0.",
            difficulty = INTERMEDIATE,
            finalAnswer = "r₁ + r₂ = 5,  r₁ · r₂ = 6",
            interpretation = "The roots are 2 and 3, matching 2 + 3 = 5 and 2 × 3 = 6."
        ) {
            scalar("coeff_a", "a", "Quadratic coefficient", "2")
            scalar("coeff_b", "b", "Linear coefficient", "-10")
            scalar("coeff_c", "c", "Constant term", "12")
            assume("a ≠ 0.")
            s("Sum of roots", "Use r₁ + r₂ = -b / a.", "r₁ + r₂ = -(-10) / 2 = 5", res = "5")
            s("Product of roots", "Use r₁ · r₂ = c / a.", "r₁ · r₂ = 12 / 2 = 6", res = "6")
            outScalar("root_sum", "Sum of Roots", "r₁ + r₂", 5.0, "5")
            outScalar("root_product", "Product of Roots", "r₁ · r₂", 6.0, "6")
        }
        example(
            id = "ex_alg_radical_rule",
            formulaId = "alg_radical_rule",
            title = "Evaluate rational power 8^(2/3)",
            problem = "Simplify 8^(2/3) by converting it into a radical expression.",
            difficulty = INTERMEDIATE,
            finalAnswer = "8^(2/3) = 4",
            interpretation = "Taking the root before raising to the power keeps numbers small and avoids unnecessary overflow."
        ) {
            scalar("base_a", "a", "Base", "8")
            scalar("exp_m", "m", "Exponent numerator", "2")
            scalar("root_n", "n", "Root index", "3")
            assume("n is a positive integer; even roots require a ≥ 0.")
            s("Rewrite as radical", "a^(m/n) = (ⁿ√a)^m.", "8^(2/3) = (³√8)²")
            s("Take the cube root first", "Evaluate ³√8 for smaller intermediate numbers.", "³√8 = 2", res = "2")
            s("Raise to power m", "Square the result.", "2² = 4", res = "4")
            outScalar("radical_result", "Result", "a^(m/n)", 4.0, "4")
        }
        example(
            id = "ex_alg_det_2x2",
            formulaId = "alg_det_2x2",
            title = "Determinant of a 2×2 matrix",
            problem = "Calculate the determinant of the matrix [[3, 2], [1, 4]].",
            finalAnswer = "det = 10 (invertible)",
            interpretation = "Because det ≠ 0, the matrix is invertible and scales 2D areas by a factor of 10."
        ) {
            scalar("mat_a", "a", "Row 1, Col 1", "3")
            scalar("mat_b", "b", "Row 1, Col 2", "2")
            scalar("mat_c", "c", "Row 2, Col 1", "1")
            scalar("mat_d", "d", "Row 2, Col 2", "4")
            s("Write the determinant formula", "Multiply main diagonal and subtract the anti-diagonal.", "det = ad - bc")
            s("Substitute entries", "Multiply (3)(4) and (2)(1).", "det = (3)(4) - (2)(1) = 12 - 2 = 10", res = "10")
            outScalar("det_out", "Determinant", "det", 10.0, "10", note = "Invertible matrix")
        }
        example(
            id = "ex_alg_cramer_2x2",
            formulaId = "alg_cramer_2x2",
            title = "Solve a 2×2 linear system",
            problem = "Solve the system: 2x + y = 5 and x - y = 1 using Cramer's rule.",
            difficulty = INTERMEDIATE,
            finalAnswer = "x = 2, y = 1 (det = -3)",
            interpretation = "Check: 2(2) + 1 = 5 and 2 - 1 = 1 — both equations are satisfied."
        ) {
            scalar("sys_a", "a", "Eq. 1 x-coeff", "2")
            scalar("sys_b", "b", "Eq. 1 y-coeff", "1")
            scalar("sys_e", "e", "Eq. 1 RHS", "5")
            scalar("sys_c", "c", "Eq. 2 x-coeff", "1")
            scalar("sys_d", "d", "Eq. 2 y-coeff", "-1")
            scalar("sys_f", "f", "Eq. 2 RHS", "1")
            assume("Coefficient determinant det ≠ 0 for a unique solution.")
            s("Find main determinant", "Evaluate det = ad - bc.", "det = (2)(-1) - (1)(1) = -3", res = "-3")
            s("Compute Dₓ and x", "Replace the x-column with (5, 1).", "Dₓ = (5)(-1) - (1)(1) = -6  ⇒  x = -6 / -3 = 2", res = "2")
            s("Compute Dᵧ and y", "Replace the y-column with (5, 1).", "Dᵧ = (2)(1) - (5)(1) = -3  ⇒  y = -3 / -3 = 1", res = "1")
            outScalar("sol_x", "Solution x", "x", 2.0, "2")
            outScalar("sol_y", "Solution y", "y", 1.0, "1")
            outScalar("det_out", "Determinant", "det", -3.0, "-3")
        }
        example(
            id = "ex_alg_log_base",
            formulaId = "alg_log_base",
            title = "Evaluate log₂(32) via change of base",
            problem = "Compute log₂(32) using the change-of-base formula.",
            finalAnswer = "log₂(32) = 5",
            interpretation = "The base 2 must be raised to the 5th power to produce 32."
        ) {
            scalar("log_x", "x", "Argument", "32")
            scalar("log_b", "b", "Base", "2")
            assume("x > 0, b > 0, and b ≠ 1.")
            s("Apply change of base", "Convert to natural logarithms.", "log₂(32) = ln(32) / ln(2)")
            s("Notice exact power", "Since 32 = 2⁵, ln(32) = 5 · ln(2).", "5 · ln(2) / ln(2) = 5", res = "5")
            outScalar("log_y", "Logarithm", "log_b(x)", 5.0, "5")
        }
        example(
            id = "ex_log_exp_growth",
            formulaId = "log_exp_growth",
            title = "Continuous bacterial growth",
            problem = "A culture starts with 100 bacteria and grows continuously at rate k = 0.2 per hour. How many bacteria are present after 5 hours?",
            difficulty = INTERMEDIATE,
            finalAnswer = "N(5) ≈ 271.83",
            interpretation = "At k·t = 1, continuous exponential growth multiplies the starting quantity by e (≈ 2.718)."
        ) {
            scalar("n_0", "N₀", "Initial population", "100")
            scalar("rate_k", "k", "Growth rate", "0.2", unit = "hr⁻¹")
            scalar("time_t", "t", "Elapsed time", "5", unit = "hr")
            s("Compute exponent k·t", "Multiply rate constant by elapsed time.", "k · t = 0.2 × 5 = 1", res = "1")
            s("Evaluate e^(k·t)", "Use Euler's constant e ≈ 2.71828.", "e¹ ≈ 2.7182818", res = "2.7182818")
            s("Multiply by initial population", "Scale by N₀ = 100.", "N(5) = 100 × 2.7182818 ≈ 271.83", res = "271.8282")
            outScalar("n_t", "Quantity N(t)", "N(t)", 271.8281828459045, "≈ 271.83", absTol = 1e-4)
        }
        example(
            id = "ex_log_exp_decay",
            formulaId = "log_exp_growth",
            title = "Exponential decay (negative k)",
            problem = "A 200 mg tracer decays continuously with k = -0.1 per hour. How much remains after 4 hours?",
            difficulty = INTERMEDIATE,
            finalAnswer = "N(4) ≈ 134.06",
            interpretation = "Roughly 67% of the original substance remains after 4 hours."
        ) {
            scalar("n_0", "N₀", "Initial mass", "200", unit = "mg")
            scalar("rate_k", "k", "Decay rate", "-0.1", unit = "hr⁻¹")
            scalar("time_t", "t", "Elapsed time", "4", unit = "hr")
            s("Compute exponent", "Multiply negative k by t.", "k · t = -0.1 × 4 = -0.4", res = "-0.4")
            s("Multiply by N₀", "Evaluate 200 × e⁻⁰·⁴.", "200 × 0.670320 ≈ 134.064", res = "134.064", unit = "mg")
            outScalar("n_t", "Quantity N(t)", "N(t)", 134.06400920712787, "≈ 134.06", absTol = 1e-4)
        }
        example(
            id = "ex_log_half_life",
            formulaId = "log_half_life",
            title = "Radioactive mass after 3 half-lives",
            problem = "An 80 g sample has a half-life of 5 hours. How many grams remain after 15 hours?",
            finalAnswer = "N(15) = 10",
            interpretation = "Halving three times gives 80 → 40 → 20 → 10."
        ) {
            scalar("n_0", "N₀", "Initial mass", "80", unit = "g")
            scalar("elapsed_t", "t", "Elapsed time", "15", unit = "s", note = "Same time unit as T")
            scalar("half_life_T", "T", "Half-life", "5", unit = "s")
            assume("t and T must share the same time unit (t ≥ 0, T > 0).")
            s("Count half-lives", "Divide elapsed time by half-life.", "t / T = 15 / 5 = 3", res = "3")
            s("Raise 1/2 to the number of half-lives", "Compute remaining fraction.", "(0.5)³ = 0.125", res = "0.125")
            s("Multiply by initial amount", "Scale by 80 g.", "80 × 0.125 = 10", res = "10", unit = "g")
            outScalar("n_t", "Remaining Quantity", "N(t)", 10.0, "10")
        }
        example(
            id = "ex_seq_arith_nth",
            formulaId = "seq_arith_nth",
            title = "10th term of an arithmetic sequence",
            problem = "Find the 10th term of the arithmetic progression 3, 7, 11, 15, …",
            finalAnswer = "a₁₀ = 39",
            interpretation = "Moving from term 1 to term 10 requires 9 steps of +4."
        ) {
            scalar("term_a1", "a₁", "First term", "3")
            scalar("count_n", "n", "Position", "10")
            scalar("diff_d", "d", "Common difference", "4")
            s("Write nth term formula", "Each step adds the common difference d.", "aₙ = a₁ + (n - 1) · d")
            s("Substitute values", "Compute (10 - 1) × 4 and add 3.", "a₁₀ = 3 + 9 × 4 = 3 + 36 = 39", res = "39")
            outScalar("term_an", "nth Term", "aₙ", 39.0, "39")
        }
        example(
            id = "ex_alg_arith_series_last",
            formulaId = "alg_arith_series",
            modeId = "from_last_term",
            title = "Sum using first and last term",
            problem = "Find the sum of the first 10 terms of an arithmetic series starting at 3 and ending at 39.",
            finalAnswer = "S₁₀ = 210",
            interpretation = "Gauss's pairing trick works for every finite arithmetic progression."
        ) {
            scalar("count_n", "n", "Number of terms", "10")
            scalar("term_a1", "a₁", "First term", "3")
            scalar("term_an", "aₙ", "Last term", "39")
            s("Pair first and last terms", "Sum a₁ + aₙ.", "3 + 39 = 42", res = "42")
            s("Multiply by n / 2", "There are 5 pairs summing to 42.", "S₁₀ = (10 / 2) × 42 = 5 × 42 = 210", res = "210")
            outScalar("sum_sn", "Series Sum", "Sₙ", 210.0, "210")
        }
        example(
            id = "ex_alg_arith_series_diff",
            formulaId = "alg_arith_series",
            modeId = "from_difference",
            title = "Sum using first term and difference",
            problem = "Find the sum of the first 10 terms of 3, 7, 11, … without finding a₁₀ first.",
            difficulty = INTERMEDIATE,
            finalAnswer = "S₁₀ = 210",
            interpretation = "Matches the first-and-last-term mode exactly."
        ) {
            scalar("count_n", "n", "Number of terms", "10")
            scalar("term_a1", "a₁", "First term", "3")
            scalar("diff_d", "d", "Common difference", "4")
            s("Evaluate bracket term", "Compute 2a₁ + (n - 1)d.", "2(3) + 9(4) = 6 + 36 = 42", res = "42")
            s("Multiply by n / 2", "Scale by 10 / 2 = 5.", "S₁₀ = 5 × 42 = 210", res = "210")
            outScalar("sum_sn", "Series Sum", "Sₙ", 210.0, "210")
        }
        example(
            id = "ex_seq_geom_nth",
            formulaId = "seq_geom_nth",
            title = "5th term of a geometric sequence",
            problem = "Find the 5th term of the geometric progression 3, 6, 12, 24, …",
            finalAnswer = "a₅ = 48",
            interpretation = "Each step doubles the previous term: 3 → 6 → 12 → 24 → 48."
        ) {
            scalar("term_a1", "a₁", "First term", "3")
            scalar("ratio_r", "r", "Common ratio", "2")
            scalar("count_n", "n", "Position", "5")
            s("Compute exponent n - 1", "Moving to the 5th term applies 4 doublings.", "n - 1 = 5 - 1 = 4", res = "4")
            s("Multiply by ratio power", "Evaluate 3 × 2⁴.", "a₅ = 3 × 16 = 48", res = "48")
            outScalar("term_an", "nth Term", "aₙ", 48.0, "48")
        }
        example(
            id = "ex_alg_geom_series_std",
            formulaId = "alg_geom_series",
            title = "Sum of 5 geometric terms (r = 2)",
            problem = "Find the sum 3 + 6 + 12 + 24 + 48.",
            finalAnswer = "S₅ = 93",
            interpretation = "Direct addition confirms 3 + 6 + 12 + 24 + 48 = 93."
        ) {
            scalar("term_a1", "a₁", "First term", "3")
            scalar("ratio_r", "r", "Common ratio", "2")
            scalar("count_n", "n", "Number of terms", "5")
            s("Compute rⁿ", "Evaluate 2⁵.", "2⁵ = 32", res = "32")
            s("Substitute into geometric sum formula", "Use Sₙ = a₁(1 - rⁿ)/(1 - r).", "S₅ = 3(1 - 32)/(1 - 2) = 3(-31)/(-1) = 93", res = "93")
            outScalar("sum_sn", "Series Sum", "Sₙ", 93.0, "93")
        }
        example(
            id = "ex_alg_geom_series_unit_r",
            formulaId = "alg_geom_series",
            title = "Special case when r = 1",
            problem = "Find the sum of the first 6 terms of the constant sequence 4, 4, 4, 4, 4, 4.",
            difficulty = INTERMEDIATE,
            finalAnswer = "S₆ = 24",
            interpretation = "Six identical terms of 4 add up to 24."
        ) {
            scalar("term_a1", "a₁", "First term", "4")
            scalar("ratio_r", "r", "Common ratio", "1")
            scalar("count_n", "n", "Number of terms", "6")
            assume("When r = 1, the standard denominator (1 - r) is 0, so Sₙ = n · a₁.")
            s("Detect special case r = 1", "Avoid dividing by 1 - 1 = 0.", "Sₙ = n · a₁")
            s("Multiply", "Compute 6 × 4.", "S₆ = 6 × 4 = 24", res = "24")
            outScalar("sum_sn", "Series Sum", "Sₙ", 24.0, "24", note = "Special case r = 1: Sₙ = n · a₁")
        }
        example(
            id = "ex_seq_geom_infinite",
            formulaId = "seq_geom_infinite",
            title = "Convergent infinite geometric series",
            problem = "Evaluate the infinite sum 10 + 5 + 2.5 + 1.25 + …",
            difficulty = INTERMEDIATE,
            finalAnswer = "S∞ = 20",
            interpretation = "Adding infinitely many shrinking terms approaches 20 as an exact limit."
        ) {
            scalar("term_a1", "a₁", "First term", "10")
            scalar("ratio_r", "r", "Common ratio", "0.5")
            assume("Converges strictly when |r| < 1.")
            s("Check convergence", "Verify |r| < 1.", "|0.5| < 1  ⇒  Series converges")
            s("Apply S∞ = a₁ / (1 - r)", "Divide 10 by 0.5.", "S∞ = 10 / (1 - 0.5) = 10 / 0.5 = 20", res = "20")
            outScalar("sum_inf", "Sum to Infinity", "S∞", 20.0, "20")
        }
        example(
            id = "ex_seq_harmonic_mean",
            formulaId = "seq_harmonic_mean",
            title = "Harmonic mean of 6 and 12",
            problem = "Calculate the harmonic mean of the two positive numbers 6 and 12.",
            finalAnswer = "H = 8",
            interpretation = "For positive unequal numbers, harmonic mean (8) < geometric mean (≈8.49) < arithmetic mean (9)."
        ) {
            scalar("num_a", "a", "First number", "6")
            scalar("num_b", "b", "Second number", "12")
            assume("a ≠ 0, b ≠ 0, and a + b ≠ 0.")
            s("Write formula", "Use the reciprocal mean definition.", "H = 2ab / (a + b)")
            s("Compute", "Substitute a = 6 and b = 12.", "H = 2(6)(12) / (6 + 12) = 144 / 18 = 8", res = "8")
            outScalar("harmonic_h", "Harmonic Mean", "H", 8.0, "8")
        }
        example(
            id = "ex_seq_sum_natural",
            formulaId = "seq_sum_natural",
            title = "Sum of the first 100 positive integers",
            problem = "Find 1 + 2 + 3 + … + 100.",
            finalAnswer = "S₁₀₀ = 5050",
            interpretation = "Closed-form exact integer arithmetic works even for very large n."
        ) {
            scalar("count_n", "n", "Upper limit", "100")
            s("Apply triangular number formula", "Use n(n + 1) / 2.", "S₁₀₀ = 100 × 101 / 2")
            s("Multiply and halve", "Compute 10,100 / 2.", "10100 / 2 = 5050", res = "5050")
            outInt("sum_out", "Sum Σk", "Sₙ", 5050)
        }
        example(
            id = "ex_seq_sum_squares",
            formulaId = "seq_sum_squares",
            title = "Sum of the first 5 squares",
            problem = "Calculate 1² + 2² + 3² + 4² + 5².",
            finalAnswer = "Σk² = 55",
            interpretation = "Direct check: 1 + 4 + 9 + 16 + 25 = 55."
        ) {
            scalar("count_n", "n", "Upper limit", "5")
            s("Write formula", "Use n(n + 1)(2n + 1) / 6.", "S₅ = 5 × 6 × 11 / 6")
            s("Cancel factor 6", "Simplify 6 / 6 = 1.", "5 × 11 = 55", res = "55")
            outInt("sum_out", "Sum Σk²", "Sₙ", 55)
        }
        example(
            id = "ex_seq_sum_cubes",
            formulaId = "seq_sum_cubes",
            title = "Sum of the first 4 cubes",
            problem = "Calculate 1³ + 2³ + 3³ + 4³.",
            finalAnswer = "Σk³ = 100",
            interpretation = "Direct check: 1 + 8 + 27 + 64 = 100."
        ) {
            scalar("count_n", "n", "Upper limit", "4")
            s("Compute Σk first", "By Nicomachus's theorem, Σk³ = (Σk)².", "4 × 5 / 2 = 10", res = "10")
            s("Square the triangular number", "Raise 10 to the 2nd power.", "10² = 100", res = "100")
            outInt("sum_out", "Sum Σk³", "Sₙ", 100)
        }
        example(
            id = "ex_concept_arith_ratio",
            formulaId = "arith_ratio_proportion",
            modeId = null,
            title = "Solve a proportion by cross-multiplying",
            problem = "If 3 / 4 = x / 20, find the unknown value x.",
            conceptual = true,
            finalAnswer = "x = 15",
            interpretation = "Reference identity demonstration — 3/4 and 15/20 represent the same ratio."
        ) {
            given("a", "a", "Left numerator", "3")
            given("b", "b", "Left denominator", "4")
            given("d", "d", "Right denominator", "20")
            s("Cross-multiply", "Set the diagonal products equal.", "3 × 20 = 4 × x", res = "60 = 4x")
            s("Isolate x", "Divide both sides by 4.", "x = 60 / 4 = 15", res = "15")
            outConcept("x", "Unknown x", "x", "15")
        }
        example(
            id = "ex_concept_arith_exp_prod",
            formulaId = "arith_exponent_product",
            modeId = null,
            title = "Combine powers with the same base",
            problem = "Simplify 2³ × 2⁴ and 5⁶ / 5².",
            conceptual = true,
            finalAnswer = "2⁷ = 128,  5⁴ = 625",
            interpretation = "Exponent laws apply only when the bases are identical."
        ) {
            given("base", "a", "Shared base", "2 (and 5)")
            s("Product rule", "Add exponents when multiplying equal bases.", "2³ × 2⁴ = 2^(3+4) = 2⁷ = 128")
            s("Quotient rule", "Subtract exponents when dividing equal bases.", "5⁶ / 5² = 5^(6-2) = 5⁴ = 625")
            outConcept("result", "Simplified values", "Result", "128 and 625")
        }
        example(
            id = "ex_concept_alg_diff_sq",
            formulaId = "alg_diff_squares",
            modeId = null,
            title = "Mental math using difference of squares",
            problem = "Factor x² - 49 and compute 21 × 19 quickly.",
            conceptual = true,
            finalAnswer = "399",
            interpretation = "Factoring turns tricky products into simple squares."
        ) {
            given("a", "a", "First term", "20")
            given("b", "b", "Second term", "1")
            s("Algebraic factoring", "Recognize 49 = 7².", "x² - 49 = (x - 7)(x + 7)")
            s("Numeric shortcut", "Rewrite 21 × 19 as (20 + 1)(20 - 1).", "20² - 1² = 400 - 1 = 399", res = "399")
            outConcept("result", "Result", "a² - b²", "(x - 7)(x + 7); 399")
        }
        example(
            id = "ex_concept_alg_binom_sq",
            formulaId = "alg_binomial_sq",
            modeId = null,
            title = "Expand (x + 5)²",
            problem = "Expand the squared binomial (x + 5)² without multiplying term-by-term.",
            conceptual = true,
            finalAnswer = "x² + 10x + 25",
            interpretation = "Remember the middle term 2ab — (a + b)² is not a² + b²."
        ) {
            given("a", "a", "First term", "x")
            given("b", "b", "Second term", "5")
            s("Apply (a + b)² = a² + 2ab + b²", "Square each term and include the cross term 2ab.", "x² + 2(x)(5) + 5²")
            s("Simplify", "Multiply 2 × 5 and square 5.", "x² + 10x + 25")
            outConcept("result", "Expanded form", "(x+5)²", "x² + 10x + 25")
        }
        example(
            id = "ex_concept_alg_binom_cube",
            formulaId = "alg_binomial_cube",
            modeId = null,
            title = "Expand (x + 2)³",
            problem = "Expand the binomial cube (x + 2)³.",
            difficulty = INTERMEDIATE,
            conceptual = true,
            finalAnswer = "x³ + 6x² + 12x + 8",
            interpretation = "The coefficients come from row 3 of Pascal's triangle."
        ) {
            given("a", "a", "First term", "x")
            given("b", "b", "Second term", "2")
            s("Substitute into cubic pattern", "Use coefficients 1, 3, 3, 1.", "x³ + 3x²(2) + 3x(2²) + 2³")
            s("Simplify terms", "Evaluate each coefficient.", "x³ + 6x² + 12x + 8")
            outConcept("result", "Expanded form", "(x+2)³", "x³ + 6x² + 12x + 8")
        }
        example(
            id = "ex_concept_log_def",
            formulaId = "log_definition",
            modeId = null,
            title = "Convert between log and exponential form",
            problem = "Rewrite log₁₀(1000) = 3 as an equivalent exponential equation.",
            conceptual = true,
            finalAnswer = "10³ = 1000",
            interpretation = "A logarithm asks: what exponent turns the base into x?"
        ) {
            given("b", "b", "Base", "10")
            given("x", "x", "Value", "1000")
            given("y", "y", "Exponent", "3")
            s("Match log_b(x) = y ⇔ bʸ = x", "Keep the same base b = 10.", "10³ = 1000")
            outConcept("result", "Equivalent form", "bʸ = x", "10³ = 1000")
        }
        example(
            id = "ex_concept_log_product",
            formulaId = "log_product_rule",
            modeId = null,
            title = "Split a product inside a logarithm",
            problem = "Expand log₁₀(2 × 50) using the logarithm product rule.",
            conceptual = true,
            finalAnswer = "log₁₀(2) + log₁₀(50) = 2",
            interpretation = "Products inside logarithms become sums outside."
        ) {
            given("x", "x", "Factor 1", "2")
            given("y", "y", "Factor 2", "50")
            s("Apply product rule", "Log of a product equals the sum of logs.", "log₁₀(2 × 50) = log₁₀(2) + log₁₀(50)")
            s("Check total", "2 × 50 = 100, and log₁₀(100) = 2.", "log₁₀(2) + log₁₀(50) = 2")
            outConcept("result", "Expanded sum", "log_b(xy)", "log₁₀(2) + log₁₀(50) = 2")
        }
        example(
            id = "ex_concept_log_power",
            formulaId = "log_power_rule",
            modeId = null,
            title = "Bring an exponent in front of log",
            problem = "Evaluate log₁₀(100³) using the power rule.",
            conceptual = true,
            finalAnswer = "log₁₀(100³) = 6",
            interpretation = "Useful for solving equations where the unknown sits in the exponent."
        ) {
            given("x", "x", "Base value", "100")
            given("k", "k", "Exponent", "3")
            s("Move exponent out", "Apply log_b(xᵏ) = k · log_b(x).", "3 · log₁₀(100)")
            s("Evaluate log₁₀(100)", "10² = 100, so log₁₀(100) = 2.", "3 × 2 = 6")
            outConcept("result", "Value", "k·log_b(x)", "6")
        }
    }
}
