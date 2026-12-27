package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LegendsDarkColorScheme = darkColorScheme(
    primary = RelicGold,
    onPrimary = ObsidianVoid,
    primaryContainer = RelicGoldDeep,
    onPrimaryContainer = AntiqueParchment,
    secondary = ArcaneAmethyst,
    onSecondary = AntiqueParchment,
    secondaryContainer = ElevatedSlate,
    onSecondaryContainer = CelestialCyan,
    tertiary = CelestialCyan,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = AntiqueParchment,
    surface = DeepNight,
    onSurface = AntiqueParchment,
    surfaceVariant = MidnightSlate,
    onSurfaceVariant = MutedMist,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = DeepNight,
    surfaceContainer = MidnightSlate,
    surfaceContainerHigh = SlateSurface,
    surfaceContainerHighest = ElevatedSlate,
    outline = SlateBorder,
    outlineVariant = SlateSurface,
    error = CrimsonBlood,
    onError = AntiqueParchment,
)

val LegendsShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun LegendsUnleashedTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LegendsDarkColorScheme,
            typography = Typography,
            shapes = LegendsShapes,
            content = content,
        )
    }
}
