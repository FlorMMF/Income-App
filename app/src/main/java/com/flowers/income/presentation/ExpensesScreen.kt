package com.flowers.income.presentation

import com.flowers.income.model.ExpenseState
import com.flowers.income.model.ExpenseViewModel
import com.flowers.income.model.ExpensesEvent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.flowers.income.navigation.Screen


import androidx.compose.foundation.layout.size

import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.style.TextAlign
import com.flowers.income.data.Graphic
import com.flowers.income.model.GraphicState
import com.flowers.income.model.GraphicViewModel
import com.flowers.income.model.GraphicsEvent
import com.flowers.income.model.IncomeViewModel
import com.flowers.income.ui.theme.Cafe
import com.flowers.income.ui.theme.CafeClaro


@Composable
fun ExpensesScreen(
    state: ExpenseState,
    onEvent: (ExpensesEvent) -> Unit,
    navController: NavController,
    ViewModel: ExpenseViewModel,
    modifier: Modifier = Modifier,
    incomeViewModel: IncomeViewModel,
    graphicViewModel: GraphicViewModel
) {
    val totalIncome = incomeViewModel.totalIncome.value

    LaunchedEffect(Unit) {
        incomeViewModel.loadTotalIncome()
    }

    val totalExpense = ViewModel.totalExpense.value

    LaunchedEffect(Unit) {
        ViewModel.loadTotalExpense()
    }

    val total= totalIncome - totalExpense
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val screens = Screen.entries
    var isValid by remember { mutableStateOf(true) }
    LazyColumn(modifier = modifier
        .fillMaxSize()
        .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {

            isValid = IncorrectPercentage(graphicViewModel)
        }

        item {


            Text(
                text = " Total:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Text(
                text = "${String.format("%.2f", total)}",
                fontSize = 62.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier
                    .padding(7.dp)
            )
        }

        item {
            HorizontalDivider(thickness = 2.dp)
        }
        if (isValid) {
            items(state.expenses.size) { index ->
                ExpenseItem(
                    state = state,
                    index = index,
                    onEvent = onEvent
                )
            }
        }

        if (!isValid) {
            item {
                Box(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "El contenido estará disponible cuando se cumplan las condiciones",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Cafe
                    )
                }

            }
        }

    }
    if(isValid){
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            ExtendedFloatingActionButton(
                onClick = {
                    onEvent(ExpensesEvent.SortExpenses)
                    navController.navigate(Screen.addExpense.route) {
                        launchSingleTop = true
                    }
                },
                containerColor = com.flowers.income.ui.theme.RosaOscuro,
                contentColor = MaterialTheme.colorScheme.onPrimary,

                icon = { Icon(Icons.Filled.Edit, "Añadir") },
                text = { Text(text = "Añadir egreso") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }

}


@Composable
fun ExpenseItem(
    state: ExpenseState,
    index: Int,
    onEvent: (ExpensesEvent) -> Unit
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(com.flowers.income.ui.theme.CafeClaro, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .padding(22.dp)

    ){
        Column(
            modifier = Modifier.weight(1f)
        ){
            Text(
                text = state.expenses[index].quantity.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.expenses[index].description.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        IconButton(
            onClick = {
                onEvent(ExpensesEvent.DeleteExpense(state.expenses[index]))
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Delete Expense",
                modifier = Modifier.size(35.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}


@Composable
fun addExpenseScreen (
    state: ExpenseState,
    navController: NavController,
    onEvent: (ExpensesEvent) -> Unit,
    graphicState : GraphicState,
    onEventGraphic: (GraphicsEvent) -> Unit,
    total: Double
){
    var quantityInput by remember { mutableStateOf("") }
    var valueAsDouble by remember { mutableStateOf<Double?>(null) } //valor de cantidad converitdo a double
    var isError by remember { mutableStateOf(false) } //si la cantidad es invalida

    var expanded by remember { mutableStateOf(false)}
    var selectedType by remember { mutableStateOf("") }
    var selectedGraphic by remember { mutableStateOf<Graphic?>(null) }
    LazyColumn {
        item{
            Text(
                text = "Añadir egreso",
                fontSize = 24.sp,
                modifier = Modifier
                    .padding(16.dp))

        }

        item {
            OutlinedTextField(
                value = quantityInput,
                onValueChange = { input ->
                    quantityInput = input
                    val parsed = input.toDoubleOrNull()

                    // Actualiza el estado solo si es válido
                    if (parsed != null) {
                        state.quantity.value = parsed
                    }
                },
                label = { Text("Cantidad")},
                placeholder = { Text("Cantidad mayor a $1")},
                isError = state.quantity.value == null || state.quantity.value < 1 || total < state.quantity.value,
                supportingText = {
                    if (isError) Text("Debe ingresar un número válido")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = state.description.value,
                onValueChange = { state.description.value = it },
                label = { Text("Descripción")},
                placeholder = { Text("ej. salida, alquiler, lavandería")},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )
        }



        item {

                Box {
                    ElevatedButton(onClick = { expanded = true }) {
                        Text(if (selectedType.isNotEmpty()) selectedType else "Selecciona un tipo")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        graphicState.graphics.forEach() { index ->
                            DropdownMenuItem(
                                text = { Text(index.type.toString()) },
                                onClick = {
                                    selectedType = index.type.toString()
                                    expanded = false
                                    selectedGraphic = index
                                }
                            )

                        }
                    }
                }
        }

        item {
            if (selectedGraphic != null){
                Text(text = "Total gastado en: $selectedType = ${selectedGraphic!!.totalExpense}")
            }

        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item{
            if (selectedGraphic != null){
                Text(text = "Puedes gastar en $selectedType = ${selectedGraphic!!.quantity - selectedGraphic!!.totalExpense}")
            }

        }

        item{
            FilledTonalButton(
                onClick = {
                    val number = quantityInput.toDoubleOrNull()
                    if (number != null && selectedType.isNotEmpty()&& selectedGraphic != null) {
                        valueAsDouble = number
                        isError = false
                        onEvent(ExpensesEvent.SaveExpense(
                            description = state.description.value,
                            quantity = state.quantity.value
                        ))


                        val newTotal = state.quantity.value + selectedGraphic!!.totalExpense


                        val updatedGraphic = selectedGraphic!!.copy(
                            type = selectedType,
                            totalExpense = newTotal
                        )

                        onEventGraphic(GraphicsEvent.UpdateTotalExpense(updatedGraphic, newTotal))
                        navController.popBackStack()
                    } else {
                        isError = true
                    }


                },
                modifier = Modifier
                    .padding(6.dp)
            )
            {
                Text("Guardar")
            }
        }
    }
}

