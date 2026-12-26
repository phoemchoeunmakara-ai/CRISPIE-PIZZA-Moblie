
package com.example.crispie_pizza_moblie.data

import androidx.compose.runtime.mutableStateListOf
import com.example.crispie_pizza_moblie.models.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class PizzaOrder(
    val orderNumber: String,
    val items: List<CartItem>,
    val total: Double,
    val status: String = "Preparing"
)

object OrderData {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val orders = mutableStateListOf<PizzaOrder>()

    fun placeOrder(
        onSuccess: (PizzaOrder) -> Unit,
        onError: (String) -> Unit
    ) {
        if (CartData.items.isEmpty()) {
            onError("Your cart is empty.")
            return
        }

        val user = auth.currentUser

        if (user == null) {
            onError("Please log in before placing an order.")
            return
        }

        val orderNumber = "CP${System.currentTimeMillis().toString().takeLast(6)}"

        val cartItems = CartData.items.toList()
        val subtotal = CartData.subtotal()
        val deliveryFee = CartData.deliveryFee()
        val total = CartData.total()

        val order = PizzaOrder(
            orderNumber = orderNumber,
            items = cartItems,
            total = total
        )

        val itemsForFirestore = cartItems.map { item ->
            mapOf(
                "pizzaId" to item.pizza.id,
                "pizzaName" to item.pizza.name,
                "description" to item.pizza.description,
                "imageUrl" to item.pizza.imageUrl,
                "category" to item.pizza.category,
                "size" to item.size,
                "crust" to item.crust,
                "toppings" to item.toppings,
                "quantity" to item.quantity,
                "unitPrice" to item.unitPrice,
                "itemTotal" to item.total
            )
        }

        val orderData = hashMapOf(
            "orderNumber" to orderNumber,
            "userId" to user.uid,
            "customerEmail" to (user.email ?: ""),
            "items" to itemsForFirestore,
            "subtotal" to subtotal,
            "deliveryFee" to deliveryFee,
            "total" to total,
            "status" to "Preparing",
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("orders")
            .document(orderNumber)
            .set(orderData)
            .addOnSuccessListener {
                orders.add(0, order)
                CartData.clear()
                onSuccess(order)
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage
                        ?: "Failed to place order. Please try again."
                )
            }
    }
}
