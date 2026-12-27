
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crispie_pizza_moblie.ui.theme.DarkRed
import com.example.crispie_pizza_moblie.ui.theme.OrangeRed
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val ProfileCream = Color(0xFFFFF8F0)
private val ProfileGray = Color(0xFF777777)

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    val currentUser = auth.currentUser
    val uid = currentUser?.uid

    var fullName by remember { mutableStateOf("Loading...") }
    var email by remember { mutableStateOf("Loading...") }
    var loading by remember { mutableStateOf(true) }
    var profileError by remember { mutableStateOf("") }

    // Load current user's information from Firebase
    LaunchedEffect(uid) {

        if (currentUser == null) {
            fullName = "Not logged in"
            email = "Not connected"
            loading = false
            return@LaunchedEffect
        }

        email = currentUser.email ?: "Not connected"

        db.collection("users")
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    fullName =
                        document.getString("name")
                            ?: document.getString("fullName")
                                    ?: document.getString("username")
                                    ?: document.getString("displayName")
                                    ?: currentUser.displayName
                                    ?: "Pizza Lover"

                    if (email == "Not connected") {
                        email = document.getString("email")
                            ?: "Not connected"
                    }

                } else {
                    fullName = currentUser.displayName ?: "Pizza Lover"
                    profileError = "Profile document not found."
                }

                loading = false
            }
            .addOnFailureListener { exception ->

                fullName = currentUser.displayName ?: "Pizza Lover"

                profileError = exception.localizedMessage
                    ?: "Could not load profile."

                loading = false
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileCream)
    ) {

        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    DarkRed,
                    RoundedCornerShape(
                        bottomStart = 30.dp,
                        bottomEnd = 30.dp
                    )
                )
                .padding(24.dp)
        ) {

            Text(
                "MY PROFILE",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(76.dp),
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = DarkRed,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = if (loading) {
                            "Welcome!"
                        } else {
                            "Welcome, $fullName!"
                        },
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "Your CRISPIE PIZZA account",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        // PROFILE CONTENT
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(22.dp))

            Text(
                "Account Information",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkRed
            )

            Spacer(Modifier.height(12.dp))

            ProfileCard {

                ProfileItem(
                    icon = Icons.Default.Person,
                    title = "Full Name",
                    subtitle = fullName
                )

                HorizontalDivider(color = Color(0xFFEEEEEE))

                ProfileItem(
                    icon = Icons.Default.Email,
                    title = "Email Address",
                    subtitle = email
                )
            }

            if (profileError.isNotBlank()) {
                Spacer(Modifier.height(8.dp))

                Text(
                    profileError,
                    color = Color.Red,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "My Activities",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkRed
            )

            Spacer(Modifier.height(12.dp))

            ProfileCard {

                // MY ORDERS
                ProfileAction(
                    icon = Icons.Default.ShoppingBag,
                    title = "My Orders",
                    subtitle = "View your order history",
                    onClick = {
                        onNavigate("orders")
                    }
                )

                HorizontalDivider(color = Color(0xFFEEEEEE))

                // MY CART
                ProfileAction(
                    icon = Icons.Default.ShoppingCart,
                    title = "My Cart",
                    subtitle = "Check your selected pizzas",
                    onClick = {
                        onNavigate("cart")
                    }
                )

                HorizontalDivider(color = Color(0xFFEEEEEE))

                // EXPLORE MENU
                ProfileAction(
                    icon = Icons.Default.Restaurant,
                    title = "Explore Menu",
                    subtitle = "Discover delicious pizzas",
                    onClick = {
                        onNavigate("menu")
                    }
                )
            }

            Spacer(Modifier.height(24.dp))

            // LOGOUT
            OutlinedButton(
                onClick = {
                    onLogout()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DarkRed
                )
            ) {

                Icon(
                    Icons.Default.Logout,
                    contentDescription = null
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    "LOG OUT",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(15.dp))

            Text(
                "CRISPIE PIZZA • Version 1.0",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = ProfileGray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(25.dp))
        }
    }
}

@Composable
private fun ProfileCard(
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
            modifier = Modifier.padding(horizontal = 15.dp),
            content = content
        )
    }
}

@Composable
private fun ProfileItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            icon,
            contentDescription = null,
            tint = OrangeRed,
            modifier = Modifier.size(25.dp)
        )

        Spacer(Modifier.width(15.dp))

        Column {
            Text(
                title,
                fontSize = 13.sp,
                color = ProfileGray
            )

            Text(
                subtitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkRed
            )
        }
    }
}

@Composable
private fun ProfileAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = OrangeRed,
                modifier = Modifier.size(25.dp)
            )

            Spacer(Modifier.width(15.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkRed
                )

                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = ProfileGray
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Open",
                tint = ProfileGray
            )
        }
    }
}
