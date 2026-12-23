package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SaffronGold,
    onPrimary = MidnightVoid,
    primaryContainer = Color(0xFF42220B),
    onPrimaryContainer = WarmGold,
    secondary = RoyalMagenta,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF43102B),
    onSecondaryContainer = RoseGlow,
    tertiary = PeacockTeal,
    onTertiary = MidnightVoid,
    tertiaryContainer = Color(0xFF0A3331),
    onTertiaryContainer = Color(0xFF7AF0E1),
    background = MidnightVoid,
    onBackground = IvoryText,
    surface = StageIndigo,
    onSurface = IvoryText,
    surfaceVariant = VelvetSurface,
    onSurfaceVariant = SoftLavenderText,
    surfaceContainerLowest = MidnightVoid,
    surfaceContainerLow = StageIndigo,
    surfaceContainer = VelvetSurface,
    surfaceContainerHigh = VelvetElevated,
    surfaceContainerHighest = Color(0xFF2F2259),
    outline = VelvetBorder,
    outlineVariant = Color(0xFF271C4B),
    error = CoralAlert,
    onError = Color.White,
    errorContainer = Color(0xFF4A1419),
    onErrorContainer = Color(0xFFFFB4B7)
)

private val LightColorScheme = lightColorScheme(
    primary = SaffronLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5D0),
    onPrimaryContainer = Color(0xFF4A1800),
    secondary = MagentaLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9E6),
    onSecondaryContainer = Color(0xFF480021),
    tertiary = PeacockLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFF6F1),
    onTertiaryContainer = Color(0xFF002F2A),
    background = IvoryCanvas,
    onBackground = PlumInk,
    surface = IvoryCanvas,
    onSurface = PlumInk,
    surfaceVariant = IvoryTint,
    onSurfaceVariant = PlumMuted,
    surfaceContainerLowest = IvoryCard,
    surfaceContainerLow = Color(0xFFFFF5E8),
    surfaceContainer = IvoryTint,
    surfaceContainerHigh = Color(0xFFEFE2CE),
    surfaceContainerHighest = Color(0xFFE7D6BE),
    outline = IvoryBorder,
    outlineVariant = Color(0xFFEEE0CE),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun IndianKaraokeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
