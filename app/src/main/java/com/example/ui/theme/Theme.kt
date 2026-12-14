package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ArenaLightColorScheme = lightColorScheme(
    primary = ArenaBlue,
    onPrimary = Color.White,
    primaryContainer = ArenaSurfaceElevated,
    onPrimaryContainer = ArenaTextPrimary,
    secondary = ArenaGreen,
    onSecondary = Color.White,
    secondaryContainer = ArenaVerifiedBg,
    onSecondaryContainer = ArenaGreenDark,
    tertiary = ArenaGold,
    onTertiary = Color.White,
    error = ArenaRed,
    onError = Color.White,
    background = ArenaBackground,
    onBackground = ArenaTextPrimary,
    surface = ArenaSurface,
    onSurface = ArenaTextPrimary,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = ArenaTextSecondary,
    outline = ArenaBorder,
    outlineVariant = ArenaBorder
)

val ArenaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun LiveGamingArenaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArenaLightColorScheme,
        typography = ArenaTypography,
        shapes = ArenaShapes,
        content = content
    )
}
