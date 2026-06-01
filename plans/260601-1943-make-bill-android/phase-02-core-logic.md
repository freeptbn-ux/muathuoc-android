# Phase 02: Core HTML Parser & Excel Exporter/Importer Engine
Status: ✅ Completed
Dependencies: Phase 01

## 1. Objective
Implement the pure Kotlin business logic modules for (1) extracting structured drug information from HTML pages (using Jsoup and regular expressions) and (2) writing/reading styled Excel documents (using Apache POI). Validate these components with complete JVM-level unit tests and automated output layout verification scripts.

## 2. Functional Requirements
### A. HTML Drug Information Parser (`DrugParser.kt`)
1. **Network Fetcher:** Set up a clean HTTP Client using OkHttp with a standard User-Agent header:
   `Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36`
   to bypass anti-scraping blocks on pharmaceutical sites.
2. **Drug Name Extraction:**
   - Locate `<h1>` elements. If not found, query fallback CSS selectors: `.product-name, .entry-title, .title-detail`.
   - Clean up tags and extra whitespace.
3. **Packaging Specification (Quy Cách) Extraction:**
   - **Strategy 1:** Scan table rows (`tr` -> `td`) where the first cell's lowercased text contains `"quy cách đóng gói"` or `"đóng gói"`. Extract the second cell's text.
   - **Strategy 2:** Scan list items (`li`), paragraphs (`p`), divs (`div`), or spans (`span`) containing labels followed by a colon (`:`).
   - **Strategy 3:** Apply high-performance Regex on plain text fallback: `(?i)(?:Quy cách đóng gói|Đóng gói)\s*:\s*([^.\n\r]+)`.
4. **Brand (Thương hiệu) Extraction:**
   - **Strategy 1:** Query for `#cs-thuong-hieu`. If cells are present, extract from the second cell.
   - **Strategy 2:** Scan table rows (`tr` -> `td`) where the first cell's lowercased text contains `"thương hiệu"` or `"brand"`.
   - **Strategy 3:** If found, clean whitespaces, split by comma, and take the first token (e.g. `"Mekophar"`).
   - **Mapping Rules:** Map `"Dược phẩm An Thiên (A.T PHARMA CORP)"` to `"An Thiên"`. Default to `"N/A"` if brand is absent.

### B. Styled Excel Generator & Reader (`ExcelEngine.kt`)
1. **Excel Export Structure:**
   - Create five columns: `A: STT`, `B: Tên thuốc`, `C: Thương hiệu`, `D: Quy cách`, `E: Số lượng`.
   - Ensure sheet gridlines are explicitly turned on.
2. **Enterprise Styling (Apache POI XSSF Styles):**
   - **Font:** Set all cells to use the **`Inter`** font family.
   - **Header Row:** Bold, size 11pt, text color `#1A202C`, filled with Slate Gray (`#E2E8F0`), thin border `#CBD5E1`, row height of 26pt, and center-aligned.
   - **Data Rows:** Size 10pt, row height of 20pt, thin border `#E2E8F0`.
   - **Alignment:** Center-align `STT` and `Số lượng`. Left-align `Tên thuốc`, `Thương hiệu`, and `Quy cách`.
   - **Auto-fit Columns:** Automatically compute text widths in runes. To account for Vietnamese accents, multiply length by `1.15` and pad by `4` characters. Minimum column width of 10.
3. **Excel Import Reader:**
   - Open `.xlsx` spreadsheets, checking for five columns (`STT`, `Tên thuốc`, `Thương hiệu`, `Quy cách`, `Số lượng`) or a 4-column legacy template (`STT`, `Tên thuốc`, `Quy cách`, `Số lượng`).
   - Validate numerical types, positive quantity (> 0), clean up spaces, map brands (e.g. `"Dược phẩm An Thiên (A.T PHARMA CORP)"` -> `"An Thiên"`), and return a typed list of `DrugItem`.

## 3. Implementation Steps
1. [x] Create data class definitions:
   - `DrugInfo(val name: String, val brand: String, val quyCach: String)`
   - `DrugItem(val stt: Int, val name: String, val brand: String, val quyCach: String, val quantity: Int)`
2. [x] Write `DrugParser.kt` incorporating Jsoup DOM selectors, Regex fallbacks, and text sanitizers.
3. [x] Write `ExcelEngine.kt` using Apache POI (`XSSFWorkbook`, `XSSFCellStyle`, `XSSFFont`, `XSSFColor`) for formatting exports and importing spreadsheets.
4. [x] Write JVM unit tests in `app/src/test/java/com/makebill/android/CoreLogicTest.kt` to run parser and excel engine round-trip verification.

## 4. Files to Create/Modify
- `app/src/main/java/com/makebill/android/data/model/DrugInfo.kt` - Models extracted data.
- `app/src/main/java/com/makebill/android/data/model/DrugItem.kt` - Models list rows.
- `app/src/main/java/com/makebill/android/data/parser/DrugParser.kt` - DOM and Regex scraper logic.
- `app/src/main/java/com/makebill/android/data/excel/ExcelEngine.kt` - Styled POI exporter/importer.
- `app/src/test/java/com/makebill/android/CoreLogicTest.kt` - Unit tests for extraction & Excel formatting.
- `verify_excel.py` - Python script to test layout design via `openpyxl`.

## 5. Test & Verification Criteria
Each phase will be rigorously tested. We will write `verify_excel.py` to inspect the generated spreadsheet at the cell level:
- [x] Run Kotlin JUnit tests (`./gradlew test`) which:
  - Validates `DrugParser` parses sample local HTML strings correctly (extracting name, brand, quy cách).
  - Validates `ExcelEngine` exports and imports a mock list of 5 drugs preserving numbers and strings.
- [x] Run Python visual check (`python3 verify_excel.py`):
  - Checks if gridlines are visible.
  - Confirms headers have exact background color `#E2E8F0` and bold text.
  - Validates all cell fonts are set to `"Inter"`.
  - Verifies correct text alignments: Center-aligned STT & Quantity, Left-aligned Name, Brand & Quy cách.
  - Checks that column widths are properly auto-fitted.

👉 **Verification Command:** `./gradlew test && .venv/bin/python3 verify_excel.py`

---
Next Phase: [Phase 03: State Management & Database Persistence](./phase-03-state-viewmodel.md)
