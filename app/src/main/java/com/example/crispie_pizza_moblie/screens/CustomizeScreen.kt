
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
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

import com.example.crispie_pizza_moblie.data.CartData
import com.example.crispie_pizza_moblie.models.CartItem
import com.example.crispie_pizza_moblie.models.Pizza
import com.example.crispie_pizza_moblie.ui.theme.DarkRed

private val Cream = Color(0xFFFFF4DF)
private val Peach = Color(0xFFFFE4D0)
private val Orange = Color(0xFFFF5722)
private val DarkText = Color(0xFF30251F)
private val GrayText = Color(0xFF81756F)

@Composable
fun CustomizeScreen(
    pizza: Pizza,
    onBack: () -> Unit,
    onAdded: () -> Unit
) {
    var size by remember { mutableStateOf("Medium") }
    var crust by remember { mutableStateOf("Regular") }
    var quantity by remember { mutableIntStateOf(1) }
    var favorite by remember { mutableStateOf(false) }

    val selected = remember {
        mutableStateListOf<String>()
    }

    val toppings = listOf(
        "Extra Cheese" to 1.50,
        "Mushrooms" to 1.00,
        "Pepperoni" to 1.50,
        "Onions" to 0.75,
        "Black Olives" to 0.75
    )

    val crusts = listOf(
        "Thin" to 0.0,
        "Regular" to 0.0,
        "Thick" to 1.0,
        "Stuffed" to 2.5
    )

    val sizeExtra = when (size) {
        "Small" -> -2.0
        "Large" -> 3.0
        else -> 0.0
    }

    val toppingExtra = toppings
        .filter { it.first in selected }
        .sumOf { it.second }

    val crustExtra = crusts
        .firstOrNull { it.first == crust }?.second ?: 0.0

    val unitPrice = (
            pizza.price + sizeExtra + toppingExtra + crustExtra
            ).coerceAtLeast(0.0)

    val totalPrice = unitPrice * quantity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {

        // SCROLLABLE PRODUCT DETAILS
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            // HERO IMAGE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {

                AsyncImage(
                    model = pizza.imageUrl,
                    contentDescription = pizza.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // IMAGE OVERLAY
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Color.Black.copy(alpha = 0.20f)
                        )
                )

                // BACK BUTTON
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.95f))
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkRed
                    )
                }

                // FAVORITE BUTTON
                IconButton(
                    onClick = { favorite = !favorite },
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.95f))
                ) {
                    Icon(
                        Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (favorite) Orange else DarkRed
                    )
                }

                Surface(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.BottomStart),
                    shape = RoundedCornerShape(20.dp),
                    color = Orange
                ) {
                    Text(
                        text = "FRESH & DELICIOUS",
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 8.dp
                        ),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                // PIZZA INFORMATION
                Text(
                    text = pizza.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkRed
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = pizza.description,
                    fontSize = 14.sp,
                    color = GrayText,
                    lineHeight = 21.sp
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFA000)
                    )

                    Text(
                        text = "4.8",
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        text = "  (Customer favorite)",
                        color = GrayText,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        text = pizza.category,
                        color = DarkRed,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(20.dp))

                // SIZE CARD
                CustomizationCard(title = "Choose Your Size") {

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Small" to "-$2.00",
                            "Medium" to "Standard",
                            "Large" to "+$3.00"
                        ).forEach { (name, price) ->

                            val active = size == name

                            Surface(
                                onClick = { size = name },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) DarkRed else Peach
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        name,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else DarkText
                                    )

                                    Text(
                                        price,
                                        fontSize = 10.sp,
                                        color = if (active) Color.White else GrayText
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // CRUST CARD
                CustomizationCard(title = "Choose Your Crust") {

                    crusts.forEach { (name, price) ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = crust == name,
                                onClick = { crust = name },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = DarkRed
                                )
                            )

                            Text(
                                text = name,
                                color = DarkText,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = if (price == 0.0) {
                                    "Included"
                                } else {
                                    "+$${"%.2f".format(price)}"
                                },
                                color = Orange,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // TOPPING CARD
                CustomizationCard(title = "Extra Toppings") {

                    toppings.forEach { (name, price) ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked = name in selected,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        selected.add(name)
                                    } else {
                                        selected.remove(name)
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = DarkRed
                                )
                            )

                            Text(
                                text = name,
                                color = DarkText,
                                fontSize = 13.sp
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "+$${"%.2f".format(price)}",
                                color = Orange,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // QUANTITY CARD
                CustomizationCard(title = "Quantity") {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {

                        FilledIconButton(
                            onClick = {
                                if (quantity > 1) quantity--
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Peach,
                                contentColor = DarkRed
                            )
                        ) {
                            Text("−", fontSize = 20.sp)
                        }

                        Text(
                            text = "$quantity",
                            modifier = Modifier.padding(horizontal = 28.dp),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkRed
                        )

                        FilledIconButton(
                            onClick = { quantity++ },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = DarkRed,
                                contentColor = Color.White
                            )
                        ) {
                            Text("+", fontSize = 20.sp)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }

        // FIXED BOTTOM CHECKOUT
        Surface(
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "TOTAL PRICE",
                            color = GrayText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "$${"%.2f".format(totalPrice)}",
                            color = DarkRed,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Text(
                        "$${"%.2f".format(unitPrice)} × $quantity",
                        color = GrayText,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        CartData.add(
                            CartItem(
                                pizza = pizza,
                                size = size,
                                crust = crust,
                                toppings = selected.toList(),
                                quantity = quantity,
                                unitPrice = unitPrice
                            )
                        )
                        onAdded()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkRed
                    )
                ) {
                    Text(
                        "Add to Cart  •  $${"%.2f".format(totalPrice)}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomizationCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkRed
            )

            Spacer(Modifier.height(10.dp))

            content()
        }
    }
}
