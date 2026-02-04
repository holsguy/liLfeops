package com.hustlebook.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hustlebook.app.data.dao.CategoryDao
import com.hustlebook.app.data.dao.RecurringTemplateDao
import com.hustlebook.app.data.dao.TransactionDao
import com.hustlebook.app.data.entity.CategoryEntity
import com.hustlebook.app.data.entity.RecurringTemplateEntity
import com.hustlebook.app.data.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, RecurringTemplateEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun recurringTemplateDao(): RecurringTemplateDao

    companion object {
        private const val DB_NAME = "hustlebook.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DB_NAME
            )
                .allowMainThreadQueries()
                .fallbackToDestructiveMigration()
                .build()
    }
}
