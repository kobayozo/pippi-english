package com.englishtrainer.automotive.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BrightColors = lightColorScheme(
    primary = Color(0xFFE85D4C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD3),
    onPrimaryContainer = Color(0xFF3F0A06),
    secondary = Color(0xFF1F8A7A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8F5EC),
    onSecondaryContainer = Color(0xFF06332C),
    tertiary = Color(0xFFF0A202),
    background = Color(0xFFFFF6F1),
    onBackground = Color(0xFF2C2420),
    surface = Color(0xFFFFF6F1),
    onSurface = Color(0xFF2C2420),
    surfaceVariant = Color(0xFFFFE4D6),
    onSurfaceVariant = Color(0xFF6B5E57),
    surfaceContainerHigh = Color(0xFFFFE8DE),
    surfaceContainer = Color(0xFFFFEFE8)
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 18.sp)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun EnglishTrainerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BrightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
