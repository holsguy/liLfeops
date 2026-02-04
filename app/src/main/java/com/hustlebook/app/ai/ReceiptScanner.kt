package com.hustlebook.app.ai

import com.hustlebook.app.data.entity.TransactionEntity

/**
 * Parses OCR text from WhatsApp screenshots / receipts.
 * Extracts amount and category; always creates an expense.
 */
class ReceiptScanner {

    fun parse(text: String): TransactionEntity {
        val amount = extractAmount(text)
        val category = detectCategory(text)

        return TransactionEntity(
            type = "expense",
            amount = amount,
            category = category,
            description = "Receipt scan",
            timestamp = System.currentTimeMillis()
        )
    }

    fun extractAmount(text: String): Double {
        // Match R 1,200 or R1200 or 1200 or ₦500 or KES 100
        val regex = Regex("(R|₦|K|KES)?\\s?(\\d+[.,]?\\d*)")
        return regex.findAll(text)
            .map { it.groupValues.getOrNull(2)?.replace(",", "")?.toDoubleOrNull() ?: 0.0 }
            .filter { it > 0 }
            .maxOrNull() ?: 0.0
    }

    private fun detectCategory(text: String): String = when {
        text.contains("airtime", true) -> "Airtime"
        text.contains("uber", true) -> "Transport"
        text.contains("bolt", true) -> "Transport"
        text.contains("shop", true) -> "Stock"
        text.contains("payment", true) -> "Payment"
        text.contains("electricity", true) -> "Utilities"
        else -> "General"
    }
}
