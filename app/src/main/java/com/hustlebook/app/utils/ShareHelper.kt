package com.hustlebook.app.utils

import android.content.Context
import android.content.Intent
import com.hustlebook.app.data.MonthlySummary

object ShareHelper {

    fun shareSummary(context: Context, summary: MonthlySummary, monthLabel: String, currencySymbol: String = "R") {
        val profit = summary.income - summary.expense
        val text = """
            $monthLabel Summary 📊
            
            Income: $currencySymbol ${"%.2f".format(summary.income)}
            Expenses: $currencySymbol ${"%.2f".format(summary.expense)}
            Profit: $currencySymbol ${"%.2f".format(profit)}
            
            Tracked with HustleBook
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }
}
