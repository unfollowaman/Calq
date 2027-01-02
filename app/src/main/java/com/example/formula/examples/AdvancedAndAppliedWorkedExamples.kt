package com.example.formula.examples

import com.example.formula.SolverValue

/**
 * Offline worked examples covering all 42 executable Statistics (9), Probability (10),
 * Commercial Math (9), and Physics (14) formulas, plus 6 conceptual Calculus T4 examples.
 */
internal object AdvancedAndAppliedWorkedExamples {

    val examples: List<FormulaWorkedExample> = workedExamples {
        example(
            id = "ex_stat_mean",
            formulaId = "prob_mean",
            title = "Arithmetic mean of 5 quiz scores",
            problem = "Find the arithmetic mean of the dataset: 10, 12, 14, 16, 18.",
            finalAnswer = "x̄ = 14",
            interpretation = "The dataset is symmetric around 14, so mean and median coincide."
        ) {
            given("data_x", "xᵢ", "Data values", "10, 12, 14, 16, 18")
            listIn("data_x", "10", "12", "14", "16", "18")
            s("Sum all values", "Add the 5 observations.", "10 + 12 + 14 + 16 + 18 = 70", res = "70")
            s("Divide by count n = 5", "Compute Σxᵢ / n.", "x̄ = 70 / 5 = 14", res = "14")
            outScalar("mean_x", "Arithmetic Mean", "x̄", 14.0, "14")
        }
        example(
            id = "ex_stat_pop_variance",
            formulaId = "stat_pop_variance",
            title = "Population variance (divisor N)",
            problem = "Treat 10, 12, 14, 16, 18 as an entire population (N = 5). Find its population variance σ² and mean μ.",
            difficulty = INTERMEDIATE,
            finalAnswer = "σ² = 8 (μ = 14)",
            interpretation = "Compare with sample variance (10): dividing by N gives a smaller spread than dividing by n - 1."
        ) {
            given("data_x", "xᵢ", "Population", "10, 12, 14, 16, 18")
            listIn("data_x", "10", "12", "14", "16", "18")
            assume("Use denominator N when the dataset represents the full population.")
            s("Compute population mean μ", "Sum divided by N = 5.", "μ = 70 / 5 = 14", res = "14")
            s("Sum squared deviations", "Compute Σ(xᵢ - μ)².", "(-4)² + (-2)² + 0² + 2² + 4² = 16 + 4 + 0 + 4 + 16 = 40", res = "40")
            s("Divide by N = 5", "Population variance divides by N.", "σ² = 40 / 5 = 8", res = "8")
            outScalar("pop_var", "Population Variance", "σ²", 8.0, "8")
            outScalar("mean_mu", "Population Mean", "μ", 14.0, "14")
        }
        example(
            id = "ex_stat_sample_variance",
            formulaId = "stat_sample_variance",
            title = "Sample variance (Bessel's n - 1)",
            problem = "Treat 10, 12, 14, 16, 18 as a sample (n = 5). Find the sample variance s² and sample mean x̄.",
            difficulty = INTERMEDIATE,
            finalAnswer = "s² = 10 (x̄ = 14)",
            interpretation = "Dividing by n - 1 removes downward bias when estimating population variance from a sample."
        ) {
            given("data_x", "xᵢ", "Sample", "10, 12, 14, 16, 18")
            listIn("data_x", "10", "12", "14", "16", "18")
            assume("Requires n ≥ 2; Bessel's correction divides by n - 1.")
            s("Find sample mean x̄", "Sum / 5.", "x̄ = 14", res = "14")
            s("Sum squared deviations", "Compute Σ(xᵢ - x̄)².", "16 + 4 + 0 + 4 + 16 = 40", res = "40")
            s("Divide by n - 1 = 4", "Apply Bessel's correction for unbiased estimation.", "s² = 40 / 4 = 10", res = "10")
            outScalar("sample_var", "Sample Variance", "s²", 10.0, "10")
            outScalar("mean_x", "Sample Mean", "x̄", 14.0, "14")
        }
        example(
            id = "ex_stat_std_dev",
            formulaId = "prob_std_dev",
            title = "Sample standard deviation of 5 values",
            problem = "Find the sample standard deviation s, variance s², and mean x̄ for the sample: 10, 12, 14, 16, 18.",
            difficulty = INTERMEDIATE,
            finalAnswer = "s ≈ 3.162 (s² = 10, x̄ = 14)",
            interpretation = "Typical deviation from the mean of 14 is about 3.16 units."
        ) {
            given("data_x", "xᵢ", "Sample", "10, 12, 14, 16, 18")
            listIn("data_x", "10", "12", "14", "16", "18")
            s("Compute sample variance s²", "Use Σ(xᵢ - x̄)² / (n - 1).", "s² = 40 / 4 = 10", res = "10")
            s("Take square root", "Restore the original data units.", "s = √10 ≈ 3.1623", res = "3.1623")
            outScalar("sample_sd", "Sample Std Dev", "s", 3.1622776601683795, "≈ 3.162", absTol = 1e-4)
            outScalar("sample_var", "Sample Variance", "s²", 10.0, "10")
            outScalar("mean_x", "Sample Mean", "x̄", 14.0, "14")
        }
        example(
            id = "ex_stat_z_score",
            formulaId = "stat_z_score",
            title = "Standardize an exam score",
            problem = "Exam scores have mean μ = 70 and standard deviation σ = 10. What is the z-score for a score of 85?",
            finalAnswer = "z = 1.5",
            interpretation = "A score of 85 is 1.5 standard deviations above the class mean."
        ) {
            scalar("obs_x", "x", "Observed score", "85")
            scalar("mean_mu", "μ", "Mean", "70")
            scalar("std_sigma", "σ", "Standard deviation", "10")
            assume("Standard deviation σ > 0.")
            s("Subtract the mean", "Find how far above average x sits.", "85 - 70 = 15", res = "15")
            s("Divide by σ", "Convert to standard deviation units.", "z = 15 / 10 = 1.5", res = "1.5")
            outScalar("z_score", "Z-Score", "z", 1.5, "1.5")
        }
        example(
            id = "ex_stat_cv",
            formulaId = "stat_coeff_variation",
            title = "Relative dispersion (CV %)",
            problem = "A manufacturing batch has mean weight 50 g and standard deviation 5 g. Calculate the coefficient of variation.",
            finalAnswer = "CV = 10%",
            interpretation = "CV is dimensionless, letting you compare variability across different units."
        ) {
            scalar("std_s", "s", "Std deviation", "5", unit = "g")
            scalar("mean_x", "x̄", "Mean", "50", unit = "g")
            assume("s ≥ 0 and x̄ ≠ 0.")
            s("Divide s by |x̄|", "Normalize spread relative to magnitude.", "5 / 50 = 0.1", res = "0.1")
            s("Express as percentage", "Multiply by 100.", "CV = 0.1 × 100 = 10%", res = "10", unit = "%")
            outScalar("cv_pct", "Coefficient of Variation", "CV", 10.0, "10%", unit = "%")
        }
        example(
            id = "ex_stat_iqr",
            formulaId = "stat_iqr",
            title = "IQR and Tukey outlier fences",
            problem = "A dataset has first quartile Q₁ = 20 and third quartile Q₃ = 40. Compute the IQR and outlier fences.",
            finalAnswer = "IQR = 20, Fences: [-10, 70]",
            interpretation = "Values below -10 or above 70 are flagged as potential outliers."
        ) {
            scalar("q1", "Q₁", "First quartile", "20")
            scalar("q3", "Q₃", "Third quartile", "40")
            assume("Q₃ ≥ Q₁.")
            s("Find IQR", "Compute Q₃ - Q₁.", "IQR = 40 - 20 = 20", res = "20")
            s("Compute 1.5 × IQR", "Evaluate Tukey fence margin.", "1.5 × 20 = 30", res = "30")
            s("Calculate fences", "Lower = Q₁ - 30, Upper = Q₃ + 30.", "Lower = -10,  Upper = 70")
            outScalar("iqr_out", "Interquartile Range", "IQR", 20.0, "20")
            outScalar("lower_fence", "Lower Outlier Fence", "Q₁-1.5·IQR", -10.0, "-10")
            outScalar("upper_fence", "Upper Outlier Fence", "Q₃+1.5·IQR", 70.0, "70")
        }
        example(
            id = "ex_stat_pearson_r",
            formulaId = "stat_pearson_r",
            title = "Correlation of 5 paired observations",
            problem = "Find Pearson's r and r² for pairs: (1, 2), (2, 4), (3, 5), (4, 4), (5, 5).",
            difficulty = ADVANCED,
            finalAnswer = "r ≈ 0.7746, r² = 0.60",
            interpretation = "Strong positive linear association; 60% of variance in y is explained linearly by x."
        ) {
            given("data_x", "xᵢ", "x values", "1, 2, 3, 4, 5")
            given("data_y", "yᵢ", "y values", "2, 4, 5, 4, 5")
            pairedIn("xy_pairs", "1" to "2", "2" to "4", "3" to "5", "4" to "4", "5" to "5")
            assume("Both x and y must have non-zero variance.")
            s("Find means", "Compute x̄ and ȳ.", "x̄ = 3,  ȳ = 4")
            s("Compute sums of squares & cross-products", "Evaluate Sₓₓ, Sᵧᵧ, Sₓᵧ.", "Sₓₓ = 10,  Sᵧᵧ = 6,  Sₓᵧ = 6")
            s("Compute r and r²", "Divide Sₓᵧ by √(Sₓₓ · Sᵧᵧ).", "r = 6 / √60 ≈ 0.7746,  r² = 36 / 60 = 0.6")
            outScalar("corr_r", "Pearson Correlation", "r", 0.7745966692414834, "≈ 0.7746", absTol = 1e-4)
            outScalar("r_squared", "Coefficient of Determination", "r²", 0.6, "0.6", absTol = 1e-4)
        }
        example(
            id = "ex_stat_linreg",
            formulaId = "stat_linear_regression",
            title = "Least-squares line & prediction at x = 6",
            problem = "Fit a linear regression line to (1, 2), (2, 4), (3, 5), (4, 4), (5, 5) and predict ŷ at x = 6.",
            difficulty = ADVANCED,
            finalAnswer = "ŷ = 2.2 + 0.6x;  ŷ(6) = 5.8 (r² = 0.60)",
            interpretation = "Each +1 unit increase in x corresponds to an expected +0.6 unit increase in y."
        ) {
            given("data_x", "xᵢ", "x values", "1, 2, 3, 4, 5")
            given("data_y", "yᵢ", "y values", "2, 4, 5, 4, 5")
            scalar("predict_x", "x", "Prediction point", "6")
            pairedIn("xy_pairs", "1" to "2", "2" to "4", "3" to "5", "4" to "4", "5" to "5")
            s("Compute slope b₁ = Sₓᵧ / Sₓₓ", "From means x̄ = 3, ȳ = 4, Sₓᵧ = 6, Sₓₓ = 10.", "b₁ = 6 / 10 = 0.6", res = "0.6")
            s("Compute intercept b₀ = ȳ - b₁x̄", "Line passes through (x̄, ȳ).", "b₀ = 4 - 0.6(3) = 2.2", res = "2.2")
            s("Predict ŷ at x = 6", "Evaluate 2.2 + 0.6(6).", "ŷ(6) = 2.2 + 3.6 = 5.8", res = "5.8")
            outScalar("slope_b1", "Slope", "b₁", 0.6, "0.6", absTol = 1e-4)
            outScalar("intercept_b0", "Intercept", "b₀", 2.2, "2.2", absTol = 1e-4)
            outScalar("r_squared", "R-squared", "r²", 0.6, "0.6", absTol = 1e-4)
            outScalar("y_hat", "Prediction at x = 6", "ŷ", 5.8, "5.8", absTol = 1e-4)
        }
        example(
            id = "ex_prob_classical",
            formulaId = "prob_classical",
            title = "Rolling an even number on a fair die",
            problem = "A fair six-sided die is rolled once. Find the probability of rolling an even number (2, 4, or 6).",
            finalAnswer = "P(A) = 0.5 (50%)",
            interpretation = "Half of the six equally likely faces are even."
        ) {
            scalar("n_a", "n(A)", "Favorable outcomes", "3")
            scalar("n_s", "n(S)", "Total outcomes", "6")
            assume("All outcomes in S are equally likely.")
            s("Divide favorable by total", "Compute n(A) / n(S).", "P(A) = 3 / 6 = 0.5", res = "0.5")
            outScalar("p_a", "Probability P(A)", "P(A)", 0.5, "0.5 (50%)")
        }
        example(
            id = "ex_prob_complement",
            formulaId = "prob_complement",
            title = "Probability of no rain tomorrow",
            problem = "If the chance of rain tomorrow is 0.35, what is the probability that it does not rain?",
            finalAnswer = "P(A') = 0.65 (65%)",
            interpretation = "An event and its complement always sum to 1."
        ) {
            scalar("p_a", "P(A)", "Rain probability", "0.35")
            s("Subtract from 1", "Compute 1 - P(A).", "P(A') = 1 - 0.35 = 0.65", res = "0.65")
            outScalar("p_not_a", "Complement P(A')", "P(A')", 0.65, "0.65")
        }
        example(
            id = "ex_prob_addition",
            formulaId = "prob_addition",
            title = "Union of two overlapping events",
            problem = "In a club, P(Music) = 0.5, P(Sports) = 0.4, and P(Both) = 0.2. Find the probability of Music or Sports.",
            finalAnswer = "P(A ∪ B) = 0.7 (70%)",
            interpretation = "70% of members participate in at least one of the two activities."
        ) {
            scalar("p_a", "P(A)", "P(Music)", "0.5")
            scalar("p_b", "P(B)", "P(Sports)", "0.4")
            scalar("p_a_intersect_b", "P(A∩B)", "P(Both)", "0.2")
            assume("Fréchet bounds require max(0, P(A)+P(B)-1) ≤ P(A∩B) ≤ min(P(A), P(B)).")
            s("Apply inclusion-exclusion", "Subtract the overlap so it is not counted twice.", "P(A∪B) = 0.5 + 0.4 - 0.2 = 0.7", res = "0.7")
            outScalar("p_a_union_b", "Union P(A ∪ B)", "P(A∪B)", 0.7, "0.7")
        }
        example(
            id = "ex_prob_conditional",
            formulaId = "prob_conditional",
            title = "Conditional probability P(A | B)",
            problem = "Suppose P(A ∩ B) = 0.15 and P(B) = 0.5. Find P(A | B).",
            finalAnswer = "P(A | B) = 0.3 (30%)",
            interpretation = "Knowing B occurred narrows the probability of A to 30%."
        ) {
            scalar("p_a_intersect_b", "P(A∩B)", "Joint probability", "0.15")
            scalar("p_b", "P(B)", "Conditioning probability", "0.5")
            assume("P(B) > 0 and P(A∩B) ≤ P(B).")
            s("Restrict sample space to B", "Divide joint probability by P(B).", "P(A|B) = 0.15 / 0.5 = 0.3", res = "0.3")
            outScalar("p_a_given_b", "Conditional P(A|B)", "P(A|B)", 0.3, "0.3")
        }
        example(
            id = "ex_prob_bayes",
            formulaId = "prob_bayes",
            title = "Diagnostic test posterior probability",
            problem = "A rare condition affects 2% of people (P(A) = 0.02). A test detects it with 90% sensitivity (P(B|A) = 0.90), and 6.8% of all people test positive (P(B) = 0.068). Find the chance a positive test is truly positive.",
            difficulty = ADVANCED,
            finalAnswer = "P(A | B) ≈ 26.47%",
            interpretation = "Because the base rate is low (2%), most positive results are false positives."
        ) {
            scalar("p_b_given_a", "P(B|A)", "Sensitivity", "0.9")
            scalar("p_a", "P(A)", "Prior prevalence", "0.02")
            scalar("p_b", "P(B)", "Positive test rate", "0.068")
            assume("P(B) > 0 and P(B|A)·P(A) ≤ P(B).")
            s("Compute joint true-positive rate", "Multiply P(B|A) × P(A).", "0.90 × 0.02 = 0.018", res = "0.018")
            s("Divide by total evidence P(B)", "Apply Bayes' theorem.", "P(A|B) = 0.018 / 0.068 ≈ 0.2647", res = "0.2647")
            outScalar("p_a_given_b", "Posterior P(A|B)", "P(A|B)", 0.2647058823529412, "≈ 0.2647 (26.5%)", absTol = 1e-4)
        }
        example(
            id = "ex_prob_perm",
            formulaId = "prob_permutations",
            title = "Arranging 3 medals among 5 runners",
            problem = "In how many ordered ways can gold, silver, and bronze medals be awarded to 5 runners?",
            finalAnswer = "P(5, 3) = 60",
            interpretation = "There are 60 distinct podium finishes."
        ) {
            scalar("count_n", "n", "Total runners", "5")
            scalar("count_r", "r", "Medal positions", "3")
            s("Order matters for P(n, r)", "Compute 5! / (5 - 3)! = 5 × 4 × 3.", "P(5, 3) = 60", res = "60")
            outInt("perm_out", "Permutations P(n, r)", "P(n,r)", 60)
        }
        example(
            id = "ex_prob_comb",
            formulaId = "prob_combinations",
            title = "Choosing 3 committee members from 5",
            problem = "In how many ways can a 3-person committee be selected from 5 volunteers if order does not matter?",
            finalAnswer = "C(5, 3) = 10",
            interpretation = "Combinations are smaller than permutations by a factor of r!."
        ) {
            scalar("count_n", "n", "Total volunteers", "5")
            scalar("count_r", "r", "Committee size", "3")
            s("Divide permutations by r!", "Remove duplicate orderings (3! = 6).", "C(5, 3) = 60 / 6 = 10", res = "10")
            outInt("comb_out", "Combinations C(n, r)", "C(n,r)", 10)
        }
        example(
            id = "ex_prob_expected_val",
            formulaId = "prob_expected_value",
            title = "Expected value & variance of a game",
            problem = "A discrete random variable X takes values 1, 2, 5 with probabilities 0.2, 0.5, 0.3. Find E[X] and Var(X).",
            difficulty = INTERMEDIATE,
            finalAnswer = "E[X] = 2.7, Var(X) = 2.41",
            interpretation = "Over many independent plays, the long-run average payout approaches 2.7."
        ) {
            given("outcomes_x", "xᵢ", "Outcomes", "1, 2, 5")
            given("probs_p", "pᵢ", "Probabilities", "0.2, 0.5, 0.3")
            pairedIn("xp_pairs", "1" to "0.2", "2" to "0.5", "5" to "0.3")
            assume("Probabilities must be in [0, 1] and sum to 1.")
            s("Verify Σpᵢ = 1", "Sum probabilities.", "0.2 + 0.5 + 0.3 = 1.0")
            s("Compute E[X] = Σ xᵢ · pᵢ", "Multiply each outcome by its probability.", "1(0.2) + 2(0.5) + 5(0.3) = 0.2 + 1.0 + 1.5 = 2.7", res = "2.7")
            s("Compute Var(X) = Σ(xᵢ - μ)² pᵢ", "Sum probability-weighted squared deviations.", "(-1.7)²(0.2) + (-0.7)²(0.5) + (2.3)²(0.3) = 2.41", res = "2.41")
            outScalar("expected_x", "Expected Value E[X]", "E[X]", 2.7, "2.7")
            outScalar("var_x", "Variance Var(X)", "Var(X)", 2.41, "2.41", absTol = 1e-4)
        }
        example(
            id = "ex_prob_binomial",
            formulaId = "prob_binomial_dist",
            title = "Exact probability of 2 successes in 5 trials",
            problem = "Each shot has a 40% chance of scoring (p = 0.4). In 5 independent shots, find P(X = 2), the mean, and the variance.",
            difficulty = INTERMEDIATE,
            finalAnswer = "P(X = 2) = 0.3456 (μ = 2, σ² = 1.2)",
            interpretation = "About a 34.6% chance of making exactly 2 out of 5 shots."
        ) {
            scalar("trials_n", "n", "Trials", "5")
            scalar("successes_k", "k", "Successes", "2")
            scalar("prob_p", "p", "Success probability", "0.4")
            s("Count arrangements C(5, 2)", "Number of ways to place 2 successes in 5 slots.", "C(5, 2) = 10", res = "10")
            s("Multiply probabilities", "Compute 10 × (0.4)² × (0.6)³.", "10 × 0.16 × 0.216 = 0.3456", res = "0.3456")
            s("Compute mean and variance", "Use μ = np and σ² = np(1 - p).", "μ = 2.0,  σ² = 1.2")
            outScalar("pmf_out", "Probability P(X = k)", "P(X=k)", 0.3456, "0.3456 (34.56%)", absTol = 1e-5)
            outScalar("mean_out", "Mean (n·p)", "μ", 2.0, "2")
            outScalar("var_out", "Variance (n·p·(1-p))", "σ²", 1.2, "1.2")
        }
        example(
            id = "ex_prob_poisson",
            formulaId = "prob_poisson_dist",
            title = "Probability of 2 calls when λ = 3",
            problem = "A helpdesk receives an average of λ = 3 calls per minute. Find the probability of receiving exactly 2 calls in one minute.",
            difficulty = INTERMEDIATE,
            finalAnswer = "P(X = 2) ≈ 0.2240 (22.4%)",
            interpretation = "Poisson models rare, independent counts arriving at a constant average rate."
        ) {
            scalar("lambda", "λ", "Mean rate", "3")
            scalar("events_k", "k", "Event count", "2")
            s("Apply P(X = k) = e⁻λ · λᵏ / k!", "Substitute λ = 3 and k = 2.", "e⁻³ × 3² / 2! = 4.5 × e⁻³")
            s("Evaluate numerically", "Multiply 4.5 × 0.049787.", "P(X = 2) ≈ 0.2240", res = "0.2240")
            outScalar("pmf_out", "Probability P(X = k)", "P(X=k)", 0.22404180765538775, "≈ 0.2240 (22.4%)", absTol = 1e-4)
        }
        example(
            id = "ex_fin_simple",
            formulaId = "fin_simple_interest",
            title = "Simple interest on $1,000 at 5% for 3 yrs",
            problem = "Calculate the simple interest and total amount for $1,000 invested at 5% annual rate for 3 years.",
            finalAnswer = "I = 150, A = 1,150",
            interpretation = "Interest grows linearly by $50 every year."
        ) {
            scalar("principal_p", "P", "Principal", "1000")
            scalar("rate_r_pct", "r", "Annual rate", "5", unit = "%")
            scalar("time_t", "t", "Time", "3", unit = "yr")
            s("Compute interest I = P·(r/100)·t", "Multiply 1000 × 0.05 × 3.", "I = 150", res = "150")
            s("Add principal", "Total amount A = P + I.", "A = 1000 + 150 = 1150", res = "1150")
            outScalar("interest_i", "Simple Interest", "I", 150.0, "150")
            outScalar("amount_a", "Total Amount", "A", 1150.0, "1150")
        }
        example(
            id = "ex_fin_compound",
            formulaId = "fin_compound_interest",
            title = "Quarterly compounding at 6% for 2 yrs",
            problem = "Find the final balance and compound interest when $1,000 is invested at 6% compounded quarterly (n = 4) for 2 years.",
            difficulty = INTERMEDIATE,
            finalAnswer = "A ≈ 1,126.49 (CI ≈ 126.49)",
            interpretation = "Compounding earns $6.49 more than simple interest ($120) over 2 years."
        ) {
            scalar("principal_p", "P", "Principal", "1000")
            scalar("rate_r_pct", "r", "Annual rate", "6", unit = "%")
            scalar("periods_n", "n", "Compounds/year", "4")
            scalar("time_t", "t", "Years", "2", unit = "yr")
            s("Rate per quarter & total periods", "Compute r/n and n·t.", "0.06 / 4 = 0.015,   n·t = 8 periods")
            s("Evaluate A = P(1 + r/n)^(nt)", "Compute 1000 × (1.015)⁸.", "A ≈ 1126.49,  CI ≈ 126.49")
            outScalar("amount_a", "Final Amount", "A", 1126.4925865953062, "≈ 1,126.49", absTol = 1e-2)
            outScalar("interest_ci", "Compound Interest", "CI", 126.4925865953062, "≈ 126.49", absTol = 1e-2)
        }
        example(
            id = "ex_fin_continuous",
            formulaId = "fin_continuous_compound",
            title = "Continuous compounding at 5% for 3 yrs",
            problem = "Calculate the accumulated value of $1,000 compounded continuously at 5% per year for 3 years.",
            difficulty = INTERMEDIATE,
            finalAnswer = "A ≈ 1,161.83",
            interpretation = "Continuous compounding represents the theoretical maximum compounding frequency."
        ) {
            scalar("principal_p", "P", "Principal", "1000")
            scalar("rate_r_pct", "r", "Annual rate", "5", unit = "%")
            scalar("time_t", "t", "Years", "3", unit = "yr")
            s("Compute exponent r·t", "Multiply 0.05 × 3.", "r·t = 0.15", res = "0.15")
            s("Multiply by e⁰·¹⁵", "Evaluate 1000 × 1.161834.", "A ≈ 1161.83", res = "1161.8342")
            outScalar("amount_a", "Accumulated Amount", "A", 1161.834242728283, "≈ 1,161.83", absTol = 1e-2)
        }
        example(
            id = "ex_fin_profit_loss",
            formulaId = "fin_profit_loss_pct",
            title = "25% profit on resale",
            problem = "A jacket bought for $80 is sold for $100. Find the profit percentage and net profit.",
            finalAnswer = "25% profit ($20 net)",
            interpretation = "Profit % is measured against cost price (CP), unlike gross margin which uses revenue."
        ) {
            scalar("selling_price", "SP", "Selling price", "100")
            scalar("cost_price", "CP", "Cost price", "80")
            s("Find net profit", "Compute SP - CP.", "100 - 80 = 20", res = "20")
            s("Divide by CP and scale", "Compute (20 / 80) × 100.", "Profit% = 25%", res = "25", unit = "%")
            outScalar("profit_pct", "Profit / Loss %", "Profit%", 25.0, "25%", unit = "%")
            outScalar("profit_abs", "Net Profit / Loss", "SP-CP", 20.0, "20")
        }
        example(
            id = "ex_fin_gross_margin",
            formulaId = "fin_gross_margin",
            title = "Gross margin on $200 revenue",
            problem = "A product generates $200 in revenue and costs $120 to produce. Find gross margin % and gross profit.",
            finalAnswer = "Margin = 40% (profit = 80)",
            interpretation = "Forty cents of every dollar of revenue remains after covering direct product cost."
        ) {
            scalar("revenue", "Rev", "Revenue", "200")
            scalar("cost", "Cost", "Cost of goods", "120")
            s("Find gross profit", "Revenue minus cost.", "200 - 120 = 80", res = "80")
            s("Divide by revenue", "Compute (80 / 200) × 100.", "Margin% = 40%", res = "40", unit = "%")
            outScalar("margin_pct", "Gross Margin %", "Margin%", 40.0, "40%", unit = "%")
            outScalar("gross_profit", "Gross Profit", "Profit", 80.0, "80")
        }
        example(
            id = "ex_fin_discount",
            formulaId = "fin_discount",
            title = "20% off a $150 item",
            problem = "A pair of headphones priced at $150 is on sale for 20% off. Find the sale price and discount amount.",
            finalAnswer = "Sale = 120 (saved 30)",
            interpretation = "Paying 100% - 20% = 80% of $150 directly yields $120."
        ) {
            scalar("marked_price", "MP", "Marked price", "150")
            scalar("discount_pct", "d", "Discount", "20", unit = "%")
            s("Calculate discount amount", "Multiply 150 × 0.20.", "Discount = 30", res = "30")
            s("Subtract from marked price", "Compute 150 - 30.", "Sale price = 120", res = "120")
            outScalar("sale_price", "Sale Price", "Sale", 120.0, "120")
            outScalar("discount_amt", "Discount Amount", "Disc", 30.0, "30")
        }
        example(
            id = "ex_fin_cagr",
            formulaId = "fin_cagr",
            title = "3-year compound annual growth rate",
            problem = "An investment grows from $1,000 to $1,331 over 3 years. Find its CAGR.",
            difficulty = INTERMEDIATE,
            finalAnswer = "CAGR = 10%",
            interpretation = "A steady 10% annual return turns $1,000 into $1,331 in exactly 3 years."
        ) {
            scalar("ending_val", "EV", "Ending value", "1331")
            scalar("beginning_val", "BV", "Beginning value", "1000")
            scalar("years_n", "n", "Years", "3")
            s("Compute growth ratio EV / BV", "Divide 1331 by 1000.", "1.331", res = "1.331")
            s("Take cube root and subtract 1", "Note 1.1³ = 1.331.", "(1.331)^(1/3) - 1 = 0.10 = 10%", res = "10", unit = "%")
            outScalar("cagr_pct", "CAGR", "CAGR", 10.0, "10%", unit = "%", absTol = 1e-4)
        }
        example(
            id = "ex_fin_emi_std",
            formulaId = "fin_emi",
            title = "12-month loan at 1% per month",
            problem = "A $10,000 loan carries a periodic interest rate of 1% per month over 12 monthly installments. Calculate the EMI, total paid, and total interest.",
            difficulty = ADVANCED,
            finalAnswer = "EMI ≈ 888.49 / mo (interest ≈ 661.85)",
            interpretation = "Each equal monthly payment covers both interest on the remaining balance and principal repayment."
        ) {
            scalar("principal_p", "P", "Loan principal", "10000")
            scalar("rate_r_pct", "r", "Monthly rate", "1", unit = "%")
            scalar("periods_n", "n", "Installments", "12")
            s("Convert periodic rate to decimal", "1% = 0.01.", "r = 0.01")
            s("Evaluate (1 + r)ⁿ", "Compute (1.01)¹².", "(1.01)¹² ≈ 1.126825", res = "1.126825")
            s("Compute EMI", "P · r · (1+r)ⁿ / ((1+r)ⁿ - 1).", "EMI ≈ 888.49;  Total ≈ 10,661.85;  Interest ≈ 661.85")
            outScalar("emi_out", "Periodic Payment (EMI)", "EMI", 888.4878867834168, "≈ 888.49", absTol = 1e-2)
            outScalar("total_paid", "Total Amount Paid", "Total", 10661.854641401002, "≈ 10,661.85", absTol = 1e-1)
            outScalar("total_interest", "Total Interest Paid", "Interest", 661.8546414010016, "≈ 661.85", absTol = 1e-1)
        }
        example(
            id = "ex_fin_emi_zero",
            formulaId = "fin_emi",
            title = "0% interest installment plan",
            problem = "A $1,200 purchase is split into 12 equal monthly payments at 0% interest. Find the monthly payment.",
            finalAnswer = "EMI = 100 / mo (0 interest)",
            interpretation = "No extra interest is charged, so total paid equals the exact principal."
        ) {
            scalar("principal_p", "P", "Principal", "1200")
            scalar("rate_r_pct", "r", "Monthly rate", "0", unit = "%")
            scalar("periods_n", "n", "Installments", "12")
            assume("When r = 0%, EMI simplifies directly to P / n.")
            s("Apply zero-interest case", "Divide principal equally by n.", "EMI = 1200 / 12 = 100", res = "100")
            outScalar("emi_out", "Periodic Payment (EMI)", "EMI", 100.0, "100")
            outScalar("total_paid", "Total Amount Paid", "Total", 1200.0, "1200")
            outScalar("total_interest", "Total Interest Paid", "Interest", 0.0, "0")
        }
        example(
            id = "ex_fin_pv",
            formulaId = "fin_present_value",
            title = "Present value of $1,210 in 2 years",
            problem = "How much should you invest today at 10% per period to receive $1,210 after 2 periods?",
            finalAnswer = "PV = 1,000",
            interpretation = "$1,000 today is financially equivalent to $1,210 two periods from now at 10%."
        ) {
            scalar("fv_in", "FV", "Future value", "1210")
            scalar("rate_r_pct", "r", "Discount rate", "10", unit = "%")
            scalar("periods_n", "n", "Periods", "2")
            s("Compute discount factor (1 + r)ⁿ", "Use r = 0.10 and n = 2.", "(1.10)² = 1.21", res = "1.21")
            s("Divide FV by discount factor", "Evaluate 1210 / 1.21.", "PV = 1000", res = "1000")
            outScalar("pv_out", "Present Value", "PV", 1000.0, "1,000", absTol = 1e-4)
        }
        example(
            id = "ex_phys_kin_v",
            formulaId = "phys_kinematics_v",
            title = "Final velocity after constant acceleration",
            problem = "A car starts at 10 m/s and accelerates at 2 m/s² for 5 s. Find its final velocity.",
            finalAnswer = "v = 20 m/s",
            interpretation = "Speed doubles from 10 m/s to 20 m/s in 5 seconds."
        ) {
            scalar("vel_v0", "v₀", "Initial velocity", "10", unit = "m/s")
            scalar("accel_a", "a", "Acceleration", "2", unit = "m/s²")
            scalar("time_t", "t", "Time", "5", unit = "s")
            s("Compute velocity change a·t", "Multiply 2 × 5.", "a·t = 10 m/s", res = "10", unit = "m/s")
            s("Add initial velocity", "Evaluate 10 + 10.", "v = 20 m/s", res = "20", unit = "m/s")
            outScalar("vel_v", "Final Velocity", "v", 20.0, "20 m/s", unit = "m/s")
        }
        example(
            id = "ex_phys_kin_s",
            formulaId = "phys_kinematics",
            title = "Displacement during acceleration",
            problem = "A cyclist moving at 4 m/s accelerates at 2 m/s² for 3 s. How far does the cyclist travel?",
            finalAnswer = "s = 21 m",
            interpretation = "Assumes uniform straight-line acceleration over the entire 3 s interval."
        ) {
            scalar("vel_v0", "v₀", "Initial velocity", "4", unit = "m/s")
            scalar("accel_a", "a", "Acceleration", "2", unit = "m/s²")
            scalar("time_t", "t", "Time", "3", unit = "s")
            s("Compute v₀·t term", "Constant-velocity portion.", "4 × 3 = 12 m", res = "12", unit = "m")
            s("Compute ½a·t² term", "Extra distance due to acceleration.", "0.5 × 2 × 9 = 9 m", res = "9", unit = "m")
            s("Sum both terms", "Total displacement.", "s = 12 + 9 = 21 m", res = "21", unit = "m")
            outScalar("disp_s", "Displacement", "s", 21.0, "21 m", unit = "m")
        }
        example(
            id = "ex_phys_kin_v2",
            formulaId = "phys_kinematics_v2",
            title = "Speed after falling 5 m (± branches)",
            problem = "An object dropped from rest (v₀ = 0) accelerates at 9.8 m/s² over a displacement of 5 m. Find the final velocity branches.",
            difficulty = INTERMEDIATE,
            finalAnswer = "v ≈ ±9.90 m/s",
            interpretation = "Both +9.90 and -9.90 square to 98; choose the sign matching your chosen coordinate axis."
        ) {
            scalar("vel_v0", "v₀", "Initial velocity", "0", unit = "m/s")
            scalar("accel_a", "a", "Acceleration", "9.8", unit = "m/s²")
            scalar("disp_s", "s", "Displacement", "5", unit = "m")
            s("Evaluate v² = v₀² + 2as", "Substitute values.", "v² = 0 + 2(9.8)(5) = 98", res = "98", unit = "m²/s²")
            s("Take both square-root branches", "Direction determines the sign.", "v = ±√98 ≈ ±9.8995 m/s")
            outExact("vel_v", "Final Velocity (± branches)", "v", SolverValue.RootSet("±√(v₀² + 2as)", listOf(SolverValue.Scalar(9.899494936611665), SolverValue.Scalar(-9.899494936611665))), "±9.8995 m/s", unit = "m/s", absTol = 1e-4)
        }
        example(
            id = "ex_phys_newton2",
            formulaId = "phys_newton2",
            title = "Net force to accelerate a 10 kg crate",
            problem = "What net force is required to accelerate a 10 kg crate at 3 m/s²?",
            finalAnswer = "F = 30 N",
            interpretation = "One newton equals 1 kg·m/s²."
        ) {
            scalar("mass_m", "m", "Mass", "10", unit = "kg")
            scalar("accel_a", "a", "Acceleration", "3", unit = "m/s²")
            s("Apply F = m · a", "Multiply mass by acceleration.", "F = 10 × 3 = 30 N", res = "30", unit = "N")
            outScalar("force_f", "Net Force", "F", 30.0, "30 N", unit = "N")
        }
        example(
            id = "ex_phys_momentum",
            formulaId = "phys_momentum",
            title = "Linear momentum of a bowling ball",
            problem = "A 5 kg ball rolls at 4 m/s. Find its linear momentum.",
            finalAnswer = "p = 20 kg·m/s",
            interpretation = "Momentum is conserved in closed systems with no external net force."
        ) {
            scalar("mass_m", "m", "Mass", "5", unit = "kg")
            scalar("vel_v", "v", "Velocity", "4", unit = "m/s")
            s("Multiply m · v", "Evaluate 5 × 4.", "p = 20 kg·m/s", res = "20", unit = "kg·m/s")
            outScalar("momentum_p", "Linear Momentum", "p", 20.0, "20 kg·m/s", unit = "kg·m/s")
        }
        example(
            id = "ex_phys_work",
            formulaId = "phys_work",
            title = "Work done pulling at a 60° angle",
            problem = "A 20 N force pulls a sled 5 m along level ground at a 60° angle above horizontal. Calculate the work done.",
            difficulty = INTERMEDIATE,
            finalAnswer = "W = 50 J",
            interpretation = "Only the force component parallel to displacement performs mechanical work."
        ) {
            scalar("force_f", "F", "Force", "20", unit = "N")
            scalar("disp_d", "d", "Displacement", "5", unit = "m")
            scalar("angle_theta", "θ", "Angle", "60", unit = "°")
            s("Find horizontal component", "cos(60°) = 0.5.", "cos(60°) = 0.5", res = "0.5")
            s("Multiply F · d · cos(θ)", "Compute 20 × 5 × 0.5.", "W = 50 J", res = "50", unit = "J")
            outScalar("work_w", "Mechanical Work", "W", 50.0, "50 J", unit = "J")
        }
        example(
            id = "ex_phys_kinetic",
            formulaId = "phys_kinetic",
            title = "Kinetic energy of a 2 kg object at 6 m/s",
            problem = "Compute the kinetic energy of a 2 kg cart moving at 6 m/s.",
            finalAnswer = "KE = 36 J",
            interpretation = "Doubling speed quadruples kinetic energy because of the v² term."
        ) {
            scalar("mass_m", "m", "Mass", "2", unit = "kg")
            scalar("speed_v", "v", "Speed", "6", unit = "m/s")
            s("Square the speed", "Compute 6².", "6² = 36 m²/s²", res = "36")
            s("Multiply by ½m", "Compute 0.5 × 2 × 36.", "KE = 36 J", res = "36", unit = "J")
            outScalar("kinetic_e", "Kinetic Energy", "KE", 36.0, "36 J", unit = "J")
        }
        example(
            id = "ex_phys_potential",
            formulaId = "phys_potential",
            title = "Gravitational potential energy at 5 m",
            problem = "A 2 kg book is lifted 5 m above the floor on Earth (g = 9.80665 m/s²). Find its potential energy.",
            finalAnswer = "PE ≈ 98.07 J",
            interpretation = "In free fall without air drag, this converts into 98.07 J of kinetic energy."
        ) {
            scalar("mass_m", "m", "Mass", "2", unit = "kg")
            scalar("const_g", "g", "Gravity", "9.80665", unit = "m/s²")
            scalar("height_h", "h", "Height", "5", unit = "m")
            s("Apply PE = m · g · h", "Multiply 2 × 9.80665 × 5.", "PE = 98.0665 J", res = "98.0665", unit = "J")
            outScalar("potential_e", "Potential Energy", "PE", 98.0665, "≈ 98.07 J", unit = "J", absTol = 1e-3)
        }
        example(
            id = "ex_phys_power_wt",
            formulaId = "phys_power",
            modeId = "work_over_time",
            title = "Power from work and time (P = W / t)",
            problem = "A motor performs 600 J of work in 12 seconds. Calculate its average power output.",
            finalAnswer = "P = 50 W",
            interpretation = "The motor transfers energy at 50 joules per second."
        ) {
            scalar("work_w", "W", "Work done", "600", unit = "J")
            scalar("time_t", "t", "Time", "12", unit = "s")
            s("Divide work by time", "1 W = 1 J/s.", "P = 600 / 12 = 50 W", res = "50", unit = "W")
            outScalar("power_p", "Mechanical Power", "P", 50.0, "50 W", unit = "W")
        }
        example(
            id = "ex_phys_power_fv",
            formulaId = "phys_power",
            modeId = "force_times_velocity",
            title = "Power from force and speed (P = F · v)",
            problem = "A tractor exerts a steady 400 N force while moving at 5 m/s. Find the power delivered.",
            finalAnswer = "P = 2,000 W (2 kW)",
            interpretation = "Equivalent to performing 2,000 J of work every second."
        ) {
            scalar("force_f", "F", "Force", "400", unit = "N")
            scalar("vel_v", "v", "Velocity", "5", unit = "m/s")
            s("Multiply F · v", "Evaluate 400 × 5.", "P = 2000 W (2 kW)", res = "2000", unit = "W")
            outScalar("power_p", "Mechanical Power", "P", 2000.0, "2,000 W", unit = "W")
        }
        example(
            id = "ex_phys_gravitation",
            formulaId = "phys_gravitation",
            title = "Gravitational pull between two masses",
            problem = "Calculate the gravitational attraction between a 1,000 kg mass and a 2,000 kg mass placed 2 m apart (G = 6.67430×10⁻¹¹ N·m²/kg²).",
            difficulty = ADVANCED,
            finalAnswer = "F ≈ 3.337 × 10⁻⁵ N",
            interpretation = "Gravity is very weak for everyday masses; it only dominates at planetary scales."
        ) {
            scalar("mass_m1", "m₁", "Mass 1", "1000", unit = "kg")
            scalar("mass_m2", "m₂", "Mass 2", "2000", unit = "kg")
            scalar("dist_r", "r", "Separation", "2", unit = "m")
            s("Evaluate m₁·m₂ / r²", "Divide 2×10⁶ by 4.", "5 × 10⁵ kg²/m²", res = "500000")
            s("Multiply by G", "Scale by 6.67430 × 10⁻¹¹.", "F ≈ 3.33715 × 10⁻⁵ N", res = "3.33715e-5", unit = "N")
            outScalar("force_f", "Gravitational Force", "F", 3.33715e-5, "≈ 3.337 × 10⁻⁵ N", unit = "N", absTol = 1e-9, relTol = 1e-4)
        }
        example(
            id = "ex_phys_density",
            formulaId = "phys_density",
            title = "Density with g & cm³ conversion",
            problem = "A metal block has mass 500 g and volume 250 cm³. Find its density in kg/m³.",
            difficulty = INTERMEDIATE,
            finalAnswer = "ρ = 2,000 kg/m³ (2 g/cm³)",
            interpretation = "Twice as dense as liquid water (1,000 kg/m³), so the block sinks."
        ) {
            scalar("mass_m", "m", "Mass", "500", unit = "g")
            scalar("volume_v", "V", "Volume", "250", unit = "cm³")
            inUnits("mass_m" to "g", "volume_v" to "cm3")
            outUnits("density_rho" to "kg_m3")
            s("Convert to SI units", "Convert mass to kilograms and volume to cubic meters.", "500 g = 0.5 kg;  250 cm³ = 0.00025 m³")
            s("Divide mass by volume", "Compute 0.5 / 0.00025.", "ρ = 2000 kg/m³", res = "2000", unit = "kg/m³")
            outScalar("density_rho", "Density", "ρ", 2000.0, "2,000 kg/m³", unit = "kg/m³", absTol = 1e-2)
        }
        example(
            id = "ex_phys_ohm_v",
            formulaId = "phys_ohm",
            modeId = "solve_voltage",
            title = "Find voltage (V = I · R)",
            problem = "A 2 A current flows through a 6 Ω resistor. Find the voltage drop across it.",
            finalAnswer = "V = 12 V",
            interpretation = "Standard 12 V drop across the resistor."
        ) {
            scalar("current_i", "I", "Current", "2", unit = "A")
            scalar("resistance_r", "R", "Resistance", "6", unit = "Ω")
            s("Apply V = I · R", "Multiply 2 × 6.", "V = 12 V", res = "12", unit = "V")
            outScalar("voltage_v", "Voltage", "V", 12.0, "12 V", unit = "V")
        }
        example(
            id = "ex_phys_ohm_i",
            formulaId = "phys_ohm",
            modeId = "solve_current",
            title = "Find current (I = V / R)",
            problem = "A 12 V battery is connected across a 4 Ω resistor. Find the current.",
            finalAnswer = "I = 3 A",
            interpretation = "Lowering resistance increases current proportionally for fixed voltage."
        ) {
            scalar("voltage_v", "V", "Voltage", "12", unit = "V")
            scalar("resistance_r", "R", "Resistance", "4", unit = "Ω")
            s("Apply I = V / R", "Divide 12 by 4.", "I = 3 A", res = "3", unit = "A")
            outScalar("current_i", "Current", "I", 3.0, "3 A", unit = "A")
        }
        example(
            id = "ex_phys_ohm_r",
            formulaId = "phys_ohm",
            modeId = "solve_resistance",
            title = "Find resistance (R = V / I)",
            problem = "A component draws 0.5 A when connected to 9 V. What is its resistance?",
            finalAnswer = "R = 18 Ω",
            interpretation = "Assumes passive ohmic resistance (V and I share the same sign)."
        ) {
            scalar("voltage_v", "V", "Voltage", "9", unit = "V")
            scalar("current_i", "I", "Current", "0.5", unit = "A")
            s("Apply R = V / I", "Divide 9 by 0.5.", "R = 18 Ω", res = "18", unit = "Ω")
            outScalar("resistance_r", "Resistance", "R", 18.0, "18 Ω", unit = "Ω")
        }
        example(
            id = "ex_phys_epower_vi",
            formulaId = "phys_electric_power",
            modeId = "vi",
            title = "Electrical power from V and I (P = V·I)",
            problem = "A laptop charger delivers 20 V at 3 A. Calculate its power output.",
            finalAnswer = "P = 60 W",
            interpretation = "A 60 W charger supplies 60 joules of electrical energy per second."
        ) {
            scalar("voltage_v", "V", "Voltage", "20", unit = "V")
            scalar("current_i", "I", "Current", "3", unit = "A")
            s("Multiply V · I", "Evaluate 20 × 3.", "P = 60 W", res = "60", unit = "W")
            outScalar("power_p", "Electrical Power", "P", 60.0, "60 W", unit = "W")
        }
        example(
            id = "ex_phys_epower_i2r",
            formulaId = "phys_electric_power",
            modeId = "i2r",
            title = "Heating loss from I and R (P = I²·R)",
            problem = "A 2 A current passes through a 5 Ω heater coil. Find the dissipated power.",
            finalAnswer = "P = 20 W",
            interpretation = "Resistive power loss quadruples whenever current doubles."
        ) {
            scalar("current_i", "I", "Current", "2", unit = "A")
            scalar("resistance_r", "R", "Resistance", "5", unit = "Ω")
            s("Evaluate I² · R", "Compute 4 × 5.", "P = 20 W", res = "20", unit = "W")
            outScalar("power_p", "Electrical Power", "P", 20.0, "20 W", unit = "W")
        }
        example(
            id = "ex_phys_epower_v2r",
            formulaId = "phys_electric_power",
            modeId = "v2r",
            title = "Power from V and R (P = V² / R)",
            problem = "A 10 V source drives a 5 Ω load. Find the electrical power consumed.",
            finalAnswer = "P = 20 W",
            interpretation = "Consistent with P = I²R when I = V/R = 2 A."
        ) {
            scalar("voltage_v", "V", "Voltage", "10", unit = "V")
            scalar("resistance_r", "R", "Resistance", "5", unit = "Ω")
            s("Evaluate V² / R", "Compute 100 / 5.", "P = 20 W", res = "20", unit = "W")
            outScalar("power_p", "Electrical Power", "P", 20.0, "20 W", unit = "W")
        }
        example(
            id = "ex_phys_wave",
            formulaId = "phys_wave",
            title = "Speed of sound wave in air",
            problem = "A sound wave has frequency 500 Hz and wavelength 0.68 m. Calculate its wave speed.",
            finalAnswer = "v = 340 m/s",
            interpretation = "Matches the approximate speed of sound in dry air at room temperature."
        ) {
            scalar("freq_f", "f", "Frequency", "500", unit = "Hz")
            scalar("wavelength_lambda", "λ", "Wavelength", "0.68", unit = "m")
            s("Apply v = f · λ", "Multiply 500 × 0.68.", "v = 340 m/s", res = "340", unit = "m/s")
            outScalar("vel_v", "Wave Speed", "v", 340.0, "340 m/s", unit = "m/s")
        }
        example(
            id = "ex_concept_calc_power_deriv",
            formulaId = "calc_power_deriv",
            modeId = null,
            title = "Differentiate x⁴",
            problem = "Find the derivative d/dx [x⁴] using the power rule.",
            conceptual = true,
            finalAnswer = "4x³",
            interpretation = "Symbolic calculus illustration — power rule applies to all real exponents n."
        ) {
            given("n", "n", "Exponent", "4")
            s("Bring exponent down", "Multiply by n = 4 and decrease power by 1.", "4 · x^(4-1) = 4x³")
            outConcept("deriv", "Derivative", "f'(x)", "4x³")
        }
        example(
            id = "ex_concept_calc_product",
            formulaId = "calc_product_rule",
            modeId = null,
            title = "Differentiate x² · sin(x)",
            problem = "Apply the product rule to find d/dx [x² · sin(x)].",
            difficulty = INTERMEDIATE,
            conceptual = true,
            finalAnswer = "2x·sin(x) + x²·cos(x)",
            interpretation = "The derivative of a product is not simply u'·v'."
        ) {
            given("u", "u", "First factor", "x²")
            given("v", "v", "Second factor", "sin(x)")
            s("Differentiate each factor", "Find u' and v' separately.", "u' = 2x,  v' = cos(x)")
            s("Combine u'v + uv'", "Substitute into the product rule.", "2x·sin(x) + x²·cos(x)")
            outConcept("deriv", "Derivative", "d/dx", "2x·sin(x) + x²·cos(x)")
        }
        example(
            id = "ex_concept_calc_chain",
            formulaId = "calc_chain_rule",
            modeId = null,
            title = "Differentiate (3x + 1)⁵",
            problem = "Find the derivative of the composite function f(g(x)) = (3x + 1)⁵.",
            difficulty = INTERMEDIATE,
            conceptual = true,
            finalAnswer = "15(3x + 1)⁴",
            interpretation = "Always remember to multiply by the derivative of the inner function."
        ) {
            given("outer", "f(u)", "Outer function", "u⁵")
            given("inner", "g(x)", "Inner function", "3x + 1")
            s("Differentiate outer and inner", "Compute f'(u) and g'(x) separately.", "f'(u) = 5u⁴,  g'(x) = 3")
            s("Multiply f'(g(x)) · g'(x)", "Substitute u = 3x + 1.", "5(3x + 1)⁴ · 3 = 15(3x + 1)⁴")
            outConcept("deriv", "Derivative", "d/dx", "15(3x + 1)⁴")
        }
        example(
            id = "ex_concept_calc_power_int",
            formulaId = "calc_power_int",
            modeId = null,
            title = "Integrate x² dx",
            problem = "Compute the indefinite integral ∫ x² dx.",
            conceptual = true,
            finalAnswer = "x³/3 + C",
            interpretation = "Differentiating x³/3 + C recovers x², verifying the result."
        ) {
            given("n", "n", "Exponent", "2")
            s("Raise power by 1 and divide", "Apply xⁿ⁺¹ / (n + 1) + C.", "x³ / 3 + C")
            outConcept("int", "Antiderivative", "∫x²dx", "x³/3 + C")
        }
        example(
            id = "ex_concept_calc_exp_int",
            formulaId = "calc_exp_int",
            modeId = null,
            title = "Integrate e^(3x) dx",
            problem = "Compute the indefinite integral ∫ e^(3x) dx.",
            conceptual = true,
            finalAnswer = "(1/3)e^(3x) + C",
            interpretation = "The 1/3 cancels the factor of 3 produced by the chain rule when differentiating."
        ) {
            given("a", "a", "Linear coeff", "3")
            s("Divide by coeff a = 3", "Apply (1/a)·e^(ax) + C.", "(1/3)e^(3x) + C")
            outConcept("int", "Antiderivative", "∫e^(3x)dx", "(1/3)e^(3x) + C")
        }
        example(
            id = "ex_concept_calc_ftc",
            formulaId = "calc_ftc",
            modeId = null,
            title = "Definite integral ∫₀² x dx",
            problem = "Evaluate ∫₀² x dx using the Fundamental Theorem of Calculus.",
            conceptual = true,
            finalAnswer = "2",
            interpretation = "Equals the area of the right triangle of base 2 and height 2 (½ × 2 × 2 = 2)."
        ) {
            given("a", "a", "Lower limit", "0")
            given("b", "b", "Upper limit", "2")
            s("Find antiderivative F(x)", "Integrate x with respect to x.", "F(x) = x² / 2")
            s("Compute F(2) - F(0)", "Evaluate at endpoints.", "(2² / 2) - (0² / 2) = 2 - 0 = 2")
            outConcept("area", "Definite integral", "∫₀²x dx", "2")
        }
    }
}
