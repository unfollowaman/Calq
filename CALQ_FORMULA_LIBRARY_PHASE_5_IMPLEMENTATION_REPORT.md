# CALQ Formula Library — Phase 5 Implementation Report
## Premium Formula Image Sharing

**Status:** Complete & Verified (with 1 pre-existing intermittent teardown race noted below)  
**Scope:** Strictly offline PNG card generation, preview dialog, native Android sharing (`FileProvider`), and scoped-storage gallery saving (`MediaStore`). No changes to catalogue entries, solvers, search, or worked examples.

---

## A. Summary
Implemented an end-to-end offline formula image sharing system for CALQ's Formula Library. Users can tap the Share button in any formula's detail top bar to preview and export a publication-grade warm cream PNG card generated directly from `FormulaEntry` and active `FormulaCalculatorState` / `FormulaCalculationResult` data (never screen captures), independent of app light/dark theme and device resolution.

## B. Architecture & Card Variants
- **`com.example.formula.share.FormulaShareModels`**: Immutable snapshot models (`FormulaCardVariant`, `ExportVariableItem`, `ExportInputItem`, `ExportOutputItem`, `ExportStepItem`, `FormulaShareCardData`).
- **`com.example.formula.share.FormulaShareDataBuilder`**: Pure Kotlin builder mapping catalogue entries and active calculator state into export card data.
  - **`REFERENCE` card**: Emitted for reference-only formulas, cleared/incomplete inputs, validation/domain/overflow/unsupported errors, or mismatched `formulaId`. Displays title, category, hero expression, variables with descriptions and units, explanation, typical units, read-only constants, conditions/domain, and special cases.
  - **`CALCULATED` card**: Emitted **only** when `calculatorState.formulaId == formula.id`, `spec != null`, `activeMode != null`, and `result` is a non-empty `FormulaCalculationResult.Success`. Displays mode label (multi-mode formulas), angle unit (when relevant), given inputs with selected units, mode-aware substitution/evaluation steps, highlighted final typed answer(s) across all 8 `SolverValue` types (`Scalar`, `ExactInteger`, `Complex`, `Point2D`, `Point3D`, `MultiScalar`, `RootSet`, `TextLabel`), optional warnings, and compact symbols.
  - Bespoke mode-aware substitution formatting implemented for `geo_pythagorean` (all 3 modes), `geo_triangle_area`, `geo_heron`, `geo_circle_area`, `geo_circle_circumference`, `alg_quadratic` (clean `x²` / `−x²` leading coefficient formatting + discriminant), `fin_simple_interest`, `fin_compound_interest`, `fin_continuous_compound`, `phys_kinetic`, `phys_potential`, `phys_power` (`work_over_time`), `coord_distance`, `coord_distance_3d`, and `coord_slope`, with a clean generic input summary fallback for remaining modes.

## C. Offscreen Rendering Engine
- **`com.example.formula.share.FormulaCardRenderer`**: Pure Android `Canvas` + `StaticLayout` two-pass renderer.
  - Fixed warm cream editorial palette (`#F8F6F2` background, `#FFFFFF` / `#F2EFE8` surfaces, `#111111` ink, `#5C5A56` secondary ink, `#C91F30` restrained crimson accent, `#FFEDEC` soft crimson tint, `#DDD8CE` hairline borders, `#E5E0D6` subtle CALQ dot grid inside the equation hero box).
  - Bundled CALQ fonts loaded via `ResourcesCompat.getFont` (`Mulish`, `Instrument Sans`, `Spline Sans Mono`) with safe system `Typeface` fallbacks.
  - Default resolution **1200 × 1500 px (4:5 portrait)** with adaptive content-aware height expansion up to **3000 px** so long equations, many variables, and multiple outputs expand cleanly without clipping or overlap.
  - Dynamic grid layout for given inputs: 3-column grid for 3 short scalars, 2-column for ≥ 2 short inputs, 1-column for structured lists/paired lists/long labels.
  - Dynamic symbol column width (`72 px` / `108 px` / `152 px`) based on longest symbol length for tight editorial alignment.
  - Reuses official `ic_launcher_foreground` + `ic_launcher_background` branding mark with crisp monogram fallback.

## D. Export, Sharing & Scoped Storage
- **`com.example.formula.share.FormulaImageExporter`**:
  - Off-main-thread rendering (`Dispatchers.Default`) and PNG compression (`Dispatchers.IO`).
  - Reuses existing `FileProvider` (`${applicationId}.fileprovider`) with new `<cache-path name="shared_formulas" path="shared_formulas/" />` in `app/src/main/res/xml/file_paths.xml`.
  - Bounded cache pruning (`MAX_CACHED_FILES = 6`, `MAX_CACHE_AGE_MS = 1 hour`).
  - Native `Intent.ACTION_SEND` chooser (`image/png`, `ClipData`, `FLAG_GRANT_READ_URI_PERMISSION`).
  - Optional gallery save via `MediaStore.Images.Media` (`RELATIVE_PATH = Pictures/CALQ`, `IS_PENDING` on API 29+) — **zero broad storage permissions** added to `AndroidManifest.xml`.

## E. Visual Inspection & Polish
Rendered real PNG samples via Robolectric native Skia graphics (`@GraphicsMode(GraphicsMode.Mode.NATIVE)`) and inspected them visually:
1. `pythagorean_reference.png` (1200×1500) — Crisp cream paper aesthetic, clear CALQ header and `REFERENCE CARD` badge, dotted hero equation box, balanced spacing.
2. `pythagorean_calculated.png` (1200×1500) — Clear `CALCULATED RESULT` badge, `Mode: Find Hypotenuse (c)`, side-by-side cm input tiles, accurate substitution `c = √((3 cm)² + (4 cm)²)`, bold `5 cm` final answer card.
3. `quadratic_complex_calculated.png` (1200×1500+) — Complex conjugate classification (`Two complex conjugate roots`), `-1 + 2i, -1 - 2i`, discriminant `-16`.
4. `reference_only_sample.png` (`Cross-Multiplication (Proportion)`, 1200×1500) — Clean reference layout without calculator clutter.

**Visual refinements applied after inspection:**
- Tightened variable/symbol column width for 1–2 character symbols (eliminated awkward horizontal gap).
- Switched 3 short scalar inputs (e.g., Quadratic `a, b, c`) from 2+1 orphan layout to a symmetric 3-column grid.
- Formatted leading `1` / `-1` coefficients cleanly as `x²` / `−x²` instead of `1x²`.
- Slightly strengthened the equation hero's left crimson accent spine (`8f` → `11f`) so rounded clipping stays crisp.
- Fixed preview dialog scroll container (`Modifier.weight(1f, fill = false)`) so header and action buttons stay pinned on compact screens.

## F. Performance Measurements
Measured via `FormulaShareRobolectricTest` (Robolectric native Skia, `1200×1500` `ARGB_8888`):
- Initial cold card render (`pythagorean_reference`): **211.9 ms** (includes font/logo loading)
- Warm card render (`pythagorean_calculated`): **52.0 ms**
- All 139 catalogue formulas rendered consecutively: **3.866 s** total (~27.8 ms/card average)
- Preview bitmap recycled safely on dialog dismissal (`DisposableEffect`).

## G. UI Integration
- Added `Share` `IconButton` (`Icons.Outlined.Share`, `48.dp` touch target, `testTag("formula_share_button")`, `contentDescription = "Share formula image"`) to `CalqSectionTopBar` actions in `FormulaDetailContent`, keeping `Copy formula` and `Bookmark` action row uncluttered.
- Created **`com.example.ui.formula.FormulaSharePreviewDialog`** with loading indicator, error retry state, variant + resolution subtitle, scrollable preview card, rapid-tap guards (`isSharing`, `isSaving`), `Save image`, `Share`, and `Cancel` buttons (all `≥ 48.dp` touch targets, `snake_case` `testTag`s), inline save confirmation (`Saved to Pictures/CALQ`), and dark-theme-safe dialog chrome around the constant warm cream card.

## H. Verification Results
- **Phase 5 Unit Tests (`FormulaShareTest`)**: **7 / 7 passed** (0 failures, 0 errors, 0.017 s).
- **Phase 5 Robolectric Tests (`FormulaShareRobolectricTest`, `@GraphicsMode(NATIVE)`)**: **5 / 5 passed** (0 failures, 0 errors, 13.03 s), including rendering all 139 catalogue entries, adaptive height stress test, cache PNG round-trip + `FileProvider` URI + cache pruning, and Compose preview dialog dark-theme/dismissal test.
- **Full Test Suite (`./gradlew :app:testDebugUnitTest`)**: **241 / 242 passed**.
  - Single failure: `Phase1MicroInteractionRobolectricTest > keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic` (`kotlinx.coroutines.test.UncaughtExceptionsBeforeTest at TestScope.kt:238`) — pre-existing intermittent teardown race previously observed in Phase 3 (unrelated to Phase 5).
- **Builds (`./gradlew :app:assembleDebug :app:compileReleaseKotlin`)**: **BUILD SUCCESSFUL** (exit code 0).

## I. Files Added / Modified
**Added:**
- `app/src/main/java/com/example/formula/share/FormulaShareModels.kt`
- `app/src/main/java/com/example/formula/share/FormulaShareDataBuilder.kt`
- `app/src/main/java/com/example/formula/share/FormulaCardRenderer.kt`
- `app/src/main/java/com/example/formula/share/FormulaImageExporter.kt`
- `app/src/main/java/com/example/ui/formula/FormulaSharePreviewDialog.kt`
- `app/src/test/java/com/example/FormulaShareTest.kt`
- `app/src/test/java/com/example/FormulaShareRobolectricTest.kt`
- `CALQ_FORMULA_LIBRARY_PHASE_5_IMPLEMENTATION_REPORT.md`

**Modified:**
- `app/src/main/res/xml/file_paths.xml` (added `shared_formulas/` cache path)
- `app/src/main/java/com/example/ui/FormulaLibraryScreen.kt` (added Share top-bar action and preview dialog state)

## J. Known Limitations
- Gallery saving (`Save image`) uses Scoped Storage `MediaStore` (`IS_PENDING`, API 29+) without requesting `WRITE_EXTERNAL_STORAGE`; on Android 8.0–9.0 (API 26–28) `Save image` fails gracefully with an inline error while `Share` works on all supported API levels (26–36) via `FileProvider`.
- Visual inspection used Robolectric native Skia rendering rather than a physical Android device or emulator.
- Bespoke algebraic substitution lines cover the most common 15 multi-mode/core formulas; other executable modes show a verified input summary + evaluated result line without fabricating unverified algebraic steps.
