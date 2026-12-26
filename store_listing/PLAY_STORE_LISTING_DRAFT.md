# Calq — Google Play Store Release Kit

## 1. Store Listing Copy (Validated Against Play Metadata Limits)

- **App Title (`<= 30` chars):** `Calq` (4 chars)
  *(Optional descriptive variant if desired, `<= 30` chars: `Calq — Scientific Calculator` = 28 chars. Note: keep `strings.xml` and Play Console title aligned.)*
- **Short Description (`<= 80` chars):**
  `Offline scientific, graphing, matrix calculator & formula library with unit tools.` (80 chars)
- **Full Description (`<= 4,000` chars):**
  Calq is a focused, offline-first scientific and educational calculator built for students, engineers, and everyday problem solving.

  Key Capabilities:
  - Standard and Scientific Calculator: Work through arithmetic, percentages, powers, roots, factorials, logarithms, and degree/radian trigonometry with cursor-aware editing and a live preview before committing.
  - 2D Cartesian Graphing: Plot multiple mathematical functions together, trace points, pan and zoom smoothly, handle discontinuities cleanly, and export sharp 3:4 graph cards as PNG images.
  - Matrix Algebra Workspace: Compute matrix addition, subtraction, multiplication, scalar scaling, transposes, determinants, and inverses for 2x2 through 4x4 matrices.
  - Formula Library & Worked Examples: Browse curated math, geometry, trigonometry, calculus, statistics, and finance formulas with interactive variable solvers, worked examples, bookmarks, search filtering, and shareable formula cards.
  - Unit Converter: Convert length, mass, time, speed, volume, temperature, and area with instant precision formatting.
  - History & Saved Calculations: Review past evaluations, pin important expressions with custom titles, search saved items, copy results in a tap, and restore accidental deletions with undo.
  - Thoughtful Customization: Choose light, dark, or system themes, switch accent palettes, format numbers cleanly, and toggle optional haptic or key-click audio feedback (sound off by default).

  Built for Privacy & Focus:
  Calq operates completely offline with zero network permissions, zero advertisements, zero tracking SDKs, and no user account required. Calculation history, saved items, bookmarks, and settings stay stored locally on your device.

## 2. Store Graphic Assets Checklist (`store_listing/assets/`)

- `store_icon_512.png`: 512 x 512 px, 32-bit PNG (alpha supported), <= 1,024 KB.
- `feature_graphic_1024x500.png`: 1024 x 500 px, 24-bit PNG (no alpha channel), <= 15 MB.
- Phone Screenshots (`2 to 8` required, `4+` recommended): Capture at 1080 x 1920 px or device native resolution (JPEG or 24-bit PNG, no transparency, long edge <= 2x short edge) from live device/emulator before Closed Testing submission.

## 3. Play Console Declarations (App Content & Data Safety)

- **Privacy Policy URL:** Upload `store_listing/privacy-policy.html` (or `PRIVACY_POLICY.md`) to your HTTPS website / GitHub Pages and paste the live URL into Play Console > App content > Privacy policy.
- **Data Safety Form:**
  - Collects or shares any required user data types? **No** ("No data collected", "No data shared with third parties").
  - Account creation supported? **No** (Account deletion requirement is N/A).
- **Target Audience & Families Policy:**
  - Target age groups: **13-15, 16-17, 18 and over** (General audience 13+).
  - Not designed primarily for children under 13; ad-free and offline.
- **Content Rating (IARC):**
  - Category: Utility / Productivity / Educational Calculator (includes an offline mini-game in the About section with zero violence, monetization, or social interaction).

## 4. Release Upload Keystore & Closed Testing Runbook

### A. Generate Private Upload Keystore (Outside Git)
```sh
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA -keysize 2048 \
  -validity 10000
```
Set environment variables (or configure AI Studio / CI Secrets):
- `KEYSTORE_PATH=/secure/path/to/my-upload-key.jks`
- `STORE_PASSWORD=<your_keystore_password>`
- `KEY_PASSWORD=<your_key_password>`

Build the Play-ready signed bundle:
```sh
./gradlew :app:bundleRelease
```
Upload `app/build/outputs/bundle/release/app-release.aab` and `app/build/outputs/mapping/release/mapping.txt` to Play Console.

### B. Personal Account Closed Testing Gate (12 Testers x 14 Days)
1. Enable **Play App Signing** when creating `dev.aman.calq` in Play Console.
2. Create a **Closed testing** track (Internal testing does not count toward Production access).
3. Enroll 14-15 testers via Google Group or email list so at least **12 testers** actively click the opt-in URL and keep Calq installed for **14 consecutive days**.
4. After 14 continuous days, apply for Production access from the Play Console Dashboard.
