# CALQ — Question 1: Zero-Latency Startup vs. First-Frame Theme Accuracy Report

**Task Scope:** Question 1 (Startup Theme Accuracy)  
**Sequence Position:** Step 3 of 5 (Question 5 Complete → Question 3 Complete → **Question 1 Complete** → Question 2 Pending → Question 4 Pending)  
**Build Verification:** `compile_applet` succeeded after all edits; full unit/Robolectric test execution intentionally deferred per the agreed consolidated testing policy.

---

## 1. Original Startup Theme-Loading Behavior

Prior to this change, `SettingsViewModel` and `MainActivity` exhibited a two-stage cold-start theme flash:

1. **Deferred Flow Startup & Unmarked Initial Defaults (`SettingsViewModel.kt`):**
   - `SettingsViewModel.preferences` previously used `preferencesRepository.userPreferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())`.
   - Because `SharingStarted.WhileSubscribed` does not subscribe to the upstream `Flow` until a UI collector reaches `STARTED`, DataStore disk I/O did not even begin until `MainActivity.setContent` executed `collectAsStateWithLifecycle()`.
   - Even more critically, the initial `StateFlow` emission was an indistinguishable default `UserPreferences()` (`themeMode = AppThemeMode.SYSTEM`, `accentColor = AccentColorPreset.CORAL_SLATE`) with no `isLoaded` signal separating unloaded defaults from genuinely persisted user preferences.
2. **Immediate Default Frame & Post-Frame Edge-to-Edge Update (`MainActivity.kt` & `ThemeWipeHost.kt`):**
   - `MainActivity.onCreate()` called `enableEdgeToEdge()` with default `SystemBarStyle.auto(...)` and immediately rendered `ThemeWipeHost` → `CalqTheme` → `CalqAppShell` using those unloaded `UserPreferences()` defaults.
   - `ThemeWipeHost` initializes `var activeDarkTheme by remember { mutableStateOf(targetDarkTheme) }` on its first composition. When DataStore subsequently emitted a non-default saved theme (e.g., Dark mode while system was Light, or Light mode while system was Dark), Frame 1 had already rendered in the wrong theme/accent, and `ThemeWipeHost` could immediately trigger a theme switch/wipe right after startup.
   - System bar contrast (`enableEdgeToEdge(statusBarStyle, navigationBarStyle)`) was previously inside `LaunchedEffect(displayedDarkTheme)`, which only runs **after** the first frame commits, leaving status/navigation bar icons potentially mismatched on Frame 1.

---

## 2. Files Inspected and Modified

### Modified Files
- `app/src/main/java/com/example/viewmodel/SettingsViewModel.kt`
- `app/src/main/java/com/example/MainActivity.kt`
- `CALQ_QUESTION_1_STARTUP_THEME_REPORT.md`

### Inspected (Verified Without Modification)
- `app/src/main/java/com/example/data/preferences/UserPreferences.kt`
- `app/src/main/java/com/example/ui/theme/Theme.kt`
- `app/src/main/java/com/example/ui/theme/ThemeWipeHost.kt`
- `app/src/main/java/com/example/viewmodel/CalculatorViewModel.kt`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/main/res/values-v31/themes.xml`
- `app/src/test/java/com/example/FoundationAndPersistenceTest.kt`
- `app/build.gradle.kts`, `gradle/libs.versions.toml`

---

## 3. Startup Synchronization Strategy Selected

CALQ now gates the very first rendered UI frame on actual DataStore preference readiness using a three-part synchronization pipeline:

1. **Readiness-Tracked `StartupPreferencesSnapshot` (`SettingsViewModel.kt`):**
   - Added `data class StartupPreferencesSnapshot(val preferences: UserPreferences = UserPreferences(), val isLoaded: Boolean = false)`.
   - Replaced `SharingStarted.WhileSubscribed(5_000)` `stateIn(...)` with eager collection inside `SettingsViewModel.init { viewModelScope.launch { preferencesRepository.userPreferences.collect { ... } } }`.
   - Every emission updates both `_preferences` (preserving existing `val preferences: StateFlow<UserPreferences>` compatibility for `CalqAppShell`, `SettingsScreen`, and unit/Robolectric tests) and `_startupState` with `isLoaded = true`.
2. **Pre-Draw Gate on the Root Content View (`MainActivity.kt`):**
   - In `MainActivity.onCreate()`, `settingsViewModel.startupState` is touched before `setContent`, triggering eager `SettingsViewModel` creation and starting the DataStore read immediately in `viewModelScope` in parallel with Compose initialization.
   - When `!settingsViewModel.startupState.value.isLoaded`, an `OnPreDrawListener` (`startupPreDrawListener`) is registered on `findViewById<View>(android.R.id.content).viewTreeObserver`.
   - `onPreDraw()` returns `false` until both `settingsViewModel.startupState.value.isLoaded` and `isFirstThemedContentComposed` are `true`, keeping the Android splash/starting window on screen with zero arbitrary `delay()` calls.
   - Once ready, `onPreDraw()` detaches the listener via `clearStartupPreDrawListener()` and returns `true`; `onDestroy()` also calls `clearStartupPreDrawListener()` to prevent listener leaks.
3. **Gated First Themed Composition & Synchronous System Bar Styling (`MainActivity.kt`):**
   - Inside `setContent`, `startupState` is observed via `collectAsStateWithLifecycle()`. While `!startupState.isLoaded`, `setContent` returns early without instantiating `ThemeWipeHost`, `CalqTheme`, or `CalqAppShell`.
   - As soon as `startupState.isLoaded == true`, `ThemeWipeHost`, `CalqTheme`, and `CalqAppShell` compose for the first time already parameterized with the saved `themeMode` and `accentColor`.
   - Replaced `LaunchedEffect(displayedDarkTheme)` with a deduplicated `SideEffect` inside `ThemeWipeHost` so `isFirstThemedContentComposed = true` and `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` execute synchronously during that first themed composition before `onPreDraw()` allows Frame 1 to draw.

---

## 4. Whether `SharedPreferences` Seeding Was Necessary and Why

**Decision:** Adding a `SharedPreferences` mirror or synchronous main-thread read was **not necessary** and was intentionally avoided.

**Rationale:**
- **Async Parallel Load Instead of Main-Thread Disk Blocking:** `DataStorePreferencesRepository` reads `calq_preferences.preferences_pb` asynchronously on DataStore's `Dispatchers.IO` pool. Because `SettingsViewModel` is initialized before `setContent`, that I/O overlaps with Compose runtime setup rather than stalling the UI thread under `StrictMode`.
- **Single Source of Truth & Upgrade Safety:** Existing users upgrading CALQ already have their theme and accent stored only in Proto DataStore (`calq_preferences.preferences_pb`). A separate `SharedPreferences` cache would still miss on first upgrade launch, double every theme/accent write path, and introduce drift between two persistence layers.
- **No Unnecessary Test/Repository Divergence:** Keeping `PreferencesRepository` (`DataStorePreferencesRepository` in production, `InMemoryPreferencesRepository` in tests) as the sole source of truth avoids special-case startup plumbing while ensuring Robolectric tests exercise the exact same `SettingsViewModel` readiness flow.

---

## 5. How the First Visible Frame Obtains the Correct Theme and Accent

1. **Pre-Frame Data Load:** `SettingsViewModel` collects `preferencesRepository.userPreferences`. When DataStore emits the persisted `UserPreferences` (or `emptyPreferences()` defaults on a clean first install, caught cleanly by `DataStorePreferencesRepository`), `_startupState` transitions to `StartupPreferencesSnapshot(preferences = loadedPrefs, isLoaded = true)`.
2. **Themed Composition Initialization:** `MainActivity`'s `setContent` recomposes with `startupState.isLoaded == true`. `effectiveDarkTheme` is resolved from `prefs.themeMode.resolveDarkTheme(isSystemInDarkTheme())`, and `prefs.accentColor` is read directly from `startupState.preferences`.
3. **Zero Wrong-Theme Flash in `ThemeWipeHost`:** Because `ThemeWipeHost` is composed for the **first** time only after `startupState.isLoaded == true`, its internal `activeDarkTheme` state initializes directly to the true saved `effectiveDarkTheme`, and `CalqTheme` receives both `displayedDarkTheme` and `prefs.accentColor` on Frame 1.
4. **Correct System Bar Icons on Frame 1:** The `SideEffect` inside `ThemeWipeHost` applies `SystemBarStyle.dark(...)` or `SystemBarStyle.light(...)` immediately during the first themed composition pass, prior to `onPreDraw()` releasing the window for rendering.

---

## 6. How Startup Delay Is Minimized

- **No Fixed Sleeps:** There is no `delay(...)`, timer, or minimum splash hold duration; rendering unblocks immediately upon the actual DataStore emission and first themed composition.
- **Concurrent Initialization:** Touching `settingsViewModel.startupState` prior to `setContent` dispatches the DataStore read while Compose sets up its composition tree and `CalculatorViewModel` continues initializing in parallel.
- **Zero Wait on Configuration Changes:** `SettingsViewModel` lives in `MainActivity.viewModelStore`. On rotation, locale, or multi-window recreations, `startupState.value.isLoaded` is already `true` in `onCreate()`, so no `OnPreDrawListener` is attached and Frame 1 composes immediately.
- **Unchanged Lazy ViewModel Scope:** Consistent with Question 3, secondary tool ViewModels (`Graphing`, `Matrix`, `FormulaLibrary`, `UnitConverter`, `SavedCalculations`) remain uninitialized at startup and do not compete for CPU/I/O during the pre-draw wait.

---

## 7. Android-Version Compatibility Considerations

- **API 31+ (`Android 12` to `Android 16` / `targetSdk = 36`):** `res/values-v31/themes.xml` configures `Theme.Calq` with `android:windowSplashScreenBackground` (`#000000`) and `android:windowSplashScreenAnimatedIcon` (`@drawable/calq_splash_icon`). Holding pre-draw on `android.R.id.content` naturally holds the platform SplashScreen until `onPreDraw()` returns `true` (this is the same underlying mechanism `androidx.core:core-splashscreen`'s `setKeepOnScreenCondition` wraps, without adding a new library dependency).
- **API 26–30 (`minSdk = 26` to `Android 11`):** `res/values/themes.xml` uses `android:Theme.DeviceDefault.NoActionBar`. `ViewTreeObserver.OnPreDrawListener` is supported identically down to API 16+, holding the initial window surface until the first themed frame is ready, with zero version-specific crash risk.
- **Edge-to-Edge Bar Contrast:** `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` from `androidx.activity` handles API 26–36 status and navigation bar contrast compatibly across light/dark icon flags and contrast enforcement.

---

## 8. Potential Startup, Lifecycle, or Preference-Synchronization Risks

1. **Corrupted / Slow DataStore Disk Read:** `DataStorePreferencesRepository.userPreferences` explicitly catches `IOException` and emits `emptyPreferences()`, ensuring `_startupState.isLoaded` still flips to `true` rather than hanging forever on a read error. However, if storage I/O on a heavily throttled device stalls DataStore unexpectedly, the splash/starting window remains visible until DataStore emits (or until `onDestroy()` cleans up the listener).
2. **`collectAsStateWithLifecycle()` Lifecycle Boundary:** `collectAsStateWithLifecycle()` collects from `Lifecycle.State.STARTED` by default. Under normal launch (`onCreate` → `onStart` → `onResume`), collection activates immediately before the window draws. If an Activity were ever created into a non-started background state without reaching `onStart`, `isFirstThemedContentComposed` would stay `false` until `onStart` (which is harmless because a stopped Activity does not draw, and `onDestroy` cleans up `startupPreDrawListener`).
3. **`CalculatorViewModel` Accent/Theme Snapshot:** `CalculatorViewModel` also collects `preferencesRepository.userPreferences` on `calqDataStore` (the same singleton `DataStore` instance). While root `ThemeWipeHost`, `CalqTheme`, `SystemBarStyle`, and `CalqAppShell` surfaces come from `SettingsViewModel.startupState`, `CalculatorViewModel` initializes its own `CalculatorSessionState` asynchronously from the cached DataStore instance.
4. **No Measured Cold-Start Timings Yet:** Startup duration and visual frame timing have not yet been profiled on device/emulator (pending the consolidated testing and verification phase).

---

## 9. Scenarios Reserved for the Final Regression-Testing Cycle

1. **Dark-Override on Light System Launch:** Set CALQ theme to `DARK` and accent to `ROYAL_GOLD` (or `SAGE_BLUE`) while device/emulator system theme is `LIGHT`; force-stop and cold-launch CALQ; verify Frame 1 renders directly with Dark theme, chosen accent, and light status/navigation bar icons without a Light/`CORAL_SLATE` flash.
2. **Light-Override on Dark System Launch:** Set CALQ theme to `LIGHT` and accent to `EMERALD_CHARCOAL` while system theme is `DARK`; cold-launch CALQ and verify Frame 1 renders directly in Light theme with dark status/navigation bar icons.
3. **Clean First Install (No Persisted DataStore File):** Clear app storage and cold-launch; verify `DataStorePreferencesRepository` emits defaults cleanly, `startupPreDrawListener` unregisters, and `CALCULATOR` displays normally.
4. **Rotation & Configuration Change:** Rotate device while on `CALCULATOR` and while on secondary screens; verify immediate re-render without re-triggering splash stall and with preserved theme/accent and ViewModel state.
5. **Lifecycle Safety & Listener Cleanup:** Verify `SettingsViewModel` `init` collection works cleanly under `FoundationAndPersistenceTest` (`runTest(testDispatcher)` / `InMemoryPreferencesRepository`) and `MainActivity` destruction before preference load cleanly removes `startupPreDrawListener`.
6. **Full Existing Suite Regression:** Run the complete existing unit and Robolectric test suite once Questions 2 and 4 are also completed.

---

## 10. Confirmation That Questions 2 and 4 Remain Untouched

- **Question 2 (GPU Effects and Rendering Efficiency):** Not modified (`ThemeWipeHost.kt`, render/blur effects, `graphicsLayer`, and caret animations are untouched).
- **Question 4 (Dynamic Graph Sampling During Gestures):** Not modified (`GraphingScreen.kt` curve sampling density and pan/zoom gesture resolution logic are untouched).
- **Questions 5 & 3 (Surgical Hot-Path Optimization & Lazy ViewModel Lifecycle):** Previously completed and preserved without regression.
