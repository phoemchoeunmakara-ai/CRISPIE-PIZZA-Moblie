
package com.example.crispie_pizza_moblie.models

data class Pizza(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val imageUrl: String = "",
    val available: Boolean = true,
    val emoji: String = "🍕"
)
