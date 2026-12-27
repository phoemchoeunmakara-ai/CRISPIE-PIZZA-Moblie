
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

private val OrdersCream = Color(0xFFFFF8F0)
private val OrdersRed = Color(0xFF8F1020)
private val OrdersOrange = Color(0xFFE85D24)

@Composable
fun MyOrdersScreen(
    onBack: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val uid = auth.currentUser?.uid

    val orders = remember {
        mutableStateListOf<Map<String, Any>>()
    }

    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(uid) {
        var registration: ListenerRegistration? = null

        if (uid != null) {
            registration = db.collection("orders")
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        errorMessage = error.localizedMessage
                            ?: "Could not load your orders."
                        loading = false
                    } else {
                        orders.clear()

                        snapshot?.documents
                            ?.sortedByDescending {
                                it.getTimestamp("createdAt")
                                    ?: Timestamp(0, 0)
                            }
                            ?.forEach { document ->
                                document.data?.let {
                                    orders.add(it)
                                }
                            }

                        loading = false
                        errorMessage = null
                    }
                }
        } else {
            loading = false
            errorMessage = "Please log in to view your orders."
        }

        onDispose {
            registration?.remove()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrdersCream)
            .padding(16.dp)
    ) {

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = OrdersRed
                )
            }

            Column {
                Text(
                    "My Orders",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrdersRed
                )

                Text(
                    "Track your pizza orders",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = OrdersRed)
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            errorMessage ?: "Something went wrong.",
                            color = OrdersRed
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                errorMessage = "Please go back and reopen My Orders."
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrdersRed
                            )
                        ) {
                            Text("OK")
                        }
                    }
                }
            }

            orders.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🍕", fontSize = 55.sp)

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "No orders yet",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = OrdersRed
                        )

                        Text(
                            "Your placed orders will appear here.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = orders,
                        key = { it["orderNumber"]?.toString() ?: it.hashCode().toString() }
                    ) { order ->
                        OrderCard(order = order)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Map<String, Any>) {

    val orderNumber = order["orderNumber"] as? String ?: "Unknown"
    val status = order["status"] as? String ?: "Preparing"
    val total = (order["total"] as? Number)?.toDouble() ?: 0.0
    val items = order["items"] as? List<*> ?: emptyList<Any>()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // Order header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Order #$orderNumber",
                        color = OrdersRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        "CRISPIE PIZZA",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                Surface(
                    color = Color(0xFFFFE5D6),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        status,
                        color = OrdersRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 7.dp
                        )
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = Color(0xFFEEEEEE)
            )

            // Ordered pizzas
            items.forEach { item ->

                val details = item as? Map<*, *>

                if (details != null) {
                    val name = details["pizzaName"] as? String ?: "Pizza"
                    val size = details["size"] as? String ?: ""
                    val crust = details["crust"] as? String ?: ""
                    val quantity =
                        (details["quantity"] as? Number)?.toInt() ?: 1
                    val itemTotal =
                        (details["itemTotal"] as? Number)?.toDouble() ?: 0.0

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "$name  x$quantity",
                                fontWeight = FontWeight.SemiBold,
                                color = Color.DarkGray
                            )

                            Text(
                                "$size • $crust",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Text(
                            "$" + String.format(
                                Locale.US,
                                "%.2f",
                                itemTotal
                            ),
                            color = OrdersRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = Color(0xFFEEEEEE)
            )

            // Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Total",
                    fontWeight = FontWeight.Bold,
                    color = OrdersRed
                )

                Text(
                    "$" + String.format(
                        Locale.US,
                        "%.2f",
                        total
                    ),
                    fontWeight = FontWeight.Bold,
                    color = OrdersRed,
                    fontSize = 18.sp
                )
            }
        }
    }
}
