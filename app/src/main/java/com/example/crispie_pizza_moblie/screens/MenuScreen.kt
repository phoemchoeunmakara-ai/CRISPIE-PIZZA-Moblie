
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

    val categories = listOf(
        "All",
        "Beef",
        "Chicken",
        "Veggie",
        "Special"
    )

    val visiblePizzas =
        if (category == "All") {
            PizzaData.pizzas
        } else {
            PizzaData.pizzas.filter {
                it.category == category
            }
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

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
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

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(visiblePizzas) { pizza ->

                    PizzaCard(pizza) {
                        onPizzaClick(pizza.id)
                    }
                }
            }
        }
    }
}
