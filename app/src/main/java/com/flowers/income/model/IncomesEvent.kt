package com.flowers.income.model

import com.flowers.income.data.Expense
import com.flowers.income.data.Income
import com.flowers.income.data.Graphic

sealed interface IncomesEvent{
    object SortIncome: IncomesEvent

    data class DeleteIncome(val income: Income): IncomesEvent

    data class SaveIncome(
        val quantity: Double,
        val description: String
    ): IncomesEvent
}

sealed interface ExpensesEvent{
    object SortExpenses: ExpensesEvent

    data class DeleteExpense(val expense: Expense): ExpensesEvent

    data class SaveExpense(
        val quantity: Double,
        val description: String
    ): ExpensesEvent
}

sealed interface GraphicsEvent{
    object SortGraphics: GraphicsEvent

    data class DeleteGraphic(val graphic: Graphic): GraphicsEvent

    data class UpdateTotalExpense(val graphics: Graphic, val newExpense: Double) : GraphicsEvent

    data class UpdateQuantity(val graphics: Graphic, val newQuantity: Double) : GraphicsEvent

    data class UpdateType(
        val graphics: Graphic,
        val newType: String,
        val newDescription: String,
        val newPercentage: Double,
        val newQuantity: Double
    ) : GraphicsEvent

    data class SaveGraphic(
        val type: String,
        val percentage: Double,
        val quantity: Double,
        val totalExpense: Double,
        val description: String
    ): GraphicsEvent
}