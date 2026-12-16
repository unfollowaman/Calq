# CALQ — Google Play Store Publication Readiness Audit

**Audit Date:** 2026-12-16  
**Audited Application:** Calq (`com.aistudio.calq.vtzx`)  
**Version Audited:** `versionName = "1.0"`, `versionCode = 1`  
**Overall Readiness Verdict:** **NO — Specific blockers must be resolved.**

---

## 1. Executive Summary

CALQ is a 100% offline-first native Android scientific calculator, graphing plotter, matrix solver, unit converter, educational formula reference, and mini-game (*Morning Rush — Late Student Runner*) built with Kotlin (`2.2.10`), Jetpack Compose (`2024.09.00`), Room (`2.7.0`), and Preferences DataStore (`1.1.7`).

From a functional, architectural, and API-targeting standpoint, CALQ has a strong technical baseline:
- **Target API 36 Compliance:** `targetSdk = 36` (Android 16) satisfies Google Play's August 31, 2026 target API level requirement for new apps and app updates (`PASS`).
- **Strictly Offline / Zero-SDK Telemetry:** Release classpath analysis confirms zero networking libraries, zero ad SDKs, zero analytics/crash-reporting SDKs, and zero Firebase runtime dependencies (`PASS`).
- **16 KB Page-Size Compatibility:** Both bundled native shared libraries (`libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` across all 4 ABIs) are verified 16 KB ELF-aligned (`PT_LOAD p_align = 0x4000`) (`PASS`).
- **Zero Static Lint Errors:** `:app:lintDebug` and `:app:lintVitalRelease` completed with `0 errors` (`53 warnings`) and `:app:compileReleaseKotlin` passed cleanly (`PASS`).

However, **CALQ is NOT yet ready for Google Play Store publication** due to critical release-engineering, privacy/backup, testing, and store-compliance blockers verified during this audit:

1. **`<CRITICAL>` Signed Release AAB Build Fails (`:app:signReleaseBundle`):** No release upload keystore exists in the repository or environment (`my-upload-key.jks` / `KEYSTORE_PATH` / `STORE_PASSWORD` / `KEY_PASSWORD` missing), blocking generation of a Play-submittable signed `.aab` (`FAIL`).
2. **`<CRITICAL>` Missing Privacy Policy URL & Play Console Store-Listing Assets / Disclosures:** No Privacy Policy URL, privacy disclosure text, developer support contact email/website, `512×512` Play Store icon, `1024×500` Feature Graphic, or store screenshots exist in the project (`FAIL`).
3. **`<HIGH>` Unit/Robolectric Test Suite Has 1 Active Failure (`148/149` Passed):** `Phase1MicroInteractionRobolectricTest.keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic` fails with `kotlinx.coroutines.test.UncaughtExceptionsBeforeTest` caused by an unawaited background Room write (`CalculatorViewModel.onEquals()` launching `viewModelScope.launch { repo.saveCalculation(...) }` inside `MutableStateFlow.update`) touching a closed in-memory SQLite database (`FAIL`).
4. **`<HIGH>` Release Optimization Disabled (`isMinifyEnabled = false`, `isShrinkResources` unset, `isCrunchPngs = false`) & Template `applicationId` (`com.aistudio.calq.vtzx`):** Release builds ship unminified/unshrunk bytecode, retain unused template resources/fonts, and use an AI Studio-suffixed application ID that should be finalized before first Play upload because `applicationId` cannot be changed after publication (`PARTIAL` / `HIGH`).
5. **`<HIGH>` Unconfigured Android Auto Backup Rules (`android:allowBackup="true"` with TODO templates):** User calculation history, saved calculations, formula bookmarks (`calq_history.db`), and preferences (`calq_preferences`) are automatically backed up to Google Drive / device transfer without explicit `<include>`/`<exclude>` rules or privacy disclosure (`PARTIAL`).

---

## 2. Scope, Methodology & Verification Matrix

### 2.1 Audit Constraints
- **Read-Only Audit:** Zero application source files, manifests, Gradle files, signing configs, resources, ProGuard rules, or tests were modified.
- **Single Deliverable:** Only `/CALQ_PLAY_STORE_READINESS_AUDIT.md` was created in the workspace root.
- **Temporary Diagnostic Outputs Generated During Verification:** Running read-only Gradle verification tasks generated standard temporary build artifacts under `app/build/` (e.g., `app/build/reports/lint-results-debug.*`, `app/build/test-results/testDebugUnitTest/*`, `app/build/intermediates/**`, and `build/reports/problems/problems-report.html`). No signed `.aab` or `.apk` was produced because `:app:signReleaseBundle` failed.

### 2.2 Verification Matrix

| Verification Area | Command / Method | Outcome | Status |
|---|---|---|---|
| **Gradle & Build Config** | `view_file` on `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `proguard-rules.pro` | Verified exact SDKs, plugins, signing config, build flags, and dependency catalog | `PASS` |
| **Release Kotlin Compilation** | `./gradlew :app:compileReleaseKotlin :app:lintDebug --console=plain` | Exit code `0` — release Kotlin compiled cleanly | `PASS` |
| **Android Lint (Debug & Release Vital)** | `./gradlew :app:lintDebug` + `:app:lintVitalRelease` (inside `:app:bundleRelease`) | Exit code `0` — `0 errors`, `53 warnings` (`app/build/reports/lint-results-debug.txt`) | `PASS` (with warnings) |
| **Release App Bundle (`.aab`)** | `./gradlew :app:bundleRelease --console=plain` | Exit code `1` — `packageReleaseBundle` succeeded, `:app:signReleaseBundle FAILED` (missing `/app/applet/my-upload-key.jks`) | `FAIL` |
| **Merged Release Manifest** | Inspected `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml` | Verified final merged permissions, providers, services, receivers, and attributes | `PASS` |
| **16 KB Native ELF Alignment** | Python ELF `PT_LOAD` `p_align` scan across `app/build/intermediates/merged_native_libs/release/mergeReleaseNativeLibs/out/lib/*/*.so` | All 8 `.so` files (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) report `p_align=['0x4000', ...]` | `PASS` |
| **Unit & Robolectric Tests** | `./gradlew :app:testDebugUnitTest` + inspected `TEST-com.example.Phase1MicroInteractionRobolectricTest.xml` | Exit code `1` — `149 tests completed, 1 failed` (`UncaughtExceptionsBeforeTest` in Room async save) | `FAIL` |
| **Release Dependency Tree** | `./gradlew :app:dependencies --configuration releaseRuntimeClasspath --console=plain` | Confirmed strictly local AndroidX + Kotlin libraries; no network/ads/analytics/Firebase | `PASS` |
| **Source Code & Security Scan** | `grep` + `view_file` across `app/src/main/**` (`13,572` LOC across `43` Kotlin files) | Verified permissions, FileProvider, ViewModels, math engines, DataStore/Room, UI & insets | `PASS` |
| **Play Console / Physical Device Runtime** | No Play Console access, no ADB/emulator in container | Account KYC/D-U-N-S, 12-tester closed test, IARC form, Data Safety form, R8 runtime smoke test | `UNVERIFIED` / `NOT RUN` |

---

## 3. Application Identity & Build Configuration Audit

| Property | Observed Value | Source | Play Store Assessment | Status |
|---|---|---|---|---|
| **App Name (`app_name`)** | `Calq` (4 chars) | `app/src/main/res/values/strings.xml:2` | <= 30 chars, no emojis, no ALL CAPS, no buzzwords; matches `metadata.json` (`"Calq"`) | `PASS` |
| **`applicationId`** | `com.aistudio.calq.vtzx` | `app/build.gradle.kts:12` | `<HIGH>` Contains AI Studio scaffold suffix `.vtzx`. Permanent once published on Play Store—confirm/replace with owned reverse-domain ID before upload | `PARTIAL` |
| **`namespace`** | `com.example` | `app/build.gradle.kts:8` | Package namespace differs from `applicationId` (allowed by AGP, though `com.example` reflects scaffold origin) | `INFO` |
| **`versionCode` / `versionName`** | `1` / `"1.0"` | `app/build.gradle.kts:15-16` | Valid initial release integers/string; `BuildConfig.VERSION_NAME` rendered in About & Drawer | `PASS` |
| **`compileSdk`** | `36` (`minorApiLevel = 1`) | `app/build.gradle.kts:9` | Targets Android 16 SDK | `PASS` |
| **`targetSdk`** | `36` (Android 16) | `app/build.gradle.kts:14` | Meets Google Play's August 31, 2026 mandatory `targetSdk >= 36` rule for phones/tablets | `PASS` |
| **`minSdk`** | `26` (Android 8.0) | `app/build.gradle.kts:13` | Valid; note `mipmap-anydpi-v26` and `SDK_INT >= O` check in `Color.kt:137` trigger `ObsoleteSdkInt` warnings | `PASS` |
| **`isMinifyEnabled` (release)** | `false` | `app/build.gradle.kts:42` | `<HIGH>` R8 code shrinking, obfuscation, and optimization disabled for release | `FAIL` |
| **`isShrinkResources` (release)** | Not configured (`false`) | `app/build.gradle.kts:40-47` | `<MEDIUM>` Unused resources (7 colors in `colors.xml`, 2 unused fonts `chakra_petch.ttf` & `inter.ttf`) remain in release bundle | `PARTIAL` |
| **`isCrunchPngs` (release)** | `false` | `app/build.gradle.kts:41` | PNG lossless compression disabled (`ic_launcher_foreground.png` is 86 KB) | `LOW` |
| **`proguard-rules.pro`** | Default commented template only | `app/proguard-rules.pro:1-22` | `<MEDIUM>` If `isMinifyEnabled = true` is turned on, ProGuard/R8 rules must be validated via release smoke testing | `PARTIAL` |
| **`dependenciesInfo`** | `includeInApk = false`, `includeInBundle = true` | `app/build.gradle.kts:63-66` | Compliant: dependency metadata included in Play AAB for Play Console insights & excluded from standalone APKs | `PASS` |
| **Build Feature Flags** | `compose = true`, `buildConfig = true` | `app/build.gradle.kts:58-61` | Valid | `PASS` |
| **Root Plugins / `.env.example`** | `secrets` & `google-services` declared `apply false` in root `build.gradle.kts:6-7`; `googleServices.missing.passthrough=true` in `gradle.properties:28`; `.env.example` commented out; `metadata.json` lists `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API` | `build.gradle.kts`, `gradle.properties`, `.env.example`, `metadata.json` | Unused at runtime (`app/build.gradle.kts` does not apply them); `.env.example` and `metadata.json` are AI Studio workspace files | `INFO` |
| **Non-App Workspace Artifacts** | `/public/assets/aistudio/` (20 HTML/image/MD design files), `/debug.keystore.base64` | Root directory | Not packaged into `app/src/main`, though `debug.keystore.base64` / `public/` clutter VCS hygiene | `LOW` |

---

## 4. Release Build, Signing & Artifact Readiness

### 4.1 Release Bundle Execution (`:app:bundleRelease`)
Running `./gradlew :app:bundleRelease --console=plain` compiled Kotlin, packaged resources, analyzed `lintVitalRelease`, merged native libraries, dexed release classes, and packaged the intermediate bundle—then **failed at `:app:signReleaseBundle` (exit code 1)**:

```text
> Task :app:stripReleaseDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so, libdatastore_shared_counter.so.
> Task :app:signReleaseBundle FAILED
A problem was found with the configuration of task ':app:signReleaseBundle' (type 'FinalizeBundleTask').
  - Type 'com.android.build.gradle.internal.tasks.FinalizeBundleTask' property 'signingConfigData.signingConfigData.storeFile' specifies file '/app/applet/my-upload-key.jks' which doesn't exist.
```

### 4.2 Signing & Keystore Audit
- `app/build.gradle.kts:24-30` configures `signingConfigs.release` cleanly without hardcoded credentials, reading `KEYSTORE_PATH` (fallback `${rootDir}/my-upload-key.jks`), `STORE_PASSWORD`, `keyAlias = "upload"`, and `KEY_PASSWORD` from environment variables.
- Neither `my-upload-key.jks` nor `KEYSTORE_PATH`/`STORE_PASSWORD`/`KEY_PASSWORD` exist in the build environment.
- **Google Play App Signing:** Google Play mandates **Play App Signing** and **Android App Bundle (`.aab`)** uploads for all new apps. Developers must generate a dedicated upload keystore (distinct from `debug.keystore` / `debug.keystore.base64`), enroll in Play App Signing in Play Console, keep the upload key private outside source control, and sign the release `.aab` before upload.
- **Status:** `FAIL` (`<CRITICAL>`) — No signed release `.aab` currently exists or can be built in the current environment.

### 4.3 Native Libraries & 16 KB Page-Size Verification
Although CALQ defines no custom C/C++ NDK code, two AndroidX dependencies package prebuilt native `.so` libraries:
- `libandroidx.graphics.path.so` (`androidx.graphics:graphics-path`)
- `libdatastore_shared_counter.so` (`androidx.datastore:datastore-core-android`)

Inspection of ELF program headers in `app/build/intermediates/merged_native_libs/release/mergeReleaseNativeLibs/out/lib/*/*.so` confirmed:
- `arm64-v8a/libandroidx.graphics.path.so`: ELF64, `PT_LOAD p_align=['0x4000', '0x4000', '0x4000']` (16 KB)
- `arm64-v8a/libdatastore_shared_counter.so`: ELF64, `PT_LOAD p_align=['0x4000', '0x4000', '0x4000']` (16 KB)
- `armeabi-v7a`, `x86`, `x86_64` variants: All `PT_LOAD` segments also have `p_align = 0x4000` (16 KB)

Additionally, `android:extractNativeLibs="false"` is automatically set in the merged release manifest (`AndroidManifest.xml:23`).  
Note: `stripReleaseDebugSymbols` printed an informational warning that it could not strip `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` (expected for pre-stripped AndroidX `.so` artifacts when NDK `llvm-strip` is omitted; not a build failure).  
**Status:** `PASS`

---

## 5. Manifest, Permissions, Exported Components & Hardware Feature Audit

### 5.1 Source vs. Merged Release Manifest
Inspected both `/app/src/main/AndroidManifest.xml` and `/app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`:

| Manifest Entry | Declared Attribute(s) | Origin | Audit Assessment | Status |
|---|---|---|---|---|
| `android.permission.VIBRATE` | Install-time (`normal` protection level) | Source `AndroidManifest.xml:4` | Used in `TactileFeedbackManager.kt:156-173` fallback when `View` is null. Primary UI uses `view.performHapticFeedback(...)` without `FLAG_IGNORE_GLOBAL_SETTING` | `PASS` |
| `com.aistudio.calq.vtzx.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `protectionLevel="signature"` | Merged by `androidx.core` | Standard AndroidX security permission for non-exported dynamic broadcast receivers | `PASS` |
| `MainActivity` | `exported="true"`, `MAIN`/`LAUNCHER`, `windowSoftInputMode="adjustResize"` | Source `AndroidManifest.xml:15-26` | Properly exported launcher activity; `adjustResize` supports IME handling (`GraphingScreen` / `MatrixScreen`) | `PASS` |
| `androidx.core.content.FileProvider` | `authorities="${applicationId}.fileprovider"`, `exported="false"`, `grantUriPermissions="true"` | Source `AndroidManifest.xml:28-36` | Scoped strictly via `res/xml/file_paths.xml:3-5` to `<cache-path name="shared_graphs" path="shared_graphs/" />` | `PASS` |
| `androidx.startup.InitializationProvider` | `exported="false"` (`EmojiCompatInitializer`, `ProcessLifecycleInitializer`, `ProfileInstallerInitializer`) | Merged by Jetpack libraries | Safe non-exported initialization provider | `PASS` |
| `androidx.room.MultiInstanceInvalidationService` | `exported="false"`, `directBootAware="true"` | Merged by `androidx.room` | Safe non-exported Room service | `PASS` |
| `androidx.profileinstaller.ProfileInstallReceiver` | `exported="true"`, `permission="android.permission.DUMP"` | Merged by `androidx.profileinstaller` | Standard Baseline Profile installer protected by system `DUMP` permission | `PASS` |
| **Sensitive / Restricted Permissions** | None (`CAMERA`, `RECORD_AUDIO`, `LOCATION`, `INTERNET`, `READ_MEDIA_*`, `POST_NOTIFICATIONS`, `QUERY_ALL_PACKAGES` absent) | Merged manifest | Zero dangerous/restricted permissions; zero `INTERNET` permission | `PASS` |
| **Hardware Features (`<uses-feature>`)** | None required | Merged manifest | Broad device compatibility across phones, foldables, tablets, and ChromeOS | `PASS` |

Note: `android:label="@string/app_name"` on `MainActivity` (`AndroidManifest.xml:18`) duplicates the `<application>` label and raises 1 `RedundantLabel` lint warning (`LOW`).

---

## 6. Privacy, Data Collection, Storage, Auto Backup & Data Safety Audit

### 6.1 Local Storage & File Footprint
CALQ stores all user data strictly on-device:
1. **Room SQLite Database (`calq_history.db`, schema v2, `app/schemas/com.example.data.CalqDatabase/2.json`):**
   - `calculations`: calculator expression, formatted result, timestamp (trimmed to 200 entries via `CalculationDao.HISTORY_RETENTION_LIMIT`).
   - `saved_calculations`: user-authored calculation title, expression, result, timestamp.
   - `formula_bookmarks`: bookmarked formula IDs and timestamps.
2. **Preferences DataStore (`calq_preferences`, `UserPreferences.kt:138`):**
   - Theme mode, legacy boolean migration key, angle unit, number format, haptics toggle, sound toggle, accent color preset, and `runner_high_score`.
3. **App Internal Cache (`context.cacheDir`):**
   - `click_*.wav`: 4 synthesized PCM mechanical click WAV files (`TactileFeedbackManager.kt:85`).
   - `shared_graphs/calq_graph_*.png`: User-initiated graph exports (pruned to latest 5 files in `GraphPngExporter.kt:468`), shared exclusively via user-triggered `ACTION_SEND` chooser (`FileProvider` URI).

### 6.2 Auto Backup & Device Transfer Finding (`<HIGH>`)
- `AndroidManifest.xml:7-9` specifies `android:allowBackup="true"`, `android:fullBackupContent="@xml/backup_rules"`, and `android:dataExtractionRules="@xml/data_extraction_rules"`.
- Both `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml:8-11` are **unconfigured Android Studio TODO templates** (`<!-- TODO: Use <include> and <exclude> to control what is backed up. -->`).
- Consequently, Android Auto Backup backs up `calq_history.db` and `calq_preferences` to the user's Google Drive backup by default without explicit domain filtering or user disclosure. While Auto Backup is legitimate Android OS functionality, leaving TODO template XML rules unconfigured violates release hygiene and should be intentionally configured (either explicitly excluding sensitive/transient data or explicitly scoping `sharedpref`/`database`/`datastore` paths and documenting OS backup in the privacy policy).

### 6.3 Privacy Policy & Data Safety Compliance (`<CRITICAL>`)
- **Missing Privacy Policy (`FAIL`):** Google Play Console requires a valid, publicly accessible Privacy Policy URL in **App content** (and on the store listing). Even though CALQ is 100% offline with zero network permissions or telemetry, the codebase contains **no Privacy Policy URL, no link in `AboutScreen.kt` or `SettingsScreen.kt`, and no hosted policy reference**.
- **Data Safety Form Guidance (for Play Console completion):**
  - Because CALQ has no `INTERNET` permission, zero networking libraries, and zero third-party analytics/ad SDKs, no personal or device data is transmitted off-device to developer servers or third parties (other than user-initiated `ACTION_SEND` PNG sharing to an app chosen by the user, and OS-managed Google Drive Auto Backup if left enabled).
  - In Play Console's **Data safety** form (`App content -> Data safety`), CALQ can accurately declare **No data collected** and **No data shared with third parties**—provided no network/analytics SDKs are added later and any OS-level backup/user-initiated share behavior is transparently described in the hosted Privacy Policy.

---

## 7. Network, Third-Party SDK & External Dependency Audit

### 7.1 Active Runtime Dependencies (`releaseRuntimeClasspath`)
Verified direct runtime dependencies:
- `org.jetbrains.kotlin:kotlin-stdlib:2.2.10`
- `androidx.compose:compose-bom:2024.09.00` (`ui`, `ui-graphics`, `ui-tooling-preview`, `material3`, `material-icons-core`, `material-icons-extended`)
- `androidx.activity:activity-compose:1.10.1`
- `androidx.core:core-ktx:1.18.0`
- `androidx.datastore:datastore-preferences:1.1.7`
- `androidx.lifecycle:lifecycle-{runtime-compose,runtime-ktx,viewmodel-compose}:2.8.7`
- `androidx.navigation:navigation-compose:2.8.9`
- `androidx.room:room-{ktx,runtime}:2.7.0`
- `org.jetbrains.kotlinx:kotlinx-coroutines-{android,core}:1.10.2`

### 7.2 Dormant Catalog & Network/SDK Verification
- **Zero Network Stack:** `Retrofit`, `OkHttp`, `Moshi`, `Coil`, `Firebase`, `Credential Manager`, `CameraX`, and `Play Services Location` remain commented out in `app/build.gradle.kts:78-119`, although their versions remain declared in `gradle/libs.versions.toml` (causing `34` `GradleDependency`/`NewerVersionAvailable` lint warnings).
- **Zero URLs / Telemetry / Ads / Billing:** Grep across `app/src/main/` found zero `http://`/`https://` endpoints, zero `WebView` instances, zero ad/mediation SDKs, and zero Play Billing libraries.
- **Open-Source License Attribution Gap (`<LOW>`):** `AboutScreen.kt:192-196` lists Jetpack Compose, Material 3, Room, DataStore, Navigation, Kotlin/Coroutines (Apache 2.0), and `Mulish`, `Instrument Sans`, and `Spline Sans Mono` (SIL OFL 1.1). However, `app/src/main/res/font/` also ships unused `chakra_petch.ttf` and `inter.ttf` (182 KB total font assets; `Type.kt:37-38` aliases them to `Mulish` and `InstrumentSans` without referencing those `.ttf` files). Unused fonts should either be removed or attributed if retained.

---

## 8. Security & Secure Coding Review

| Security Control | Evidence Inspected | Finding & Severity | Status |
|---|---|---|---|
| **Hardcoded Secrets / Keys** | `.env.example` (all commented), `app/build.gradle.kts` (`System.getenv`), grep across `app/src/main` | Zero hardcoded API keys, tokens, passwords, or private certs in source or Gradle | `PASS` |
| **Dynamic Code Loading (DCL)** | Grep for `DexClassLoader`, `PathClassLoader`, `System.load` | None present; strictly Play-compliant | `PASS` |
| **Logging & PII Leakage** | Grep for `Log.`, `println` across `app/src/main` | Zero debug log calls or console prints in production code | `PASS` |
| **FileProvider & Intent Sharing** | `GraphPngExporter.kt:459-508`, `res/xml/file_paths.xml`, `AndroidManifest.xml:28-36` | Non-exported `FileProvider`, scoped exclusively to `cacheDir/shared_graphs/`, sets `ClipData.newRawUri` and `FLAG_GRANT_READ_URI_PERMISSION`, wraps chooser start in `runCatching` | `PASS` |
| **SQL Injection / Room Queries** | `CalculationDao.kt`, `SavedCalculationDao.kt`, `FormulaBookmarkDao.kt` | All SQL uses compile-time-checked parameterized `@Query` and `@Insert` DAO methods; `MIGRATION_1_2` verified in `CalqDatabase.kt:33-56` | `PASS` |
| **Side-Effect in `StateFlow.update`** | `CalculatorViewModel.kt:458-492` | `<MEDIUM>` `onEquals()` launches `viewModelScope.launch { repo.saveCalculation(...) }` **inside** `_uiState.update { ... }`. If CAS retries occur under contention, duplicate coroutine inserts could fire; it also contributed to the failing Robolectric test's unawaited DB write after `db.close()` | `PARTIAL` |
| **Synchronous Cache I/O on Init** | `TactileFeedbackManager.kt:60-96`, `CalqAppShell.kt:121` | `<LOW>` `TactileFeedbackManager(context)` is created inside `remember(context)` during composition and synchronously writes up to 4 small WAV files (`click_*.wav`) to `cacheDir` on first launch if absent. Impact is minor (~few KB) and caught gracefully, though better offloaded to `Dispatchers.IO` | `PARTIAL` |

---

## 9. Target API (Android 15/16), Edge-to-Edge, Adaptive UI & Accessibility Audit

### 9.1 Target API 36 & Edge-to-Edge Compliance
- `targetSdk = 36` (`compileSdk = 36`) puts CALQ ahead of the August 31, 2026 requirement for Android 16.
- `MainActivity.kt:74,81-91` invokes `enableEdgeToEdge()` and dynamically updates `SystemBarStyle.dark(...)` / `SystemBarStyle.light(...)` as theme changes. No deprecated `windowOptOutEdgeToEdgeEnforcement` opt-out attribute exists in `themes.xml` or `values-v31/themes.xml`.
- All top-level screens (`CalculatorScreen`, `ModesScreen`, `HistoryScreen`, `UnitConverterScreen`, `SavedCalculationsScreen`, `FormulaLibraryScreen`, `SettingsScreen`, `AboutScreen`, `GraphingScreen`, `MatrixScreen`) plus `CalqAppShell`'s drawer & `SnackbarHost` apply `statusBarsPadding()`, `navigationBarsPadding()`, and (`CalculatorScreen`) `displayCutoutPadding()`, with `imePadding()` on keyboard-entry screens (`GraphingScreen`, `MatrixScreen`, `UnitConverterScreen`).

### 9.2 Adaptive Icon & Splash Screen
- `res/mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` pair `#000000` (`@color/ic_launcher_background`) with `432×432` RGBA `res/drawable-nodpi/ic_launcher_foreground.png`.
- `res/values-v31/themes.xml` configures Android 12+ SplashScreen with `windowSplashScreenAnimatedIcon = @drawable/calq_splash_icon`, which wraps `ic_launcher_foreground` at `144dp` inside a `288dp` box (`calq_splash_icon.xml`) to avoid circular cropping/blur.
- **Finding (`<LOW>`):** `MonochromeLauncherIcon` lint warnings on `ic_launcher.xml` and `ic_launcher_round.xml` — no `<monochrome>` layer is provided for Android 13+ themed icons / Android 16 QPR2 system tinting.

### 9.3 Adaptive Layouts, Touch Targets & Accessibility
- **Touch Targets:** Verified interactive controls across `SettingsScreen`, `SavedCalculationsScreen`, `MatrixScreen`, `GraphingScreen`, and `CalculatorScreen` maintain `>= 48.dp` touch targets (`CalqSpacing.touchTarget = 48.dp`), sizing only inner visuals (`36.dp` matrix chips, `38.dp` color swatches, `18–22.dp` icons) inside `48.dp` clickable containers.
- **Reduced Motion:** `Color.kt:133-159` (`rememberReducedMotion()`) reads `ValueAnimator.areAnimatorsEnabled()` (re-checked on `ON_RESUME`) and suppresses non-essential animations across transitions, key compression, dropdown chevrons, and Morning Rush.
- **Landscape Drawer Navigation Ergonomics (`<LOW>`):** `CalculatorScreen.kt:1304-1365` (`LandscapeCalculatorLayout`) omits the top-left menu `IconButton` present in portrait mode (`CalqSectionTopBar` on other screens retains it), leaving landscape calculator users reliant on edge-swipe gesture to open `ModalNavigationDrawer`.

---

## 10. Google Play Policy, Content Rating (IARC), Target Audience & Store Listing Compliance

| Policy / Console Area | Assessment Against CALQ | Severity & Impact | Status |
|---|---|---|---|
| **Prohibited Content & Functionality** | Pure offline math utility + benign endless-runner Easter egg (*Morning Rush*). Zero deceptive claims, zero hidden behavior, zero real-money gambling, zero user-generated content, zero ads | `<INFO>` Fully aligned with Developer Program Policies | `PASS` |
| **App Metadata & Store Title** | `Calq` (`strings.xml:2`) complies with <= 30 char limit and anti-spam rules | `<INFO>` Compliant | `PASS` |
| **IARC Content Rating Questionnaire** | Not completed (Play Console task). Note: *Morning Rush* depicts cartoon obstacles (no violence/blood/gambling/UGC/comms), so IARC should qualify for the lowest age rating (e.g., Everyone / PEGI 3), but the presence of the mini-game must be considered truthfully when answering interactive/game items | `<HIGH>` Mandatory in Play Console before release | `UNVERIFIED` |
| **Target Audience & Families Policy** | Utility/educational calculator + formula library + mini-game. Setting target age **13+** or **18+** avoids full Families Policy/COPPA certification burdens, **provided store listing copy/screenshots do not market the app specifically to children** (avoid "for kids" phrasing or playful cartoon prominence in primary store graphics if targeting 13+/18+) | `<HIGH>` Mandatory Play Console declaration | `UNVERIFIED` |
| **Store Listing Preview Assets** | **None exist in repository** (`public/assets/aistudio/` holds development HTML/mockups only). Play Console strictly requires: **512×512 PNG** app icon (32-bit, max 1024 KB, no pre-baked rounded corners/drop shadows), **1024×500** Feature Graphic (JPG or 24-bit PNG, no alpha), and **at least 2 phone screenshots** (recommended 4–8, plus 7"/10" tablet screenshots if showcasing tablet layouts), plus short description (<= 80 chars), full description (<= 4000 chars), and developer support email/website | `<CRITICAL>` Cannot submit Play Store listing without these assets | `FAIL` |

---

## 11. Stability, Performance & Quality Assurance Evidence

### 11.1 Automated Test Results (`./gradlew :app:testDebugUnitTest`)
- **Total Executed:** `149` unit & Robolectric tests across `18` test files.
- **Passed:** `148` (including `MathEngineTest`, `MatrixEngineTest`, `GraphEvaluatorTest`, `UnitConverterEngineTest`, `FormulaLibraryTest`, `FoundationAndPersistenceTest`, `CalculatorViewModelTest`, `CalqBrandingRobolectricTest`, `MorningRushEngineTest`, `MorningRushRobolectricTest`, `MorningRushVisualTest`, `MorningRushVisualRobolectricTest`, `MicroInteractionUnitTest`, `MicroInteractionRobolectricTest`, `UxRefinementUnitTest`, `UxRefinementRobolectricTest`, and 8 of 9 tests in `Phase1MicroInteractionRobolectricTest`).
- **Failed (`1`):** `Phase1MicroInteractionRobolectricTest.keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic`
  - **Root Cause (`TEST-com.example.Phase1MicroInteractionRobolectricTest.xml:5-118`):** `kotlinx.coroutines.test.UncaughtExceptionsBeforeTest` caused by `java.lang.IllegalStateException: attempt to re-open an already-closed object: SQLiteDatabase: :memory:` inside `CalculatorViewModel$onEquals$1$2$1.invokeSuspend(CalculatorViewModel.kt:476)` -> `CalculationRepository.saveCalculation(CalculationRepository.kt:20)`. Specifically, `keypadCellsAndScientificKeys_preserveOuterBoundsOnPressAndFireSingleHaptic` (or the preceding test) closes its Room in-memory DB in `finally { db.close() }` before `CalculatorViewModel`'s unawaited `viewModelScope.launch` coroutine finishes persisting the history row, leaking an uncaught exception into the next test's `TestScope`.
- **Android Lint & Vital Lint:** `:app:lintDebug` reported `0 errors, 53 warnings` (`3` `InlinedApi` already runtime-guarded in `TactileFeedbackManager.kt:213-231`, `1` `RedundantLabel`, `2` `ObsoleteSdkInt`, `7` `UnusedResources`, `2` `MonochromeLauncherIcon`, `3` `UseKtx`, `35` dependency/AGP version notices). `:app:lintVitalRelease` passed inside `:app:bundleRelease`.
- **Untested Surfaces (`UNVERIFIED` / `NOT RUN`):** Physical-device / emulator APK installation & instrumentation tests (no ADB/emulator available in this container), and R8-minified release build verification (since `isMinifyEnabled = false` and signing is blocked).

---

## 12. Complete Prioritized Findings Register

| ID | Severity | Status | Area | Finding & Verified Evidence | Recommended Remediation |
|---|---|---|---|---|---|
| **F-01** | `<CRITICAL>` | `FAIL` | Release Signing & AAB | `:app:bundleRelease` failed at `:app:signReleaseBundle` because `/app/applet/my-upload-key.jks` (and `KEYSTORE_PATH`/`STORE_PASSWORD`/`KEY_PASSWORD`) are absent (`app/build.gradle.kts:24-30`). | Generate an upload keystore securely (outside Git), inject `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` at CI/build time, enroll in Play App Signing, and verify a signed `.aab`. |
| **F-02** | `<CRITICAL>` | `FAIL` | Privacy & Store Listing | No Privacy Policy URL, in-app privacy notice/link, or developer support contact email/website exists anywhere in the project. | Host a public HTTPS Privacy Policy covering offline operation, Room/DataStore storage, Android Auto Backup, and user-initiated graph sharing; link it in Play Console (`App content`) and optionally in `AboutScreen.kt`. |
| **F-03** | `<CRITICAL>` | `FAIL` | Store Listing Assets | No Play Store `512×512` PNG icon, `1024×500` Feature Graphic, or device screenshots exist in the repository (`public/assets/aistudio/` contains dev mockups only). | Export a clean `512×512` 32-bit PNG store icon, design a `1024×500` 24-bit PNG/JPG Feature Graphic, and capture real phone & tablet screenshots prior to Play submission. |
| **F-04** | `<HIGH>` | `FAIL` | Automated Tests | `Phase1MicroInteractionRobolectricTest.keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic` fails (`148/149` pass) due to `UncaughtExceptionsBeforeTest` from an unawaited Room write on a closed in-memory DB (`CalculatorViewModel.kt:474-478`). | Move `viewModelScope.launch { repo.saveCalculation(...) }` outside `_uiState.update { ... }` in `CalculatorViewModel.onEquals()` and drain/cancel `viewModelScope` before `db.close()` in Robolectric tests so all 149/149 pass deterministically. |
| **F-05** | `<HIGH>` | `FAIL` | Release Optimization | `isMinifyEnabled = false` (`app/build.gradle.kts:42`), `isShrinkResources` unset, and `proguard-rules.pro` is an uncustomized template. | Enable `isMinifyEnabled = true` and `isShrinkResources = true` for `release`, test all Room/DataStore/Compose/Navigation flows on a physical release build, and add any required keep rules. |
| **F-06** | `<HIGH>` | `PARTIAL` | App Identity | `applicationId = "com.aistudio.calq.vtzx"` (`app/build.gradle.kts:12`) still carries the AI Studio template suffix `.vtzx`. Permanent once uploaded to Play Console. | Confirm ownership of the namespace and set final production `applicationId` (e.g., `com.<yourorg>.calq`) before the very first Play Console upload. |
| **F-07** | `<HIGH>` | `PARTIAL` | Data Backup & Privacy | `android:allowBackup="true"` uses unmodified template TODO files (`res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml:8-11`), silently backing up `calq_history.db` and `calq_preferences` to Google Drive. | Intentionally configure `<include>`/`<exclude>` rules (or set `allowBackup="false"` if local-only history shouldn't leave the device) and match the behavior in the Privacy Policy. |
| **F-08** | `<HIGH>` | `UNVERIFIED` | Play Console Compliance | Play Console Data Safety form, IARC Content Rating, Target Audience declaration, and Account/D-U-N-S verification are external console steps not yet completed. | Complete Data Safety ("No data collected / shared"), IARC rating, Target Audience (`13+`/`18+` unless targeting children), and Play Console identity verification. |
| **F-09** | `<MEDIUM>` | `PARTIAL` | Concurrency Correctness | `CalculatorViewModel.onEquals()` (`CalculatorViewModel.kt:474-478`) triggers `viewModelScope.launch` inside `_uiState.update { ... }`, which is non-idempotent under CAS retries. | Refactor `onEquals()` to compute the next state purely inside `_uiState.update` or a single-threaded mutex/event and trigger `saveCalculation` once afterward. |
| **F-10** | `<LOW>` | `PARTIAL` | Adaptive Icon / Lint | `ic_launcher.xml` & `ic_launcher_round.xml` lack `<monochrome>` layers (`MonochromeLauncherIcon` lint warning); `isCrunchPngs = false`. | Add a clean monochrome adaptive foreground layer for Android 13+ themed icons and enable PNG crunching in release if appropriate. |
| **F-11** | `<LOW>` | `PARTIAL` | Resource Hygiene & Licenses | Unused `colors.xml` template colors (`7` `UnusedResources` warnings), unused `chakra_petch.ttf` & `inter.ttf` (90 KB) in `res/font/` omitted from `AboutScreen` notices, `ObsoleteSdkInt` (`Color.kt:137`, `mipmap-anydpi-v26`), `RedundantLabel` (`AndroidManifest.xml:18`), `UseKtx` (`3` warnings), and `34` catalog version warnings. | Prune unused template colors, unused fonts (`chakra_petch.ttf`, `inter.ttf`), dormant plugin/dependency boilerplate if permanently offline, and clean up `ObsoleteSdkInt` / `RedundantLabel`. |
| **F-12** | `<LOW>` | `PARTIAL` | Landscape Ergonomics & Init I/O | `LandscapeCalculatorLayout` (`CalculatorScreen.kt:1304`) lacks an explicit drawer menu icon button; `TactileFeedbackManager` generates 4 tiny WAV files synchronously during initial composition (`TactileFeedbackManager.kt:61,83-92`). | Consider adding a compact menu button in landscape header and moving WAV synthesis to `Dispatchers.IO`. |
| **F-13** | `<LOW>` | `INFO` | Repository Hygiene | Root contains `public/assets/aistudio/` (20 reference artifacts), `.env.example`, `debug.keystore.base64`, and `metadata.json` (`MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API`). | Exclude or remove development scratch artifacts from release branches/public source repos (note: keep `metadata.json` intact if remaining in AI Studio). |

---

## 13. Play Console Submission & Account Readiness Checklist

1. **Developer Account Verification:**
   - Complete Google Play Console identity verification (Personal ID/address, or **D-U-N-S number** + legal business documentation if publishing under an Organization account; allow up to 30 days for D-U-N-S registration).
   - Provide a public developer contact **email address** (and support website / privacy URL) on the store listing.
2. **Closed Testing Gate (Personal Accounts Created on or after Nov 13, 2023):**
   - If publishing from a new personal developer account, run a **Closed Test** with **at least 12 testers opted in continuously for 14 consecutive days** before applying for Production access. Ensure testers actively opt in via the Play link and keep the app installed throughout the 14-day window.
3. **App Content Declarations (Play Console):**
   - **Privacy Policy:** Enter live public HTTPS URL.
   - **Data Safety:** Declare `No data collected` and `No data shared` (only valid while keeping zero network permissions/SDKs).
   - **Ads:** Declare **No, my app does not contain ads**.
   - **App Access:** Declare all functionality accessible without special login/credentials.
   - **Content Rating (IARC):** Complete questionnaire accurately (accounting for *Morning Rush* mini-game).
   - **Target Audience & Content:** Select `13–15, 16–17, 18+` (or `18+`) unless intentionally complying with Google Play Families Policy / COPPA. Ensure store copy/screenshots do not unintentionally appeal primarily to children if targeting `13+`.
   - **Government Apps / Financial / Health / News:** Declare **No** (mathematical/educational utility).
4. **Store Listing Graphic & Text Assets:**
   - High-res icon: `512×512` 32-bit PNG (`<= 1024 KB`, no rounded corners/drop shadows).
   - Feature graphic: `1024×500` JPEG or 24-bit PNG (no alpha).
   - Screenshots: `2–8` phone screenshots (`16:9` or `9:16`), plus `7-inch` and `10-inch` tablet screenshots if targeting tablets.
   - Store copy: App name (`Calq`), short description (`<= 80` chars), full description (`<= 4000` chars), category (`Tools` or `Education`).
5. **Release Track Upload:**
   - Upload signed release `.aab` built with `isMinifyEnabled = true`, `isShrinkResources = true`, verified upload keystore, finalized `applicationId`, and `149/149` passing tests.

---

## 14. Final Decision & Answer Matrix

1. **Is `targetSdk` compliant with current Google Play requirements?**  
   **Yes (`PASS`).** `targetSdk = 36` (Android 16) in `app/build.gradle.kts:14` satisfies Google Play's August 31, 2026 mandatory `targetSdk >= 36` requirement for new apps and updates.
2. **Can a release `.aab` be built and signed today?**  
   **No (`FAIL`).** `./gradlew :app:bundleRelease` ran `:app:packageReleaseBundle` successfully, then failed at `:app:signReleaseBundle` because `/app/applet/my-upload-key.jks` (and `KEYSTORE_PATH`/`STORE_PASSWORD`/`KEY_PASSWORD`) are missing.
3. **Are release shrinking/minification (`isMinifyEnabled`) and ProGuard/R8 configured?**  
   **No (`FAIL`).** `isMinifyEnabled = false` (`app/build.gradle.kts:42`), `isShrinkResources` is omitted, and `app/proguard-rules.pro` contains only default comments.
4. **Are any dangerous, sensitive, or unnecessary permissions present?**  
   **No (`PASS`).** The merged release manifest declares only `android.permission.VIBRATE` (install-time normal permission) and standard `androidx.core` `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (`signature` level).
5. **Is Play App Signing / upload keystore ready?**  
   **No (`FAIL`).** The Gradle `release` signing config hooks exist, but no upload keystore or signing credentials exist in the project/environment, and Play Console enrollment is `UNVERIFIED`.
6. **Is 16 KB ELF page-size alignment satisfied for native libraries?**  
   **Yes (`PASS`).** Binary ELF inspection of both merged native libraries (`libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` across `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`) confirmed `PT_LOAD p_align = 0x4000` (16 KB) on every segment.
7. **Does the app collect, transmit, or share user data externally?**  
   **No runtime collection/transmission (`PASS` for code; `PARTIAL` for OS Auto Backup).** CALQ has zero `INTERNET` permission and zero networking/analytics/ads/Firebase SDKs; all Room/DataStore/cache files stay on-device. Only explicit user-triggered `ACTION_SEND` graph PNG sharing via `FileProvider` and OS-managed Android Auto Backup (`allowBackup="true"` with TODO template XMLs) can move data off-device.
8. **Are Privacy Policy and Data Safety requirements satisfied?**  
   **No (`FAIL`).** No Privacy Policy URL, privacy text, or Play Console Data Safety submission exists in the project.
9. **Do all automated tests and static checks pass?**  
   **No (`FAIL`).** `:app:compileReleaseKotlin` passed and `:app:lintDebug` passed with `0 errors` (`53 warnings`), **but `./gradlew :app:testDebugUnitTest` failed `1` of `149` tests** (`Phase1MicroInteractionRobolectricTest.keypadCells_reducedMotionDisablesCompressionWithoutBreakingArithmetic` due to `UncaughtExceptionsBeforeTest` from an async Room write after `db.close()`). Physical-device runtime verification was `NOT RUN` (no ADB/emulator available).
10. **Is CALQ ready for Google Play Store publication right now?**  
    **NO — Specific blockers must be resolved.**  
    *(Mandatory blockers: provide/configure upload keystore & Play App Signing for signed `.aab` generation; finalize `applicationId`; enable & test R8 minification/resource shrinking; fix the failing `Phase1MicroInteractionRobolectricTest` + `CalculatorViewModel.onEquals()` side-effect; configure Auto Backup rules intentionally; author & host a Privacy Policy URL; prepare 512×512 icon, 1024×500 Feature Graphic, and screenshots; and complete Play Console Data Safety, IARC, Target Audience, developer verification, and 12-tester/14-day closed testing if applicable.)*

> **Audit Scope Limitation:** This assessment is based strictly on static/dynamic inspection of the repository, build outputs, Robolectric/unit test execution, and official Google Play documentation verified on **2026-12-16**. Google Play review outcomes, account-level verification standing, and runtime behavior on physical Android hardware cannot be guaranteed from repository inspection alone.

---

## 15. Official Sources

*All official documentation URLs below were verified on **2026-12-16**.*

- **Target API Level Requirements (Android 16 / API 36):** <https://developer.android.com/google/play/requirements/target-sdk>
- **16 KB Memory Page Sizes:** <https://developer.android.com/guide/practices/page-sizes>
- **Android App Signing & Google Play App Signing:** <https://developer.android.com/studio/publish/app-signing>
- **Android 15 Behavior Changes (Edge-to-Edge Enforcement):** <https://developer.android.com/about/versions/15/behavior-changes-15>
- **Android 16 Behavior Changes (Edge-to-Edge Opt-Out Removal):** <https://developer.android.com/about/versions/16/behavior-changes-16>
- **Auto Backup for Apps:** <https://developer.android.com/identity/data/autobackup>
- **Google Play Developer Policy Center:** <https://play.google/developer-content-policy/>
- **Google Play Data Safety Form Requirements:** <https://support.google.com/googleplay/android-developer/answer/10787469>
- **App Testing Requirements for New Personal Developer Accounts (12 Testers / 14 Days):** <https://support.google.com/googleplay/android-developer/answer/14151465>
- **Store Listing Preview Assets (Icon, Feature Graphic, Screenshots):** <https://support.google.com/googleplay/android-developer/answer/9866151>
- **Content Rating Requirements for Apps and Games (IARC):** <https://support.google.com/googleplay/android-developer/answer/9859655>
- **Target Audience & App Content Settings (Families Policy):** <https://support.google.com/googleplay/android-developer/answer/9859595>
- **Verify Your Developer Identity Information:** <https://support.google.com/googleplay/android-developer/answer/10841920>
- **Verifying Your Play Console Developer Account:** <https://support.google.com/googleplay/android-developer/answer/14177239>
