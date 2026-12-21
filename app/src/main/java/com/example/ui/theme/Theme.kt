package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StadiumDarkColorScheme = darkColorScheme(
    primary = FloodlightEmerald,
    onPrimary = VoidPitch,
    primaryContainer = FloodlightEmeraldContainer,
    onPrimaryContainer = FloodlightEmerald,
    secondary = ElectricCyan,
    onSecondary = VoidPitch,
    secondaryContainer = ElectricCyanContainer,
    onSecondaryContainer = ElectricCyan,
    tertiary = TrophyGold,
    onTertiary = VoidPitch,
    tertiaryContainer = TrophyGoldContainer,
    onTertiaryContainer = TrophyGold,
    error = LiveBroadcastRed,
    onError = TextPrimary,
    errorContainer = LiveBroadcastRedContainer,
    onErrorContainer = LiveBroadcastRed,
    background = VoidPitch,
    onBackground = TextPrimary,
    surface = ControlSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedConsole,
    onSurfaceVariant = TextSecondary,
    outline = HairlineBorder,
    outlineVariant = SurfaceHighlight
)

val KhelaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KhelaLiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StadiumDarkColorScheme,
        typography = KhelaTypography,
        shapes = KhelaShapes,
        content = content
    )
}
