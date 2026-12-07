
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crispie_pizza_moblie.components.CustomButton
import com.example.crispie_pizza_moblie.data.CartData
import com.example.crispie_pizza_moblie.models.CartItem
import com.example.crispie_pizza_moblie.models.Pizza
import com.example.crispie_pizza_moblie.ui.theme.DarkRed

@Composable
fun CustomizeScreen(
    pizza: Pizza,
    onBack: () -> Unit,
    onAdded: () -> Unit
) {
    var size by remember { mutableStateOf("Medium") }
    var crust by remember { mutableStateOf("Regular") }
    var quantity by remember { mutableIntStateOf(1) }

    val selected = remember {
        mutableStateListOf<String>()
    }

    val toppings = listOf(
        "Extra Cheese" to 1.50,
        "Mushrooms" to 1.00,
        "Pepperoni" to 1.50,
        "Onions" to 0.75,
        "Black Olives" to 0.75
    )

    val sizeExtra = when (size) {
        "Small" -> -2.0
        "Large" -> 3.0
        else -> 0.0
    }

    val toppingExtra = toppings
        .filter { it.first in selected }
        .sumOf { it.second }

    val unitPrice = (pizza.price + sizeExtra + toppingExtra)
        .coerceAtLeast(0.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Text(pizza.emoji, fontSize = 64.sp)

        Text(
            text = pizza.name,
            fontSize = 25.sp,
            color = DarkRed
        )

        Text(pizza.description)

        Spacer(Modifier.height(18.dp))

        Text("Choose Size", fontSize = 18.sp)

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Small", "Medium", "Large").forEach {
                FilterChip(
                    selected = size == it,
                    onClick = { size = it },
                    label = { Text(it) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("Choose Crust", fontSize = 18.sp)

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Thin", "Regular", "Thick").forEach {
                FilterChip(
                    selected = crust == it,
                    onClick = { crust = it },
                    label = { Text(it) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("Extra Toppings", fontSize = 18.sp)

        toppings.forEach { (name, price) ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = name in selected,
                    onCheckedChange = { checked ->
                        if (checked) {
                            selected.add(name)
                        } else {
                            selected.remove(name)
                        }
                    }
                )

                Text("$name (+$${"%.2f".format(price)})")
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quantity")

            Spacer(Modifier.width(12.dp))

            TextButton(
                onClick = {
                    if (quantity > 1) quantity--
                }
            ) {
                Text("−")
            }

            Text("$quantity")

            TextButton(
                onClick = { quantity++ }
            ) {
                Text("+")
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "Total: $${"%.2f".format(unitPrice * quantity)}",
            fontSize = 20.sp,
            color = DarkRed
        )

        CustomButton(
            text = "Add to Cart",
            onClick = {
                CartData.add(
                    CartItem(
                        pizza = pizza,
                        size = size,
                        crust = crust,
                        toppings = selected.toList(),
                        quantity = quantity,
                        unitPrice = unitPrice
                    )
                )

                onAdded()
            }
        )
    }
}
