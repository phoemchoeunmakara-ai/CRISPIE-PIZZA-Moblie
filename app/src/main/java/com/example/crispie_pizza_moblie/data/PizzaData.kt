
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

                if (snapshot == null) {
                    Log.e(TAG, "Snapshot is null")
                    return@addSnapshotListener
                }

                Log.d(TAG, "Firestore documents: ${snapshot.documents.size}")

                val loadedPizzas = snapshot.documents.mapNotNull { document ->

                    val id = (document.get("id") as? Number)?.toInt()
                    val name = document.getString("name")

                    if (id == null || name.isNullOrBlank()) {
                        Log.e(
                            TAG,
                            "Skipped document: ${document.id}, id=$id, name=$name"
                        )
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
}
