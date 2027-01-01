
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.components.PizzaCard
import com.example.crispie_pizza_moblie.data.PizzaData
import com.example.crispie_pizza_moblie.models.Pizza
import com.example.crispie_pizza_moblie.ui.theme.DarkRed
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun MenuScreen(
    onPizzaClick: (Int) -> Unit,
    onNavigate: (String) -> Unit
) {
    var category by remember { mutableStateOf("All") }
    var loadError by remember { mutableStateOf<String?>(null) }

    var isAdmin by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingPizza by remember { mutableStateOf<Pizza?>(null) }
    var deletingPizza by remember { mutableStateOf<Pizza?>(null) }
    var actionMessage by remember { mutableStateOf<String?>(null) }

    // Check the current user's role
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    DisposableEffect(uid) {
        if (uid == null) {
            isAdmin = false
            onDispose { }
        } else {
            val registration = FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .addSnapshotListener { document, error ->
                    if (error == null && document != null) {
                        isAdmin = document.getString("role") == "admin"
                    }
                }

            onDispose {
                registration.remove()
            }
        }
    }

    // Listen to live pizza data
    DisposableEffect(Unit) {
        val registration = PizzaData.listenPizzas { error ->
            loadError = error
        }

        onDispose {
            registration.remove()
        }
    }

    val categories = listOf(
        "All",
        "Classic",
        "Seafood",
        "Special",
        "Vegetarian"
    )

    val visiblePizzas = PizzaData.pizzas.filter { pizza ->
        pizza.available &&
                (category == "All" || pizza.category == category)
    }

    AppScaffold(
        selectedRoute = "menu",
        onNavigate = onNavigate
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF3DE))
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                "Pizza Menu",
                fontSize = 26.sp,
                color = DarkRed,
                fontWeight = FontWeight.Bold
            )

            if (isAdmin) {
                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        actionMessage = null
                        showAddDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE9430A)
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        "+ Add New Pizza",
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    "OWNER MODE · You can manage the pizza menu",
                    color = Color(0xFF39845A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (loadError != null) {
                Text(
                    text = loadError ?: "",
                    color = Color.Red
                )
            }

            if (actionMessage != null) {
                Text(
                    text = actionMessage ?: "",
                    color = DarkRed,
                    fontSize = 12.sp
                )
            }

            if (visiblePizzas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (loadError != null)
                            "Could not load pizzas"
                        else if (PizzaData.pizzas.isEmpty())
                            "Loading pizzas..."
                        else
                            "No pizzas available"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = visiblePizzas,
                        key = { it.id }
                    ) { pizza ->

                        Column {
                            PizzaCard(pizza) {
                                onPizzaClick(pizza.id)
                            }

                            if (isAdmin) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            editingPizza = pizza
                                            actionMessage = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Edit Pizza")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            deletingPizza = pizza
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color.Red
                                        )
                                    ) {
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        PizzaEditorDialog(
            existingPizza = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, description, price, category, imageUrl ->

                PizzaData.addPizza(
                    name = name,
                    description = description,
                    price = price,
                    category = category,
                    imageUrl = imageUrl,
                    onSuccess = {
                        actionMessage = "Pizza added successfully!"
                        showAddDialog = false
                    },
                    onError = {
                        actionMessage = it
                    }
                )
            }
        )
    }

    editingPizza?.let { pizza ->
        PizzaEditorDialog(
            existingPizza = pizza,
            onDismiss = { editingPizza = null },
            onSave = { name, description, price, category, imageUrl ->

                PizzaData.updatePizza(
                    pizza = pizza.copy(
                        name = name,
                        description = description,
                        price = price,
                        category = category,
                        imageUrl = imageUrl
                    ),
                    onSuccess = {
                        actionMessage = "Pizza updated successfully!"
                        editingPizza = null
                    },
                    onError = {
                        actionMessage = it
                    }
                )
            }
        )
    }

    deletingPizza?.let { pizza ->
        AlertDialog(
            onDismissRequest = { deletingPizza = null },
            title = { Text("Delete pizza?") },
            text = {
                Text("Are you sure you want to delete ${pizza.name}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        PizzaData.deletePizza(
                            pizzaId = pizza.id,
                            onSuccess = {
                                actionMessage = "Pizza deleted successfully!"
                                deletingPizza = null
                            },
                            onError = {
                                actionMessage = it
                                deletingPizza = null
                            }
                        )
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPizza = null }) {
                    Text("Keep pizza")
                }
            }
        )
    }
}

@Composable
private fun PizzaEditorDialog(
    existingPizza: Pizza?,
    onDismiss: () -> Unit,
    onSave: (
        String,
        String,
        Double,
        String,
        String
    ) -> Unit
) {
    var name by remember(existingPizza) {
        mutableStateOf(existingPizza?.name ?: "")
    }

    var description by remember(existingPizza) {
        mutableStateOf(existingPizza?.description ?: "")
    }

    var price by remember(existingPizza) {
        mutableStateOf(existingPizza?.price?.toString() ?: "")
    }

    var category by remember(existingPizza) {
        mutableStateOf(existingPizza?.category ?: "Classic")
    }

    var imageUrl by remember(existingPizza) {
        mutableStateOf(existingPizza?.imageUrl ?: "")
    }

    var error by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "Classic",
        "Seafood",
        "Special",
        "Vegetarian"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingPizza == null) "Add New Pizza"
                else "Edit Pizza",
                color = DarkRed,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Pizza name") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price") },
                    singleLine = true
                )

                Text("Category", fontWeight = FontWeight.Bold)

                categories.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = category == item,
                            onClick = { category = item }
                        )
                        Text(item)
                    }
                }

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    singleLine = true
                )

                if (error != null) {
                    Text(error!!, color = Color.Red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedPrice = price.toDoubleOrNull()

                    when {
                        name.isBlank() ->
                            error = "Enter a pizza name."

                        parsedPrice == null || parsedPrice <= 0.0 ->
                            error = "Enter a valid price."

                        else ->
                            onSave(
                                name.trim(),
                                description.trim(),
                                parsedPrice,
                                category,
                                imageUrl.trim()
                            )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE9430A)
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
