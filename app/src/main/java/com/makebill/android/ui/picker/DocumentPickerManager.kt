package com.makebill.android.ui.picker

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.makebill.android.data.excel.ExcelEngine
import com.makebill.android.data.model.DrugItem

class DocumentPickerManager(
    private val activity: ComponentActivity,
    private val onExportSuccess: () -> Unit,
    private val onImportSuccess: (List<DrugItem>) -> Unit,
    private val onError: (String) -> Unit
) {
    private val createLauncher: ActivityResultLauncher<String> =
        activity.registerForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { uri ->
            if (uri != null) {
                exportData(uri)
            }
        }

    private val openLauncher: ActivityResultLauncher<Array<String>> =
        activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                importData(uri)
            }
        }

    private var pendingItemsToExport: List<DrugItem> = emptyList()

    fun launchExport(items: List<DrugItem>, defaultFilename: String = "Danh_sach_thuoc.xlsx") {
        pendingItemsToExport = items
        createLauncher.launch(defaultFilename)
    }

    fun launchImport() {
        openLauncher.launch(
            arrayOf(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/vnd.ms-excel",
                "application/octet-stream",
                "*/*"
            )
        )
    }

    private fun exportData(uri: Uri) {
        try {
            activity.contentResolver.openOutputStream(uri)?.use { os ->
                ExcelEngine.generateExcel(pendingItemsToExport, os)
                onExportSuccess()
            } ?: throw Exception("Không thể mở stream ghi file")
        } catch (e: Exception) {
            onError(e.message ?: "Lỗi xuất file Excel")
        }
    }

    private fun importData(uri: Uri) {
        try {
            activity.contentResolver.openInputStream(uri)?.use { isStream ->
                val imported = ExcelEngine.importExcel(isStream)
                onImportSuccess(imported)
            } ?: throw Exception("Không thể mở stream đọc file")
        } catch (e: Exception) {
            onError(e.message ?: "Lỗi nhập file Excel")
        }
    }
}
