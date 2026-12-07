
package com.example.crispie_pizza_moblie.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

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

    val items = listOf(
        NavItem("home", "Home", Icons.Default.Home),
        NavItem("menu", "Menu", Icons.Default.MenuBook),
        NavItem("cart", "Cart", Icons.Default.ShoppingCart),
        NavItem("profile", "Profile", Icons.Default.Person)
    )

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
