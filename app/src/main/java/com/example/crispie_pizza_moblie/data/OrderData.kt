
package com.example.crispie_pizza_moblie.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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

    // Store orders during the current app session
    val orders = mutableStateListOf<PizzaOrder>()

    // Remember the latest successfully placed order
    var latestPlacedOrder = mutableStateOf<PizzaOrder?>(null)
        private set

    // PLACE ORDER
    fun placeOrder(
        onSuccess: (PizzaOrder) -> Unit,
        onError: (String) -> Unit
    ) {

        // CHECK EMPTY CART
        if (CartData.items.isEmpty()) {
            onError("Your cart is empty.")
            return
        }

        // CHECK USER LOGIN
        val user = auth.currentUser

        if (user == null) {
            onError("Please log in before placing an order.")
            return
        }

        // CREATE ORDER NUMBER
        val orderNumber =
            "CP${System.currentTimeMillis().toString().takeLast(6)}"

        // GET CART DATA
        val cartItems = CartData.items.toList()

        val subtotal = CartData.subtotal()
        val deliveryFee = CartData.deliveryFee()
        val total = CartData.total()

        // CREATE LOCAL ORDER
        val order = PizzaOrder(
            orderNumber = orderNumber,
            items = cartItems,
            total = total,
            status = "Preparing"
        )

        // CONVERT PIZZA ITEMS TO FIRESTORE FORMAT
        val itemsForFirestore = cartItems.map { item ->

            mapOf(
                "pizzaId" to item.pizza.id,
                "pizzaName" to item.pizza.name,
                "description" to item.pizza.description,
                "imageUrl" to item.pizza.imageUrl,
                "category" to item.pizza.category,
                "emoji" to item.pizza.emoji,
                "size" to item.size,
                "crust" to item.crust,
                "toppings" to item.toppings,
                "quantity" to item.quantity,
                "unitPrice" to item.unitPrice,
                "itemTotal" to item.total
            )
        }

        // CREATE FIRESTORE ORDER DOCUMENT
        val orderData = hashMapOf(
            "orderNumber" to orderNumber,
            "userId" to user.uid,
            "customerEmail" to (user.email ?: ""),
            "items" to itemsForFirestore,
            "subtotal" to subtotal,
            "deliveryFee" to deliveryFee,
            "total" to total,

            // Must match your Firestore security rules
            "status" to "Preparing",

            "createdAt" to FieldValue.serverTimestamp()
        )

        // SAVE TO FIRESTORE
        db.collection("orders")
            .document(orderNumber)
            .set(orderData)

            .addOnSuccessListener {

                // UPDATE LOCAL ORDER LIST
                orders.add(0, order)

                // SAVE LATEST ORDER
                latestPlacedOrder.value = order

                // CLEAR CART AFTER SUCCESS
                CartData.clear()

                // NOTIFY CART SCREEN
                onSuccess(order)
            }

            .addOnFailureListener { exception ->

                // KEEP CART IF ORDER FAILS
                onError(
                    exception.localizedMessage
                        ?: "Failed to place order. Please try again."
                )
            }
    }
}
