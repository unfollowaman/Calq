# CALQ — Formula Library Phase 1 Report

> **Phase 1:** Formula Library Architecture & Content Expansion (executed implementation report).

---

## 1. Initial Architecture Findings

Inspection of the existing CALQ codebase prior to Phase 1 changes revealed:

- **Catalogue & Data Model (`app/src/main/java/com/example/data/FormulaCatalog.kt`):**
  - Single 514-line Kotlin `object` containing a flat hardcoded `allFormulas` list.
  - `FormulaCategory` held only `displayName: String` (no stable ID, description, ordering key, or icon identifier).
  - `VariableDefinition` held only `symbol` and `description` (no stable variable ID, semantic type, unit, or restriction metadata).
  - `FormulaEntry` lacked alternate names/aliases, plain-text representation, short description, mathematical conditions, special cases, executable calculation spec placeholder, worked-example structures, and explicit ordering.
- **Bookmark Persistence (`FormulaBookmarkEntity.kt`, `FormulaBookmarkDao.kt`, `FormulaBookmarkRepository.kt`):**
  - Room database `calq_history.db` (v2) stores bookmarks in table `formula_bookmarks` keyed directly by `formulaId: String` (PRIMARY KEY) and `bookmarkedAt: Long`.
  - No name-based or list-index references existed.
- **State Management (`app/src/main/java/com/example/viewmodel/FormulaLibraryViewModel.kt`):**
  - Exposed `FormulaLibraryUiState` delegating filtering to `FormulaCatalog.filter(...)` and observing Room bookmark IDs.
  - Lacked a catalogue-driven `categories` list and stable-ID detail lookup helper (`openFormulaById`).
- **UI (`app/src/main/java/com/example/ui/FormulaLibraryScreen.kt`):**
  - Used `FormulaCategory.entries` directly for filter chips, single-line ellipsis on list-row titles, fixed `84.dp` variable symbol column, and a `SpaceBetween` `Typical units` row susceptible to crowding on long unit strings.
- **Existing Tests:**
  - `FormulaLibraryTest.kt` (3 unit tests covering count >= 30, uniqueness, search/category filtering, bookmark persistence).
  - `FoundationAndPersistenceTest.kt` (Room v1→v2 migration and schema checks).
  - No Compose/Robolectric UI test specifically exercising Formula Library existed.

---

## 2. Previous Category and Formula Counts

- **Previous Categories:** **7** (`ALGEBRA`, `GEOMETRY`, `TRIGONOMETRY`, `COORDINATE_GEOMETRY`, `CALCULUS`, `PROBABILITY_STATISTICS`, `PHYSICS`)
- **Previous Formulas:** **38** (Algebra: 6, Geometry: 6, Trigonometry: 5, Coordinate Geometry: 5, Calculus: 5, Probability & Statistics: 5, Physics: 6)

---

## 3. Final Category List

All categories are defined in `FormulaCategory` (`FormulaModels.kt`) with stable `id`, `displayName`, `description`, `displayOrder`, and decoupled `iconKey`:

| Order | Enum Constant | Stable ID | Display Name | Icon Key | Description |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | `ARITHMETIC` | `arithmetic` | Arithmetic | `percent` | Percentages, ratios, proportions, weighted averages, and exponent basics. |
| 2 | `ALGEBRA` | `algebra` | Algebra | `functions` | Equations, factoring, polynomials, radicals, and 2x2 linear systems. |
| 3 | `LOGARITHMS` | `logarithms` | Logarithms | `superscript` | Logarithm laws, base conversion, and exponential growth or decay. |
| 4 | `SEQUENCES_SERIES` | `sequences_series` | Sequences & Series | `format_list_numbered` | Arithmetic, geometric, and harmonic progressions and finite sums. |
| 5 | `GEOMETRY` | `geometry` | Geometry | `change_history` | Two-dimensional plane figures, triangles, circles, and polygons. |
| 6 | `MENSURATION` | `mensuration` | Mensuration | `view_in_ar` | Three-dimensional surface area and volume formulas. |
| 7 | `TRIGONOMETRY` | `trigonometry` | Trigonometry | `waves` | Identities, angle formulas, conversions, and triangle laws. |
| 8 | `COORDINATE_GEOMETRY` | `coordinate_geometry` | Coordinate Geometry | `grid_on` | Cartesian lines, distances, midpoints, circles, and conic sections. |
| 9 | `CALCULUS` | `calculus` | Calculus | `timeline` | Differentiation rules, integration techniques, and series expansions. |
| 10 | `STATISTICS` | `statistics` | Statistics | `bar_chart` | Measures of center, dispersion, correlation, and linear regression. |
| 11 | `PROBABILITY` | `probability` | Probability | `casino` | Combinatorics, conditional probability, and discrete distributions. |
| 12 | `COMMERCIAL_MATH` | `commercial_math` | Commercial Math | `account_balance` | Interest, compounding, discounts, margins, CAGR, and loan payments. |
| 13 | `PHYSICS` | `physics` | Physics | `bolt` | Kinematics, mechanics, energy, gravitation, electricity, and waves. |

> **Taxonomy Refinements (all original formula IDs preserved verbatim):**
> - `PROBABILITY_STATISTICS` was split into `STATISTICS` and `PROBABILITY` for clearer scope without overcrowding a single chip.
> - `alg_log_base` was placed in `LOGARITHMS` (ID preserved).
> - `alg_arith_series` and `alg_geom_series` were placed in `SEQUENCES_SERIES` (IDs preserved).
> - `geo_sphere_volume` and `geo_cylinder_volume` were placed in `MENSURATION` (IDs preserved).

---

## 4. Formula Count per Category

| Category | Formula Count |
| :--- | :-: |
| Arithmetic | 9 |
| Algebra | 12 |
| Logarithms | 8 |
| Sequences & Series | 9 |
| Geometry | 13 |
| Mensuration | 11 |
| Trigonometry | 12 |
| Coordinate Geometry | 11 |
| Calculus | 12 |
| Statistics | 9 |
| Probability | 10 |
| Commercial Math | 9 |
| Physics | 14 |
| **Total** | **139** |

---

## 5. Total Final Formula Count

- **Total Categories:** **13** (up from 7; **+6 categories**)
- **Total Formulas:** **139** (up from 38; **+101 new formulas**)
- **Preserved Existing Formulas:** **38 / 38** (100% of original stable IDs retained)
- **Duplicate IDs / Names / Expressions:** **0**

---

## 6. Newly Added Formulas (101)

### Arithmetic (+9)
- `arith_percentage` — Percentage Calculation
- `arith_percent_change` — Percentage Change
- `arith_percent_error` — Percentage Error
- `arith_ratio_proportion` — Cross-Multiplication (Proportion)
- `arith_unit_rate` — Unit Rate
- `arith_average_speed` — Average Speed (Equal Distances)
- `arith_weighted_avg` — Weighted Average
- `arith_lcm_gcd` — LCM and GCD Identity
- `arith_exponent_product` — Laws of Exponents (Product & Quotient)

### Algebra (+9)
- `alg_discriminant` — Quadratic Discriminant
- `alg_vieta` — Vieta's Formulas (Quadratic)
- `alg_binomial_cube` — Binomial Cube
- `alg_sum_diff_cubes` — Sum & Difference of Cubes
- `alg_binomial_theorem` — Binomial Theorem
- `alg_exponent_power` — Power of a Power Rule
- `alg_radical_rule` — Fractional Exponent Identity
- `alg_det_2x2` — 2×2 Matrix Determinant
- `alg_cramer_2x2` — Cramer's Rule (2×2 Linear System)

### Logarithms (+7)
- `log_definition` — Logarithm–Exponent Equivalence
- `log_product_rule` — Logarithm Product Rule
- `log_quotient_rule` — Logarithm Quotient Rule
- `log_power_rule` — Logarithm Power Rule
- `log_natural_identities` — Natural Log Inverse Identities
- `log_exp_growth` — Exponential Growth & Decay
- `log_half_life` — Half-Life Formula

### Sequences & Series (+7)
- `seq_arith_nth` — Arithmetic Progression nth Term
- `seq_geom_nth` — Geometric Progression nth Term
- `seq_geom_infinite` — Infinite Geometric Series Sum
- `seq_harmonic_mean` — Harmonic Mean (Two Numbers)
- `seq_sum_natural` — Sum of First n Natural Numbers
- `seq_sum_squares` — Sum of First n Squares
- `seq_sum_cubes` — Sum of First n Cubes

### Geometry (+9)
- `geo_triangle_area` — Area of a Triangle (Base–Height)
- `geo_equilateral_area` — Area of an Equilateral Triangle
- `geo_rectangle_area` — Area & Perimeter of a Rectangle
- `geo_parallelogram_area` — Area of a Parallelogram
- `geo_trapezoid_area` — Area of a Trapezoid
- `geo_rhombus_area` — Area of a Rhombus
- `geo_sector_area` — Area of a Circular Sector
- `geo_arc_length` — Arc Length of a Circle
- `geo_polygon_angles` — Sum of Interior Angles (Polygon)

### Mensuration (+9)
- `men_cube_volume_sa` — Cube Volume & Surface Area
- `men_cuboid_volume_sa` — Rectangular Prism (Cuboid)
- `men_cylinder_sa` — Total Surface Area of a Cylinder
- `men_cone_volume` — Volume of a Right Circular Cone
- `men_cone_sa` — Total Surface Area of a Cone
- `men_sphere_sa` — Surface Area of a Sphere
- `men_hemisphere_volume_sa` — Hemisphere Volume & Total Surface Area
- `men_pyramid_volume` — Volume of a Pyramid
- `men_frustum_volume` — Volume of a Conical Frustum

### Trigonometry (+7)
- `trig_tangent_secant_id` — Tangent & Secant Identity
- `trig_cot_cosec_id` — Cotangent & Cosecant Identity
- `trig_triangle_sas_area` — Triangle Area (SAS Trig Formula)
- `trig_cos_sum` — Cosine Angle Addition
- `trig_tan_sum` — Tangent Angle Addition
- `trig_double_sin` — Double-Angle Sine
- `trig_deg_rad` — Degrees–Radians Conversion

### Coordinate Geometry (+6)
- `coord_distance_3d` — 3D Euclidean Distance
- `coord_section` — Section Formula (Internal Division)
- `coord_slope_intercept` — Slope-Intercept Line Equation
- `coord_point_line_dist` — Perpendicular Distance (Point to Line)
- `coord_ellipse_eq` — Standard Equation of an Ellipse
- `coord_parabola_vertex` — Vertex Form of a Parabola

### Calculus (+7)
- `calc_quotient_rule` — Quotient Rule
- `calc_exp_log_deriv` — Exponential & Natural Log Derivatives
- `calc_trig_deriv` — Sine & Cosine Derivatives
- `calc_reciprocal_int` — Natural Log Integral
- `calc_exp_int` — Exponential Integral
- `calc_by_parts` — Integration by Parts
- `calc_taylor` — Maclaurin Series Expansion

### Statistics (+7)
- `stat_pop_variance` — Population Variance
- `stat_sample_variance` — Sample Variance
- `stat_z_score` — Standard Score (Z-Score)
- `stat_coeff_variation` — Coefficient of Variation
- `stat_iqr` — Interquartile Range (IQR)
- `stat_pearson_r` — Pearson Correlation Coefficient
- `stat_linear_regression` — Simple Linear Regression (Slope)

### Probability (+7)
- `prob_classical` — Classical Probability
- `prob_complement` — Complement Rule
- `prob_addition` — Addition Rule (General)
- `prob_conditional` — Conditional Probability
- `prob_expected_value` — Expected Value (Discrete)
- `prob_binomial_dist` — Binomial Probability Distribution
- `prob_poisson_dist` — Poisson Probability Distribution

### Commercial Math (+9)
- `fin_simple_interest` — Simple Interest
- `fin_compound_interest` — Compound Interest
- `fin_continuous_compound` — Continuous Compounding
- `fin_profit_loss_pct` — Profit & Loss Percentage
- `fin_gross_margin` — Gross Profit Margin
- `fin_discount` — Discount & Sale Price
- `fin_cagr` — Compound Annual Growth Rate (CAGR)
- `fin_emi` — Loan Payment (EMI) Formula
- `fin_present_value` — Present Value (Single Lump Sum)

### Physics (+8)
- `phys_kinematics_v` — Final Velocity (Constant Acceleration)
- `phys_kinematics_v2` — Velocity–Displacement Equation
- `phys_momentum` — Linear Momentum
- `phys_work` — Mechanical Work
- `phys_power` — Mechanical Power
- `phys_gravitation` — Newton's Law of Gravitation
- `phys_density` — Density Formula
- `phys_electric_power` — Electrical Power

---

## 7. Preserved Existing Formulas (38 / 38)

Every original formula ID and mathematical expression was retained verbatim and enriched with `aliases`, `plainTextExpression`, structured variable `type`/`unit`/`restriction`, and `conditions`/`specialCases` where applicable:

- **Algebra (3 kept in Algebra):** `alg_quadratic`, `alg_diff_squares`, `alg_binomial_sq`
- **Logarithms (1 moved from Algebra):** `alg_log_base`
- **Sequences & Series (2 moved from Algebra):** `alg_arith_series`, `alg_geom_series`
- **Geometry (4 kept in Geometry):** `geo_pythagorean`, `geo_circle_area`, `geo_circle_circumference`, `geo_heron`
- **Mensuration (2 moved from Geometry):** `geo_sphere_volume`, `geo_cylinder_volume`
- **Trigonometry (5 kept in Trigonometry):** `trig_pythagorean_id`, `trig_law_sines`, `trig_law_cosines`, `trig_sine_sum`, `trig_double_cos`
- **Coordinate Geometry (5 kept in Coordinate Geometry):** `coord_distance`, `coord_midpoint`, `coord_slope`, `coord_point_slope`, `coord_circle_eq`
- **Calculus (5 kept in Calculus):** `calc_power_deriv`, `calc_product_rule`, `calc_chain_rule`, `calc_power_int`, `calc_ftc`
- **Statistics (2 moved from Probability & Statistics):** `prob_mean`, `prob_std_dev`
- **Probability (3 moved from Probability & Statistics):** `prob_permutations`, `prob_combinations`, `prob_bayes`
- **Physics (6 kept in Physics):** `phys_newton2`, `phys_kinetic`, `phys_potential`, `phys_kinematics`, `phys_ohm`, `phys_wave`

---

## 8. Data-Model Changes

Added `app/src/main/java/com/example/data/FormulaModels.kt` containing:

- **`FormulaCategory`:** Upgraded enum with `id`, `displayName`, `description`, `displayOrder`, `iconKey`, `ordered`, and `fromId(id)`.
- **`VariableDataType`:** Enum (`REAL`, `POSITIVE_REAL`, `NON_NEGATIVE_REAL`, `INTEGER`, `NON_NEGATIVE_INTEGER`, `POSITIVE_INTEGER`, `ANGLE`, `FUNCTION`, `COORDINATE_POINT`, `PROBABILITY`, `EXPRESSION`).
- **`VariableDefinition`:** Backwards-compatible data class adding deterministic `id`, `type`, `unit`, and `restriction` alongside `symbol` and `description`.
- **Future-phase metadata structures (data model only — no UI or execution implemented):**
  - `FormulaCalculationSpec(targetVariableId, inputVariableIds, formulaKey, supportsUnitConversion)` — strictly separated from display strings.
  - `WorkedExampleStep(stepNumber, instruction, expression)` and `WorkedExample(id, title, givenValues, steps, finalResult)`.
- **`FormulaEntry`:** Added `aliases`, `plainTextExpression`, `shortDescription`, `conditions`, `specialCases`, `calculationSpec`, `workedExamples`, `displayOrder`, and derived `categoryId`.
- **`deriveVariableId(symbol)`:** Pure helper normalizing Unicode subscripts and Greek symbols into deterministic variable IDs.
- **`FormulaCatalog`:** Refactored into a clean façade combining three modular source files (`CoreMathFormulas`, `GeometryAndTrigFormulas`, `AdvancedAndAppliedFormulas`) with deterministic `(category.displayOrder, displayOrder, id)` sorting, O(1) `findById`, `findByCategory`, `findByCategoryId`, `formulaCountByCategory`, `categories`, `nonEmptyCategories`, and alias/plain-text-aware `filter`.

---

## 9. Bookmark Compatibility and Migration Details

- Room table `formula_bookmarks` (`CalqDatabase` v2) already stores stable `formulaId: String` primary keys; **no Room schema change or destructive migration was performed**.
- All **38 original formula IDs** are preserved verbatim, so 100% of existing saved bookmarks continue resolving directly to their formulas.
- Added **`FormulaBookmarkCompat`** (`app/src/main/java/com/example/data/FormulaBookmarkCompat.kt`) with:
  - `legacyIdMap: Map<String, String>` (currently empty; ready for any future ID rename).
  - `resolveCanonicalId(storedId)` with cycle protection.
  - `migrateBookmarkIds(storedIds, validCatalogIds, idMap)` returning `BookmarkMigrationResult(canonicalIds, migratedMappings, unresolvedIds)`.
  - **Idempotent** and **non-destructive**: unknown/unresolved IDs are always retained rather than silently discarded.
- Updated `FormulaBookmarkRepository` to resolve canonical IDs on read and toggle.
- Updated `FormulaCatalog.filter` to normalize bookmarked IDs via `FormulaBookmarkCompat` when `bookmarkedOnly = true`.

---

## 10. Files Created, Modified, and Deleted

### Created
- `app/src/main/java/com/example/data/FormulaModels.kt`
- `app/src/main/java/com/example/data/FormulaBookmarkCompat.kt`
- `app/src/main/java/com/example/data/catalog/CoreMathFormulas.kt`
- `app/src/main/java/com/example/data/catalog/GeometryAndTrigFormulas.kt`
- `app/src/main/java/com/example/data/catalog/AdvancedAndAppliedFormulas.kt`
- `app/src/test/java/com/example/FormulaLibraryRobolectricTest.kt`
- `CALQ_FORMULA_LIBRARY_PHASE_1_REPORT.md`

### Modified
- `app/src/main/java/com/example/data/FormulaCatalog.kt`
- `app/src/main/java/com/example/data/FormulaBookmarkRepository.kt`
- `app/src/main/java/com/example/viewmodel/FormulaLibraryViewModel.kt`
- `app/src/main/java/com/example/ui/FormulaLibraryScreen.kt` (minimal scalability safeguards only: non-empty `uiState.categories` chips, 2-line formula name support, flexible `widthIn` variable symbol column, wrapping `Typical units` row)
- `app/src/test/java/com/example/FormulaLibraryTest.kt`

### Deleted
- None.

---

## 11. Tests Executed and Results

### Targeted Formula Library & Persistence Tests
Command: `./gradlew :app:testDebugUnitTest --tests "com.example.FormulaLibraryTest" --tests "com.example.FormulaLibraryRobolectricTest" --tests "com.example.FoundationAndPersistenceTest"`

- **Result:** **BUILD SUCCESSFUL** (**17 / 17 passed**)
  - `FormulaLibraryTest`: category count & deterministic ordering, catalogue integrity (no duplicate IDs/names/expressions, no blank fields, valid variable metadata), all 38 original IDs preserved, `findById`/`findByCategoryId`, alias & plain-text search, bookmark migration idempotency & unknown-ID retention, bookmark persistence & `openFormulaById`.
  - `FormulaLibraryRobolectricTest`: `expandedCatalogue_categoryFilter_search_detail_bookmark_andBack` (verifies full 139-formula All view, Commercial Math chip filtering, LazyColumn scrolling to `fin_emi`, alias search for `"Sridharacharya"`, detail screen rendering, bookmark toggle, and back return).
  - `FoundationAndPersistenceTest`: all persistence, Room v1→v2 migration, schema export, DataStore, and theme contrast checks passed.

### Full Unit Test Suite
Command: `./gradlew :app:testDebugUnitTest`

- **Result:** **183 / 184 passed, 1 pre-existing unrelated failure**
  - Pre-existing unrelated failure (not touched): `Phase1MicroInteractionRobolectricTest.keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic` (`kotlinx.coroutines.test.UncaughtExceptionsBeforeTest` originating outside the Formula Library).

---

## 12. Build Result

- **`compile_applet`:** **Succeeded** (`Build succeeded - the applet is compiled`).
- No new dependencies added; no Room schema version bump required.

---

## 13. Known Limitations & Deferred Work

Per Phase 1 strict scope boundaries, the following are intentionally deferred to future phases:

- **Interactive formula calculators & input validation UI** (`calculationSpec` and `VariableDataType` placeholders are ready; execution engine is not implemented).
- **Worked-example rendering** (`WorkedExample` / `WorkedExampleStep` models are defined; no UI or authored examples added).
- **Fuzzy/typo-tolerant search & search ranking** (current search covers name, aliases, display expression, plain-text expression, category name, and explanation via substring match).
- **Formula sharing & image export**, **related formula recommendations**, **category landing-grid/detail redesign**.
- **Category icon rendering** (`iconKey` metadata is stored in `FormulaCategory`; UI currently uses text-only filter chips matching the existing design).
- **Localization:** Formula catalogue text remains in English Kotlin modules rather than Android string resources.
- **Pre-existing unrelated test failure:** `Phase1MicroInteractionRobolectricTest.keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic` remains untouched.
