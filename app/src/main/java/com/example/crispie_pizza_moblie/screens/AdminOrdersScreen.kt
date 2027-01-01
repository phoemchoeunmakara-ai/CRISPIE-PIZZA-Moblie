
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

private val OrdersRed = Color(0xFF8F1018)
private val OrdersOrange = Color(0xFFE9430A)
private val OrdersCream = Color(0xFFFFF3DE)
private val OrdersMuted = Color(0xFF81736D)

@Composable
fun AdminOrdersScreen(
    onBack: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }

    var orders by remember {
        mutableStateOf<List<DocumentSnapshot>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var updatingOrder by remember { mutableStateOf<String?>(null) }
    var actionMessage by remember { mutableStateOf<String?>(null) }

    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val expandedOrders = remember {
        mutableStateMapOf<String, Boolean>()
    }

    DisposableEffect(Unit) {
        val registration: ListenerRegistration =
            db.collection("orders")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        errorMessage = error.localizedMessage
                            ?: "Unable to load orders."
                        loading = false
                    } else if (snapshot != null) {
                        orders = snapshot.documents.sortedByDescending {
                            it.getTimestamp("createdAt")
                                ?.toDate()?.time ?: 0L
                        }
                        errorMessage = null
                        loading = false
                    }
                }

        onDispose {
            registration.remove()
        }
    }

    val filteredOrders = orders.filter { order ->
        val status = order.getString("status") ?: "Unknown"
        val orderNumber = order.getString("orderNumber") ?: order.id
        val email = order.getString("customerEmail") ?: ""

        val matchesSearch =
            orderNumber.contains(searchText, ignoreCase = true) ||
                    email.contains(searchText, ignoreCase = true) ||
                    order.id.contains(searchText, ignoreCase = true)

        val matchesFilter =
            selectedFilter == "All" || status == selectedFilter

        matchesSearch && matchesFilter
    }

    fun updateStatus(orderId: String, status: String) {
        if (updatingOrder != null) return

        updatingOrder = orderId
        actionMessage = null

        db.collection("orders")
            .document(orderId)
            .update("status", status)
            .addOnSuccessListener {
                actionMessage = "Order updated to $status."
                updatingOrder = null
            }
            .addOnFailureListener { exception ->
                actionMessage = exception.localizedMessage
                    ?: "Unable to update order."
                updatingOrder = null
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrdersCream)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 32.dp,
                bottom = 12.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = OrdersRed
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Orders Details",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrdersRed
                )
                Text(
                    "Manage orders from all customers",
                    fontSize = 12.sp,
                    color = OrdersMuted
                )
            }

            Icon(
                Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = OrdersOrange,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search order number or email") },
            shape = RoundedCornerShape(13.dp)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Filter by status",
            fontSize = 13.sp,
            color = OrdersMuted,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(7.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "All",
                "Preparing",
                "Accepted",
                "Completed",
                "Cancelled"
            ).forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(filter, fontSize = 10.sp)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OrdersRed,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "${filteredOrders.size} orders",
            color = OrdersRed,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        actionMessage?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, color = OrdersRed, fontSize = 12.sp)
        }

        errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = OrdersRed, fontSize = 13.sp)
        }

        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = OrdersOrange)
                }
            }

            filteredOrders.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (orders.isEmpty()) "No customer orders yet."
                        else "No matching orders found.",
                        color = OrdersMuted
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredOrders,
                        key = { it.id }
                    ) { document ->

                        val orderId = document.id
                        val status =
                            document.getString("status") ?: "Unknown"
                        val orderNumber =
                            document.getString("orderNumber") ?: orderId
                        val email =
                            document.getString("customerEmail")
                                ?: "No customer email"
                        val total =
                            (document.get("total") as? Number)
                                ?.toDouble() ?: 0.0
                        val orderItems =
                            document.get("items") as? List<*>
                                ?: emptyList<Any>()

                        val expanded =
                            expandedOrders[orderId] == true
                        val isUpdating = updatingOrder == orderId

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(17.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(15.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            "Order #$orderNumber",
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF30231F),
                                            fontSize = 15.sp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            email,
                                            color = OrdersMuted,
                                            fontSize = 11.sp
                                        )
                                    }

                                    OrderStatusBadge(status)
                                }

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    "Total: ${
                                        String.format(
                                            Locale.US,
                                            "$%.2f",
                                            total
                                        )
                                    }",
                                    color = OrdersOrange,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedButton(
                                    onClick = {
                                        expandedOrders[orderId] = !expanded
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        if (expanded)
                                            Icons.Default.ExpandLess
                                        else
                                            Icons.Default.ExpandMore,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (expanded) "Hide details"
                                        else "View order details"
                                    )
                                }

                                if (expanded) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )

                                    Text(
                                        "ORDER ITEMS",
                                        color = OrdersRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )

                                    if (orderItems.isEmpty()) {
                                        Text(
                                            "No item details found.",
                                            color = OrdersMuted,
                                            fontSize = 12.sp
                                        )
                                    }

                                    orderItems.forEachIndexed { index, item ->
                                        val map = item as? Map<*, *>

                                        if (map != null) {
                                            val name =
                                                map["pizzaName"]?.toString()
                                                    ?: "Pizza"
                                            val size =
                                                map["size"]?.toString()
                                                    ?: "Medium"
                                            val crust =
                                                map["crust"]?.toString()
                                                    ?: "Regular"
                                            val quantity =
                                                (map["quantity"] as? Number)
                                                    ?.toInt() ?: 1
                                            val itemTotal =
                                                (map["itemTotal"] as? Number)
                                                    ?.toDouble() ?: 0.0
                                            val toppings =
                                                (map["toppings"] as? List<*>)
                                                    ?.joinToString(", ")
                                                    ?.ifBlank { "None" }
                                                    ?: "None"

                                            Column(
                                                modifier = Modifier.padding(
                                                    vertical = 8.dp
                                                )
                                            ) {
                                                Text(
                                                    "${index + 1}. $name",
                                                    color = Color(0xFF30231F),
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    "Size: $size | Crust: $crust",
                                                    color = OrdersMuted,
                                                    fontSize = 12.sp
                                                )
                                                Text(
                                                    "Toppings: $toppings",
                                                    color = OrdersMuted,
                                                    fontSize = 12.sp
                                                )
                                                Text(
                                                    "Quantity: $quantity",
                                                    color = OrdersMuted,
                                                    fontSize = 12.sp
                                                )
                                                Text(
                                                    "Item total: ${
                                                        String.format(
                                                            Locale.US,
                                                            "$%.2f",
                                                            itemTotal
                                                        )
                                                    }",
                                                    color = OrdersOrange,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            HorizontalDivider(
                                                color = OrdersCream
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                if (status != "Completed" &&
                                    status != "Cancelled"
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement =
                                            Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (status == "Preparing") {
                                            Button(
                                                onClick = {
                                                    updateStatus(
                                                        orderId,
                                                        "Accepted"
                                                    )
                                                },
                                                enabled = !isUpdating &&
                                                        updatingOrder == null,
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor =
                                                        Color(0xFF39845A)
                                                )
                                            ) {
                                                Text("Accept")
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                updateStatus(
                                                    orderId,
                                                    "Completed"
                                                )
                                            },
                                            enabled = !isUpdating &&
                                                    updatingOrder == null,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = OrdersOrange
                                            )
                                        ) {
                                            Text(
                                                if (isUpdating) "Updating..."
                                                else "Complete"
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                updateStatus(
                                                    orderId,
                                                    "Cancelled"
                                                )
                                            },
                                            enabled = !isUpdating &&
                                                    updatingOrder == null,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = OrdersRed
                                            )
                                        ) {
                                            Text("Cancel")
                                        }
                                    }
                                } else {
                                    Text(
                                        "This order is $status.",
                                        color = OrdersMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderStatusBadge(status: String) {
    val color = when (status) {
        "Preparing" -> Color(0xFFB66A12)
        "Accepted" -> Color(0xFF39845A)
        "Completed" -> Color(0xFF26734D)
        "Cancelled" -> OrdersRed
        else -> OrdersMuted
    }

    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = status,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 6.dp
            )
        )
    }
}
