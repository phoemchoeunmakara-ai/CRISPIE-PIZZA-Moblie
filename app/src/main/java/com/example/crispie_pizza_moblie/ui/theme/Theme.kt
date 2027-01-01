package com.example.crispie_pizza_moblie.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColors = lightColorScheme(

    primary = DarkRed,
    secondary = OrangeRed,

    background = Cream,
    surface = White,

    onPrimary = White,
    onSecondary = White,

    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun CrispiePizzaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = AppTypography,
        content = content
    )
}