package com.hustlebook.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.hustlebook.app.data.entity.RecurringTemplateEntity

@Dao
interface RecurringTemplateDao {

    @Insert
    suspend fun insert(template: RecurringTemplateEntity): Long

    @Query("SELECT * FROM recurring_templates ORDER BY type, category")
    suspend fun getAll(): List<RecurringTemplateEntity>

    @Query("DELETE FROM recurring_templates WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM recurring_templates WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): RecurringTemplateEntity?
}
