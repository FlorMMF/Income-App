package com.flowers.income.presentation

import com.flowers.income.model.GraphicState
import com.flowers.income.model.GraphicsEvent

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.flowers.income.model.GraphicViewModel
import com.flowers.income.model.IncomesEvent
import com.flowers.income.navigation.Screen
import com.flowers.income.ui.theme.AzulMarino
import com.flowers.income.ui.theme.AzulOscuro
import com.flowers.income.ui.theme.CafeClaro
import com.flowers.income.ui.theme.RosaClaro
import com.flowers.income.ui.theme.RosaOscuro

@Composable
fun GraphicScreen(
    navController: NavController,
    state: GraphicState,
    onEvent: (GraphicsEvent) -> Unit,
    viewModel: GraphicViewModel
) {
    var isValid by remember { mutableStateOf(false) }
    Box(modifier = Modifier
        .fillMaxSize()
        .padding(12.dp)
        , contentAlignment = Alignment.TopCenter) {
        LazyColumn {
            item{
                isValid =IncorrectPercentage(viewModel)
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FilledTonalButton(
                        onClick = {
                            navController.navigate(Screen.editDistribution.route) {
                                launchSingleTop = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RosaOscuro,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Editar distribución")
                    }
                }
            }

            item{
                HorizontalDivider(thickness = 2.dp)
            }

            items(state.graphics.size) { index ->
                distributionItem(
                    state = state,
                    index = index
                )
            }






        }



    }
}

@Composable
fun IncorrectPercentage(viewModel: GraphicViewModel):Boolean{
    val totalPercentage = viewModel.totalPercentage.value
    LaunchedEffect(Unit) {
        viewModel.loadTotalPercentage()
    }
    if(totalPercentage != 100.0){
        Box(
            modifier = Modifier.fillMaxSize()
        ){
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        com.flowers.income.ui.theme.RojoClaro,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .padding(22.dp)

            ){
                Column(
                    modifier = Modifier.weight(1f)
                ){
                    Text(
                        text = "No es posible añadir un egreso, el porcentaje de la distribución no cubre el 100%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Porcentaje cubierto = ${String.format("%.2f", totalPercentage)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Porcentaje por cubrir = ${String.format("%.2f", 100 - totalPercentage)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

            }
        }
    }
    return (totalPercentage == 100.0)
}


@Composable
fun editDistributionScreen(
    state: GraphicState,
    navController: NavController,
    onEvent: (GraphicsEvent) -> Unit,
    modifier: Modifier = Modifier,
    total: Double
) {

    LazyColumn(modifier = modifier
        .fillMaxSize()
        .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(state.graphics.size) { index ->
            typeItem(state, index, onEvent, total)
        }

        item{
            IconButton(
                onClick = {
                    navController.navigate(Screen.addType.route) {
                        launchSingleTop = true
                    }
                }
            ) {
                Box(
                    modifier = Modifier.size(35.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Type",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun addTypeScreen(state: GraphicState,
                  navController: NavController,
                  onEvent: (GraphicsEvent) -> Unit,
                  total: Double,
                  modifier: Modifier = Modifier
) {
    var type by remember { mutableStateOf("") }
    var percentage by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var totalExpense by remember { mutableStateOf(0) }
    var description by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    LazyColumn (modifier = modifier
        .fillMaxSize()
        .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(25.dp)
    ){
        item {
            Text(
                text = "Añadir tipo",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            TextField(
                value = state.type.value,
                onValueChange = {  state.type.value = it },
                label = { Text("Tipo") }

            )
        }

        item {
            TextField(
                value = percentage,
                onValueChange = { input ->
                    percentage = input
                    val parsed = input.toDoubleOrNull()
                    if (parsed != null) {
                        state.percentage.value = parsed
                    }
                },
                label = { Text("Porcentaje") },
                placeholder = { Text("ej. 20%") },

                singleLine = true,
                isError = state.percentage.value == null || state.percentage.value < 1 || state.percentage.value > 100,
                supportingText = {
                    if (state.percentage.value == null
                        || state.percentage.value < 1) Text("Debe ingresar un número válido (Mayor a 0, menor a 101")
                }

            )
        }

        item{
            TextField(
                value = state.description.value,
                onValueChange = { state.description.value = it },
                label = { Text("Descripción") }
            )
        }

        item{
            Box(modifier = modifier){
                FilledTonalButton(
                    onClick = {
                        val number = percentage.toDoubleOrNull()
                        if (number != null && isError == false) {
                            state.percentage.value = number
                            isError = false
                            state.quantity.value = state.percentage.value * total / 100
                            onEvent(GraphicsEvent.SaveGraphic(
                                type = state.type.value,
                                description = state.description.value,
                                percentage = state.percentage.value,
                                quantity = state.quantity.value,
                                totalExpense = state.totalExpense.value
                            ))
                            navController.popBackStack()
                        }else{
                            isError = true
                        }



                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosaOscuro,
                        contentColor = MaterialTheme.colorScheme.onPrimary

                    ),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(6.dp)


                )
                {
                    Text("Guardar")
                }
            }

        }

    }

}


@Composable
fun typeItem(
    state: GraphicState,
    index: Int,
    onEvent: (GraphicsEvent) -> Unit,
    total: Double
){
    Spacer(modifier = Modifier.height(8.dp))
    var editVisible by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CafeClaro, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .padding(22.dp)

    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = state.graphics[index].type.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.graphics[index].description.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Porcentaje: ${state.graphics[index].percentage.toString()}%",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        IconButton(
            onClick = {
                editVisible = !editVisible
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Edit Type",
                modifier = Modifier.size(35.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        editType(state, index, onEvent, editVisible, total)
    }

}


@Composable
fun editType(
    state: GraphicState,
    index: Int,
    onEvent: (GraphicsEvent) -> Unit,
    visible: Boolean,
    total: Double
) {

    var tipo by remember { mutableStateOf(state.graphics[index].type) }
    var descripcion by remember { mutableStateOf(state.graphics[index].description) }
    var porcentaje by remember { mutableStateOf(state.graphics[index].percentage.toString()) }

    if (visible) {

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TextField(
                value = tipo,
                onValueChange = { tipo = it },
                label = { Text("Tipo") }
            )

            TextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripcion") }
            )

            TextField(
                value = porcentaje,
                onValueChange = { porcentaje = it },
                label = { Text("Porcentaje")}
            )

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = {
                        onEvent(GraphicsEvent.SortGraphics)
                        val number = porcentaje.toDoubleOrNull()
                        if (number != null) {
                            val quantity = ( number * total /100)
                            onEvent(GraphicsEvent.UpdateType(
                                graphics = state.graphics[index],
                                newType = tipo,
                                newDescription =descripcion,
                                newPercentage = number,
                                newQuantity = quantity
                            ))
                        }

                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosaOscuro,
                        contentColor = MaterialTheme.colorScheme.onPrimary

                    ),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(6.dp)


                )
                {
                    Text("Guardar")
                }

                Spacer(  modifier = Modifier.width(10.dp))

                Box(modifier = Modifier.fillMaxSize()) {
                    IconButton(
                        onClick = { },
                        modifier = Modifier
                            .size(35.dp)
                            .align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete type",
                            modifier = Modifier.size(35.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }


    }

}

@Composable
fun distributionItem(
    state: GraphicState,
    index: Int
){
    Spacer(modifier = Modifier.height(8.dp))
    var currentProgress by remember { mutableStateOf(0f) }
    LaunchedEffect(state.graphics[index].totalExpense) {
        val total = state.graphics[index].totalExpense
        val cantidad = state.graphics[index].quantity
        currentProgress = (total / cantidad).toFloat()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RosaClaro, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .padding(22.dp)

    ){
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = state.graphics[index].type,
                fontSize = 23.sp,
                fontWeight = FontWeight.Light
            )



            LinearProgressIndicator(
                progress = { currentProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp) ,
                color = AzulMarino,      // Color de la barra de progreso
                trackColor = AzulOscuro
            )

            Text(
                text = "Cantidad maxima a gastar= $${state.graphics[index].quantity}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Cantidad gastada= $${state.graphics[index].totalExpense}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Progreso = ${currentProgress*100} %",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )


        }
    }


}
