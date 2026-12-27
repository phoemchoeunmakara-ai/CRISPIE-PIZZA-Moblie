
package com.example.crispie_pizza_moblie.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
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
import com.example.crispie_pizza_moblie.screens.AdminDashboardScreen
import com.example.crispie_pizza_moblie.screens.MyOrdersScreen

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val context = LocalContext.current

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // LOGIN SCREEN
        composable("login") {

            LoginScreen(

                onLogin = { email, password ->

                    auth.signInWithEmailAndPassword(
                        email,
                        password
                    ).addOnSuccessListener { result ->

                        val uid = result.user?.uid

                        if (uid == null) {

                            Toast.makeText(
                                context,
                                "Login failed. User not found.",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {

                            db.collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener { document ->

                                    if (document.exists()) {

                                        val role = document.getString("role")

                                        val destination = when (role) {
                                            "admin" -> "admin"
                                            "user" -> "home"
                                            else -> null
                                        }

                                        if (destination != null) {

                                            navController.navigate(destination) {
                                                popUpTo("login") {
                                                    inclusive = true
                                                }
                                                launchSingleTop = true
                                            }

                                            Toast.makeText(
                                                context,
                                                "Welcome back!",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                        } else {

                                            auth.signOut()

                                            Toast.makeText(
                                                context,
                                                "Invalid user role.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }

                                    } else {

                                        auth.signOut()

                                        Toast.makeText(
                                            context,
                                            "User profile not found in Firestore.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }

                                }.addOnFailureListener { exception ->

                                    Toast.makeText(
                                        context,
                                        "Failed to load profile: ${exception.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }

                    }.addOnFailureListener { exception ->

                        Toast.makeText(
                            context,
                            "Login failed: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()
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

                onRegister = { name, email, phone, password ->

                    auth.createUserWithEmailAndPassword(
                        email,
                        password
                    ).addOnSuccessListener { result ->

                        val uid = result.user?.uid

                        if (uid != null) {

                            val user = hashMapOf(
                                "uid" to uid,
                                "name" to name,
                                "email" to email,
                                "phone" to phone,
                                "role" to "user"
                            )

                            db.collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener {

                                    Toast.makeText(
                                        context,
                                        "Account created successfully!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    navController.navigate("home") {
                                        popUpTo("login") {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }

                                }.addOnFailureListener { exception ->

                                    result.user?.delete()

                                    Toast.makeText(
                                        context,
                                        "Failed to save user: ${exception.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }

                        } else {

                            Toast.makeText(
                                context,
                                "Could not get user ID.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    }.addOnFailureListener { exception ->

                        Toast.makeText(
                            context,
                            "Registration failed: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },

                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // CUSTOMER HOME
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

        // ADMIN DASHBOARD
        composable("admin") {

            AdminDashboardScreen(

                onManageOrders = {
                    Toast.makeText(
                        context,
                        "Order management coming next!",
                        Toast.LENGTH_SHORT
                    ).show()
                },

                onManageMenu = {
                    Toast.makeText(
                        context,
                        "Menu management coming next!",
                        Toast.LENGTH_SHORT
                    ).show()
                },

                onLogout = {

                    auth.signOut()

                    navController.navigate("login") {
                        popUpTo("admin") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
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

                    auth.signOut()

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

        // CUSTOMER ORDER HISTORY
        composable("orders") {

            MyOrdersScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
