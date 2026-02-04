package com.hustlebook.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "income" | "expense"
    val amount: Double,
    val category: String,
    val description: String?,
    val customerName: String? = null,
    val timestamp: Long
)
