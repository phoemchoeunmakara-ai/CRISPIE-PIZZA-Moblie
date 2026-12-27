package com.example.crispie_pizza_moblie.models

data class CartItem(
    val pizza: Pizza,
    val size: String = "Medium",
    val crust: String = "Regular",
    val toppings: List<String> = emptyList(),
    val quantity: Int = 1,
    val unitPrice: Double = pizza.price
) {
    val total: Double
        get() = unitPrice * quantity
}