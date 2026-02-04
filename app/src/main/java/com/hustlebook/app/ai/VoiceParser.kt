package com.hustlebook.app.ai

import com.hustlebook.app.data.entity.TransactionEntity

class VoiceParser {

    fun parse(text: String): TransactionEntity {
        val amount = Regex("(\\d+[.,]?\\d*)").find(text)
            ?.value?.replace(",", "")?.toDoubleOrNull() ?: 0.0

        val isIncome = text.contains("sold", true) ||
            text.contains("received", true) ||
            text.contains("paid me", true)

        val category = when {
            text.contains("transport", true) -> "Transport"
            text.contains("airtime", true) -> "Airtime"
            text.contains("stock", true) -> "Stock"
            text.contains("fuel", true) -> "Fuel"
            text.contains("food", true) -> "Food"
            else -> "General"
        }

        return TransactionEntity(
            type = if (isIncome) "income" else "expense",
            amount = amount,
            category = category,
            description = text.take(200),
            timestamp = System.currentTimeMillis()
        )
    }
}
