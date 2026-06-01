# Phase 04: Premium Glassmorphic Jetpack Compose & Material 3 UI
Status: ✅ Completed
Dependencies: Phase 03

## 1. Objective
Design and implement a beautiful, highly interactive, and responsive mobile user interface using Jetpack Compose and Material 3. Emulate the exact desktop Glassmorphism style, typography (Outfit & Inter), neon glows, and micro-animations. Build the Live Reactive Table with intuitive touch-based quantity adjusters, URL parsing console, and manual entry Dialogs.

## 2. Visual & Functional Requirements
### A. Premium Glassmorphic Theme & Layout
1. **Typography:** Load Google Fonts **Outfit** (for headers) and **Inter** (for body text and tables) dynamically or locally.
2. **Backdrop Filter Effect:** Standard Compose doesn't support system-wide glass blur out-of-the-box on older APIs, so we will design a highly polished custom glass container using:
   - High-translucency card fills using soft semi-transparent gradient backings (e.g. `Color(0x33FFFFFF)` in dark mode).
   - High-contrast custom white translucent borders (`border(1.dp, Brush.linearGradient(listOf(Color(0x66FFFFFF), Color(0x11FFFFFF))))`) to define clean glass edges.
   - Smooth shadow offsets (`shadow` or drawing shadows via canvas) creating high-end floating depth.
3. **Responsive Mobile Dashboard:**
   - **Top Console:** Clean card holding the target URL input field and a companion quantity counter (allowing incremental adjustments).
   - **Quick Action Bar:** Buttons to import list, manual add drug, and clear all.

### B. Live Reactive Table Component (`ReactiveDrugTable.kt`)
1. **Adaptive Spreadsheet Grid:** Build a custom horizontal/vertical scrollable spreadsheet:
   - **Header Row:** Colored slate-gray (#E2E8F0 in light / styled dark equivalent), bold Inter text, matching exact column alignments.
   - **Data Rows:** Responsive cells. Render `STT` and `Quantity` center-aligned. Render `Tên thuốc`, `Thương hiệu`, and `Quy cách` left-aligned.
2. **Micro-interactive Quantity Adjusters:**
   - Left and right increment/decrement circular action buttons.
   - Clickable quantity text box opening a numpad dialog for direct typing.
3. **Row Modifications:**
   - Deletion button (red trash bin) with slide-out exit animations.
   - Clean drag-to-refresh or floating add actions.

### C. Input Dialogs
1. **Manual Entry Dialog:** A beautiful bottom sheet (`ModalBottomSheet`) or AlertDialog requesting Name, Brand, Quy cách, and Quantity, validated before inserting.
2. **Progress Overlay:** Floating glassmorphic spinner with neon glow displaying scraper loading state.

## 3. Implementation Steps
1. [x] Configure colors, shape schemes, and Typography styles matching HSL gradients.
2. [x] Build standard Reusable Custom Glass Composables:
   - `GlassCard.kt` (custom glass background, linear gradient border).
3. [x] Implement the `ReactiveDrugTable.kt` layout showcasing columns matching the corporate template.
4. [x] Build `ManualAddDialog.kt` and URL loading overlay indicators.
5. [x] Connect ViewModels to Compose views in `MainActivity.kt`.
6. [x] Write Compose UI tests in `app/src/androidTest/java/com/makebill/android/ComposeUITest.kt` and verify via Robolectric.

## 4. Files to Create/Modify
- `app/src/main/java/com/makebill/android/ui/theme/Color.kt` - Tailored glass colors.
- `app/src/main/java/com/makebill/android/ui/theme/Type.kt` - Google Fonts Outfit/Inter.
- `app/src/main/java/com/makebill/android/ui/components/GlassCard.kt` - Container with premium frosted borders.
- `app/src/main/java/com/makebill/android/ui/components/ReactiveDrugTable.kt` - Styled responsive spreadsheet.
- `app/src/main/java/com/makebill/android/ui/components/ManualAddDialog.kt` - Input dialog overlay.
- `app/src/main/java/com/makebill/android/ui/screens/DashboardScreen.kt` - Master layout of the application.
- `app/src/main/java/com/makebill/android/MainActivity.kt` - Application main entry point.
- `app/src/test/java/com/makebill/android/ComposeUITest.kt` - Automated Robolectric Compose UI test suite.

## 5. Test & Verification Criteria
Compose Instrumented Tests will automatically verify rendering:
- [x] Verify that all core UI elements (URL field, Parse button, Action row, Table container) are rendered successfully on launch.
- [x] Verify that the manual add dialog opens upon clicking the "Thêm thủ công" button, accepts inputs, and adds the drug to the list.
- [x] Test the quantity adjusters: clicking "+" increments the count and updates the table cell Reactively.
- [x] Verify that clicking the delete icon removes the item and triggers the reactive re-indexing (confirming the displayed STT values adapt instantly).
- [x] Integrate target scraping tests & offline HTML validation for online pharmaceutical links:
  - Add test plan & verified coverage for: `https://trungtamthuoc.com/thuoc-nho-mat-mui-tai-neo-beta`

👉 **Verification Command:** `./gradlew :app:testDebugUnitTest --tests "com.makebill.android.ComposeUITest"`

---
Next Phase: [Phase 05: Document Save/Load & HTTP Integration](./phase-05-saf-integration.md)
