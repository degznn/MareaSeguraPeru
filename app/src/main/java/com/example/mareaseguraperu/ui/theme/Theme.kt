package com.example.mareaseguraperu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal val LightColorScheme = lightColorScheme(
    primary = TurquoiseAccent,
    onPrimary = Color.White,
    primaryContainer = OceanFoam,
    onPrimaryContainer = OceanAbyss,
    secondary = CoastalTeal,
    onSecondary = Color.White,
    secondaryContainer = CoastalMist,
    onSecondaryContainer = Color(0xFF002B31),
    tertiary = SandSunset,
    onTertiary = Color.White,
    tertiaryContainer = SandFoam,
    onTertiaryContainer = Color(0xFF2E1600),
    background = ShoreBackground,
    onBackground = Color(0xFF111D23),
    surface = ShoreBackground,
    onSurface = Color(0xFF111D23),
    surfaceVariant = ShoreSurfaceVariant,
    onSurfaceVariant = Color(0xFF3F4B52),
    outline = Color(0xFF6F7C83),
    // Contenedores en gris azulado: sin esto Material usa su tono lila por defecto en la barra inferior y las tarjetas.
    surfaceDim = Color(0xFFD5DDE1),
    surfaceBright = ShoreBackground,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEFF5F8),
    surfaceContainer = Color(0xFFE9F0F3),
    surfaceContainerHigh = Color(0xFFE3EBEF),
    surfaceContainerHighest = ShoreSurfaceVariant,
)

internal val DarkColorScheme = darkColorScheme(
    primary = TurquoiseAccentLight,
    onPrimary = Color(0xFF00363D),
    primaryContainer = OceanDeep,
    onPrimaryContainer = OceanFoam,
    secondary = CoastalTealLight,
    onSecondary = Color(0xFF00363E),
    secondaryContainer = CoastalDark,
    onSecondaryContainer = CoastalMist,
    tertiary = SandLight,
    onTertiary = Color(0xFF4A2800),
    tertiaryContainer = SandDark,
    onTertiaryContainer = SandFoam,
    background = NightSea,
    onBackground = Color(0xFFDCE6EB),
    surface = NightSea,
    onSurface = Color(0xFFDCE6EB),
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = Color(0xFFBFC9CF),
    outline = Color(0xFF89949A),
    surfaceDim = NightSea,
    surfaceBright = Color(0xFF31414A),
    surfaceContainerLowest = Color(0xFF07141B),
    surfaceContainerLow = Color(0xFF13222A),
    surfaceContainer = Color(0xFF17262E),
    surfaceContainerHigh = Color(0xFF1E2E36),
    surfaceContainerHighest = NightSurfaceVariant,
)

/**
 * Tema marítimo propio. No usa color dinámico para mantener la identidad visual en todos los equipos.
 */
@Composable
fun MareaSeguraPeruTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = MarineShapes,
        content = content,
    )
}
