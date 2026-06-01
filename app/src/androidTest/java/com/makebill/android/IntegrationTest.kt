package com.makebill.android

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.makebill.android.data.excel.ExcelEngine
import com.makebill.android.data.model.DrugItem
import com.makebill.android.data.network.DrugFetcher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class IntegrationTest {

    @Test
    fun testDrugFetcher_LocalFileSupport() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fetcher = DrugFetcher(context)

        // 1. Create a temporary HTML offline copy file on local storage
        val tempHtmlFile = File(context.cacheDir, "offline_copy.html")
        tempHtmlFile.writeText(
            """
            <html>
                <body>
                    <h1 class="title-detail">Panadol Extra</h1>
                    <table>
                        <tr>
                            <td>Quy cách đóng gói</td>
                            <td>Hộp 15 vỉ x 12 viên</td>
                        </tr>
                        <tr>
                            <td>Thương hiệu</td>
                            <td>GSK, Vương Quốc Anh</td>
                        </tr>
                    </table>
                </body>
            </html>
            """.trimIndent()
        )

        // 2. Load the file using DrugFetcher with the file:// URI scheme
        val fileUri = "file://${tempHtmlFile.absolutePath}"
        val info = fetcher.fetchAndParse(fileUri)

        // 3. Verify successful parse from local file stream
        assertEquals("Panadol Extra", info.name)
        assertEquals("GSK", info.brand)
        assertEquals("Hộp 15 vỉ x 12 viên", info.quyCach)

        // Cleanup
        tempHtmlFile.delete()
    }

    @Test
    fun testExcelEngine_StreamIO_RoundTrip() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val originalItems = listOf(
            DrugItem(1, "Paracetamol 500mg", "Mekophar", "Hộp 10 vỉ", 4),
            DrugItem(2, "Hapacol 250", "Dược Hậu Giang", "Hộp 24 gói", 10)
        )

        val tempExcelFile = File(context.cacheDir, "integration_test_sheet.xlsx")

        // 1. Export using Stream-based generateExcel (simulating ACTION_CREATE_DOCUMENT output stream)
        tempExcelFile.outputStream().use { os ->
            ExcelEngine.generateExcel(originalItems, os)
        }

        assertTrue("Excel file should be created", tempExcelFile.exists())
        assertTrue("Excel file should have size greater than 0", tempExcelFile.length() > 0)

        // 2. Import using Stream-based importExcel (simulating ACTION_OPEN_DOCUMENT input stream)
        val importedItems = tempExcelFile.inputStream().use { isStream ->
            ExcelEngine.importExcel(isStream)
        }

        // 3. Verify data integrity
        assertEquals(originalItems.size, importedItems.size)
        for (i in originalItems.indices) {
            assertEquals(originalItems[i].stt, importedItems[i].stt)
            assertEquals(originalItems[i].name, importedItems[i].name)
            assertEquals(originalItems[i].brand, importedItems[i].brand)
            assertEquals(originalItems[i].quyCach, importedItems[i].quyCach)
            assertEquals(originalItems[i].quantity, importedItems[i].quantity)
        }

        // Cleanup
        tempExcelFile.delete()
    }
}
