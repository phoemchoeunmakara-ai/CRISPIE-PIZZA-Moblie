
package com.example.crispie_pizza_moblie.data

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.example.crispie_pizza_moblie.models.Pizza
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object PizzaData {

    val pizzas = mutableStateListOf<Pizza>()

    private const val TAG = "PizzaData"
    private const val COLLECTION_NAME = "pizzas"

    private val db = FirebaseFirestore.getInstance()

    fun listenPizzas(
        onError: (String) -> Unit = {}
    ): ListenerRegistration {

        return db.collection(COLLECTION_NAME)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Log.e(TAG, "Firestore error", error)
                    onError(error.message ?: "Failed to load pizzas")
                    return@addSnapshotListener
                }

                if (snapshot == null) return@addSnapshotListener

                val loadedPizzas = snapshot.documents.mapNotNull { document ->

                    val id = (document.get("id") as? Number)?.toInt()
                    val name = document.getString("name")

                    if (id == null || name.isNullOrBlank()) {
                        Log.e(TAG, "Invalid pizza document: ${document.id}")
                        return@mapNotNull null
                    }

                    Pizza(
                        id = id,
                        name = name,
                        description = document.getString("description") ?: "",
                        price = (document.get("price") as? Number)?.toDouble() ?: 0.0,
                        category = document.getString("category") ?: "Classic",
                        imageUrl = document.getString("imageUrl") ?: "",
                        available = document.getBoolean("available") ?: true
                    )
                }.sortedBy { it.id }

                pizzas.clear()
                pizzas.addAll(loadedPizzas)

                Log.d(TAG, "Valid pizzas loaded: ${pizzas.size}")
            }
    }

    // ADD PIZZA
    fun addPizza(
        name: String,
        description: String,
        price: Double,
        category: String,
        imageUrl: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (name.isBlank() || price <= 0.0) {
            onError("Enter a pizza name and a valid price.")
            return
        }

        db.collection(COLLECTION_NAME)
            .get()
            .addOnSuccessListener { snapshot ->

                val nextId = (snapshot.documents
                    .mapNotNull { (it.get("id") as? Number)?.toInt() }
                    .maxOrNull() ?: 0) + 1

                val pizzaData = hashMapOf(
                    "id" to nextId,
                    "name" to name.trim(),
                    "description" to description.trim(),
                    "price" to price,
                    "category" to category,
                    "imageUrl" to imageUrl.trim(),
                    "available" to true
                )

                db.collection(COLLECTION_NAME)
                    .document(nextId.toString())
                    .set(pizzaData)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener {
                        onError(it.localizedMessage ?: "Could not add pizza.")
                    }
            }
            .addOnFailureListener {
                onError(it.localizedMessage ?: "Could not create pizza.")
            }
    }

    // EDIT PIZZA
    fun updatePizza(
        pizza: Pizza,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_NAME)
            .whereEqualTo("id", pizza.id)
            .get()
            .addOnSuccessListener { snapshot ->

                if (snapshot.isEmpty) {
                    onError("Pizza not found.")
                    return@addOnSuccessListener
                }

                val updates = mapOf(
                    "name" to pizza.name,
                    "description" to pizza.description,
                    "price" to pizza.price,
                    "category" to pizza.category,
                    "imageUrl" to pizza.imageUrl,
                    "available" to pizza.available
                )

                val batch = db.batch()

                snapshot.documents.forEach { document ->
                    batch.update(document.reference, updates)
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener {
                        onError(it.localizedMessage ?: "Could not update pizza.")
                    }
            }
            .addOnFailureListener {
                onError(it.localizedMessage ?: "Could not find pizza.")
            }
    }

    // DELETE PIZZA
    fun deletePizza(
        pizzaId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection(COLLECTION_NAME)
            .whereEqualTo("id", pizzaId)
            .get()
            .addOnSuccessListener { snapshot ->

                if (snapshot.isEmpty) {
                    onError("Pizza not found.")
                    return@addOnSuccessListener
                }

                val batch = db.batch()

                snapshot.documents.forEach { document ->
                    batch.delete(document.reference)
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener {
                        onError(it.localizedMessage ?: "Could not delete pizza.")
                    }
            }
            .addOnFailureListener {
                onError(it.localizedMessage ?: "Could not find pizza.")
            }
    }
}
