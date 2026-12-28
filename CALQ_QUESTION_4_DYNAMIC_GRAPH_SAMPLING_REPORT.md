# CALQ — Question 4: Dynamic Graph Sampling During Active Gestures Report

**Task Scope:** Question 4 (Dynamic Sample Scaling During Active Graph Gestures)  
**Sequence Position:** Step 5 of 5 (Question 5 Complete → Question 3 Complete → Question 1 Complete → Question 2 Complete → **Question 4 Complete**)  
**Build Verification:** `compile_applet` succeeded after all edits; full unit/Robolectric test execution intentionally deferred per the agreed consolidated testing policy.

---

## 1. Original Graph-Sampling Behavior

Inspection of `GraphingScreen.kt` and `GraphEvaluator.kt` confirmed the reported baseline behavior:

- `GraphCanvasRenderCache.ensureCurves(...)` computed a fixed sample count on every viewport change using:
  `val samples = (w / 2f).toInt().coerceIn(240, 640)`
- On standard device widths (`w >= 1280 px`), every pan or pinch-zoom frame evaluated `640` points (`0..640`) per active curve through `CompiledGraphFunction.evaluateAt(...)`, executed `GraphEvaluator.hasDiscontinuityBetween(...)` across adjacent sample pairs (including 4-step bisection probes on sign flips), and rebuilt up to `641`-vertex `Path` objects per curve continuously during touch motion.
- `GraphCanvasRenderCache.ensureCurves(...)` keyed its cache only on `(functions, viewport, angleUnit, width, height)` with no sampling-quality key.

---

## 2. Files Inspected and Modified

### Modified Files
- `app/src/main/java/com/example/ui/GraphingScreen.kt`
- `CALQ_QUESTION_4_DYNAMIC_GRAPH_SAMPLING_REPORT.md`

### Inspected (Verified Without Modification)
- `app/src/main/java/com/example/math/GraphEvaluator.kt`
- `app/src/main/java/com/example/viewmodel/GraphingViewModel.kt`
- `app/src/main/java/com/example/ui/GraphPngExporter.kt`
- `app/src/test/java/com/example/GraphEvaluatorTest.kt`
- `app/src/test/java/com/example/UiObstaclesAuditRobolectricTest.kt`
- `app/src/test/java/com/example/Phase1MicroInteractionRobolectricTest.kt`
- `app/src/test/java/com/example/Round2ComplianceRobolectricTest.kt`
- `app/src/test/java/com/example/UxRefinementRobolectricTest.kt`
- `app/src/test/java/com/example/UxRefinementUnitTest.kt`

---

## 3. Interactive Sampling Resolution

Introduced `GraphSamplingQuality.INTERACTIVE` and `GraphSamplingConfig.resolveSampleCount(canvasWidthPx, quality)` in `GraphingScreen.kt`:

- **Formula:** `(canvasWidthPx / 6f).toInt().coerceIn(160, 200)` (`INTERACTIVE_MIN_SAMPLES = 160`, `INTERACTIVE_MAX_SAMPLES = 200`).
- **Behavior:** On typical phone widths (e.g., `1080 px` → `180` points; `1236 px` → `200` points; wide displays clamped at `200` points; narrower panes clamped at `160` points), active drag and pinch-zoom frames evaluate `160–200` points per active curve rather than `640`.
- **Scope Restriction:** Applied solely to `CartesianGraphCanvas` interactive touch rendering; `GraphPngExporter` and `GraphingViewModel.traceAt(...)` were left untouched at full precision.

---

## 4. Final-Quality Sampling Resolution

Introduced `GraphSamplingQuality.FINAL`:

- **Formula:** `(canvasWidthPx / 2f).toInt().coerceIn(240, 640)` (`FINAL_MIN_SAMPLES = 240`, `FINAL_MAX_SAMPLES = 640`).
- **Preservation:** Exact mathematical equivalence to the original baseline sampling density, producing the full `640`-point curve (or `(w / 2f)` bounded by `240..640`) on initial launch, idle viewing, discrete zoom/reset toolbar button presses, expression/angle changes, and once interactive gestures finish settling.

---

## 5. Gesture Detection and Settling Strategy

`CartesianGraphCanvas` coordinates two lightweight Compose `pointerInput` layers alongside the existing `detectTapGestures` tap-to-trace handler without adding any external gesture framework:

1. **Gesture Start Detection:**
   - Inside `detectTransformGestures { centroid, pan, zoom, _ -> ... }`, whenever `pan != Offset.Zero || (zoom != 1f && zoom > 0f)`, `enterInteractiveSampling()` is called synchronously **before** invoking `onZoomAt(...)` / `onPan(...)`.
   - This guarantees `samplingQuality` transitions to `GraphSamplingQuality.INTERACTIVE` before the first dragged/zoomed frame draws, while simple taps (`click` / `tap-to-trace`) that produce no transform delta remain cleanly in `FINAL` quality without switching modes.
2. **Non-Consuming Multi-Touch Pointer Lifecycle Tracking:**
   - A companion `.pointerInput(Unit)` modifier runs `awaitEachGesture` observing `PointerEventPass.Initial` (without consuming events) from `awaitFirstDown(requireUnconsumed = false)` while `event.changes.any { it.pressed }`.
   - `hasActivePointers` stays `true` across single-finger pans, two-finger pinch-zooms, and finger handoffs (e.g., lifting one of two fingers while continuing to drag), preventing premature mode switches mid-gesture.
   - If a new touch begins while a previous settle debounce is pending (`samplingQuality == INTERACTIVE`), the pending `settleJob` is cancelled immediately to avoid a wasted intermediate `640`-point pass between consecutive gestures.
3. **Debounced Settling & Cancellation Safety:**
   - When all pointers lift (`!event.changes.any { it.pressed }`) or the gesture is cancelled/interrupted (`finally` block resets `hasActivePointers = false`), `scheduleFinalQualitySettle()` launches a coroutine on `gestureScope` waiting `GraphSamplingConfig.SETTLE_DEBOUNCE_MS = 140L` (`140 ms`).
   - Once `140 ms` elapse with `!hasActivePointers`, `samplingQuality` switches back to `GraphSamplingQuality.FINAL`, triggering a single high-resolution redraw at the settled viewport.
   - If `CartesianGraphCanvas` leaves composition mid-settle, `gestureScope` (`rememberCoroutineScope()`) cancels the pending debounce cleanly.

---

## 6. Discontinuity and Asymptote Safeguards

- `GraphEvaluator.kt` mathematical compilation, RPN/opcode evaluation, `AngleUnit` handling, domain NaN guards (`1/x`, `ln(x)`, `sqrt(x)`, `tan(x)`, `asin`/`acos`), and `ySpan * 4.0` range bounds are completely unchanged.
- During `GraphSamplingQuality.INTERACTIVE`, `ensureCurves(...)` **retains** both finite-value discontinuity checks (`!y.isFinite()`) and `GraphEvaluator.hasDiscontinuityBetween(...)` across every adjacent sample pair (including the 4-step sign-flip bisection probe for vertical asymptotes such as `1/x` and `tan(x)`).
- Because the 4-step bisection runs **only** on adjacent finite points with opposite signs rather than across all `160–200` samples, asymptotes and poles are not bridged by false vertical segments during pan/zoom while non-crossing segments incur zero bisection overhead.
- `FINAL` mode restores the full `240..640` sample spacing and identical discontinuity/asymptote rendering once the gesture settles.

---

## 7. Cache Compatibility and Invalidation Behavior

Integrated cleanly with Question 5's `GraphCanvasRenderCache`:

- Added `private var curveQuality: GraphSamplingQuality? = null` to `GraphCanvasRenderCache` and included `curveQuality == quality` in `ensureCurves(...)`'s cache-hit guard.
- **No Low-Res Cache Poisoning:** An `INTERACTIVE` evaluation at viewport `V` can never satisfy a subsequent `FINAL` draw at the same viewport `V`, ensuring settled curves always upgrade to `640`-point quality.
- **Grid & Axis Cache Preserved Across Quality Transition:** Because `ensureGridAndAxes(...)` remains keyed strictly on `(viewport, width, height)`, upgrading curves from `INTERACTIVE` → `FINAL` at the settled viewport hits the grid/axes cache (`O(1)` skip) and only regenerates the curve `Path` pool.
- **Bounded Resource Reuse:** `GraphCanvasRenderCache` continues reusing its pre-allocated `pathPool` (`Path.rewind()`), `curveColors`, and `rpnScratch: DoubleArray` in place with zero unbounded cache maps or per-frame heap growth.

---

## 8. Expected Performance Benefits Versus Measured Results

- **Expected Benefits (from static code inspection):**
  - Reduces per-frame curve evaluations and `Path` vertex segments from `640` to `160–200` points per active curve (~69%–75% fewer sample evaluations per frame on typical wide displays) during active pan and pinch-zoom gestures.
  - Cancels pending high-resolution recalculations when consecutive drags/pinches occur within `140 ms`, eliminating redundant `640`-point passes mid-sequence.
  - Preserves O(1) cache hits when tapping trace points or recomposing at a settled viewport.
- **Measured Results:**
  - No runtime frame-time profiling, CPU sampling, or physical gesture latency measurements were collected in this environment (`compile_applet` build verification only); no numerical FPS or latency gains are claimed beyond static inspection.

---

## 9. Potential Mathematical, Rendering, or Lifecycle Regression Risks

1. **Subtle Visual Step Refinement on High-Frequency Curves During Fast Pan/Zoom:**
   - Tight oscillations (e.g., `sin(15x)` zoomed out) or tight corners in `INTERACTIVE` (`160–200` pts) may look subtly more polygonal while moving rapidly before snapping cleanly to `640`-pt smoothness `140 ms` after release.
2. **Even-Order Poles Under Coarse Spacing:**
   - Because `hasDiscontinuityBetween` uses sign-flip bisection, an even-order pole (e.g., `1/x^2`) straddled at nearly identical `y` heights on opposite sides of `x = 0` could briefly bridge if both samples fall within `ySpan` during a coarse `160–200`-point pass, though it resolves cleanly at `640`-pt quality `140 ms` after release.
3. **Toolbar Zoom / Reset Within the `140 ms` Window:**
   - If the user releases a drag and immediately taps `+`, `-`, or `Reset` within `140 ms`, that frame draws with `INTERACTIVE` until the active `settleJob` fires at `140 ms` and upgrades to `FINAL`.
4. **Test Timing Dependency on Virtual Clock:**
   - Existing Robolectric tests (`UiObstaclesAuditRobolectricTest`, `Phase1MicroInteractionRobolectricTest`) invoke `composeTestRule.waitForIdle()`, which advances past the `140 ms` settle delay; any future test asserting mid-gesture `INTERACTIVE` state will need `mainClock.autoAdvance = false`.

---

## 10. Scenarios Reserved for Final Consolidated Testing

1. **Sample Count & Cache Separation Unit Checks:** Verify `GraphSamplingConfig.resolveSampleCount(...)` across narrow (`480px`), typical (`1080px`), and wide (`1440px+`) widths returns `160..200` for `INTERACTIVE` and `240..640` for `FINAL`, and verify `GraphCanvasRenderCache` recomputes when `quality` changes at identical `(functions, viewport, angleUnit, w, h)`.
2. **Pan & Pinch-Zoom Transitions:** Drag across single and multiple active curves (including complex functions like `sin(x) + cos(3x) + tan(x)`), verify smooth `INTERACTIVE` plotting during touch, then verify crisp `FINAL` `640`-point curve resolution returns `~140 ms` after lift with zero viewport jump.
3. **Multi-Touch Handoff & Consecutive Gestures:** Start 2-finger pinch, lift 1 finger into 1-finger pan, release, and start a second drag within `<140 ms`; verify continuous `INTERACTIVE` sampling throughout and single clean `FINAL` rebuild after final release.
4. **Gesture Cancellation & Tap-to-Trace:** Interrupt a drag (`ACTION_CANCEL`) and verify `FINAL` restoration; tap-to-trace on `sin(x)` without dragging (`UiObstaclesAuditRobolectricTest`) and verify `FINAL` remains uninterrupted with accurate crosshair snap.
5. **Discontinuities & Domain Boundaries During Gestures:** Pan/zoom across `1/x`, `tan(x)`, `ln(x)`, and `sqrt(x)` in `RAD` and `DEG` and confirm no false vertical pole connections or domain crashes appear during interactive sampling or final settle.
6. **Full Consolidated Test Suite Across Questions 5, 3, 1, 2, and 4:** Run the entire project unit and Robolectric test suite (`./gradlew :app:testDebugUnitTest`) and perform comprehensive regression review now that all five implementation tasks are complete.

---

## 11. Confirmation That Previous Four Optimization Decisions Remain Intact

- **Question 5 (Surgical Hot-Path Optimization):** `CalculatorSessionState` split, `CalqAppShell` collection optimizations, and `GraphCanvasRenderCache` `Path`/scratch pooling remain intact (extended cleanly with `curveQuality` keying).
- **Question 3 (Lazy ViewModel Initialization & State Preservation):** `CalqViewModelFactory` lazy secondary ViewModel resolution and `SavedStateHandle` persistence in `GraphingViewModel` remain untouched.
- **Question 1 (First-Frame Theme Accuracy):** `SettingsViewModel.startupState` and `MainActivity` pre-draw synchronization remain untouched.
- **Question 2 (GPU Effects & Rendering Efficiency):** Event-driven `ThemeWipeHost`, transform-only C/AC clear vanish, and activity-aware calculator caret blinking remain untouched.
