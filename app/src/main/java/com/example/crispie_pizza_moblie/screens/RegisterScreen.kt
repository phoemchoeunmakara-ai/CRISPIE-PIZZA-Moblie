
package com.example.crispie_pizza_moblie.screens

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crispie_pizza_moblie.R
import com.example.crispie_pizza_moblie.ui.theme.DarkRed
import com.example.crispie_pizza_moblie.ui.theme.OrangeRed

// =========================
// COLORS AND FONT
// =========================

private val RegisterCream = Color(0xFFFFF4E5)
private val RegisterWhite = Color(0xFFFFFEFC)
private val RegisterBrown = Color(0xFF80685D)
private val RegisterBorder = Color(0xFFEADCCF)
private val RegisterLight = Color(0xFFFFF9F2)

private val ShrikhandFont = FontFamily(
    Font(R.font.shrikhand_regular)
)

// =========================
// REGISTER SCREEN
// =========================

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
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // =========================
        // BRAND HEADER
        // =========================

        Spacer(modifier = Modifier.height(55.dp))

        Surface(
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            color = DarkRed,
            shadowElevation = 7.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "🍕",
                    fontSize = 38.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "CRISPIE PIZZA",
            fontFamily = ShrikhandFont,
            fontSize = 30.sp,
            color = DarkRed,
            letterSpacing = 0.5.sp
        )


        Spacer(modifier = Modifier.height(20.dp))

        // =========================
        // WELCOME SECTION
        // =========================

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Create Account",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkRed
                )

                Spacer(modifier = Modifier.width(5.dp))


            }

            Spacer(modifier = Modifier.height(5.dp))


        }

        Spacer(modifier = Modifier.height(20.dp))

        // =========================
        // REGISTER CARD
        // =========================

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = RegisterWhite,
            shape = RoundedCornerShape(25.dp),
            shadowElevation = 5.dp
        ) {

            Column(
                modifier = Modifier.padding(
                    horizontal = 18.dp,
                    vertical = 20.dp
                )
            ) {

                Text(
                    text = "Your Information",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkRed
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Please enter your details below.",
                    fontSize = 11.sp,
                    color = RegisterBrown
                )

                Spacer(modifier = Modifier.height(19.dp))

                // FULL NAME

                RegisterInputField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = ""
                    },
                    placeholder = "Full Name",
                    icon = Icons.Default.Person,
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(12.dp))

                // EMAIL

                RegisterInputField(
                    value = email,
                    onValueChange = {
                        email = it
                        error = ""
                    },
                    placeholder = "Email Address",
                    icon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PHONE

                RegisterInputField(
                    value = phone,
                    onValueChange = {
                        phone = it.filter { char ->
                            char.isDigit() || char == '+'
                        }
                        error = ""
                    },
                    placeholder = "Phone Number",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PASSWORD

                RegisterInputField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = ""
                    },
                    placeholder = "Password",
                    icon = Icons.Default.Lock,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                    passwordVisible = passwordVisible,
                    onTogglePassword = {
                        passwordVisible = !passwordVisible
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // CONFIRM PASSWORD

                RegisterInputField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        error = ""
                    },
                    placeholder = "Confirm Password",
                    icon = Icons.Default.Lock,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    passwordVisible = confirmVisible,
                    onTogglePassword = {
                        confirmVisible = !confirmVisible
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Password must contain at least 6 characters.",
                    fontSize = 10.sp,
                    color = RegisterBrown
                )

                // ERROR MESSAGE

                if (error.isNotEmpty()) {

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // =========================
                // CREATE ACCOUNT BUTTON
                // =========================

                Button(
                    onClick = {

                        val digitCount = phone.count {
                            it.isDigit()
                        }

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
                                error = "Please enter a valid email address."
                            }

                            digitCount < 8 -> {
                                error = "Please enter a valid phone number."
                            }

                            digitCount > 15 -> {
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
                        .height(53.dp),

                    shape = RoundedCornerShape(18.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeRed
                    ),

                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 1.dp
                    )
                ) {

                    Text(
                        text = "CREATE ACCOUNT",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.width(9.dp))

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(19.dp))

                // =========================
                // DIVIDER
                // =========================

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = RegisterBorder
                    )

                    Text(
                        text = "  OR  ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = RegisterBrown
                    )

                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = RegisterBorder
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))

                // =========================
                // LOGIN BUTTON
                // =========================

                OutlinedButton(
                    onClick = onLoginClick,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),

                    shape = RoundedCornerShape(16.dp),

                    border = BorderStroke(
                        1.dp,
                        DarkRed
                    ),

                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DarkRed
                    )
                ) {

                    Text(
                        text = "Already have an account? ",
                        fontSize = 12.sp,
                        color = RegisterBrown
                    )

                    Text(
                        text = "Login",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))


    }
}


// ===================================
// REUSABLE INPUT FIELD
// ===================================

@Composable
private fun RegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,

        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),

        placeholder = {
            Text(
                text = placeholder,
                fontSize = 12.sp,
                color = RegisterBrown
            )
        },

        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DarkRed,
                modifier = Modifier.size(19.dp)
            )
        },

        trailingIcon = {
            if (onTogglePassword != null) {

                IconButton(
                    onClick = onTogglePassword
                ) {

                    Icon(
                        imageVector = if (passwordVisible)
                            Icons.Default.VisibilityOff
                        else
                            Icons.Default.Visibility,

                        contentDescription = "Toggle password visibility",
                        tint = RegisterBrown
                    )
                }
            }
        },

        visualTransformation = if (
            keyboardType == KeyboardType.Password &&
            !passwordVisible
        ) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },

        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
            capitalization = capitalization
        ),

        singleLine = true,

        shape = RoundedCornerShape(15.dp),

        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OrangeRed,
            unfocusedBorderColor = RegisterBorder,
            focusedContainerColor = RegisterLight,
            unfocusedContainerColor = RegisterLight,
            cursorColor = DarkRed
        )
    )
}
