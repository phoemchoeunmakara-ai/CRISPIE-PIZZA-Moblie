
package com.example.crispie_pizza_moblie.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable

@Composable
fun AppScaffold(
    selectedRoute: String,
    onNavigate: (String) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = selectedRoute,
                onNavigate = onNavigate
            )
        },
        content = { paddingValues ->
            content(paddingValues)
        }
    )
}
