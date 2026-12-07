
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.components.CustomButton
import com.example.crispie_pizza_moblie.ui.theme.DarkRed

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigate: (String) -> Unit
) {

    AppScaffold(
        selectedRoute = "profile",
        onNavigate = onNavigate
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {

            Text(
                text = "My Profile",
                fontSize = 26.sp,
                color = DarkRed
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "👤",
                fontSize = 64.sp
            )

            Text(
                text = "Pizza Lover",
                fontSize = 21.sp
            )

            Text("customer@example.com")

            Spacer(Modifier.height(24.dp))

            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {

                    Text("Account Information")

                    Text("Name: Pizza Lover")

                    Text("Email: customer@example.com")
                }
            }

            Spacer(Modifier.height(20.dp))

            CustomButton(
                text = "Log Out",
                onClick = onLogout
            )
        }
    }
}
