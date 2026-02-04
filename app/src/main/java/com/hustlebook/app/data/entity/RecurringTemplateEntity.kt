package com.hustlebook.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_templates")
data class RecurringTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "income" | "expense"
    val amount: Double,
    val category: String,
    val description: String? = null,
    val customerName: String? = null,
    val dayOfMonth: Int = 1 // 1–28 for monthly (safe for all months)
)
