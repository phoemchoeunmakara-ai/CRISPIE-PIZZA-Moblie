
package com.example.crispie_pizza_moblie.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crispie_pizza_moblie.ui.theme.DarkRed
import com.example.crispie_pizza_moblie.ui.theme.OrangeRed

private val RegisterCream = Color(0xFFFFF5E6)

@Composable
fun CrisPieRegisterScreen(
    onRegister: (String, String, String, String) -> Unit,
    onLoginClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var error by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RegisterCream)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(35.dp))

        Surface(
            modifier = Modifier.size(75.dp),
            shape = RoundedCornerShape(24.dp),
            color = DarkRed
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.LocalPizza,
                    contentDescription = "Pizza",
                    tint = Color.White,
                    modifier = Modifier.size(45.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            "CRISPIE PIZZA",
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkRed,
            letterSpacing = 1.sp
        )

        Text(
            "Join our pizza family!",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(32.dp))

        Column(Modifier.fillMaxWidth()) {
            Text(
                "Create Account 🍕",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DarkRed
            )

            Spacer(Modifier.height(5.dp))

            Text(
                "Create your account and enjoy delicious pizza.",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }

        Spacer(Modifier.height(22.dp))

        // FULL NAME
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Full Name") },
            leadingIcon = {
                Icon(Icons.Default.Person, null)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DarkRed,
                focusedLabelColor = DarkRed
            )
        )

        Spacer(Modifier.height(13.dp))

        // EMAIL
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email Address") },
            leadingIcon = {
                Icon(Icons.Default.Email, null)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DarkRed,
                focusedLabelColor = DarkRed
            )
        )

        Spacer(Modifier.height(13.dp))

        // PHONE NUMBER
        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it.filter { char ->
                    char.isDigit() || char == '+'
                }
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Phone Number") },
            leadingIcon = {
                Icon(Icons.Default.Phone, null)
            },
            placeholder = { Text("0123456789") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DarkRed,
                focusedLabelColor = DarkRed
            )
        )

        Spacer(Modifier.height(13.dp))

        // PASSWORD
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            leadingIcon = {
                Icon(Icons.Default.Lock, null)
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Icon(
                        if (passwordVisible)
                            Icons.Default.VisibilityOff
                        else
                            Icons.Default.Visibility,
                        contentDescription = "Toggle password"
                    )
                }
            },
            visualTransformation = if (passwordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DarkRed,
                focusedLabelColor = DarkRed
            )
        )

        Spacer(Modifier.height(13.dp))

        // CONFIRM PASSWORD
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirm Password") },
            leadingIcon = {
                Icon(Icons.Default.Lock, null)
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        confirmVisible = !confirmVisible
                    }
                ) {
                    Icon(
                        if (confirmVisible)
                            Icons.Default.VisibilityOff
                        else
                            Icons.Default.Visibility,
                        contentDescription = "Toggle confirm password"
                    )
                }
            },
            visualTransformation = if (confirmVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DarkRed,
                focusedLabelColor = DarkRed
            )
        )

        // ERROR MESSAGE
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(22.dp))

        // CREATE ACCOUNT BUTTON
        Button(
            onClick = {
                when {
                    name.isBlank() ||
                            email.isBlank() ||
                            phone.isBlank() ||
                            password.isBlank() ||
                            confirmPassword.isBlank() -> {
                        error = "Please fill in all fields."
                    }

                    !Patterns.EMAIL_ADDRESS
                        .matcher(email.trim())
                        .matches() -> {
                        error = "Please enter a valid email."
                    }

                    phone.count { it.isDigit() } < 8 -> {
                        error = "Please enter a valid phone number."
                    }

                    phone.count { it.isDigit() } > 15 -> {
                        error = "Phone number is too long."
                    }

                    password.length < 6 -> {
                        error = "Password must be at least 6 characters."
                    }

                    password != confirmPassword -> {
                        error = "Passwords do not match."
                    }

                    else -> {
                        error = ""

                        // SEND NAME + EMAIL + PHONE + PASSWORD
                        onRegister(
                            name.trim(),
                            email.trim(),
                            phone.trim(),
                            password
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrangeRed
            )
        ) {
            Text(
                "CREATE ACCOUNT",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        TextButton(onClick = onLoginClick) {
            Text(
                "Already have an account? Login",
                color = DarkRed,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(25.dp))
    }
}
