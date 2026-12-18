package com.seenfix.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SeenFixDarkColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    secondary = Brilliant,
    onSecondary = Color.White,
    background = Background,
    onBackground = PrimaryText,
    surface = CardBackground,
    onSurface = PrimaryText,
    surfaceVariant = SecondaryBackground,
    onSurfaceVariant = SecondaryText,
    error = Blunder,
    onError = Color.White,
    outline = SecondaryText.copy(alpha = 0.4f)
)

@Composable
fun SeenFixTheme(
    darkTheme: Boolean = true, // Dark-first by design
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SeenFixDarkColorScheme,
        typography = SeenFixTypography,
        content = content
    )
}
