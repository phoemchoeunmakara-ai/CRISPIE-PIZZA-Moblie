
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

private val AdminOrdersCream = Color(0xFFFFF3DE)
private val AdminOrdersOrange = Color(0xFFE9430A)
private val AdminOrdersRed = Color(0xFF8F1018)
private val AdminOrdersDark = Color(0xFF30231F)
private val AdminOrdersMuted = Color(0xFF81736D)

private data class AdminOrderItem(
    val pizzaName: String,
    val size: String,
    val crust: String,
    val toppings: List<String>,
    val quantity: Int,
    val itemTotal: Double
)

private data class AdminOrder(
    val id: String,
    val orderNumber: String,
    val userId: String,
    val customerEmail: String,
    val status: String,
    val total: Double,
    val items: List<AdminOrderItem>
)

@Composable
fun AdminOrdersScreen(
    onBack: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }

    var orders by remember { mutableStateOf<List<AdminOrder>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var updatingOrderId by remember { mutableStateOf<String?>(null) }
    var selectedOrder by remember { mutableStateOf<AdminOrder?>(null) }

    DisposableEffect(Unit) {
        val registration: ListenerRegistration =
            db.collection("orders")
                .addSnapshotListener { snapshot, exception ->

                    if (exception != null) {
                        error = exception.localizedMessage
                            ?: "Unable to load orders."
                        loading = false
                    } else if (snapshot != null) {

                        orders = snapshot.documents.map { document ->

                            val rawItems =
                                document.get("items") as? List<*>
                                    ?: emptyList<Any>()

                            val parsedItems = rawItems.mapNotNull { raw ->
                                val item = raw as? Map<*, *> ?: return@mapNotNull null

                                AdminOrderItem(
                                    pizzaName = item["pizzaName"] as? String
                                        ?: "Unknown pizza",
                                    size = item["size"] as? String
                                        ?: "Medium",
                                    crust = item["crust"] as? String
                                        ?: "Regular",
                                    toppings = (item["toppings"] as? List<*>)
                                        ?.mapNotNull { it as? String }
                                        ?: emptyList(),
                                    quantity = (item["quantity"] as? Number)
                                        ?.toInt() ?: 1,
                                    itemTotal = (item["itemTotal"] as? Number)
                                        ?.toDouble() ?: 0.0
                                )
                            }

                            AdminOrder(
                                id = document.id,
                                orderNumber = document.getString("orderNumber")
                                    ?: document.id,
                                userId = document.getString("userId") ?: "",
                                customerEmail = document.getString("customerEmail")
                                    ?: "No email provided",
                                status = document.getString("status")
                                    ?: "Preparing",
                                total = (document.get("total") as? Number)
                                    ?.toDouble() ?: 0.0,
                                items = parsedItems
                            )
                        }.sortedByDescending { it.id }

                        error = null
                        loading = false
                    }
                }

        onDispose {
            registration.remove()
        }
    }

    fun updateOrderStatus(order: AdminOrder, newStatus: String) {
        if (updatingOrderId != null) return

        updatingOrderId = order.id
        actionMessage = null

        db.collection("orders")
            .document(order.id)
            .update("status", newStatus)
            .addOnSuccessListener {
                updatingOrderId = null
                actionMessage =
                    "Order ${order.orderNumber} updated to $newStatus."
            }
            .addOnFailureListener { exception ->
                updatingOrderId = null
                actionMessage = exception.localizedMessage
                    ?: "Could not update order. Please try again."
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminOrdersCream)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = AdminOrdersRed
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "CUSTOMER ORDERS",
                    color = AdminOrdersOrange,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Manage all incoming orders",
                    color = AdminOrdersMuted,
                    fontSize = 12.sp
                )
            }

            Icon(
                Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = AdminOrdersRed,
                modifier = Modifier.size(27.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "All orders (${orders.size})",
                color = AdminOrdersDark,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(21.dp),
                    color = AdminOrdersOrange,
                    strokeWidth = 2.dp
                )
            }
        }

        if (error != null) {
            Text(
                text = error!!,
                color = AdminOrdersRed,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        if (actionMessage != null) {
            Text(
                text = actionMessage!!,
                color = AdminOrdersRed,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AdminOrdersOrange)
                }
            }

            orders.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🍕", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No orders yet",
                            color = AdminOrdersDark,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Customer orders will appear here.",
                            color = AdminOrdersMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    items(orders, key = { it.id }) { order ->

                        AdminOrderCard(
                            order = order,
                            isUpdating = updatingOrderId == order.id,
                            onViewDetails = {
                                selectedOrder = order
                            },
                            onAccept = {
                                updateOrderStatus(order, "Accepted")
                            },
                            onCancel = {
                                updateOrderStatus(order, "Cancelled")
                            }
                        )
                    }
                }
            }
        }
    }

    selectedOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { selectedOrder = null },
            title = {
                Text(
                    "Order ${order.orderNumber}",
                    color = AdminOrdersRed,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 430.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("Customer: ${order.customerEmail}")
                    Text("User ID: ${order.userId}")
                    Text("Status: ${order.status}")
                    HorizontalDivider()

                    Text(
                        "ORDER ITEMS",
                        fontWeight = FontWeight.Bold,
                        color = AdminOrdersOrange
                    )

                    order.items.forEachIndexed { index, item ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "${index + 1}. ${item.pizzaName}",
                                fontWeight = FontWeight.Bold
                            )
                            Text("Size: ${item.size}")
                            Text("Crust: ${item.crust}")
                            Text(
                                "Toppings: ${
                                    if (item.toppings.isEmpty()) "None"
                                    else item.toppings.joinToString(", ")
                                }"
                            )
                            Text("Quantity: ${item.quantity}")
                            Text(
                                "Item total: ${
                                    String.format(Locale.US, "$%.2f", item.itemTotal)
                                }"
                            )
                        }
                        HorizontalDivider()
                    }

                    Text(
                        "TOTAL: ${String.format(Locale.US, "$%.2f", order.total)}",
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminOrdersRed,
                        fontSize = 17.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedOrder = null }) {
                    Text("Close", color = AdminOrdersRed)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun AdminOrderCard(
    order: AdminOrder,
    isUpdating: Boolean,
    onViewDetails: () -> Unit,
    onAccept: () -> Unit,
    onCancel: () -> Unit
) {
    val statusColor = when (order.status) {
        "Accepted" -> Color(0xFF39845A)
        "Cancelled" -> Color(0xFFB3261E)
        "Completed" -> Color(0xFF39845A)
        "Ready" -> Color(0xFFB66A12)
        else -> AdminOrdersOrange
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Order #${order.orderNumber}",
                    color = AdminOrdersDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        order.status,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Text(
                "Customer: ${order.customerEmail}",
                color = AdminOrdersMuted,
                fontSize = 12.sp
            )

            Text(
                "${order.items.size} item type(s)",
                color = AdminOrdersDark,
                fontSize = 13.sp
            )

            order.items.forEach { item ->
                Text(
                    "🍕 ${item.pizzaName}  × ${item.quantity}",
                    color = AdminOrdersDark,
                    fontSize = 13.sp
                )
            }

            Text(
                "Total: ${String.format(Locale.US, "$%.2f", order.total)}",
                color = AdminOrdersRed,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            OutlinedButton(
                onClick = onViewDetails,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    Icons.Default.ReceiptLong,
                    contentDescription = null
                )
                Spacer(Modifier.width(7.dp))
                Text("View order details")
            }

            if (order.status == "Preparing") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Button(
                        onClick = onAccept,
                        enabled = !isUpdating,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF39845A)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Accept")
                        }
                    }

                    OutlinedButton(
                        onClick = onCancel,
                        enabled = !isUpdating,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AdminOrdersRed
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Cancel,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Cancel")
                    }
                }
            } else {
                Text(
                    if (order.status == "Accepted")
                        "This order has been accepted."
                    else if (order.status == "Cancelled")
                        "This order has been cancelled."
                    else
                        "Current status: ${order.status}",
                    color = AdminOrdersMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
