package com.makebill.android

import com.makebill.android.data.excel.ExcelEngine
import com.makebill.android.data.model.DrugItem
import com.makebill.android.data.parser.DrugParser
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import org.apache.poi.xssf.usermodel.XSSFWorkbook

class CoreLogicTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testDrugParser_Strategy1_Table() {
        val html = """
            <html>
                <body>
                    <h1>Paracetamol 500mg</h1>
                    <table>
                        <tr>
                            <td>Quy cách đóng gói</td>
                            <td>Hộp 10 vỉ x 10 viên</td>
                        </tr>
                        <tr>
                            <td>Thương hiệu</td>
                            <td>Mekophar, Việt Nam</td>
                        </tr>
                    </table>
                </body>
            </html>
        """.trimIndent()

        val info = DrugParser.parseDrugInfo(html)
        assertEquals("Paracetamol 500mg", info.name)
        assertEquals("Mekophar", info.brand)
        assertEquals("Hộp 10 vỉ x 10 viên", info.quyCach)
    }

    @Test
    fun testDrugParser_Strategy2_ListInline() {
        val html = """
            <html>
                <body>
                    <div class="product-name">Ibuprofen 400mg</div>
                    <ul>
                        <li>Đóng gói: Chai 100 viên</li>
                    </ul>
                    <div id="cs-thuong-hieu">
                        <table>
                            <tr>
                                <td>Thương hiệu sản xuất</td>
                                <td>Dược phẩm An Thiên (A.T PHARMA CORP)</td>
                            </tr>
                        </table>
                    </div>
                </body>
            </html>
        """.trimIndent()

        val info = DrugParser.parseDrugInfo(html)
        assertEquals("Ibuprofen 400mg", info.name)
        assertEquals("An Thiên", info.brand)
        assertEquals("Chai 100 viên", info.quyCach)
    }

    @Test
    fun testDrugParser_Strategy3_RegexFallback() {
        val html = """
            <html>
                <body>
                    <h1 class="title-detail">Amoxicillin 500mg</h1>
                    Some random description text here. Quy cách đóng gói: Hộp 12 vỉ x 10 viên. Brand name is absent.
                </body>
            </html>
        """.trimIndent()

        val info = DrugParser.parseDrugInfo(html)
        assertEquals("Amoxicillin 500mg", info.name)
        assertEquals("N/A", info.brand)
        assertEquals("Hộp 12 vỉ x 10 viên", info.quyCach)
    }

    @Test
    fun testExcelEngine_RoundTrip() {
        val originalItems = listOf(
            DrugItem(1, "Paracetamol 500mg", "Mekophar", "Hộp 10 vỉ x 10 viên", 5),
            DrugItem(2, "Ibuprofen 400mg", "An Thiên", "Chai 100 viên", 2),
            DrugItem(3, "Amoxicillin 500mg", "N/A", "Hộp 12 vỉ x 10 viên", 10),
            DrugItem(4, "Vitamin C 1000mg", "OPV", "Hộp 2 vỉ x 10 viên sủi", 20),
            DrugItem(5, "Loratadine 10mg", "Dược Hậu Giang", "Hộp 10 vỉ x 10 viên", 1)
        )

        val outputFile = tempFolder.newFile("round_trip.xlsx")
        val outputPath = outputFile.absolutePath

        // 1. Export
        ExcelEngine.generateExcel(originalItems, outputPath)

        assertTrue(outputFile.exists())
        assertTrue(outputFile.length() > 0)

        // Also write to project root test_output.xlsx for python visual check
        val projectRootFile = if (File("gradlew").exists()) {
            File("test_output.xlsx")
        } else {
            File("../test_output.xlsx")
        }
        ExcelEngine.generateExcel(originalItems, projectRootFile.absolutePath)

        // 2. Import
        val importedItems = ExcelEngine.importExcel(outputPath)

        assertEquals(originalItems.size, importedItems.size)
        for (i in originalItems.indices) {
            assertEquals(originalItems[i].stt, importedItems[i].stt)
            assertEquals(originalItems[i].name, importedItems[i].name)
            assertEquals(originalItems[i].brand, importedItems[i].brand)
            assertEquals(originalItems[i].quyCach, importedItems[i].quyCach)
            assertEquals(originalItems[i].quantity, importedItems[i].quantity)
        }
    }

    @Test
    fun testExcelEngine_ImportLegacyTemplate() {
        // Create a 4-column legacy Excel spreadsheet programmatically
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Sheet1")
        
        val headerRow = sheet.createRow(0)
        headerRow.createCell(0).setCellValue("STT")
        headerRow.createCell(1).setCellValue("Tên thuốc")
        headerRow.createCell(2).setCellValue("Quy cách")
        headerRow.createCell(3).setCellValue("Số lượng")

        val dataRow = sheet.createRow(1)
        dataRow.createCell(0).setCellValue(1.0)
        dataRow.createCell(1).setCellValue("Panadol Extra")
        dataRow.createCell(2).setCellValue("Hộp 15 vỉ x 12 viên")
        dataRow.createCell(3).setCellValue(3.0)

        val outputFile = tempFolder.newFile("legacy.xlsx")
        FileOutputStream(outputFile).use { out ->
            workbook.write(out)
        }
        workbook.close()

        // Import the legacy file
        val imported = ExcelEngine.importExcel(outputFile.absolutePath)
        assertEquals(1, imported.size)
        assertEquals(1, imported[0].stt)
        assertEquals("Panadol Extra", imported[0].name)
        assertEquals("", imported[0].brand) // Default empty as it's legacy
        assertEquals("Hộp 15 vỉ x 12 viên", imported[0].quyCach)
        assertEquals(3, imported[0].quantity)
    }
}
