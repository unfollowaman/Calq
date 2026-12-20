# CALQ — Formula Library Final Audit Report

**Date:** 2026-12-20  
**Scope:** Independent QA, mathematical verification, defect remediation, and release readiness across Phases 1, 2B, 3, 4, and 5 of CALQ's Formula Library.  
**Target SDK Configuration:** `compileSdk 36.1`, `targetSdk 36`, `minSdk 26`, `versionCode 1`, `versionName "1.0"`.

---

## A. Executive Summary

CALQ's Formula Library was independently audited end-to-end across its catalogue, typed calculation engine, worked examples, offline typo-tolerant search engine, formula image sharing pipeline, Compose UI integration, offline/permission compliance, and automated regression suite.

Six confirmed defects (one P1 test teardown race, one P1 search defect, one P1/P2 Android 8.0–9.0 image-saving defect, and three P2 numerical/unit edge-case defects) were identified and fixed with minimal, targeted patches. All 36 test suites (**248 tests, 0 failures, 0 errors, 0 skipped**) and both `:app:assembleDebug` and `:app:compileReleaseKotlin` pass cleanly after a full `--rerun-tasks` execution.

**Final Release Verdict:** **`PRODUCTION READY WITH DOCUMENTED MINOR LIMITATIONS`**

*(Minor limitations: verification was performed on JVM + Robolectric only without a physical device or Android emulator; several low-severity architectural observations are documented in Section M.)*

---

## B. Audit Scope

| Phase | Subsystem | Live Count Verified |
|---|---|---|
| Phase 1 | Formula Catalogue & Metadata | 139 formulas, 13 categories (38 original IDs preserved) |
| Phase 2B | Typed Calculation Engine | 103 executable solvers (52 T1, 37 T2, 14 T3) + 36 T4 reference-only |
| Phase 3 | Worked Examples | 144 examples (124 executable + 20 conceptual T4) + 16 documented exclusions |
| Phase 4 | Offline Typo-Tolerant Search | 139/139 indexed formulas, symbols, aliases, variables, units (66) |
| Phase 5 | Formula Image Sharing | Reference & calculated 1200×1500 PNG cards, FileProvider share, API 29+ MediaStore & API 26–28 SAF save |

---

## C. Methodology & Honest Verification Limits

- **Direct source inspection:** All 3 catalogue files (`CoreMathFormulas.kt`, `GeometryAndTrigFormulas.kt`, `AdvancedAndAppliedFormulas.kt`), all 3 solver files + `SolverDsl.kt` + `FormulaMathHelpers.kt` + `FormulaUnitSupport.kt`, search engine files, worked example catalogue, share builder/renderer/exporter/dialog, `FormulaCalculatorState.kt`, `FormulaLibraryViewModel.kt`, `FormulaLibraryScreen.kt`, `AndroidManifest.xml`, and `app/build.gradle.kts`.
- **Independent mathematical test verification:** Added `FormulaLibraryComprehensiveAuditTest.kt` to independently verify catalogue invariants, all 103 executable solvers across modes and domain-error boundaries, search edge cases (including parenthesized titles), and benchmarks.
- **Full regression & build verification:** Executed `./gradlew :app:testDebugUnitTest --rerun-tasks` and `./gradlew :app:assembleDebug :app:compileReleaseKotlin`.
- **Honest verification limits:** This cloud environment provides **no Android emulator and no ADB access**. Runtime testing used JVM unit tests and Robolectric (including `@GraphicsMode(GraphicsMode.Mode.NATIVE)` bitmap rendering tests). Real-device testing on API 26–28 (SAF `CreateDocument` flow), API 29+ (MediaStore `Pictures/CALQ`), share-sheet targets, TalkBack, and varied OEM display densities remains recommended before public Play Store rollout.

---

## D. Catalogue Audit (Phase 1)

Verified **139 total formulas** across **13 categories** with zero blank names, expressions, plain-text expressions, explanations, or empty variable lists:

| Category | Count |
|---|---|
| `ARITHMETIC` | 9 |
| `ALGEBRA` | 12 |
| `LOGARITHMS` | 8 |
| `SEQUENCES_SERIES` | 9 |
| `GEOMETRY` | 13 |
| `MENSURATION` | 11 |
| `TRIGONOMETRY` | 12 |
| `COORDINATE_GEOMETRY` | 11 |
| `CALCULUS` | 12 |
| `STATISTICS` | 9 |
| `PROBABILITY` | 10 |
| `COMMERCIAL_MATH` | 9 |
| `PHYSICS` | 14 |
| **Total** | **139** |

- **Bookmark compatibility:** `FormulaBookmarkCompat.migrateBookmarkIds` follows an intentional zero-data-loss contract: valid IDs remain canonical, and unknown/custom IDs are retained in both `canonicalIds` and `unresolvedIds` rather than silently discarded. Verified by `FormulaLibraryComprehensiveAuditTest`.
- **Observation:** `FormulaEntry.calculationSpec` is `null` across all 139 catalogue entries; active specs live exclusively in `FormulaSolverRegistry`. No functional defect, documented in Section M.

---

## E. Solver & Mathematical Helpers Audit (Phase 2B)

Verified **103 executable solver registrations** (`DIRECT_NUMERIC`: 52, `NUMERIC_SPECIAL`: 37, `STRUCTURED_INPUT`: 14) plus 36 reference-only formulas (139 total). `SolverDsl` cleanly catches `FieldValidationException`, `DomainFailureException`, `OverflowFailureException`, `ArithmeticException`, `IllegalArgumentException`, and unexpected `Exception`, mapping each to a typed `FormulaCalculationResult` error variant.

### Confirmed & Fixed Math/Unit Defects
1. **`FormulaCalculatorState.kt` & `FormulaShareDataBuilder.kt` (P2 — default constant unit conversion):** When a user cleared a scalar input that has a SI base `defaultConstant` (e.g., `const_g = 9.80665` on `phys_potential`) while a non-base unit override remained selected (`fts2` or `g0`), `evaluate()` passed the stale `state.inputUnits` map so `SolverDsl` mistakenly converted `9.80665` from `ft/s²` to `2.989 m/s²`, and the share builder displayed the wrong unit symbol. **Fixed:** `effectiveInputUnits` drops `inp.variableId` when falling back to `inp.defaultConstant`, and `FormulaShareDataBuilder` resolves the dimension's SI base unit symbol in that case.
2. **`FormulaMathHelpers.rationalPower` (P2 — `Int.MIN_VALUE` overflow):** `abs(m)` and `-rm` overflowed 32-bit `Int` when `m == Int.MIN_VALUE`. **Fixed:** Performs GCD reduction, sign, and negation in `Long`. Verified that `(-1)^Int.MIN_VALUE` evaluates to `+1.0` and `2^Int.MIN_VALUE` returns a clean `OverflowError` (never `NaN` or wrong sign).
3. **`CoreMathSolvers.kt` (`arith_average_speed`, `seq_harmonic_mean`) (P2 — tiny-input underflow):** `2.0 / (1.0 / a + 1.0 / b)` underflowed to `0.0` at `a = b = 1e-308` because `1.0 / 1e-308` overflows to `Infinity`. **Fixed:** Added scaled `FormulaMathHelpers.harmonicMean2(a, b)` (normalizing by `max(|a|, |b|)` and throwing `IllegalArgumentException` on zero inputs or `a + b == 0`) and wired both solvers to it. Verified exact `1e-308` result.

---

## F. Worked Examples Audit (Phase 3)

Verified across `CoreMathWorkedExamples.kt`, `GeometryAndTrigWorkedExamples.kt`, `AdvancedAndAppliedWorkedExamples.kt`, and `WorkedExampleCatalog.kt`:

| Source File | Total | Executable | Conceptual (`isConceptualOnly = true`) |
|---|---|---|---|
| `CoreMathWorkedExamples.kt` | 41 | 33 | 8 |
| `GeometryAndTrigWorkedExamples.kt` | 49 | 43 | 6 |
| `AdvancedAndAppliedWorkedExamples.kt` | 54 | 48 | 6 |
| **Total** | **144** | **124** | **20** |

- **Documented exclusions:** `16` (`WorkedExampleCatalog.kt`), accounting for all remaining T4 entries with no numerical walkthrough.
- **Test status:** `FormulaWorkedExamplesTest` (8/8) and `FormulaWorkedExamplesRobolectricTest` (3/3) passed with 0 errors.

---

## G. Search Engine Audit (Phase 4)

- **Index coverage (`FormulaSearchTest`):** `total=139, indexed=139, aliases=139, symbols=139, variables=139, units=66, descCond=139`.
- **Confirmed & Fixed P1 Search Defect (`FormulaSearchEngine.kt`):** `isStructuredExprQuery` was triggered for any query containing `'('`, `'='`, `'^'`, or `'*'` (with math query). Searching exact formula titles containing parentheses (e.g., `"Loan Payment (EMI) Formula"`, `"Harmonic Mean (Two Numbers)"`, `"Compound Annual Growth Rate (CAGR)"`) previously returned **0 results** because `exprSignal == null` returned `null` before checking title/alias matches. **Fixed:** Title/alias exact, prefix, and phrase matching now runs before the `isStructuredExprQuery` guard, and `hasStrongTextMatch` bypasses the rejection.
- **Measured Offline Search Latency (JVM):**
  - `FormulaSearchTest` (`BENCHMARK`): **850 searches in 1233.83 ms** (**1.4516 ms/query** average).
  - `FormulaLibraryComprehensiveAuditTest` (`AUDIT_SEARCH_BENCH`): **400 queries in 840.84 ms** (**2.102 ms/query** average).

---

## H. Formula Image Sharing Audit (Phase 5)

- **Confirmed & Fixed P1/P2 API 26–28 Gallery Saving (`FormulaImageExporter.kt` & `FormulaSharePreviewDialog.kt`):** With `minSdk = 26` and `targetSdk = 36`, Android 8.0–9.0 (API 26–28) requires legacy `WRITE_EXTERNAL_STORAGE` for direct inserts into `MediaStore.Images.Media.EXTERNAL_CONTENT_URI`. Because CALQ omits broad storage permissions for Google Play policy compliance, saving on API 26–28 would throw `SecurityException`. **Fixed:** Added `FormulaImageExporter.writePngToUri(context, bitmap, destinationUri)` and wired `ActivityResultContracts.CreateDocument("image/png")` (Storage Access Framework) on `Build.VERSION.SDK_INT < Build.VERSION_CODES.Q`, keeping direct Scoped Storage `MediaStore` saving to `Pictures/CALQ` on API 29+. Zero storage permissions added.
- **Measured Card Render Performance (`FormulaShareRobolectricTest`, Robolectric native graphics):**
  - Reference card (`1200×1500`): **200.8 ms**
  - Calculated card (`1200×1500`): **52.1 ms**
- **Test status:** `FormulaShareTest` (7/7) and `FormulaShareRobolectricTest` (5/5) passed.

---

## I. Integration, UX, Accessibility & Offline Compliance Audit

- **Offline-only & Google Play Policy compliance:** `app/src/main/AndroidManifest.xml` declares **only** `android.permission.VIBRATE`. Zero `INTERNET`, zero `READ_MEDIA_*` / `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE` permissions, and zero networking libraries enabled.
- **Share transport:** Native Android `ACTION_SEND` chooser backed by app `FileProvider` with `FLAG_GRANT_READ_URI_PERMISSION`.
- **Bitmap lifecycle:** `FormulaSharePreviewDialog` renders off-main-thread, prevents duplicate taps while saving/sharing, recycles stale bitmaps on re-render and disposal, and guards against recycled bitmaps before writing.
- **Touch targets & controls:** Dialog footer buttons enforce `CalqSpacing.touchTarget` (`48.dp`) minimum height with Material 3 components and `testTag` identifiers.

---

## J. Defects Found & Fixed

| # | Severity | Area | Root Cause | Resolution |
|---|---|---|---|---|
| 1 | **P1** | Test stability (`Phase1MicroInteractionRobolectricTest.kt`) | Async `CalculatorViewModel.onEquals()` Room insert raced `db.close()` in `finally`, causing `SQLiteDatabase: :memory:` already-closed exception and `UncaughtExceptionsBeforeTest` pollution. | Configured synchronous inline `setQueryExecutor` / `setTransactionExecutor` on the three in-memory test DBs + `waitForIdle()`. Full `--rerun-tasks` suite now passes 248/248. |
| 2 | **P1** | Search (`FormulaSearchEngine.kt`) | Parenthesized exact titles triggered `isStructuredExprQuery && exprSignal == null -> return null` before checking title/alias matches, returning 0 results. | Moved exact/prefix/phrase title & alias checks ahead of the expression guard and bypassed rejection when `hasStrongTextMatch` is true. |
| 3 | **P1/P2** | Image Saving (`FormulaImageExporter.kt`, `FormulaSharePreviewDialog.kt`) | Direct `MediaStore` insert on API 26–28 fails with `SecurityException` without legacy `WRITE_EXTERNAL_STORAGE`. | Added `writePngToUri` and used SAF `ActivityResultContracts.CreateDocument("image/png")` on API `< 29`, retaining `MediaStore` on API `29+`. |
| 4 | **P2** | Unit Handling (`FormulaCalculatorState.kt`, `FormulaShareDataBuilder.kt`) | Empty scalar falling back to SI base `defaultConstant` still passed/displayed a stale non-base unit override. | Dropped `variableId` from `effectiveInputUnits` in `evaluate()` and resolved the SI base unit symbol in `FormulaShareDataBuilder`. |
| 5 | **P2** | Numerical (`FormulaMathHelpers.kt`) | `rationalPower` used 32-bit `Int` `abs(m)` and `-rm`, overflowing on `Int.MIN_VALUE`. | Switched GCD reduction, negation, and parity checks to `Long`. |
| 6 | **P2** | Numerical (`CoreMathSolvers.kt`, `FormulaMathHelpers.kt`) | `2.0 / (1.0 / a + 1.0 / b)` underflowed to `0.0` for inputs near `1e-308`. | Added scaled `FormulaMathHelpers.harmonicMean2(a, b)` and adopted it in `arith_average_speed` and `seq_harmonic_mean`. |

*(During audit execution, two expectations in the newly added `FormulaLibraryComprehensiveAuditTest.kt` were also corrected to match exact math and contracts: binomial PMF `C(4,2)·0.5⁴ = 0.375` instead of `0.25`; zero-data-loss `FormulaBookmarkCompat` retention asserting unknown IDs appear in both `canonicalIds` and `unresolvedIds`; and `alg_radical_rule` verifying both `(-1)^Int.MIN_VALUE = 1.0` and clean `OverflowError` for `2^Int.MIN_VALUE`.)*

---

## K. Test & Build Results

### Full Unit & Robolectric Regression Suite
Command: `./gradlew :app:testDebugUnitTest --rerun-tasks`  
Result: **BUILD SUCCESSFUL in 2m 28s** — **36 suites, 248 tests, 0 failures, 0 errors, 0 skipped**.

| Test Suite | Tests | Failures | Errors | Skipped | Time |
|---|---:|---:|---:|---:|---:|
| `CalculatorViewModelTest` | 16 | 0 | 0 | 0 | 0.29s |
| `CalqBrandingRobolectricTest` | 8 | 0 | 0 | 0 | 10.02s |
| `ClearVanishRobolectricTest` | 5 | 0 | 0 | 0 | 1.53s |
| `ClearVanishUnitTest` | 2 | 0 | 0 | 0 | 0.01s |
| `ExampleUnitTest` | 1 | 0 | 0 | 0 | 0.00s |
| `FormulaCalculatorRobolectricTest` | 6 | 0 | 0 | 0 | 11.61s |
| `FormulaLibraryComprehensiveAuditTest` | 6 | 0 | 0 | 0 | 1.38s |
| `FormulaLibraryRobolectricTest` | 1 | 0 | 0 | 0 | 0.56s |
| `FormulaLibraryTest` | 11 | 0 | 0 | 0 | 0.03s |
| `FormulaSearchRobolectricTest` | 4 | 0 | 0 | 0 | 1.00s |
| `FormulaSearchTest` | 10 | 0 | 0 | 0 | 1.73s |
| `FormulaShareRobolectricTest` | 5 | 0 | 0 | 0 | 10.71s |
| `FormulaShareTest` | 7 | 0 | 0 | 0 | 0.01s |
| `FormulaSolverEngineTest` | 11 | 0 | 0 | 0 | 0.02s |
| `FormulaWorkedExamplesRobolectricTest` | 3 | 0 | 0 | 0 | 0.76s |
| `FormulaWorkedExamplesTest` | 8 | 0 | 0 | 0 | 0.01s |
| `FoundationAndPersistenceTest` | 9 | 0 | 0 | 0 | 0.24s |
| `GraphEvaluatorTest` | 10 | 0 | 0 | 0 | 0.01s |
| `HamburgerMorphTest` | 3 | 0 | 0 | 0 | 1.09s |
| `HomeScreenRedesignRobolectricTest` | 7 | 0 | 0 | 0 | 1.59s |
| `MathEngineTest` | 16 | 0 | 0 | 0 | 0.01s |
| `MatrixEngineTest` | 13 | 0 | 0 | 0 | 0.01s |
| `MicroInteractionRobolectricTest` | 3 | 0 | 0 | 0 | 0.16s |
| `MicroInteractionUnitTest` | 7 | 0 | 0 | 0 | 0.01s |
| `MorningRushEngineTest` | 16 | 0 | 0 | 0 | 0.11s |
| `MorningRushLandscapeVisualRobolectricTest` | 2 | 0 | 0 | 0 | 0.24s |
| `MorningRushNarrowPhoneVisualRobolectricTest` | 1 | 0 | 0 | 0 | 0.08s |
| `MorningRushRobolectricTest` | 4 | 0 | 0 | 0 | 0.58s |
| `MorningRushVisualTest` | 4 | 0 | 0 | 0 | 0.01s |
| `Phase1MicroInteractionRobolectricTest` | 9 | 0 | 0 | 0 | 1.71s |
| `ThemeWipeTest` | 3 | 0 | 0 | 0 | 0.77s |
| `UnitConverterCategoryNavigationRobolectricTest` | 3 | 0 | 0 | 0 | 1.04s |
| `UnitConverterEngineTest` | 12 | 0 | 0 | 0 | 0.01s |
| `UnitConverterKeypadRobolectricTest` | 7 | 0 | 0 | 0 | 0.89s |
| `UxRefinementRobolectricTest` | 4 | 0 | 0 | 0 | 1.16s |
| `UxRefinementUnitTest` | 11 | 0 | 0 | 0 | 0.06s |
| **TOTAL (36 suites)** | **248** | **0** | **0** | **0** | — |

### Android Builds
Command: `./gradlew :app:assembleDebug :app:compileReleaseKotlin`  
Result: **BUILD SUCCESSFUL in 1m 36s** (46 actionable tasks: 7 executed, 4 from cache, 35 up-to-date).

---

## L. Files Modified / Added During Audit

- `app/src/main/java/com/example/formula/search/FormulaSearchEngine.kt`
- `app/src/main/java/com/example/viewmodel/FormulaCalculatorState.kt`
- `app/src/main/java/com/example/formula/share/FormulaShareDataBuilder.kt`
- `app/src/main/java/com/example/formula/FormulaMathHelpers.kt`
- `app/src/main/java/com/example/formula/solvers/CoreMathSolvers.kt`
- `app/src/main/java/com/example/formula/share/FormulaImageExporter.kt`
- `app/src/main/java/com/example/ui/formula/FormulaSharePreviewDialog.kt`
- `app/src/test/java/com/example/Phase1MicroInteractionRobolectricTest.kt`
- `app/src/test/java/com/example/FormulaLibraryComprehensiveAuditTest.kt` (added)
- `CALQ_FORMULA_LIBRARY_FINAL_AUDIT_REPORT.md` (added)

---

## M. Remaining Minor Limitations (Non-Blocking)

1. **No physical device or emulator QA in this environment:** Manual smoke testing is recommended on both Android 8.0–9.0 (API 26–28 SAF save dialog) and Android 10+ (API 29+ `MediaStore` save to `Pictures/CALQ`), plus share-sheet apps and TalkBack navigation.
2. **`FormulaEntry.calculationSpec` unused:** Remains `null` on all 139 catalogue entries because calculation specs are sourced solely from `FormulaSolverRegistry`. Harmless at runtime; candidate for future cleanup.
3. **`phys_electric_power` (`vi` mode) signed output:** Allows negative power values (physically valid for absorbed vs. delivered power) while catalogue variable metadata labels `P` as `NON_NEGATIVE_REAL`.
4. **`FormulaQueryNormalizer.kt` minor quirks:** Contains a harmless no-op `.replace('±', '±')` (line 214), replaces `\bsquare\b` with `"2"` (line 179), and treats `'-'` as a math-query character (line 262), which skips spelling correction on misspelled hyphenated English queries such as `"z-scroe"`.

---

## N. Final Release Verdict

**`PRODUCTION READY WITH DOCUMENTED MINOR LIMITATIONS`**

All five Formula Library phases are coherent, mathematically accurate, offline-only, compliant with Google Play permission policies, free of known P0/P1/P2 defects, passing 248/248 automated tests, and compiling cleanly for both Debug APK and Release Kotlin.
