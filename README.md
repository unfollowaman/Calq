<h1>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="store_listing/assets/store_icon_512.png">
    <source media="(prefers-color-scheme: light)" srcset="app/src/main/res/drawable-nodpi/calq_splash_foreground_light.png">
    <img alt="Calq Logo" src="store_listing/assets/store_icon_512.png" width="56" height="56" align="center">
  </picture>
  &nbsp;<strong>Calq</strong>
</h1>

<p>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
  <img alt="Android" src="https://img.shields.io/badge/Android-API%2026%E2%80%9336-3DDC84?style=flat-square&logo=android&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09.00-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" />
  <img alt="Material 3" src="https://img.shields.io/badge/Material%203-Design%20System-6750A4?style=flat-square&logo=materialdesign&logoColor=white" />
  <img alt="Navigation Compose" src="https://img.shields.io/badge/Navigation%20Compose-2.8.9-1A73E8?style=flat-square" />
  <img alt="Room" src="https://img.shields.io/badge/Room-2.7.0-00897B?style=flat-square" />
  <img alt="DataStore" src="https://img.shields.io/badge/DataStore%20Preferences-1.1.7-00ACC1?style=flat-square" />
  <img alt="Coroutines" src="https://img.shields.io/badge/Coroutines-1.10.2-FF6F00?style=flat-square" />
  <img alt="Core SplashScreen" src="https://img.shields.io/badge/Core%20SplashScreen-1.2.0-F43F50?style=flat-square" />
  <img alt="KSP" src="https://img.shields.io/badge/KSP-2.3.5-8E24AA?style=flat-square" />
  <img alt="AGP" src="https://img.shields.io/badge/AGP-9.1.1-2E7D32?style=flat-square" />
  <img alt="Robolectric" src="https://img.shields.io/badge/Robolectric-4.16.1-546E7A?style=flat-square" />
  <img alt="JUnit" src="https://img.shields.io/badge/JUnit-4.13.2-25A162?style=flat-square" />
  <img alt="Offline First" src="https://img.shields.io/badge/Offline--First-Zero%20Ads%20%26%20Tracking-C91F30?style=flat-square" />
</p>

**Calq** is a minimalist, offline-first scientific and educational calculator for Android built with Kotlin and Jetpack Compose. It pairs a custom mathematical evaluation engine with tactile feedback, adaptive theming, and focused tools for everyday arithmetic, graphing, matrices, unit conversions, and formula reference.

---

## Features

- **Standard & Scientific Calculator** — Cursor-aware expression editing with live preview, `DEG`/`RAD` trigonometry, inverse functions (`2nd`), logarithms, powers, roots, percentages, sign toggle, factorials, and quick access to recent history, copy, save, and share.
- **2D Cartesian Graphing** — Multi-curve `y = f(x)` plotter with pan, zoom, point tracing, discontinuity handling, and 3:4 PNG graph card export via `FileProvider`.
- **Matrix Workspace** — Interactive `2×2` to `4×4` matrix operations including addition, subtraction, multiplication, scalar scaling, transpose, determinant, and inverse.
- **Formula Library** — **139 formulas** across **13 categories** (Arithmetic, Algebra, Logarithms, Sequences & Series, Geometry, Mensuration, Trigonometry, Coordinate Geometry, Calculus, Statistics, Probability, Commercial Math, and Physics) with **145 worked examples**, interactive variable solvers, search & category filters, bookmarks, and shareable formula cards.
- **Unit Converter** — Dedicated numeric keypad and instant conversion across **7 categories** (Length, Area, Volume, Mass, Temperature, Time, and Speed).
- **History & Saved Calculations** — Date-grouped history, custom-titled bookmarks, search filtering, one-tap recall, and undoable deletions backed by Room.
- **Navigation & Customization** — Top-bar mode switcher plus a grouped navigation drawer, adaptive day/night launch splash and brand logo, 3 theme modes (`Light`, `Dark`, `System`), 5 accent color presets, number display formats, optional haptics and key-click sound, and reduced-motion support.
- **Study Break Mini-Game** — An optional offline *Morning Rush* runner mini-game tucked inside a collapsible card on the About screen with persisted high score.

---

## Tech Stack & Libraries

Only active dependencies declared in `app/build.gradle.kts` and `gradle/libs.versions.toml` are listed below:

| Category | Library / Technology | Version | Purpose |
| :--- | :--- | :--- | :--- |
| Language | **Kotlin** | `2.2.10` | Application code, engines, and Compose UI |
| Build System | **Android Gradle Plugin (AGP)** | `9.1.1` | Android app build (Kotlin DSL) |
| Annotation Processing | **KSP** | `2.3.5` | Room compiler & schema export (`app/schemas`) |
| UI Framework | **Jetpack Compose** (BOM) | `2024.09.00` | Declarative UI, Canvas drawing, and animations |
| Design System | **Material 3** & Material Icons (`core`, `extended`) | via Compose BOM | Components, tokens, and iconography |
| Activity & Insets | **AndroidX Activity Compose** | `1.10.1` | `enableEdgeToEdge()` and Compose host |
| Navigation | **Navigation Compose** | `2.8.9` | Routing across top-level and detail screens |
| Lifecycle & State | **Lifecycle Runtime KTX / Compose & ViewModel Compose** | `2.8.7` | `ViewModel`, `collectAsStateWithLifecycle` |
| Concurrency | **Kotlinx Coroutines** (`core`, `android`) | `1.10.2` | Async evaluation, Flows, and UI feedback |
| Local Database | **Room** (`runtime`, `ktx`, `compiler`) | `2.7.0` | History, saved calculations, and bookmarks |
| Preferences | **DataStore Preferences** | `1.1.7` | Theme, accent, angle unit, audio/haptics, high score |
| Startup | **AndroidX Core SplashScreen** | `1.2.0` | Adaptive Light/Dark launch splash |
| Core Utilities | **AndroidX Core KTX** | `1.18.0` | Kotlin Android extensions |
| Typography | **Bundled Google Fonts** (400–700 static TTFs) | Local `res/font/` | `Mulish`, `Instrument Sans`, `Spline Sans Mono` |
| Testing | **JUnit**, **Robolectric**, **Coroutines Test**, **Compose UI Test** | `4.13.2` / `4.16.1` / `1.10.2` | Local JVM unit & Compose UI verification |

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt          # Edge-to-edge host, SplashScreen, lazy ViewModelFactory
├── audio/                   # Tactile sound & haptic feedback manager
├── data/
│   ├── catalog/             # FormulaCatalog, models, modular formula collections
│   ├── local/               # Room DB (v2), DAOs, entities, repositories, bookmark compat
│   └── preferences/         # DataStore repository, theme modes, accent presets
├── formula/                 # Solver registry, search engine, worked examples, share cards
├── game/                    # Morning Rush mini-game simulation logic
├── math/                    # MathEngine, GraphEvaluator, MatrixEngine, UnitConverterEngine
├── navigation/              # Routes and grouped drawer destinations
├── ui/
│   ├── CalqAppShell.kt      # Top-level NavigationDrawer & NavHost coordinator
│   ├── components/          # Shared keypad, logo, top bar, dialogs, switches, overscroll
│   ├── formula/             # Formula calculator panels, worked examples, share preview
│   ├── graph/               # High-res 3:4 PNG graph card exporter
│   ├── screens/             # Calculator, Graphing, Matrix, Converter, Formula, History, Saved, Settings, About
│   └── theme/               # Color tokens, multi-weight typography, ThemeWipeHost
└── viewmodel/               # StateFlow ViewModels and undo batch helpers

app/src/test/java/com/example/
├── calculator/              # Calculator ViewModel, clear vanish, keypad & hot-path tests
├── converter/               # Unit converter engine, category navigation & keypad tests
├── fakes/                   # Shared in-memory fake DAOs for unit & Robolectric suites
├── formula/                 # Formula solver, search, worked examples & share card tests
├── game/                    # Morning Rush simulation & visual tests
├── math/                    # Core math, matrix & graph evaluator unit tests
├── persistence/             # Room migrations, DataStore & transaction efficiency tests
├── startup/                 # Cold-start theme, SplashScreen & drawer lifecycle tests
└── ui/                      # Theme wipe, branding, UX, Play compliance & layout tests
```

---

## Privacy & Permissions

- **Offline by design:** Zero network permissions, zero ads, zero analytics SDKs, and no user account required.
- **Minimal permission:** Only `android.permission.VIBRATE` is declared in `AndroidManifest.xml` for optional haptic feedback.
- **Local storage:** History, saved entries, bookmarks, and preferences remain on-device via Room (`calq_history.db`) and DataStore unless explicitly shared or exported by the user.

---

## Requirements & Build

- **Min SDK:** `26` (Android 8.0)
- **Target / Compile SDK:** `36` (`36.1`)
- **Java Compatibility:** `Java 11`
- **Application ID:** `dev.aman.calq`

```sh
# Build debug APK
./gradlew :app:assembleDebug

# Run local unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build release AAB (requires KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD)
./gradlew :app:bundleRelease
```

---

## License & Assets

- App icon & splash artwork: `store_listing/assets/store_icon_512.png` (dark) and `app/src/main/res/drawable-nodpi/calq_splash_foreground_light.png` (light).
- Bundled typefaces (`Mulish`, `Instrument Sans`, `Spline Sans Mono`) are licensed under the **SIL Open Font License 1.1**.
- AndroidX, Jetpack Compose, Room, DataStore, Navigation, and Kotlin libraries are licensed under the **Apache License 2.0**.
