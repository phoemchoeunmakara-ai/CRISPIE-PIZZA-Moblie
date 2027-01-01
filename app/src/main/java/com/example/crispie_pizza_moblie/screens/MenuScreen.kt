package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage

import com.example.crispie_pizza_moblie.components.AppScaffold
import com.example.crispie_pizza_moblie.components.PizzaCard
import com.example.crispie_pizza_moblie.data.PizzaData
import com.example.crispie_pizza_moblie.models.Pizza
import com.example.crispie_pizza_moblie.ui.theme.DarkRed

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

import java.util.UUID

private val PizzaOrange = Color(0xFFE9430A)
private val PizzaCream = Color(0xFFFFF3DE)
private val DialogBackground = Color(0xFFF3EDF5)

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

    // =========================
    // CHECK ADMIN ROLE
    // =========================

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
                        isAdmin =
                            document.getString("role") == "admin"
                    }
                }

            onDispose {
                registration.remove()
            }
        }
    }

    // =========================
    // FIRESTORE PIZZA LISTENER
    // =========================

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
                .background(PizzaCream)
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "Pizza Menu",
                fontSize = 26.sp,
                color = DarkRed,
                fontWeight = FontWeight.Bold
            )

            // =========================
            // ADMIN BUTTON
            // =========================

            if (isAdmin) {

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        actionMessage = null
                        showAddDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PizzaOrange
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

            // =========================
            // CATEGORY FILTER
            // =========================

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                categories.forEach { item ->

                    FilterChip(
                        selected = category == item,
                        onClick = {
                            category = item
                        },
                        label = {
                            Text(item)
                        }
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

            // =========================
            // PIZZA LIST
            // =========================

            if (visiblePizzas.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = when {
                            loadError != null ->
                                "Could not load pizzas"

                            PizzaData.pizzas.isEmpty() ->
                                "Loading pizzas..."

                            else ->
                                "No pizzas available"
                        }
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

                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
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
                                        colors =
                                            ButtonDefaults.outlinedButtonColors(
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

    // =========================
    // ADD PIZZA DIALOG
    // =========================

    if (showAddDialog) {

        PizzaEditorDialog(
            existingPizza = null,

            onDismiss = {
                showAddDialog = false
            },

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

    // =========================
    // EDIT PIZZA DIALOG
    // =========================

    editingPizza?.let { pizza ->

        PizzaEditorDialog(
            existingPizza = pizza,

            onDismiss = {
                editingPizza = null
            },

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

    // =========================
    // DELETE PIZZA DIALOG
    // =========================

    deletingPizza?.let { pizza ->

        AlertDialog(
            onDismissRequest = {
                deletingPizza = null
            },

            title = {
                Text("Delete pizza?")
            },

            text = {
                Text(
                    "Are you sure you want to delete ${pizza.name}?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        PizzaData.deletePizza(
                            pizzaId = pizza.id,

                            onSuccess = {
                                actionMessage =
                                    "Pizza deleted successfully!"
                                deletingPizza = null
                            },

                            onError = {
                                actionMessage = it
                                deletingPizza = null
                            }
                        )
                    }
                ) {
                    Text(
                        "Delete",
                        color = Color.Red
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        deletingPizza = null
                    }
                ) {
                    Text("Keep pizza")
                }
            }
        )
    }
}

// ======================================================
// PIZZA EDITOR DIALOG
// ======================================================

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
        mutableStateOf(
            existingPizza?.price?.toString() ?: ""
        )
    }

    var category by remember(existingPizza) {
        mutableStateOf(
            existingPizza?.category ?: "Classic"
        )
    }

    var imageUrl by remember(existingPizza) {
        mutableStateOf(existingPizza?.imageUrl ?: "")
    }

    var selectedImage by remember {
        mutableStateOf<android.net.Uri?>(null)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var isUploading by remember {
        mutableStateOf(false)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    val categories = listOf(
        "Classic",
        "Seafood",
        "Special",
        "Vegetarian"
    )

    val imagePicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null) {
                selectedImage = uri
                error = null
            }
        }

    val storage = remember {
        FirebaseStorage.getInstance()
    }

    fun savePizza(finalImageUrl: String) {

        val parsedPrice = price.toDoubleOrNull()

        when {

            name.isBlank() -> {
                error = "Please enter a pizza name."
            }

            parsedPrice == null || parsedPrice <= 0.0 -> {
                error = "Please enter a valid price."
            }

            else -> {

                isSaving = true
                error = null

                onSave(
                    name.trim(),
                    description.trim(),
                    parsedPrice,
                    category,
                    finalImageUrl.trim()
                )
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isUploading && !isSaving) {
                onDismiss()
            }
        },

        shape = RoundedCornerShape(26.dp),

        containerColor = DialogBackground,

        title = {

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = if (existingPizza == null)
                        "Add New Pizza"
                    else
                        "Edit Pizza",

                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkRed
                )

                Text(
                    "Create something delicious!",
                    fontSize = 12.sp,
                    color = Color(0xFF777078)
                )
            }
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // PIZZA PHOTO

                Text(
                    "Pizza Photo",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkRed,
                    fontSize = 13.sp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .background(
                            Color(0xFFFFF9F5),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = !isUploading && !isSaving) {
                            imagePicker.launch("image/*")
                        },

                    contentAlignment = Alignment.Center
                ) {

                    val previewModel: Any? =
                        selectedImage
                            ?: imageUrl.takeIf { it.isNotBlank() }

                    if (previewModel != null) {

                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Pizza preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),

                            color = PizzaOrange,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "Change photo",
                                color = Color.White,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 6.dp
                                )
                            )
                        }

                    } else {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = PizzaOrange,
                                modifier = Modifier.size(38.dp)
                            )

                            Text(
                                "Add Pizza Photo",
                                fontWeight = FontWeight.Bold,
                                color = DarkRed
                            )

                            Text(
                                "Tap to choose from gallery",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // NAME

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = {
                        Text("Pizza name")
                    },
                    placeholder = {
                        Text("e.g. Spicy Chicken Pizza")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isUploading && !isSaving
                )

                // DESCRIPTION

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("Description")
                    },
                    placeholder = {
                        Text("Describe your delicious pizza...")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isUploading && !isSaving
                )

                // PRICE

                OutlinedTextField(
                    value = price,
                    onValueChange = {
                        price = it
                        error = null
                    },
                    label = {
                        Text("Price")
                    },
                    placeholder = {
                        Text("0.00")
                    },
                    prefix = {
                        Text("$")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isUploading && !isSaving
                )

                // CATEGORY

                Text(
                    "Category",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkRed
                )

                categories.forEach { item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                enabled = !isUploading && !isSaving
                            ) {
                                category = item
                            }
                            .background(
                                if (category == item)
                                    Color(0xFFFFE1D5)
                                else
                                    Color(0xFFFFF9F5),

                                RoundedCornerShape(10.dp)
                            )
                            .padding(
                                horizontal = 8.dp,
                                vertical = 2.dp
                            ),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = category == item,

                            onClick = {
                                category = item
                            },

                            enabled = !isUploading && !isSaving,

                            colors = RadioButtonDefaults.colors(
                                selectedColor = DarkRed
                            )
                        )

                        Text(
                            item,
                            fontSize = 13.sp,
                            color = Color(0xFF443B40)
                        )
                    }
                }

                // ERROR

                if (error != null) {

                    Text(
                        text = error ?: "",
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                if (isUploading) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = PizzaOrange
                    )

                    Text(
                        "Uploading pizza photo...",
                        fontSize = 12.sp,
                        color = DarkRed
                    )
                }
            }
        },

        confirmButton = {

            Button(
                enabled = !isUploading && !isSaving,

                onClick = {

                    val parsedPrice = price.toDoubleOrNull()

                    when {

                        name.isBlank() -> {
                            error = "Please enter a pizza name."
                        }

                        parsedPrice == null || parsedPrice <= 0.0 -> {
                            error = "Please enter a valid price."
                        }

                        selectedImage != null -> {

                            isUploading = true
                            error = null

                            val imageRef = storage.reference
                                .child(
                                    "pizza_images/${UUID.randomUUID()}.jpg"
                                )

                            imageRef
                                .putFile(selectedImage!!)
                                .continueWithTask { task ->

                                    if (!task.isSuccessful) {
                                        throw task.exception
                                            ?: Exception(
                                                "Image upload failed."
                                            )
                                    }

                                    imageRef.downloadUrl
                                }
                                .addOnSuccessListener { uri ->

                                    isUploading = false
                                    savePizza(uri.toString())
                                }
                                .addOnFailureListener { exception ->

                                    isUploading = false

                                    error =
                                        exception.localizedMessage
                                            ?: "Failed to upload pizza photo."
                                }
                        }

                        else -> {
                            savePizza(imageUrl)
                        }
                    }
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = PizzaOrange
                ),

                shape = RoundedCornerShape(14.dp)
            ) {

                if (isUploading || isSaving) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        "Save",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss,
                enabled = !isUploading && !isSaving
            ) {

                Text(
                    "Cancel",
                    color = DarkRed
                )
            }
        }
    )
}




