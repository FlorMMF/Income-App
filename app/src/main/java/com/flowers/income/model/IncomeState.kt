package com.flowers.income.model

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.flowers.income.data.Expense
import com.flowers.income.data.Graphic
import com.flowers.income.data.Income

data class IncomeState (
    val incomes: List<Income> = emptyList(),
    val quantity: MutableState<Double> = mutableStateOf(0.0),
    val description: MutableState<String> = mutableStateOf("")
)

data class ExpenseState (
    val expenses: List<Expense> = emptyList(),
    val quantity: MutableState<Double> = mutableStateOf(0.0),
    val description: MutableState<String> = mutableStateOf("")
)

data class GraphicState (
    val graphics: List<Graphic> = emptyList(),
    val type: MutableState<String> = mutableStateOf(""),
    val percentage: MutableState<Double> = mutableStateOf(0.0),
    val quantity: MutableState<Double> = mutableStateOf(0.0),
    val totalExpense: MutableState<Double> = mutableStateOf(0.0),
    val description: MutableState<String> = mutableStateOf("")
)
