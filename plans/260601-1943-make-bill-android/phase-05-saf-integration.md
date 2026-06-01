# Phase 05: Document Save/Load & HTTP Network Integration
Status: ✅ Completed
Dependencies: Phase 04

## 1. Objective
Integrate the Jetpack Compose UI with the underlying HTTP network fetchers and the Android Storage Access Framework (SAF). Implement full-circle functionality: (1) downloading and parsing online pages or local files, and (2) loading/saving styled Excel files directly via native system file pickers with stream-based I/O.

## 2. Technical Requirements
### A. Storage Access Framework (SAF) Integration
Android restricts direct file path manipulation, so we must map Wails native file dialogs to standard SAF Intents:
1. **Export Spreadsheet (`ACTION_CREATE_DOCUMENT`):**
   - Trigger a file creation intent with MIME type:
     `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
     and default name `"Danh_sach_thuoc.xlsx"`.
   - On result, open a `ContentResolver` OutputStream on the returned URI, write the Apache POI workbook bytes, and flush.
   - Show a modern success toast / feedback snackbar.
2. **Import Spreadsheet (`ACTION_OPEN_DOCUMENT`):**
   - Trigger a file picker intent for `.xlsx` documents.
   - On result, open a `ContentResolver` InputStream on the URI, feed it directly into `ExcelEngine.importExcel()`, check for validation errors, and push the records into the ViewModel.

### B. Network Fetcher Integration
1. **OkHttp Async Scraper:**
   - When a user submits a URL, run an OkHttp network request asynchronously using Kotlin Coroutines on `Dispatchers.IO`.
   - Set a realistic User-Agent to avoid anti-bot blocks.
   - **Local File Support:** If the input string is a local URI (e.g. starting with `file:///` or is a path to an offline copy), load the file stream using safe stream readers and extract the content.
2. **State Updates:**
   - Map loading states: `Idle`, `Loading`, `Success`, `Error(message)`.
   - On successful parse, automatically add the drug information with the user-selected quantity, triggering sequential `STT` auto-reindexing.

## 3. Implementation Steps
1. [x] Write `DocumentPickerManager.kt` handling activity result contracts (`StartActivityForResult`) for file saving/loading.
2. [x] Integrate OkHttp client within a dedicated networking service `DrugFetcher.kt`.
3. [x] Connect parser, ViewModel, and file picker flows inside `MainActivity.kt`.
4. [x] Implement user permission logic in `AndroidManifest.xml` (e.g., Internet, read storage/media permissions if loading local downloads).
5. [x] Write integration test cases in `app/src/androidTest/java/com/makebill/android/IntegrationTest.kt` verifying stream operations.

## 4. Files to Create/Modify
- `app/src/main/java/com/makebill/android/data/network/DrugFetcher.kt` - Handles network HTML fetching.
- `app/src/main/java/com/makebill/android/ui/picker/DocumentPickerManager.kt` - Handles SAF pickers and stream actions.
- `app/src/main/java/com/makebill/android/MainActivity.kt` - Connects activities, callbacks, and intent dispatch.
- `app/src/androidTest/java/com/makebill/android/IntegrationTest.kt` - Validates SAF pickers, OkHttp fetchers, and Room persistence.

## 5. Test & Verification Criteria
We will build robust instrumented test suites to verify integration:
- [x] Verify that OkHttp successfully retrieves the target HTML content and passes it to the parser with custom user agents.
- [x] Mock the SAF URI stream callback and verify that `ExcelEngine` writes the generated POI styled bytes successfully without file corruption.
- [x] Mock local file selection, read the Excel spreadsheet, and verify that the imported items are successfully loaded into the ViewModel and displayed with precise sequence numbers.

👉 **Verification Command:** `./gradlew connectedAndroidTest`

---
Next Phase: [Phase 06: End-to-End Testing & Production Compilation](./phase-06-testing.md)
