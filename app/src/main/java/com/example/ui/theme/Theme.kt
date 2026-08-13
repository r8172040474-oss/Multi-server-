package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ServerPrimary,
    onPrimary = Color.Black,
    primaryContainer = ServerPrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = ServerSecondary,
    onSecondary = Color.White,
    tertiary = ServerAccentGreen,
    onTertiary = Color.Black,
    background = ServerBackgroundDark,
    onBackground = Color(0xFFF8FAFC),
    surface = ServerSurfaceDark,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = ServerSurfaceVariantDark,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = ServerOutlineDark,
    error = ServerErrorRed,
    onError = Color.White
)

@Composable
fun PocketServerHostTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
