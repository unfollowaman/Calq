package com.example.formula.examples

import com.example.data.catalog.AngleUnit
import com.example.formula.SolverValue

/**
 * Offline worked examples covering all 42 executable Statistics (9), Probability (10),
 * Commercial Math (9), and Physics (14) formulas, plus 6 conceptual Calculus T4 examples.
 */
internal object AdvancedAndAppliedWorkedExamples {

    val examples: List<FormulaWorkedExample> = listOf(
        // ==================== STATISTICS (9 executable) ====================
        FormulaWorkedExample(
            id = "ex_stat_mean",
            formulaId = "prob_mean",
            modeId = "default",
            title = "Arithmetic mean of 5 quiz scores",
            problemStatement = "Find the arithmetic mean of the dataset: 10, 12, 14, 16, 18.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("data_x", "xᵢ", "Data values", "10, 12, 14, 16, 18")),
            listInputs = mapOf("data_x" to listOf("10", "12", "14", "16", "18")),
            steps = listOf(
                step(1, "Sum all values", "Add the 5 observations.", "10 + 12 + 14 + 16 + 18 = 70", intermediateResult = "70"),
                step(2, "Divide by count n = 5", "Compute Σxᵢ / n.", "x̄ = 70 / 5 = 14", intermediateResult = "14")
            ),
            expectedOutputs = listOf(expectScalar("mean_x", "Arithmetic Mean", "x̄", 14.0, "14")),
            finalAnswerSummary = "x̄ = 14",
            interpretation = "The dataset is symmetric around 14, so mean and median coincide."
        ),
        FormulaWorkedExample(
            id = "ex_stat_pop_variance",
            formulaId = "stat_pop_variance",
            modeId = "default",
            title = "Population variance (divisor N)",
            problemStatement = "Treat 10, 12, 14, 16, 18 as an entire population (N = 5). Find its population variance σ² and mean μ.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(givenVar("data_x", "xᵢ", "Population", "10, 12, 14, 16, 18")),
            listInputs = mapOf("data_x" to listOf("10", "12", "14", "16", "18")),
            assumptions = listOf("Use denominator N when the dataset represents the full population."),
            steps = listOf(
                step(1, "Compute population mean μ", "Sum divided by N = 5.", "μ = 70 / 5 = 14", intermediateResult = "14"),
                step(2, "Sum squared deviations", "Compute Σ(xᵢ - μ)².", "(-4)² + (-2)² + 0² + 2² + 4² = 16 + 4 + 0 + 4 + 16 = 40", intermediateResult = "40"),
                step(3, "Divide by N = 5", "Population variance divides by N.", "σ² = 40 / 5 = 8", intermediateResult = "8")
            ),
            expectedOutputs = listOf(
                expectScalar("pop_var", "Population Variance", "σ²", 8.0, "8"),
                expectScalar("mean_mu", "Population Mean", "μ", 14.0, "14")
            ),
            finalAnswerSummary = "σ² = 8 (μ = 14)",
            interpretation = "Compare with sample variance (10): dividing by N gives a smaller spread than dividing by n - 1."
        ),
        FormulaWorkedExample(
            id = "ex_stat_sample_variance",
            formulaId = "stat_sample_variance",
            modeId = "default",
            title = "Sample variance (Bessel's n - 1)",
            problemStatement = "Treat 10, 12, 14, 16, 18 as a sample (n = 5). Find the sample variance s² and sample mean x̄.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(givenVar("data_x", "xᵢ", "Sample", "10, 12, 14, 16, 18")),
            listInputs = mapOf("data_x" to listOf("10", "12", "14", "16", "18")),
            assumptions = listOf("Requires n ≥ 2; Bessel's correction divides by n - 1."),
            steps = listOf(
                step(1, "Find sample mean x̄", "Sum / 5.", "x̄ = 14", intermediateResult = "14"),
                step(2, "Sum squared deviations", "Compute Σ(xᵢ - x̄)².", "16 + 4 + 0 + 4 + 16 = 40", intermediateResult = "40"),
                step(3, "Divide by n - 1 = 4", "Apply Bessel's correction for unbiased estimation.", "s² = 40 / 4 = 10", intermediateResult = "10")
            ),
            expectedOutputs = listOf(
                expectScalar("sample_var", "Sample Variance", "s²", 10.0, "10"),
                expectScalar("mean_x", "Sample Mean", "x̄", 14.0, "14")
            ),
            finalAnswerSummary = "s² = 10 (x̄ = 14)",
            interpretation = "Dividing by n - 1 removes downward bias when estimating population variance from a sample."
        ),
        FormulaWorkedExample(
            id = "ex_stat_std_dev",
            formulaId = "prob_std_dev",
            modeId = "default",
            title = "Sample standard deviation of 5 values",
            problemStatement = "Find the sample standard deviation s, variance s², and mean x̄ for the sample: 10, 12, 14, 16, 18.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(givenVar("data_x", "xᵢ", "Sample", "10, 12, 14, 16, 18")),
            listInputs = mapOf("data_x" to listOf("10", "12", "14", "16", "18")),
            steps = listOf(
                step(1, "Compute sample variance s²", "Use Σ(xᵢ - x̄)² / (n - 1).", "s² = 40 / 4 = 10", intermediateResult = "10"),
                step(2, "Take square root", "Restore the original data units.", "s = √10 ≈ 3.1623", intermediateResult = "3.1623")
            ),
            expectedOutputs = listOf(
                expectScalar("sample_sd", "Sample Std Dev", "s", 3.1622776601683795, "≈ 3.162", absTol = 1e-4),
                expectScalar("sample_var", "Sample Variance", "s²", 10.0, "10"),
                expectScalar("mean_x", "Sample Mean", "x̄", 14.0, "14")
            ),
            finalAnswerSummary = "s ≈ 3.162 (s² = 10, x̄ = 14)",
            interpretation = "Typical deviation from the mean of 14 is about 3.16 units."
        ),
        FormulaWorkedExample(
            id = "ex_stat_z_score",
            formulaId = "stat_z_score",
            modeId = "default",
            title = "Standardize an exam score",
            problemStatement = "Exam scores have mean μ = 70 and standard deviation σ = 10. What is the z-score for a score of 85?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("obs_x", "x", "Observed score", "85"),
                givenVar("mean_mu", "μ", "Mean", "70"),
                givenVar("std_sigma", "σ", "Standard deviation", "10")
            ),
            scalarInputs = mapOf("obs_x" to "85", "mean_mu" to "70", "std_sigma" to "10"),
            assumptions = listOf("Standard deviation σ > 0."),
            steps = listOf(
                step(1, "Subtract the mean", "Find how far above average x sits.", "85 - 70 = 15", intermediateResult = "15"),
                step(2, "Divide by σ", "Convert to standard deviation units.", "z = 15 / 10 = 1.5", intermediateResult = "1.5")
            ),
            expectedOutputs = listOf(expectScalar("z_score", "Z-Score", "z", 1.5, "1.5")),
            finalAnswerSummary = "z = 1.5",
            interpretation = "A score of 85 is 1.5 standard deviations above the class mean."
        ),
        FormulaWorkedExample(
            id = "ex_stat_cv",
            formulaId = "stat_coeff_variation",
            modeId = "default",
            title = "Relative dispersion (CV %)",
            problemStatement = "A manufacturing batch has mean weight 50 g and standard deviation 5 g. Calculate the coefficient of variation.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("std_s", "s", "Std deviation", "5", "g"),
                givenVar("mean_x", "x̄", "Mean", "50", "g")
            ),
            scalarInputs = mapOf("std_s" to "5", "mean_x" to "50"),
            assumptions = listOf("s ≥ 0 and x̄ ≠ 0."),
            steps = listOf(
                step(1, "Divide s by |x̄|", "Normalize spread relative to magnitude.", "5 / 50 = 0.1", intermediateResult = "0.1"),
                step(2, "Express as percentage", "Multiply by 100.", "CV = 0.1 × 100 = 10%", intermediateResult = "10", unit = "%")
            ),
            expectedOutputs = listOf(expectScalar("cv_pct", "Coefficient of Variation", "CV", 10.0, "10%", unit = "%")),
            finalAnswerSummary = "CV = 10%",
            interpretation = "CV is dimensionless, letting you compare variability across different units."
        ),
        FormulaWorkedExample(
            id = "ex_stat_iqr",
            formulaId = "stat_iqr",
            modeId = "default",
            title = "IQR and Tukey outlier fences",
            problemStatement = "A dataset has first quartile Q₁ = 20 and third quartile Q₃ = 40. Compute the IQR and outlier fences.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("q1", "Q₁", "First quartile", "20"),
                givenVar("q3", "Q₃", "Third quartile", "40")
            ),
            scalarInputs = mapOf("q1" to "20", "q3" to "40"),
            assumptions = listOf("Q₃ ≥ Q₁."),
            steps = listOf(
                step(1, "Find IQR", "Compute Q₃ - Q₁.", "IQR = 40 - 20 = 20", intermediateResult = "20"),
                step(2, "Compute 1.5 × IQR", "Evaluate Tukey fence margin.", "1.5 × 20 = 30", intermediateResult = "30"),
                step(3, "Calculate fences", "Lower = Q₁ - 30, Upper = Q₃ + 30.", "Lower = -10,  Upper = 70")
            ),
            expectedOutputs = listOf(
                expectScalar("iqr_out", "Interquartile Range", "IQR", 20.0, "20"),
                expectScalar("lower_fence", "Lower Outlier Fence", "Q₁-1.5·IQR", -10.0, "-10"),
                expectScalar("upper_fence", "Upper Outlier Fence", "Q₃+1.5·IQR", 70.0, "70")
            ),
            finalAnswerSummary = "IQR = 20, Fences: [-10, 70]",
            interpretation = "Values below -10 or above 70 are flagged as potential outliers."
        ),
        FormulaWorkedExample(
            id = "ex_stat_pearson_r",
            formulaId = "stat_pearson_r",
            modeId = "default",
            title = "Correlation of 5 paired observations",
            problemStatement = "Find Pearson's r and r² for pairs: (1, 2), (2, 4), (3, 5), (4, 4), (5, 5).",
            difficulty = ExampleDifficulty.ADVANCED,
            givenVariables = listOf(
                givenVar("data_x", "xᵢ", "x values", "1, 2, 3, 4, 5"),
                givenVar("data_y", "yᵢ", "y values", "2, 4, 5, 4, 5")
            ),
            pairedInputs = mapOf(
                "xy_pairs" to listOf("1" to "2", "2" to "4", "3" to "5", "4" to "4", "5" to "5")
            ),
            assumptions = listOf("Both x and y must have non-zero variance."),
            steps = listOf(
                step(1, "Find means", "Compute x̄ and ȳ.", "x̄ = 3,  ȳ = 4"),
                step(2, "Compute sums of squares & cross-products", "Evaluate Sₓₓ, Sᵧᵧ, Sₓᵧ.", "Sₓₓ = 10,  Sᵧᵧ = 6,  Sₓᵧ = 6"),
                step(3, "Compute r and r²", "Divide Sₓᵧ by √(Sₓₓ · Sᵧᵧ).", "r = 6 / √60 ≈ 0.7746,  r² = 36 / 60 = 0.6")
            ),
            expectedOutputs = listOf(
                expectScalar("corr_r", "Pearson Correlation", "r", 0.7745966692414834, "≈ 0.7746", absTol = 1e-4),
                expectScalar("r_squared", "Coefficient of Determination", "r²", 0.6, "0.6", absTol = 1e-4)
            ),
            finalAnswerSummary = "r ≈ 0.7746, r² = 0.60",
            interpretation = "Strong positive linear association; 60% of variance in y is explained linearly by x."
        ),
        FormulaWorkedExample(
            id = "ex_stat_linreg",
            formulaId = "stat_linear_regression",
            modeId = "default",
            title = "Least-squares line & prediction at x = 6",
            problemStatement = "Fit a linear regression line to (1, 2), (2, 4), (3, 5), (4, 4), (5, 5) and predict ŷ at x = 6.",
            difficulty = ExampleDifficulty.ADVANCED,
            givenVariables = listOf(
                givenVar("data_x", "xᵢ", "x values", "1, 2, 3, 4, 5"),
                givenVar("data_y", "yᵢ", "y values", "2, 4, 5, 4, 5"),
                givenVar("predict_x", "x", "Prediction point", "6")
            ),
            pairedInputs = mapOf(
                "xy_pairs" to listOf("1" to "2", "2" to "4", "3" to "5", "4" to "4", "5" to "5")
            ),
            scalarInputs = mapOf("predict_x" to "6"),
            steps = listOf(
                step(1, "Compute slope b₁ = Sₓᵧ / Sₓₓ", "From means x̄ = 3, ȳ = 4, Sₓᵧ = 6, Sₓₓ = 10.", "b₁ = 6 / 10 = 0.6", intermediateResult = "0.6"),
                step(2, "Compute intercept b₀ = ȳ - b₁x̄", "Line passes through (x̄, ȳ).", "b₀ = 4 - 0.6(3) = 2.2", intermediateResult = "2.2"),
                step(3, "Predict ŷ at x = 6", "Evaluate 2.2 + 0.6(6).", "ŷ(6) = 2.2 + 3.6 = 5.8", intermediateResult = "5.8")
            ),
            expectedOutputs = listOf(
                expectScalar("slope_b1", "Slope", "b₁", 0.6, "0.6", absTol = 1e-4),
                expectScalar("intercept_b0", "Intercept", "b₀", 2.2, "2.2", absTol = 1e-4),
                expectScalar("r_squared", "R-squared", "r²", 0.6, "0.6", absTol = 1e-4),
                expectScalar("y_hat", "Prediction at x = 6", "ŷ", 5.8, "5.8", absTol = 1e-4)
            ),
            finalAnswerSummary = "ŷ = 2.2 + 0.6x;  ŷ(6) = 5.8 (r² = 0.60)",
            interpretation = "Each +1 unit increase in x corresponds to an expected +0.6 unit increase in y."
        ),

        // ==================== PROBABILITY (10 executable) ====================
        FormulaWorkedExample(
            id = "ex_prob_classical",
            formulaId = "prob_classical",
            modeId = "default",
            title = "Rolling an even number on a fair die",
            problemStatement = "A fair six-sided die is rolled once. Find the probability of rolling an even number (2, 4, or 6).",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("n_a", "n(A)", "Favorable outcomes", "3"),
                givenVar("n_s", "n(S)", "Total outcomes", "6")
            ),
            scalarInputs = mapOf("n_a" to "3", "n_s" to "6"),
            assumptions = listOf("All outcomes in S are equally likely."),
            steps = listOf(
                step(1, "Divide favorable by total", "Compute n(A) / n(S).", "P(A) = 3 / 6 = 0.5", intermediateResult = "0.5")
            ),
            expectedOutputs = listOf(expectScalar("p_a", "Probability P(A)", "P(A)", 0.5, "0.5 (50%)")),
            finalAnswerSummary = "P(A) = 0.5 (50%)",
            interpretation = "Half of the six equally likely faces are even."
        ),
        FormulaWorkedExample(
            id = "ex_prob_complement",
            formulaId = "prob_complement",
            modeId = "default",
            title = "Probability of no rain tomorrow",
            problemStatement = "If the chance of rain tomorrow is 0.35, what is the probability that it does not rain?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("p_a", "P(A)", "Rain probability", "0.35")),
            scalarInputs = mapOf("p_a" to "0.35"),
            steps = listOf(
                step(1, "Subtract from 1", "Compute 1 - P(A).", "P(A') = 1 - 0.35 = 0.65", intermediateResult = "0.65")
            ),
            expectedOutputs = listOf(expectScalar("p_not_a", "Complement P(A')", "P(A')", 0.65, "0.65")),
            finalAnswerSummary = "P(A') = 0.65 (65%)",
            interpretation = "An event and its complement always sum to 1."
        ),
        FormulaWorkedExample(
            id = "ex_prob_addition",
            formulaId = "prob_addition",
            modeId = "default",
            title = "Union of two overlapping events",
            problemStatement = "In a club, P(Music) = 0.5, P(Sports) = 0.4, and P(Both) = 0.2. Find the probability of Music or Sports.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("p_a", "P(A)", "P(Music)", "0.5"),
                givenVar("p_b", "P(B)", "P(Sports)", "0.4"),
                givenVar("p_a_intersect_b", "P(A∩B)", "P(Both)", "0.2")
            ),
            scalarInputs = mapOf("p_a" to "0.5", "p_b" to "0.4", "p_a_intersect_b" to "0.2"),
            assumptions = listOf("Fréchet bounds require max(0, P(A)+P(B)-1) ≤ P(A∩B) ≤ min(P(A), P(B))."),
            steps = listOf(
                step(1, "Apply inclusion-exclusion", "Subtract the overlap so it is not counted twice.", "P(A∪B) = 0.5 + 0.4 - 0.2 = 0.7", intermediateResult = "0.7")
            ),
            expectedOutputs = listOf(expectScalar("p_a_union_b", "Union P(A ∪ B)", "P(A∪B)", 0.7, "0.7")),
            finalAnswerSummary = "P(A ∪ B) = 0.7 (70%)",
            interpretation = "70% of members participate in at least one of the two activities."
        ),
        FormulaWorkedExample(
            id = "ex_prob_conditional",
            formulaId = "prob_conditional",
            modeId = "default",
            title = "Conditional probability P(A | B)",
            problemStatement = "Suppose P(A ∩ B) = 0.15 and P(B) = 0.5. Find P(A | B).",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("p_a_intersect_b", "P(A∩B)", "Joint probability", "0.15"),
                givenVar("p_b", "P(B)", "Conditioning probability", "0.5")
            ),
            scalarInputs = mapOf("p_a_intersect_b" to "0.15", "p_b" to "0.5"),
            assumptions = listOf("P(B) > 0 and P(A∩B) ≤ P(B)."),
            steps = listOf(
                step(1, "Restrict sample space to B", "Divide joint probability by P(B).", "P(A|B) = 0.15 / 0.5 = 0.3", intermediateResult = "0.3")
            ),
            expectedOutputs = listOf(expectScalar("p_a_given_b", "Conditional P(A|B)", "P(A|B)", 0.3, "0.3")),
            finalAnswerSummary = "P(A | B) = 0.3 (30%)",
            interpretation = "Knowing B occurred narrows the probability of A to 30%."
        ),
        FormulaWorkedExample(
            id = "ex_prob_bayes",
            formulaId = "prob_bayes",
            modeId = "default",
            title = "Diagnostic test posterior probability",
            problemStatement = "A rare condition affects 2% of people (P(A) = 0.02). A test detects it with 90% sensitivity (P(B|A) = 0.90), and 6.8% of all people test positive (P(B) = 0.068). Find the chance a positive test is truly positive.",
            difficulty = ExampleDifficulty.ADVANCED,
            givenVariables = listOf(
                givenVar("p_b_given_a", "P(B|A)", "Sensitivity", "0.9"),
                givenVar("p_a", "P(A)", "Prior prevalence", "0.02"),
                givenVar("p_b", "P(B)", "Positive test rate", "0.068")
            ),
            scalarInputs = mapOf("p_b_given_a" to "0.9", "p_a" to "0.02", "p_b" to "0.068"),
            assumptions = listOf("P(B) > 0 and P(B|A)·P(A) ≤ P(B)."),
            steps = listOf(
                step(1, "Compute joint true-positive rate", "Multiply P(B|A) × P(A).", "0.90 × 0.02 = 0.018", intermediateResult = "0.018"),
                step(2, "Divide by total evidence P(B)", "Apply Bayes' theorem.", "P(A|B) = 0.018 / 0.068 ≈ 0.2647", intermediateResult = "0.2647")
            ),
            expectedOutputs = listOf(expectScalar("p_a_given_b", "Posterior P(A|B)", "P(A|B)", 0.2647058823529412, "≈ 0.2647 (26.5%)", absTol = 1e-4)),
            finalAnswerSummary = "P(A | B) ≈ 26.47%",
            interpretation = "Because the base rate is low (2%), most positive results are false positives."
        ),
        FormulaWorkedExample(
            id = "ex_prob_perm",
            formulaId = "prob_permutations",
            modeId = "default",
            title = "Arranging 3 medals among 5 runners",
            problemStatement = "In how many ordered ways can gold, silver, and bronze medals be awarded to 5 runners?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("count_n", "n", "Total runners", "5"),
                givenVar("count_r", "r", "Medal positions", "3")
            ),
            scalarInputs = mapOf("count_n" to "5", "count_r" to "3"),
            steps = listOf(
                step(1, "Order matters for P(n, r)", "Compute 5! / (5 - 3)! = 5 × 4 × 3.", "P(5, 3) = 60", intermediateResult = "60")
            ),
            expectedOutputs = listOf(expectInt("perm_out", "Permutations P(n, r)", "P(n,r)", 60)),
            finalAnswerSummary = "P(5, 3) = 60",
            interpretation = "There are 60 distinct podium finishes."
        ),
        FormulaWorkedExample(
            id = "ex_prob_comb",
            formulaId = "prob_combinations",
            modeId = "default",
            title = "Choosing 3 committee members from 5",
            problemStatement = "In how many ways can a 3-person committee be selected from 5 volunteers if order does not matter?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("count_n", "n", "Total volunteers", "5"),
                givenVar("count_r", "r", "Committee size", "3")
            ),
            scalarInputs = mapOf("count_n" to "5", "count_r" to "3"),
            steps = listOf(
                step(1, "Divide permutations by r!", "Remove duplicate orderings (3! = 6).", "C(5, 3) = 60 / 6 = 10", intermediateResult = "10")
            ),
            expectedOutputs = listOf(expectInt("comb_out", "Combinations C(n, r)", "C(n,r)", 10)),
            finalAnswerSummary = "C(5, 3) = 10",
            interpretation = "Combinations are smaller than permutations by a factor of r!."
        ),
        FormulaWorkedExample(
            id = "ex_prob_expected_val",
            formulaId = "prob_expected_value",
            modeId = "default",
            title = "Expected value & variance of a game",
            problemStatement = "A discrete random variable X takes values 1, 2, 5 with probabilities 0.2, 0.5, 0.3. Find E[X] and Var(X).",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("outcomes_x", "xᵢ", "Outcomes", "1, 2, 5"),
                givenVar("probs_p", "pᵢ", "Probabilities", "0.2, 0.5, 0.3")
            ),
            pairedInputs = mapOf(
                "xp_pairs" to listOf("1" to "0.2", "2" to "0.5", "5" to "0.3")
            ),
            assumptions = listOf("Probabilities must be in [0, 1] and sum to 1."),
            steps = listOf(
                step(1, "Verify Σpᵢ = 1", "Sum probabilities.", "0.2 + 0.5 + 0.3 = 1.0"),
                step(2, "Compute E[X] = Σ xᵢ · pᵢ", "Multiply each outcome by its probability.", "1(0.2) + 2(0.5) + 5(0.3) = 0.2 + 1.0 + 1.5 = 2.7", intermediateResult = "2.7"),
                step(3, "Compute Var(X) = Σ(xᵢ - μ)² pᵢ", "Sum probability-weighted squared deviations.", "(-1.7)²(0.2) + (-0.7)²(0.5) + (2.3)²(0.3) = 2.41", intermediateResult = "2.41")
            ),
            expectedOutputs = listOf(
                expectScalar("expected_x", "Expected Value E[X]", "E[X]", 2.7, "2.7"),
                expectScalar("var_x", "Variance Var(X)", "Var(X)", 2.41, "2.41", absTol = 1e-4)
            ),
            finalAnswerSummary = "E[X] = 2.7, Var(X) = 2.41",
            interpretation = "Over many independent plays, the long-run average payout approaches 2.7."
        ),
        FormulaWorkedExample(
            id = "ex_prob_binomial",
            formulaId = "prob_binomial_dist",
            modeId = "default",
            title = "Exact probability of 2 successes in 5 trials",
            problemStatement = "Each shot has a 40% chance of scoring (p = 0.4). In 5 independent shots, find P(X = 2), the mean, and the variance.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("trials_n", "n", "Trials", "5"),
                givenVar("successes_k", "k", "Successes", "2"),
                givenVar("prob_p", "p", "Success probability", "0.4")
            ),
            scalarInputs = mapOf("trials_n" to "5", "successes_k" to "2", "prob_p" to "0.4"),
            steps = listOf(
                step(1, "Count arrangements C(5, 2)", "Number of ways to place 2 successes in 5 slots.", "C(5, 2) = 10", intermediateResult = "10"),
                step(2, "Multiply probabilities", "Compute 10 × (0.4)² × (0.6)³.", "10 × 0.16 × 0.216 = 0.3456", intermediateResult = "0.3456"),
                step(3, "Compute mean and variance", "Use μ = np and σ² = np(1 - p).", "μ = 2.0,  σ² = 1.2")
            ),
            expectedOutputs = listOf(
                expectScalar("pmf_out", "Probability P(X = k)", "P(X=k)", 0.3456, "0.3456 (34.56%)", absTol = 1e-5),
                expectScalar("mean_out", "Mean (n·p)", "μ", 2.0, "2"),
                expectScalar("var_out", "Variance (n·p·(1-p))", "σ²", 1.2, "1.2")
            ),
            finalAnswerSummary = "P(X = 2) = 0.3456 (μ = 2, σ² = 1.2)",
            interpretation = "About a 34.6% chance of making exactly 2 out of 5 shots."
        ),
        FormulaWorkedExample(
            id = "ex_prob_poisson",
            formulaId = "prob_poisson_dist",
            modeId = "default",
            title = "Probability of 2 calls when λ = 3",
            problemStatement = "A helpdesk receives an average of λ = 3 calls per minute. Find the probability of receiving exactly 2 calls in one minute.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("lambda", "λ", "Mean rate", "3"),
                givenVar("events_k", "k", "Event count", "2")
            ),
            scalarInputs = mapOf("lambda" to "3", "events_k" to "2"),
            steps = listOf(
                step(1, "Apply P(X = k) = e⁻λ · λᵏ / k!", "Substitute λ = 3 and k = 2.", "e⁻³ × 3² / 2! = 4.5 × e⁻³"),
                step(2, "Evaluate numerically", "Multiply 4.5 × 0.049787.", "P(X = 2) ≈ 0.2240", intermediateResult = "0.2240")
            ),
            expectedOutputs = listOf(expectScalar("pmf_out", "Probability P(X = k)", "P(X=k)", 0.22404180765538775, "≈ 0.2240 (22.4%)", absTol = 1e-4)),
            finalAnswerSummary = "P(X = 2) ≈ 0.2240 (22.4%)",
            interpretation = "Poisson models rare, independent counts arriving at a constant average rate."
        ),

        // ==================== COMMERCIAL MATH (9 executable) ====================
        FormulaWorkedExample(
            id = "ex_fin_simple",
            formulaId = "fin_simple_interest",
            modeId = "default",
            title = "Simple interest on $1,000 at 5% for 3 yrs",
            problemStatement = "Calculate the simple interest and total amount for $1,000 invested at 5% annual rate for 3 years.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("principal_p", "P", "Principal", "1000"),
                givenVar("rate_r_pct", "r", "Annual rate", "5", "%"),
                givenVar("time_t", "t", "Time", "3", "yr")
            ),
            scalarInputs = mapOf("principal_p" to "1000", "rate_r_pct" to "5", "time_t" to "3"),
            steps = listOf(
                step(1, "Compute interest I = P·(r/100)·t", "Multiply 1000 × 0.05 × 3.", "I = 150", intermediateResult = "150"),
                step(2, "Add principal", "Total amount A = P + I.", "A = 1000 + 150 = 1150", intermediateResult = "1150")
            ),
            expectedOutputs = listOf(
                expectScalar("interest_i", "Simple Interest", "I", 150.0, "150"),
                expectScalar("amount_a", "Total Amount", "A", 1150.0, "1150")
            ),
            finalAnswerSummary = "I = 150, A = 1,150",
            interpretation = "Interest grows linearly by $50 every year."
        ),
        FormulaWorkedExample(
            id = "ex_fin_compound",
            formulaId = "fin_compound_interest",
            modeId = "default",
            title = "Quarterly compounding at 6% for 2 yrs",
            problemStatement = "Find the final balance and compound interest when $1,000 is invested at 6% compounded quarterly (n = 4) for 2 years.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("principal_p", "P", "Principal", "1000"),
                givenVar("rate_r_pct", "r", "Annual rate", "6", "%"),
                givenVar("periods_n", "n", "Compounds/year", "4"),
                givenVar("time_t", "t", "Years", "2", "yr")
            ),
            scalarInputs = mapOf("principal_p" to "1000", "rate_r_pct" to "6", "periods_n" to "4", "time_t" to "2"),
            steps = listOf(
                step(1, "Rate per quarter & total periods", "Compute r/n and n·t.", "0.06 / 4 = 0.015,   n·t = 8 periods"),
                step(2, "Evaluate A = P(1 + r/n)^(nt)", "Compute 1000 × (1.015)⁸.", "A ≈ 1126.49,  CI ≈ 126.49")
            ),
            expectedOutputs = listOf(
                expectScalar("amount_a", "Final Amount", "A", 1126.4925865953062, "≈ 1,126.49", absTol = 1e-2),
                expectScalar("interest_ci", "Compound Interest", "CI", 126.4925865953062, "≈ 126.49", absTol = 1e-2)
            ),
            finalAnswerSummary = "A ≈ 1,126.49 (CI ≈ 126.49)",
            interpretation = "Compounding earns $6.49 more than simple interest ($120) over 2 years."
        ),
        FormulaWorkedExample(
            id = "ex_fin_continuous",
            formulaId = "fin_continuous_compound",
            modeId = "default",
            title = "Continuous compounding at 5% for 3 yrs",
            problemStatement = "Calculate the accumulated value of $1,000 compounded continuously at 5% per year for 3 years.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("principal_p", "P", "Principal", "1000"),
                givenVar("rate_r_pct", "r", "Annual rate", "5", "%"),
                givenVar("time_t", "t", "Years", "3", "yr")
            ),
            scalarInputs = mapOf("principal_p" to "1000", "rate_r_pct" to "5", "time_t" to "3"),
            steps = listOf(
                step(1, "Compute exponent r·t", "Multiply 0.05 × 3.", "r·t = 0.15", intermediateResult = "0.15"),
                step(2, "Multiply by e⁰·¹⁵", "Evaluate 1000 × 1.161834.", "A ≈ 1161.83", intermediateResult = "1161.8342")
            ),
            expectedOutputs = listOf(expectScalar("amount_a", "Accumulated Amount", "A", 1161.834242728283, "≈ 1,161.83", absTol = 1e-2)),
            finalAnswerSummary = "A ≈ 1,161.83",
            interpretation = "Continuous compounding represents the theoretical maximum compounding frequency."
        ),
        FormulaWorkedExample(
            id = "ex_fin_profit_loss",
            formulaId = "fin_profit_loss_pct",
            modeId = "default",
            title = "25% profit on resale",
            problemStatement = "A jacket bought for $80 is sold for $100. Find the profit percentage and net profit.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("selling_price", "SP", "Selling price", "100"),
                givenVar("cost_price", "CP", "Cost price", "80")
            ),
            scalarInputs = mapOf("selling_price" to "100", "cost_price" to "80"),
            steps = listOf(
                step(1, "Find net profit", "Compute SP - CP.", "100 - 80 = 20", intermediateResult = "20"),
                step(2, "Divide by CP and scale", "Compute (20 / 80) × 100.", "Profit% = 25%", intermediateResult = "25", unit = "%")
            ),
            expectedOutputs = listOf(
                expectScalar("profit_pct", "Profit / Loss %", "Profit%", 25.0, "25%", unit = "%"),
                expectScalar("profit_abs", "Net Profit / Loss", "SP-CP", 20.0, "20")
            ),
            finalAnswerSummary = "25% profit ($20 net)",
            interpretation = "Profit % is measured against cost price (CP), unlike gross margin which uses revenue."
        ),
        FormulaWorkedExample(
            id = "ex_fin_gross_margin",
            formulaId = "fin_gross_margin",
            modeId = "default",
            title = "Gross margin on $200 revenue",
            problemStatement = "A product generates $200 in revenue and costs $120 to produce. Find gross margin % and gross profit.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("revenue", "Rev", "Revenue", "200"),
                givenVar("cost", "Cost", "Cost of goods", "120")
            ),
            scalarInputs = mapOf("revenue" to "200", "cost" to "120"),
            steps = listOf(
                step(1, "Find gross profit", "Revenue minus cost.", "200 - 120 = 80", intermediateResult = "80"),
                step(2, "Divide by revenue", "Compute (80 / 200) × 100.", "Margin% = 40%", intermediateResult = "40", unit = "%")
            ),
            expectedOutputs = listOf(
                expectScalar("margin_pct", "Gross Margin %", "Margin%", 40.0, "40%", unit = "%"),
                expectScalar("gross_profit", "Gross Profit", "Profit", 80.0, "80")
            ),
            finalAnswerSummary = "Margin = 40% (profit = 80)",
            interpretation = "Forty cents of every dollar of revenue remains after covering direct product cost."
        ),
        FormulaWorkedExample(
            id = "ex_fin_discount",
            formulaId = "fin_discount",
            modeId = "default",
            title = "20% off a $150 item",
            problemStatement = "A pair of headphones priced at $150 is on sale for 20% off. Find the sale price and discount amount.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("marked_price", "MP", "Marked price", "150"),
                givenVar("discount_pct", "d", "Discount", "20", "%")
            ),
            scalarInputs = mapOf("marked_price" to "150", "discount_pct" to "20"),
            steps = listOf(
                step(1, "Calculate discount amount", "Multiply 150 × 0.20.", "Discount = 30", intermediateResult = "30"),
                step(2, "Subtract from marked price", "Compute 150 - 30.", "Sale price = 120", intermediateResult = "120")
            ),
            expectedOutputs = listOf(
                expectScalar("sale_price", "Sale Price", "Sale", 120.0, "120"),
                expectScalar("discount_amt", "Discount Amount", "Disc", 30.0, "30")
            ),
            finalAnswerSummary = "Sale = 120 (saved 30)",
            interpretation = "Paying 100% - 20% = 80% of $150 directly yields $120."
        ),
        FormulaWorkedExample(
            id = "ex_fin_cagr",
            formulaId = "fin_cagr",
            modeId = "default",
            title = "3-year compound annual growth rate",
            problemStatement = "An investment grows from $1,000 to $1,331 over 3 years. Find its CAGR.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("ending_val", "EV", "Ending value", "1331"),
                givenVar("beginning_val", "BV", "Beginning value", "1000"),
                givenVar("years_n", "n", "Years", "3")
            ),
            scalarInputs = mapOf("ending_val" to "1331", "beginning_val" to "1000", "years_n" to "3"),
            steps = listOf(
                step(1, "Compute growth ratio EV / BV", "Divide 1331 by 1000.", "1.331", intermediateResult = "1.331"),
                step(2, "Take cube root and subtract 1", "Note 1.1³ = 1.331.", "(1.331)^(1/3) - 1 = 0.10 = 10%", intermediateResult = "10", unit = "%")
            ),
            expectedOutputs = listOf(expectScalar("cagr_pct", "CAGR", "CAGR", 10.0, "10%", unit = "%", absTol = 1e-4)),
            finalAnswerSummary = "CAGR = 10%",
            interpretation = "A steady 10% annual return turns $1,000 into $1,331 in exactly 3 years."
        ),
        FormulaWorkedExample(
            id = "ex_fin_emi_std",
            formulaId = "fin_emi",
            modeId = "default",
            title = "12-month loan at 1% per month",
            problemStatement = "A $10,000 loan carries a periodic interest rate of 1% per month over 12 monthly installments. Calculate the EMI, total paid, and total interest.",
            difficulty = ExampleDifficulty.ADVANCED,
            givenVariables = listOf(
                givenVar("principal_p", "P", "Loan principal", "10000"),
                givenVar("rate_r_pct", "r", "Monthly rate", "1", "%"),
                givenVar("periods_n", "n", "Installments", "12")
            ),
            scalarInputs = mapOf("principal_p" to "10000", "rate_r_pct" to "1", "periods_n" to "12"),
            steps = listOf(
                step(1, "Convert periodic rate to decimal", "1% = 0.01.", "r = 0.01"),
                step(2, "Evaluate (1 + r)ⁿ", "Compute (1.01)¹².", "(1.01)¹² ≈ 1.126825", intermediateResult = "1.126825"),
                step(3, "Compute EMI", "P · r · (1+r)ⁿ / ((1+r)ⁿ - 1).", "EMI ≈ 888.49;  Total ≈ 10,661.85;  Interest ≈ 661.85")
            ),
            expectedOutputs = listOf(
                expectScalar("emi_out", "Periodic Payment (EMI)", "EMI", 888.4878867834168, "≈ 888.49", absTol = 1e-2),
                expectScalar("total_paid", "Total Amount Paid", "Total", 10661.854641401002, "≈ 10,661.85", absTol = 1e-1),
                expectScalar("total_interest", "Total Interest Paid", "Interest", 661.8546414010016, "≈ 661.85", absTol = 1e-1)
            ),
            finalAnswerSummary = "EMI ≈ 888.49 / mo (interest ≈ 661.85)",
            interpretation = "Each equal monthly payment covers both interest on the remaining balance and principal repayment."
        ),
        FormulaWorkedExample(
            id = "ex_fin_emi_zero",
            formulaId = "fin_emi",
            modeId = "default",
            title = "0% interest installment plan",
            problemStatement = "A $1,200 purchase is split into 12 equal monthly payments at 0% interest. Find the monthly payment.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("principal_p", "P", "Principal", "1200"),
                givenVar("rate_r_pct", "r", "Monthly rate", "0", "%"),
                givenVar("periods_n", "n", "Installments", "12")
            ),
            scalarInputs = mapOf("principal_p" to "1200", "rate_r_pct" to "0", "periods_n" to "12"),
            assumptions = listOf("When r = 0%, EMI simplifies directly to P / n."),
            steps = listOf(
                step(1, "Apply zero-interest case", "Divide principal equally by n.", "EMI = 1200 / 12 = 100", intermediateResult = "100")
            ),
            expectedOutputs = listOf(
                expectScalar("emi_out", "Periodic Payment (EMI)", "EMI", 100.0, "100"),
                expectScalar("total_paid", "Total Amount Paid", "Total", 1200.0, "1200"),
                expectScalar("total_interest", "Total Interest Paid", "Interest", 0.0, "0")
            ),
            finalAnswerSummary = "EMI = 100 / mo (0 interest)",
            interpretation = "No extra interest is charged, so total paid equals the exact principal."
        ),
        FormulaWorkedExample(
            id = "ex_fin_pv",
            formulaId = "fin_present_value",
            modeId = "default",
            title = "Present value of $1,210 in 2 years",
            problemStatement = "How much should you invest today at 10% per period to receive $1,210 after 2 periods?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("fv_in", "FV", "Future value", "1210"),
                givenVar("rate_r_pct", "r", "Discount rate", "10", "%"),
                givenVar("periods_n", "n", "Periods", "2")
            ),
            scalarInputs = mapOf("fv_in" to "1210", "rate_r_pct" to "10", "periods_n" to "2"),
            steps = listOf(
                step(1, "Compute discount factor (1 + r)ⁿ", "Use r = 0.10 and n = 2.", "(1.10)² = 1.21", intermediateResult = "1.21"),
                step(2, "Divide FV by discount factor", "Evaluate 1210 / 1.21.", "PV = 1000", intermediateResult = "1000")
            ),
            expectedOutputs = listOf(expectScalar("pv_out", "Present Value", "PV", 1000.0, "1,000", absTol = 1e-4)),
            finalAnswerSummary = "PV = 1,000",
            interpretation = "$1,000 today is financially equivalent to $1,210 two periods from now at 10%."
        ),

        // ==================== PHYSICS (14 executable) ====================
        FormulaWorkedExample(
            id = "ex_phys_kin_v",
            formulaId = "phys_kinematics_v",
            modeId = "default",
            title = "Final velocity after constant acceleration",
            problemStatement = "A car starts at 10 m/s and accelerates at 2 m/s² for 5 s. Find its final velocity.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("vel_v0", "v₀", "Initial velocity", "10", "m/s"),
                givenVar("accel_a", "a", "Acceleration", "2", "m/s²"),
                givenVar("time_t", "t", "Time", "5", "s")
            ),
            scalarInputs = mapOf("vel_v0" to "10", "accel_a" to "2", "time_t" to "5"),
            steps = listOf(
                step(1, "Compute velocity change a·t", "Multiply 2 × 5.", "a·t = 10 m/s", intermediateResult = "10", unit = "m/s"),
                step(2, "Add initial velocity", "Evaluate 10 + 10.", "v = 20 m/s", intermediateResult = "20", unit = "m/s")
            ),
            expectedOutputs = listOf(expectScalar("vel_v", "Final Velocity", "v", 20.0, "20 m/s", unit = "m/s")),
            finalAnswerSummary = "v = 20 m/s",
            interpretation = "Speed doubles from 10 m/s to 20 m/s in 5 seconds."
        ),
        FormulaWorkedExample(
            id = "ex_phys_kin_s",
            formulaId = "phys_kinematics",
            modeId = "default",
            title = "Displacement during acceleration",
            problemStatement = "A cyclist moving at 4 m/s accelerates at 2 m/s² for 3 s. How far does the cyclist travel?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("vel_v0", "v₀", "Initial velocity", "4", "m/s"),
                givenVar("accel_a", "a", "Acceleration", "2", "m/s²"),
                givenVar("time_t", "t", "Time", "3", "s")
            ),
            scalarInputs = mapOf("vel_v0" to "4", "accel_a" to "2", "time_t" to "3"),
            steps = listOf(
                step(1, "Compute v₀·t term", "Constant-velocity portion.", "4 × 3 = 12 m", intermediateResult = "12", unit = "m"),
                step(2, "Compute ½a·t² term", "Extra distance due to acceleration.", "0.5 × 2 × 9 = 9 m", intermediateResult = "9", unit = "m"),
                step(3, "Sum both terms", "Total displacement.", "s = 12 + 9 = 21 m", intermediateResult = "21", unit = "m")
            ),
            expectedOutputs = listOf(expectScalar("disp_s", "Displacement", "s", 21.0, "21 m", unit = "m")),
            finalAnswerSummary = "s = 21 m",
            interpretation = "Assumes uniform straight-line acceleration over the entire 3 s interval."
        ),
        FormulaWorkedExample(
            id = "ex_phys_kin_v2",
            formulaId = "phys_kinematics_v2",
            modeId = "default",
            title = "Speed after falling 5 m (± branches)",
            problemStatement = "An object dropped from rest (v₀ = 0) accelerates at 9.8 m/s² over a displacement of 5 m. Find the final velocity branches.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("vel_v0", "v₀", "Initial velocity", "0", "m/s"),
                givenVar("accel_a", "a", "Acceleration", "9.8", "m/s²"),
                givenVar("disp_s", "s", "Displacement", "5", "m")
            ),
            scalarInputs = mapOf("vel_v0" to "0", "accel_a" to "9.8", "disp_s" to "5"),
            steps = listOf(
                step(1, "Evaluate v² = v₀² + 2as", "Substitute values.", "v² = 0 + 2(9.8)(5) = 98", intermediateResult = "98", unit = "m²/s²"),
                step(2, "Take both square-root branches", "Direction determines the sign.", "v = ±√98 ≈ ±9.8995 m/s")
            ),
            expectedOutputs = listOf(
                ExpectedExampleOutput(
                    variableId = "vel_v",
                    label = "Final Velocity (± branches)",
                    symbol = "v",
                    displayValue = "±9.8995 m/s",
                    expectedValue = SolverValue.RootSet("±√(v₀² + 2as)", listOf(SolverValue.Scalar(9.899494936611665), SolverValue.Scalar(-9.899494936611665))),
                    unit = "m/s",
                    absTolerance = 1e-4
                )
            ),
            finalAnswerSummary = "v ≈ ±9.90 m/s",
            interpretation = "Both +9.90 and -9.90 square to 98; choose the sign matching your chosen coordinate axis."
        ),
        FormulaWorkedExample(
            id = "ex_phys_newton2",
            formulaId = "phys_newton2",
            modeId = "default",
            title = "Net force to accelerate a 10 kg crate",
            problemStatement = "What net force is required to accelerate a 10 kg crate at 3 m/s²?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("mass_m", "m", "Mass", "10", "kg"),
                givenVar("accel_a", "a", "Acceleration", "3", "m/s²")
            ),
            scalarInputs = mapOf("mass_m" to "10", "accel_a" to "3"),
            steps = listOf(
                step(1, "Apply F = m · a", "Multiply mass by acceleration.", "F = 10 × 3 = 30 N", intermediateResult = "30", unit = "N")
            ),
            expectedOutputs = listOf(expectScalar("force_f", "Net Force", "F", 30.0, "30 N", unit = "N")),
            finalAnswerSummary = "F = 30 N",
            interpretation = "One newton equals 1 kg·m/s²."
        ),
        FormulaWorkedExample(
            id = "ex_phys_momentum",
            formulaId = "phys_momentum",
            modeId = "default",
            title = "Linear momentum of a bowling ball",
            problemStatement = "A 5 kg ball rolls at 4 m/s. Find its linear momentum.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("mass_m", "m", "Mass", "5", "kg"),
                givenVar("vel_v", "v", "Velocity", "4", "m/s")
            ),
            scalarInputs = mapOf("mass_m" to "5", "vel_v" to "4"),
            steps = listOf(
                step(1, "Multiply m · v", "Evaluate 5 × 4.", "p = 20 kg·m/s", intermediateResult = "20", unit = "kg·m/s")
            ),
            expectedOutputs = listOf(expectScalar("momentum_p", "Linear Momentum", "p", 20.0, "20 kg·m/s", unit = "kg·m/s")),
            finalAnswerSummary = "p = 20 kg·m/s",
            interpretation = "Momentum is conserved in closed systems with no external net force."
        ),
        FormulaWorkedExample(
            id = "ex_phys_work",
            formulaId = "phys_work",
            modeId = "default",
            title = "Work done pulling at a 60° angle",
            problemStatement = "A 20 N force pulls a sled 5 m along level ground at a 60° angle above horizontal. Calculate the work done.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("force_f", "F", "Force", "20", "N"),
                givenVar("disp_d", "d", "Displacement", "5", "m"),
                givenVar("angle_theta", "θ", "Angle", "60", "°")
            ),
            scalarInputs = mapOf("force_f" to "20", "disp_d" to "5", "angle_theta" to "60"),
            steps = listOf(
                step(1, "Find horizontal component", "cos(60°) = 0.5.", "cos(60°) = 0.5", intermediateResult = "0.5"),
                step(2, "Multiply F · d · cos(θ)", "Compute 20 × 5 × 0.5.", "W = 50 J", intermediateResult = "50", unit = "J")
            ),
            expectedOutputs = listOf(expectScalar("work_w", "Mechanical Work", "W", 50.0, "50 J", unit = "J")),
            finalAnswerSummary = "W = 50 J",
            interpretation = "Only the force component parallel to displacement performs mechanical work."
        ),
        FormulaWorkedExample(
            id = "ex_phys_kinetic",
            formulaId = "phys_kinetic",
            modeId = "default",
            title = "Kinetic energy of a 2 kg object at 6 m/s",
            problemStatement = "Compute the kinetic energy of a 2 kg cart moving at 6 m/s.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("mass_m", "m", "Mass", "2", "kg"),
                givenVar("speed_v", "v", "Speed", "6", "m/s")
            ),
            scalarInputs = mapOf("mass_m" to "2", "speed_v" to "6"),
            steps = listOf(
                step(1, "Square the speed", "Compute 6².", "6² = 36 m²/s²", intermediateResult = "36"),
                step(2, "Multiply by ½m", "Compute 0.5 × 2 × 36.", "KE = 36 J", intermediateResult = "36", unit = "J")
            ),
            expectedOutputs = listOf(expectScalar("kinetic_e", "Kinetic Energy", "KE", 36.0, "36 J", unit = "J")),
            finalAnswerSummary = "KE = 36 J",
            interpretation = "Doubling speed quadruples kinetic energy because of the v² term."
        ),
        FormulaWorkedExample(
            id = "ex_phys_potential",
            formulaId = "phys_potential",
            modeId = "default",
            title = "Gravitational potential energy at 5 m",
            problemStatement = "A 2 kg book is lifted 5 m above the floor on Earth (g = 9.80665 m/s²). Find its potential energy.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("mass_m", "m", "Mass", "2", "kg"),
                givenVar("const_g", "g", "Gravity", "9.80665", "m/s²"),
                givenVar("height_h", "h", "Height", "5", "m")
            ),
            scalarInputs = mapOf("mass_m" to "2", "const_g" to "9.80665", "height_h" to "5"),
            steps = listOf(
                step(1, "Apply PE = m · g · h", "Multiply 2 × 9.80665 × 5.", "PE = 98.0665 J", intermediateResult = "98.0665", unit = "J")
            ),
            expectedOutputs = listOf(expectScalar("potential_e", "Potential Energy", "PE", 98.0665, "≈ 98.07 J", unit = "J", absTol = 1e-3)),
            finalAnswerSummary = "PE ≈ 98.07 J",
            interpretation = "In free fall without air drag, this converts into 98.07 J of kinetic energy."
        ),
        FormulaWorkedExample(
            id = "ex_phys_power_wt",
            formulaId = "phys_power",
            modeId = "work_over_time",
            title = "Power from work and time (P = W / t)",
            problemStatement = "A motor performs 600 J of work in 12 seconds. Calculate its average power output.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("work_w", "W", "Work done", "600", "J"),
                givenVar("time_t", "t", "Time", "12", "s")
            ),
            scalarInputs = mapOf("work_w" to "600", "time_t" to "12"),
            steps = listOf(
                step(1, "Divide work by time", "1 W = 1 J/s.", "P = 600 / 12 = 50 W", intermediateResult = "50", unit = "W")
            ),
            expectedOutputs = listOf(expectScalar("power_p", "Mechanical Power", "P", 50.0, "50 W", unit = "W")),
            finalAnswerSummary = "P = 50 W",
            interpretation = "The motor transfers energy at 50 joules per second."
        ),
        FormulaWorkedExample(
            id = "ex_phys_power_fv",
            formulaId = "phys_power",
            modeId = "force_times_velocity",
            title = "Power from force and speed (P = F · v)",
            problemStatement = "A tractor exerts a steady 400 N force while moving at 5 m/s. Find the power delivered.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("force_f", "F", "Force", "400", "N"),
                givenVar("vel_v", "v", "Velocity", "5", "m/s")
            ),
            scalarInputs = mapOf("force_f" to "400", "vel_v" to "5"),
            steps = listOf(
                step(1, "Multiply F · v", "Evaluate 400 × 5.", "P = 2000 W (2 kW)", intermediateResult = "2000", unit = "W")
            ),
            expectedOutputs = listOf(expectScalar("power_p", "Mechanical Power", "P", 2000.0, "2,000 W", unit = "W")),
            finalAnswerSummary = "P = 2,000 W (2 kW)",
            interpretation = "Equivalent to performing 2,000 J of work every second."
        ),
        FormulaWorkedExample(
            id = "ex_phys_gravitation",
            formulaId = "phys_gravitation",
            modeId = "default",
            title = "Gravitational pull between two masses",
            problemStatement = "Calculate the gravitational attraction between a 1,000 kg mass and a 2,000 kg mass placed 2 m apart (G = 6.67430×10⁻¹¹ N·m²/kg²).",
            difficulty = ExampleDifficulty.ADVANCED,
            givenVariables = listOf(
                givenVar("mass_m1", "m₁", "Mass 1", "1000", "kg"),
                givenVar("mass_m2", "m₂", "Mass 2", "2000", "kg"),
                givenVar("dist_r", "r", "Separation", "2", "m")
            ),
            scalarInputs = mapOf("mass_m1" to "1000", "mass_m2" to "2000", "dist_r" to "2"),
            steps = listOf(
                step(1, "Evaluate m₁·m₂ / r²", "Divide 2×10⁶ by 4.", "5 × 10⁵ kg²/m²", intermediateResult = "500000"),
                step(2, "Multiply by G", "Scale by 6.67430 × 10⁻¹¹.", "F ≈ 3.33715 × 10⁻⁵ N", intermediateResult = "3.33715e-5", unit = "N")
            ),
            expectedOutputs = listOf(expectScalar("force_f", "Gravitational Force", "F", 3.33715e-5, "≈ 3.337 × 10⁻⁵ N", unit = "N", absTol = 1e-9, relTol = 1e-4)),
            finalAnswerSummary = "F ≈ 3.337 × 10⁻⁵ N",
            interpretation = "Gravity is very weak for everyday masses; it only dominates at planetary scales."
        ),
        FormulaWorkedExample(
            id = "ex_phys_density",
            formulaId = "phys_density",
            modeId = "default",
            title = "Density with g & cm³ conversion",
            problemStatement = "A metal block has mass 500 g and volume 250 cm³. Find its density in kg/m³.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("mass_m", "m", "Mass", "500", "g"),
                givenVar("volume_v", "V", "Volume", "250", "cm³")
            ),
            scalarInputs = mapOf("mass_m" to "500", "volume_v" to "250"),
            inputUnits = mapOf("mass_m" to "g", "volume_v" to "cm3"),
            outputUnits = mapOf("density_rho" to "kg_m3"),
            steps = listOf(
                step(1, "Convert to SI units", "Convert mass to kilograms and volume to cubic meters.", "500 g = 0.5 kg;  250 cm³ = 0.00025 m³"),
                step(2, "Divide mass by volume", "Compute 0.5 / 0.00025.", "ρ = 2000 kg/m³", intermediateResult = "2000", unit = "kg/m³")
            ),
            expectedOutputs = listOf(expectScalar("density_rho", "Density", "ρ", 2000.0, "2,000 kg/m³", unit = "kg/m³", absTol = 1e-2)),
            finalAnswerSummary = "ρ = 2,000 kg/m³ (2 g/cm³)",
            interpretation = "Twice as dense as liquid water (1,000 kg/m³), so the block sinks."
        ),
        FormulaWorkedExample(
            id = "ex_phys_ohm_v",
            formulaId = "phys_ohm",
            modeId = "solve_voltage",
            title = "Find voltage (V = I · R)",
            problemStatement = "A 2 A current flows through a 6 Ω resistor. Find the voltage drop across it.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("current_i", "I", "Current", "2", "A"),
                givenVar("resistance_r", "R", "Resistance", "6", "Ω")
            ),
            scalarInputs = mapOf("current_i" to "2", "resistance_r" to "6"),
            steps = listOf(
                step(1, "Apply V = I · R", "Multiply 2 × 6.", "V = 12 V", intermediateResult = "12", unit = "V")
            ),
            expectedOutputs = listOf(expectScalar("voltage_v", "Voltage", "V", 12.0, "12 V", unit = "V")),
            finalAnswerSummary = "V = 12 V",
            interpretation = "Standard 12 V drop across the resistor."
        ),
        FormulaWorkedExample(
            id = "ex_phys_ohm_i",
            formulaId = "phys_ohm",
            modeId = "solve_current",
            title = "Find current (I = V / R)",
            problemStatement = "A 12 V battery is connected across a 4 Ω resistor. Find the current.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("voltage_v", "V", "Voltage", "12", "V"),
                givenVar("resistance_r", "R", "Resistance", "4", "Ω")
            ),
            scalarInputs = mapOf("voltage_v" to "12", "resistance_r" to "4"),
            steps = listOf(
                step(1, "Apply I = V / R", "Divide 12 by 4.", "I = 3 A", intermediateResult = "3", unit = "A")
            ),
            expectedOutputs = listOf(expectScalar("current_i", "Current", "I", 3.0, "3 A", unit = "A")),
            finalAnswerSummary = "I = 3 A",
            interpretation = "Lowering resistance increases current proportionally for fixed voltage."
        ),
        FormulaWorkedExample(
            id = "ex_phys_ohm_r",
            formulaId = "phys_ohm",
            modeId = "solve_resistance",
            title = "Find resistance (R = V / I)",
            problemStatement = "A component draws 0.5 A when connected to 9 V. What is its resistance?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("voltage_v", "V", "Voltage", "9", "V"),
                givenVar("current_i", "I", "Current", "0.5", "A")
            ),
            scalarInputs = mapOf("voltage_v" to "9", "current_i" to "0.5"),
            steps = listOf(
                step(1, "Apply R = V / I", "Divide 9 by 0.5.", "R = 18 Ω", intermediateResult = "18", unit = "Ω")
            ),
            expectedOutputs = listOf(expectScalar("resistance_r", "Resistance", "R", 18.0, "18 Ω", unit = "Ω")),
            finalAnswerSummary = "R = 18 Ω",
            interpretation = "Assumes passive ohmic resistance (V and I share the same sign)."
        ),
        FormulaWorkedExample(
            id = "ex_phys_epower_vi",
            formulaId = "phys_electric_power",
            modeId = "vi",
            title = "Electrical power from V and I (P = V·I)",
            problemStatement = "A laptop charger delivers 20 V at 3 A. Calculate its power output.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("voltage_v", "V", "Voltage", "20", "V"),
                givenVar("current_i", "I", "Current", "3", "A")
            ),
            scalarInputs = mapOf("voltage_v" to "20", "current_i" to "3"),
            steps = listOf(
                step(1, "Multiply V · I", "Evaluate 20 × 3.", "P = 60 W", intermediateResult = "60", unit = "W")
            ),
            expectedOutputs = listOf(expectScalar("power_p", "Electrical Power", "P", 60.0, "60 W", unit = "W")),
            finalAnswerSummary = "P = 60 W",
            interpretation = "A 60 W charger supplies 60 joules of electrical energy per second."
        ),
        FormulaWorkedExample(
            id = "ex_phys_epower_i2r",
            formulaId = "phys_electric_power",
            modeId = "i2r",
            title = "Heating loss from I and R (P = I²·R)",
            problemStatement = "A 2 A current passes through a 5 Ω heater coil. Find the dissipated power.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("current_i", "I", "Current", "2", "A"),
                givenVar("resistance_r", "R", "Resistance", "5", "Ω")
            ),
            scalarInputs = mapOf("current_i" to "2", "resistance_r" to "5"),
            steps = listOf(
                step(1, "Evaluate I² · R", "Compute 4 × 5.", "P = 20 W", intermediateResult = "20", unit = "W")
            ),
            expectedOutputs = listOf(expectScalar("power_p", "Electrical Power", "P", 20.0, "20 W", unit = "W")),
            finalAnswerSummary = "P = 20 W",
            interpretation = "Resistive power loss quadruples whenever current doubles."
        ),
        FormulaWorkedExample(
            id = "ex_phys_epower_v2r",
            formulaId = "phys_electric_power",
            modeId = "v2r",
            title = "Power from V and R (P = V² / R)",
            problemStatement = "A 10 V source drives a 5 Ω load. Find the electrical power consumed.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("voltage_v", "V", "Voltage", "10", "V"),
                givenVar("resistance_r", "R", "Resistance", "5", "Ω")
            ),
            scalarInputs = mapOf("voltage_v" to "10", "resistance_r" to "5"),
            steps = listOf(
                step(1, "Evaluate V² / R", "Compute 100 / 5.", "P = 20 W", intermediateResult = "20", unit = "W")
            ),
            expectedOutputs = listOf(expectScalar("power_p", "Electrical Power", "P", 20.0, "20 W", unit = "W")),
            finalAnswerSummary = "P = 20 W",
            interpretation = "Consistent with P = I²R when I = V/R = 2 A."
        ),
        FormulaWorkedExample(
            id = "ex_phys_wave",
            formulaId = "phys_wave",
            modeId = "default",
            title = "Speed of sound wave in air",
            problemStatement = "A sound wave has frequency 500 Hz and wavelength 0.68 m. Calculate its wave speed.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("freq_f", "f", "Frequency", "500", "Hz"),
                givenVar("wavelength_lambda", "λ", "Wavelength", "0.68", "m")
            ),
            scalarInputs = mapOf("freq_f" to "500", "wavelength_lambda" to "0.68"),
            steps = listOf(
                step(1, "Apply v = f · λ", "Multiply 500 × 0.68.", "v = 340 m/s", intermediateResult = "340", unit = "m/s")
            ),
            expectedOutputs = listOf(expectScalar("vel_v", "Wave Speed", "v", 340.0, "340 m/s", unit = "m/s")),
            finalAnswerSummary = "v = 340 m/s",
            interpretation = "Matches the approximate speed of sound in dry air at room temperature."
        ),

        // ==================== CONCEPTUAL T4 EXAMPLES (Calculus) ====================
        FormulaWorkedExample(
            id = "ex_concept_calc_power_deriv",
            formulaId = "calc_power_deriv",
            modeId = null,
            title = "Differentiate x⁴",
            problemStatement = "Find the derivative d/dx [x⁴] using the power rule.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(givenVar("n", "n", "Exponent", "4")),
            steps = listOf(
                step(1, "Bring exponent down", "Multiply by n = 4 and decrease power by 1.", "4 · x^(4-1) = 4x³")
            ),
            expectedOutputs = listOf(expectConcept("deriv", "Derivative", "f'(x)", "4x³")),
            finalAnswerSummary = "4x³",
            interpretation = "Symbolic calculus illustration — power rule applies to all real exponents n."
        ),
        FormulaWorkedExample(
            id = "ex_concept_calc_product",
            formulaId = "calc_product_rule",
            modeId = null,
            title = "Differentiate x² · sin(x)",
            problemStatement = "Apply the product rule to find d/dx [x² · sin(x)].",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("u", "u", "First factor", "x²"),
                givenVar("v", "v", "Second factor", "sin(x)")
            ),
            steps = listOf(
                step(1, "Differentiate each factor", "Find u' and v' separately.", "u' = 2x,  v' = cos(x)"),
                step(2, "Combine u'v + uv'", "Substitute into the product rule.", "2x·sin(x) + x²·cos(x)")
            ),
            expectedOutputs = listOf(expectConcept("deriv", "Derivative", "d/dx", "2x·sin(x) + x²·cos(x)")),
            finalAnswerSummary = "2x·sin(x) + x²·cos(x)",
            interpretation = "The derivative of a product is not simply u'·v'."
        ),
        FormulaWorkedExample(
            id = "ex_concept_calc_chain",
            formulaId = "calc_chain_rule",
            modeId = null,
            title = "Differentiate (3x + 1)⁵",
            problemStatement = "Find the derivative of the composite function f(g(x)) = (3x + 1)⁵.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("outer", "f(u)", "Outer function", "u⁵"),
                givenVar("inner", "g(x)", "Inner function", "3x + 1")
            ),
            steps = listOf(
                step(1, "Differentiate outer and inner", "Compute f'(u) and g'(x) separately.", "f'(u) = 5u⁴,  g'(x) = 3"),
                step(2, "Multiply f'(g(x)) · g'(x)", "Substitute u = 3x + 1.", "5(3x + 1)⁴ · 3 = 15(3x + 1)⁴")
            ),
            expectedOutputs = listOf(expectConcept("deriv", "Derivative", "d/dx", "15(3x + 1)⁴")),
            finalAnswerSummary = "15(3x + 1)⁴",
            interpretation = "Always remember to multiply by the derivative of the inner function."
        ),
        FormulaWorkedExample(
            id = "ex_concept_calc_power_int",
            formulaId = "calc_power_int",
            modeId = null,
            title = "Integrate x² dx",
            problemStatement = "Compute the indefinite integral ∫ x² dx.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(givenVar("n", "n", "Exponent", "2")),
            steps = listOf(
                step(1, "Raise power by 1 and divide", "Apply xⁿ⁺¹ / (n + 1) + C.", "x³ / 3 + C")
            ),
            expectedOutputs = listOf(expectConcept("int", "Antiderivative", "∫x²dx", "x³/3 + C")),
            finalAnswerSummary = "x³/3 + C",
            interpretation = "Differentiating x³/3 + C recovers x², verifying the result."
        ),
        FormulaWorkedExample(
            id = "ex_concept_calc_exp_int",
            formulaId = "calc_exp_int",
            modeId = null,
            title = "Integrate e^(3x) dx",
            problemStatement = "Compute the indefinite integral ∫ e^(3x) dx.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(givenVar("a", "a", "Linear coeff", "3")),
            steps = listOf(
                step(1, "Divide by coeff a = 3", "Apply (1/a)·e^(ax) + C.", "(1/3)e^(3x) + C")
            ),
            expectedOutputs = listOf(expectConcept("int", "Antiderivative", "∫e^(3x)dx", "(1/3)e^(3x) + C")),
            finalAnswerSummary = "(1/3)e^(3x) + C",
            interpretation = "The 1/3 cancels the factor of 3 produced by the chain rule when differentiating."
        ),
        FormulaWorkedExample(
            id = "ex_concept_calc_ftc",
            formulaId = "calc_ftc",
            modeId = null,
            title = "Definite integral ∫₀² x dx",
            problemStatement = "Evaluate ∫₀² x dx using the Fundamental Theorem of Calculus.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("a", "a", "Lower limit", "0"),
                givenVar("b", "b", "Upper limit", "2")
            ),
            steps = listOf(
                step(1, "Find antiderivative F(x)", "Integrate x with respect to x.", "F(x) = x² / 2"),
                step(2, "Compute F(2) - F(0)", "Evaluate at endpoints.", "(2² / 2) - (0² / 2) = 2 - 0 = 2")
            ),
            expectedOutputs = listOf(expectConcept("area", "Definite integral", "∫₀²x dx", "2")),
            finalAnswerSummary = "2",
            interpretation = "Equals the area of the right triangle of base 2 and height 2 (½ × 2 × 2 = 2)."
        )
    )
}
