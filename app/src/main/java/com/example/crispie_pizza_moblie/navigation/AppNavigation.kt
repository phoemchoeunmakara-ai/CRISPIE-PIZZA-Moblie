
package com.example.crispie_pizza_moblie.navigation

import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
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
import com.example.crispie_pizza_moblie.screens.MyOrdersScreen
import com.example.crispie_pizza_moblie.screens.AdminDashboardScreen
import com.example.crispie_pizza_moblie.screens.AdminOrdersScreen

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

        // LOGIN
        composable("login") {
            LoginScreen(
                onLogin = { email, password ->
                    auth.signInWithEmailAndPassword(
                        email.trim(),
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

                                    val role = document.getString("role")

                                    if (document.exists() &&
                                        (role == "admin" || role == "user")
                                    ) {
                                        navController.navigate("home") {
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
                                            "Invalid user profile or role.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                                .addOnFailureListener { exception ->
                                    auth.signOut()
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

        // REGISTER
        composable("register") {
            CrisPieRegisterScreen(
                onRegister = { name, email, phone, password ->
                    auth.createUserWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnSuccessListener { result ->

                        val uid = result.user?.uid

                        if (uid != null) {
                            val user = hashMapOf(
                                "uid" to uid,
                                "name" to name.trim(),
                                "email" to email.trim(),
                                "phone" to phone.trim(),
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
                                }
                                .addOnFailureListener { exception ->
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

        // SHARED HOME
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

        // SHARED MENU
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

        // CUSTOMIZE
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

            val selectedPizza =
                PizzaData.pizzas.find { it.id == pizzaId }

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

        // CUSTOMER CART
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

        // CUSTOMER PROFILE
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

        // OWNER: ORDERS DETAILS
        composable("adminOrders") {
            AdminOnlyContent(
                onDenied = {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = true
                        }
                    }
                }
            ) {
                AdminOrdersScreen(
                    onBack = {
                        navController.navigate("home") {
                            popUpTo("home")
                        }
                    }
                )
            }
        }

        // OWNER: DASHBOARD
        composable("owner") {
            AdminOnlyContent(
                onDenied = {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = true
                        }
                    }
                }
            ) {
                AdminDashboardScreen(
                    onManageOrders = {
                        navController.navigate("adminOrders")
                    },
                    onManageMenu = {
                        navController.navigate("menu")
                    },
                    onLogout = {
                        auth.signOut()
                        navController.navigate("login") {
                            popUpTo("home") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AdminOnlyContent(
    onDenied: () -> Unit,
    content: @Composable () -> Unit
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    var isAdmin by remember(uid) { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(uid) {
        if (uid == null) {
            isAdmin = false
        } else {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->
                    isAdmin = document.getString("role") == "admin"
                    if (isAdmin == false) {
                        onDenied()
                    }
                }
                .addOnFailureListener {
                    isAdmin = false
                    onDenied()
                }
        }
    }

    when (isAdmin) {
        true -> content()
        false -> Text("Access denied.")
        null -> Text("Checking owner access...")
    }
}
