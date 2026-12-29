package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VexoraDarkColorScheme = darkColorScheme(
    primary = VexoraCyan,
    onPrimary = VexoraVoid,
    primaryContainer = VexoraRoyalBlue,
    onPrimaryContainer = VexoraTextPrimary,
    secondary = VexoraPurple,
    onSecondary = VexoraTextPrimary,
    secondaryContainer = VexoraViolet,
    onSecondaryContainer = VexoraTextPrimary,
    tertiary = VexoraGold,
    onTertiary = VexoraVoid,
    tertiaryContainer = VexoraAmber,
    onTertiaryContainer = VexoraVoid,
    background = VexoraVoid,
    onBackground = VexoraTextPrimary,
    surface = VexoraSurface,
    onSurface = VexoraTextPrimary,
    surfaceVariant = VexoraSurfaceElevated,
    onSurfaceVariant = VexoraTextSecondary,
    outline = VexoraBorder,
    outlineVariant = VexoraBorder.copy(alpha = 0.5f),
    error = VexoraRose,
    onError = VexoraTextPrimary,
)

private val VexoraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VexoraAcademyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VexoraDarkColorScheme,
        typography = VexoraTypography,
        shapes = VexoraShapes,
        content = content,
    )
}
