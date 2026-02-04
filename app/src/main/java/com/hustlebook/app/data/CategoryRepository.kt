package com.hustlebook.app.data

import com.hustlebook.app.data.dao.CategoryDao
import com.hustlebook.app.data.entity.CategoryEntity

class CategoryRepository(private val dao: CategoryDao) {

    suspend fun getAll(): List<CategoryEntity> = dao.getAll()

    suspend fun getByType(type: String): List<CategoryEntity> = dao.getByType(type)

    suspend fun insert(category: CategoryEntity) = dao.insert(category)

    suspend fun deleteById(id: Int) = dao.deleteById(id)

    suspend fun seedDefaultsIfEmpty() {
        if (dao.getAll().isEmpty()) {
            listOf(
                CategoryEntity(name = "General", type = "expense", isDefault = true),
                CategoryEntity(name = "Transport", type = "expense", isDefault = true),
                CategoryEntity(name = "Airtime", type = "expense", isDefault = true),
                CategoryEntity(name = "Stock", type = "expense", isDefault = true),
                CategoryEntity(name = "Food", type = "expense", isDefault = true),
                CategoryEntity(name = "Utilities", type = "expense", isDefault = true),
                CategoryEntity(name = "Sale", type = "income", isDefault = true),
                CategoryEntity(name = "Payment received", type = "income", isDefault = true)
            ).forEach { dao.insert(it) }
        }
    }
}
