package com.flowers.income.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Income::class, Expense::class, Graphic::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract val incomeDao: IncomeDao
    abstract val expenseDao: ExpenseDao
    abstract val graphicDao: GraphicDao
}