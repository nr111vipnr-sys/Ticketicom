package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ColorOutlineSubtle = Color(0xFF2B1A4A)

private val AzDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = PureStarlight,
    primaryContainer = DeepRoyalPurple,
    onPrimaryContainer = PlasmaMagenta,
    secondary = ElectricViolet,
    onSecondary = ObsidianBlack,
    secondaryContainer = CosmicIndigo,
    onSecondaryContainer = PlasmaMagenta,
    tertiary = PlasmaMagenta,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureStarlight,
    surface = DeepSpace,
    onSurface = PureStarlight,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = LavenderMist,
    surfaceContainer = GlassSurface,
    surfaceContainerHigh = GlassSurfaceElevated,
    outline = CardStrokePurple,
    outlineVariant = ColorOutlineSubtle,
    error = CrimsonError,
    onError = ObsidianBlack,
)

val AzShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AzDigitalTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AzDarkColorScheme,
        typography = AgencyTypography,
        shapes = AzShapes,
        content = content,
    )
}
