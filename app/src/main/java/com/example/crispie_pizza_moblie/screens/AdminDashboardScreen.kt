
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

private val PizzaOrange = Color(0xFFE9430A)
private val PizzaCream = Color(0xFFFFF3DE)
private val PizzaDarkRed = Color(0xFF8F1018)
private val PizzaDark = Color(0xFF30231F)
private val PizzaMuted = Color(0xFF81736D)

@Composable
fun AdminDashboardScreen(
    onManageOrders: () -> Unit,
    onManageMenu: () -> Unit,
    onLogout: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }

    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var actionMessage by remember { mutableStateOf<String?>(null) }

    var totalOrders by remember { mutableIntStateOf(0) }
    var preparing by remember { mutableIntStateOf(0) }
    var accepted by remember { mutableIntStateOf(0) }
    var completed by remember { mutableIntStateOf(0) }
    var cancelled by remember { mutableIntStateOf(0) }
    var revenue by remember { mutableDoubleStateOf(0.0) }

    var orderDocuments by remember {
        mutableStateOf<List<com.google.firebase.firestore.DocumentSnapshot>>(emptyList())
    }

    val expandedOrders = remember {
        mutableStateMapOf<String, Boolean>()
    }

    var updatingOrder by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val registration: ListenerRegistration =
            db.collection("orders")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        loadError = error.localizedMessage
                            ?: "Unable to load orders."
                        loading = false
                    } else if (snapshot != null) {
                        val orders = snapshot.documents.sortedByDescending {
                            it.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                        }

                        orderDocuments = orders
                        totalOrders = orders.size

                        preparing = orders.count {
                            it.getString("status") == "Preparing"
                        }

                        accepted = orders.count {
                            it.getString("status") == "Accepted"
                        }

                        completed = orders.count {
                            it.getString("status") == "Completed"
                        }

                        cancelled = orders.count {
                            it.getString("status") == "Cancelled"
                        }

                        revenue = orders
                            .filter {
                                it.getString("status") == "Completed"
                            }
                            .sumOf {
                                (it.get("total") as? Number)?.toDouble() ?: 0.0
                            }

                        loadError = null
                        loading = false
                    }
                }

        onDispose {
            registration.remove()
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        if (updatingOrder != null) return

        updatingOrder = orderId
        actionMessage = null

        db.collection("orders")
            .document(orderId)
            .update("status", newStatus)
            .addOnSuccessListener {
                actionMessage = "Order $orderId updated to $newStatus."
                updatingOrder = null
            }
            .addOnFailureListener { exception ->
                actionMessage = exception.localizedMessage
                    ?: "Could not update order."
                updatingOrder = null
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PizzaCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(
                    "CRISPIE PIZZA",
                    color = PizzaOrange,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    "ADMIN PANEL",
                    color = PizzaMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )
            }

            IconButton(onClick = onLogout) {
                Icon(
                    Icons.Default.Logout,
                    contentDescription = "Log out",
                    tint = PizzaDarkRed
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // Welcome card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = PizzaDarkRed
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Welcome back!",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Here's what's happening at your pizza shop.",
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 13.sp
                    )
                }
                Text("🍕", fontSize = 42.sp)
            }
        }

        Spacer(Modifier.height(24.dp))

        // Statistics
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Business overview",
                color = PizzaDark,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = PizzaOrange
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatCard(
                "Total orders",
                if (loading) "—" else totalOrders.toString(),
                Icons.Default.ReceiptLong,
                Modifier.weight(1f),
                PizzaOrange
            )

            DashboardStatCard(
                "Preparing",
                if (loading) "—" else preparing.toString(),
                Icons.Default.Restaurant,
                Modifier.weight(1f),
                PizzaDarkRed
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatCard(
                "Accepted",
                if (loading) "—" else accepted.toString(),
                Icons.Default.CheckCircle,
                Modifier.weight(1f),
                Color(0xFF39845A)
            )

            DashboardStatCard(
                "Completed",
                if (loading) "—" else completed.toString(),
                Icons.Default.DoneAll,
                Modifier.weight(1f),
                Color(0xFFB66A12)
            )
        }

        Spacer(Modifier.height(12.dp))

        DashboardStatCard(
            title = "Cancelled orders",
            value = if (loading) "—" else cancelled.toString(),
            icon = Icons.Default.Cancel,
            modifier = Modifier.fillMaxWidth(),
            accent = PizzaDarkRed
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = Color(0xFFFFE8D9),
                    modifier = Modifier.size(45.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.AttachMoney,
                            contentDescription = null,
                            tint = PizzaOrange
                        )
                    }
                }

                Spacer(Modifier.width(13.dp))

                Column {
                    Text(
                        "Completed order revenue",
                        color = PizzaMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        if (loading) "—"
                        else String.format(Locale.US, "$%.2f", revenue),
                        color = PizzaDark,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(26.dp))

        // Management buttons
        Text(
            "Management",
            color = PizzaDark,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onManageOrders,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PizzaOrange
            )
        ) {
            Icon(Icons.Default.ReceiptLong, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text(
                "Manage customer orders",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = onManageMenu,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(15.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Color(0xFFE8D8C8)
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PizzaDarkRed
            )
        ) {
            Icon(Icons.Default.LocalPizza, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text(
                "Manage pizza menu",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }

        // Order management section
        Spacer(Modifier.height(28.dp))

        Text(
            "Customer orders",
            color = PizzaDark,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "View and manage orders from all customers.",
            color = PizzaMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(12.dp))

        if (loadError != null) {
            Text(
                text = loadError!!,
                color = PizzaDarkRed,
                fontSize = 13.sp
            )
        }

        actionMessage?.let {
            Text(
                text = it,
                color = PizzaDarkRed,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
        }

        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PizzaOrange)
            }
        } else if (orderDocuments.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = PizzaMuted,
                        modifier = Modifier.size(35.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "No customer orders yet.",
                        color = PizzaMuted
                    )
                }
            }
        } else {
            orderDocuments.forEach { document ->
                val orderId = document.id
                val status = document.getString("status") ?: "Unknown"
                val isExpanded = expandedOrders[orderId] == true
                val isUpdating = updatingOrder == orderId

                val total = (document.get("total") as? Number)?.toDouble() ?: 0.0
                val email = document.getString("customerEmail")
                    ?: "No customer email"

                val items = document.get("items") as? List<*>
                    ?: emptyList<Any>()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Order #${document.getString("orderNumber") ?: orderId}",
                                    color = PizzaDark,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    email,
                                    color = PizzaMuted,
                                    fontSize = 11.sp
                                )
                            }

                            OrderStatusBadge(status)
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            "Total: ${String.format(Locale.US, "$%.2f", total)}",
                            color = PizzaOrange,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                expandedOrders[orderId] = !isExpanded
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                if (isExpanded) Icons.Default.ExpandLess
                                else Icons.Default.ExpandMore,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isExpanded) "Hide order details"
                                else "View order details"
                            )
                        }

                        if (isExpanded) {
                            HorizontalDivider(
                                color = Color(0xFFE8D8C8),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )

                            Text(
                                "ORDER DETAILS",
                                color = PizzaDarkRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(10.dp))

                            if (items.isEmpty()) {
                                Text(
                                    "No item details found.",
                                    color = PizzaMuted,
                                    fontSize = 12.sp
                                )
                            }

                            items.forEachIndexed { index, item ->
                                val itemMap = item as? Map<*, *>
                                if (itemMap != null) {
                                    val pizzaName =
                                        itemMap["pizzaName"]?.toString()
                                            ?: "Pizza"

                                    val size =
                                        itemMap["size"]?.toString()
                                            ?: "Medium"

                                    val crust =
                                        itemMap["crust"]?.toString()
                                            ?: "Regular"

                                    val quantity =
                                        (itemMap["quantity"] as? Number)?.toInt()
                                            ?: 1

                                    val itemTotal =
                                        (itemMap["itemTotal"] as? Number)?.toDouble()
                                            ?: 0.0

                                    val toppings =
                                        (itemMap["toppings"] as? List<*>)
                                            ?.joinToString(", ")
                                            ?.ifBlank { "None" }
                                            ?: "None"

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 7.dp)
                                    ) {
                                        Text(
                                            "${index + 1}. $pizzaName",
                                            color = PizzaDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )

                                        Spacer(Modifier.height(4.dp))

                                        Text(
                                            "Size: $size",
                                            color = PizzaMuted,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            "Crust: $crust",
                                            color = PizzaMuted,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            "Toppings: $toppings",
                                            color = PizzaMuted,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            "Quantity: $quantity",
                                            color = PizzaMuted,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            "Item total: ${String.format(Locale.US, "$%.2f", itemTotal)}",
                                            color = PizzaOrange,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    HorizontalDivider(
                                        color = Color(0xFFF0E5DC)
                                    )
                                }
                            }
                        }

                        // Accept and cancel buttons
                        if (status == "Preparing") {
                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        updateOrderStatus(orderId, "Accepted")
                                    },
                                    enabled = !isUpdating && updatingOrder == null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF39845A)
                                    )
                                ) {
                                    if (isUpdating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Accept")
                                    }
                                }

                                Button(
                                    onClick = {
                                        updateOrderStatus(orderId, "Cancelled")
                                    },
                                    enabled = !isUpdating && updatingOrder == null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PizzaDarkRed
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Cancel")
                                }
                            }
                        } else {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                when (status) {
                                    "Accepted" -> "This order has been accepted."
                                    "Cancelled" -> "This order has been cancelled."
                                    "Completed" -> "This order has been completed."
                                    else -> "Current status: $status"
                                },
                                color = PizzaMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Live data from your Firestore orders collection",
            color = PizzaMuted,
            fontSize = 11.sp
        )

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun OrderStatusBadge(status: String) {
    val color = when (status) {
        "Preparing" -> Color(0xFFB66A12)
        "Accepted" -> Color(0xFF39845A)
        "Completed" -> Color(0xFF26734D)
        "Cancelled" -> PizzaDarkRed
        else -> PizzaMuted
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

@Composable
private fun DashboardStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Color
) {
    Card(
        modifier = modifier.height(122.dp),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(21.dp)
            )

            Text(
                value,
                color = PizzaDark,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                title,
                color = PizzaMuted,
                fontSize = 12.sp
            )
        }
    }
}
