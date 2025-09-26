package com.flowers.income.presentation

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
import com.flowers.income.model.IncomeState
import com.flowers.income.model.IncomeViewModel
import com.flowers.income.model.IncomesEvent

import androidx.compose.foundation.layout.size

import androidx.compose.material.icons.rounded.Delete

import androidx.compose.runtime.LaunchedEffect
import com.flowers.income.model.ExpenseViewModel
import com.flowers.income.model.GraphicState
import com.flowers.income.model.GraphicsEvent


@Composable
fun IncomesScreen(
    state: IncomeState,
    onEvent: (IncomesEvent) -> Unit,
    navController: NavController,
    ViewModel: IncomeViewModel,
    modifier: Modifier = Modifier,
    expenseViewModel : ExpenseViewModel,
    GraphicState: GraphicState,
    onEventGraphic: (GraphicsEvent) -> Unit

) {
    val totalIncome = ViewModel.totalIncome.value

    LaunchedEffect(Unit) {
        ViewModel.loadTotalIncome()
    }

    val totalExpense = expenseViewModel.totalExpense.value

    LaunchedEffect(Unit) {
        expenseViewModel.loadTotalExpense()
    }

    val total= totalIncome - totalExpense
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val screens = Screen.entries

    LazyColumn(modifier = modifier
        .fillMaxSize()
        .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item{
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = {
                        onEvent(IncomesEvent.SortIncome)
                        navController.navigate(Screen.addIncome.route) {
                            launchSingleTop = true
                        }

                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = com.flowers.income.ui.theme.RosaOscuro,
                        contentColor = MaterialTheme.colorScheme.onPrimary

                    ),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(6.dp)


                )
                {
                    Text("Editar ingresos")
                }
            }
        }
        item{
            HorizontalDivider(thickness = 2.dp)
        }
        item {


            Text(
                text = " Total:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item{
            Text(
                text = "${String.format("%.2f", total)}",
                fontSize = 62.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier
                    .padding(7.dp)
            )
        }

        item{
            HorizontalDivider(thickness = 2.dp)
        }

        items(state.incomes.size){index ->
            val i = state.incomes.size - index
            IncomeItem(
                state = state,
                index = i,
                onEvent = onEvent,
                graphicState = GraphicState,
                onGraphicsEvent = onEventGraphic,
                total = total
            )
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        ExtendedFloatingActionButton(
            onClick = {
                onEvent(IncomesEvent.SortIncome)
                navController.navigate(Screen.addIncome.route) {
                    launchSingleTop = true
                }
            },
            containerColor = com.flowers.income.ui.theme.RosaOscuro,
            contentColor = MaterialTheme.colorScheme.onPrimary,

            icon = { Icon(Icons.Filled.Edit, "Añadir") },
            text = { Text(text = "Añadir ingreso") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}


@Composable
fun IncomeItem(
    state: IncomeState,
    index: Int,
    onEvent: (IncomesEvent) -> Unit,
    graphicState : GraphicState,
    onGraphicsEvent: (GraphicsEvent) -> Unit,
    total: Double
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
                text = state.incomes[index].quantity.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.incomes[index].description.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Column {
            Text(
                text = state.incomes[index].date.toString(),
            )
        }

        IconButton(
            onClick = {
                onEvent(IncomesEvent.DeleteIncome(state.incomes[index]))
                graphicState.graphics.forEach() { index ->
                    val newQuantity = (index.percentage/100)*(total - state.quantity.value)
                    onGraphicsEvent(GraphicsEvent.UpdateQuantity(index, newQuantity))
                }
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Delete Income",
                modifier = Modifier.size(35.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }


    }
}


@Composable
fun addIncomeScreen (
    state: IncomeState,
    navController: NavController,
    onEvent: (IncomesEvent) -> Unit,
    graphicState : GraphicState,
    onGraphicsEvent: (GraphicsEvent) -> Unit,
    total: Double
){
    var quantityInput by remember { mutableStateOf("") }
    var valueAsDouble by remember { mutableStateOf<Double?>(null) } //valor de cantidad converitdo a double
    var isError by remember { mutableStateOf(false) } //si la cantidad es invalida
    LazyColumn {
        item{
            Text(
                text = "Añadir ingreso",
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
                isError = state.quantity.value == null || state.quantity.value < 1,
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
                label = { Text("Tipo de ingreso")},
                placeholder = { Text("ej. salario, pasivo, etc.")},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )
        }

        item{
            FilledTonalButton(
                onClick = {
                    val number = quantityInput.toDoubleOrNull()
                    if (number != null) {
                        valueAsDouble = number
                        isError = false
                        onEvent(IncomesEvent.SaveIncome(
                            description = state.description.value,
                            quantity = state.quantity.value
                        ))
                        graphicState.graphics.forEach() { index ->
                            val newQuantity = (index.percentage/100)*(total + state.quantity.value)
                            onGraphicsEvent(GraphicsEvent.UpdateQuantity(index, newQuantity))
                        }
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



