package com.hustlebook.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.hustlebook.app.data.entity.CategoryEntity

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY isDefault DESC, name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE type = :type OR isDefault = 1 ORDER BY isDefault DESC, name ASC")
    suspend fun getByType(type: String): List<CategoryEntity>

    @Insert
    suspend fun insert(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id AND isDefault = 0")
    suspend fun deleteById(id: Int)
}
