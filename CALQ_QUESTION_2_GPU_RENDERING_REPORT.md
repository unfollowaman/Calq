# CALQ — Question 2: Root GraphicsLayer & GPU Effects vs. Visual Signature Report

**Task Scope:** Question 2 (GPU Effects and Rendering Efficiency)  
**Sequence Position:** Step 4 of 5 (Question 5 Complete → Question 3 Complete → Question 1 Complete → **Question 2 Complete** → Question 4 Pending)  
**Build Verification:** `compile_applet` succeeded after all edits; full unit/Robolectric test execution intentionally deferred per the agreed consolidated testing policy.

---

## 1. Original Graphics-Rendering Behavior

Inspection of `ThemeWipeHost.kt`, `CalculatorScreen.kt`, and `Color.kt` confirmed all three reported graphics-efficiency concerns in the codebase:

1. **Always-On Root Offscreen `GraphicsLayer` Recording (`ThemeWipeHost.kt`):**
   - `ThemeWipeHost` unconditionally allocated a full-screen `rememberGraphicsLayer()` at app root and ran `graphicsLayer.record { this@drawWithContent.drawContent() }` followed by `drawLayer(graphicsLayer)` on **every** draw pass whenever `!isRecordingFrozen && !isWiping`.
   - Even while idle or interacting with calculator keys, history lists, formulas, or matrices, the entire application UI was rendered into an offscreen graphics layer on every frame simply to keep a snapshot ready in case the user switched theme later.
   - During the radial wipe overlay pass, `ThemeWipeHost` also allocated a new `Path()` instance inside `Canvas` on each animation frame.
2. **Per-Frame `BlurEffect` Reallocation During C/AC Clear Vanish (`CalculatorScreen.kt`):**
   - When clearing active content (`lastClearHadContent && !reducedMotion`), `StitchCalculatorDisplay` rendered an ephemeral ghost `Text` with `graphicsLayer` where, on Android 12+ (`Build.VERSION_CODES.S` and above) whenever `mainBlurPx >= 0.5f`, every animation frame constructed a new `BlurEffect(mainBlurPx, mainBlurPx, TileMode.Decal)` and assigned `renderEffect` over the `185ms` vanish window.
   - Simultaneously, the same ghost was already lifting upward (`-8.dp`), scaling down (`1f -> 0.962f`), and fading (`alpha` `1f -> 0f` via `NumeralVanishAlphaEasing`), and on API 26–30 already rendered cleanly without any blur pass.
3. **Unbounded Infinite Caret Blinking & Recomposition (`CalculatorScreen.kt`):**
   - Whenever `showExpressionCursor` was `true` and `reducedMotion` was `false`, `StitchCalculatorDisplay` ran `rememberInfiniteTransition("calcExprCaretBlink")` indefinitely at `530ms` reverse linear cycles—even if the user left the screen idle indefinitely, opened the navigation drawer, or navigated away/paused.
   - Furthermore, `.value` of the infinite transition was read directly inside `StitchCalculatorDisplay`'s composition scope rather than inside `drawWithContent`, forcing full composable recomposition of `StitchCalculatorDisplay` on every blink animation frame rather than invalidating only the caret draw pass.

---

## 2. Files Inspected and Modified

### Modified Files
- `app/src/main/java/com/example/ui/theme/ThemeWipeHost.kt`
- `app/src/main/java/com/example/ui/CalculatorScreen.kt`
- `app/src/main/java/com/example/ui/theme/Color.kt`
- `CALQ_QUESTION_2_GPU_RENDERING_REPORT.md`

### Inspected (Verified Without Modification)
- `app/src/main/java/com/example/ui/theme/Theme.kt`
- `app/src/main/java/com/example/ui/SettingsScreen.kt`
- `app/src/main/java/com/example/ui/UnitConverterScreen.kt` (also has a caret transition outside Question 2 calculator scope; left untouched per strict Question 2 scope)
- `app/src/main/java/com/example/MainActivity.kt`
- `app/build.gradle.kts`, `gradle/libs.versions.toml`
- `app/src/test/java/com/example/ThemeWipeTest.kt`
- `app/src/test/java/com/example/ClearVanishRobolectricTest.kt`
- `app/src/test/java/com/example/ClearVanishUnitTest.kt`

---

## 3. How ThemeWipeHost Recording Was Optimized

`ThemeWipeHost.kt` was converted from continuous idle recording to **event-driven single-frame capture**:

- **Zero Idle `GraphicsLayer` Allocation or Recording:**
  - Removed `rememberGraphicsLayer()` from `ThemeWipeHost`. During normal rendering (`pendingCapture == null`), `Modifier.drawWithContent` calls `drawContent()` directly with zero offscreen `GraphicsLayer` allocation, recording, or compositing overhead.
- **On-Demand Capture Request Only When Wipe Starts:**
  - When `targetDarkTheme != activeDarkTheme` and all wipe preconditions pass (`requestedOrigin != null`, `!reducedMotion`, non-zero container size, not already wiping), `LaunchedEffect(targetDarkTheme)` obtains `LocalGraphicsContext.current`, creates a transient `GraphicsLayer` via `graphicsContext.createGraphicsLayer()`, and posts a `WipeCaptureRequest(layer, CompletableDeferred())` to `pendingCapture`.
  - Reading `pendingCapture` inside `Modifier.drawWithContent` schedules a single draw pass while `activeDarkTheme` still holds the **previous** theme. That single pass executes `capture.layer.record { this@drawWithContent.drawContent() }`, draws it via `drawLayer(capture.layer)`, and signals `capture.recorded.complete(true)`.
- **Immediate Resource Release & Rapid-Toggle Safety:**
  - Immediately after extracting `ImageBitmap` via `captureLayer.toImageBitmap()` (guarded by `withTimeoutOrNull`), the `finally` block clears `pendingCapture = null` and calls `graphicsContext.releaseGraphicsLayer(captureLayer)` before the `440ms` wipe animation even begins.
  - The wipe animation itself is wrapped in `try { wipeProgress.animateTo(...) } finally { isWiping = false; wipeSnapshot = null; wipeProgress.snapTo(0f) }`. If a rapid successive theme change cancels `LaunchedEffect` mid-capture or mid-wipe, or if `ThemeWipeHost` leaves composition, both `captureLayer` and `wipeSnapshot` are released cleanly with no stale captures or stuck overlay.
  - Added `val holePath = remember { Path() }` and `holePath.reset()` inside the `Canvas` overlay to avoid per-frame `Path` allocations during the `440ms` wipe.

---

## 4. How the Radial Theme-Wipe Appearance Was Preserved

- The circular reveal still expands from `requestedOrigin` (populated from `SettingsScreen`'s theme selector coordinates via `ThemeWipeController.prepareWipeFrom(...)`) across `computeMaxWipeRadius(wipeOrigin, width, height)` using the identical `ThemeWipeEasing` (`CubicBezierEasing(0.28f, 0.04f, 0.24f, 1.0f)`) and `CalqMotion.themeWipeDurationMs` (`440ms`).
- `Canvas` (`testTag("theme_wipe_overlay")`) continues rendering the frozen previous-theme `ImageBitmap` (with `oldBg` fallback if capture times out or fails on a device/headless environment) clipped outside the expanding oval (`ClipOp.Difference`) while `content(activeDarkTheme)` beneath renders the live new theme.
- Unconsumed `pendingOrigin` tokens continue expiring after `450ms`, and taps that keep the same effective theme still skip the wipe cleanly.

---

## 5. What Changed in the C/AC Blur Interaction

- **Assessment:** During the `185ms` C/AC clear vanish, the ghost numeral was already shrinking (`1f -> 0.962f`), lifting (`-8.dp`), and rapidly fading out (`1f -> 0f` via `NumeralVanishAlphaEasing`), while Android 8–11 (`API < 31`) already ran without blur. Constructing a new `BlurEffect(mainBlurPx, mainBlurPx, TileMode.Decal)` on every animation frame over `185ms` added offscreen multi-pass Gaussian blur render-target work and object allocations only on `API 31+` for negligible visual contribution.
- **Change Made:**
  - Removed `BlurEffect` creation and `renderEffect` assignment from the clear vanish ghost's `graphicsLayer` in `CalculatorScreen.kt`, retaining the pure GPU-composited `translationY`, `scaleX`/`scaleY`, `alpha`, and `TransformOrigin(1f, 0.5f)` choreography for both the expression row and primary display row, plus the `70ms`-delayed incoming `0` settle and the resting `AC` breath pulse.
  - Set `CalqMotion.clearVanishBlurDp = 0f` in `Color.kt` (remaining within `ClearVanishUnitTest`'s `0f..3f` token assertion) and removed unused `Build`, `BlurEffect`, and `TileMode` imports from `CalculatorScreen.kt`.

---

## 6. Caret Inactivity Threshold and Resume Behavior

- **Selected Inactivity Window & Rationale:**
  - Replaced `rememberInfiniteTransition("calcExprCaretBlink")` in `StitchCalculatorDisplay` with a coroutine-driven `Animatable` inside `LaunchedEffect`, configured via `CalqMotion.caretBlinkPeriodMs = 530` and `CalqMotion.caretBlinkCycleCount = 5`.
  - Five full `530ms` fade-out + `530ms` fade-in cycles produce an active blink window of **`5,300 ms` (`5.3 seconds`)**—long enough that normal pauses while reading digits or choosing the next operator keep natural blinking active, while bounding idle animation to ~5 seconds rather than running indefinitely.
  - Once the 5 cycles finish, `caretAlphaAnim.snapTo(1f)` leaves the caret **solidly visible** (`alpha = 1f`) so the user can still clearly see the active insertion position in the expression without burning frames or battery.
- **Activity Resume & Lifecycle Gating:**
  - The caret coroutine is wrapped in `lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED)` and keyed on:
    - `showExpressionCursor` (`false` immediately snaps alpha to `0f` and exits),
    - `reducedMotion` and `isDrawerOpen` (`true` snaps alpha to `1f` without blinking while the drawer covers the calculator or reduced motion is active),
    - `expression` and `clampedCursor` (any typing, backspace, function insert, or cursor move restarts the `5.3s` blink window),
    - `angleUnit` (toggling `DEG`/`RAD` restarts the window),
    - `caretActivityNonce` (incremented in expression `detectTapGestures`, so tapping the expression text even at the same cursor index resumes blinking).
  - Returning from background or closing the navigation drawer while `showExpressionCursor == true` automatically restarts the `5.3s` blink cycle cleanly.
- **Recomposition Elimination:**
  - `caretAlphaAnim.value` is read **only inside `.drawWithContent { ... }`** on both the Landscape and Portrait expression `Text` nodes instead of during `StitchCalculatorDisplay` composition, eliminating full-display recompositions on every caret blink frame.

---

## 7. Reduced-Motion and Accessibility Handling

- **`ThemeWipeHost`:** When `rememberReducedMotion()` is `true`, no `GraphicsLayer` capture or radial wipe animation is scheduled; `activeDarkTheme` switches immediately to `targetDarkTheme` with zero `theme_wipe_overlay`.
- **Calculator C/AC Clear:** When `reducedMotion` is `true`, `activeGhost` remains `null`, vanish and pulse `Animatable` values snap cleanly, and cleared `"0"` appears immediately.
- **Calculator Caret:** When `reducedMotion` is `true`, `caretAlphaAnim` snaps to steady `1f` (when `showExpressionCursor == true`) or `0f` (when `false`) with zero running animations.
- **Accessibility & Input Preservation:** `exprTextLayout?.getOffsetForPosition(...)` tap-to-position, `clampedCursor` auto-scroll into view, `display_expression_text` / `display_main_text` test tags, live-region error announcements, and key touch targets remain completely intact.

---

## 8. Expected Performance Benefits Versus Measured Results

- **Expected Benefits (from static code inspection):**
  - **Idle & Typing Rendering:** Eliminates continuous root-level offscreen `GraphicsLayer.record` + `drawLayer` wrapping across all CALQ screens when idle, navigating, scrolling, or calculating.
  - **C/AC Clear Interactions:** Eliminates per-frame `BlurEffect` allocations and multi-pass Gaussian blur shader work on Android 12+ during `185ms` clear transitions, while keeping pure hardware transform properties (`translationY`, `scale`, `alpha`).
  - **Calculator Expression Editing & Idle:** Eliminates perpetual `60–120 Hz` infinite-transition ticks and `StitchCalculatorDisplay` recompositions during prolonged expression idle, backgrounding, or drawer open states; while blinking is active (`5.3s`), updates are isolated to expression `drawWithContent`.
- **Measured Results:**
  - No runtime GPU profiling, frame-time tracing, or power telemetry was executed in this environment (`compile_applet` build verification only); no numerical GPU/battery gains are claimed beyond these static architectural changes.

---

## 9. Potential Visual or Lifecycle Regression Risks

1. **First Frame Timing of Event-Driven `ThemeWipeHost` Capture:**
   - Capturing the previous theme now relies on `pendingCapture` triggering one `drawWithContent` frame within `48ms` (`withTimeoutOrNull(48L)`). If the window surface is severely stalled or not drawing (for example under an atypical Robolectric/headless clock step without draw traversal), `snapshot` gracefully falls back to `oldBg` (`wipeFallbackColor`) rather than stalling the theme switch.
2. **Rapid Toggle During the Single Capture Frame:**
   - Wrapping both capture and animation in `try { ... } finally { ... }` ensures `captureLayer` is released via `graphicsContext.releaseGraphicsLayer` and `pendingCapture`/`isWiping` reset cleanly, though rapid consecutive toggles are deferred to final visual verification.
3. **Subtle Visual Difference on C/AC Clear (API 31+):**
   - Clearing numerals on Android 12+ will now appear sharp rather than subtly softened by a `2.dp` Gaussian blur during fade/lift, matching Android 8–11 behavior.
4. **Non-Input Utility Keys After Caret Idle Timeout:**
   - Once the expression caret stops blinking after `5.3s` of inactivity, changing `expression`, moving or tapping the expression cursor, toggling `DEG`/`RAD`, closing the drawer, or resuming the activity wakes blinking; tapping a no-op key (like `)` when unmatched or `.` when already present) does not trigger a blink restart because expression state does not change.
5. **Out-of-Scope Caret (`UnitConverterScreen.kt`):**
   - `UnitConverterScreen.kt`'s focused input field still uses `rememberInfiniteTransition("converterCaretBlink")` and was intentionally left untouched per Question 2's strict calculator-only exclusions.

---

## 10. Scenarios Reserved for Final Consolidated Testing

1. **Theme Wipe Visual & Test Verification (`ThemeWipeTest` + Manual Flow):** Verify Light → Dark, Dark → Light, same-theme no-op, rapid back-to-back theme switches mid-wipe, reduced-motion immediate switch, and confirm zero `theme_wipe_overlay` leak after completion.
2. **Idle Root Rendering Check:** Verify `ThemeWipeHost` renders CALQ identically across Calculator, Drawer, History, Modes, Formulas, Graphing, Matrix, and Settings without offscreen artifacts or clipping regressions.
3. **C/AC Clear Choreography (`ClearVanishRobolectricTest`, `ClearVanishUnitTest` + Manual Flow):** Verify `C` on populated calculation (Portrait & Landscape), mid-vanish typing interruption, error-state clear, resting `AC` breath pulse, and `reducedMotion` instant clear.
4. **Caret Blink Activity Lifecycle:** Type an expression (`12+34`), confirm caret blinks smoothly (`~530ms`), wait `> 5.5s` without input and confirm caret stops blinking cleanly at solid `alpha = 1f`, tap expression text or type a digit and confirm blinking resumes for another `~5.3s`; also test drawer open/close, background/foreground resume, and `reducedMotion = true` (`Remove animations`).
5. **Full Consolidated Test Suite:** Run the entire existing unit and Robolectric suite (including `ClearVanish*`, `ThemeWipeTest`, `HomeScreenRedesignRobolectricTest`, `UxRefinement*`, and `CalqAppShell` tests) once **Question 4** is also implemented.

---

## 11. Confirmation That Question 4 Remains Untouched

- **Question 4 (Dynamic Graph Sampling During Gestures):** Not modified (`GraphingScreen.kt`, `GraphingViewModel.kt`, and curve sampling density/viewport gesture rendering remain untouched).
- **Questions 5, 3, and 1:** Previously completed and preserved without modification or regression (`SettingsViewModel` startup synchronization, `MainActivity` pre-draw theme gate and lazy factory, and split `CalculatorSessionState` hot-path states remain intact).
