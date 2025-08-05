package com.flowers.income.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
@Query("SELECT * FROM income ORDER BY date")
    fun getIncome(): Flow<List<Income>>

   @Upsert
   suspend fun upsertIncome(income: Income)

    @Delete
    suspend fun deleteIncome(income: Income)

    @Query("SELECT SUM(quantity) FROM income")
    suspend fun getTotalIncome(): Double?
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expense ORDER BY date")
    fun getExpense(): Flow<List<Expense>>

    @Upsert
    suspend fun upsertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("SELECT SUM(quantity) FROM expense")
    suspend fun getTotalExpense(): Double?
}

@Dao
interface GraphicDao {
    @Query("SELECT * FROM graphic ORDER BY date")
    fun getGraphic(): Flow<List<Graphic>>

    @Upsert
    suspend fun upsertGraphic(graphic: Graphic)

    @Delete
    suspend fun deleteGraphic(graphic: Graphic)

    @Query("SELECT SUM(percentage) FROM graphic")
    suspend fun getTotalPercentage(): Double?


}

