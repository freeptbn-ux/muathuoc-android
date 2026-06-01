package com.makebill.android

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.makebill.android.data.local.AppDatabase
import com.makebill.android.data.network.DrugFetcher
import com.makebill.android.data.repository.DrugRepository
import com.makebill.android.ui.picker.DocumentPickerManager
import com.makebill.android.ui.screens.DashboardScreen
import com.makebill.android.ui.viewmodel.DrugViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = DrugRepository(database.drugDao())
        val fetcher = DrugFetcher(applicationContext)
        
        val viewModel: DrugViewModel by viewModels {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return DrugViewModel(repository, fetcher) as T
                }
            }
        }

        val pickerManager = DocumentPickerManager(
            activity = this,
            onExportSuccess = {
                Toast.makeText(this, "Xuất file Excel thành công!", Toast.LENGTH_SHORT).show()
            },
            onImportSuccess = { importedList ->
                viewModel.importFromList(importedList)
                Toast.makeText(this, "Nhập file Excel thành công!", Toast.LENGTH_SHORT).show()
            },
            onError = { errorMsg ->
                viewModel.showError(errorMsg)
            }
        )

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onImportExcel = { pickerManager.launchImport() },
                        onExportExcel = { pickerManager.launchExport(viewModel.drugList.value) }
                    )
                }
            }
        }
    }
}
