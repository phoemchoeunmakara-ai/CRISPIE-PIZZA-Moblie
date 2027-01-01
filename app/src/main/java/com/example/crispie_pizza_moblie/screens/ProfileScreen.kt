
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
import androidx.compose.ui.text.style.TextOverflow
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

    // Load customer information from Firestore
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

        // =========================
        // PROFILE HEADER
        // =========================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = DarkRed,
                    shape = RoundedCornerShape(
                        bottomStart = 30.dp,
                        bottomEnd = 30.dp
                    )
                )
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 30.dp,
                    bottom = 28.dp
                )
        ) {

            // BACK BUTTON + TITLE
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    onClick = {
                        // Return to customer Home screen
                        onNavigate("home")
                    },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }

                Spacer(Modifier.width(15.dp))

                Text(
                    text = "MY PROFILE",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(Modifier.height(32.dp))

            // PROFILE AVATAR + WELCOME
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(82.dp),
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Customer Profile",
                            tint = DarkRed,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Spacer(Modifier.width(17.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = if (loading) {
                            "Welcome!"
                        } else {
                            "Welcome,"
                        },
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = if (loading) {
                            "Loading..."
                        } else {
                            fullName
                        },
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = "Your CRISPIE PIZZA account",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // =========================
        // PROFILE CONTENT
        // =========================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(26.dp))

            // ACCOUNT INFORMATION
            ProfileSectionTitle(
                title = "Account Information",
                subtitle = "Your personal account details"
            )

            Spacer(Modifier.height(13.dp))

            ProfileCard {

                ProfileItem(
                    icon = Icons.Default.Person,
                    title = "Full Name",
                    subtitle = fullName
                )

                HorizontalDivider(
                    color = Color(0xFFEEEEEE)
                )

                ProfileItem(
                    icon = Icons.Default.Email,
                    title = "Email Address",
                    subtitle = email
                )
            }

            if (profileError.isNotBlank()) {
                Spacer(Modifier.height(10.dp))

                Text(
                    text = profileError,
                    color = Color.Red,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(28.dp))

            // MY ACTIVITIES
            ProfileSectionTitle(
                title = "My Activities",
                subtitle = "Manage your pizza orders and shopping"
            )

            Spacer(Modifier.height(13.dp))

            ProfileCard {

                ProfileAction(
                    icon = Icons.Default.ShoppingBag,
                    title = "My Orders",
                    subtitle = "View your order history",
                    onClick = {
                        onNavigate("orders")
                    }
                )

                HorizontalDivider(
                    color = Color(0xFFEEEEEE)
                )

                ProfileAction(
                    icon = Icons.Default.ShoppingCart,
                    title = "My Cart",
                    subtitle = "Check your selected pizzas",
                    onClick = {
                        onNavigate("cart")
                    }
                )

                HorizontalDivider(
                    color = Color(0xFFEEEEEE)
                )

                ProfileAction(
                    icon = Icons.Default.Restaurant,
                    title = "Explore Menu",
                    subtitle = "Discover delicious pizzas",
                    onClick = {
                        onNavigate("menu")
                    }
                )
            }

            Spacer(Modifier.height(28.dp))

            // LOGOUT BUTTON
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    DarkRed.copy(alpha = 0.5f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DarkRed
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "LOG OUT",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // FOOTER
            Text(
                text = "CRISPIE PIZZA",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = DarkRed,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Good Pizza, Good Mood!",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = ProfileGray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(25.dp))
        }
    }
}

// =========================
// SECTION TITLE
// =========================

@Composable
private fun ProfileSectionTitle(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkRed
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = ProfileGray
        )
    }
}

// =========================
// PROFILE CARD
// =========================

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
            modifier = Modifier.padding(horizontal = 16.dp),
            content = content
        )
    }
}

// =========================
// ACCOUNT INFORMATION ITEM
// =========================

@Composable
private fun ProfileItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Surface(
            modifier = Modifier.size(43.dp),
            shape = RoundedCornerShape(13.dp),
            color = OrangeRed.copy(alpha = 0.10f)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = OrangeRed,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                fontSize = 12.sp,
                color = ProfileGray
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = subtitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkRed,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================
// PROFILE NAVIGATION ITEM
// =========================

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
                .padding(vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(45.dp),
                shape = RoundedCornerShape(13.dp),
                color = OrangeRed.copy(alpha = 0.10f)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = OrangeRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkRed
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = ProfileGray
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open $title",
                tint = DarkRed.copy(alpha = 0.65f),
                modifier = Modifier.size(25.dp)
            )
        }
    }
}
