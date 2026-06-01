# Phase 01: Project Setup & Android Infrastructure
Status: ✅ Completed
Dependencies: None

## 1. Objective
Scaffold a native Android mobile application at `/home/skul9x/Desktop/Test_code/Drugs-Maker-Android` using Kotlin Gradle DSL, Material 3, and Jetpack Compose. Install and configure essential parsing, excel generation, state management, and testing dependencies. Ensure clean project builds and compile properly on Linux using terminal commands.

## 2. Requirements & Dependencies
- **Android Target:** SDK 34 (Android 14) / Minimum SDK 26 (Android 8.0 Oreo) for full Java 8/11 stream API and standard security features.
- **Gradle Version:** Gradle 8.4+ with Kotlin DSL (`.gradle.kts`).
- **Compose Compiler:** Jetpack Compose 1.5+ / Kotlin 1.9+.
- **Required Dependencies:**
  - `org.jsoup:jsoup:1.17.2` (DOM HTML Parser)
  - `org.apache.poi:poi-ooxml:5.2.5` (Modern Excel parser/generator for xlsx)
  - `androidx.room:room-runtime:2.6.1` and `androidx.room:room-compiler:2.6.1` (Local SQLite persistence)
  - `androidx.room:room-ktx:2.6.1` (Coroutines support for Room)
  - `androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0` (ViewModel support in Jetpack Compose)
  - `com.squareup.okhttp3:okhttp:4.12.0` (Robust HTTP Client with custom headers)
- **Required Testing Dependencies:**
  - `junit:junit:4.13.2` (Unit testing framework)
  - `androidx.test.ext:junit:1.1.5` (Android unit test framework)
  - `androidx.compose.ui:ui-test-junit4:1.6.1` (Compose UI testing framework)

## 3. Implementation Steps
1. [x] **Initialize Android Project Structure:**
   - Scaffold the Gradle standard directory tree in `/home/skul9x/Desktop/Test_code/Drugs-Maker-Android`:
     - `app/src/main/java/com/makebill/android/` (App source)
     - `app/src/main/res/` (Resources)
     - `app/src/test/java/com/makebill/android/` (Unit tests)
     - `app/src/androidTest/java/com/makebill/android/` (Instrumented UI tests)
2. [x] **Configure Build Scripts:**
   - Create root `settings.gradle.kts` using Kotlin DSL.
   - Create root `build.gradle.kts` defining global plugins (Android, Kotlin, Ksp/Kapt).
   - Create `app/build.gradle.kts` declaring SDK levels, Compose configurations, Proguard rules, and dependencies.
3. [x] **Set Gradle Wrapper and Properties:**
   - Add standard `gradle.properties` specifying JVM size and AndroidX enablement.
   - Write standard Gradle wrapper script files (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties`).
4. [x] **Declare App Manifest:**
   - Create `app/src/main/AndroidManifest.xml` specifying application name, custom application class, main activity with Compose theme, and internet/storage permissions:
     - `<uses-permission android:name="android.permission.INTERNET" />`
5. [x] **Establish Git Configuration:**
   - Set up `.gitignore` to skip Android Studio cache, `.gradle`, build outputs, and generated APKs.

## 4. Files to Create/Modify
- `settings.gradle.kts` - Global Gradle settings defining repositories and app module inclusion.
- `build.gradle.kts` - Root project build file.
- `gradle.properties` - Project-wide settings like `android.useAndroidX=true`.
- `app/build.gradle.kts` - Module build configuration (plugins, dependency blocks, compose rules).
- `app/src/main/AndroidManifest.xml` - App declarations and permissions.
- `.gitignore` - Standard git patterns to ignore.
- `test-phase-01.py` - Automated Python verification script.

## 5. Test & Verification Criteria
We will build a local verification script `test-phase-01.py` that validates environment setup before moving to Phase 02:
- [x] Verify JDK 17+ is installed and configured in `$JAVA_HOME`.
- [x] Check if the standard Android folder hierarchy exists.
- [x] Verify that all crucial Gradle DSL files (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`) are created and non-empty.
- [x] Validate `AndroidManifest.xml` exists and requests the `INTERNET` permission.
- [x] Check if `./gradlew tasks` runs successfully, confirming correct Gradle syntax and dependency resolution.

👉 **Verification Command:** `python3 test-phase-01.py`

---
Next Phase: [Phase 02: Core Parser & Excel Engine](./phase-02-core-logic.md)
