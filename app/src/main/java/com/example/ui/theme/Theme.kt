package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SonicPulseDarkColorScheme = darkColorScheme(
    primary = SonicEmerald,
    onPrimary = ObsidianBackground,
    primaryContainer = SonicEmeraldDeep,
    onPrimaryContainer = InkPrimary,
    secondary = ElectricCyan,
    onSecondary = ObsidianBackground,
    secondaryContainer = ElevatedSurface,
    onSecondaryContainer = InkPrimary,
    tertiary = WarmCoral,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = InkPrimary,
    surface = CharcoalSurface,
    onSurface = InkPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = ElevatedSurface,
    surfaceContainerHigh = SurfaceHighlight,
    outline = OutlineSubtle,
    outlineVariant = OutlineSubtle
)

val SonicPulseShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SonicPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SonicPulseDarkColorScheme,
        typography = SonicPulseTypography,
        shapes = SonicPulseShapes,
        content = content
    )
}
