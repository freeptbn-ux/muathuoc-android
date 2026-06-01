package com.makebill.android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drugs")
data class DrugEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val stt: Int,
    val name: String,
    val brand: String,
    val quyCach: String,
    val quantity: Int
)
