
package com.example.crispie_pizza_moblie.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crispie_pizza_moblie.R

private val Cream = Color(0xFFFFF3E2)
private val Red = Color(0xFF921326)
private val Brown = Color(0xFF80685D)
private val BorderColor = Color(0xFFEBC9A8)
private val White = Color(0xFFFFFEFB)

private val ShrikhandFont = FontFamily(
    Font(R.font.shrikhand_regular, FontWeight.Normal)
)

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
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(35.dp))

        // =========================
        // CRISPIE BRANDING
        // =========================
// =========================
// CRISPIE BRANDING
// =========================

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Crispie stays in the same position
            Text(
                text = "Crispie",
                fontSize = 43.sp,
                fontFamily = ShrikhandFont,
                color = Red
            )

            // Move only P I Z Z A further down
            Spacer(Modifier.height(5.dp))

            Text(
                text = "P I Z Z A",
                fontSize = 15.sp,
                fontFamily = ShrikhandFont,
                color = Red,
                letterSpacing = 2.sp
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        // =========================
        // PIZZA IMAGE
        // =========================

        Image(
            painter = painterResource(
                id = R.drawable.crispie_login_pizza
            ),
            contentDescription = "Fresh Crispie pepperoni pizza",
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp),
            contentScale = ContentScale.Fit
        )

        // =========================
        // SLOGAN
        // =========================

        Text(
            text = "Good Pizza, Good Mood!",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 23.sp,
            fontFamily = ShrikhandFont,
            color = Red,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = "Fresh ingredients. Great taste. Always.",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 12.sp,
            fontFamily = ShrikhandFont,
            color = Brown,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        Spacer(Modifier.height(19.dp))

        // =========================
        // LOGIN AREA
        // =========================

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = White,
            shape = RoundedCornerShape(23.dp),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 17.dp,
                    vertical = 19.dp
                )
            ) {
                Text(
                    text = "Welcome Back! ",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = Red,
                    letterSpacing = (-0.5).sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Your favorite pizza is waiting for you.",
                    fontSize = 12.sp,
                    color = Brown
                )

                Spacer(Modifier.height(17.dp))

                // EMAIL
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        error = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Email address",
                            fontSize = 13.sp,
                            color = Brown
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = Red
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Red,
                        unfocusedBorderColor = BorderColor,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        cursorColor = Red
                    )
                )

                Spacer(Modifier.height(11.dp))

                // PASSWORD
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Password",
                            fontSize = 13.sp,
                            color = Brown
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = Red
                        )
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
                                contentDescription = "Toggle password visibility",
                                tint = Brown
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Red,
                        unfocusedBorderColor = BorderColor,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        cursorColor = Red
                    )
                )

                // ERROR MESSAGE
                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(16.dp))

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
                                onLogin(email.trim(), password)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(49.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Text(
                        text = "Log In",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(13.dp))

                // OR DIVIDER
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = BorderColor
                    )

                    Text(
                        text = "  OR  ",
                        color = Brown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = BorderColor
                    )
                }

                Spacer(Modifier.height(13.dp))

                // REGISTER BUTTON
                OutlinedButton(
                    onClick = onRegisterClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(47.dp),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(1.dp, Red),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Red
                    )
                ) {
                    Text(
                        text = "Create New Account",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        Text(
            text = "Made with love for pizza lovers",
            fontSize = 11.sp,
            color = Brown
        )

        Spacer(Modifier.height(18.dp))
    }
}
