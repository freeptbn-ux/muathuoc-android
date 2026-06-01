package com.makebill.android.data.model

data class DrugItem(
    val stt: Int,
    val name: String,
    val brand: String,
    val quyCach: String,
    val quantity: Int,
    val id: Long = 0L
)
