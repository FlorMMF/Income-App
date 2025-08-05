package com.flowers.income

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.flowers.income.data.AppDatabase
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.flowers.income.model.ExpenseViewModel
import com.flowers.income.model.GraphicViewModel
import com.flowers.income.model.IncomeViewModel
import com.flowers.income.presentation.PrincipalScreen
import com.flowers.income.ui.theme.CafeClaro
import com.flowers.income.ui.theme.IncomeTheme
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "database.db"
        ).build()
    }
    private val incomeViewModel by viewModels<IncomeViewModel> (
        factoryProducer = {
            object : ViewModelProvider.Factory {
                override fun<T: ViewModel> create(modelClass: Class<T>): T {
                    return IncomeViewModel(database.incomeDao) as T
                }
            }
        }
    )

    private val expenseViewModel by viewModels<ExpenseViewModel> (
        factoryProducer = {
            object : ViewModelProvider.Factory {
                override fun<T: ViewModel> create(modelClass: Class<T>): T {
                    return ExpenseViewModel(database.expenseDao) as T
                }
            }
        }
    )

    private val graphicviewModel by viewModels<GraphicViewModel> (
        factoryProducer = {
            object : ViewModelProvider.Factory {
                override fun<T: ViewModel> create(modelClass: Class<T>): T {
                    return GraphicViewModel(database.graphicDao) as T
                }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        enableEdgeToEdge()
        setContent {
            IncomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CafeClaro
                ) {
                    val incomeState by incomeViewModel.state.collectAsState()
                    val expenseState by expenseViewModel.state.collectAsState()
                    val graphicState by graphicviewModel.state.collectAsState()
                    val navController = rememberNavController()

                    PrincipalScreen(
                        incomeState = incomeState,
                        expenseState = expenseState,
                        graphicState = graphicState,
                        onincomeEvent = incomeViewModel::onEvent,
                        onexpenseEvent = expenseViewModel::onEvent,
                        ongraphicEvent = graphicviewModel::onEvent,
                        incomeViewModel = incomeViewModel,
                        expenseViewModel = expenseViewModel,
                        graphicViewModel = graphicviewModel,
                        navController = navController

                    )
                }
            }
        }
    }
}
