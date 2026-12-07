package com.aashir.universe

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF8B5CF6)
val Blue = Color(0xFF3B82F6)
val Silver = Color(0xFFC9CED8)

private val Dark = darkColorScheme(
    primary = Purple, secondary = Blue, background = Color(0xFF0A0A0F), surface = Color(0xFF14141C),
    surfaceVariant = Color(0xFF1C1C27), onBackground = Color(0xFFF3F4F6), onSurface = Color(0xFFE5E7EB),
    onSurfaceVariant = Silver, outline = Color(0xFF3A3A4A),
)
private val Light = lightColorScheme(
    primary = Color(0xFF6D3FE0), secondary = Color(0xFF2563EB), background = Color(0xFFF4F4F8),
    surface = Color.White, surfaceVariant = Color(0xFFE9E9F2),
)

@Composable
fun UniverseTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
