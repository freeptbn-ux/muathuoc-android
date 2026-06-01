package com.makebill.android.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makebill.android.data.local.DrugEntity
import com.makebill.android.data.model.DrugItem
import com.makebill.android.data.repository.DrugRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DrugViewModel(
    private val repository: DrugRepository,
    private val fetcher: com.makebill.android.data.network.DrugFetcher
) : ViewModel() {

    private val dbMutex = Mutex()

    private val _isLoading = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun clearError() {
        _errorMessage.value = null
    }

    fun showError(message: String) {
        _errorMessage.value = message
    }

    fun fetchAndAddFromUrl(url: String, defaultQty: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val info = fetcher.fetchAndParse(url)
                addDrug(info.name, info.brand, info.quyCach, defaultQty)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Lỗi không xác định khi tải URL"
            } finally {
                _isLoading.value = false
            }
        }
    }

    val drugList: StateFlow<List<DrugItem>> = repository.allDrugsFlow
        .map { entities ->
            entities.map { entity ->
                DrugItem(
                    id = entity.id,
                    stt = entity.stt,
                    name = entity.name,
                    brand = entity.brand,
                    quyCach = entity.quyCach,
                    quantity = entity.quantity
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addDrug(name: String, brand: String, quyCach: String, quantity: Int) {
        viewModelScope.launch {
            dbMutex.withLock {
                val current = repository.getAllDrugs()
                val nextStt = (current.maxOfOrNull { it.stt } ?: 0) + 1
                val newEntity = DrugEntity(
                    id = 0L,
                    stt = nextStt,
                    name = name,
                    brand = brand,
                    quyCach = quyCach,
                    quantity = quantity
                )
                repository.insertDrug(newEntity)
            }
        }
    }

    fun incrementQuantity(itemId: Long) {
        viewModelScope.launch {
            dbMutex.withLock {
                val drug = repository.getDrugById(itemId)
                if (drug != null) {
                    repository.updateDrug(drug.copy(quantity = drug.quantity + 1))
                }
            }
        }
    }

    fun decrementQuantity(itemId: Long) {
        viewModelScope.launch {
            dbMutex.withLock {
                val drug = repository.getDrugById(itemId)
                if (drug != null) {
                    val newQty = maxOf(1, drug.quantity - 1)
                    repository.updateDrug(drug.copy(quantity = newQty))
                }
            }
        }
    }

    fun updateQuantity(itemId: Long, newQty: Int) {
        viewModelScope.launch {
            dbMutex.withLock {
                val drug = repository.getDrugById(itemId)
                if (drug != null) {
                    val qty = maxOf(1, newQty)
                    repository.updateDrug(drug.copy(quantity = qty))
                }
            }
        }
    }

    fun deleteDrug(itemId: Long) {
        viewModelScope.launch {
            dbMutex.withLock {
                repository.deleteDrugById(itemId)
                val remaining = repository.getAllDrugs()
                val reindexed = remaining.mapIndexed { index, entity ->
                    entity.copy(stt = index + 1)
                }
                repository.insertAllDrugs(reindexed)
            }
        }
    }

    fun clearList() {
        viewModelScope.launch {
            dbMutex.withLock {
                repository.deleteAllDrugs()
            }
        }
    }

    fun importFromList(items: List<DrugItem>) {
        viewModelScope.launch {
            dbMutex.withLock {
                repository.deleteAllDrugs()
                val entities = items.mapIndexed { index, item ->
                    DrugEntity(
                        id = 0L,
                        stt = index + 1,
                        name = item.name,
                        brand = item.brand,
                        quyCach = item.quyCach,
                        quantity = item.quantity
                    )
                }
                repository.insertAllDrugs(entities)
            }
        }
    }
}
