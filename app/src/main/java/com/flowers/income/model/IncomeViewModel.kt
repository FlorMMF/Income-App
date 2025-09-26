package com.flowers.income.model
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flowers.income.data.Expense
import com.flowers.income.data.ExpenseDao
import com.flowers.income.data.Graphic
import com.flowers.income.data.GraphicDao
import com.flowers.income.data.Income
import com.flowers.income.data.IncomeDao
import androidx.compose.runtime.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch



class IncomeViewModel(
    private val incomeDao: IncomeDao
) : ViewModel() {

    private val isSortedByDateAdded = MutableStateFlow(true)

    private var incomes =
        isSortedByDateAdded.flatMapLatest { sort ->

            incomeDao.getIncome()

        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val _state = MutableStateFlow(IncomeState())
    val state =
        combine(_state, isSortedByDateAdded, incomes) { state, isSortedByDateAdded, incomes ->
            state.copy(
                incomes = incomes
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), IncomeState())

    private val _totalIncome = mutableStateOf(0.0)
    val totalIncome: State<Double> = _totalIncome

    fun loadTotalIncome() {
        viewModelScope.launch {
            val result = incomeDao.getTotalIncome() ?: 0.0
            _totalIncome.value = result
        }
    }

    fun onEvent(event: IncomesEvent) {
        when (event) {
            is IncomesEvent.DeleteIncome -> {
                viewModelScope.launch {
                    incomeDao.deleteIncome(event.income)
                }
            }

            is IncomesEvent.SaveIncome -> {
                val income = Income(
                    quantity =  state.value.quantity.value,
                    description = state.value.description.value,
                    dateAdded = System.currentTimeMillis()
                )

                viewModelScope.launch {
                    incomeDao.upsertIncome(income)
                }

                _state.update {
                    it.copy(
                        quantity = mutableStateOf(0.0),
                        description = mutableStateOf("")
                    )
                }
            }

            IncomesEvent.SortIncome -> {
                isSortedByDateAdded.value = !isSortedByDateAdded.value
            }
        }
    }
}

class ExpenseViewModel(
    private val expenseDao: ExpenseDao
) : ViewModel() {
    private val isSortedByDateAdded = MutableStateFlow(true)
    private var expenses =
        isSortedByDateAdded.flatMapLatest { sort ->
            expenseDao.getExpense()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val _state = MutableStateFlow(ExpenseState())
    val state =
        combine(_state, isSortedByDateAdded, expenses) { state, isSortedByDateAdded, expenses ->
            state.copy(
                expenses = expenses
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExpenseState())

    private val _totalExpense = mutableStateOf(0.0)
    val totalExpense: State<Double> = _totalExpense

    fun loadTotalExpense() {
        viewModelScope.launch {
            val result = expenseDao.getTotalExpense() ?: 0.0
            _totalExpense.value = result
        }
    }

    fun onEvent(event: ExpensesEvent) {
        when (event) {
            is ExpensesEvent.DeleteExpense -> {
                viewModelScope.launch {
                    expenseDao.deleteExpense(event.expense)
                }
            }

            is ExpensesEvent.SaveExpense -> {
                val income = Expense(
                    quantity = state.value.quantity.value,
                    description = state.value.description.value,
                    dateAdded = System.currentTimeMillis()
                )
                viewModelScope.launch {
                    expenseDao.upsertExpense(income)
                }
                _state.update {
                    it.copy(
                        quantity = mutableStateOf(0.0),
                        description = mutableStateOf("")
                    )
                }
            }


            ExpensesEvent.SortExpenses -> {
                isSortedByDateAdded.value = !isSortedByDateAdded.value
            }
        }
    }
}

class GraphicViewModel(
    private val graphicDao: GraphicDao
) : ViewModel() {
    private val isSortedByDateAdded = MutableStateFlow(true)

    private var graphics =
        isSortedByDateAdded.flatMapLatest { sort ->
            graphicDao.getGraphic()

        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val _state = MutableStateFlow(GraphicState())
    val state =
        combine(_state, isSortedByDateAdded, graphics) { state, isSortedByDateAdded, graphics ->
            state.copy(
                graphics = graphics
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GraphicState())

    private val _totalPercentage = mutableStateOf(0.0)
    val totalPercentage: State<Double> = _totalPercentage

    fun loadTotalPercentage() {
        viewModelScope.launch {
            val result = graphicDao.getTotalPercentage() ?: 0.0
            _totalPercentage.value = result
        }
    }
    fun onEvent(event: GraphicsEvent){
        when(event){
            is GraphicsEvent.DeleteGraphic -> {
                viewModelScope.launch {
                    graphicDao.deleteGraphic(event.graphic)
                }
            }
            is GraphicsEvent.SaveGraphic -> {
                val graphic = Graphic(
                    type = state.value.type.value,
                    percentage = state.value.percentage.value,
                    quantity = state.value.quantity.value,
                    totalExpense = state.value.totalExpense.value,
                    description = state.value.description.value,
                    dateAdded = System.currentTimeMillis()
                )
                viewModelScope.launch {
                    graphicDao.upsertGraphic(graphic)
                }

                _state.update {
                    it.copy(
                        type = mutableStateOf(""),
                        percentage = mutableStateOf(0.0),
                        quantity = mutableStateOf(0.0),
                        totalExpense = mutableStateOf(0.0),
                        description = mutableStateOf("")
                    )
                }
            }

            GraphicsEvent.SortGraphics -> {
                isSortedByDateAdded.value = !isSortedByDateAdded.value
            }

            is GraphicsEvent.UpdateTotalExpense -> {

                val updated = event.graphics.copy(totalExpense = event.newExpense)
                viewModelScope.launch {
                    graphicDao.upsertGraphic(updated)
                }
            }

            is GraphicsEvent.UpdateType ->{
                val updated = event.graphics.copy(
                    type = event.newType,
                    description = event.newDescription,
                    percentage = event.newPercentage,
                    quantity = event.newQuantity
                )
                viewModelScope.launch {
                    graphicDao.upsertGraphic(updated)
                }
            }

            is GraphicsEvent.UpdateQuantity -> {

                val updated = event.graphics.copy(quantity = event.newQuantity)
                viewModelScope.launch {
                    graphicDao.upsertGraphic(updated)
                }

            }
        }
    }
}