
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment

import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.components.PizzaCard
import com.example.crispie_pizza_moblie.data.PizzaData
import com.example.crispie_pizza_moblie.ui.theme.DarkRed

@Composable
fun MenuScreen(
    onPizzaClick: (Int) -> Unit,
    onNavigate: (String) -> Unit
) {

    var category by remember {
        mutableStateOf("All")
    }

    var loadError by remember {
        mutableStateOf<String?>(null)
    }


// Listen to Firestore
    DisposableEffect(Unit) {

        val registration = PizzaData.listenPizzas { error ->
            loadError = error
        }

        onDispose {
            registration.remove()
        }
    }


    val categories = listOf(
        "All",
        "Classic",
        "Seafood",
        "Special",
        "Vegetarian"
    )

    val visiblePizzas = PizzaData.pizzas.filter { pizza ->
        pizza.available &&
                (category == "All" || pizza.category == category)
    }

    AppScaffold(
        selectedRoute = "menu",
        onNavigate = onNavigate
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "Pizza Menu",
                fontSize = 26.sp,
                color = DarkRed
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category filters
            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                categories.forEach { item ->

                    FilterChip(
                        selected = category == item,
                        onClick = {
                            category = item
                        },
                        label = {
                            Text(item)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (loadError != null) {
                Text(
                    text = loadError ?: "",
                    color = Color.Red
                )
            }

            if (visiblePizzas.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (loadError != null)
                            "Could not load pizzas"
                        else if (PizzaData.pizzas.isEmpty())
                            "Loading pizzas..."
                        else
                            "No pizzas available"
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(
                        items = visiblePizzas,
                        key = { it.id }
                    ) { pizza ->

                        PizzaCard(pizza) {
                            onPizzaClick(pizza.id)
                        }
                    }
                }
            }
        }
    }
}
