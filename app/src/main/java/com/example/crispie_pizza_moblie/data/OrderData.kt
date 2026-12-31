
package com.example.crispie_pizza_moblie.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.example.crispie_pizza_moblie.models.CartItem
import com.example.crispie_pizza_moblie.models.Pizza
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

data class PizzaOrder(
    val orderNumber: String,
    val items: List<CartItem>,
    val total: Double,
    val status: String = "Preparing",
    val userId: String = "",
    val customerEmail: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val createdAt: Long? = null
)

object OrderData {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val orders = mutableStateListOf<PizzaOrder>()

    var latestPlacedOrder = mutableStateOf<PizzaOrder?>(null)
        private set

    // PLACE ORDER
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

        val orderNumber = "CP${System.currentTimeMillis()}"
        val cartItems = CartData.items.toList()

        val subtotal = CartData.subtotal()
        val deliveryFee = CartData.deliveryFee()
        val total = CartData.total()

        val order = PizzaOrder(
            orderNumber = orderNumber,
            items = cartItems,
            total = total,
            status = "Preparing",
            userId = user.uid,
            customerEmail = user.email ?: ""
        )

        val itemsForFirestore = cartItems.map { item ->
            mapOf(
                "pizzaId" to item.pizza.id,
                "pizzaName" to item.pizza.name,
                "description" to item.pizza.description,
                "price" to item.pizza.price,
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

        val orderData = hashMapOf(
            "orderNumber" to orderNumber,
            "userId" to user.uid,
            "customerEmail" to (user.email ?: ""),
            "customerName" to "",
            "customerPhone" to "",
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
                latestPlacedOrder.value = order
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

    // LISTEN TO ALL CUSTOMER ORDERS (ADMIN)
    fun listenAllOrders(
        onError: (String) -> Unit = {}
    ): ListenerRegistration {

        return db.collection("orders")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(
                        error.localizedMessage
                            ?: "Failed to load orders."
                    )
                    return@addSnapshotListener
                }

                if (snapshot == null) return@addSnapshotListener

                val loadedOrders = snapshot.documents.mapNotNull { document ->

                    val rawItems =
                        document.get("items") as? List<*>
                            ?: emptyList<Any>()

                    val cartItems = rawItems.mapNotNull { rawItem ->

                        val item = rawItem as? Map<*, *>
                            ?: return@mapNotNull null

                        val pizzaId =
                            (item["pizzaId"] as? Number)?.toInt()
                                ?: return@mapNotNull null

                        val pizzaName =
                            item["pizzaName"] as? String ?: "Pizza"

                        val pizza = Pizza(
                            id = pizzaId,
                            name = pizzaName,
                            description =
                                item["description"] as? String ?: "",
                            price =
                                (item["price"] as? Number)?.toDouble() ?: 0.0,
                            category =
                                item["category"] as? String ?: "Classic",
                            imageUrl =
                                item["imageUrl"] as? String ?: "",
                            emoji =
                                item["emoji"] as? String ?: "🍕"
                        )

                        CartItem(
                            pizza = pizza,
                            size = item["size"] as? String ?: "Medium",
                            crust = item["crust"] as? String ?: "Regular",
                            toppings =
                                (item["toppings"] as? List<*>)
                                    ?.filterIsInstance<String>()
                                    ?: emptyList(),
                            quantity =
                                (item["quantity"] as? Number)?.toInt() ?: 1,
                            unitPrice =
                                (item["unitPrice"] as? Number)?.toDouble()
                                    ?: pizza.price
                        )
                    }

                    val createdAtMillis =
                        document.getTimestamp("createdAt")
                            ?.toDate()
                            ?.time

                    PizzaOrder(
                        orderNumber =
                            document.getString("orderNumber") ?: document.id,
                        items = cartItems,
                        total =
                            (document.get("total") as? Number)?.toDouble()
                                ?: 0.0,
                        status =
                            document.getString("status") ?: "Preparing",
                        userId =
                            document.getString("userId") ?: "",
                        customerEmail =
                            document.getString("customerEmail") ?: "",
                        customerName =
                            document.getString("customerName") ?: "",
                        customerPhone =
                            document.getString("customerPhone") ?: "",
                        createdAt = createdAtMillis
                    )
                }

                orders.clear()
                orders.addAll(loadedOrders)
            }
    }

    // ACCEPT OR CANCEL ORDER (ADMIN)
    fun updateOrderStatus(
        orderNumber: String,
        newStatus: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val allowedStatuses = listOf(
            "Accepted",
            "Cancelled"
        )

        if (newStatus !in allowedStatuses) {
            onError("Invalid order status.")
            return
        }

        db.collection("orders")
            .document(orderNumber)
            .update("status", newStatus)
            .addOnSuccessListener {

                val index = orders.indexOfFirst {
                    it.orderNumber == orderNumber
                }

                if (index >= 0) {
                    orders[index] =
                        orders[index].copy(status = newStatus)
                }

                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage
                        ?: "Failed to update order."
                )
            }
    }
}
