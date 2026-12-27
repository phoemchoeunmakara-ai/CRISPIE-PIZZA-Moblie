
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.components.CustomButton
import com.example.crispie_pizza_moblie.data.CartData
import com.example.crispie_pizza_moblie.data.OrderData

private val CartCream = Color(0xFFFFF5E6)
private val CartRed = Color(0xFF850D1C)
private val CartOrange = Color(0xFFEF4809)
private val CartPeach = Color(0xFFFFE5D2)

@Composable
fun CartScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {

    var isPlacingOrder by remember { mutableStateOf(false) }
    var orderError by remember { mutableStateOf("") }

    val items = CartData.items
    val latestOrder = OrderData.latestPlacedOrder.value

    AppScaffold(
        selectedRoute = "cart",
        onNavigate = onNavigate
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CartCream)
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = CartRed
                    )
                }

                Column {
                    Text(
                        "My Cart 🛒",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CartRed
                    )

                    Text(
                        if (items.isNotEmpty())
                            "${items.size} pizza items in your cart"
                        else
                            "Your CrisPie Pizza orders",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            // =================================
            // ORDER CONFIRMATION WITH PIZZA DATA
            // =================================

            if (latestOrder != null && items.isEmpty()) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {

                    // ORDER CONFIRMED
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CartRed
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text("🎉", fontSize = 48.sp)

                            Text(
                                "Order Confirmed!",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                "Order #${latestOrder.orderNumber}",
                                color = CartPeach,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Thank you for ordering with CrisPie Pizza!",
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }

                    // COOKING STATUS
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CartPeach
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text("👨‍🍳", fontSize = 40.sp)

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    "Your pizza is cooking!",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CartRed
                                )

                                Text(
                                    "Our chef is preparing your order.",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    "Status: ${latestOrder.status}",
                                    fontSize = 12.sp,
                                    color = CartOrange,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "Estimated waiting time: 15 minutes",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }

                    // ORDERED PIZZAS
                    Text(
                        "Your Ordered Pizzas 🍕",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = CartRed
                    )

                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 10.dp)
                    ) {

                        itemsIndexed(
                            latestOrder.items,
                            key = { index, item ->
                                "${index}_${item.pizza.id}_${item.size}_${item.crust}"
                            }
                        ) { _, item ->

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(3.dp)
                            ) {

                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    // PIZZA IMAGE
                                    Box(
                                        modifier = Modifier
                                            .size(95.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CartPeach),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        if (item.pizza.imageUrl.isNotBlank()) {

                                            AsyncImage(
                                                model = item.pizza.imageUrl,
                                                contentDescription = item.pizza.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )

                                        } else {

                                            Text(
                                                item.pizza.emoji,
                                                fontSize = 42.sp
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(12.dp))

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            item.pizza.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CartRed
                                        )

                                        Text(
                                            "${item.size} • ${item.crust} Crust",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )

                                        if (item.toppings.isNotEmpty()) {
                                            Text(
                                                "Toppings: ${item.toppings.joinToString()}",
                                                fontSize = 11.sp,
                                                color = CartOrange
                                            )
                                        }

                                        Text(
                                            "Quantity: ${item.quantity}",
                                            fontSize = 12.sp,
                                            color = Color.DarkGray
                                        )

                                        Spacer(Modifier.height(5.dp))

                                        Text(
                                            "$${"%.2f".format(item.total)}",
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CartRed
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TOTAL PAYMENT
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(
                                "Total Payment",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = CartRed
                            )

                            Text(
                                "$${"%.2f".format(latestOrder.total)}",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CartRed
                            )
                        }
                    }

                    // CONTINUE SHOPPING
                    Button(
                        onClick = {
                            onNavigate("menu")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CartRed
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Continue Shopping")
                    }
                }

            } else if (items.isEmpty()) {

                // EMPTY CART
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text("🍕", fontSize = 75.sp)

                    Spacer(Modifier.height(15.dp))

                    Text(
                        "Your cart is empty",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = CartRed
                    )

                    Text(
                        "Let's order your favorite pizza!",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onNavigate("menu")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CartRed
                        )
                    ) {
                        Text("Browse Menu")
                    }
                }

            } else {

                // DELIVERY INFORMATION
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CartRed
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            color = Color.White
                        ) {

                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.DeliveryDining,
                                    contentDescription = null,
                                    tint = CartRed,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                "Fast Pizza Delivery",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Estimated delivery: 15 minutes",
                                color = CartPeach,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Text(
                    "Your Ordered Pizzas",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CartRed
                )

                Spacer(Modifier.height(10.dp))

                // CART PIZZA LIST
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {

                    itemsIndexed(
                        items = items,
                        key = { _, item ->
                            "${item.pizza.id}_${item.size}_${item.crust}_${item.toppings}"
                        }
                    ) { index, item ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(17.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Box(
                                        modifier = Modifier
                                            .size(105.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(CartPeach),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        if (item.pizza.imageUrl.isNotBlank()) {

                                            AsyncImage(
                                                model = item.pizza.imageUrl,
                                                contentDescription = item.pizza.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )

                                        } else {

                                            Text(
                                                item.pizza.emoji,
                                                fontSize = 48.sp
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(12.dp))

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            item.pizza.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CartRed
                                        )

                                        Text(
                                            "${item.size} • ${item.crust} Crust",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )

                                        if (item.toppings.isNotEmpty()) {
                                            Text(
                                                "Toppings: ${item.toppings.joinToString()}",
                                                fontSize = 11.sp,
                                                color = CartOrange
                                            )
                                        }

                                        Spacer(Modifier.height(7.dp))

                                        Text(
                                            "$${"%.2f".format(item.total)}",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CartRed
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            CartData.remove(index)
                                            orderError = ""
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Remove",
                                            tint = Color.Red
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    color = CartPeach
                                )

                                // QUANTITY
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        "Quantity",
                                        color = Color.Gray,
                                        fontSize = 13.sp
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        IconButton(
                                            onClick = {
                                                CartData.decrease(index)
                                                orderError = ""
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.RemoveCircleOutline,
                                                contentDescription = "Decrease",
                                                tint = CartRed
                                            )
                                        }

                                        Text(
                                            "${item.quantity}",
                                            fontWeight = FontWeight.Bold,
                                            color = CartRed
                                        )

                                        IconButton(
                                            onClick = {
                                                CartData.increase(index)
                                                orderError = ""
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.AddCircle,
                                                contentDescription = "Increase",
                                                tint = CartRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ADD MORE PIZZA
                TextButton(
                    onClick = {
                        onNavigate("menu")
                    }
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = CartRed
                    )

                    Text(
                        "Add More Pizza",
                        color = CartRed
                    )
                }

                // ORDER SUMMARY
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {

                        Text(
                            "Order Summary",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CartRed
                        )

                        Spacer(Modifier.height(12.dp))

                        SummaryRow("Subtotal", CartData.subtotal())

                        SummaryRow("Delivery Fee", CartData.deliveryFee())

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = CartPeach
                        )

                        SummaryRow(
                            "Total",
                            CartData.total(),
                            bold = true
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // DELIVERY MESSAGE
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(13.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CartPeach
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text("🛵", fontSize = 28.sp)

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Text(
                                "Your pizza will arrive soon!",
                                fontWeight = FontWeight.Bold,
                                color = CartRed,
                                fontSize = 13.sp
                            )

                            Text(
                                "Please wait approximately 15 minutes.",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ERROR MESSAGE
                if (orderError.isNotBlank()) {
                    Text(
                        text = orderError,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }

                // PLACE ORDER
                CustomButton(
                    text = when {
                        isPlacingOrder -> "Submitting Order..."
                        else -> "Place Order • $${"%.2f".format(CartData.total())}"
                    },
                    onClick = {

                        if (!isPlacingOrder && CartData.items.isNotEmpty()) {

                            isPlacingOrder = true
                            orderError = ""

                            OrderData.placeOrder(
                                onSuccess = {
                                    isPlacingOrder = false
                                },
                                onError = { error ->
                                    isPlacingOrder = false
                                    orderError = error
                                }
                            )
                        }
                    }
                )

                if (isPlacingOrder) {

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = CartRed,
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "Saving your order...",
                            color = CartRed,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    amount: Double,
    bold: Boolean = false
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            label,
            fontSize = if (bold) 17.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) CartRed else Color.DarkGray
        )

        Text(
            "$${"%.2f".format(amount)}",
            fontSize = if (bold) 19.sp else 14.sp,
            fontWeight = FontWeight.Bold,
            color = CartRed
        )
    }
}
