
package com.example.crispie_pizza_moblie.data

import androidx.compose.runtime.mutableStateListOf
import com.example.crispie_pizza_moblie.models.CartItem

object CartData {

    val items = mutableStateListOf<CartItem>()

    fun add(item: CartItem) {
        val index = items.indexOfFirst {
            it.pizza.id == item.pizza.id &&
                    it.size == item.size &&
                    it.crust == item.crust &&
                    it.toppings == item.toppings
        }

        if (index >= 0) {
            items[index] = items[index].copy(
                quantity = items[index].quantity + item.quantity
            )
        } else {
            items.add(item)
        }
    }

    fun increase(index: Int) {
        if (index in items.indices) {
            items[index] = items[index].copy(
                quantity = items[index].quantity + 1
            )
        }
    }

    fun decrease(index: Int) {
        if (index in items.indices) {
            val item = items[index]

            if (item.quantity <= 1) {
                items.removeAt(index)
            } else {
                items[index] = item.copy(
                    quantity = item.quantity - 1
                )
            }
        }
    }

    fun remove(index: Int) {
        if (index in items.indices) {
            items.removeAt(index)
        }
    }

    fun clear() {
        items.clear()
    }

    fun subtotal(): Double {
        return items.sumOf { it.total }
    }

    fun deliveryFee(): Double {
        return if (items.isEmpty()) 0.0 else 2.0
    }

    fun total(): Double {
        return subtotal() + deliveryFee()
    }
}
