package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VertexCyanGlow,
    onPrimary = VertexNavyDark,
    primaryContainer = VertexPrimaryBlue,
    onPrimaryContainer = Color.White,
    secondary = VertexCyan,
    onSecondary = VertexNavyDark,
    secondaryContainer = VertexSurfaceVariantDark,
    onSecondaryContainer = VertexCyanGlow,
    tertiary = VertexGoldLight,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = VertexGoldLight,
    background = VertexNavyDark,
    onBackground = Color(0xFFF1F5F9),
    surface = VertexSurfaceDark,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = VertexSurfaceCardDark,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    error = VertexRose,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = VertexPrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = VertexPrimaryBlue,
    secondary = VertexCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = VertexGold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF92400E),
    background = VertexLightBg,
    onBackground = Color(0xFF0F172A),
    surface = VertexLightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = VertexLightSurfaceVariant,
    onSurfaceVariant = Color(0xFF64748B),
    outline = VertexBorderLight,
    error = VertexRose,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep Vertex Academy branding
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun VertexAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) = MyApplicationTheme(darkTheme = darkTheme, dynamicColor = false, content = content)

