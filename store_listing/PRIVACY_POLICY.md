# Privacy Policy for Calq

Effective Date: December 26, 2026

Calq ("we", "our", or "the app") is an offline-first scientific, graphing, matrix, unit-conversion, and reference-formula calculator for Android (`dev.aman.calq`).

## 1. Information We Do Not Collect
Calq operates completely offline and does not require an account, login, or internet connection. We do not collect, transmit, sell, or share personal information, usage telemetry, analytics, crash logs, advertising identifiers, or device location data. Calq requests zero network permissions (`INTERNET` is not declared).

## 2. Data Stored Locally on Your Device
All app data stays strictly on your Android device inside private app storage:
- Calculation history, saved calculations, and formula bookmarks (stored in an on-device Room SQLite database).
- App preferences such as theme mode, accent color, angle unit, display format, haptic/sound toggles, and About mini-game high scores (stored in Android Preferences DataStore).
- Temporary PNG files generated only when you tap Share on a graph or formula card (stored in the app cache directory and automatically pruned).

## 3. Sharing and Gallery Exports
When you explicitly choose to share a calculation, graph, or formula card, or save a formula image to your gallery, Calq hands the requested content or PNG directly to Android's system share sheet (`FileProvider`), Scoped Storage (`MediaStore`), or Storage Access Framework picker. Calq never accesses existing photos or external files outside the specific destination you choose.

## 4. Android Auto Backup
If Android Backup is enabled in your device system settings, Android may encrypt and back up your local calculation history, saved entries, bookmarks, and preferences via your Google account backup service so you can restore them when switching devices.

## 5. Third-Party SDKs and Advertising
Calq includes zero advertising SDKs, zero analytics libraries, and zero third-party cloud tracking tools.

## 6. Children's Privacy
Calq is intended for a general audience aged 13 and older and does not knowingly collect personal information from anyone, including children under 13.

## 7. Deleting Your Data
Because no user accounts or servers exist, you can delete all local history, saved calculations, or app data at any time inside the app or via Android Settings > Apps > Calq > Clear storage.

## 8. Contact
For privacy questions regarding Calq, please contact:
Developer Email: amanmodi9632@gmail.com
