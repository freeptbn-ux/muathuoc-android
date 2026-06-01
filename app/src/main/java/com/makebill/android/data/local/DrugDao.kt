package com.makebill.android.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DrugDao {
    @Query("SELECT * FROM drugs ORDER BY stt ASC")
    fun getAllDrugsFlow(): Flow<List<DrugEntity>>

    @Query("SELECT * FROM drugs ORDER BY stt ASC")
    suspend fun getAllDrugs(): List<DrugEntity>

    @Query("SELECT * FROM drugs WHERE id = :id LIMIT 1")
    suspend fun getDrugById(id: Long): DrugEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(drug: DrugEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(drugs: List<DrugEntity>)

    @Update
    suspend fun update(drug: DrugEntity)

    @Delete
    suspend fun delete(drug: DrugEntity)

    @Query("DELETE FROM drugs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM drugs")
    suspend fun deleteAll()
}
