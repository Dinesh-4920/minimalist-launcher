# Minimalist Focus Launcher — Phase 1 APK build

This is an early Android launcher prototype. It is not yet the complete app specification.

## Get an installable APK without Android Studio

This repository includes a GitHub Actions workflow that builds a debug APK in GitHub's hosted Android environment.

1. Sign in to GitHub and create a **new private repository**.
2. On the repository page, choose **Add file → Upload files**.
3. Extract this project ZIP on your computer, then upload the *contents* of the `MinimalistFocusLauncher` folder (including the hidden `.github` folder).
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab. Select **Build Android APK** and wait for the run to finish.
6. Open the completed run and download the artifact named **MinimalistFocusLauncher-debug-apk**.
7. Extract the artifact ZIP. Transfer `app-debug.apk` to your Moto G73 and install it. Android may ask you to allow installation from the app you used to open the APK.

The workflow creates a debug-signed APK for testing. It is not a Play Store release build.

## Current implementation

- Android HOME and LAUNCHER entry points.
- Installed launchable app discovery using PackageManager.
- App launch and basic case-insensitive text search.
- Usage Access status check and a read-only daily usage overview using UsageStatsManager.
- No AccessibilityService, overlay, app interception, forced app closure, or blocking.

## Not implemented yet

- Room-backed session persistence and event-driven foreground tracking.
- Independent per-app daily allowances and remaining-time calculations.
- Fuzzy search, favourites, hidden apps, recents, and full preferences.
- Device validation against Digital Wellbeing.

## Device setup

After installing, open the app and choose it as the Home app in Android Settings → Apps → Default apps → Home app. Grant Usage Access from the Usage screen when prompted.

## Build configuration

- Kotlin, Jetpack Compose, Material 3
- Android Gradle Plugin 8.9.2
- Kotlin 2.1.10
- Compile SDK 35; minimum SDK 26
- JDK 17; Gradle 8.11.1

The GitHub Actions workflow installs the Android platform/build tools and runs `:app:assembleDebug`.
