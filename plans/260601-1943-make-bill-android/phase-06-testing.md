# Phase 06: End-to-End Testing & Production Compilation
Status: 🟩 Completed
Dependencies: Phase 05

## 1. Objective
Establish a unified automation test script `verify_app.py` in the root folder, similar to the Go/Wails original. This script will automatically verify the Android SDK, run all Gradle unit/instrumented tests, build a standalone Debug/Release APK, and verify cell formatting (Inter fonts, HSL color, alignment) in generated output spreadsheets.

## 2. Requirements & Standards
1. **Gradle Build Verification:**
   - Compile the app cleanly: `./gradlew assembleDebug` (and `./gradlew assembleRelease`).
   - Confirm the APK file (`app-debug.apk`) is successfully outputted at `app/build/outputs/apk/debug/`.
2. **Comprehensive Test Suite Runner:**
   - Execute all JVM unit tests: `./gradlew test`.
   - Run Android-level instrumented tests via connected emulators or Robolectric.
3. **Excel Content & Layout Validation:**
   - Implement cell-by-cell automated inspection of the generated spreadsheet using Python's `openpyxl`:
     - Font family check: Must be `"Inter"`.
     - Header block background check: Must be exact Hex color `E2E8F0` and bold.
     - Alignment check: STT (index) and Quantity must be centered; Drug Name, Brand, and Quy Cách must be left-aligned.
     - Index auto-indexing check: Sequence numbers must be strictly sequential (1 to N).
     - Data validation check: Cell contents must match the exact mock items.

## 3. Implementation Steps
1. [x] Finalize code cleanup, Proguard config, and lint rules in `app/proguard-rules.pro` to shrink and optimize production code.
2. [x] Write `verify_app.py` in the root folder, leveraging Python's `subprocess` and `openpyxl`.
3. [x] Perform a full clean build and run the test script.

## 4. Files to Create/Modify
- `app/proguard-rules.pro` - Code shrinker and builder configs.
- `verify_app.py` - Root E2E Python validation script.

## 5. Test & Verification Criteria
We will execute our primary Python test runner to verify everything:
- [x] Checks and verifies Gradle compiler properties.
- [x] Triggers `./gradlew test` and parses output for success.
- [x] Builds `app-debug.apk` and checks that the output size is reasonable and exists.
- [x] Generates a mock `test_output.xlsx` sheet and uses `openpyxl` to assert fonts, fill colors, and column configurations.
- [x] Reports `ALL TESTS PASSED` indicating the Android app replicates the exact original features perfectly.

👉 **Verification Command:** `python3 verify_app.py`

