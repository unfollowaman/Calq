# CALQ — Question 3: Lazy ViewModel Initialization & State Preservation Report

**Task Scope:** Question 3 (ViewModel Lifetime and Memory Management)  
**Sequence Position:** Step 2 of 5 (Question 5 Complete → **Question 3 Complete** → Question 1 Pending → Question 2 Pending → Question 4 Pending)

---

## 1. Executive Summary

CALQ previously instantiated all seven ViewModels eagerly during `MainActivity.onCreate()` via `setContent`, forcing users who only launched the Standard Calculator to pay the initialization and memory cost of Graphing, Matrix, Formula Library, Unit Converter, and Saved Calculations up front.

Question 3 refactors ViewModel creation and ownership so that:
1. Only `CalculatorViewModel` and `SettingsViewModel` are initialized on cold startup.
2. Secondary tool ViewModels (`GraphingViewModel`, `MatrixViewModel`, `FormulaLibraryViewModel`, `UnitConverterViewModel`, and `SavedCalculationsViewModel`) are lazily instantiated in `MainActivity`'s `ViewModelStore` only when their destination or action is first opened/invoked.
3. Navigating away from a tool (including `NavHost` `popUpTo(CALCULATOR)` backstack pops) disposes the screen's UI composition while keeping its `ViewModel` alive in Activity scope, preserving inputs, viewport, formulas, matrices, and converter selections across screen switches and configuration changes.
4. `UnitConverterViewModel`, `MatrixViewModel`, `GraphingViewModel`, and `FormulaLibraryViewModel` also support lightweight `SavedStateHandle` restoration so active inputs and selections survive process recreation without persisting transient render objects or introducing unnecessary database writes.

---

## 2. Previous Eager Initialization Path

Before this change, `app/src/main/java/com/example/MainActivity.kt` declared seven `by viewModels { calqFactory }` delegates directly on `MainActivity` (`calculatorViewModel`, `settingsViewModel`, `savedCalculationsViewModel`, `unitConverterViewModel`, `formulaLibraryViewModel`, `graphingViewModel`, `matrixViewModel`) and passed all seven directly into `CalqAppShell(...)` inside `setContent`.

Because Kotlin delegated properties evaluate as soon as they are referenced as function arguments to `CalqAppShell(...)`:
- `FormulaLibraryViewModel` immediately loaded `FormulaCatalog.allFormulas` and `FormulaCatalog.nonEmptyCategories` (forcing initialization of `CoreMathFormulas`, `GeometryAndTrigFormulas`, `AdvancedAndAppliedFormulas`, ID/category maps, and sorting) and started collecting `FormulaBookmarkRepository.bookmarkedFormulaIds`.
- `GraphingViewModel` immediately compiled the default functions (`sin(x)` and `0.2x^2 - 2`) via `GraphEvaluator.compile(...)` and started collecting `PreferencesRepository.userPreferences`.
- `MatrixViewModel` immediately allocated default 2×2 matrix editor states.
- `UnitConverterViewModel` immediately ran initial `UnitConverterEngine` unit list resolution and conversion evaluation.
- `SavedCalculationsViewModel` immediately accessed `CalqDatabase.savedCalculationDao()` and created a `SharingStarted.WhileSubscribed(5_000)` `StateFlow`.
- The anonymous `calqFactory` object inside `MainActivity` also held an implicit `this@MainActivity` reference.

---

## 3. New Lazy ViewModel Architecture

### A. Context-Safe `CalqViewModelFactory` & Minimal `MainActivity` Startup (`app/src/main/java/com/example/MainActivity.kt`)
- Extracted `private class CalqViewModelFactory(appContext: Context) : ViewModelProvider.Factory` outside `MainActivity`, storing only `appContext.applicationContext` and lazy synchronized repository/database providers.
- Implemented `create(modelClass: Class<T>, extras: CreationExtras)` to derive a `SavedStateHandle` via `extras.createSavedStateHandle()` (guarded by `SAVED_STATE_REGISTRY_OWNER_KEY` and `VIEW_MODEL_STORE_OWNER_KEY` checks) and pass it into secondary ViewModels.
- Reduced `MainActivity`'s eager `by viewModels` delegates from 7 to 2 (`calculatorViewModel` and `settingsViewModel`, both required immediately for theme setup and the `CALCULATOR` start destination).
- `MainActivity.setContent` now passes `viewModelFactory = calqFactory` and `viewModelStoreOwner = this@MainActivity` into `CalqAppShell(...)`.

### B. Lazy Destination & Action Resolution (`app/src/main/java/com/example/ui/CalqAppShell.kt`)
- Added the production `CalqAppShell(calculatorViewModel, settingsViewModel, viewModelFactory, viewModelStoreOwner, modifier)` overload, which creates `ViewModelProvider(viewModelStoreOwner, viewModelFactory)` inside `remember` without instantiating any secondary ViewModels.
- Preserved the existing 7-ViewModel `CalqAppShell(...)` signature as a delegating overload so existing Robolectric test callers remain source-compatible with zero test edits.
- Both overloads delegate to `CalqAppShellContent(...)`, which accepts lazy resolver lambdas (`() -> XxxViewModel`):
  - `composable(CalqRoutes.GRAPHING)` resolves `GraphingViewModel` via `remember(resolveGraphingViewModel) { resolveGraphingViewModel() }` only when Graphing is opened.
  - `composable(CalqRoutes.MATRIX)` resolves `MatrixViewModel` via `remember(resolveMatrixViewModel) { resolveMatrixViewModel() }` only when Matrix is opened.
  - `composable(CalqRoutes.FORMULA_LIBRARY)` resolves `FormulaLibraryViewModel` via `remember(resolveFormulaLibraryViewModel) { resolveFormulaLibraryViewModel() }` only when Formula Library is opened.
  - `composable(CalqRoutes.CONVERSIONS)` renders `UnitConverterCategoryScreen` without instantiating `UnitConverterViewModel` on grid entry; `UnitConverterViewModel` is resolved only when a category is tapped (`onSelectCategory`) or `CONVERSION_DETAIL` composes.
  - `composable(CalqRoutes.SAVED)` resolves `SavedCalculationsViewModel` only when the Saved screen opens, and `saveCalculationAndNotify` / `onDeleteSavedWithUndo` invoke `resolveSavedCalculationsViewModel()` lazily inside click callbacks rather than during top-level shell composition.

---

## 4. ViewModel Ownership & Lifecycle Analysis

| ViewModel | Initialization Trigger | `ViewModelStoreOwner` | Survives Screen Switches | Survives Config Changes | Cleared On |
|---|---|---|---|---|---|
| `SettingsViewModel` | App launch (`MainActivity.setContent`) | `MainActivity` | Yes | Yes | `MainActivity` finish |
| `CalculatorViewModel` | App launch (`CALCULATOR` start route) | `MainActivity` | Yes | Yes | `MainActivity` finish |
| `GraphingViewModel` | First entry to `CalqRoutes.GRAPHING` | `MainActivity` | Yes | Yes | `MainActivity` finish |
| `MatrixViewModel` | First entry to `CalqRoutes.MATRIX` | `MainActivity` | Yes | Yes | `MainActivity` finish |
| `FormulaLibraryViewModel` | First entry to `CalqRoutes.FORMULA_LIBRARY` | `MainActivity` | Yes | Yes | `MainActivity` finish |
| `UnitConverterViewModel` | Category tap on `CONVERSIONS` or `CONVERSION_DETAIL` entry | `MainActivity` | Yes | Yes | `MainActivity` finish |
| `SavedCalculationsViewModel` | First entry to `SAVED` or first Save action | `MainActivity` | Yes | Yes | `MainActivity` finish |

**Why Activity-scoped `ViewModelStoreOwner` with lazy resolution:**
Top-level drawer navigation in `CalqAppShellContent` uses `popUpTo(CalqRoutes.CALCULATOR) { inclusive = false }` and `popBackStack(CalqRoutes.CALCULATOR, inclusive = false)`. Scoping secondary ViewModels to `NavBackStackEntry` would destroy user inputs every time the user switches tools via the navigation drawer. Resolving them lazily against `MainActivity`'s `ViewModelStore` keeps the UI composition disposed when off-screen while retaining the `ViewModel` instance across screen switches and configuration changes, and automatically invokes `onCleared()` (canceling `viewModelScope`) when `MainActivity` finishes. No static ViewModel singletons or Activity references exist.

---

## 5. State Preservation Matrix

| Tool / ViewModel | Screen Switch Retention (In-Session) | Configuration Change Retention | Process Recreation Mechanism | Excluded Transient Objects (Not Persisted) |
|---|---|---|---|---|
| `GraphingViewModel` | Activity-scoped `ViewModelStore` | Activity-scoped `ViewModelStore` | `SavedStateHandle` (expressions, IDs, colors, enabled flags, `colorCursor`, input text/selection, `editingFunctionId`, `centerX`, `centerY`, `xSpan`) + DataStore (`angleUnit`) | `CompiledGraphFunction` ASTs (recompiled on restore), sampled points, `Path`, `tracePoint`, event counters |
| `MatrixViewModel` | Activity-scoped `ViewModelStore` | Activity-scoped `ViewModelStore` | `SavedStateHandle` (operation, scalar text, A/B dimensions & flattened cell strings, `hasResult` flag) | `MatrixResult` object (recomputed from restored inputs if `hasResult` was true), `computeEventId` |
| `FormulaLibraryViewModel` | Activity-scoped `ViewModelStore` | Activity-scoped `ViewModelStore` | `SavedStateHandle` (search query, category ID, `bookmarkedOnly`, selected formula ID, mode ID, angle unit, scalar/list/paired inputs, in/out units, examples UI flags) + Room (`formula_bookmarks`) | `FormulaEntry`/`FormulaCalculationSpec` graphs (resolved via `FormulaCatalog` / `FormulaSolverRegistry`), `FormulaCalculationResult` (re-evaluated if needed) |
| `UnitConverterViewModel` | Activity-scoped `ViewModelStore` | Activity-scoped `ViewModelStore` | `SavedStateHandle` (category, source/target unit IDs, raw `inputText`) | `ConversionUnit` objects & `availableUnits` (looked up via `UnitConverterEngine`), `outputRaw` (recomputed), `errorEventId` |
| `SavedCalculationsViewModel` | Activity-scoped `ViewModelStore` | Activity-scoped `ViewModelStore` | Room (`saved_calculations` table) + Compose `rememberSaveable` for search query | Transient edit/create dialog visibility state |
| `CalculatorViewModel` | Activity-scoped `ViewModelStore` | Activity-scoped `ViewModelStore` | Room (`calculations` history) + DataStore (mode, angle unit, formatting, theme, audio/haptics, accent) | Transient UI preview / event counters |
| `SettingsViewModel` | Activity-scoped `ViewModelStore` | Activity-scoped `ViewModelStore` | DataStore (`user_preferences`) | None |

---

## 6. Per-Tool Implementation Details

1. **`app/src/main/java/com/example/viewmodel/GraphingViewModel.kt`**
   - Added optional `savedStateHandle: SavedStateHandle? = null` constructor parameter (backward-compatible with existing tests).
   - Split persistence helpers into `persistFunctionsState`, `persistInputState`, and `persistViewportState` so pan/zoom gestures update only the three viewport `Double` entries in `SavedStateHandle` without rewriting function arrays.
   - `restoreInitialState()` restores persisted expressions and recompiles them with `GraphEvaluator.compile(...)`, falling back to default `sin(x)` and `0.2x^2 - 2` only when no saved state exists.

2. **`app/src/main/java/com/example/viewmodel/MatrixViewModel.kt`**
   - Added optional `savedStateHandle: SavedStateHandle? = null` constructor parameter.
   - Extracted `evaluateState(...)` and `updateAndPersist(...)` so matrix dimensions, cells, scalar text, operation, and `hasResult` flag persist cleanly using primitive and `ArrayList<String>` keys, recomputing `MatrixResult` on process restoration without storing result objects or incrementing `computeEventId`.

3. **`app/src/main/java/com/example/viewmodel/FormulaLibraryViewModel.kt`**
   - Added optional `savedStateHandle: SavedStateHandle? = null` constructor parameter.
   - Persists filter criteria separately (`persistFilterState`) from detail/calculator state (`persistDetailState`), clearing detail keys when `closeFormulaDetail()` is called.
   - Stores scalar, list, paired `(x, y)` rows (encoded as separate `_x` and `_y` string lists so arbitrary characters never collide), and unit selections in lightweight `Bundle` entries inside `SavedStateHandle`, rehydrating via `FormulaCatalog.findById` and `FormulaCalculatorState.forFormula` + `switchMode`.

4. **`app/src/main/java/com/example/viewmodel/UnitConverterViewModel.kt`**
   - Added optional `savedStateHandle: SavedStateHandle? = null` constructor parameter.
   - Persists `selectedCategory`, `sourceUnit.id`, `targetUnit.id`, and `inputText` across every state mutation via `updateAndPersist(...)`, and restores + recomputes on init.
   - Works together with `UnitConverterViewModel.selectCategory(category)`'s early-return guard (`if (state.selectedCategory == category) return`), ensuring revisiting the active category preserves units and input text.

---

## 7. Startup & Memory Impact Assessment

- **Cold Startup Path (`MainActivity` → `CALCULATOR`):**
  - Only `CalculatorViewModel` and `SettingsViewModel` are constructed at launch.
  - `GraphingViewModel`, `MatrixViewModel`, `FormulaLibraryViewModel`, `UnitConverterViewModel`, and `SavedCalculationsViewModel` are no longer instantiated during `MainActivity.onCreate()`.
  - Opening the app to the calculator also defers `FormulaCatalog` static initialization, `WorkedExampleCatalog` initialization, `GraphEvaluator` default expression compilation, `UnitConverterEngine` initialization, and `savedCalculationDao()` / `formulaBookmarkDao()` creation until first tool access.
- **Off-Screen Memory Behavior:**
  - Leaving a secondary tool pops its `NavBackStackEntry` and disposes its Compose UI hierarchy (Canvas buffers, scroll states, text field controllers), while retaining only the compact ViewModel state in `MainActivity.viewModelStore`.
- **Measurement Caveat:**
  - No runtime memory profiler or cold-start benchmark numbers are reported here because unit/Robolectric and runtime checks are deferred until after all five approved optimization passes are completed.

---

## 8. Edge Cases & Lifecycle Safeguards

- **Leak Prevention:** `CalqViewModelFactory` is a standalone private class holding `appContext.applicationContext` only. Neither the factory, repositories, nor any ViewModel references `MainActivity`, views, or window objects.
- **Re-entry After Backstack Pop:** Returning to Graphing, Matrix, Formula Library, or Unit Converter detail after switching to Calculator via the drawer resolves the exact same `ViewModel` instance from `MainActivity`'s `ViewModelStore`.
- **Unit Converter Category Grid (`CONVERSIONS`):** Viewing the category selection grid does not instantiate `UnitConverterViewModel`; creation occurs only when a category card is tapped or when `CONVERSION_DETAIL` opens directly (e.g., process recreation onto `conversions/{category}`).
- **Saved Calculations from Calculator/History:** Clicking Save on `CalculatorScreen` or `HistoryScreen` resolves `SavedCalculationsViewModel` lazily at click time and dispatches `saveCalculation(...)`, avoiding startup initialization when the user only performs calculations.
- **SavedStateHandle Compatibility Guard:** `CalqViewModelFactory.create(modelClass, extras)` verifies both `SAVED_STATE_REGISTRY_OWNER_KEY` and `VIEW_MODEL_STORE_OWNER_KEY` before calling `extras.createSavedStateHandle()`, falling back to `null` if invoked in a minimal host without a `SavedStateRegistryOwner`.
- **Paired List Row ID Continuity:** On restoration in `FormulaLibraryViewModel`, `nextRowId` advances past restored row IDs so adding new `(x, y)` rows after process death never creates duplicate Compose keys.

---

## 9. Verification Status

- **Gradle Compilation (`compile_applet`):** **Passed** after all Question 3 edits (`MainActivity.kt`, `CalqAppShell.kt`, `GraphingViewModel.kt`, `MatrixViewModel.kt`, `FormulaLibraryViewModel.kt`, `UnitConverterViewModel.kt`).
- **Unit / Robolectric Test Execution:** **Intentionally deferred** per the agreed sequential workflow (comprehensive testing and regression review will run only after Questions 5, 3, 1, 2, and 4 are all implemented). Existing test files were not modified.

---

## 10. Scope Boundaries & Remaining Sequence

- **Completed:** Question 5 (Surgical Hot-Path Optimization), Question 3 (Lazy ViewModel Initialization & State Preservation).
- **Untouched / Awaiting Separate Authorization:**
  - Question 1 — Startup theme accuracy
  - Question 2 — GPU effects and rendering efficiency
  - Question 4 — Dynamic graph sampling during gestures
