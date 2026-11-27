package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RedDevilDarkColorScheme = darkColorScheme(
    primary = FieryCrimson,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = NeonRedGlow,
    secondary = EmberOrange,
    onSecondary = ObsidianVoid,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = CyberCyan,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    outline = ObsidianBorder,
    outlineVariant = ColorTokens.SubtleBorder,
    error = NeonRedGlow,
    onError = ObsidianVoid
)

private object ColorTokens {
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF2B1316)
    val SubtleBorder = androidx.compose.ui.graphics.Color(0xFF232332)
}

val RedDevilShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RedDevilTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RedDevilDarkColorScheme,
        typography = RedDevilTypography,
        shapes = RedDevilShapes,
        content = content
    )
}
