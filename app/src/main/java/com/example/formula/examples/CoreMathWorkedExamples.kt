package com.example.formula.examples

import com.example.formula.SolverValue

/**
 * Offline worked examples covering all 25 executable Core Math formulas
 * (Arithmetic 7, Algebra 6, Logarithms 3, Sequences & Series 9),
 * plus 8 conceptual-only illustrations for suitable Tier 4 identities.
 */
internal object CoreMathWorkedExamples {

    val examples: List<FormulaWorkedExample> = listOf(
        // ==================== ARITHMETIC (7 executable) ====================
        FormulaWorkedExample(
            id = "ex_arith_percentage_percent",
            formulaId = "arith_percentage",
            modeId = "solve_percent",
            title = "Find what percent 45 is of 180",
            problemStatement = "A student scored 45 points out of a possible 180 points on a midterm exam. What percentage score did the student earn?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("part", "Part", "Score earned", "45", "points"),
                givenVar("whole", "Whole", "Total possible points", "180", "points")
            ),
            scalarInputs = mapOf("part" to "45", "whole" to "180"),
            assumptions = listOf("Whole ≠ 0."),
            steps = listOf(
                step(1, "Identify the formula", "Express the part as a fraction of the whole and multiply by 100.", "P = (Part / Whole) × 100"),
                step(2, "Substitute known values", "Replace Part with 45 and Whole with 180.", "P = (45 / 180) × 100", substitution = "45 / 180 = 0.25", intermediateResult = "0.25"),
                step(3, "Convert decimal to percent", "Multiply the ratio by 100 to obtain the percentage.", "0.25 × 100 = 25", intermediateResult = "25", unit = "%")
            ),
            expectedOutputs = listOf(
                expectScalar("percent_p", "Percentage", "P", 25.0, "25%", unit = "%")
            ),
            finalAnswerSummary = "P = 25%",
            interpretation = "The student earned 25% of the available points."
        ),
        FormulaWorkedExample(
            id = "ex_arith_percentage_part",
            formulaId = "arith_percentage",
            modeId = "solve_part",
            title = "Find 15% of 240",
            problemStatement = "A restaurant bill totals $240 and you want to leave a 15% tip. How much is the tip?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("percent_p", "P", "Tip percentage", "15", "%"),
                givenVar("whole", "Whole", "Bill total", "240")
            ),
            scalarInputs = mapOf("percent_p" to "15", "whole" to "240"),
            steps = listOf(
                step(1, "Rearrange for Part", "Convert percentage P to a decimal by dividing by 100.", "Part = (P / 100) × Whole"),
                step(2, "Substitute values", "Enter P = 15 and Whole = 240.", "Part = (15 / 100) × 240", substitution = "0.15 × 240", intermediateResult = "0.15"),
                step(3, "Multiply", "Compute the product.", "0.15 × 240 = 36", intermediateResult = "36")
            ),
            expectedOutputs = listOf(
                expectScalar("part", "Part", "Part", 36.0, "36")
            ),
            finalAnswerSummary = "Part = 36",
            interpretation = "A 15% tip on a $240 bill is $36."
        ),
        FormulaWorkedExample(
            id = "ex_arith_percentage_whole",
            formulaId = "arith_percentage",
            modeId = "solve_whole",
            title = "Find the whole when 30% is 75",
            problemStatement = "Seventy-five participants completed a survey, representing 30% of the invited group. How many people were invited in total?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("part", "Part", "Completed surveys", "75"),
                givenVar("percent_p", "P", "Completion rate", "30", "%")
            ),
            scalarInputs = mapOf("part" to "75", "percent_p" to "30"),
            assumptions = listOf("Percentage P ≠ 0."),
            steps = listOf(
                step(1, "Rearrange for Whole", "Divide the part by the percentage in decimal form.", "Whole = Part / (P / 100)"),
                step(2, "Convert percent to decimal", "Divide 30 by 100.", "30 / 100 = 0.30", intermediateResult = "0.30"),
                step(3, "Divide", "Compute 75 divided by 0.30.", "75 / 0.30 = 250", intermediateResult = "250")
            ),
            expectedOutputs = listOf(
                expectScalar("whole", "Whole", "Whole", 250.0, "250")
            ),
            finalAnswerSummary = "Whole = 250",
            interpretation = "A total of 250 people were invited to take the survey."
        ),
        FormulaWorkedExample(
            id = "ex_arith_percent_change_inc",
            formulaId = "arith_percent_change",
            modeId = "default",
            title = "Price increase from 80 to 100",
            problemStatement = "A textbook's price rises from $80 to $100. Calculate the percentage change.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("new_val", "New", "New price", "100"),
                givenVar("old_val", "Old", "Original price", "80")
            ),
            scalarInputs = mapOf("new_val" to "100", "old_val" to "80"),
            assumptions = listOf("Old value ≠ 0; denominator uses |Old|."),
            steps = listOf(
                step(1, "Write the formula", "Compare the difference against the magnitude of the original value.", "% Change = ((New - Old) / |Old|) × 100"),
                step(2, "Find the change", "Subtract Old from New.", "100 - 80 = 20", intermediateResult = "20"),
                step(3, "Divide and scale", "Divide by |80| and multiply by 100.", "(20 / 80) × 100 = 25", intermediateResult = "25", unit = "%")
            ),
            expectedOutputs = listOf(
                expectScalar("percent_change", "Percentage Change", "% Change", 25.0, "25%", unit = "%", note = "Increase")
            ),
            finalAnswerSummary = "+25% (increase)",
            interpretation = "A positive result indicates a 25% price increase relative to the original $80 price."
        ),
        FormulaWorkedExample(
            id = "ex_arith_percent_change_dec",
            formulaId = "arith_percent_change",
            modeId = "default",
            title = "Value decrease from 200 to 150",
            problemStatement = "Monthly energy usage drops from 200 kWh to 150 kWh. What is the percentage change?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("new_val", "New", "New usage", "150", "kWh"),
                givenVar("old_val", "Old", "Previous usage", "200", "kWh")
            ),
            scalarInputs = mapOf("new_val" to "150", "old_val" to "200"),
            steps = listOf(
                step(1, "Compute signed difference", "Subtract the old value from the new value.", "150 - 200 = -50", intermediateResult = "-50", unit = "kWh"),
                step(2, "Divide by |Old|", "Normalize the change against |200|.", "-50 / 200 = -0.25", intermediateResult = "-0.25"),
                step(3, "Convert to percent", "Multiply by 100.", "-0.25 × 100 = -25", intermediateResult = "-25", unit = "%")
            ),
            expectedOutputs = listOf(
                expectScalar("percent_change", "Percentage Change", "% Change", -25.0, "-25%", unit = "%", note = "Decrease")
            ),
            finalAnswerSummary = "-25% (decrease)",
            interpretation = "Energy usage decreased by 25% compared with the previous month."
        ),
        FormulaWorkedExample(
            id = "ex_arith_percent_error",
            formulaId = "arith_percent_error",
            modeId = "default",
            title = "Lab measurement error",
            problemStatement = "A student measures the boiling point of water as 98 °C when the accepted value is 100 °C. What is the percentage error?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("approx_val", "Approx", "Measured value", "98", "°C"),
                givenVar("exact_val", "Exact", "Accepted value", "100", "°C")
            ),
            scalarInputs = mapOf("approx_val" to "98", "exact_val" to "100"),
            assumptions = listOf("Accepted value ≠ 0."),
            steps = listOf(
                step(1, "Find absolute error", "Compute |Measured - Accepted|.", "|98 - 100| = 2", intermediateResult = "2", unit = "°C"),
                step(2, "Divide by |Exact|", "Express error relative to the accepted value.", "2 / |100| = 0.02", intermediateResult = "0.02"),
                step(3, "Multiply by 100", "Convert to a percentage.", "0.02 × 100 = 2", intermediateResult = "2", unit = "%")
            ),
            expectedOutputs = listOf(
                expectScalar("percent_error", "Percentage Error", "% Error", 2.0, "2%", unit = "%")
            ),
            finalAnswerSummary = "2% error",
            interpretation = "Percentage error is always non-negative because it uses absolute values."
        ),
        FormulaWorkedExample(
            id = "ex_arith_unit_rate",
            formulaId = "arith_unit_rate",
            modeId = "default",
            title = "Fuel efficiency in miles per gallon",
            problemStatement = "A car travels 360 miles using 12 gallons of fuel. Find the unit rate in miles per gallon.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("quantity_q", "Q", "Distance traveled", "360", "mi"),
                givenVar("base_t", "t", "Fuel consumed", "12", "gal")
            ),
            scalarInputs = mapOf("quantity_q" to "360", "base_t" to "12"),
            assumptions = listOf("Base units t ≠ 0."),
            steps = listOf(
                step(1, "Write the unit rate formula", "Divide total quantity by total base units.", "r = Q / t"),
                step(2, "Substitute and divide", "Divide 360 by 12.", "r = 360 / 12 = 30", intermediateResult = "30", unit = "mi/gal")
            ),
            expectedOutputs = listOf(
                expectScalar("rate_r", "Unit Rate", "r", 30.0, "30")
            ),
            finalAnswerSummary = "r = 30 miles per gallon",
            interpretation = "On average, the car covers 30 miles for every single gallon of fuel."
        ),
        FormulaWorkedExample(
            id = "ex_arith_average_speed",
            formulaId = "arith_average_speed",
            modeId = "default",
            title = "Equal-distance round trip",
            problemStatement = "A driver travels to a town at 60 km/h and returns along the same route at 40 km/h. Find the average speed for the entire round trip.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("v1", "v₁", "Outbound speed", "60", "km/h"),
                givenVar("v2", "v₂", "Return speed", "40", "km/h")
            ),
            scalarInputs = mapOf("v1" to "60", "v2" to "40"),
            inputUnits = mapOf("v1" to "kph", "v2" to "kph"),
            outputUnits = mapOf("v_avg" to "kph"),
            assumptions = listOf("Equal distance traveled at each speed; v₁ > 0 and v₂ > 0."),
            steps = listOf(
                step(1, "Use harmonic mean for equal distances", "More time is spent at the slower speed, so average speed is not (60 + 40)/2.", "v_avg = 2·v₁·v₂ / (v₁ + v₂)"),
                step(2, "Compute numerator and denominator", "Evaluate 2 × 60 × 40 and 60 + 40.", "Numerator = 4800, Denominator = 100", intermediateResult = "4800 / 100"),
                step(3, "Divide", "Simplify the fraction.", "4800 / 100 = 48", intermediateResult = "48", unit = "km/h")
            ),
            expectedOutputs = listOf(
                expectScalar("v_avg", "Average Speed", "v_avg", 48.0, "48 km/h", unit = "km/h", absTol = 1e-6)
            ),
            finalAnswerSummary = "v_avg = 48 km/h",
            interpretation = "The average speed (48 km/h) is lower than the simple mean (50 km/h) because the slower leg takes longer."
        ),
        FormulaWorkedExample(
            id = "ex_arith_weighted_avg",
            formulaId = "arith_weighted_avg",
            modeId = "default",
            title = "Weighted course grade",
            problemStatement = "A student earns 80 on homework (weight 2), 90 on the midterm (weight 3), and 70 on the final exam (weight 5). Calculate the weighted average.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("values_x", "xᵢ", "Scores", "80, 90, 70"),
                givenVar("weights_w", "wᵢ", "Weights", "2, 3, 5")
            ),
            pairedInputs = mapOf(
                "weighted_pairs" to listOf("80" to "2", "90" to "3", "70" to "5")
            ),
            assumptions = listOf("Weights are non-negative and Σwᵢ > 0."),
            steps = listOf(
                step(1, "Multiply each value by its weight", "Compute wᵢ · xᵢ for each category.", "80(2) = 160,  90(3) = 270,  70(5) = 350"),
                step(2, "Sum weighted values and weights", "Add both columns separately.", "Σ(wᵢ·xᵢ) = 160 + 270 + 350 = 780;  Σwᵢ = 2 + 3 + 5 = 10", intermediateResult = "780 / 10"),
                step(3, "Divide", "Compute the weighted mean.", "x̄_w = 780 / 10 = 78", intermediateResult = "78")
            ),
            expectedOutputs = listOf(
                expectScalar("weighted_mean", "Weighted Average", "x̄_w", 78.0, "78")
            ),
            finalAnswerSummary = "x̄_w = 78",
            interpretation = "The final exam carries half of the total weight, pulling the overall score below the simple average of 80."
        ),
        FormulaWorkedExample(
            id = "ex_arith_lcm_gcd",
            formulaId = "arith_lcm_gcd",
            modeId = "default",
            title = "GCD and LCM of 12 and 18",
            problemStatement = "Find the greatest common divisor (GCD), least common multiple (LCM), and product of 12 and 18.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("int_a", "a", "First integer", "12"),
                givenVar("int_b", "b", "Second integer", "18")
            ),
            scalarInputs = mapOf("int_a" to "12", "int_b" to "18"),
            assumptions = listOf("Both a and b are positive integers."),
            steps = listOf(
                step(1, "Factor into primes", "Write the prime factorization of each integer.", "12 = 2² × 3,   18 = 2 × 3²"),
                step(2, "Find GCD", "Take the lowest power of each shared prime.", "GCD(12, 18) = 2¹ × 3¹ = 6", intermediateResult = "6"),
                step(3, "Use GCD × LCM = a · b", "Compute the product and divide by GCD.", "a · b = 216;   LCM = 216 / 6 = 36", intermediateResult = "36")
            ),
            expectedOutputs = listOf(
                expectInt("gcd_out", "GCD (HCF)", "GCD", 6),
                expectInt("lcm_out", "LCM", "LCM", 36),
                expectInt("product_out", "Product a · b", "a·b", 216)
            ),
            finalAnswerSummary = "GCD = 6, LCM = 36, a·b = 216",
            interpretation = "Verification holds: GCD × LCM = 6 × 36 = 216 = 12 × 18."
        ),

        // ==================== ALGEBRA (6 executable) ====================
        FormulaWorkedExample(
            id = "ex_alg_quadratic_real",
            formulaId = "alg_quadratic",
            modeId = "default",
            title = "Two distinct real roots",
            problemStatement = "Solve the quadratic equation x² - 5x + 6 = 0.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("coeff_a", "a", "Quadratic coefficient", "1"),
                givenVar("coeff_b", "b", "Linear coefficient", "-5"),
                givenVar("coeff_c", "c", "Constant term", "6")
            ),
            scalarInputs = mapOf("coeff_a" to "1", "coeff_b" to "-5", "coeff_c" to "6"),
            assumptions = listOf("a ≠ 0 for a true quadratic equation."),
            steps = listOf(
                step(1, "Compute the discriminant", "Evaluate Δ = b² - 4ac.", "Δ = (-5)² - 4(1)(6) = 25 - 24 = 1", intermediateResult = "1"),
                step(2, "Classify the roots", "Since Δ > 0, there are two distinct real roots.", "√Δ = √1 = 1", intermediateResult = "1"),
                step(3, "Apply the quadratic formula", "Compute both branches of (-b ± √Δ) / (2a).", "x = (5 ± 1) / 2  ⇒  x₁ = 3, x₂ = 2", intermediateResult = "2, 3")
            ),
            expectedOutputs = listOf(
                ExpectedExampleOutput(
                    variableId = "roots_x",
                    label = "Roots",
                    symbol = "x",
                    displayValue = "x = 2, 3",
                    expectedValue = SolverValue.RootSet("Two distinct real roots", listOf(SolverValue.Scalar(2.0), SolverValue.Scalar(3.0)))
                ),
                expectScalar("discriminant", "Discriminant", "Δ", 1.0, "1")
            ),
            finalAnswerSummary = "x = 2 or x = 3 (Δ = 1)",
            interpretation = "The parabola crosses the x-axis at two distinct points: (2, 0) and (3, 0)."
        ),
        FormulaWorkedExample(
            id = "ex_alg_quadratic_repeated",
            formulaId = "alg_quadratic",
            modeId = "default",
            title = "One repeated real root",
            problemStatement = "Solve x² - 6x + 9 = 0.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("coeff_a", "a", "Quadratic coefficient", "1"),
                givenVar("coeff_b", "b", "Linear coefficient", "-6"),
                givenVar("coeff_c", "c", "Constant term", "9")
            ),
            scalarInputs = mapOf("coeff_a" to "1", "coeff_b" to "-6", "coeff_c" to "9"),
            steps = listOf(
                step(1, "Evaluate discriminant", "Substitute a = 1, b = -6, c = 9.", "Δ = (-6)² - 4(1)(9) = 36 - 36 = 0", intermediateResult = "0"),
                step(2, "Solve for the vertex root", "When Δ = 0, both roots coincide at -b / (2a).", "x = 6 / 2 = 3", intermediateResult = "3")
            ),
            expectedOutputs = listOf(
                ExpectedExampleOutput(
                    variableId = "roots_x",
                    label = "Repeated Root",
                    symbol = "x",
                    displayValue = "x = 3 (double root)",
                    expectedValue = SolverValue.RootSet("One repeated real root", listOf(SolverValue.Scalar(3.0)))
                ),
                expectScalar("discriminant", "Discriminant", "Δ", 0.0, "0")
            ),
            finalAnswerSummary = "x = 3 (repeated, Δ = 0)",
            interpretation = "A zero discriminant means the parabola touches the x-axis tangentially at a single point."
        ),
        FormulaWorkedExample(
            id = "ex_alg_quadratic_complex",
            formulaId = "alg_quadratic",
            modeId = "default",
            title = "Complex conjugate roots",
            problemStatement = "Solve x² + 2x + 5 = 0 over the complex numbers.",
            difficulty = ExampleDifficulty.ADVANCED,
            givenVariables = listOf(
                givenVar("coeff_a", "a", "Quadratic coefficient", "1"),
                givenVar("coeff_b", "b", "Linear coefficient", "2"),
                givenVar("coeff_c", "c", "Constant term", "5")
            ),
            scalarInputs = mapOf("coeff_a" to "1", "coeff_b" to "2", "coeff_c" to "5"),
            steps = listOf(
                step(1, "Compute discriminant", "Evaluate Δ = b² - 4ac.", "Δ = 2² - 4(1)(5) = 4 - 20 = -16", intermediateResult = "-16"),
                step(2, "Take square root of negative Δ", "Since Δ < 0, √Δ is purely imaginary.", "√(-16) = 4i", intermediateResult = "4i"),
                step(3, "Divide real and imaginary parts by 2a", "Simplify (-2 ± 4i) / 2.", "x = -1 ± 2i", intermediateResult = "-1 + 2i, -1 - 2i")
            ),
            expectedOutputs = listOf(
                ExpectedExampleOutput(
                    variableId = "roots_x",
                    label = "Complex Roots",
                    symbol = "x",
                    displayValue = "x = -1 ± 2i",
                    expectedValue = SolverValue.RootSet(
                        "Two complex conjugate roots",
                        listOf(SolverValue.Complex(-1.0, 2.0), SolverValue.Complex(-1.0, -2.0))
                    )
                ),
                expectScalar("discriminant", "Discriminant", "Δ", -16.0, "-16")
            ),
            finalAnswerSummary = "x = -1 + 2i, -1 - 2i (Δ = -16)",
            interpretation = "The parabola never crosses the real x-axis; its roots appear as a complex conjugate pair."
        ),
        FormulaWorkedExample(
            id = "ex_alg_discriminant",
            formulaId = "alg_discriminant",
            modeId = "default",
            title = "Classify roots without solving",
            problemStatement = "Determine the discriminant and nature of the roots for 2x² - 4x + 2 = 0.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("coeff_a", "a", "Quadratic coefficient", "2"),
                givenVar("coeff_b", "b", "Linear coefficient", "-4"),
                givenVar("coeff_c", "c", "Constant term", "2")
            ),
            scalarInputs = mapOf("coeff_a" to "2", "coeff_b" to "-4", "coeff_c" to "2"),
            assumptions = listOf("a ≠ 0."),
            steps = listOf(
                step(1, "Apply Δ = b² - 4ac", "Substitute a = 2, b = -4, c = 2.", "Δ = (-4)² - 4(2)(2) = 16 - 16 = 0", intermediateResult = "0"),
                step(2, "Interpret sign of Δ", "Δ > 0 gives 2 real roots; Δ = 0 gives 1 repeated real root; Δ < 0 gives complex conjugates.", "Δ = 0 ⇒ One repeated real root")
            ),
            expectedOutputs = listOf(
                expectScalar("delta", "Discriminant", "Δ", 0.0, "0"),
                ExpectedExampleOutput("root_nature", "Nature of Roots", "Type", "One repeated real root", SolverValue.TextLabel("One repeated real root"))
            ),
            finalAnswerSummary = "Δ = 0 (one repeated real root)",
            interpretation = "Factoring confirms this: 2(x - 1)² = 0 has the repeated root x = 1."
        ),
        FormulaWorkedExample(
            id = "ex_alg_vieta",
            formulaId = "alg_vieta",
            modeId = "default",
            title = "Sum and product of quadratic roots",
            problemStatement = "Without solving for the roots, find the sum and product of the roots of 2x² - 10x + 12 = 0.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("coeff_a", "a", "Quadratic coefficient", "2"),
                givenVar("coeff_b", "b", "Linear coefficient", "-10"),
                givenVar("coeff_c", "c", "Constant term", "12")
            ),
            scalarInputs = mapOf("coeff_a" to "2", "coeff_b" to "-10", "coeff_c" to "12"),
            assumptions = listOf("a ≠ 0."),
            steps = listOf(
                step(1, "Sum of roots", "Use r₁ + r₂ = -b / a.", "r₁ + r₂ = -(-10) / 2 = 5", intermediateResult = "5"),
                step(2, "Product of roots", "Use r₁ · r₂ = c / a.", "r₁ · r₂ = 12 / 2 = 6", intermediateResult = "6")
            ),
            expectedOutputs = listOf(
                expectScalar("root_sum", "Sum of Roots", "r₁ + r₂", 5.0, "5"),
                expectScalar("root_product", "Product of Roots", "r₁ · r₂", 6.0, "6")
            ),
            finalAnswerSummary = "r₁ + r₂ = 5,  r₁ · r₂ = 6",
            interpretation = "The roots are 2 and 3, matching 2 + 3 = 5 and 2 × 3 = 6."
        ),
        FormulaWorkedExample(
            id = "ex_alg_radical_rule",
            formulaId = "alg_radical_rule",
            modeId = "default",
            title = "Evaluate rational power 8^(2/3)",
            problemStatement = "Simplify 8^(2/3) by converting it into a radical expression.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("base_a", "a", "Base", "8"),
                givenVar("exp_m", "m", "Exponent numerator", "2"),
                givenVar("root_n", "n", "Root index", "3")
            ),
            scalarInputs = mapOf("base_a" to "8", "exp_m" to "2", "root_n" to "3"),
            assumptions = listOf("n is a positive integer; even roots require a ≥ 0."),
            steps = listOf(
                step(1, "Rewrite as radical", "a^(m/n) = (ⁿ√a)^m.", "8^(2/3) = (³√8)²"),
                step(2, "Take the cube root first", "Evaluate ³√8 for smaller intermediate numbers.", "³√8 = 2", intermediateResult = "2"),
                step(3, "Raise to power m", "Square the result.", "2² = 4", intermediateResult = "4")
            ),
            expectedOutputs = listOf(
                expectScalar("radical_result", "Result", "a^(m/n)", 4.0, "4")
            ),
            finalAnswerSummary = "8^(2/3) = 4",
            interpretation = "Taking the root before raising to the power keeps numbers small and avoids unnecessary overflow."
        ),
        FormulaWorkedExample(
            id = "ex_alg_det_2x2",
            formulaId = "alg_det_2x2",
            modeId = "default",
            title = "Determinant of a 2×2 matrix",
            problemStatement = "Calculate the determinant of the matrix [[3, 2], [1, 4]].",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("mat_a", "a", "Row 1, Col 1", "3"),
                givenVar("mat_b", "b", "Row 1, Col 2", "2"),
                givenVar("mat_c", "c", "Row 2, Col 1", "1"),
                givenVar("mat_d", "d", "Row 2, Col 2", "4")
            ),
            scalarInputs = mapOf("mat_a" to "3", "mat_b" to "2", "mat_c" to "1", "mat_d" to "4"),
            steps = listOf(
                step(1, "Write the determinant formula", "Multiply main diagonal and subtract the anti-diagonal.", "det = ad - bc"),
                step(2, "Substitute entries", "Multiply (3)(4) and (2)(1).", "det = (3)(4) - (2)(1) = 12 - 2 = 10", intermediateResult = "10")
            ),
            expectedOutputs = listOf(
                expectScalar("det_out", "Determinant", "det", 10.0, "10", note = "Invertible matrix")
            ),
            finalAnswerSummary = "det = 10 (invertible)",
            interpretation = "Because det ≠ 0, the matrix is invertible and scales 2D areas by a factor of 10."
        ),
        FormulaWorkedExample(
            id = "ex_alg_cramer_2x2",
            formulaId = "alg_cramer_2x2",
            modeId = "default",
            title = "Solve a 2×2 linear system",
            problemStatement = "Solve the system: 2x + y = 5 and x - y = 1 using Cramer's rule.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("sys_a", "a", "Eq. 1 x-coeff", "2"),
                givenVar("sys_b", "b", "Eq. 1 y-coeff", "1"),
                givenVar("sys_e", "e", "Eq. 1 RHS", "5"),
                givenVar("sys_c", "c", "Eq. 2 x-coeff", "1"),
                givenVar("sys_d", "d", "Eq. 2 y-coeff", "-1"),
                givenVar("sys_f", "f", "Eq. 2 RHS", "1")
            ),
            scalarInputs = mapOf("sys_a" to "2", "sys_b" to "1", "sys_e" to "5", "sys_c" to "1", "sys_d" to "-1", "sys_f" to "1"),
            assumptions = listOf("Coefficient determinant det ≠ 0 for a unique solution."),
            steps = listOf(
                step(1, "Find main determinant", "Evaluate det = ad - bc.", "det = (2)(-1) - (1)(1) = -3", intermediateResult = "-3"),
                step(2, "Compute Dₓ and x", "Replace the x-column with (5, 1).", "Dₓ = (5)(-1) - (1)(1) = -6  ⇒  x = -6 / -3 = 2", intermediateResult = "2"),
                step(3, "Compute Dᵧ and y", "Replace the y-column with (5, 1).", "Dᵧ = (2)(1) - (5)(1) = -3  ⇒  y = -3 / -3 = 1", intermediateResult = "1")
            ),
            expectedOutputs = listOf(
                expectScalar("sol_x", "Solution x", "x", 2.0, "2"),
                expectScalar("sol_y", "Solution y", "y", 1.0, "1"),
                expectScalar("det_out", "Determinant", "det", -3.0, "-3")
            ),
            finalAnswerSummary = "x = 2, y = 1 (det = -3)",
            interpretation = "Check: 2(2) + 1 = 5 and 2 - 1 = 1 — both equations are satisfied."
        ),

        // ==================== LOGARITHMS (3 executable) ====================
        FormulaWorkedExample(
            id = "ex_alg_log_base",
            formulaId = "alg_log_base",
            modeId = "default",
            title = "Evaluate log₂(32) via change of base",
            problemStatement = "Compute log₂(32) using the change-of-base formula.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("log_x", "x", "Argument", "32"),
                givenVar("log_b", "b", "Base", "2")
            ),
            scalarInputs = mapOf("log_x" to "32", "log_b" to "2"),
            assumptions = listOf("x > 0, b > 0, and b ≠ 1."),
            steps = listOf(
                step(1, "Apply change of base", "Convert to natural logarithms.", "log₂(32) = ln(32) / ln(2)"),
                step(2, "Notice exact power", "Since 32 = 2⁵, ln(32) = 5 · ln(2).", "5 · ln(2) / ln(2) = 5", intermediateResult = "5")
            ),
            expectedOutputs = listOf(
                expectScalar("log_y", "Logarithm", "log_b(x)", 5.0, "5")
            ),
            finalAnswerSummary = "log₂(32) = 5",
            interpretation = "The base 2 must be raised to the 5th power to produce 32."
        ),
        FormulaWorkedExample(
            id = "ex_log_exp_growth",
            formulaId = "log_exp_growth",
            modeId = "default",
            title = "Continuous bacterial growth",
            problemStatement = "A culture starts with 100 bacteria and grows continuously at rate k = 0.2 per hour. How many bacteria are present after 5 hours?",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("n_0", "N₀", "Initial population", "100"),
                givenVar("rate_k", "k", "Growth rate", "0.2", "hr⁻¹"),
                givenVar("time_t", "t", "Elapsed time", "5", "hr")
            ),
            scalarInputs = mapOf("n_0" to "100", "rate_k" to "0.2", "time_t" to "5"),
            steps = listOf(
                step(1, "Compute exponent k·t", "Multiply rate constant by elapsed time.", "k · t = 0.2 × 5 = 1", intermediateResult = "1"),
                step(2, "Evaluate e^(k·t)", "Use Euler's constant e ≈ 2.71828.", "e¹ ≈ 2.7182818", intermediateResult = "2.7182818"),
                step(3, "Multiply by initial population", "Scale by N₀ = 100.", "N(5) = 100 × 2.7182818 ≈ 271.83", intermediateResult = "271.8282")
            ),
            expectedOutputs = listOf(
                expectScalar("n_t", "Quantity N(t)", "N(t)", 271.8281828459045, "≈ 271.83", absTol = 1e-4)
            ),
            finalAnswerSummary = "N(5) ≈ 271.83",
            interpretation = "At k·t = 1, continuous exponential growth multiplies the starting quantity by e (≈ 2.718)."
        ),
        FormulaWorkedExample(
            id = "ex_log_exp_decay",
            formulaId = "log_exp_growth",
            modeId = "default",
            title = "Exponential decay (negative k)",
            problemStatement = "A 200 mg tracer decays continuously with k = -0.1 per hour. How much remains after 4 hours?",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("n_0", "N₀", "Initial mass", "200", "mg"),
                givenVar("rate_k", "k", "Decay rate", "-0.1", "hr⁻¹"),
                givenVar("time_t", "t", "Elapsed time", "4", "hr")
            ),
            scalarInputs = mapOf("n_0" to "200", "rate_k" to "-0.1", "time_t" to "4"),
            steps = listOf(
                step(1, "Compute exponent", "Multiply negative k by t.", "k · t = -0.1 × 4 = -0.4", intermediateResult = "-0.4"),
                step(2, "Multiply by N₀", "Evaluate 200 × e⁻⁰·⁴.", "200 × 0.670320 ≈ 134.064", intermediateResult = "134.064", unit = "mg")
            ),
            expectedOutputs = listOf(
                expectScalar("n_t", "Quantity N(t)", "N(t)", 134.06400920712787, "≈ 134.06", absTol = 1e-4)
            ),
            finalAnswerSummary = "N(4) ≈ 134.06",
            interpretation = "Roughly 67% of the original substance remains after 4 hours."
        ),
        FormulaWorkedExample(
            id = "ex_log_half_life",
            formulaId = "log_half_life",
            modeId = "default",
            title = "Radioactive mass after 3 half-lives",
            problemStatement = "An 80 g sample has a half-life of 5 hours. How many grams remain after 15 hours?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("n_0", "N₀", "Initial mass", "80", "g"),
                givenVar("elapsed_t", "t", "Elapsed time", "15", "s", note = "Same time unit as T"),
                givenVar("half_life_T", "T", "Half-life", "5", "s")
            ),
            scalarInputs = mapOf("n_0" to "80", "elapsed_t" to "15", "half_life_T" to "5"),
            assumptions = listOf("t and T must share the same time unit (t ≥ 0, T > 0)."),
            steps = listOf(
                step(1, "Count half-lives", "Divide elapsed time by half-life.", "t / T = 15 / 5 = 3", intermediateResult = "3"),
                step(2, "Raise 1/2 to the number of half-lives", "Compute remaining fraction.", "(0.5)³ = 0.125", intermediateResult = "0.125"),
                step(3, "Multiply by initial amount", "Scale by 80 g.", "80 × 0.125 = 10", intermediateResult = "10", unit = "g")
            ),
            expectedOutputs = listOf(
                expectScalar("n_t", "Remaining Quantity", "N(t)", 10.0, "10")
            ),
            finalAnswerSummary = "N(15) = 10",
            interpretation = "Halving three times gives 80 → 40 → 20 → 10."
        ),

        // ==================== SEQUENCES & SERIES (9 executable) ====================
        FormulaWorkedExample(
            id = "ex_seq_arith_nth",
            formulaId = "seq_arith_nth",
            modeId = "default",
            title = "10th term of an arithmetic sequence",
            problemStatement = "Find the 10th term of the arithmetic progression 3, 7, 11, 15, …",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("term_a1", "a₁", "First term", "3"),
                givenVar("count_n", "n", "Position", "10"),
                givenVar("diff_d", "d", "Common difference", "4")
            ),
            scalarInputs = mapOf("term_a1" to "3", "count_n" to "10", "diff_d" to "4"),
            steps = listOf(
                step(1, "Write nth term formula", "Each step adds the common difference d.", "aₙ = a₁ + (n - 1) · d"),
                step(2, "Substitute values", "Compute (10 - 1) × 4 and add 3.", "a₁₀ = 3 + 9 × 4 = 3 + 36 = 39", intermediateResult = "39")
            ),
            expectedOutputs = listOf(
                expectScalar("term_an", "nth Term", "aₙ", 39.0, "39")
            ),
            finalAnswerSummary = "a₁₀ = 39",
            interpretation = "Moving from term 1 to term 10 requires 9 steps of +4."
        ),
        FormulaWorkedExample(
            id = "ex_alg_arith_series_last",
            formulaId = "alg_arith_series",
            modeId = "from_last_term",
            title = "Sum using first and last term",
            problemStatement = "Find the sum of the first 10 terms of an arithmetic series starting at 3 and ending at 39.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("count_n", "n", "Number of terms", "10"),
                givenVar("term_a1", "a₁", "First term", "3"),
                givenVar("term_an", "aₙ", "Last term", "39")
            ),
            scalarInputs = mapOf("count_n" to "10", "term_a1" to "3", "term_an" to "39"),
            steps = listOf(
                step(1, "Pair first and last terms", "Sum a₁ + aₙ.", "3 + 39 = 42", intermediateResult = "42"),
                step(2, "Multiply by n / 2", "There are 5 pairs summing to 42.", "S₁₀ = (10 / 2) × 42 = 5 × 42 = 210", intermediateResult = "210")
            ),
            expectedOutputs = listOf(
                expectScalar("sum_sn", "Series Sum", "Sₙ", 210.0, "210")
            ),
            finalAnswerSummary = "S₁₀ = 210",
            interpretation = "Gauss's pairing trick works for every finite arithmetic progression."
        ),
        FormulaWorkedExample(
            id = "ex_alg_arith_series_diff",
            formulaId = "alg_arith_series",
            modeId = "from_difference",
            title = "Sum using first term and difference",
            problemStatement = "Find the sum of the first 10 terms of 3, 7, 11, … without finding a₁₀ first.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("count_n", "n", "Number of terms", "10"),
                givenVar("term_a1", "a₁", "First term", "3"),
                givenVar("diff_d", "d", "Common difference", "4")
            ),
            scalarInputs = mapOf("count_n" to "10", "term_a1" to "3", "diff_d" to "4"),
            steps = listOf(
                step(1, "Evaluate bracket term", "Compute 2a₁ + (n - 1)d.", "2(3) + 9(4) = 6 + 36 = 42", intermediateResult = "42"),
                step(2, "Multiply by n / 2", "Scale by 10 / 2 = 5.", "S₁₀ = 5 × 42 = 210", intermediateResult = "210")
            ),
            expectedOutputs = listOf(
                expectScalar("sum_sn", "Series Sum", "Sₙ", 210.0, "210")
            ),
            finalAnswerSummary = "S₁₀ = 210",
            interpretation = "Matches the first-and-last-term mode exactly."
        ),
        FormulaWorkedExample(
            id = "ex_seq_geom_nth",
            formulaId = "seq_geom_nth",
            modeId = "default",
            title = "5th term of a geometric sequence",
            problemStatement = "Find the 5th term of the geometric progression 3, 6, 12, 24, …",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("term_a1", "a₁", "First term", "3"),
                givenVar("ratio_r", "r", "Common ratio", "2"),
                givenVar("count_n", "n", "Position", "5")
            ),
            scalarInputs = mapOf("term_a1" to "3", "ratio_r" to "2", "count_n" to "5"),
            steps = listOf(
                step(1, "Compute exponent n - 1", "Moving to the 5th term applies 4 doublings.", "n - 1 = 5 - 1 = 4", intermediateResult = "4"),
                step(2, "Multiply by ratio power", "Evaluate 3 × 2⁴.", "a₅ = 3 × 16 = 48", intermediateResult = "48")
            ),
            expectedOutputs = listOf(
                expectScalar("term_an", "nth Term", "aₙ", 48.0, "48")
            ),
            finalAnswerSummary = "a₅ = 48",
            interpretation = "Each step doubles the previous term: 3 → 6 → 12 → 24 → 48."
        ),
        FormulaWorkedExample(
            id = "ex_alg_geom_series_std",
            formulaId = "alg_geom_series",
            modeId = "default",
            title = "Sum of 5 geometric terms (r = 2)",
            problemStatement = "Find the sum 3 + 6 + 12 + 24 + 48.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("term_a1", "a₁", "First term", "3"),
                givenVar("ratio_r", "r", "Common ratio", "2"),
                givenVar("count_n", "n", "Number of terms", "5")
            ),
            scalarInputs = mapOf("term_a1" to "3", "ratio_r" to "2", "count_n" to "5"),
            steps = listOf(
                step(1, "Compute rⁿ", "Evaluate 2⁵.", "2⁵ = 32", intermediateResult = "32"),
                step(2, "Substitute into geometric sum formula", "Use Sₙ = a₁(1 - rⁿ)/(1 - r).", "S₅ = 3(1 - 32)/(1 - 2) = 3(-31)/(-1) = 93", intermediateResult = "93")
            ),
            expectedOutputs = listOf(
                expectScalar("sum_sn", "Series Sum", "Sₙ", 93.0, "93")
            ),
            finalAnswerSummary = "S₅ = 93",
            interpretation = "Direct addition confirms 3 + 6 + 12 + 24 + 48 = 93."
        ),
        FormulaWorkedExample(
            id = "ex_alg_geom_series_unit_r",
            formulaId = "alg_geom_series",
            modeId = "default",
            title = "Special case when r = 1",
            problemStatement = "Find the sum of the first 6 terms of the constant sequence 4, 4, 4, 4, 4, 4.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("term_a1", "a₁", "First term", "4"),
                givenVar("ratio_r", "r", "Common ratio", "1"),
                givenVar("count_n", "n", "Number of terms", "6")
            ),
            scalarInputs = mapOf("term_a1" to "4", "ratio_r" to "1", "count_n" to "6"),
            assumptions = listOf("When r = 1, the standard denominator (1 - r) is 0, so Sₙ = n · a₁."),
            steps = listOf(
                step(1, "Detect special case r = 1", "Avoid dividing by 1 - 1 = 0.", "Sₙ = n · a₁"),
                step(2, "Multiply", "Compute 6 × 4.", "S₆ = 6 × 4 = 24", intermediateResult = "24")
            ),
            expectedOutputs = listOf(
                expectScalar("sum_sn", "Series Sum", "Sₙ", 24.0, "24", note = "Special case r = 1: Sₙ = n · a₁")
            ),
            finalAnswerSummary = "S₆ = 24",
            interpretation = "Six identical terms of 4 add up to 24."
        ),
        FormulaWorkedExample(
            id = "ex_seq_geom_infinite",
            formulaId = "seq_geom_infinite",
            modeId = "default",
            title = "Convergent infinite geometric series",
            problemStatement = "Evaluate the infinite sum 10 + 5 + 2.5 + 1.25 + …",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("term_a1", "a₁", "First term", "10"),
                givenVar("ratio_r", "r", "Common ratio", "0.5")
            ),
            scalarInputs = mapOf("term_a1" to "10", "ratio_r" to "0.5"),
            assumptions = listOf("Converges strictly when |r| < 1."),
            steps = listOf(
                step(1, "Check convergence", "Verify |r| < 1.", "|0.5| < 1  ⇒  Series converges"),
                step(2, "Apply S∞ = a₁ / (1 - r)", "Divide 10 by 0.5.", "S∞ = 10 / (1 - 0.5) = 10 / 0.5 = 20", intermediateResult = "20")
            ),
            expectedOutputs = listOf(
                expectScalar("sum_inf", "Sum to Infinity", "S∞", 20.0, "20")
            ),
            finalAnswerSummary = "S∞ = 20",
            interpretation = "Adding infinitely many shrinking terms approaches 20 as an exact limit."
        ),
        FormulaWorkedExample(
            id = "ex_seq_harmonic_mean",
            formulaId = "seq_harmonic_mean",
            modeId = "default",
            title = "Harmonic mean of 6 and 12",
            problemStatement = "Calculate the harmonic mean of the two positive numbers 6 and 12.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("num_a", "a", "First number", "6"),
                givenVar("num_b", "b", "Second number", "12")
            ),
            scalarInputs = mapOf("num_a" to "6", "num_b" to "12"),
            assumptions = listOf("a ≠ 0, b ≠ 0, and a + b ≠ 0."),
            steps = listOf(
                step(1, "Write formula", "Use the reciprocal mean definition.", "H = 2ab / (a + b)"),
                step(2, "Compute", "Substitute a = 6 and b = 12.", "H = 2(6)(12) / (6 + 12) = 144 / 18 = 8", intermediateResult = "8")
            ),
            expectedOutputs = listOf(
                expectScalar("harmonic_h", "Harmonic Mean", "H", 8.0, "8")
            ),
            finalAnswerSummary = "H = 8",
            interpretation = "For positive unequal numbers, harmonic mean (8) < geometric mean (≈8.49) < arithmetic mean (9)."
        ),
        FormulaWorkedExample(
            id = "ex_seq_sum_natural",
            formulaId = "seq_sum_natural",
            modeId = "default",
            title = "Sum of the first 100 positive integers",
            problemStatement = "Find 1 + 2 + 3 + … + 100.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("count_n", "n", "Upper limit", "100")
            ),
            scalarInputs = mapOf("count_n" to "100"),
            steps = listOf(
                step(1, "Apply triangular number formula", "Use n(n + 1) / 2.", "S₁₀₀ = 100 × 101 / 2"),
                step(2, "Multiply and halve", "Compute 10,100 / 2.", "10100 / 2 = 5050", intermediateResult = "5050")
            ),
            expectedOutputs = listOf(
                expectInt("sum_out", "Sum Σk", "Sₙ", 5050)
            ),
            finalAnswerSummary = "S₁₀₀ = 5050",
            interpretation = "Closed-form exact integer arithmetic works even for very large n."
        ),
        FormulaWorkedExample(
            id = "ex_seq_sum_squares",
            formulaId = "seq_sum_squares",
            modeId = "default",
            title = "Sum of the first 5 squares",
            problemStatement = "Calculate 1² + 2² + 3² + 4² + 5².",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("count_n", "n", "Upper limit", "5")
            ),
            scalarInputs = mapOf("count_n" to "5"),
            steps = listOf(
                step(1, "Write formula", "Use n(n + 1)(2n + 1) / 6.", "S₅ = 5 × 6 × 11 / 6"),
                step(2, "Cancel factor 6", "Simplify 6 / 6 = 1.", "5 × 11 = 55", intermediateResult = "55")
            ),
            expectedOutputs = listOf(
                expectInt("sum_out", "Sum Σk²", "Sₙ", 55)
            ),
            finalAnswerSummary = "Σk² = 55",
            interpretation = "Direct check: 1 + 4 + 9 + 16 + 25 = 55."
        ),
        FormulaWorkedExample(
            id = "ex_seq_sum_cubes",
            formulaId = "seq_sum_cubes",
            modeId = "default",
            title = "Sum of the first 4 cubes",
            problemStatement = "Calculate 1³ + 2³ + 3³ + 4³.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("count_n", "n", "Upper limit", "4")
            ),
            scalarInputs = mapOf("count_n" to "4"),
            steps = listOf(
                step(1, "Compute Σk first", "By Nicomachus's theorem, Σk³ = (Σk)².", "4 × 5 / 2 = 10", intermediateResult = "10"),
                step(2, "Square the triangular number", "Raise 10 to the 2nd power.", "10² = 100", intermediateResult = "100")
            ),
            expectedOutputs = listOf(
                expectInt("sum_out", "Sum Σk³", "Sₙ", 100)
            ),
            finalAnswerSummary = "Σk³ = 100",
            interpretation = "Direct check: 1 + 8 + 27 + 64 = 100."
        ),

        // ==================== CONCEPTUAL T4 EXAMPLES (Core Math) ====================
        FormulaWorkedExample(
            id = "ex_concept_arith_ratio",
            formulaId = "arith_ratio_proportion",
            modeId = null,
            title = "Solve a proportion by cross-multiplying",
            problemStatement = "If 3 / 4 = x / 20, find the unknown value x.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("a", "a", "Left numerator", "3"),
                givenVar("b", "b", "Left denominator", "4"),
                givenVar("d", "d", "Right denominator", "20")
            ),
            steps = listOf(
                step(1, "Cross-multiply", "Set the diagonal products equal.", "3 × 20 = 4 × x", intermediateResult = "60 = 4x"),
                step(2, "Isolate x", "Divide both sides by 4.", "x = 60 / 4 = 15", intermediateResult = "15")
            ),
            expectedOutputs = listOf(expectConcept("x", "Unknown x", "x", "15")),
            finalAnswerSummary = "x = 15",
            interpretation = "Reference identity demonstration — 3/4 and 15/20 represent the same ratio."
        ),
        FormulaWorkedExample(
            id = "ex_concept_arith_exp_prod",
            formulaId = "arith_exponent_product",
            modeId = null,
            title = "Combine powers with the same base",
            problemStatement = "Simplify 2³ × 2⁴ and 5⁶ / 5².",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("base", "a", "Shared base", "2 (and 5)")
            ),
            steps = listOf(
                step(1, "Product rule", "Add exponents when multiplying equal bases.", "2³ × 2⁴ = 2^(3+4) = 2⁷ = 128"),
                step(2, "Quotient rule", "Subtract exponents when dividing equal bases.", "5⁶ / 5² = 5^(6-2) = 5⁴ = 625")
            ),
            expectedOutputs = listOf(expectConcept("result", "Simplified values", "Result", "128 and 625")),
            finalAnswerSummary = "2⁷ = 128,  5⁴ = 625",
            interpretation = "Exponent laws apply only when the bases are identical."
        ),
        FormulaWorkedExample(
            id = "ex_concept_alg_diff_sq",
            formulaId = "alg_diff_squares",
            modeId = null,
            title = "Mental math using difference of squares",
            problemStatement = "Factor x² - 49 and compute 21 × 19 quickly.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("a", "a", "First term", "20"),
                givenVar("b", "b", "Second term", "1")
            ),
            steps = listOf(
                step(1, "Algebraic factoring", "Recognize 49 = 7².", "x² - 49 = (x - 7)(x + 7)"),
                step(2, "Numeric shortcut", "Rewrite 21 × 19 as (20 + 1)(20 - 1).", "20² - 1² = 400 - 1 = 399", intermediateResult = "399")
            ),
            expectedOutputs = listOf(expectConcept("result", "Result", "a² - b²", "(x - 7)(x + 7); 399")),
            finalAnswerSummary = "399",
            interpretation = "Factoring turns tricky products into simple squares."
        ),
        FormulaWorkedExample(
            id = "ex_concept_alg_binom_sq",
            formulaId = "alg_binomial_sq",
            modeId = null,
            title = "Expand (x + 5)²",
            problemStatement = "Expand the squared binomial (x + 5)² without multiplying term-by-term.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("a", "a", "First term", "x"),
                givenVar("b", "b", "Second term", "5")
            ),
            steps = listOf(
                step(1, "Apply (a + b)² = a² + 2ab + b²", "Square each term and include the cross term 2ab.", "x² + 2(x)(5) + 5²"),
                step(2, "Simplify", "Multiply 2 × 5 and square 5.", "x² + 10x + 25")
            ),
            expectedOutputs = listOf(expectConcept("result", "Expanded form", "(x+5)²", "x² + 10x + 25")),
            finalAnswerSummary = "x² + 10x + 25",
            interpretation = "Remember the middle term 2ab — (a + b)² is not a² + b²."
        ),
        FormulaWorkedExample(
            id = "ex_concept_alg_binom_cube",
            formulaId = "alg_binomial_cube",
            modeId = null,
            title = "Expand (x + 2)³",
            problemStatement = "Expand the binomial cube (x + 2)³.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("a", "a", "First term", "x"),
                givenVar("b", "b", "Second term", "2")
            ),
            steps = listOf(
                step(1, "Substitute into cubic pattern", "Use coefficients 1, 3, 3, 1.", "x³ + 3x²(2) + 3x(2²) + 2³"),
                step(2, "Simplify terms", "Evaluate each coefficient.", "x³ + 6x² + 12x + 8")
            ),
            expectedOutputs = listOf(expectConcept("result", "Expanded form", "(x+2)³", "x³ + 6x² + 12x + 8")),
            finalAnswerSummary = "x³ + 6x² + 12x + 8",
            interpretation = "The coefficients come from row 3 of Pascal's triangle."
        ),
        FormulaWorkedExample(
            id = "ex_concept_log_def",
            formulaId = "log_definition",
            modeId = null,
            title = "Convert between log and exponential form",
            problemStatement = "Rewrite log₁₀(1000) = 3 as an equivalent exponential equation.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("b", "b", "Base", "10"),
                givenVar("x", "x", "Value", "1000"),
                givenVar("y", "y", "Exponent", "3")
            ),
            steps = listOf(
                step(1, "Match log_b(x) = y ⇔ bʸ = x", "Keep the same base b = 10.", "10³ = 1000")
            ),
            expectedOutputs = listOf(expectConcept("result", "Equivalent form", "bʸ = x", "10³ = 1000")),
            finalAnswerSummary = "10³ = 1000",
            interpretation = "A logarithm asks: what exponent turns the base into x?"
        ),
        FormulaWorkedExample(
            id = "ex_concept_log_product",
            formulaId = "log_product_rule",
            modeId = null,
            title = "Split a product inside a logarithm",
            problemStatement = "Expand log₁₀(2 × 50) using the logarithm product rule.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("x", "x", "Factor 1", "2"),
                givenVar("y", "y", "Factor 2", "50")
            ),
            steps = listOf(
                step(1, "Apply product rule", "Log of a product equals the sum of logs.", "log₁₀(2 × 50) = log₁₀(2) + log₁₀(50)"),
                step(2, "Check total", "2 × 50 = 100, and log₁₀(100) = 2.", "log₁₀(2) + log₁₀(50) = 2")
            ),
            expectedOutputs = listOf(expectConcept("result", "Expanded sum", "log_b(xy)", "log₁₀(2) + log₁₀(50) = 2")),
            finalAnswerSummary = "log₁₀(2) + log₁₀(50) = 2",
            interpretation = "Products inside logarithms become sums outside."
        ),
        FormulaWorkedExample(
            id = "ex_concept_log_power",
            formulaId = "log_power_rule",
            modeId = null,
            title = "Bring an exponent in front of log",
            problemStatement = "Evaluate log₁₀(100³) using the power rule.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("x", "x", "Base value", "100"),
                givenVar("k", "k", "Exponent", "3")
            ),
            steps = listOf(
                step(1, "Move exponent out", "Apply log_b(xᵏ) = k · log_b(x).", "3 · log₁₀(100)"),
                step(2, "Evaluate log₁₀(100)", "10² = 100, so log₁₀(100) = 2.", "3 × 2 = 6")
            ),
            expectedOutputs = listOf(expectConcept("result", "Value", "k·log_b(x)", "6")),
            finalAnswerSummary = "log₁₀(100³) = 6",
            interpretation = "Useful for solving equations where the unknown sits in the exponent."
        )
    )
}
