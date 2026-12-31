
package com.example.crispie_pizza_moblie.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import coil.compose.AsyncImage

import com.example.crispie_pizza_moblie.R
import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.data.PizzaData
import com.example.crispie_pizza_moblie.data.CartData
import com.example.crispie_pizza_moblie.models.CartItem
import com.example.crispie_pizza_moblie.ui.theme.*

// BRAND FONT
private val ShrikhandFont = FontFamily(
    Font(R.font.shrikhand_regular)
)

@Composable
fun HomeScreen(
    onMenu: () -> Unit,
    onPizzaClick: (Int) -> Unit,
    onNavigate: (String) -> Unit
) {

    val categories = listOf(
        "All", "Classic", "Meat", "Veggie", "Spicy"
    )

    var selectedCategory by remember {
        mutableStateOf("All")
    }

    var selectedIndex by remember {
        mutableIntStateOf(0)
    }

    var selectedSize by remember {
        mutableStateOf("Medium")
    }

    var selectedCrust by remember {
        mutableStateOf("Regular")
    }

    var selectedToppings by remember {
        mutableStateOf(setOf<String>())
    }

    // FILTER PIZZAS
    val pizzas = PizzaData.pizzas.filter { pizza ->
        selectedCategory == "All" ||
                pizza.category.equals(selectedCategory, ignoreCase = true)
    }

    // RESET WHEN CATEGORY CHANGES
    LaunchedEffect(selectedCategory) {
        selectedIndex = 0
        selectedSize = "Medium"
        selectedCrust = "Regular"
        selectedToppings = emptySet()
    }

    val selectedPizza = pizzas.getOrNull(selectedIndex)

    // PRICE CALCULATION
    val sizeExtra = when (selectedSize) {
        "Small" -> -2.0
        "Large" -> 2.0
        else -> 0.0
    }

    val crustExtra = when (selectedCrust) {
        "Stuffed" -> 2.50
        else -> 0.0
    }

    val toppingExtra = selectedToppings.size * 1.0

    val totalPrice = (
            (selectedPizza?.price ?: 0.0) +
                    sizeExtra +
                    crustExtra +
                    toppingExtra
            ).coerceAtLeast(0.0)

    AppScaffold(
        selectedRoute = "home",
        onNavigate = onNavigate
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {

            Spacer(modifier = Modifier.height(12.dp))

            // =================================
            // NEW RED HEADER WITH CRISPIE LOGO
            // =================================

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(85.dp),
                shape = RoundedCornerShape(20.dp),
                color = DarkRed,
                shadowElevation = 5.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    // LOGO AND BRAND NAME
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Image(
                            painter = painterResource(
                                id = R.drawable.crispie_logo
                            ),
                            contentDescription = "CrisPie Pizza Logo",
                            modifier = Modifier
                                .size(57.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Fit
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {

                            Text(
                                text = "CRISPIE PIZZA",
                                fontFamily = ShrikhandFont,
                                fontSize = 20.sp,
                                color = White
                            )

                            Text(
                                text = "GOOD PIZZA. GOOD MOOD.",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.sp,
                                color = SoftPeach
                            )
                        }
                    }

                    // SHOPPING CART
                    IconButton(
                        onClick = {
                            onNavigate("cart")
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = "Shopping Cart",
                            tint = White,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(23.dp))

            // =================================
            // GREETING
            // =================================

            Text(
                text = "Hello, Pizza Lover!",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = DarkRed
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "What would you like to eat today?",
                fontSize = 14.sp,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(20.dp))

            // =================================
            // PROMOTION BANNER
            // =================================

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = DarkRed
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 17.dp, end = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "HOT & FRESH",
                            color = SoftPeach,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Delicious Pizza\nFor Everyone",
                            color = White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 26.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onMenu,
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeRed
                            ),
                            contentPadding = PaddingValues(
                                horizontal = 16.dp,
                                vertical = 7.dp
                            )
                        ) {

                            Text(
                                text = "Order Now",
                                color = White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // DELICIOUS PIZZA IMAGE
                    Image(
                        painter = painterResource(
                            id = R.drawable.pizza_promo
                        ),
                        contentDescription = "Delicious Pizza",
                        modifier = Modifier
                            .size(190.dp)
                            .offset(x = (-10).dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // =================================
            // POPULAR PIZZA
            // =================================

            Text(
                text = "Popular Pizza in Our Shop",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = DarkRed
            )

            Spacer(modifier = Modifier.height(14.dp))

            // CATEGORY FILTER
            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {

                categories.forEach { category ->

                    val isSelected = selectedCategory == category

                    Surface(
                        modifier = Modifier.clickable {
                            selectedCategory = category
                        },
                        shape = RoundedCornerShape(30.dp),
                        color = if (isSelected) DarkRed else SoftPeach
                    ) {

                        Text(
                            text = category,
                            modifier = Modifier.padding(
                                horizontal = 19.dp,
                                vertical = 10.dp
                            ),
                            color = if (isSelected) White else DarkRed,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // =================================
            // PIZZA CAROUSEL
            // =================================

            if (selectedPizza != null) {

                var dragAmount by remember {
                    mutableFloatStateOf(0f)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(pizzas.size, selectedIndex) {

                            detectHorizontalDragGestures(
                                onHorizontalDrag = { _, amount ->
                                    dragAmount += amount
                                },
                                onDragEnd = {

                                    if (dragAmount < -50f) {
                                        selectedIndex =
                                            (selectedIndex + 1)
                                                .coerceAtMost(pizzas.lastIndex)

                                    } else if (dragAmount > 50f) {
                                        selectedIndex =
                                            (selectedIndex - 1)
                                                .coerceAtLeast(0)
                                    }

                                    dragAmount = 0f
                                },
                                onDragCancel = {
                                    dragAmount = 0f
                                }
                            )
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = White
                    ),
                    elevation = CardDefaults.cardElevation(5.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {

                        AnimatedContent(
                            targetState = selectedPizza,
                            transitionSpec = {
                                fadeIn(tween(300)) togetherWith
                                        fadeOut(tween(300))
                            },
                            label = "pizzaCarousel"
                        ) { pizza ->

                            Column {

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(245.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(SoftPeach),
                                    contentAlignment = Alignment.Center
                                ) {

                                    if (pizza.imageUrl.isNotBlank()) {

                                        AsyncImage(
                                            model = pizza.imageUrl,
                                            contentDescription = pizza.name,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )

                                    } else {

                                        Text(
                                            text = "No image available",
                                            fontSize = 14.sp,
                                            color = TextDark
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = pizza.name,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )

                                    Text(
                                        text = "$${"%.2f".format(pizza.price)}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkRed
                                    )
                                }

                                Spacer(modifier = Modifier.height(7.dp))

                                Text(
                                    text = pizza.category,
                                    fontSize = 13.sp,
                                    color = OrangeRed
                                )

                                Spacer(modifier = Modifier.height(7.dp))

                                Text(
                                    text = pizza.description,
                                    fontSize = 13.sp,
                                    color = TextDark,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // INDICATORS
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {

                            pizzas.forEachIndexed { index, _ ->

                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(
                                            width = if (index == selectedIndex) 22.dp else 7.dp,
                                            height = 7.dp
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            if (index == selectedIndex)
                                                DarkRed
                                            else
                                                SoftPeach
                                        )
                                )
                            }
                        }

                        Text(
                            text = "Swipe left or right to explore pizzas",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            color = Color.Gray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )

                        TextButton(
                            onClick = {
                                onPizzaClick(selectedPizza.id)
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {

                            Text(
                                "View Details",
                                color = DarkRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // =================================
                // CUSTOMIZATION
                // =================================

                Text(
                    text = "Customize Your Pizza",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkRed
                )

                Spacer(modifier = Modifier.height(14.dp))

                // SIZE
                Text(
                    text = "Choose Size",
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    listOf("Small", "Medium", "Large").forEach { size ->

                        FilterChip(
                            selected = selectedSize == size,
                            onClick = {
                                selectedSize = size
                            },
                            label = {
                                Text(size)
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkRed,
                                selectedLabelColor = White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(17.dp))

                // CRUST
                Text(
                    text = "Choose Crust",
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(9.dp))

                Column {

                    listOf("Thin", "Regular", "Thick", "Stuffed").forEach { crust ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCrust = crust
                                }
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected = selectedCrust == crust,
                                onClick = {
                                    selectedCrust = crust
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = DarkRed
                                )
                            )

                            Text(
                                crust,
                                color = TextDark
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            if (crust == "Stuffed") {

                                Text(
                                    "+$2.50",
                                    color = OrangeRed,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(17.dp))

                // TOPPINGS
                Text(
                    text = "Extra Toppings (+$1.00 each)",
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )

                val toppings = listOf(
                    "Extra Cheese",
                    "Mushrooms",
                    "Pepperoni",
                    "Onions",
                    "Black Olives"
                )

                toppings.forEach { topping ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                selectedToppings =
                                    if (topping in selectedToppings) {
                                        selectedToppings - topping
                                    } else {
                                        selectedToppings + topping
                                    }
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = topping in selectedToppings,
                            onCheckedChange = { checked ->

                                selectedToppings =
                                    if (checked) {
                                        selectedToppings + topping
                                    } else {
                                        selectedToppings - topping
                                    }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = DarkRed
                            )
                        )

                        Text(
                            topping,
                            color = TextDark,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // TOTAL PRICE
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = SoftPeach
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(
                            "Total Price",
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        Text(
                            "$${"%.2f".format(totalPrice)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = DarkRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ADD TO CART
                Button(
                    onClick = {

                        CartData.add(
                            CartItem(
                                pizza = selectedPizza,
                                size = selectedSize,
                                crust = selectedCrust,
                                toppings = selectedToppings.toList(),
                                quantity = 1,
                                unitPrice = totalPrice
                            )
                        )

                        onNavigate("cart")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkRed
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        "Add to Cart",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

            } else {

                // EMPTY CATEGORY
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = White
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            "No pizzas found",
                            fontSize = 18.sp,
                            color = DarkRed
                        )

                        Text(
                            "Try selecting another category.",
                            color = TextDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))
        }
    }
}
