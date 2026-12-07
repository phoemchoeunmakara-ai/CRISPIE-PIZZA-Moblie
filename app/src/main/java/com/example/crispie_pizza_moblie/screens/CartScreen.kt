
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.components.CustomButton
import com.example.crispie_pizza_moblie.data.CartData
import com.example.crispie_pizza_moblie.data.OrderData
import com.example.crispie_pizza_moblie.ui.theme.DarkRed

@Composable
fun CartScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    AppScaffold(
        selectedRoute = "cart",
        onNavigate = onNavigate
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            TextButton(onClick = onBack) {
                Text("← Back")
            }

            Text(
                text = "My Cart",
                fontSize = 26.sp,
                color = DarkRed
            )

            if (CartData.items.isEmpty()) {

                Spacer(Modifier.height(30.dp))

                Text("Your cart is empty.")

                TextButton(
                    onClick = { onNavigate("menu") }
                ) {
                    Text("Browse Menu")
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    itemsIndexed(CartData.items) { index, item ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {

                                Text(
                                    text = "${item.pizza.emoji} ${item.pizza.name}",
                                    fontSize = 17.sp
                                )

                                Text("${item.size} • ${item.crust} crust")

                                if (item.toppings.isNotEmpty()) {
                                    Text(
                                        "Toppings: ${item.toppings.joinToString()}"
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = "\$${"%.2f".format(item.total)}",
                                        modifier = Modifier.weight(1f)
                                    )

                                    TextButton(
                                        onClick = {
                                            CartData.decrease(index)
                                        }
                                    ) {
                                        Text("−")
                                    }

                                    Text("${item.quantity}")

                                    TextButton(
                                        onClick = {
                                            CartData.increase(index)
                                        }
                                    ) {
                                        Text("+")
                                    }

                                    TextButton(
                                        onClick = {
                                            CartData.remove(index)
                                        }
                                    ) {
                                        Text("Remove")
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                SummaryRow(
                    label = "Subtotal",
                    amount = CartData.subtotal()
                )

                SummaryRow(
                    label = "Delivery Fee",
                    amount = CartData.deliveryFee()
                )

                SummaryRow(
                    label = "Total",
                    amount = CartData.total(),
                    bold = true
                )

                Spacer(Modifier.height(12.dp))

                CustomButton(
                    text = "Place Order",
                    onClick = {
                        OrderData.placeOrder()
                    }
                )

                Text(
                    text = "Demo only: orders are saved during this app session.",
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    amount: Double,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = label,
            fontSize = if (bold) 18.sp else 14.sp
        )

        Text(
            text = "\$${"%.2f".format(amount)}",
            fontSize = if (bold) 18.sp else 14.sp,
            color = DarkRed
        )
    }
}
