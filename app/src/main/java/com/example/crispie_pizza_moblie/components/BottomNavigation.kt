
package com.example.crispie_pizza_moblie.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    var isAdmin by remember { mutableStateOf(false) }
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    DisposableEffect(userId) {
        var registration: com.google.firebase.firestore.ListenerRegistration? = null

        isAdmin = false

        if (userId != null) {
            registration = FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .addSnapshotListener { snapshot, error ->
                    isAdmin = error == null &&
                            snapshot?.getString("role") == "admin"
                }
        }

        onDispose {
            registration?.remove()
        }
    }

    val items = if (isAdmin) {
        listOf(
            NavItem("home", "Home", Icons.Default.Home),
            NavItem("menu", "Menu", Icons.AutoMirrored.Filled.MenuBook),
            NavItem("adminOrders", "Orders", Icons.AutoMirrored.Filled.ReceiptLong),
            NavItem("owner", "Owner", Icons.Default.AdminPanelSettings)
        )
    } else {
        listOf(
            NavItem("home", "Home", Icons.Default.Home),
            NavItem("menu", "Menu", Icons.AutoMirrored.Filled.MenuBook),
            NavItem("cart", "Cart", Icons.Default.ShoppingCart),
            NavItem("profile", "Profile", Icons.Default.Person)
        )
    }

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color(0xFF8F1018)
    ) {
        items.forEach { item ->

            val profilePadding =
                if (item.route == "profile") 8.dp else 0.dp

            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    onNavigate(item.route)
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.padding(top = profilePadding)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        modifier = Modifier.padding(top = profilePadding)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF8F1018),
                    selectedTextColor = Color(0xFF8F1018),
                    indicatorColor = Color(0xFFFFE0D2),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}
