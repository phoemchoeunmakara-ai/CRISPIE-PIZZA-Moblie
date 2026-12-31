
package com.example.crispie_pizza_moblie.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

        if (userId != null) {
            registration = FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        isAdmin = snapshot.getString("role") == "admin"
                    } else {
                        isAdmin = false
                    }
                }
        } else {
            isAdmin = false
        }

        onDispose {
            registration?.remove()
        }
    }

    val items = buildList {
        add(NavItem("home", "Home", Icons.Default.Home))
        add(NavItem("menu", "Menu", Icons.Default.MenuBook))
        add(NavItem("cart", "Cart", Icons.Default.ShoppingCart))
        add(NavItem("profile", "Profile", Icons.Default.Person))

        if (isAdmin) {
            add(
                NavItem(
                    "admin",
                    "Owner",
                    Icons.Default.AdminPanelSettings
                )
            )
        }
    }

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color(0xFF8F1018)
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    onNavigate(item.route)
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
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
