# CALQ Formula Library — Phase 2B Completion Verification Report

**Date:** 2026-12-19  
**Scope:** Evidence-based verification and targeted defect correction of Phase 2B (Formula Library interactive calculation engine, solvers, unit conversions, ViewModels, Compose UI, and automated tests).  
**Constraints respected:** Zero unrelated features modified (`MathEngine`, `UnitConverterEngine`, `CalculatorViewModel`, and `Phase1MicroInteractionRobolectricTest` untouched); all 139 formula IDs, 13 categories, and 38 original IDs preserved; no tests deleted, disabled, or weakened; no physical-device testing claimed.

---

## 1. Overall Verdict

### **`COMPLETE WITH DOCUMENTED LIMITATIONS`**

Phase 2B's mathematical engine, registry, all 103 executable solvers (52 Tier 1, 37 Tier 2, 14 Tier 3), 36 read-only Tier 4 entries, unit conversion layer, ViewModel lifecycle, and Jetpack Compose UI are **verified working**, with **5 verified defects found and fixed during this audit**:

1. **`phys_kinematics_v2` hardcoded `"m/s"` on `RootSet` output** (`AdvancedAndAppliedSolvers.kt:750–756`) — selecting `km/h`, `mph`, `fps`, or `kn` in the output unit menu previously ignored conversion and returned raw `m/s`. **Fixed** using `FormulaUnitSupport.fromBase` and `FormulaUnitSupport.symbolFor`.
2. **`geo_pythagorean` leg-solve overflow at extreme scale** (`GeometryAndTrigSolvers.kt:80, 95`) — `sqrt((c - b) * (c + b))` overflowed at `c = 5e200, b = 3e200`. **Fixed** to `sqrt(c - b) * sqrt(c + b)`.
3. **`trig_law_cosines` (`sss_find_angle`) overflow at extreme scale** (`GeometryAndTrigSolvers.kt:646–656`) — `a² + b² - c²` overflowed at `1e200`. **Fixed** by scaling by `maxSide`.
4. **`arith_weighted_avg` silent overflow to `0.0`** (`CoreMathSolvers.kt:320`) — weights `[1e308, 1e308]` caused `sumW = Infinity`, yielding `0.0`. **Fixed** with `FormulaMathHelpers.ensureFinite(sumW, "Sum of weights")`.
5. **`men_frustum_volume` missing warning for `r > R`** (`GeometryAndTrigSolvers.kt:509–512`) — catalog defines `0 ≤ r ≤ R`; added an explicit warning noting the formula's symmetry when `r > R`.

**Documented limitations preventing a clean `VERIFIED COMPLETE` verdict:**
- Full `./gradlew :app:testDebugUnitTest` finishes **204/205 PASSED, 1 FAILED** due to a pre-existing teardown race in `Phase1MicroInteractionRobolectricTest` + `CalculatorViewModel.onEquals` async Room write (unrelated to Phase 2B; detailed in Section 8).
- `FormulaEntry.calculationSpec` remains `null` on all 139 catalogue entries; executable `FormulaCalculationSpec` objects live exclusively inside `FormulaSolverRegistry` (clean separation of concerns, documented accurately in Section 3).
- No physical-device or Streaming Emulator manual verification was performed in this environment (JVM unit tests and Robolectric Compose tests only).
- Release Kotlin compilation (`:app:compileReleaseKotlin`) passed, but signed `:app:assembleRelease` packaging was not run.

---

## 2. Complete 103-Formula Verification Matrix

All 103 executable solvers were audited individually across `CoreMathSolvers.kt` (25), `GeometryAndTrigSolvers.kt` (36), and `AdvancedAndAppliedSolvers.kt` (42). Every formula ID, mode ID, required input, output variable ID, domain rule, unit dimension, and known-value assertion resolves cleanly against `FormulaCatalog` (verified by `FormulaSolverEngineTest.registryMatchesCatalogWithZeroErrorsAndExactTierCounts`, `allSolverOutputsAndInputsResolveToCatalogVariableIds`, and the three category test suites).

### A. Core Math — 25 Executable Formulas (`CoreMathSolvers.kt`)

| # | Formula ID | Tier | Modes (`modeId`) | Inputs | Outputs | Domain / Special Handling | Unit Support | Test Verified |
|---|---|---|---|---|---|---|---|---|
| 1 | `arith_percentage` | T1 | `solve_percent`, `solve_part`, `solve_whole` | `part`, `whole`, `percent_p` | `percent_p` / `part` / `whole` | `whole ≠ 0`, `percent_p ≠ 0` | `%` | Known values (all 3 modes) + zero-denom |
| 2 | `arith_percent_change` | T1 | `default` | `new_val`, `old_val` | `percent_change` | `old_val ≠ 0`; denominator uses `|Old|` | `%` | Known value + zero-denom |
| 3 | `arith_percent_error` | T1 | `default` | `approx_val`, `exact_val` | `percent_error` | `exact_val ≠ 0` | `%` | Known value + `1e-20` denom + zero-denom |
| 4 | `arith_unit_rate` | T1 | `default` | `quantity_q`, `base_t` | `rate_r` | `base_t ≠ 0` | None | Known value + `1e-20` denom + zero-denom |
| 5 | `arith_average_speed` | T1 | `default` | `v1`, `v2` | `v_avg` | `v1 > 0`, `v2 > 0`; harmonic `2/(1/v1+1/v2)` | `SPEED` | Known value + `v1 = 0` rejected |
| 6 | `arith_weighted_avg` | T3 | `default` | `weighted_pairs` (`values_x`, `weights_w`) | `weighted_mean` | `wᵢ ≥ 0`, `Σwᵢ > 0`, finite `Σwᵢ` (**fixed**) | None | Known value + `1e308` overflow |
| 7 | `arith_lcm_gcd` | T2 | `default` | `int_a`, `int_b` (pos int) | `gcd_out`, `lcm_out`, `product_out` | Exact `BigInteger` Euclidean GCD/LCM | None | Known values (12, 18) |
| 8 | `alg_quadratic` | T2 | `default` | `coeff_a`, `coeff_b`, `coeff_c` | `roots_x`, `discriminant` | Citardauq cancellation-safe; `a=0` linear; `a=b=0` error; complex conjugate | None | Real, complex, linear, degenerate, `b²>>4ac` |
| 9 | `alg_discriminant` | T1 | `default` | `coeff_a`, `coeff_b`, `coeff_c` | `delta`, `root_nature` | `a ≠ 0` | None | Known value + `a=0` rejected |
| 10 | `alg_vieta` | T2 | `default` | `coeff_a`, `coeff_b`, `coeff_c` | `root_sum`, `root_product` | `a ≠ 0`; notes complex roots when `Δ < 0` | None | Known values |
| 11 | `alg_radical_rule` | T2 | `default` | `base_a`, `exp_m` (int), `root_n` (pos int) | `radical_result` | GCD reduction, odd-root negative base, `0^0`/`0^(-m)`/`(-a)^(1/2k)` errors | None | `(-8)^(2/3)`, `(-8)^(2/6)`, `(-8)^(-1/3)`, errors |
| 12 | `alg_det_2x2` | T1 | `default` | `mat_a`, `mat_b`, `mat_c`, `mat_d` | `det_out` | Notes singular when `det = 0` | None | Known value (-14) |
| 13 | `alg_cramer_2x2` | T2 | `default` | `sys_a`, `sys_b`, `sys_e`, `sys_c`, `sys_d`, `sys_f` | `sol_x`, `sol_y`, `det_out` | Distinguishes coincident vs parallel lines at `det = 0` | None | Known value + singular + parallel + UI test |
| 14 | `alg_log_base` | T1 | `default` | `log_x`, `log_b` | `log_y` | `x > 0`, `b > 0`, `b ≠ 1`, `|b-1| ≥ 1e-14` | None | Known value + `b=1` + `x<0` |
| 15 | `log_exp_growth` | T1 | `default` | `n_0`, `rate_k`, `time_t` | `n_t` | `n_0 > 0`, `t ≥ 0`, `k·t > 709` → `OverflowError` | None | Known value + `exp(800)` overflow |
| 16 | `log_half_life` | T1 | `default` | `n_0`, `elapsed_t`, `half_life_T` | `n_t` | `n_0 > 0`, `t ≥ 0`, `T > 0` | `TIME` | Known value |
| 17 | `seq_arith_nth` | T1 | `default` | `term_a1`, `count_n` (pos int), `diff_d` | `term_an` | `n ≥ 1` | None | Known value |
| 18 | `alg_arith_series` | T1 | `from_last_term`, `from_difference` | `count_n`, `term_a1`, `term_an` / `diff_d` | `sum_sn` | `n ≥ 1` | None | Both modes verified (55) |
| 19 | `seq_geom_nth` | T1 | `default` | `term_a1`, `ratio_r`, `count_n` | `term_an` | `n = 1` returns `a1` directly (handles `r=0`) | None | Known value |
| 20 | `alg_geom_series` | T2 | `default` | `term_a1`, `ratio_r`, `count_n` | `sum_sn` | `r=1` → `n·a1`; `|r-1|<1e-4` uses `expm1`/`log1p` | None | `r=1` and `r=2` verified |
| 21 | `seq_geom_infinite` | T2 | `default` | `term_a1`, `ratio_r` | `sum_inf` | `|r| < 1` strictly | None | Known value + `r=1` + `r=-1` errors |
| 22 | `seq_harmonic_mean` | T1 | `default` | `num_a`, `num_b` | `harmonic_h` | `a ≠ 0`, `b ≠ 0`, `a + b ≠ 0` | None | Known value (4.8) + `a=-b` error |
| 23 | `seq_sum_natural` | T1 | `default` | `count_n` (pos int) | `sum_out` | Exact `BigInteger` | None | Known value (55) |
| 24 | `seq_sum_squares` | T1 | `default` | `count_n` (pos int) | `sum_out` | Exact `BigInteger` | None | Known value (385) |
| 25 | `seq_sum_cubes` | T2 | `default` | `count_n` (pos int) | `sum_out` | Exact `BigInteger` (no `Long` overflow) | None | `n=10` (3025) & `n=100,000` (exact 20 digits) |

### B. Geometry, Mensuration, Trigonometry & Coordinate Geometry — 36 Executable Formulas (`GeometryAndTrigSolvers.kt`)

| # | Formula ID | Tier | Modes (`modeId`) | Inputs | Outputs | Domain / Special Handling | Unit Support | Test Verified |
|---|---|---|---|---|---|---|---|---|
| 26 | `geo_pythagorean` | T2 | `solve_hypotenuse`, `solve_leg_a`, `solve_leg_b` | `leg_a`, `leg_b`, `hyp_c` | `hyp_c` / `leg_a` / `leg_b` | `safeHypot2`; `c > b`/`c > a`; `sqrt(c-b)*sqrt(c+b)` (**fixed**) | `LENGTH` | All 3 modes + `cm`/`mm`→`cm` + `5e200` + `c≤b` + UI |
| 27 | `geo_triangle_area` | T1 | `default` | `base_b`, `height_h` | `area_a` | `b, h > 0` | `LENGTH` → `AREA` | Known value (30) |
| 28 | `geo_heron` | T2 | `default` | `side_a`, `side_b`, `side_c` | `area_a`, `semi_s` | Kahan sorted Heron; triangle inequality | `LENGTH` → `AREA`, `LENGTH` | 3-4-5 + needle `(1e8,1e8,2)` + degenerate + dark UI |
| 29 | `geo_equilateral_area` | T1 | `default` | `side_a` | `area_A` | `a > 0` | `LENGTH` → `AREA` | Known value (`√3`) |
| 30 | `geo_rectangle_area` | T2 | `default` | `length_l`, `width_w` | `area_a`, `perim_p` | `l, w > 0` | `LENGTH` → `AREA`, `LENGTH` | Known value (20) |
| 31 | `geo_parallelogram_area` | T1 | `default` | `base_b`, `height_h` | `area_a` | `b, h > 0` | `LENGTH` → `AREA` | Known value (21) |
| 32 | `geo_trapezoid_area` | T1 | `default` | `base_a`, `base_b`, `height_h` | `area_a` | `a, b, h > 0` | `LENGTH` → `AREA` | Known value (25) |
| 33 | `geo_rhombus_area` | T1 | `default` | `diag_d1`, `diag_d2` | `area_a` | `d1, d2 > 0` | `LENGTH` → `AREA` | Known value (24) |
| 34 | `geo_circle_area` | T1 | `default` | `radius_r` | `area_a` | `r > 0` | `LENGTH` → `AREA` | Known value (`4π`) + UI |
| 35 | `geo_circle_circumference` | T1 | `default` | `radius_r` | `circ_c` | `r > 0` | `LENGTH` | Known value (`6π`) |
| 36 | `geo_sector_area` | T2 | `default` | `radius_r`, `angle_theta` | `area_a` | DEG/RAD toggle; warns if `θ > 360°` | `LENGTH` → `AREA`, `ANGLE` | Known value (`π` at 90°) |
| 37 | `geo_arc_length` | T2 | `default` | `radius_r`, `angle_theta` | `arc_l` | DEG/RAD toggle; warns if `θ > 360°` | `LENGTH`, `ANGLE` | Known value (`π` at `π/2` rad) |
| 38 | `geo_polygon_angles` | T1 | `default` | `sides_n` (pos int) | `sum_s`, `regular_angle` | `n ≥ 3` (`ValidationError` for `n < 3`) | `°` fixed | Known value (540°) + `n=2` error |
| 39 | `men_cube_volume_sa` | T2 | `default` | `edge_a` | `volume_v`, `surface_sa` | `a > 0` | `LENGTH` → `VOLUME`, `AREA` | Known value (27) + `100 cm`→`1000 l` |
| 40 | `men_cuboid_volume_sa` | T2 | `default` | `length_l`, `width_w`, `height_h` | `volume_v`, `surface_sa` | `l, w, h > 0` | `LENGTH` → `VOLUME`, `AREA` | Known value (24) |
| 41 | `geo_cylinder_volume` | T1 | `default` | `radius_r`, `height_h` | `volume_v` | `r, h > 0` | `LENGTH` → `VOLUME` | Known value (`20π`) |
| 42 | `men_cylinder_sa` | T1 | `default` | `radius_r`, `height_h` | `surface_sa` | `r, h > 0` | `LENGTH` → `AREA` | Known value (`20π`) |
| 43 | `men_cone_volume` | T1 | `default` | `radius_r`, `height_h` | `volume_v` | `r, h > 0` | `LENGTH` → `VOLUME` | Known value (`12π`) |
| 44 | `men_cone_sa` | T2 | `from_height`, `from_slant` | `radius_r`, `height_h` / `slant_l` | `surface_sa`, (`slant_l`) | `safeHypot2`; `l ≥ r` | `LENGTH` → `AREA`, `LENGTH` | Both modes + `l<r` error |
| 45 | `geo_sphere_volume` | T1 | `default` | `radius_r` | `volume_v` | `r > 0` | `LENGTH` → `VOLUME` | Known value (`36π`) |
| 46 | `men_sphere_sa` | T1 | `default` | `radius_r` | `surface_sa` | `r > 0` | `LENGTH` → `AREA` | Known value (`16π`) |
| 47 | `men_hemisphere_volume_sa` | T2 | `default` | `radius_r` | `volume_v`, `surface_tsa` | `r > 0` | `LENGTH` → `VOLUME`, `AREA` | Known value (`27π`) |
| 48 | `men_pyramid_volume` | T1 | `default` | `base_area_b`, `height_h` | `volume_v` | `B, h > 0` | `AREA`, `LENGTH` → `VOLUME` | Known value (12) |
| 49 | `men_frustum_volume` | T1 | `default` | `height_h`, `radius_R`, `radius_r` | `volume_v` | `r ≥ 0`; `r=0`/`R=r` notes; `r>R` warning (**fixed**) | `LENGTH` → `VOLUME` | Known value (`7π`) + `r>R` warning |
| 50 | `trig_law_sines` | T2 | `find_side`, `ssa_ambiguous` | `side_a`, `angle_A`, `angle_B` / `side_b` | `side_b`, `angle_C`, `side_c` / `angle_B`, `angle_C` | `A+B<180°`; SSA 0/1/2 triangle cases; DEG/RAD | `ANGLE` | Both modes + 0/1/2 SSA + RAD + error |
| 51 | `trig_law_cosines` | T2 | `sas_find_side`, `sss_find_angle` | `side_a`, `side_b`, `angle_C` / `side_c` | `side_c` / `angle_C` | `0°<C<180°`; triangle inequality; `maxSide` scaled (**fixed**) | `ANGLE` | Both modes + `1e200` + inequality error |
| 52 | `trig_triangle_sas_area` | T2 | `default` | `side_a`, `side_b`, `angle_C` | `area_a` | `0°<C<180°`; DEG/RAD | `LENGTH` → `AREA`, `ANGLE` | Known value (5) |
| 53 | `trig_tan_sum` | T2 | `default` | `angle_alpha`, `angle_beta` | `tan_sum_out` | DEG & RAD singularity guards (`90°+180°k`, `π/2+kπ`) | `ANGLE` | Known value + DEG/RAD poles |
| 54 | `trig_double_sin` | T2 | `default` | `angle_theta` | `sin_2theta_out` | DEG/RAD toggle via `sinSafe`/`cosSafe` | `ANGLE` | Known value + UI |
| 55 | `trig_deg_rad` | T2 | `deg_to_rad`, `rad_to_deg` | `theta_deg` / `theta_rad` | `theta_rad` / `theta_deg` | Exact `π/180` and `180/π` | `°` / `rad` fixed | Both modes verified |
| 56 | `coord_distance` | T3 | `default` | `pt_1` (`x1,y1`), `pt_2` (`x2,y2`) | `dist_d` | `safeHypot2` | None | Known value (5) + UI |
| 57 | `coord_distance_3d` | T3 | `default` | `pt_1` (`x1,y1,z1`), `pt_2` (`x2,y2,z2`) | `dist_d` | `safeHypot3` (max-component scaled) | None | Known value (3) |
| 58 | `coord_midpoint` | T3 | `default` | `pt_1`, `pt_2` | `midpoint_m` (`Point2D`) | `x1 + 0.5*(x2-x1)` overflow-safe | None | Known value `(2, 4)` |
| 59 | `coord_section` | T3 | `default` | `pt_1`, `pt_2`, `ratio_m`, `ratio_n` | `point_p` (`Point2D`) | Internal division `m, n > 0` | None | Known value `(1, 2)` |
| 60 | `coord_slope` | T3 | `default` | `pt_1`, `pt_2` | `slope_m` | `x2 ≠ x1` vertical-line domain error | None | Known value (2) + vertical error |
| 61 | `coord_point_line_dist` | T3 | `default` | `pt_0` (`x0,y0`), `line_a`, `line_b`, `line_c` | `dist_d` | `safeHypot2(A, B) > 0` | None | Known value (2) + `A=B=0` error |

### C. Statistics, Probability, Commercial Math & Physics — 42 Executable Formulas (`AdvancedAndAppliedSolvers.kt`)

| # | Formula ID | Tier | Modes (`modeId`) | Inputs | Outputs | Domain / Special Handling | Unit Support | Test Verified |
|---|---|---|---|---|---|---|---|---|
| 62 | `prob_mean` | T3 | `default` | `data_x` (`NumberList`, min 1) | `mean_x` | Welford online mean | None | Known value (4) + UI |
| 63 | `stat_pop_variance` | T3 | `default` | `data_x` (`NumberList`, min 1) | `pop_var`, `mean_mu` | Welford (`÷ N`) | None | Known value (4) + `1e9` offset test |
| 64 | `stat_sample_variance` | T3 | `default` | `data_x` (`NumberList`, min 2) | `sample_var`, `mean_x` | Welford Bessel (`÷ (n-1)`) | None | Known value (4) + `1e9` offset test |
| 65 | `prob_std_dev` | T3 | `default` | `data_x` (`NumberList`, min 2) | `sample_sd`, `sample_var`, `mean_x` | Welford Bessel | None | Known value (2) |
| 66 | `stat_z_score` | T1 | `default` | `obs_x`, `mean_mu`, `std_sigma` | `z_score` | `σ > 0` | None | Known value (1) |
| 67 | `stat_coeff_variation` | T1 | `default` | `std_s`, `mean_x` | `cv_pct` | `s ≥ 0`, `x̄ ≠ 0` | `%` | Known value (25%) |
| 68 | `stat_iqr` | T1 | `default` | `q1`, `q3` | `iqr_out`, `lower_fence`, `upper_fence` | `Q₃ ≥ Q₁` | None | Known value (10) + `Q₃<Q₁` error |
| 69 | `stat_pearson_r` | T3 | `default` | `xy_pairs` (`PairedList`, min 2) | `corr_r`, `r_squared` | Rejects zero variance in `x` or `y` | None | Known value (1) + constant-x error |
| 70 | `stat_linear_regression` | T3 | `default` | `xy_pairs` (min 2), opt `predict_x` | `slope_b1`, `intercept_b0`, `r_squared`, opt `y_hat` | Rejects zero variance in `x` | None | Known value + `y_hat` + constant-x + UI paste |
| 71 | `prob_classical` | T1 | `default` | `n_a` (non-neg int), `n_s` (pos int) | `p_a` | `0 ≤ n(A) ≤ n(S)` | None | Known value (0.25) + `n(A)>n(S)` error |
| 72 | `prob_complement` | T1 | `default` | `p_a` | `p_not_a` | `P(A) ∈ [0, 1]` | None | Known value (0.65) |
| 73 | `prob_addition` | T2 | `default` | `p_a`, `p_b`, `p_a_intersect_b` | `p_a_union_b` | Enforces Fréchet bounds | None | Known value (0.9) + Fréchet error |
| 74 | `prob_conditional` | T1 | `default` | `p_a_intersect_b`, `p_b` | `p_a_given_b` | `P(B) > 0`, `P(A∩B) ≤ P(B)` | None | Known value (0.4) + both errors |
| 75 | `prob_bayes` | T1 | `default` | `p_b_given_a`, `p_a`, `p_b` | `p_a_given_b` | `P(B) > 0`, `P(B|A)·P(A) ≤ P(B)` | None | Known value (0.3) + inconsistent error |
| 76 | `prob_permutations` | T2 | `default` | `count_n`, `count_r` | `perm_out` | Exact `BigInteger`, `0 ≤ r ≤ n` | None | Known value (60) |
| 77 | `prob_combinations` | T2 | `default` | `count_n`, `count_r` | `comb_out` | Exact `BigInteger`, symmetry, `0 ≤ r ≤ n` | None | Known value (10) |
| 78 | `prob_expected_value` | T3 | `default` | `xp_pairs` (`outcomes_x`, `probs_p`) | `expected_x`, `var_x` | `pᵢ ∈ [0,1]`, `|Σpᵢ - 1| ≤ 1e-4` | None | Known value (2.1) + bad-sum error |
| 79 | `prob_binomial_dist` | T2 | `default` | `trials_n`, `successes_k`, `prob_p` | `pmf_out`, `mean_out`, `var_out` | Log-space `logGamma`; `p=0`/`p=1` exact | None | `n=4`, `n=200`, `n=1000`, `p=0/1` |
| 80 | `prob_poisson_dist` | T2 | `default` | `lambda`, `events_k` | `pmf_out` | Log-space `logGamma`; `λ > 0`, `k ≥ 0` | None | `λ=2`, `λ=150`, `λ=200` |
| 81 | `fin_simple_interest` | T2 | `default` | `principal_p`, `rate_r_pct`, `time_t` | `interest_i`, `amount_a` | `%` rate divided by 100 in solver | `%`, `yr` | Known value (100) |
| 82 | `fin_compound_interest` | T1 | `default` | `principal_p`, `rate_r_pct`, `periods_n`, `time_t` | `amount_a`, `interest_ci` | `1 + r/n > 0`; `exp(n·t·log1p(r/n))` | `%`, `yr` | Known value (1210) + `r=-200%` error |
| 83 | `fin_continuous_compound` | T1 | `default` | `principal_p`, `rate_r_pct`, `time_t` | `amount_a` | `r·t > 709` → `OverflowError` | `%`, `yr` | Known value (100) + `exp(800)` overflow |
| 84 | `fin_profit_loss_pct` | T1 | `default` | `selling_price`, `cost_price` | `profit_pct`, `profit_abs` | `CP > 0`; Profit/Loss/Break-even note | `%` | Known value (25%) |
| 85 | `fin_gross_margin` | T1 | `default` | `revenue`, `cost` | `margin_pct`, `gross_profit` | `Revenue > 0` | `%` | Known value (40%) |
| 86 | `fin_discount` | T1 | `default` | `marked_price`, `discount_pct` | `sale_price`, `discount_amt` | Warns when `d > 100%` | `%` | Known value (80) |
| 87 | `fin_cagr` | T1 | `default` | `ending_val`, `beginning_val`, `years_n` | `cagr_pct` | `expm1(ln(EV/BV)/n)*100` | `%` | Known value (100%) + near-equal `EV≈BV` |
| 88 | `fin_emi` | T2 | `default` | `principal_p`, `rate_r_pct`, `periods_n` | `emi_out`, `total_paid`, `total_interest` | `r=0` branch; `expm1`/`log1p`; huge `n·r` limit | `%` | `r=0`, standard, `r=1e-6%`, `n=10,000` |
| 89 | `fin_present_value` | T2 | `default` | `fv_in`, `rate_r_pct`, `periods_n` | `pv_out` | `r > -100%`; `exp(-n·log1p(r))` | `%` | Known value (100) + `r=-100%` error |
| 90 | `phys_kinematics_v` | T1 | `default` | `vel_v0`, `accel_a`, `time_t` | `vel_v` | `t ≥ 0` | `SPEED`, `ACCEL`, `TIME` | Known value (14) |
| 91 | `phys_kinematics` | T1 | `default` | `vel_v0`, `accel_a`, `time_t` | `disp_s` | `t ≥ 0` | `SPEED`, `ACCEL`, `TIME` → `LENGTH` | Known value (9) |
| 92 | `phys_kinematics_v2` | T2 | `default` | `vel_v0`, `accel_a`, `disp_s` | `vel_v` (`RootSet` or `0`) | `v₀²+2as ≥ 0`; `RootSet` unit converted (**fixed**) | `SPEED`, `ACCEL`, `LENGTH` | Known value + `km/h` output + domain error |
| 93 | `phys_newton2` | T1 | `default` | `mass_m`, `accel_a` | `force_f` | `m > 0` | `MASS`, `ACCEL` → `FORCE` | Known value + `g` & `g₀` → `kN` |
| 94 | `phys_momentum` | T1 | `default` | `mass_m`, `vel_v` | `momentum_p` | `m > 0`; inputs convert, output canonical `kg·m/s` | `MASS`, `SPEED` → `kg·m/s` | Known value + `g` & `km/h` → `kg·m/s` |
| 95 | `phys_work` | T2 | `default` | `force_f`, `disp_d`, `angle_theta` | `work_w` | DEG/RAD toggle; `cosSafe` | `FORCE`, `LENGTH`, `ANGLE` → `ENERGY` | Known value + `kN·km` → `MJ` |
| 96 | `phys_kinetic` | T1 | `default` | `mass_m`, `speed_v` | `kinetic_e` | `m > 0`, `v ≥ 0` | `MASS`, `SPEED` → `ENERGY` | Known value (25) |
| 97 | `phys_potential` | T2 | `default` | `mass_m`, editable `const_g`, `height_h` | `potential_e` | Defaults `g = 9.80665 m/s²` | `MASS`, `ACCEL`, `LENGTH` → `ENERGY` | Known value |
| 98 | `phys_power` | T2 | `work_over_time`, `force_times_velocity` | `work_w`, `time_t` / `force_f`, `vel_v` | `power_p` | `t > 0` | `ENERGY`, `TIME` / `FORCE`, `SPEED` → `POWER` | Both modes + `MJ/h` → `kW` |
| 99 | `phys_gravitation` | T2 | `default` | `mass_m1`, `mass_m2`, `dist_r` | `force_f` | CODATA 2018 `G = 6.67430e-11`; log-space | `MASS`, `LENGTH` → `FORCE` | Unit masses + Sun–Earth (`3.542e22 N`) |
| 100 | `phys_density` | T1 | `default` | `mass_m`, `volume_v` | `density_rho` | `m ≥ 0`, `V > 0` | `MASS`, `VOLUME` → `DENSITY` | Known value + `1000g/1l` → `1 g/cm³` |
| 101 | `phys_ohm` | T1 | `solve_voltage`, `solve_current`, `solve_resistance` | `current_i`, `resistance_r`, `voltage_v` | `voltage_v` / `current_i` / `resistance_r` | `R > 0` for `I`; passive `R ≥ 0` check | `VOLTAGE`, `CURRENT`, `RESISTANCE` | All 3 modes + `mA·kΩ`→`kV` + `1e-20` + errors |
| 102 | `phys_electric_power` | T2 | `vi`, `i2r`, `v2r` | `voltage_v`, `current_i`, `resistance_r` | `power_p` | `R ≥ 0` (`I²R`), `R > 0` (`V²/R`) | `VOLTAGE`, `CURRENT`, `RESISTANCE` → `POWER` | All 3 modes (24 W) |
| 103 | `phys_wave` | T1 | `default` | `freq_f`, `wavelength_lambda` | `vel_v` | `f > 0`, `λ > 0` | `FREQUENCY`, `LENGTH` → `SPEED` | Known value + `MHz·m` → `km/h` |

---

## 3. Phase 2A Audit Issue Verification (All 27 Issues)

| # | Issue | Severity | Implemented Fix | Evidence | Verification Result |
|---|---|---|---|---|---|
| 1 | `deriveVariableId` collisions in 7 formulas | P1 | Explicit unique atomic `id` assigned to all variables (`log_half_life`, `geo_equilateral_area`, `men_frustum_volume`, `trig_law_sines`, `calc_ftc`, `prob_addition`, `prob_conditional`). | `FormulaLibraryTest.testPhase2bExactCountsTierBreakdownAndZeroVariableCollisions` asserts 0 collisions across all 139 entries. | **VERIFIED** |
| 2 | Zero `calculationSpec` definitions (`0/139`) | P1 | All 103 executable `FormulaCalculationSpec` objects defined and validated in `FormulaSolverRegistry` (36 T4 stay non-executable). Note: `FormulaEntry.calculationSpec` itself remains `null` by design to decouple static catalogue from solver code. | `FormulaSolverEngineTest.registryMatchesCatalogWithZeroErrorsAndExactTierCounts`; grep confirms `FormulaEntry.calculationSpec` is unused on catalogue entries. | **PARTIALLY VERIFIED** (specs live in registry, not attached to `FormulaEntry.calculationSpec`) |
| 3 | 63 composite `VariableDefinition` rows across 47 formulas | P1 | Atomic variable definitions and `FormulaInputSchema.CoordinatePoint` / `NumberList` / `PairedList` used across all 103 executable formulas. | `FormulaSolverEngineTest.allSolverOutputsAndInputsResolveToCatalogVariableIds` + catalog inspection. | **VERIFIED** |
| 4 | Missing output/input variables on 17+ formulas | P1 | Added atomic output/input variables on executable formulas (`arith_percent_change`, `alg_log_base`, `seq_sum_*`, `stat_linear_regression`, `prob_*`, `fin_*`, etc.). | `FormulaSolverEngineTest.allSolverOutputsAndInputsResolveToCatalogVariableIds` passes for all 103 executable IDs. | **VERIFIED** |
| 5 | Single-target `FormulaCalculationSpec` limitation | P1 | Upgraded to `modes: List<SolverMode>` with multi-output `outputVariableIds` and multi-mode support (`arith_percentage`, `geo_pythagorean`, `men_cone_sa`, `trig_law_sines`, `trig_law_cosines`, `trig_deg_rad`, `phys_power`, `phys_ohm`, `phys_electric_power`, `alg_arith_series`). | Verified in `FormulaSolverEngineTest` and `FormulaCalculatorRobolectricTest`. | **VERIFIED** |
| 6 | Constants and dummy indices modeled as plain variables | P1 | Introduced `VariableRole` (`INPUT`, `OUTPUT`, `CONSTANT`, `INTERMEDIATE`, `INDEX`) across catalogue entries (`const_g`, `const_G`, `idx_k`, etc.). | Verified in `CoreMathFormulas.kt` (`idx_k`), `AdvancedAndAppliedFormulas.kt` (`const_g`, `const_G`), and `FormulaCalculatorPanel.kt` read-only constants card. | **VERIFIED** |
| 7 | Domain/constraint gaps allowing invalid outputs | P1 | Implemented checks for `n(A)≤n(S)`, Fréchet bounds, `P(A∩B)≤P(B)`, `P(B|A)P(A)≤P(B)`, `Q₃≥Q₁`, `c>b`, `1+r/n>0`, `R=0` in `I=V/R`, `r>R` warning on frustum (**fixed**), etc. | `FormulaSolverEngineTest.boundaryAndDomainConstraintValidationAcrossAllCategories` passes. | **VERIFIED** |
| 8 | `MathEngine.kt` limitations for formula execution | P1 | Isolated `FormulaMathHelpers.kt` built with `realNthRoot`, `rationalPower`, DEG/RAD `isTanSingular`, no `1e-15` divisor cap, log-space `logGamma`/`binomialPmf`/`poissonPmf`, no `preprocessPercentages`, zero expression string parsing. | Verified via grep (0 `MathEngine`/`eval` refs in `formula/`) + `numericalStabilityOverflowAndSmallDenominatorTests`. | **VERIFIED** |
| 9 | `UnitConverterEngine.kt` lacks physical unit categories | P1 | Created isolated `FormulaUnitSupport.kt` extending shared categories with `ANGLE`, `ACCELERATION`, `FORCE`, `ENERGY`, `POWER`, `DENSITY`, `FREQUENCY`, `VOLTAGE`, `CURRENT`, `RESISTANCE`. Fixed `phys_kinematics_v2` `RootSet` conversion. | `FormulaSolverEngineTest.compoundAndPhysicsUnitConversionsMatchSI` passes across all extra dimensions. | **VERIFIED** |
| 10 | Missing dataset & coordinate input types | P1 | Added `FormulaInputSchema.NumberList`, `PairedList`, and `CoordinatePoint` with dedicated Compose UI cards (`FormulaStructuredInputs.kt`). | Verified in `FormulaSolverEngineTest` and `FormulaCalculatorRobolectricTest` (list, paste, add, coordinate). | **VERIFIED** |
| 11 | Display vs `plainTextExpression` symbol drift (4 formulas) | P2 | Aligned `alg_discriminant` (`Δ`), `geo_sector_area` (`θ`, `θ_rad`), `geo_arc_length` (`θ`, `θ_rad`), and `trig_deg_rad` (`θ_rad`, `θ_deg`). | Confirmed directly in `CoreMathFormulas.kt:214–215` and `GeometryAndTrigFormulas.kt:15–16, 206–207, 225–226`. | **VERIFIED** |
| 12 | Inconsistent rate/% convention in Commercial Math | P2 | Standardized all Commercial Math rate inputs (`fin_simple_interest`, `fin_compound_interest`, `fin_continuous_compound`, `fin_emi`, `fin_present_value`, `fin_discount`) to `%` (`÷ 100` in solver), with explicit hints. | Verified in `AdvancedAndAppliedFormulas.kt` & `AdvancedAndAppliedSolvers.kt` + known-value tests. | **VERIFIED** |
| 13 | Numerical stability risks | P2 | Citardauq quadratic, Kahan sorted Heron, `expm1`/`log1p` EMI & CAGR & GP, Welford online variance, log-space `logGamma` Binomial/Poisson. | Verified in `stabilityHelpersBehaveCorrectlyAtBoundaries` & `numericalStabilityOverflowAndSmallDenominatorTests`. | **VERIFIED** |
| 14 | Overflow/underflow risks | P2 | `BigInteger` combinatorics & power sums, `safeHypot2`/`safeHypot3`, plus fixes to `geo_pythagorean`, `trig_law_cosines` SSS, and `arith_weighted_avg`. | `seq_sum_cubes(100_000)`, `5e200` Pythagorean, `1e200` Law of Cosines, `1e308` weighted avg overflow, `exp(800)` overflow. | **VERIFIED** |
| 15 | `alg_quadratic` & `alg_vieta` output type mismatch (`REAL` vs complex) | P2 | `SolverValue.Complex` + `RootSet` handles `Δ < 0`; `alg_vieta` notes complex conjugate validity. | `all25CoreMathSolversAndModesWorkAccurately` & `tier2_modeSwitchingComplexRootsAndAngleToggle`. | **VERIFIED** |
| 16 | `coord_section` naming vs external division restriction | P2 | Catalog entry specifies internal division (`m > 0`, `n > 0`) and solver enforces `POSITIVE_REAL` for `m` and `n`. | `GeometryAndTrigFormulas.kt:100–105` & `GeometryAndTrigSolvers.kt:803–813`. | **VERIFIED** |
| 17 | `geo_sector_area` & `geo_arc_length` duplicate angle inputs | P2 | Single `angle_theta` input with shared DEG/RAD toggle chip in UI. | `GeometryAndTrigFormulas.kt:215, 234` & `GeometryAndTrigSolvers.kt:253, 274`. | **VERIFIED** |
| 18 | `arith_percent_change` denominator convention (`\|Old\|`) | P2 | Explicitly stated in expression, explanation, specialCases, and solver helper text. | `CoreMathFormulas.kt:49–61` & `CoreMathSolvers.kt:160, 181`. | **VERIFIED** |
| 19 | `phys_gravitation` constant precision | P2 | Updated to CODATA 2018 `6.67430e-11 N·m²/kg²` (`FormulaMathHelpers.GRAVITATIONAL_CONSTANT`). | Verified in `AdvancedAndAppliedFormulas.kt:312` & `phys_gravitation` unit/Sun–Earth tests. | **VERIFIED** |
| 20 | `phys_kinetic` wording vs `REAL` type | P2 | `speed_v` typed as `NON_NEGATIVE_REAL` (`v ≥ 0`). | `AdvancedAndAppliedFormulas.kt:256` & `AdvancedAndAppliedSolvers.kt:815`. | **VERIFIED** |
| 21 | `alg_radical_rule` & `alg_exponent_power` zero-base gap | P2 | `alg_radical_rule` rejects `0^0` and `0^(-m)`; `alg_exponent_power` documents `a ≠ 0` when `m ≤ 0` or `n ≤ 0`. | `CoreMathFormulas.kt:340–345` & `FormulaSolverEngineTest` assertions. | **VERIFIED** |
| 22 | `shortDescription` decimal/abbreviation split bug | P3 | Replaced naive split with `extractFirstSentence` skipping abbreviations (`e.g.`, `approx.`, etc.) and decimals. | `FormulaLibraryTest.testExtractFirstSentenceHandlesDecimalsAndAbbreviations`. | **VERIFIED** |
| 23 | Per-variable `unitDimension` metadata missing | P3 | Populated structured `dimension: UnitDimension` on Geometry/Mensuration/Physics/Trig/Commercial variables. | Verified across catalog files & `FormulaUnitSupport` UI dropdowns. | **VERIFIED** |
| 24 | `calc_power_deriv` note for `x = 0` when `n < 1` | P3 | Added explicitly in `conditions` and variable description (`"x ≠ 0 when n < 1"`). | `AdvancedAndAppliedFormulas.kt:58, 62`. | **VERIFIED** |
| 25 | Search scope expansion | P3 | `FormulaCatalog.filter` now searches `units`, `variable.symbol`, and `variable.description`. | `FormulaCatalog.kt:70–74` & `FormulaLibraryTest.testExtendedSearchMatchesUnitsAndVariables`. | **VERIFIED** |
| 26 | `geo_polygon_angles` regular interior angle `S/n` | P3 | Solver emits both `sum_s` and `regular_angle` (`S / n`). | `GeometryAndTrigSolvers.kt:299–302`. | **VERIFIED** |
| 27 | Exact fraction / symbolic output modes | P3 | Intentionally out of scope for Phase 2B (decimal + exact `BigInteger` integer outputs implemented). | Deferred by design. | **DEFERRED** |

---

## 4. Mathematical Test Evidence (Independent Known Values)

Executed in `FormulaSolverEngineTest` (all passing):
- **Quadratic Cancellation & Complex:** `x² - 5x + 6 = 0` → `{2, 3}`; `x² + 4 = 0` → `±2i`; `0·x² + 2x - 6 = 0` → `3` with linear warning; `x² - 1e8x + 1 = 0` → small root `1e-8` (tol `1e-18`), large root `1e8` (tol `1e-2`).
- **Heron Thin Needle:** `(1e8, 1e8, 2)` → `1e8` (tol `1.0`).
- **Radical & Negative Odd Roots:** `(-8)^(2/3) = 4`, `(-8)^(2/6) = -2` (GCD-reduced), `(-8)^(-1/3) = -0.5`; `0^(-1)`, `0^0`, `(-4)^(1/2)` rejected.
- **Exact BigInteger Sums & Combinatorics:** `Σk(10) = 55`, `Σk²(10) = 385`, `Σk³(10) = 3025`, `Σk³(100,000) = 25000500002500000000` (exact 20-digit value past `Long` overflow at ~92,000); `P(5, 3) = 60`, `C(5, 3) = 10`, `GCD(48, 18) = 6`, `LCM(48, 18) = 144`.
- **Log-Space PMFs:** `Bin(1000, 500, 0.5) ∈ [0.025, 0.0255]`, `Bin(200, 100, 0.5) ∈ (0.05, 0.06)`, `Pois(200, 200) ∈ [0.027, 0.029]`, `Pois(150, 150) ∈ (0.03, 0.035)`, plus exact `p=0`/`p=1` boundaries.
- **Finance Stability:** `EMI(1200, 0%, 12) = 100`, `EMI(100000, 1%, 12) = 8884.878868` (tol `1e-4`), `EMI(12000, 1e-6%, 12) ≈ 1000`, `EMI(1000, 10%, 10000) = 100`; `CAGR(1.000001, 1.0, 1.0) = 1e-4%` (tol `1e-9`).
- **Trig Poles & SSA:** `tan(90°)`, `tan(270°)`, `tan(π/2)` detected singular; `trig_tan_sum(π/4, π/4)` RAD rejected; `trig_law_sines/ssa_ambiguous` tested for 0, 1, and 2 valid triangles plus RAD mode.
- **Astronomical Physics:** `phys_gravitation(1.989e30, 5.972e24, 1.496e11) ≈ 3.542e22 N` (tol `1e20`).

---

## 5. Numerical Stability & Parser Audit

- **Small valid denominators (`1e-20`):** Verified passing on `arith_unit_rate`, `arith_percent_error`, and `phys_ohm/solve_current` (returns `100.0`, no false zero-guard rejection).
- **Overflow guards:** `log_exp_growth(k=800, t=1)`, `fin_continuous_compound(r=80000%, t=1)`, and `arith_weighted_avg([1e308, 1e308])` all return typed `OverflowError`.
- **Scaling:** `safeHypot2(1e200, 1e200)`, `safeHypot3(1e200, 1e200, 1e200)`, `safeHypot3(1e-200, 1e-200, 1e-200)`, `geo_pythagorean/solve_leg_a(5e200, 3e200) = 4e200`, and `trig_law_cosines/sss_find_angle(1e200, 1e200, 1e200) = 60°` all pass with zero overflow.
- **Quadratic discriminant near zero (`FormulaMathHelpers.kt:363`):** `abs(disc) <= 1e-14 * scale && disc <= 0.0 || disc == 0.0` intentionally avoids collapsing tiny *positive* discriminants (which can distinguish real roots separated by `2.0` when `b = -2e7`).
- **Strict integer parser:** `parseStrictInteger` verified on `"5.0" → 5`, `"−3" → -3`, `"1,000" → 1000`, `"1e5" → 100000`, `"3.5" → null`.
- **No display-string execution:** `grep` over `app/src/main/java/com/example/formula` and `FormulaLibraryViewModel.kt` returned **zero** usages of `MathEngine`, `ScriptEngine`, `eval(`, `plainTextExpression`, or `.expression` for computation.

---

## 6. Unit & Dimensional Compatibility Results

Verified in `FormulaSolverEngineTest.unitConversionBetweenInputsAndOutputsMatchesSI` and `compoundAndPhysicsUnitConversionsMatchSI`:
- `LENGTH` + `VOLUME`: `geo_pythagorean` (`300 cm`, `4000 mm` → `500 cm`); `men_cube_volume_sa` (`100 cm` → `1000 l`, matching `UnitConverterEngine` lowercase `"l"` ID).
- `MASS` + `ACCELERATION` → `FORCE`: `phys_newton2` (`2000 g × 1 g₀` → `0.0196133 kN`).
- `FORCE` + `LENGTH` + `ANGLE` → `ENERGY`: `phys_work` (`1 kN × 2 km × cos(0°)` → `2 MJ`).
- `ENERGY` + `TIME` → `POWER`: `phys_power/work_over_time` (`3.6 MJ / 1 h` → `1 kW`).
- `MASS` + `VOLUME` → `DENSITY`: `phys_density` (`1000 g / 1 l` → `1 g/cm³`).
- `CURRENT` + `RESISTANCE` → `VOLTAGE`: `phys_ohm/solve_voltage` (`500 mA × 2 kΩ` → `1 kV`).
- `FREQUENCY` + `LENGTH` → `SPEED`: `phys_wave` (`1 MHz × 300 m` → `1.08e9 km/h`).
- Compound fixed output: `phys_momentum` converts `1000 g × 36 km/h` → `10 kg·m/s` (no invalid output dropdown).
- `RootSet` output conversion (**fixed**): `phys_kinematics_v2` (`v₀=0, a=5, s=10`, output unit `kph`) → `±36 km/h`.

---

## 7. UI Integration Results (Robolectric Compose)

Verified across `FormulaCalculatorRobolectricTest` (6/6 passing) and `FormulaLibraryRobolectricTest` (1/1 passing):
- **Light theme T1/T2/T3/T4:** `geo_circle_area` calculate & clear; `alg_quadratic` complex `i` display; `trig_double_sin` DEG/RAD chips; `geo_pythagorean` mode switch; `prob_mean` `NumberList` count/calculate; `coord_distance` 2D coordinate inputs; `calc_ftc` shows `Reference Formula` banner and omits `formula_calculate_button`.
- **Dark theme + Copy/Bookmark + Error banner:** `CalqTheme(darkTheme = true)` on `geo_heron` confirms `formula_copy_button` and `formula_detail_bookmark_button` remain visible & interactive above the fold, and invalid triangle `(1, 2, 10)` renders `formula_error_banner` (`"Outside Valid Domain"`).
- **Multi-output & `PairedList` structured data:** `alg_cramer_2x2` renders both `sol_x = 2` and `sol_y = 1`; `stat_linear_regression` tests `Add pair`, `Paste pairs`, `Apply pairs` (`"1, 3\n2, 5\n3, 7"`), count badge (`3 valid`), and outputs `slope_b1 = 2` and `intercept_b0 = 1`.
- **Existing calculator modes:** `CalculatorViewModelTest` (16/16), `MathEngineTest` (16/16), `MatrixEngineTest` (13/13), `GraphEvaluatorTest` (10/10), `UnitConverterEngineTest` (12/12), `UnitConverterKeypadRobolectricTest` (7/7), `UnitConverterCategoryNavigationRobolectricTest` (3/3), and `HomeScreenRedesignRobolectricTest` (7/7) all passed.

---

## 8. Robolectric Failure Investigation (Unrelated Pre-Existing Issue)

**Failing test in full suite:** `Phase1MicroInteractionRobolectricTest.keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic`

- **Observed in full `./gradlew :app:testDebugUnitTest`:**
  ```
  kotlinx.coroutines.test.UncaughtExceptionsBeforeTest: There were uncaught exceptions before the test started.
    at kotlinx.coroutines.test.TestScopeImpl.enter(TestScope.kt:238)
    ...
    at com.example.viewmodel.CalculatorViewModel$onEquals$2$1$1.invokeSuspend(CalculatorViewModel.kt:495)
  Caused by: java.lang.IllegalStateException: attempt to re-open an already-closed object: SQLiteDatabase: :memory:
    at android.database.sqlite.SQLiteClosable.acquireReference(SQLiteClosable.java:58)
    at android.database.sqlite.SQLiteDatabase.inTransaction(SQLiteDatabase.java:785)
  ```
- **Observed when run in isolation:** Exits `0` (PASSES), while still emitting the same `IllegalStateException` on `STANDARD_ERROR` (`SDK 33 Main Thread @coroutine#185`).
- **Root cause:** Both `keypadCellsAndScientificKeys_preserveOuterBoundsOnPressAndFireSingleHaptic` (`Phase1MicroInteractionRobolectricTest.kt:182`) and `keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic` (`Phase1MicroInteractionRobolectricTest.kt:217`) click `key_equals` (which launches an async Room insert inside `CalculatorViewModel.onEquals`) and immediately execute `db.close()` in `finally` without awaiting or cancelling the coroutine. In the full suite, the leaked coroutine from the preceding test fails after close and is caught by `TestScopeImpl.enter` before the next test runs.
- **Relationship to Phase 2B:** **None.** Neither file belongs to Formula Library Phase 2B. Left untouched per scope rules.

---

## 9. Full Test Results

### Targeted Formula Library Suite
```
./gradlew :app:testDebugUnitTest --tests com.example.FormulaLibraryTest --tests com.example.FormulaSolverEngineTest --tests com.example.FormulaCalculatorRobolectricTest --tests com.example.FormulaLibraryRobolectricTest
```
- **Exit code:** `0` (`BUILD SUCCESSFUL in 38s`) — **29/29 PASSED**:
  - `FormulaLibraryTest`: 11/11 passed
  - `FormulaSolverEngineTest`: 11/11 passed
  - `FormulaCalculatorRobolectricTest`: 6/6 passed
  - `FormulaLibraryRobolectricTest`: 1/1 passed

### Full Unit Test Suite
```
./gradlew :app:testDebugUnitTest
```
- **Exit code:** `1` (`BUILD FAILED in 43s`) — **204/205 PASSED, 1 FAILED** (0 skipped, 0 errors).
- All 28 other test classes passed 100%, including `CalculatorViewModelTest` (16), `CalqBrandingRobolectricTest` (8), `ClearVanishRobolectricTest` (5), `ClearVanishUnitTest` (2), `ExampleUnitTest` (1), `FormulaCalculatorRobolectricTest` (6), `FormulaLibraryRobolectricTest` (1), `FormulaLibraryTest` (11), `FormulaSolverEngineTest` (11), `FoundationAndPersistenceTest` (9), `GraphEvaluatorTest` (10), `HamburgerMorphTest` (3), `HomeScreenRedesignRobolectricTest` (7), `MathEngineTest` (16), `MatrixEngineTest` (13), `MicroInteractionRobolectricTest` (3), `MicroInteractionUnitTest` (7), `MorningRushEngineTest` (16), `MorningRushLandscapeVisualRobolectricTest` (2), `MorningRushNarrowPhoneVisualRobolectricTest` (1), `MorningRushRobolectricTest` (4), `MorningRushVisualTest` (4), `ThemeWipeTest` (3), `UnitConverterCategoryNavigationRobolectricTest` (3), `UnitConverterEngineTest` (12), `UnitConverterKeypadRobolectricTest` (7), `UxRefinementRobolectricTest` (4), `UxRefinementUnitTest` (11).
- Only failure: `Phase1MicroInteractionRobolectricTest` (8/9 passed; 1 pre-existing teardown race documented in Section 8).

---

## 10. Build Results

```
./gradlew :app:assembleDebug :app:compileReleaseKotlin
```
- **Exit code:** `0` (`BUILD SUCCESSFUL in 1m 6s`, 46 actionable tasks: 7 executed, 4 from cache, 35 up-to-date).
- **Debug APK assembly:** Passed (`:app:assembleDebug`).
- **Release Kotlin compilation:** Passed (`:app:compileReleaseKotlin`).
- **Not performed:** Signed release APK packaging (`:app:assembleRelease`), Android Lint, and physical-device / Streaming Emulator manual QA.

---

## 11. Remaining Defects & Recommended Fixes

1. **Pre-existing Robolectric teardown race (P2, unrelated to Phase 2B):** Await or cancel `CalculatorViewModel`'s `viewModelScope` job before `db.close()` in `Phase1MicroInteractionRobolectricTest.kt` (lines 182 & 217) to restore a clean 205/205 full suite.
2. **Soft-keyboard sign/exponent entry (P3, UX polish):** `FormulaCalculatorPanel.kt:354–358` uses `KeyboardType.Number` for `INTEGER` (which omits `-` on some OEM keyboards for negative exponents such as `exp_m` in `alg_radical_rule`) and `KeyboardType.Decimal` for `REAL` (which may omit scientific `e`). Consider a custom signed-decimal input option in a future UX pass.
3. **`FormulaEntry.calculationSpec` unused field (P3, architecture clarity):** Either remove the unused `calculationSpec: FormulaCalculationSpec? = null` property on `FormulaEntry` or document on the KDoc that `FormulaSolverRegistry` is the single source of truth for executable specs.
4. **Future Phase 3 enhancements (deferred):** Exact fraction/symbolic output modes, worked examples, and physical-device visual/TalkBack QA across system dark/light themes.
