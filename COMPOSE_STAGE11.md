# Stage 11 — Navigation Compose

Based on YourBar_Compose_OriginalDesign_stage10.zip. No redesign.

- MainActivity uses setContent, OriginalTheme, Scaffold, rememberNavController and NavHost.
- 15 logical destinations are declared in AppRoute; administrator-only price/details destinations are registered only in administrator mode.
- The original tab-selection/visibility policy and the cart's special back-stack behavior are retained. The bottom bar still slides for 250 ms on destination changes, and hides immediately for the IME. Screen transitions use a 250 ms Compose fade; safe system-bar insets are handled by Scaffold.
- Cart editing/details carry the same CartItem JSON snapshot as before, encoded as a navigation argument. Photo updates are also saved in the destination's SavedStateHandle.
- ViewModels are provided by the unchanged Koin definitions and scoped to NavBackStackEntry. BudgetCalculatorController and UserStationDetailsController retain the previous handlers; lifecycle ownership moves from Fragment to the navigation destination/composition. The drip-tray draft is saved through SavedStateHandle.
- Removed all 15 application Fragment host files, direct fragment/navigation-ui dependencies, ViewBinding and all active layout/menu/navigation XML files. XML resources for strings, themes, colors, drawables, backup and FileProvider remain. Reference layouts are kept in design-reference (not compiled into the interface).
- The existing AppCompatActivity theme infrastructure and invisible WebView for print/PDF generation remain. These are not legacy interactive screen layouts. SplashActivity and LoginActivity retain the existing launch flow and now use setContent directly.
- Navigation Compose uses 2.9.8 (same version as the previous navigation library); activity-compose uses 1.12.1 (existing Activity version). compileSdk 36, targetSdk 36, minSdk 29 and other version pins remain unchanged.

## Verification in this environment

- 142 Kotlin files parsed: zero syntax errors. This is not Android compilation.
- 11/11 pure Kotlin/JVM route and tab-policy checks (4 new route checks, 7 existing policy checks; resource IDs and JUnit assertions supplied by a standalone test harness).
- 8/8 existing standalone calculation tests rerun against the unchanged calculation core; all 8 SHA-256 reference hashes verified.
- 75 Domain, Data, DI and ViewModel files match Stage 10 byte-for-byte; all previous Budget dialog UI files match Stage 10.
- 38 active resource XML files parse; Gradle TOML catalog parses. No application Fragment subclasses/imports, AndroidView calls or ViewBinding usage remain.
- No Android SDK/Gradle/emulator in this environment; dependency resolution, actual Kotlin/Android compilation and visual/device behavior have NOT been tested. Original archive did not include Gradle wrapper executables. AppCompat may retain transitive Fragment dependencies, but no application Fragment host remains.

## Device acceptance checklist

1. Open a freshly extracted folder in Android Studio (do not overlay the previous project; obsolete files must be removed). Run Gradle Sync and :app:assembleDebug.
2. Start the app; check welcome images, light/dark theme, category swipe and all calculator destinations.
3. Test three user tabs and five admin tabs, tab switching and system Back. Check the original bar visibility, system navigation insets and keyboard behavior.
4. Create a Budget station, open each numeric dialog with the keyboard, check action buttons and save to cart. Edit the same item, verify ID/name/photos retained, then save again.
5. Rotate while editing a drip tray and confirm restored draft; test the existing ViewModel retention behavior. Full unsaved configuration restoration after process death is not guaranteed by the existing ViewModel.
6. Test user details: add/remove/preview photos, print and share PDF. Check admin parts, material prices and work prices.
7. Compare original and new screenshots at the same device resolution and font scale; pay special attention to system insets and transitions.
