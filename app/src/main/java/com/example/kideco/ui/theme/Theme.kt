package com.example.kideco.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = KidPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7E7FF),
    onPrimaryContainer = Color(0xFF292D89),
    secondary = IncomeGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF7EA),
    onSecondaryContainer = Color(0xFF0A5A3B),
    tertiary = GoalsBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDDEBFA),
    onTertiaryContainer = Color(0xFF174F89),
    error = ExpenseCoral,
    onError = Color.White,
    background = AppBackground,
    onBackground = AppText,
    surface = Color.White,
    onSurface = AppText,
    surfaceVariant = Color(0xFFEEF0F6),
    onSurfaceVariant = MutedText,
    outline = Color(0xFFD8DBE7),
)

private val DarkColors = darkColorScheme(
    primary = KidPrimaryDark,
    onPrimary = Color(0xFF171A63),
    primaryContainer = Color(0xFF35398B),
    onPrimaryContainer = Color(0xFFE7E7FF),
    secondary = Color(0xFF6DD9A8),
    secondaryContainer = Color(0xFF164F3A),
    tertiary = Color(0xFF8EC1FF),
    tertiaryContainer = Color(0xFF174F89),
    error = Color(0xFFFFA8A8),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = Color(0xFF282C39),
    onSurfaceVariant = Color(0xFFC5C8D4),
    outline = Color(0xFF424757),
)

private val KidTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
)

private val KidShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun KidEcoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = KidTypography,
        shapes = KidShapes,
        content = content,
    )
}
