package com.example.kideco.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = BlueIncome,
    secondary = GreenSavings,
    tertiary = OrangeDebt,
    error = CoralExpense,
    background = BackgroundLight,
    surface = SurfaceLight,
)

private val DarkColors = darkColorScheme(
    primary = BlueIncome,
    secondary = GreenSavings,
    tertiary = OrangeDebt,
    error = CoralExpense,
    background = BackgroundDark,
    surface = SurfaceDark,
)

@Composable
fun KidEcoTheme(
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content,
    )
}
