package com.makebill.android.data.repository

import com.makebill.android.data.local.DrugDao
import com.makebill.android.data.local.DrugEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DrugRepository(
    private val drugDao: DrugDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    val allDrugsFlow: Flow<List<DrugEntity>> = drugDao.getAllDrugsFlow()

    suspend fun getAllDrugs(): List<DrugEntity> = withContext(ioDispatcher) {
        drugDao.getAllDrugs()
    }

    suspend fun getDrugById(id: Long): DrugEntity? = withContext(ioDispatcher) {
        drugDao.getDrugById(id)
    }

    suspend fun insertDrug(drug: DrugEntity): Long = withContext(ioDispatcher) {
        drugDao.insert(drug)
    }

    suspend fun insertAllDrugs(drugs: List<DrugEntity>) = withContext(ioDispatcher) {
        drugDao.insertAll(drugs)
    }

    suspend fun updateDrug(drug: DrugEntity) = withContext(ioDispatcher) {
        drugDao.update(drug)
    }

    suspend fun deleteDrug(drug: DrugEntity) = withContext(ioDispatcher) {
        drugDao.delete(drug)
    }

    suspend fun deleteDrugById(id: Long) = withContext(ioDispatcher) {
        drugDao.deleteById(id)
    }

    suspend fun deleteAllDrugs() = withContext(ioDispatcher) {
        drugDao.deleteAll()
    }
}
