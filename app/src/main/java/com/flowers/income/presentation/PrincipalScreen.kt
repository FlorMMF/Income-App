package com.flowers.income.presentation

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavHostController
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.flowers.income.model.ExpenseState
import com.flowers.income.model.ExpenseViewModel
import com.flowers.income.model.ExpensesEvent
import com.flowers.income.model.GraphicState
import com.flowers.income.model.GraphicViewModel
import com.flowers.income.model.GraphicsEvent
import com.flowers.income.model.IncomeState
import com.flowers.income.model.IncomeViewModel
import com.flowers.income.model.IncomesEvent

import com.flowers.income.navigation.Screen
import com.flowers.income.navigation.Screen.addIncome


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(
    incomeState: IncomeState,
    expenseState: ExpenseState,
    graphicState: GraphicState,
    onincomeEvent: (IncomesEvent) -> Unit,
    onexpenseEvent: (ExpensesEvent) -> Unit,
    ongraphicEvent: (GraphicsEvent) -> Unit,
    incomeViewModel: IncomeViewModel,
    expenseViewModel: ExpenseViewModel,
    graphicViewModel: GraphicViewModel,
    navController: NavHostController
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                TopBar()
                NavigationTab(navController)

            }
        }
    ) { innerPadding ->

        NavigationTab(navController)
        AppNavHost(
            incomeState = incomeState,
            expenseState = expenseState,
            graphicState = graphicState,
            onincomeEvent = onincomeEvent,
            onexpenseEvent = onexpenseEvent,
            ongraphicEvent = ongraphicEvent,
            navController = navController,
            incomeViewModel = incomeViewModel,
            expenseViewModel = expenseViewModel,
            graphicViewModel = graphicViewModel,
            modifier = Modifier.padding(innerPadding)
        )

    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar() {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = com.flowers.income.ui.theme.Cafe,
            titleContentColor = com.flowers.income.ui.theme.AzulOscuro,
        ),
        title = {
            Text(
                "Expenses",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },

        actions = {
            IconButton(onClick = { Log.d("MyTabs", "Tab clicked")}) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Localized description"
                )
            }
        },
        scrollBehavior = scrollBehavior,
    )
}


@Composable
fun AppNavHost(
    incomeState: IncomeState,
    expenseState: ExpenseState,
    graphicState: GraphicState,
    onincomeEvent: (IncomesEvent) -> Unit,
    onexpenseEvent: (ExpensesEvent) -> Unit,
    ongraphicEvent: (GraphicsEvent) -> Unit,
    navController: NavHostController,
    incomeViewModel: IncomeViewModel,
    expenseViewModel: ExpenseViewModel,
    graphicViewModel: GraphicViewModel,
    modifier: Modifier = Modifier
) {

    val totalIncome = incomeViewModel.totalIncome.value

    LaunchedEffect(Unit) {
        incomeViewModel.loadTotalIncome()
    }

    val totalExpense = expenseViewModel.totalExpense.value

    LaunchedEffect(Unit) {
        expenseViewModel.loadTotalExpense()
    }
    val total= totalIncome - totalExpense
    NavHost(
        navController = navController,
        startDestination = Screen.Incomes.route, // Define your starting screen
        modifier = modifier // Apply modifiers (like padding) passed from Scaffold
    ) {
        composable(Screen.Incomes.route) {
            Log.d("AppNavHost", "Composing for route: '${Screen.Incomes.route}'")
            IncomesScreen(
                state = incomeState,
                onEvent = onincomeEvent,
                navController = navController,
                ViewModel = incomeViewModel,
                expenseViewModel = expenseViewModel,
                GraphicState = graphicState,
                onEventGraphic = ongraphicEvent
            )
        }
        composable(Screen.Expenses.route) {
            Log.d("AppNavHost", "Composing for route: '${Screen.Expenses.route}'")
            ExpensesScreen(
                state = expenseState,
                onEvent = onexpenseEvent,
                navController = navController,
                ViewModel = expenseViewModel,
                incomeViewModel = incomeViewModel,
                graphicViewModel = graphicViewModel
            )
        }

        composable(Screen.addExpense.route) {
            addExpenseScreen(
                state = expenseState,
                onEvent = onexpenseEvent,
                navController = navController,
                graphicState = graphicState,
                onEventGraphic = ongraphicEvent,
                total = total
            )
        }

        composable(Screen.Graphic.route) {
            Log.d("AppNavHost", "Composing for route: '${Screen.Graphic.route}'")
            GraphicScreen(
                state = graphicState,
                onEvent = ongraphicEvent,
                navController = navController,
                viewModel = graphicViewModel
            )
        }

        composable(Screen.addIncome.route) {
            Log.d("AppNavHost", "Composing for route: '${addIncome.route}'")
            addIncomeScreen(
                state = incomeState,
                onEvent = onincomeEvent,
                navController = navController,
                graphicState = graphicState,
                onGraphicsEvent = ongraphicEvent,
                total = total
            )
        }

        composable(Screen.editDistribution.route) {
                editDistributionScreen(
                    state = graphicState,
                    navController = navController,
                    onEvent = ongraphicEvent,
                    total = total
                )
        }

        composable(Screen.addType.route) {
            addTypeScreen(
                state = graphicState,
                navController = navController,
                onEvent = ongraphicEvent,
                total = total
            )
        }
    }
}

// En NavigationTab.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationTab(navController: NavHostController) { // Recibe el NavController

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val screens = Screen.entries
    val selectedIndex = remember(currentRoute) {
        screens.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    }

    SecondaryTabRow(selectedTabIndex = selectedIndex) {
        screens.forEach { screen -> // screen es un objeto con 'route' y 'label'
            Tab(
                selected = currentRoute == screen.route,
                onClick = {

                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {

                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    navController.navigate(screen.route)
                },
                text = { Text(screen.label) }
            )
        }
    }
}


