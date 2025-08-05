package com.flowers.income.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "income")
data class Income(
    @PrimaryKey (autoGenerate = true)
    @ColumnInfo(name = "id") val id: Int=0,
    @ColumnInfo(name = "quantity") val quantity: Double,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "date") val dateAdded: Long
)

@Entity(tableName = "expense")
data class Expense(
    @PrimaryKey (autoGenerate = true)
    @ColumnInfo(name = "id") val id: Int=0,
    @ColumnInfo (name = "quantity")val quantity: Double,
    @ColumnInfo (name = "description")val description: String,
    @ColumnInfo(name = "date") val dateAdded: Long
)

@Entity(tableName = "graphic")
data class Graphic(
    @PrimaryKey (autoGenerate = true)
    @ColumnInfo(name = "id") val id: Int=0,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "percentage") val percentage: Double,
    @ColumnInfo(name = "quantity") val quantity: Double,
    @ColumnInfo(name = "totalExpenses")val totalExpense: Double,
    @ColumnInfo(name = "description")val description: String,
    @ColumnInfo(name = "date") val dateAdded: Long
)
