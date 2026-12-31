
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

    // FILTER PIZZAS
    val pizzas = PizzaData.pizzas.filter { pizza ->
        selectedCategory == "All" ||
                pizza.category.equals(
                    selectedCategory,
                    ignoreCase = true
                )
    }

    // RESET WHEN CATEGORY CHANGES
    LaunchedEffect(selectedCategory) {
        selectedIndex = 0
    }

    val selectedPizza = pizzas.getOrNull(selectedIndex)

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
            // HEADER - LOGO WITHOUT RED BOX
            // =================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(75.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Image(
                        painter = painterResource(
                            id = R.drawable.crispie_logo
                        ),
                        contentDescription = "CrisPie Pizza Logo",
                        modifier = Modifier.size(58.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {

                        Text(
                            text = "CRISPIE PIZZA",
                            fontFamily = ShrikhandFont,
                            fontSize = 21.sp,
                            color = DarkRed
                        )

                        Text(
                            text = "GOOD PIZZA. GOOD MOOD.",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp,
                            color = TextDark
                        )
                    }
                }

                IconButton(
                    onClick = {
                        onNavigate("cart")
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = "Shopping Cart",
                        tint = DarkRed,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(19.dp))

            // =================================
            // GREETING
            // =================================

            Text(
                text = "Hello, Pizza Lover!",
                fontFamily = ShrikhandFont,
                fontSize = 24.sp,
                color = DarkRed
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "What would you like to eat today?",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(20.dp))

            // =================================
            // PROMOTION BANNER
            // =================================

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = DarkRed
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 17.dp,
                            end = 0.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // PROMOTION TEXT
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {


                        Text(
                            text = "Delicious Pizza\nFor Everyone",
                            fontFamily = ShrikhandFont,
                            color = White,
                            fontSize = 20.sp,
                            lineHeight = 27.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onMenu,
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeRed
                            ),
                            contentPadding = PaddingValues(
                                horizontal = 15.dp,
                                vertical = 6.dp
                            )
                        ) {

                            Text(
                                text = "Order Now",
                                color = White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // BIGGER PIZZA PROMO IMAGE
                    Image(
                        painter = painterResource(
                            id = R.drawable.pizza_promo
                        ),
                        contentDescription = "Delicious Pizza",
                        modifier = Modifier
                            .size(200.dp)
                            .offset(x = 8.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // =================================
            // POPULAR PIZZA SECTION
            // =================================

            Text(
                text = "Popular Pizza in Our Shop",
                fontFamily = ShrikhandFont,
                fontSize = 21.sp,
                color = DarkRed
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Discover your next favorite pizza",
                fontSize = 12.sp,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(15.dp))

            // =================================
            // CATEGORY FILTER
            // =================================

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {

                categories.forEach { category ->

                    val isSelected =
                        selectedCategory == category

                    Surface(
                        modifier = Modifier.clickable {
                            selectedCategory = category
                        },
                        shape = RoundedCornerShape(30.dp),
                        color = if (isSelected) {
                            DarkRed
                        } else {
                            SoftPeach
                        }
                    ) {

                        Text(
                            text = category,
                            modifier = Modifier.padding(
                                horizontal = 19.dp,
                                vertical = 10.dp
                            ),
                            color = if (isSelected) {
                                White
                            } else {
                                DarkRed
                            },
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
                        .pointerInput(
                            pizzas.size,
                            selectedIndex
                        ) {

                            detectHorizontalDragGestures(

                                onHorizontalDrag = { _, amount ->
                                    dragAmount += amount
                                },

                                onDragEnd = {

                                    if (dragAmount < -50f) {
                                        selectedIndex =
                                            (selectedIndex + 1)
                                                .coerceAtMost(
                                                    pizzas.lastIndex
                                                )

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
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {

                        // PIZZA IMAGE AND DETAILS
                        AnimatedContent(
                            targetState = selectedPizza,
                            transitionSpec = {
                                fadeIn(tween(300)) togetherWith
                                        fadeOut(tween(300))
                            },
                            label = "pizzaCarousel"
                        ) { pizza ->

                            Column {

                                // FULL PIZZA IMAGE
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(
                                            RoundedCornerShape(17.dp)
                                        )
                                        .background(SoftPeach),
                                    contentAlignment = Alignment.Center
                                ) {

                                    if (pizza.imageUrl.isNotBlank()) {

                                        AsyncImage(
                                            model = pizza.imageUrl,
                                            contentDescription = pizza.name,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(8.dp),
                                            contentScale = ContentScale.Fit
                                        )

                                    } else {

                                        Text(
                                            text = "No image available",
                                            fontSize = 14.sp,
                                            color = TextDark
                                        )
                                    }
                                }

                                Spacer(
                                    modifier = Modifier.height(13.dp)
                                )

                                // NAME AND PRICE
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween,
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = pizza.name,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Spacer(
                                        modifier = Modifier.width(8.dp)
                                    )

                                    Text(
                                        text = "$${"%.2f".format(pizza.price)}",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkRed
                                    )
                                }

                                Spacer(
                                    modifier = Modifier.height(6.dp)
                                )

                                Text(
                                    text = pizza.category,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrangeRed
                                )

                                Spacer(
                                    modifier = Modifier.height(7.dp)
                                )

                                Text(
                                    text = pizza.description,
                                    fontSize = 13.sp,
                                    color = TextDark,
                                    lineHeight = 19.sp
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(13.dp)
                        )

                        // CAROUSEL INDICATORS
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.Center
                        ) {

                            pizzas.forEachIndexed { index, _ ->

                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(
                                            width = if (
                                                index == selectedIndex
                                            ) {
                                                21.dp
                                            } else {
                                                7.dp
                                            },
                                            height = 7.dp
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            if (index == selectedIndex) {
                                                DarkRed
                                            } else {
                                                SoftPeach
                                            }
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

                        // VIEW DETAILS
                        TextButton(
                            onClick = {
                                onPizzaClick(selectedPizza.id)
                            },
                            modifier = Modifier.align(
                                Alignment.End
                            )
                        ) {

                            Text(
                                text = "View Details  →",
                                color = DarkRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

            } else {

                // EMPTY CATEGORY
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = White
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "No pizzas found",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkRed
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(
                            text = "Try selecting another category.",
                            color = TextDark,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))
        }
    }
}
