# CALQ — Phase 2A: Mathematical Integrity & Calculation Readiness Audit

> **Status:** Read-only pre-implementation audit for Phase 2B (Interactive Formula Calculator).  
> **Source Inspected:** `FormulaModels.kt`, `FormulaCatalog.kt`, `CoreMathFormulas.kt`, `GeometryAndTrigFormulas.kt`, `AdvancedAndAppliedFormulas.kt`, `FormulaBookmarkCompat.kt`, `FormulaLibraryViewModel.kt`, `MathEngine.kt`, `UnitConverterEngine.kt`, `NumberFormatter.kt`, and `CALQ_FORMULA_LIBRARY_PHASE_1_REPORT.md`.  
> **Modifications Made:** **None.** Zero Kotlin, resource, database, build, or configuration files were modified.

---

## A. Executive Summary

- **Mathematical Correctness:** **139 / 139 formulas are mathematically sound in core statement.** Zero **P0** (incorrect/dangerous equation) defects were found. Every formula expresses a valid standard theorem, identity, or physical/financial relationship.
- **Calculation Readiness:** **0 / 139 formulas are currently executable out of the box** because `calculationSpec` is `null` on all 139 entries, 47 formulas pack multiple symbols into composite `VariableDefinition` rows (63 composite entries total), and `deriveVariableId(symbol)` produces **7 intra-formula ID collisions**.
- **Structural Breakdown for Phase 2B:**
  - **Tier 1 — Direct Numeric Ready (after metadata completion):** **52** formulas (simple scalar inputs → unambiguous single output).
  - **Tier 2 — Numeric with Special Handling:** **37** formulas (multi-output, `±` branches, ambiguous SSA case, angle DEG/RAD modes, overflow-prone combinatorics/distributions, optional derived inputs, default constants, or `r = 0` limits).
  - **Tier 3 — Dataset / Structured Input:** **14** formulas (variable-length numeric arrays, paired `(x, y)` datasets, or multi-component coordinate tuples).
  - **Tier 4 — Reference-Only / Symbolic / Verification:** **36** formulas (algebraic/trig identities, symbolic calculus rules, implicit curve equations — unsuitable for a plain numeric input form).
- **Issue Totals by Severity:**
  - **P0 (Mathematically Incorrect / Dangerous):** **0**
  - **P1 (Calculation-Blocking Ambiguity / Missing Metadata):** **10** architectural/systemic issues (affecting variable ID uniqueness, `calculationSpec`, composite variables, missing output/input variables, constants as variables, multi-output schema, `Double.pow` / factorial / `tan(RAD)` / `1e-15` limits, and `UnitConverterEngine` unit gaps)
  - **P2 (Quality / Domain / Numerical Stability Improvements):** **11** issues
  - **P3 (Optional Refinements):** **6** issues
  - **Total Catalogued Issues:** **27**

**Verdict:** **Conditional GO for Phase 2B** — only **after** resolving the P1 schema and variable-ID blockers (specifically `deriveVariableId` collisions, atomic variable splitting, `VariableRole` flags, and typed `FormulaSolverRegistry` architecture). **Do not** attempt to parse `expression` or `plainTextExpression` strings to execute calculations.

---

## B. Catalogue Integrity

| Metric | Value | Source Verification |
| :--- | :-: | :--- |
| Total Categories | **13** | `FormulaCategory.entries` (`displayOrder` 1–13, all unique IDs) |
| Total Formulas | **139** | CoreMath (38) + GeometryAndTrig (47) + AdvancedAndApplied (54) |
| Original Preserved IDs | **38 / 38** | Verified intact across all 3 catalogue modules |
| Duplicate IDs / Names / Expressions | **0 / 0 / 0** | Verified programmatically & via `FormulaLibraryTest` |
| Formulas with `calculationSpec != null` | **0 / 139** | 100% unpopulated placeholder |
| Formulas with formula-level `units` | **40 / 139** | Geometry (13), Mensuration (11), Physics (14), Trig (2) |
| Formulas with ≥1 per-variable `unit` | **22 / 139** | Missing on most Geometry/Mensuration variables |
| Formulas with `conditions` | **80 / 139** | 59 have empty `conditions` (some legitimately unconditional) |
| Formulas with `specialCases` | **14 / 139** | Helpful notes, not machine-readable branches |
| Composite `VariableDefinition` rows | **63** | Across **47** formulas (e.g., `"a, b, c"`, `"(x₁, y₁), (x₂, y₂)"`) |
| `deriveVariableId` Intra-Formula Collisions | **7** | **P1 Blocker** (detailed in Section D) |
| Constant Symbols Listed as Variables | **5** | `e` (3×), `G` (1×), `n!` (1×) |
| Display vs. Plain-Text Symbol Drift | **4** | `alg_discriminant`, `geo_sector_area`, `geo_arc_length`, `trig_deg_rad` |
| Formulas with No `=` or `⇔` | **0** | Every entry is an equation or equivalence |

### Category Coverage

| # | Category | Count | Tier 1 (Direct) | Tier 2 (Special) | Tier 3 (Dataset/Coord) | Tier 4 (Ref/Symbolic) |
| :-: | :--- | :-: | :-: | :-: | :-: | :-: |
| 1 | Arithmetic | 9 | 5 | 1 | 1 | 2 |
| 2 | Algebra | 12 | 2 | 4 | 0 | 6 |
| 3 | Logarithms | 8 | 3 | 0 | 0 | 5 |
| 4 | Sequences & Series | 9 | 6 | 3 | 0 | 0 |
| 5 | Geometry | 13 | 8 | 5 | 0 | 0 |
| 6 | Mensuration | 11 | 7 | 4 | 0 | 0 |
| 7 | Trigonometry | 12 | 0 | 6 | 0 | 6 |
| 8 | Coordinate Geometry | 11 | 0 | 0 | 6 | 5 |
| 9 | Calculus | 12 | 0 | 0 | 0 | 12 |
| 10 | Statistics | 9 | 3 | 0 | 6 | 0 |
| 11 | Probability | 10 | 4 | 5 | 1 | 0 |
| 12 | Commercial Math | 9 | 6 | 3 | 0 | 0 |
| 13 | Physics | 14 | 8 | 6 | 0 | 0 |
| | **Total** | **139** | **52** | **37** | **14** | **36** |

---

## C. Formula-by-Formula Audit (All 139 Formulas)

**Legend:**
- **Math:** `VERIFIED` = exact standard mathematical statement verified; `VERIFIED*` = correct with caveat/convention note.
- **Meta:** `OK` = complete atomic variables; `COMP` = composite symbol(s); `MISS` = missing input/output/dummy var; `COLL` = `deriveVariableId` collision; `CONST` = constant listed as variable.
- **Unit/Dom:** `OK` = sufficient for domain; `GAP` = missing restriction, unit, or type refinement; `N/A` = dimensionless/symbolic.
- **Readiness:** `T1` Direct Numeric | `T2` Numeric w/ Special Handling | `T3` Dataset / Structured Input | `T4` Reference-Only / Symbolic.

### 1. Arithmetic (9)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `arith_percentage` | Percentage Calculation | VERIFIED | OK | OK | T1 | Add `calculationSpec` (`P` output, `Part`, `Whole != 0`). Support inverse mode (`Part` from `P`, `Whole`). |
| `arith_percent_change` | Percentage Change | VERIFIED* | MISS | GAP | T1 | Output var `% Change` missing from `variables`. Uses `|Old|` (differs from textbooks using `Old`); document convention clearly. |
| `arith_percent_error` | Percentage Error | VERIFIED | MISS | OK | T1 | Output var `% Error` missing from `variables`. Note output is `NON_NEGATIVE_REAL` with `%` unit. |
| `arith_ratio_proportion` | Cross-Multiplication (Proportion) | VERIFIED | COMP | OK | T4 | Split `a, c` and `b, d` into 4 atomic vars if adding a "solve missing term" T2 solver later. |
| `arith_unit_rate` | Unit Rate | VERIFIED | OK | GAP | T1 | `t` restriction `t != 0`; note rate unit is compound (`Q_unit / t_unit`). |
| `arith_average_speed` | Average Speed (Equal Distances) | VERIFIED | OK | GAP | T1 | No formula-level/var units (`m/s`, `km/h`, `mph`); enforce compatible units across `v₁, v₂`. |
| `arith_weighted_avg` | Weighted Average | VERIFIED | OK | GAP | T3 | Requires dynamic paired list `(xᵢ, wᵢ)`. Tighten condition to `Σ wᵢ > 0` given `wᵢ ≥ 0`. |
| `arith_lcm_gcd` | LCM and GCD Identity | VERIFIED | COMP | OK | T2 | Split `a, b`. Needs Euclidean GCD/LCM integer solver (not floating-point); guard `Long` overflow on `a * b`. |
| `arith_exponent_product` | Laws of Exponents (Product & Quotient) | VERIFIED | COMP | GAP | T4 | Multi-equation identity; split `m, n`. Clarify `a = 0` with `m ≤ 0` or `n ≤ 0` (`0⁰` undefined/conventional). |

### 2. Algebra (12)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `alg_quadratic` | Quadratic Formula | VERIFIED | COMP | GAP | T2 | Split `a, b, c`. Output `x` typed `REAL`, yet `Δ < 0` yields complex roots! Support 2 real roots / 1 repeated / complex pair (`a + bi`) and Citardauq numerical stability for `b² >> 4ac`. |
| `alg_discriminant` | Quadratic Discriminant | VERIFIED | COMP | OK | T1 | Split `a, b, c`. Plain text uses `D` instead of `Δ` (symbol drift). Returns scalar + root-type label. |
| `alg_vieta` | Vieta's Formulas (Quadratic) | VERIFIED | COMP | GAP | T2 | Multi-output (`r₁ + r₂`, `r₁·r₂`); split `r₁, r₂` & `a, b, c`. Holds for complex roots too (not just `REAL`). |
| `alg_diff_squares` | Difference of Squares | VERIFIED | COMP | N/A | T4 | Symbolic factoring identity (`EXPRESSION` inputs); not a scalar form. |
| `alg_binomial_sq` | Binomial Square | VERIFIED | COMP | N/A | T4 | Symbolic expansion identity (`EXPRESSION` inputs). |
| `alg_binomial_cube` | Binomial Cube | VERIFIED | COMP | N/A | T4 | Symbolic expansion identity (`EXPRESSION` inputs). |
| `alg_sum_diff_cubes` | Sum & Difference of Cubes | VERIFIED | COMP | N/A | T4 | Symbolic factoring identity with dual `± / ∓` sign branches. |
| `alg_binomial_theorem` | Binomial Theorem | VERIFIED | COMP, MISS | OK | T4 | Symbolic expansion; omits index `k` and treats `C(n, k)` as a variable. |
| `alg_exponent_power` | Power of a Power Rule | VERIFIED | COMP | GAP | T4 | Symbolic identity; split `m, n`. Add `a ≠ 0` note when `m ≤ 0` or `n ≤ 0`. |
| `alg_radical_rule` | Fractional Exponent Identity | VERIFIED* | OK | GAP | T2 | **P1/P2 runtime risk:** `Double.pow(-8.0, 1.0/3.0)` returns `NaN` in Kotlin! Must implement odd-root sign handling (`cbrt` / signed `abs(a).pow(...)`). Add `a ≠ 0` for `m < 0`. |
| `alg_det_2x2` | 2×2 Matrix Determinant | VERIFIED | COMP, MISS | OK | T1 | Split `a, d` & `b, c`; add output var `det`. Optionally link to `MatrixEngine`. |
| `alg_cramer_2x2` | Cramer's Rule (2×2 Linear System) | VERIFIED | COMP | GAP | T2 | Multi-output `(x, y)`; split 6 coefficients (`a..f`) and outputs `x, y`. Handle `det = 0` (parallel vs coincident lines). |

### 3. Logarithms (8)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `alg_log_base` | Logarithm Change of Base | VERIFIED | MISS | OK | T1 | Output var missing (`y`). Guard near-unit base (`|b - 1| < 1e-15` → unstable). |
| `log_definition` | Logarithm–Exponent Equivalence | VERIFIED | OK | OK | T4 | Equivalence rule (bidirectional definition). |
| `log_product_rule` | Logarithm Product Rule | VERIFIED | COMP, MISS | OK | T4 | Symbolic identity; split `x, y` if adding verification tool. |
| `log_quotient_rule` | Logarithm Quotient Rule | VERIFIED | COMP, MISS | OK | T4 | Symbolic identity; split `x, y`. |
| `log_power_rule` | Logarithm Power Rule | VERIFIED | MISS | OK | T4 | Symbolic identity; missing result var. |
| `log_natural_identities` | Natural Log Inverse Identities | VERIFIED | CONST | OK | T4 | Lists mathematical constant `e` as a variable. Move to constant metadata. |
| `log_exp_growth` | Exponential Growth & Decay | VERIFIED | OK | GAP | T1 | No unit consistency hint between `k` (e.g., `1/s`, `1/yr`) and `t` (`s`, `yr`). Guard `exp(k*t)` overflow. |
| `log_half_life` | Half-Life Formula | VERIFIED | **COLL** | GAP | T1 | **P1 BUG:** `t` and `T` both derive variable ID **`"t"`**! Assign explicit IDs `elapsed_t` and `half_life_T`. Match time units for `t` and `T`. |

### 4. Sequences & Series (9)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `seq_arith_nth` | Arithmetic Progression nth Term | VERIFIED | OK | OK | T1 | Clean scalar solver; validate `n` is positive integer. |
| `alg_arith_series` | Arithmetic Series Sum | VERIFIED | OK | OK | T1 | Note `aₙ` can be derived if `(a₁, n, d)` provided instead (optional dual-mode T2 convenience). |
| `seq_geom_nth` | Geometric Progression nth Term | VERIFIED | OK | OK | T1 | Guard overflow of `r^(n-1)` for large `n` / `|r| > 1`; handle `r = 0, n = 1` (`0⁰ → 1`). |
| `alg_geom_series` | Geometric Series Sum | VERIFIED | OK | OK | T2 | Explicit `r = 1` branch (`Sₙ = n * a₁`) required! Near `r ≈ 1`, use `expm1`/iterative sum to reduce cancellation. |
| `seq_geom_infinite` | Infinite Geometric Series Sum | VERIFIED | OK | OK | T2 | Strictly enforce `|r| < 1` (reject `r = ±1` and `|r| > 1` as divergent). |
| `seq_harmonic_mean` | Harmonic Mean (Two Numbers) | VERIFIED | COMP | OK | T1 | Split `a, b`. Guard `a = 0`, `b = 0`, and `a + b = 0`. |
| `seq_sum_natural` | Sum of First n Natural Numbers | VERIFIED | MISS | OK | T1 | `k` is a dummy index (not an input!); add output var `Sₙ`. Use `BigInteger` or `Double` check against `Long` overflow. |
| `seq_sum_squares` | Sum of First n Squares | VERIFIED | MISS | OK | T1 | `k` is dummy index; add output var. Avoid `n*(n+1)*(2n+1)` `Long` overflow. |
| `seq_sum_cubes` | Sum of First n Cubes | VERIFIED | MISS | OK | T2 | `k` is dummy index; add output var. Squares triangular sum so overflows much faster (`n > 92,000` in `Long`). |

### 5. Geometry (13)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `geo_pythagorean` | Pythagorean Theorem | VERIFIED | COMP | GAP | T2 | Split `a, b`. Multi-solve (`c` from `a,b`, or leg from `c,b` requiring `c > b`). Missing per-variable `unit` metadata. |
| `geo_triangle_area` | Area of a Triangle (Base–Height) | VERIFIED | OK | GAP | T1 | Add per-variable unit dimension (`length` / `area`); verify matching length units. |
| `geo_heron` | Heron's Triangle Area | VERIFIED | COMP | GAP | T2 | Split `a, b, c`. Enforce triangle inequality strictly; use Kahan's sorted stable formula to avoid cancellation on thin triangles. `s` is intermediate, not user input! |
| `geo_equilateral_area` | Area of an Equilateral Triangle | VERIFIED | **COLL** | GAP | T1 | **P1 BUG:** `A` and `a` both derive variable ID **`"a"`**! Assign explicit IDs `area_A` and `side_a`. |
| `geo_rectangle_area` | Area & Perimeter of a Rectangle | VERIFIED | COMP | GAP | T2 | Multi-output (`A`, `P`); split `l, w`. Add per-variable units. |
| `geo_parallelogram_area` | Area of a Parallelogram | VERIFIED | OK | GAP | T1 | Add per-variable units. |
| `geo_trapezoid_area` | Area of a Trapezoid | VERIFIED | COMP | GAP | T1 | Split `a, b`; add per-variable units. |
| `geo_rhombus_area` | Area of a Rhombus | VERIFIED | COMP | GAP | T1 | Split `d₁, d₂`; add per-variable units. |
| `geo_circle_area` | Area of a Circle | VERIFIED | OK | GAP | T1 | Add per-variable units. |
| `geo_circle_circumference` | Circumference of a Circle | VERIFIED | OK | GAP | T1 | Add per-variable units. |
| `geo_sector_area` | Area of a Circular Sector | VERIFIED | OK | GAP | T2 | Lists both `θ` (deg) and `θ_rad` (rad) simultaneously! Plain text says `theta_deg` vs display `θ`. Solver should take single angle + DEG/RAD toggle. |
| `geo_arc_length` | Arc Length of a Circle | VERIFIED | OK | GAP | T2 | Same dual `θ` / `θ_rad` & plain-text symbol drift (`theta_deg`) as `geo_sector_area`. |
| `geo_polygon_angles` | Sum of Interior Angles (Polygon) | VERIFIED | OK | OK | T1 | Clean integer input `n ≥ 3`. Optionally also display regular interior angle `S / n` in Phase 2B result card. |

### 6. Mensuration (11)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `men_cube_volume_sa` | Cube Volume & Surface Area | VERIFIED | OK | GAP | T2 | Multi-output (`V`, `SA`); add per-variable units. |
| `men_cuboid_volume_sa` | Rectangular Prism (Cuboid) | VERIFIED | COMP | GAP | T2 | Multi-output (`V`, `SA`); split `l, w, h`; add per-variable units. |
| `geo_cylinder_volume` | Volume of a Cylinder | VERIFIED | OK | GAP | T1 | Add per-variable units (`m` / `m³`). |
| `men_cylinder_sa` | Total Surface Area of a Cylinder | VERIFIED | OK | GAP | T1 | Add per-variable units. |
| `men_cone_volume` | Volume of a Right Circular Cone | VERIFIED | OK | GAP | T1 | Add per-variable units. |
| `men_cone_sa` | Total Surface Area of a Cone | VERIFIED | OK | GAP | T2 | `l` is derived from `r, h` (or user supplies `l` directly). Model two input modes: `(r, h)` vs `(r, l)`. |
| `geo_sphere_volume` | Volume of a Sphere | VERIFIED | OK | GAP | T1 | Add per-variable units. |
| `men_sphere_sa` | Surface Area of a Sphere | VERIFIED | OK | GAP | T1 | Add per-variable units. |
| `men_hemisphere_volume_sa` | Hemisphere Volume & Total Surface Area | VERIFIED | OK | GAP | T2 | Multi-output (`V`, `TSA`); add per-variable units. |
| `men_pyramid_volume` | Volume of a Pyramid | VERIFIED | OK | GAP | T1 | Ensure unit compatibility between base area `B` (`m²`) and height `h` (`m`). |
| `men_frustum_volume` | Volume of a Conical Frustum | VERIFIED | **COLL** | GAP | T1 | **P1 BUG:** `R` and `r` both derive variable ID **`"r"`**! Assign explicit IDs `radius_R` and `radius_r`. Note `r = 0` valid (cone). |

### 7. Trigonometry (12)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `trig_pythagorean_id` | Pythagorean Identity | VERIFIED | OK | OK | T4 | Identity (always `= 1`); unsuitable for scalar calculator (only verifier). |
| `trig_tangent_secant_id` | Tangent & Secant Identity | VERIFIED | OK | OK | T4 | Identity; note `RAD` pole guard needed if ever evaluated numerically (`cos(θ) ≈ 0`). |
| `trig_cot_cosec_id` | Cotangent & Cosecant Identity | VERIFIED | OK | OK | T4 | Identity; undefined at `θ = k·180°` (`sin(θ) = 0`). |
| `trig_law_sines` | Law of Sines | VERIFIED | **COLL**, COMP | GAP | T2 | **P1 BUG:** `"a, b, c"` & `"A, B, C"` both derive **`"a_b_c"`**! Split into 6 atomic vars. Must handle **SSA ambiguous case** (0/1/2 solutions), `A+B < 180°`, and DEG/RAD mode. |
| `trig_law_cosines` | Law of Cosines | VERIFIED | COMP | GAP | T2 | Split `a, b, c`. Solving for `C` requires clamping cosine arg to `[-1, 1]` and validating triangle inequality; DEG/RAD toggle required. |
| `trig_triangle_sas_area` | Triangle Area (SAS Trig Formula) | VERIFIED | COMP | GAP | T2 | Split `a, b`. Requires DEG/RAD angle unit selector and `0° < C < 180°` restriction. |
| `trig_sine_sum` | Sine Angle Addition | VERIFIED | COMP | OK | T2 | Split `α, β`; evaluates `sin(α + β)` with DEG/RAD mode (or keep as T4 identity). |
| `trig_cos_sum` | Cosine Angle Addition | VERIFIED | COMP | OK | T2 | Split `α, β`; DEG/RAD mode. |
| `trig_tan_sum` | Tangent Angle Addition | VERIFIED | COMP | OK | T2 | Split `α, β`; guard poles at `α, β, α+β = 90° + k·180°` in **both** DEG and RAD! |
| `trig_double_sin` | Double-Angle Sine | VERIFIED | OK | OK | T4 | Identity; optional evaluation helper in future. |
| `trig_double_cos` | Double-Angle Cosine | VERIFIED | OK | OK | T4 | Identity (3 equivalent forms). |
| `trig_deg_rad` | Degrees–Radians Conversion | VERIFIED | OK | OK | T4 | Bidirectional conversion; plain text uses `rad`/`deg` vs display `θ_rad`/`θ_deg` (symbol drift). Already covered by calculator angle tools. |

### 8. Coordinate Geometry (11)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `coord_distance` | Euclidean Distance Formula | VERIFIED | COMP | OK | T3 | Split `(x₁, y₁)` & `(x₂, y₂)` into 4 scalar inputs `x1, y1, x2, y2`. Use `hypot(dx, dy)` to avoid overflow/underflow. |
| `coord_distance_3d` | 3D Euclidean Distance | VERIFIED | COMP | OK | T3 | Split into 6 scalar inputs `x1, y1, z1, x2, y2, z2`; scale to avoid overflow. |
| `coord_midpoint` | Midpoint Formula | VERIFIED | COMP | OK | T3 | Split into 4 scalar inputs; returns structured point `(Mx, My)`. |
| `coord_section` | Section Formula (Internal Division) | VERIFIED | COMP | GAP | T3 | Split endpoints & ratio `m, n`. Clarify `m, n > 0` for internal division (negative values produce external division, conflicting with title!). Returns point `(Px, Py)`. |
| `coord_slope` | Slope of a Line | VERIFIED | COMP | OK | T3 | Split into 4 scalar inputs; guard `x₂ = x₁` (vertical line: undefined slope). |
| `coord_slope_intercept` | Slope-Intercept Line Equation | VERIFIED | COMP | N/A | T4 | Implicit line representation (`x, y` grouped). |
| `coord_point_slope` | Point-Slope Line Equation | VERIFIED | COMP, MISS | N/A | T4 | Implicit line representation; omits `x, y` from `variables`. |
| `coord_point_line_dist` | Perpendicular Distance (Point to Line) | VERIFIED | COMP | OK | T3 | Split into 5 scalar inputs `A, B, C, x0, y0`; use `hypot(A, B)` and reject `A = B = 0`. |
| `coord_circle_eq` | Standard Equation of a Circle | VERIFIED | COMP, MISS | OK | T4 | Implicit curve equation; omits `x, y`. |
| `coord_ellipse_eq` | Standard Equation of an Ellipse | VERIFIED | COMP, MISS | OK | T4 | Implicit conic equation; omits `x, y`. |
| `coord_parabola_vertex` | Vertex Form of a Parabola | VERIFIED | COMP, MISS | OK | T4 | Curve equation; omits `x, y`. |

### 9. Calculus (12)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `calc_power_deriv` | Power Rule (Derivative) | VERIFIED | OK | GAP | T4 | Symbolic rule. Add condition note: `x ≠ 0` when `n < 1` (and `n = 0` yields `0` for all `x`). |
| `calc_product_rule` | Product Rule | VERIFIED | COMP | N/A | T4 | Requires `FUNCTION` inputs (`u, v, u', v'`). Symbolic only. |
| `calc_quotient_rule` | Quotient Rule | VERIFIED | COMP | OK | T4 | Requires `FUNCTION` inputs. Symbolic only. |
| `calc_chain_rule` | Chain Rule | VERIFIED | OK | N/A | T4 | Requires `FUNCTION` inputs. Symbolic only. |
| `calc_exp_log_deriv` | Exponential & Natural Log Derivatives | VERIFIED | CONST | OK | T4 | Lists constant `e` as variable. Symbolic pair. |
| `calc_trig_deriv` | Sine & Cosine Derivatives | VERIFIED | OK | OK | T4 | Symbolic pair; radian condition accurately documented. |
| `calc_power_int` | Power Rule (Indefinite Integral) | VERIFIED | MISS | GAP | T4 | Omits `x` from `variables`; note `x > 0` for non-integer `n`. Symbolic only. |
| `calc_reciprocal_int` | Natural Log Integral | VERIFIED | OK | OK | T4 | Symbolic antiderivative rule. |
| `calc_exp_int` | Exponential Integral | VERIFIED | OK | OK | T4 | Symbolic antiderivative rule. |
| `calc_by_parts` | Integration by Parts | VERIFIED | MISS | N/A | T4 | Omits `v` and `du` from `variables`. Symbolic technique. |
| `calc_ftc` | Fundamental Theorem of Calculus | VERIFIED | **COLL**, COMP | OK | T4 | **P1 BUG:** `f` and `F` both derive variable ID **`"f"`**! Assign explicit IDs `func_f` and `antideriv_F`. Symbolic only. |
| `calc_taylor` | Maclaurin Series Expansion | VERIFIED | CONST, MISS | OK | T4 | Lists `n!` as variable instead of `n`. Infinite series; symbolic only. |

### 10. Statistics (9)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `prob_mean` | Arithmetic Mean | VERIFIED | OK | OK | T3 | Requires dynamic numeric dataset list `List<Double>` (non-empty). Use Kahan/pairwise sum for precision. |
| `stat_pop_variance` | Population Variance | VERIFIED | OK | OK | T3 | Requires dataset `List<Double>` (`N ≥ 1`). Use Welford's one-pass algorithm to avoid catastrophic cancellation! (`μ` is derived, not separate input.) |
| `stat_sample_variance` | Sample Variance | VERIFIED | OK | OK | T3 | Requires dataset (`n ≥ 2`); use Welford's algorithm (`x̄` is derived). |
| `prob_std_dev` | Sample Standard Deviation | VERIFIED | OK | OK | T3 | Requires dataset (`n ≥ 2`); `sqrt(sampleVariance)` via Welford's algorithm. |
| `stat_z_score` | Standard Score (Z-Score) | VERIFIED | OK | OK | T1 | Scalar inputs `(x, μ, σ)` with `σ > 0`. Clean T1 candidate! |
| `stat_coeff_variation` | Coefficient of Variation | VERIFIED | OK | OK | T1 | Scalar inputs `(s, x̄)` with `x̄ ≠ 0`. Clean T1 candidate! |
| `stat_iqr` | Interquartile Range (IQR) | VERIFIED | OK | GAP | T1 | Add restriction `Q₃ ≥ Q₁` (otherwise negative `IQR` contradicts `NON_NEGATIVE_REAL`!). |
| `stat_pearson_r` | Pearson Correlation Coefficient | VERIFIED | COMP | OK | T3 | Requires paired dataset `List<Pair<Double, Double>>` (`n ≥ 2`, non-zero variance in both). Clamp output to `[-1, 1]` against FP drift. |
| `stat_linear_regression` | Simple Linear Regression (Slope) | VERIFIED | MISS | OK | T3 | Omits `xᵢ, yᵢ, x̄, ȳ, x` from `variables`! Requires paired dataset input + returns slope `b₁` & intercept `b₀` (and optional prediction `ŷ`). |

### 11. Probability (10)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `prob_classical` | Classical Probability | VERIFIED | OK | GAP | T1 | Add constraint `n(A) ≤ n(S)` so `P(A)` cannot exceed `1`! |
| `prob_complement` | Complement Rule | VERIFIED | OK | OK | T1 | Enforce `0 ≤ P(A) ≤ 1`. |
| `prob_addition` | Addition Rule (General) | VERIFIED | **COLL**, MISS | GAP | T1 | **P1 BUG:** `"P(A ∪ B)"` and `"P(A ∩ B)"` both derive **`"p_a_b"`**! Also omits `P(A)` and `P(B)`! Enforce Fréchet bounds: `max(0, P(A)+P(B)-1) ≤ P(A∩B) ≤ min(P(A), P(B))`. |
| `prob_conditional` | Conditional Probability | VERIFIED | **COLL** | GAP | T1 | **P1 BUG:** `"P(A|B)"` and `"P(A ∩ B)"` both derive **`"p_a_b"`**! Enforce `0 ≤ P(A ∩ B) ≤ P(B)` so result stays in `[0, 1]`. |
| `prob_bayes` | Bayes' Theorem | VERIFIED | COMP | GAP | T2 | Split `P(A), P(B)`. Enforce `P(B|A) * P(A) ≤ P(B)` (consistency check so posterior ≤ 1!). |
| `prob_permutations` | Permutations | VERIFIED | MISS | OK | T2 | Missing output var `P(n, r)`. Do NOT compute `n! / (n-r)!` directly — use iterative product `n*(n-1)*...*(n-r+1)` (or `BigInteger`) to avoid overflow! |
| `prob_combinations` | Combinations | VERIFIED | MISS | OK | T2 | Missing output var `C(n, r)`. Use multiplicative symmetry `r = min(r, n-r)` or `BigInteger` (never naive `n!`). |
| `prob_expected_value` | Expected Value (Discrete) | VERIFIED | OK | GAP | T3 | Requires dynamic paired list `(xᵢ, pᵢ)`. Validate `|Σ pᵢ - 1| ≤ 1e-6` and all `pᵢ ≥ 0`. |
| `prob_binomial_dist` | Binomial Probability Distribution | VERIFIED | MISS | OK | T2 | Missing output var `P(X = k)`. Compute in **log-space** (`lgamma`) for large `n` and handle `p = 0`/`p = 1` explicitly (`0⁰ = 1`). |
| `prob_poisson_dist` | Poisson Probability Distribution | VERIFIED | CONST, MISS | OK | T2 | Lists `e` as variable; missing output var. Compute `exp(k * ln(λ) - λ - lgamma(k + 1))` in **log-space** to avoid `k!` / `λᵏ` overflow! |

### 12. Commercial Math (9)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `fin_simple_interest` | Simple Interest | VERIFIED | OK | GAP | T2 | Multi-output (`I`, `A`). `I`/`A` typed `NON_NEGATIVE_REAL`, yet `r` is `REAL` (negative `r` contradicts!). Clarify decimal vs `%` rate input. |
| `fin_compound_interest` | Compound Interest | VERIFIED | OK | GAP | T1 | Require `1 + r/n > 0` (or `r > -n`) so `pow` cannot yield `NaN` for non-integer `n*t`. Also clarify decimal vs `%` rate UI! |
| `fin_continuous_compound` | Continuous Compounding | VERIFIED | OK | GAP | T1 | Clarify decimal vs `%` rate input; guard `exp(r*t)` overflow. |
| `fin_profit_loss_pct` | Profit & Loss Percentage | VERIFIED | MISS | OK | T1 | Missing output var `Profit %`. Clarify output is `%` (signed). |
| `fin_gross_margin` | Gross Profit Margin | VERIFIED | MISS | OK | T1 | Missing output var `Margin %`. Clarify output is `%` (can be negative if Cost > Revenue). |
| `fin_discount` | Discount & Sale Price | VERIFIED | MISS | GAP | T1 | Missing output var `Sale Price`. Inconsistent unit convention (`d` is `%` here vs decimal `r` in interest formulas!). |
| `fin_cagr` | Compound Annual Growth Rate (CAGR) | VERIFIED | MISS | OK | T1 | Missing output var `CAGR`. Use `expm1(ln(EV / BV) / n)` for precision when `EV ≈ BV`; guard very small `n`. |
| `fin_emi` | Loan Payment (EMI) Formula | VERIFIED | OK | GAP | T2 | Requires explicit **`r == 0` branch** (`EMI = P / n`) and `expm1(n * log1p(r))` for small `r` stability! Clarify periodic vs annual rate clearly in UI. |
| `fin_present_value` | Present Value (Single Lump Sum) | VERIFIED | OK | GAP | T2 | `n` typed `NON_NEGATIVE_REAL`; if `n` allowed to be fractional, `r > -1` guarantees positive base. Guard overflow/underflow for large `n`. |

### 13. Physics (14)

| ID | Formula Name | Math | Meta | Unit/Dom | Readiness | Issues & Recommended Corrections |
| :--- | :--- | :-: | :-: | :-: | :-: | :--- |
| `phys_kinematics_v` | Final Velocity (Constant Acceleration) | VERIFIED | OK | OK | T1 | Clean T1 solver; add unit conversions for `km/h`, `mph`, `ft/s` later. |
| `phys_kinematics` | Kinematic Displacement | VERIFIED | OK | OK | T1 | Clean T1 solver; consistent SI units documented. |
| `phys_kinematics_v2` | Velocity–Displacement Equation | VERIFIED | OK | GAP | T2 | Solving for `v` produces **`±√(...)`** (two branches) and requires `v₀² + 2·a·s ≥ 0`. |
| `phys_newton2` | Newton's Second Law | VERIFIED | OK | OK | T1 | Clean T1 solver; `FORCE` category missing from `UnitConverterEngine`. |
| `phys_momentum` | Linear Momentum | VERIFIED | OK | OK | T1 | Clean T1 solver. |
| `phys_work` | Mechanical Work | VERIFIED | OK | GAP | T2 | Requires DEG/RAD toggle for `θ` (not specified on `VariableDefinition`). `ENERGY` unit category missing from `UnitConverterEngine`. |
| `phys_kinetic` | Kinetic Energy | VERIFIED | OK | GAP | T1 | Description says "Speed", type is `REAL` (use `NON_NEGATIVE_REAL` for speed, or clarify "Velocity/Speed"). |
| `phys_potential` | Gravitational Potential Energy | VERIFIED | OK | GAP | T2 | `g` should support a pre-filled default constant (`9.80665` or `9.81 m/s²`, user-editable). |
| `phys_power` | Mechanical Power | VERIFIED | COMP | GAP | T2 | Split `F, v`. Multi-form equation (`W/t` OR `F·v`) requires solver input-mode selector. |
| `phys_gravitation` | Newton's Law of Gravitation | VERIFIED | COMP, CONST | GAP | T2 | Split `m₁, m₂`; mark `G` as universal constant (`6.67430×10⁻¹¹ N·m²/kg²`, CODATA 2018) rather than user input. Guard extreme astronomical overflow/underflow. |
| `phys_density` | Density Formula | VERIFIED | OK | OK | T1 | Clean T1 solver; note unit mismatch risk (`g/cm³` vs `kg/m³`). |
| `phys_ohm` | Ohm's Law | VERIFIED | OK | GAP | T1 | `R` typed `NON_NEGATIVE_REAL` — allow `R > 0` when solving for `I = V / R` to prevent division by zero! |
| `phys_electric_power` | Electrical Power | VERIFIED | OK | GAP | T2 | Multi-form equation (`V·I`, `I²·R`, `V²/R`) requires input-mode selector. Add `R > 0` for `V²/R`. |
| `phys_wave` | Wave Speed Equation | VERIFIED | OK | OK | T1 | Clean T1 solver; all 3 vars `POSITIVE_REAL`. |

---

## D. Critical Findings (Ranked by Severity)

### P0 — Mathematically Incorrect or Dangerous (0)
- **None.** All 139 core mathematical statements are accurate under their standard assumptions.

### P1 — Calculation-Blocking Ambiguity or Missing Metadata (10)
1. **`deriveVariableId(symbol)` collisions in 7 formulas** (`FormulaModels.kt:202–215`): Case-folding and operator stripping cause duplicate IDs inside `log_half_life` (`t`/`T` → `t`), `geo_equilateral_area` (`A`/`a` → `a`), `men_frustum_volume` (`R`/`r` → `r`), `trig_law_sines` (`a, b, c`/`A, B, C` → `a_b_c`), `calc_ftc` (`f`/`F` → `f`), `prob_addition` (`P(A ∪ B)`/`P(A ∩ B)` → `p_a_b`), and `prob_conditional` (`P(A|B)`/`P(A ∩ B)` → `p_a_b`). Any map keyed by variable ID will silently overwrite one variable with another.
2. **Zero `calculationSpec` definitions (`0 / 139`)**: No formula currently defines its executable mapping, target output(s), input list, or input modes.
3. **63 composite `VariableDefinition` rows across 47 formulas**: Packing multiple symbols into one record (`"a, b, c"`, `"(x₁, y₁), (x₂, y₂)"`, `"m : n"`) breaks 1:1 typed input generation.
4. **Missing output/input variables on 17+ formulas**: Formulas like `arith_percent_change`, `arith_percent_error`, `alg_log_base`, `alg_det_2x2`, `seq_sum_*`, `stat_linear_regression`, `prob_addition`, `prob_permutations`, `prob_combinations`, `prob_binomial_dist`, `prob_poisson_dist`, `fin_profit_loss_pct`, `fin_gross_margin`, `fin_discount`, `fin_cagr`, and `calc_by_parts` omit outputs or inputs needed by a solver.
5. **Single-target `FormulaCalculationSpec` limitation** (`FormulaModels.kt:150–155`): Cannot represent multi-output formulas (`alg_quadratic`, `alg_cramer_2x2`, `geo_rectangle_area`, `men_cube_volume_sa`, `men_hemisphere_volume_sa`, `fin_simple_interest`, `coord_midpoint`, `coord_section`) or multi-form equations (`men_cone_sa`, `phys_power`, `phys_electric_power`).
6. **Constants and dummy indices modeled as `VariableDefinition`s**: `e` (`log_natural_identities`, `calc_exp_log_deriv`, `prob_poisson_dist`), `G` (`phys_gravitation`), `n!` (`calc_taylor`), and `k` (`seq_sum_*`) lack a `VariableRole` distinguishing `INPUT`, `OUTPUT`, `CONSTANT`, `INTERMEDIATE`, and `INDEX`.
7. **Domain/constraint gaps that allow invalid outputs**: `prob_classical` (`n(A) ≤ n(S)`), `prob_addition` (Fréchet bounds), `prob_conditional` (`P(A∩B) ≤ P(B)`), `prob_bayes` (`P(B|A)·P(A) ≤ P(B)`), `stat_iqr` (`Q₃ ≥ Q₁`), `geo_pythagorean` (leg solve `c > b`), `fin_simple_interest` (negative `r` vs `NON_NEGATIVE_REAL` `I`), `fin_compound_interest` (`1 + r/n > 0`), `phys_ohm` (`R = 0` when solving for `I`).
8. **`MathEngine.kt` limitations for formula execution**:
   - `Double.pow(-8.0, 1.0/3.0)` returns `NaN` (breaks odd roots of negative bases in `alg_radical_rule`).
   - `tan` checks singularities in `DEG` only, **not** `RAD` (`π/2 + kπ`).
   - Division guard `abs(b) < 1e-15` silently rejects legitimate small physics values (e.g., `1e-20`).
   - Factorial hard-capped at `100` (insufficient for combinatorics/Poisson without iterative or log-space algorithms).
   - `preprocessPercentages` uses commercial calculator semantics (`A + B%`), unsafe for scientific formula evaluation.
   - Tokenizer rejects Greek symbols, subscripts, commas, `Σ`, `∫`, and `±` (correctly reinforcing: **never parse display strings**).
9. **`UnitConverterEngine.kt` lacks physical unit categories**: Currently supports 7 categories (`LENGTH`, `AREA`, `VOLUME`, `MASS`, `TEMPERATURE`, `TIME`, `SPEED`). Missing `FORCE` (N), `ENERGY` (J), `POWER` (W), `ELECTRICAL` (V, A, Ω), `FREQUENCY` (Hz), `DENSITY` (kg/m³), and `ANGLE` (° ↔ rad).
10. **Missing dataset & coordinate input types**: `VariableDataType` lacks `NUMBER_LIST` and `PAIRED_NUMBER_LIST` (and `COORDINATE_POINT` bundles 2–3 scalars without component metadata), blocking 14 Tier 3 formulas.

### P2 — Quality, Precision & Domain Improvements (11)
1. **Display vs. `plainTextExpression` symbol drift (4 formulas):** `alg_discriminant` (`Δ` vs `D`), `geo_sector_area` & `geo_arc_length` (`θ` vs `theta_deg`), `trig_deg_rad` (`θ_rad`/`θ_deg` vs `rad`/`deg`).
2. **Inconsistent rate/percentage convention in Commercial Math:** `fin_simple_interest`, `fin_compound_interest`, `fin_continuous_compound`, `fin_emi`, `fin_present_value` use decimal `r`, while `fin_discount`, `fin_profit_loss_pct`, `fin_gross_margin`, and `arith_percentage` use `0–100` percentages.
3. **Numerical stability risks:** `alg_quadratic` (catastrophic cancellation for `b² >> 4ac`), `geo_heron` (thin-triangle cancellation), `fin_emi` (small `r` cancellation + missing `r = 0` branch), `fin_cagr` (`EV ≈ BV`), `stat_pop_variance`/`stat_sample_variance`/`prob_std_dev` (one-pass Welford algorithm needed), `prob_binomial_dist`/`prob_poisson_dist` (log-space `lgamma` required).
4. **Overflow/underflow risks:** `prob_permutations`/`prob_combinations` (`n!`), `seq_sum_cubes` (`Long` overflow above `n ≈ 92,000`), `coord_distance`/`coord_distance_3d`/`coord_point_line_dist` (use `hypot`).
5. **`alg_quadratic` & `alg_vieta` output type mismatch:** Typed as `REAL` even though `Δ < 0` yields complex conjugate roots.
6. **`coord_section` naming vs. restriction mismatch:** Restriction allows `m + n ≠ 0` (external division), while title specifies "Internal Division" (`m, n > 0`).
7. **`geo_sector_area` & `geo_arc_length` duplicate angle inputs:** Both `θ` (deg) and `θ_rad` (rad) appear as separate `VariableDefinition` rows in the same entry.
8. **`arith_percent_change` denominator convention:** Uses `|Old|` (differs from some finance/math texts that use `Old`); make explicit in solver help text.
9. **`phys_gravitation` constant precision:** Description lists `6.674×10⁻¹¹` (4 sig figs); solver should use CODATA `6.67430×10⁻¹¹ N·m²/kg²`.
10. **`phys_kinetic` wording vs. type:** Description says "Speed", variable type is `REAL` (`NON_NEGATIVE_REAL` is cleaner).
11. **`alg_radical_rule` & `alg_exponent_power` zero-base gap:** Add `a ≠ 0` when exponent is negative (`m < 0` or `n < 0`).

### P3 — Optional Refinements (6)
1. **`FormulaEntry.shortDescription` default:** `explanation.substringBefore(".")` risks splitting on decimals (e.g., `9.81`, `1.5`) or abbreviations (`e.g.`) in future entries.
2. **Per-variable `unitDimension` metadata missing on Geometry/Mensuration:** Formula-level `units` strings exist (40/139), but individual variables lack structured dimension keys (only 22/139 have per-variable units).
3. **`calc_power_deriv` edge note:** Add explicit note for `x = 0` when `n < 1`.
4. **Search scope expansion (Phase 3+):** `FormulaCatalog.filter` still excludes variable symbols/descriptions and `units` strings.
5. **Regular polygon extension:** `geo_polygon_angles` solver could display optional derived value `S / n` (each interior angle for a regular polygon).
6. **Exact fraction / symbolic output modes:** Future enhancement beyond IEEE-754 decimal results.

---

## E. Recommended Calculation Engine Architecture (Phase 2B)

> **Core Principle:** Keep display notation (`expression`), accessible notation (`plainTextExpression`), and executable Kotlin solver code **100% separate**. Never parse strings, use `eval`, or branch on formula display names.

### 1. Recommended Data-Model Refinements

```kotlin
enum class VariableRole { INPUT, OUTPUT, CONSTANT, INTERMEDIATE, INDEX }

enum class CalculationReadiness {
    DIRECT_NUMERIC,       // Tier 1
    NUMERIC_SPECIAL,      // Tier 2
    STRUCTURED_INPUT,     // Tier 3
    REFERENCE_ONLY        // Tier 4
}

enum class UnitDimension {
    NONE, LENGTH, AREA, VOLUME, MASS, TIME, SPEED,
    ACCELERATION, FORCE, ENERGY, POWER, DENSITY,
    ANGLE, FREQUENCY, VOLTAGE, CURRENT, RESISTANCE, PERCENT, RATE_PER_TIME
}

sealed interface FormulaInputSchema {
    data class Scalar(val variableId: String, val type: VariableDataType, val dimension: UnitDimension = UnitDimension.NONE, val defaultConstant: Double? = null) : FormulaInputSchema
    data class NumberList(val variableId: String, val minSize: Int = 1) : FormulaInputSchema
    data class PairedList(val xVariableId: String, val yVariableId: String, val minSize: Int = 1, val requireUnitWeightSum: Boolean = false) : FormulaInputSchema
}

data class SolverMode(
    val modeId: String,                      // e.g., "solve_hypotenuse", "solve_leg_a", "cone_from_height"
    val label: String,                       // e.g., "Solve for c (hypotenuse)"
    val inputs: List<FormulaInputSchema>,
    val outputVariableIds: List<String>,
    val requiresAngleUnit: Boolean = false
)

data class FormulaCalculationSpec(
    val formulaId: String,
    val readiness: CalculationReadiness,
    val modes: List<SolverMode>,
    val supportsUnitConversion: Boolean = false,
    val notes: List<String> = emptyList()
)
```

### 2. Typed Execution Registry (Explicit Kotlin Implementations)

```kotlin
sealed interface SolverValue {
    data class Scalar(val value: Double, val unit: String? = null) : SolverValue
    data class Complex(val real: Double, val imaginary: Double) : SolverValue
    data class Point2D(val x: Double, val y: Double) : SolverValue
    data class MultiScalar(val values: Map<String, Double>) : SolverValue
    data class RootSet(val label: String, val roots: List<SolverValue>) : SolverValue
    data class TextLabel(val text: String) : SolverValue
}

sealed interface FormulaCalculationResult {
    data class Success(
        val primaryOutput: SolverValue,
        val secondaryOutputs: Map<String, SolverValue> = emptyMap(),
        val warnings: List<String> = emptyList()
    ) : FormulaCalculationResult
    data class ValidationError(val fieldId: String?, val message: String) : FormulaCalculationResult
    data class DomainError(val message: String) : FormulaCalculationResult
    data class OverflowError(val message: String) : FormulaCalculationResult
}

fun interface FormulaSolver {
    fun solve(request: FormulaSolveRequest): FormulaCalculationResult
}

object FormulaSolverRegistry {
    // Explicit map keyed strictly by (formulaId, modeId) — NEVER by display name or expression string
    fun findSolver(formulaId: String, modeId: String): FormulaSolver? = ...
}
```

### 3. Validation & Error-Handling Pipeline
1. **Parse inputs safely** (trim, normalize `−` to `-`, reject empty / non-numeric / `NaN` / `∞` strings).
2. **Validate variable types** (`POSITIVE_REAL > 0`, `NON_NEGATIVE_REAL ≥ 0`, `INTEGER`, `PROBABILITY ∈ [0, 1]`, integer caps for exact factorials).
3. **Convert units to SI/canonical base** via `UnitConverterEngine` **before** running math (never mix e.g. `cm` and `m` silently!).
4. **Validate cross-variable domain rules** (triangle inequality, `c > b`, `n(A) ≤ n(S)`, Fréchet probability bounds, `Q₃ ≥ Q₁`, `A² + B² > 0`, `|r| < 1`, `r > -n`).
5. **Execute deterministic, numerically stable Kotlin implementation** (`hypot`, `expm1`/`log1p`, Welford's variance, `lgamma` log-space PMFs, Kahan Heron's formula, Citardauq quadratic formula, explicit `r = 0` / `r = 1` limits).
6. **Guard output finiteness** (`isNaN()`, `isInfinite()` → `OverflowError` / `DomainError`, never return raw `"NaN"` or `"Infinity"` to UI).
7. **Convert output back to selected display unit** and format via `NumberFormatter` (keeping raw numeric result separate from formatted string!).

### 4. Separation of Mathematical Invalidity vs. Implementation Errors
- **Mathematical Invalidity (`DomainError` / `ValidationError`):** division by zero, negative square root (where complex roots aren't supported), non-positive log argument, violated triangle inequality, `|r| ≥ 1` on infinite GP, probability outside `[0, 1]`, `n(A) > n(S)`. Show clear educational guidance (e.g., *"For a right triangle, the hypotenuse c must be strictly greater than leg b."*).
- **Implementation / Numeric Limit (`OverflowError`):** `exp(800)` overflow, finite-input `Double.MAX_VALUE` exceedance, extreme `Double` underflow. Show clear range error (*"Result exceeds numeric range"*), never silently clamp to `0` or crash.

---

## F. Implementation Readiness Checklist (Must Complete Before Phase 2B UI)

- [ ] Fix all **7 `deriveVariableId` collisions** by supplying explicit atomic `id`s on those 7 formulas (and add a unit test asserting zero intra-formula variable ID collisions across all 139 entries!).
- [ ] Add `VariableRole` (`INPUT`, `OUTPUT`, `CONSTANT`, `INTERMEDIATE`, `INDEX`) and split composite `VariableDefinition`s on all Tier 1–3 formulas into atomic variables.
- [ ] Add missing output/input variable definitions on the 17+ affected formulas (without changing any `FormulaEntry.id`).
- [ ] Resolve the 4 `plainTextExpression` symbol-drift entries (`alg_discriminant`, `geo_sector_area`, `geo_arc_length`, `trig_deg_rad`).
- [ ] Upgrade `FormulaCalculationSpec` to support `SolverMode`s, `FormulaInputSchema` (scalars + datasets + pairs), `UnitDimension`, `defaultConstant`, and `CalculationReadiness`.
- [ ] Extend `UnitConverterEngine` (or add a dedicated `FormulaUnitSupport` layer) for `ANGLE` (° ↔ rad) before enabling trig/sector/work calculators.
- [ ] Clarify decimal vs. `%` rate conventions in Commercial Math (`r` input labeled clearly as e.g. `Annual rate (%)` divided by 100 in solver, or decimal with explicit hint).

---

## G. Recommended Implementation Order (Dependency-Aware Roadmap)

1. **Stage 2B-1 — Schema & Catalogue Metadata Hardening (No UI):**
   - Fix all 7 variable ID collisions, split composite vars on T1–T3, add `VariableRole` & missing outputs, fix 4 plain-text drifts, add unit-test gate for zero intra-formula variable ID collisions and valid `calculationSpec` references.
2. **Stage 2B-2 — Core Calculation Engine & Numerically Stable Math Library (No UI):**
   - Implement `SolverValue`, `FormulaCalculationResult`, `FormulaSolver`, `FormulaSolverRegistry`, shared numeric helpers (`hypot`, `lgamma`, `expm1`/`log1p`, Welford variance, Kahan Heron, Citardauq quadratic, signed odd root, DEG/RAD trig pole guards).
   - Unit-test every single solver against known analytical values, boundary values, domain errors, and overflow cases.
3. **Stage 2B-3 — Tier 1 Direct Numeric Solvers (52 formulas):**
   - Wire clean, deterministic Kotlin solvers + `FormulaCalculatorViewModel` + minimal M3 calculator sheet/panel strictly behind a `calculationSpec` capability check (Tier 4 stays cleanly read-only!).
4. **Stage 2B-4 — Tier 2 Special-Handling Solvers (37 formulas):**
   - Add multi-output cards, complex-root quadratic display, DEG/RAD toggle, SSA ambiguous triangle solver, multi-mode selectors (`men_cone_sa`, `phys_power`, `phys_electric_power`, `geo_pythagorean`), `r = 0`/`r = 1` limit branches, log-space Binomial/Poisson, and default constants (`g`, `G`).
5. **Stage 2B-5 — Tier 3 Dataset & Coordinate Solvers (14 formulas):**
   - Build reusable comma/newline dataset entry & paired `(x, y)` table inputs for Statistics, Probability expected value, and Coordinate Geometry.
6. **Stage 2B-6 — Extended Physics Unit Conversion Integration:**
   - Extend `UnitConverterEngine` with `FORCE`, `ENERGY`, `POWER`, `DENSITY`, `FREQUENCY`, `ELECTRICAL` (`V`, `A`, `Ω`), and `ANGLE`, then turn on `supportsUnitConversion = true` selectively.

---

*Audit completed strictly read-only. Zero source files modified. Ready for review and approval before Phase 2B implementation.*
