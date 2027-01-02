package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SolarNavy,
    onPrimary = Color.White,
    primaryContainer = SolarGoldContainer,
    onPrimaryContainer = SolarGoldOnContainer,
    secondary = SolarDiamond,
    onSecondary = Color.White,
    secondaryContainer = SolarDiamondContainer,
    onSecondaryContainer = SolarDiamondOnContainer,
    tertiary = SolarEmerald,
    onTertiary = Color.White,
    tertiaryContainer = SolarEmeraldContainer,
    onTertiaryContainer = SolarEmeraldOnContainer,
    background = SolarIvory,
    onBackground = SolarTextPrimary,
    surface = SolarCardWhite,
    onSurface = SolarTextPrimary,
    surfaceVariant = SolarSurfaceWarm,
    onSurfaceVariant = SolarTextSecondary,
    outline = SolarBorder,
    outlineVariant = SolarBorder,
    error = SolarError,
    errorContainer = SolarErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = SolarGoldBright,
    onPrimary = Color(0xFF2B1A00),
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = SolarGoldContainer,
    secondary = SolarDiamondBright,
    onSecondary = Color(0xFF002438),
    secondaryContainer = DarkDiamondContainer,
    onSecondaryContainer = SolarDiamondContainer,
    tertiary = Color(0xFF4ADE80),
    onTertiary = Color(0xFF052E16),
    tertiaryContainer = DarkEmeraldContainer,
    onTertiaryContainer = SolarEmeraldContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFF97066),
    errorContainer = Color(0xFF4B1410)
)

private val SolarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SolarSafaiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SolarShapes,
        content = content
    )
}
