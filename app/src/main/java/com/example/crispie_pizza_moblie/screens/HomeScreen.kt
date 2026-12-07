
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.components.PizzaCard
import com.example.crispie_pizza_moblie.data.PizzaData
import com.example.crispie_pizza_moblie.ui.theme.*

@Composable
fun HomeScreen(
    onMenu: () -> Unit,
    onPizzaClick: (Int) -> Unit,
    onNavigate: (String) -> Unit
) {

    AppScaffold(
        selectedRoute = "home",
        onNavigate = onNavigate
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(18.dp)
        ) {

            Text(
                text = "Hello, Pizza Lover! 👋",
                fontSize = 24.sp,
                color = DarkRed
            )

            Text(
                text = "What would you like to eat today?",
                color = TextDark
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = DarkRed
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {

                    Text(
                        text = "HOT & FRESH",
                        color = SoftPeach
                    )

                    Text(
                        text = "Delicious Pizza\nFor Everyone",
                        color = White,
                        fontSize = 25.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onMenu,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrangeRed
                        )
                    ) {
                        Text("Order Now")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Popular Pizzas",
                    fontSize = 20.sp,
                    color = DarkRed
                )

                TextButton(onClick = onMenu) {
                    Text("See all")
                }
            }

            PizzaData.pizzas.take(3).forEach { pizza ->

                PizzaCard(pizza) {
                    onPizzaClick(pizza.id)
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
