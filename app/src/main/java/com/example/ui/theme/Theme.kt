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

private val LightColors = lightColorScheme(
    primary = AtlasNavy,
    onPrimary = Color.White,
    primaryContainer = AtlasNavyContainer,
    onPrimaryContainer = AtlasNavy,
    secondary = AtlasTerracotta,
    onSecondary = Color.White,
    secondaryContainer = AtlasTerracottaContainer,
    onSecondaryContainer = Color(0xFF5D2A10),
    tertiary = AtlasSage,
    onTertiary = Color.White,
    tertiaryContainer = AtlasSageContainer,
    onTertiaryContainer = Color(0xFF103F3A),
    background = ParchmentBg,
    onBackground = InkPrimary,
    surface = ParchmentCard,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentLow,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = Color(0xFFF7F4EE),
    surfaceContainer = ParchmentLow,
    surfaceContainerHigh = Color(0xFFECE6DC),
    surfaceContainerHighest = Color(0xFFE4DDD1),
    outline = ParchmentBorderStrong,
    outlineVariant = ParchmentBorder,
    error = ErrorCrimson,
    errorContainer = ErrorContainerLight
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF0A1D2F),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkInk,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF2B1306),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = Color(0xFFFAD8C2),
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF072B27),
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = Color(0xFFC3ECE7),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = Color(0xFF0B131C),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF1A293B),
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF263A52),
    outline = DarkBorder,
    outlineVariant = Color(0xFF213247)
)

val UniAtlasShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UniAtlasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = UniAtlasTypography,
        shapes = UniAtlasShapes,
        content = content
    )
}
