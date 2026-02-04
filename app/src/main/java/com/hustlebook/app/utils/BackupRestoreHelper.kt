package com.hustlebook.app.utils

import android.content.Context
import android.net.Uri
import com.hustlebook.app.data.dao.TransactionDao
import com.hustlebook.app.data.entity.CategoryEntity
import com.hustlebook.app.data.entity.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

object BackupRestoreHelper {

    fun exportToJson(
        context: Context,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>
    ): String {
        val transactionsJson = JSONArray()
        transactions.forEach { tx ->
            transactionsJson.put(JSONObject().apply {
                put("id", tx.id)
                put("type", tx.type)
                put("amount", tx.amount)
                put("category", tx.category)
                put("description", tx.description)
                put("customerName", tx.customerName)
                put("timestamp", tx.timestamp)
            })
        }
        val categoriesJson = JSONArray()
        categories.forEach { cat ->
            categoriesJson.put(JSONObject().apply {
                put("id", cat.id)
                put("name", cat.name)
                put("type", cat.type)
                put("isDefault", cat.isDefault)
            })
        }
        return JSONObject().apply {
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("transactions", transactionsJson)
            put("categories", categoriesJson)
        }.toString()
    }

    suspend fun restoreFromUri(
        context: Context,
        uri: Uri,
        transactionDao: TransactionDao
    ): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val json = BufferedReader(InputStreamReader(input)).readText()
                val root = JSONObject(json)
                val transactions = root.getJSONArray("transactions")
                transactionDao.all().forEach { transactionDao.deleteById(it.id) }
                for (i in 0 until transactions.length()) {
                    val o = transactions.getJSONObject(i)
                    transactionDao.insert(
                        TransactionEntity(
                            id = 0,
                            type = o.getString("type"),
                            amount = o.getDouble("amount"),
                            category = o.getString("category"),
                            description = if (o.has("description") && !o.isNull("description")) o.getString("description") else null,
                            customerName = if (o.has("customerName") && !o.isNull("customerName")) o.getString("customerName") else null,
                            timestamp = o.getLong("timestamp")
                        )
                    )
                }
                true
            } ?: false
        } catch (_: Exception) { false }
    }
}
