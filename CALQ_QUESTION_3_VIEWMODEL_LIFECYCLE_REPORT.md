# CALQ — Question 3: Lazy ViewModel Initialization & State Preservation Report

**Task Scope:** Question 3 (ViewModel Lifetime and Memory Management)  
**Sequence Position:** Step 2 of 5 (Question 5 Complete → **Question 3 Complete** → Question 1 Pending → Question 2 Pending → Question 4 Pending)  
**Build Verification:** `compile_applet` succeeded after all edits; full unit/Robolectric test execution intentionally deferred per the agreed consolidated testing policy.

---

## 1. Previous ViewModel Initialization Architecture

Previously, `app/src/main/java/com/example/MainActivity.kt` declared seven `by viewModels { calqFactory }` delegates directly on `MainActivity`:
- `calculatorViewModel`
- `settingsViewModel`
- `savedCalculationsViewModel`
- `unitConverterViewModel`
- `formulaLibraryViewModel`
- `graphingViewModel`
- `matrixViewModel`

Inside `MainActivity.onCreate()` → `setContent`, all seven properties were passed directly into `CalqAppShell(...)`, forcing Kotlin's lazy `by viewModels` delegates to resolve **every** ViewModel during cold startup before the first frame of the Standard Calculator finished composing.

Consequences on startup:
- `FormulaLibraryViewModel` eagerly initialized `FormulaLibraryUiState()`, triggering `FormulaCatalog.allFormulas`, `FormulaCatalog.nonEmptyCategories`, formula sorting/lookup maps, and a Room coroutine collecting `FormulaBookmarkRepository.bookmarkedFormulaIds`.
- `GraphingViewModel` eagerly compiled default equations (`sin(x)`, `0.2x^2 - 2`) via `GraphEvaluator.compile(...)` and launched a `PreferencesRepository.userPreferences` collector.
- `MatrixViewModel`, `UnitConverterViewModel`, and `SavedCalculationsViewModel` eagerly initialized their states, default unit conversion evaluation, and DAO bindings (`savedCalculationDao()`).
- The anonymous `calqFactory` object declared inside `MainActivity` also carried an implicit `this@MainActivity` reference.

---

## 2. Files Inspected and Modified

### Modified Files
- `app/src/main/java/com/example/MainActivity.kt`
- `app/src/main/java/com/example/ui/CalqAppShell.kt`
- `app/src/main/java/com/example/viewmodel/GraphingViewModel.kt`
- `app/src/main/java/com/example/viewmodel/MatrixViewModel.kt`
- `app/src/main/java/com/example/viewmodel/FormulaLibraryViewModel.kt`
- `app/src/main/java/com/example/viewmodel/UnitConverterViewModel.kt`
- `app/src/main/java/com/example/ui/FormulaLibraryScreen.kt`
- `CALQ_QUESTION_3_VIEWMODEL_LIFECYCLE_REPORT.md`

### Inspected (Verified Without Modification)
- `app/src/main/java/com/example/viewmodel/CalculatorViewModel.kt`
- `app/src/main/java/com/example/viewmodel/SettingsViewModel.kt`
- `app/src/main/java/com/example/viewmodel/SavedCalculationsViewModel.kt`
- `app/src/main/java/com/example/viewmodel/FormulaCalculatorState.kt`
- `app/src/main/java/com/example/navigation/CalqDestination.kt`
- `app/src/main/java/com/example/ui/GraphingScreen.kt`
- `app/src/main/java/com/example/ui/MatrixScreen.kt`
- `app/src/main/java/com/example/ui/UnitConverterScreen.kt`
- `app/src/main/java/com/example/ui/UnitConverterCategoryScreen.kt`
- `app/src/main/java/com/example/ui/SavedCalculationsScreen.kt`
- `app/src/main/java/com/example/ui/ModesScreen.kt`
- `app/src/main/java/com/example/data/CalqDatabase.kt`
- `app/src/main/java/com/example/data/FormulaCatalog.kt`
- `app/src/main/java/com/example/data/FormulaBookmarkRepository.kt`
- `app/src/main/java/com/example/data/SavedCalculationRepository.kt`
- `app/src/main/java/com/example/data/FormulaModels.kt`
- `app/src/main/java/com/example/math/UnitConverterEngine.kt`
- `app/src/main/java/com/example/math/MatrixEngine.kt`
- `app/build.gradle.kts`, `gradle/libs.versions.toml`
- `app/src/test/java/com/example/*` (checked all `CalqAppShell(...)` and ViewModel call sites; no test files were modified)

---

## 3. Which ViewModels Are Now Initialized Lazily

### Startup-Immediate ViewModels (2)
1. **`SettingsViewModel`**: Required immediately in `MainActivity.setContent` for `ThemeWipeHost`, `CalqTheme`, `SystemBarStyle`, and `CalqAppShell`'s `TactileFeedbackManager` configuration.
2. **`CalculatorViewModel`**: Required immediately because `CalqRoutes.CALCULATOR` is the `NavHost` start destination and `CalqAppShell` observes `calculatorViewModel.mode`.

### Lazily Initialized Secondary Tool ViewModels (5)
1. **`GraphingViewModel`**: Instantiated only when `composable(CalqRoutes.GRAPHING)` is first composed (not on launch, and not when opening `MODES`).
2. **`MatrixViewModel`**: Instantiated only when `composable(CalqRoutes.MATRIX)` is first composed (not on launch, and not when opening `MODES`).
3. **`FormulaLibraryViewModel`**: Instantiated only when `composable(CalqRoutes.FORMULA_LIBRARY)` is first composed (deferring `FormulaCatalog`, `WorkedExampleCatalog`, `FormulaSearchEngine`, and `formulaBookmarkDao()` until Formula Library opens).
4. **`UnitConverterViewModel`**: Instantiated only when a category card is tapped on `CONVERSIONS` or when `composable(CalqRoutes.CONVERSION_DETAIL)` is composed (opening the `CONVERSIONS` category grid alone does not instantiate `UnitConverterViewModel`).
5. **`SavedCalculationsViewModel`**: Instantiated only when `composable(CalqRoutes.SAVED)` is first composed, or when the user triggers Save (`saveCalculationAndNotify`) or Undo/Delete (`onDeleteSavedWithUndo`).

---

## 4. Exact Lifecycle Ownership Strategy Used

- **Activity-Scoped `ViewModelStoreOwner` with Lazy Lookup (`CalqAppShell.kt` & `MainActivity.kt`):**
  - `MainActivity` provides `calqFactory: CalqViewModelFactory` and `viewModelStoreOwner = this@MainActivity` to the production `CalqAppShell` overload.
  - Inside `CalqAppShell`, a `ViewModelProvider(viewModelStoreOwner, viewModelFactory)` is remembered without accessing any secondary ViewModel class.
  - Individual destination `composable(...)` blocks and action callbacks invoke `resolveXxxViewModel()` (`viewModelProvider[XxxViewModel::class.java]`) only when entered/invoked.
  - Because `CalqRoutes` top-level drawer navigation uses `popUpTo(CalqRoutes.CALCULATOR) { inclusive = false }` and `popBackStack(CalqRoutes.CALCULATOR, inclusive = false)`, scoping ViewModels to `NavBackStackEntry` would destroy user state on every drawer switch. Storing them lazily in `MainActivity`'s `ViewModelStore` keeps each ViewModel alive across screen switches and configuration changes, while `NavHost` disposes the off-screen Compose UI tree.
- **No Static Containers or Activity Leaks:**
  - `CalqViewModelFactory` is a standalone top-level `private class` in `MainActivity.kt` holding `appContext.applicationContext` only, with synchronized lazy database and repository properties. Neither the factory, repositories, nor any ViewModel stores an `Activity`, `View`, or UI reference.
  - When `MainActivity` finishes, Android clears `MainActivity.viewModelStore`, invoking `ViewModel.onCleared()` and canceling `viewModelScope` for every ViewModel that was actually created.
- **Test Compatibility Overload:**
  - Retained the 7-ViewModel `CalqAppShell(...)` signature as a delegating overload into `private fun CalqAppShellContent(...)`, keeping all existing Robolectric tests source-compatible without modifying test code.
- **Lifecycle-Aware Flow Collection:**
  - All screen composables continue collecting `StateFlow` via `collectAsStateWithLifecycle()`. Secondary ViewModel `init` collectors (`GraphingViewModel`, `FormulaLibraryViewModel`) live inside `viewModelScope`, and `SavedCalculationsViewModel` uses `SharingStarted.WhileSubscribed(5_000)`.

---

## 5. How State Is Retained When Navigating Between Tools

| Tool | State Retained Across Screen Switches | Mechanism |
|---|---|---|
| **Graphing** (`GraphingViewModel`) | All plotted functions (expressions, colors, enabled toggles, compiled evaluators), input expression, cursor selection range, `editingFunctionId`, viewport (`centerX`, `centerY`, `xSpan`), `angleUnit` (DataStore-backed), `tracePoint`, `colorCursor` | Retained in `MainActivity.viewModelStore` when leaving `GRAPHING` for `MODES` or `CALCULATOR`; reopening `GRAPHING` reuses the existing `GraphingViewModel` instance. |
| **Matrix** (`MatrixViewModel`) | Matrix A & Matrix B dimensions (`rows`, `cols`) and all cell text values, `scalarText`, `selectedOperation`, and `result` | Retained in `MainActivity.viewModelStore`; reopening `MATRIX` returns to the exact matrices, operation, and result. |
| **Formula Library** (`FormulaLibraryViewModel` + `FormulaLibraryScreen`) | `searchQuery`, `selectedCategory`, `showBookmarkedOnly`, `bookmarkedIds` (Room-backed), `selectedFormula`, `calculatorState` (mode, angle unit, scalar/list/paired inputs, input/output units, calculated result), `isExamplesExpanded`, `selectedExampleId`, `lastLoadedExampleId`, and list scroll position (`savedListScrollIndex`, `savedListScrollOffset`) | ViewModel stays in `MainActivity.viewModelStore`. `FormulaLibraryScreen` initializes `rememberLazyListState` from ViewModel scroll coordinates and syncs scroll position when scrolling settles (`snapshotFlow`) and in `DisposableEffect.onDispose`. |
| **Unit Converter** (`UnitConverterViewModel`) | `selectedCategory`, `availableUnits`, `sourceUnit`, `targetUnit`, `inputText`, `outputRaw`, `errorMessage` | Retained in `MainActivity.viewModelStore`. When returning to `CONVERSIONS` → active category, `UnitConverterViewModel.selectCategory` sees `state.selectedCategory == category` and exits early without resetting units or `inputText`. |
| **Saved Calculations** (`SavedCalculationsViewModel`) | Saved calculation records (`Room` + `savedCalculations` `StateFlow`) | Retained in `MainActivity.viewModelStore` after first access; records also persist durably in Room. |

---

## 6. How Configuration Changes and Process Recreation Are Handled

### Configuration Changes (Rotation / Locale / Density / Multi-Window)
- `MainActivity` retains its `ViewModelStore` across configuration changes, so any already-created ViewModel (and all in-memory state listed in Section 5) survives automatically without re-instantiation, while never-opened secondary ViewModels remain uncreated.
- Screen-level UI states using `rememberSaveable` (e.g., `UnitConverterScreen`'s `cursorIndex` and `lastHandledErrorEventId`, `GraphingScreen`'s `lastHandledAddSuccessEventId` / `lastHandledErrorEventId`, `MatrixScreen`'s `lastHandledComputeEventId`, `SavedCalculationsScreen`'s `searchQuery`) also survive configuration changes and prevent re-triggering stale haptics or result auto-scrolls.

### Process Recreation
- `CalqViewModelFactory` derives a `SavedStateHandle` from `CreationExtras.createSavedStateHandle()` (guarded by `SAVED_STATE_REGISTRY_OWNER_KEY` and `VIEW_MODEL_STORE_OWNER_KEY` checks) and passes it to `UnitConverterViewModel`, `MatrixViewModel`, `GraphingViewModel`, and `FormulaLibraryViewModel`.
- Note on lazy restoration: Because `ComponentActivity` registers `SavedStateHandlesProvider` during `onCreate()`, state saved for any previously opened `ViewModel` remains available until that destination composes after process death and lazily retrieves its `ViewModel` via `MainActivity`'s `ViewModelStoreOwner`.
- **Per-VM SavedStateHandle Persistence (Bundle-safe primitives only, no heavy render objects or unnecessary DB writes):**
  - **`UnitConverterViewModel`**: Persists `uc_category`, `uc_source_unit_id`, `uc_target_unit_id`, `uc_input_text`; recomputes `outputRaw` / validation on restore.
  - **`MatrixViewModel`**: Persists `mx_op`, `mx_scalar`, `mx_a_rows`/`cols`/`cells`, `mx_b_rows`/`cols`/`cells`, and `mx_has_result` (`Boolean`); recomputes `MatrixResult` on restore when `mx_has_result == true` without incrementing `computeEventId`.
  - **`GraphingViewModel`**: Persists `gr_ids`, `gr_exprs`, `gr_colors`, `gr_enabled`, `gr_color_cursor`, `gr_input_expr`, `gr_input_sel_start`/`end`, `gr_editing_id`, and viewport (`gr_center_x`, `gr_center_y`, `gr_x_span`). Recompiles expressions cleanly with `GraphEvaluator.compile(...)` on restore. `angleUnit` remains durably persisted in DataStore.
  - **`FormulaLibraryViewModel`**: Persists `fl_search_query`, `fl_selected_category`, `fl_bookmarked_only`, `fl_list_scroll_index`, `fl_list_scroll_offset`, and (when a formula detail is open) `fl_selected_formula_id`, `fl_calc_mode_id`, `fl_calc_angle_unit`, `Bundle` maps for scalars/lists/paired rows/input units/output units, `fl_calc_has_result`, `fl_examples_expanded`, `fl_selected_example_id`, `fl_last_loaded_example_id`. Reconstructs `FormulaEntry` / `FormulaCalculationSpec` via `FormulaCatalog` and re-evaluates result if `fl_calc_has_result == true`. Bookmarks remain durably persisted in Room.

---

## 7. Any State Intentionally Not Persisted

The following state is intentionally session-only (or purely transient/derived) and is **not** written to `SavedStateHandle`, Room, or DataStore:
- **Transient Compiled/Render Objects:** `CompiledGraphFunction` ASTs, sampled canvas curve points, Compose `Path` objects, and `GraphTracePoint` crosshair coordinates (`GraphingViewModel` / `GraphingScreen`).
- **One-Shot UI Event Counters & Ephemeral Dialog/Focus State:** `evaluationEventId`, `errorEventId`, `clearEventId`, `addSuccessEventId`, `computeEventId`, share export loading/feedback banners (`GraphingScreen`), focus requesters (`MatrixScreen`, `UnitConverterScreen`), and transient create/rename dialog drafts (`SavedCalculationsScreen`).
- **Matrix / Graphing / Formula Scroll Offsets outside Formula List:** `GraphingScreen` `outerScrollState` and `MatrixScreen` `scrollState` remain local composition scroll states (reset when `NavHost` pops the destination).
- **Uncommitted Standard Calculator Expression Draft (`CalculatorViewModel`):** Committed calculations persist in Room and settings persist in DataStore, while an uncommitted in-progress expression on `CalculatorScreen` remains session-only (`CalculatorViewModel` was kept untouched per Question 3 scope).
- **Separate Per-Category History in `UnitConverterViewModel`:** `UnitConverterViewModel` retains only the active category's units and input; switching to a different category still resets to that category's default unit pair per existing engine behavior.
- **Pending Snackbar Undo Batches (`historyUndoBatch`, `savedUndoBatch` in `CalqAppShell`):** Ephemeral snackbar undo buffers do not outlive process death.

---

## 8. Potential Memory Leaks, Lifecycle Risks, or Unresolved Concerns

- **Verified Safe:**
  - `CalqViewModelFactory` holds only `applicationContext`, removing the prior implicit `MainActivity` outer-class capture from the ViewModel factory.
  - No static ViewModel references, global caches, or `Activity`/`View` handles are stored in ViewModels or repositories.
  - Re-entering a screen after `popUpTo(CALCULATOR)` returns the same Activity-scoped ViewModel without spawning duplicate collectors.
- **Lifecycle Risks / Caveats Noted for Review:**
  1. **Activity-Scoped Retention Until App Exit:** Once a user opens Graphing, Matrix, Formula Library, Unit Converter, or Saved Calculations, that ViewModel remains in `MainActivity.viewModelStore` for the lifetime of the Activity (until `MainActivity` finishes), rather than being freed immediately on navigating away. This is intentional to preserve inputs across drawer navigation; the heavy Compose UI / Canvas allocations are still disposed when off-screen, and the retained ViewModel states are small.
  2. **Rapid Gesture `SavedStateHandle` Writes in `GraphingViewModel`:** `pan()` and `zoomAt()` update three `Double` entries in `SavedStateHandle`'s in-memory map on gesture steps. `SavedStateHandle` only bundles to IPC on `onSaveInstanceState()`, so there is no disk I/O during gestures, though throttling or on-stop persistence could be verified if profiling ever flags map writes.
  3. **`SavedStateHandle` Paired Row & List Limits in `FormulaLibraryViewModel`:** If a user pasted thousands of list/paired rows into a formula and backgrounded the app, `Bundle` transaction size limits could apply (`TransactionTooLargeException` risk for extreme outliers), though normal interactive usage is small.
  4. **`CalculatorViewModel` Startup Load Untouched:** `CalculatorViewModel` still initializes its Room `recentCalculations` and DataStore `userPreferences` collectors at startup; startup theme delay belongs to Question 1.
  5. **No Runtime Measurements Taken:** Expected startup/memory reductions are inferred from static inspection of deferred initialization paths; actual memory deltas and cold-start timings remain unmeasured pending consolidated testing.

---

## 9. Scenarios Reserved for the Final Regression-Testing Cycle

1. **Cold Launch Lazy Verification:** Launch `MainActivity` to `CALCULATOR` and verify via `ViewModelStore` inspection/debug hooks that `GraphingViewModel`, `MatrixViewModel`, `FormulaLibraryViewModel`, `UnitConverterViewModel`, and `SavedCalculationsViewModel` are not instantiated on startup, nor when opening Drawer or `MODES` or `CONVERSIONS` (category grid).
2. **Graphing Navigation Retention:** Open `MODES` → `Graphing`, add a custom function (`cos(2x)`), toggle a curve, pan/zoom the viewport, navigate back to `Calculator` via drawer, perform a calculation, return to `Graphing`, and assert all functions, enabled states, and viewport bounds remain intact with no duplicate collectors.
3. **Matrix Navigation Retention:** Open `MODES` → `Matrix`, change dimensions (e.g., 3×3), edit cells, pick `Multiply` or `Scalar Multiply`, compute result, switch to `History` / `Calculator`, return to `Matrix`, and assert dimensions, cell values, scalar, operation, and result persist.
4. **Formula Library Navigation & Scroll Retention:** Open `Formula Library`, enter a search query and category/bookmark filter, scroll down, open a formula detail, enter inputs, switch mode/units, calculate, switch to `Calculator` via drawer, return to `Formula Library`, and assert detail/inputs/results persist; close detail and verify search filter and scroll position remain preserved.
5. **Unit Converter Retention:** Open `Conversions` → pick `Temperature`, enter `-40`, swap units, navigate back to `Conversions` → `Calculator` → `Conversions` → `Temperature`, and assert `-40` and swapped units are preserved.
6. **Saved Calculations Lazy Trigger:** From `Calculator` on fresh launch, verify `SavedCalculationsViewModel` initializes on first Save button tap and saves cleanly to Room, and undo-delete works when visiting `Saved`.
7. **Configuration Change & Process Recreation:** Verify rotation and `Activity` recreation (including Robolectric / simulated `Bundle` save+restore on `MainActivity` with `onSaveInstanceState`) restore `GraphingViewModel`, `MatrixViewModel`, `FormulaLibraryViewModel`, and `UnitConverterViewModel` state cleanly without re-triggering stale event haptics or crashing on `CONVERSION_DETAIL` deep restore.
8. **Leak & Cleanup Verification:** Finish `MainActivity` and verify `ViewModel.onCleared()` runs for all initialized ViewModels and no `MainActivity` instance is retained by `CalqViewModelFactory` or repositories.
9. **Existing Test Suite Regression:** Re-run the full existing unit and Robolectric suite (including all 7 `CalqAppShell` tests) once Questions 1, 2, and 4 are also completed.

---

## 10. Confirmation That Questions 1, 2, and 4 Remain Untouched

- **Question 1 (Zero-Latency Startup vs. First-Frame Theme Accuracy):** Not modified (`SplashScreen`, DataStore preloading, and startup theme resolution in `MainActivity` / `Theme` are untouched).
- **Question 2 (GPU Effects & Rendering Efficiency):** Not modified (`ThemeWipeHost`, blur/graphicsLayer/caret effects are untouched).
- **Question 4 (Dynamic Graph Sampling During Gestures):** Not modified (`GraphingScreen` curve sampling density and gesture resolution logic are untouched).
- **Question 5 (Surgical Hot-Path Optimization):** Previously completed and preserved without regression.
