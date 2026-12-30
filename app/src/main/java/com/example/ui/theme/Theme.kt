package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val UgashopLightColorScheme = lightColorScheme(
    primary = UgashopOrange,
    onPrimary = UgashopSurface,
    primaryContainer = UgashopPeach,
    onPrimaryContainer = UgashopOrangeDark,
    secondary = UgashopInk,
    onSecondary = UgashopSurface,
    secondaryContainer = UgashopSurfaceVariant,
    onSecondaryContainer = UgashopInk,
    tertiary = WhatsAppGreen,
    onTertiary = UgashopSurface,
    background = UgashopCreamBg,
    onBackground = UgashopInk,
    surface = UgashopSurface,
    onSurface = UgashopInk,
    surfaceVariant = UgashopSurfaceVariant,
    onSurfaceVariant = UgashopMuted,
    outline = UgashopBorder,
    error = DangerRed,
    onError = UgashopSurface,
)

private val UgashopShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun UgashopTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = UgashopLightColorScheme,
        typography = Typography,
        shapes = UgashopShapes,
        content = content,
    )
}
