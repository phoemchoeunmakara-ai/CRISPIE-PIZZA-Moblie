
package com.example.crispie_pizza_moblie.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import coil.compose.AsyncImage

import com.example.crispie_pizza_moblie.models.Pizza
import com.example.crispie_pizza_moblie.ui.theme.SoftPeach

@Composable
fun PizzaCard(
    pizza: Pizza,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = SoftPeach
        )
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Real pizza image from ImgBB
            if (pizza.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = pizza.imageUrl,
                    contentDescription = pizza.name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = pizza.emoji,
                    fontSize = 42.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = pizza.name,
                    fontSize = 16.sp,
                    color = Color(0xFF30231F)
                )

                Text(
                    text = pizza.description,
                    fontSize = 12.sp,
                    color = Color(0xFF66534B)
                )

                Text(
                    text = "$${"%.2f".format(pizza.price)}",
                    fontSize = 15.sp,
                    color = Color(0xFF8F1018)
                )
            }

            Text(
                text = "+",
                fontSize = 26.sp,
                color = Color(0xFF8F1018)
            )
        }
    }
}
