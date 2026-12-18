package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NiveriLightColorScheme = lightColorScheme(
    primary = NiveriPurpleDark,
    onPrimary = Color.White,
    primaryContainer = SoftLavenderSurface,
    onPrimaryContainer = NiveriPurpleDark,
    secondary = NiveriBlueDark,
    onSecondary = Color.White,
    secondaryContainer = SoftSkySurface,
    onSecondaryContainer = NiveriBlueDark,
    tertiary = GoldAmber,
    onTertiary = Color.White,
    tertiaryContainer = GoldSurface,
    onTertiaryContainer = InkPrimary,
    background = SkyTop,
    onBackground = InkPrimary,
    surface = Color.White,
    onSurface = InkPrimary,
    surfaceVariant = SoftLavenderSurface,
    onSurfaceVariant = InkMuted,
    outline = LavenderBorder,
    outlineVariant = BorderSoft,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerSurface,
    onErrorContainer = DangerDark
)

private val NiveriDarkColorScheme = darkColorScheme(
    primary = NiveriPurple,
    onPrimary = Color.White,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = CloudOrbPurple,
    secondary = NiveriBlue,
    onSecondary = NiveriDeepIndigo,
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = SkyTop,
    tertiary = GoldAmber,
    onTertiary = NiveriDeepIndigo,
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF4C1D95),
    error = Color(0xFFFCA5A5),
    onError = DangerDark
)

val NiveriShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NiveriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NiveriDarkColorScheme else NiveriLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NiveriTypography,
        shapes = NiveriShapes,
        content = content
    )
}
