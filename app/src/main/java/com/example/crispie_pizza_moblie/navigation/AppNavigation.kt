
package com.example.crispie_pizza_moblie.navigation

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.crispie_pizza_moblie.data.PizzaData

import com.example.crispie_pizza_moblie.screens.LoginScreen
import com.example.crispie_pizza_moblie.screens.CrisPieRegisterScreen
import com.example.crispie_pizza_moblie.screens.HomeScreen
import com.example.crispie_pizza_moblie.screens.MenuScreen
import com.example.crispie_pizza_moblie.screens.CustomizeScreen
import com.example.crispie_pizza_moblie.screens.CartScreen
import com.example.crispie_pizza_moblie.screens.ProfileScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // LOGIN SCREEN
        composable("login") {
            LoginScreen(
                onLogin = {
                    navController.navigate("home") {
                        popUpTo("login") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate("register")
                }
            )
        }

        // REGISTER SCREEN
        composable("register") {
            CrisPieRegisterScreen(
                onRegister = { email, password ->

                    // Registration navigation
                    // Firebase Authentication can be connected here.

                    navController.navigate("home") {
                        popUpTo("login") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // HOME SCREEN
        composable("home") {
            HomeScreen(
                onMenu = {
                    navController.navigate("menu")
                },
                onPizzaClick = { pizzaId ->
                    navController.navigate("customize/$pizzaId")
                },
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }

        // MENU SCREEN
        composable("menu") {
            MenuScreen(
                onPizzaClick = { pizzaId ->
                    navController.navigate("customize/$pizzaId")
                },
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }

        // CUSTOMIZE SCREEN
        composable(
            route = "customize/{pizzaId}",
            arguments = listOf(
                navArgument("pizzaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val pizzaId =
                backStackEntry.arguments?.getInt("pizzaId") ?: 0

            val selectedPizza = PizzaData.pizzas.find {
                it.id == pizzaId
            }

            if (selectedPizza != null) {
                CustomizeScreen(
                    pizza = selectedPizza,
                    onBack = {
                        navController.popBackStack()
                    },
                    onAdded = {
                        navController.navigate("cart")
                    }
                )
            } else {
                Text("Pizza not found")
            }
        }

        // CART SCREEN
        composable("cart") {
            CartScreen(
                onBack = {
                    navController.popBackStack()
                },
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }

        // PROFILE SCREEN
        composable("profile") {
            ProfileScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }
    }
}
