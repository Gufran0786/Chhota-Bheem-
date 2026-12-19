package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShadowBladeColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = InkVoid,
    primaryContainer = EmberCrimson,
    onPrimaryContainer = PaleGold,
    secondary = Vermilion,
    onSecondary = BoneCream,
    secondaryContainer = SlateInk,
    onSecondaryContainer = PaleGold,
    tertiary = ShadowEnergyCyan,
    onTertiary = InkVoid,
    background = InkVoid,
    onBackground = BoneCream,
    surface = ObsidianSurface,
    onSurface = BoneCream,
    surfaceVariant = SlateInk,
    onSurfaceVariant = AshMuted,
    outline = RimHairline
)

private val ShadowBladeShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(14.dp)
)

@Composable
fun ShadowBladeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShadowBladeColorScheme,
        typography = Typography,
        shapes = ShadowBladeShapes,
        content = content
    )
}
