
package com.example.crispie_pizza_moblie.data

import androidx.compose.runtime.mutableStateListOf
import com.example.crispie_pizza_moblie.models.CartItem

data class PizzaOrder(
    val orderNumber: String,
    val items: List<CartItem>,
    val total: Double,
    val status: String = "Preparing"
)

object OrderData {

    val orders = mutableStateListOf<PizzaOrder>()

    fun placeOrder(): PizzaOrder? {

        if (CartData.items.isEmpty()) {
            return null
        }

        val order = PizzaOrder(
            orderNumber = "CP${System.currentTimeMillis().toString().takeLast(6)}",
            items = CartData.items.toList(),
            total = CartData.total()
        )

        orders.add(0, order)

        CartData.clear()

        return order
    }
}
