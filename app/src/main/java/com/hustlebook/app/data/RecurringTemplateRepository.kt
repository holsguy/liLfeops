package com.hustlebook.app.data

import com.hustlebook.app.data.dao.RecurringTemplateDao
import com.hustlebook.app.data.entity.RecurringTemplateEntity

class RecurringTemplateRepository(private val dao: RecurringTemplateDao) {

    suspend fun getAll(): List<RecurringTemplateEntity> = dao.getAll()

    suspend fun insert(template: RecurringTemplateEntity): Long = dao.insert(template)

    suspend fun deleteById(id: Int) {
        dao.deleteById(id)
    }

    suspend fun getById(id: Int): RecurringTemplateEntity? = dao.getById(id)
}
