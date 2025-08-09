package com.darekbx.expensescheck.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.darekbx.expensescheck.data.dao.ExpensesDao
import com.darekbx.expensescheck.data.dto.ExpenseDto
import com.darekbx.expensescheck.data.dto.GroupDto
import com.darekbx.expensescheck.data.dto.StatementDto
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ExpenseDto::class,
        StatementDto::class,
        GroupDto::class
    ],
    version = 2
)
@TypeConverters(AmountConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expensesDao(): ExpensesDao

    companion object {
        const val DATABASE_NAME = "expenses-db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `group` (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        color INTEGER NOT NULL
                    )
                """)
            }
        }
    }
}
