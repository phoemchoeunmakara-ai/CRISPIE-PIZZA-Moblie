
package com.example.crispie_pizza_moblie.screens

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crispie_pizza_moblie.ui.theme.DarkRed
import com.example.crispie_pizza_moblie.ui.theme.OrangeRed

private val LoginCream = Color(0xFFFFF5E6)

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onRegisterClick: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var error by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginCream)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(Modifier.height(30.dp))

        // LOGO
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = DarkRed,
            modifier = Modifier.size(90.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.LocalPizza,
                    contentDescription = "Pizza Logo",
                    tint = Color.White,
                    modifier = Modifier.size(55.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "CRISPIE PIZZA",
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkRed,
            letterSpacing = 1.5.sp
        )

        Text(
            text = "Fresh, Hot & Delicious!",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(38.dp))

        // WELCOME
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Welcome Back! 👋",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkRed
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Login to continue ordering your favorite pizza.",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }

        Spacer(Modifier.height(25.dp))

        // EMAIL
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email Address") },
            placeholder = { Text("Enter your email") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DarkRed,
                focusedLabelColor = DarkRed,
                cursorColor = DarkRed
            )
        )

        Spacer(Modifier.height(16.dp))

        // PASSWORD
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                error = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            placeholder = { Text("Enter your password") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null)
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Icon(
                        imageVector = if (passwordVisible)
                            Icons.Default.VisibilityOff
                        else
                            Icons.Default.Visibility,
                        contentDescription = "Toggle password visibility"
                    )
                }
            },
            visualTransformation = if (passwordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DarkRed,
                focusedLabelColor = DarkRed,
                cursorColor = DarkRed
            )
        )

        Spacer(Modifier.height(12.dp))

        // ERROR MESSAGE
        if (error.isNotEmpty()) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(22.dp))

        // LOGIN BUTTON
        Button(
            onClick = {
                when {
                    email.isBlank() || password.isBlank() -> {
                        error = "Please enter your email and password."
                    }

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim()).matches() -> {
                        error = "Please enter a valid email address."
                    }

                    else -> {
                        error = ""

                        // SEND EMAIL AND PASSWORD TO FIREBASE
                        onLogin(
                            email.trim(),
                            password
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrangeRed
            )
        ) {
            Text(
                text = "LOGIN",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(20.dp))

        // REGISTER LINK
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Don't have an account?",
                color = Color.Gray,
                fontSize = 14.sp
            )

            TextButton(onClick = onRegisterClick) {
                Text(
                    text = "Create Account",
                    color = DarkRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        Text(
            text = "♥ Made with love for pizza lovers",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))
    }
}
