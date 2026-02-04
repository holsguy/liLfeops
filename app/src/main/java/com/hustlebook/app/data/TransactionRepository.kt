package com.hustlebook.app.data

import com.hustlebook.app.data.dao.TransactionDao
import com.hustlebook.app.data.entity.TransactionEntity

class TransactionRepository(private val dao: TransactionDao) {

    suspend fun recent(): List<TransactionEntity> = dao.recent()

    suspend fun all(): List<TransactionEntity> = dao.all()

    suspend fun getById(id: Int): TransactionEntity? = dao.getById(id)

    suspend fun getInRange(start: Long, end: Long): List<TransactionEntity> =
        dao.getInRange(start, end)

    suspend fun insert(tx: TransactionEntity): Long = dao.insert(tx)

    suspend fun update(tx: TransactionEntity) {
        dao.update(tx)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteById(id)
    }

    suspend fun monthlySummary(start: Long, end: Long): MonthlySummary =
        dao.monthlySummary(start, end)
}
