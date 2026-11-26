package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ArrowEscapeColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = NavyDeep,
    primaryContainer = NavyElevated,
    onPrimaryContainer = TextPrimary,
    secondary = NeonPink,
    onSecondary = NavyDeep,
    secondaryContainer = NavyCard,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonGreen,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    outline = NavyBorder,
    error = NeonCoral,
    onError = TextPrimary
)

@Composable
fun ArrowEscapeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArrowEscapeColorScheme,
        typography = Typography,
        content = content
    )
}
