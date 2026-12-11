package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Green700 = Color(0xFF2E7D32)
val Green200 = Color(0xFFA5D6A7)
val Brown500 = Color(0xFF8D6E63)
val Brown200 = Color(0xFFD7CCC8)

private val LightColors = lightColorScheme(
    primary = Green700,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B3D0F),
    secondary = Brown500,
    secondaryContainer = Brown200,
    background = Color(0xFFF7F9F4),
    surface = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Green200,
    onPrimary = Color(0xFF0B3D0F),
    primaryContainer = Color(0xFF1B5E20),
    secondary = Brown200,
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content,
    )
}
