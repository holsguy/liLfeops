package com.hustlebook.app.utils

import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.hustlebook.app.data.MonthlySummary
import com.hustlebook.app.data.entity.TransactionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportHelper {

    fun exportToCsv(
        context: Context,
        transactions: List<TransactionEntity>,
        rangeLabel: String,
        currencySymbol: String
    ): Uri? {
        val header = "Date,Type,Category,Description,Customer,Amount"
        val lines = transactions.map { tx ->
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(tx.timestamp))
            "${date},${tx.type},${tx.category},\"${(tx.description ?: "").replace("\"", "\"\"")}\",\"${(tx.customerName ?: "").replace("\"", "\"\"")}\",${tx.amount}"
        }
        val csv = (listOf(header) + lines).joinToString("\n")
        val file = File(context.cacheDir, "hustlebook_$rangeLabel.csv")
        return try {
            FileOutputStream(file).use { it.write(csv.toByteArray()) }
            Uri.fromFile(file)
        } catch (_: Exception) { null }
    }

    fun exportToPdf(
        context: Context,
        transactions: List<TransactionEntity>,
        summary: MonthlySummary,
        rangeLabel: String,
        currencySymbol: String
    ): Uri? {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(600, 900, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas
        val paint = android.graphics.Paint().apply { textSize = 12f }
        var y = 40f
        canvas.drawText("HustleBook - $rangeLabel", 40f, y, paint)
        y += 30f
        canvas.drawText("Income: $currencySymbol ${"%.2f".format(summary.income)}", 40f, y, paint)
        y += 20f
        canvas.drawText("Expenses: $currencySymbol ${"%.2f".format(summary.expense)}", 40f, y, paint)
        y += 20f
        canvas.drawText("Profit: $currencySymbol ${"%.2f".format(summary.profit)}", 40f, y, paint)
        y += 40f
        canvas.drawText("Transactions", 40f, y, paint)
        y += 20f
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        transactions.take(50).forEach { tx ->
            if (y > 850) return@forEach
            canvas.drawText(
                "${dateFormat.format(Date(tx.timestamp))} | ${tx.type} | ${tx.category} | $currencySymbol ${"%.2f".format(tx.amount)}",
                40f, y, paint
            )
            y += 16f
        }
        doc.finishPage(page)
        val file = File(context.cacheDir, "hustlebook_$rangeLabel.pdf")
        return try {
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            Uri.fromFile(file)
        } catch (_: Exception) {
            doc.close()
            null
        }
    }

    fun shareFile(context: Context, uri: Uri, mimeType: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
