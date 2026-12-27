
package com.example.crispie_pizza_moblie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import com.example.crispie_pizza_moblie.navigation.AppNavigation
import com.example.crispie_pizza_moblie.ui.theme.CrispiePizzaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CrispiePizzaTheme {
                AppNavigation()
            }
        }
    }
}
