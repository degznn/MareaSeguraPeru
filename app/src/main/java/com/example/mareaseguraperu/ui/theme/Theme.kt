package com.example.mareaseguraperu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal val LightColorScheme = lightColorScheme(
    // Tinta sobre papel: sin tarjetas celestes, la jerarquía la marcan el tamaño de letra y los divisores.
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = PaperDeep,
    onPrimaryContainer = Ink,
    secondary = Ink,
    onSecondary = Paper,
    secondaryContainer = PaperDeep,
    onSecondaryContainer = Ink,
    tertiary = SeaIntensityModerate,
    onTertiary = Ink,
    tertiaryContainer = Color(0xFFF6E3AE),
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperDim,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFF8A8F94),
    outlineVariant = Color(0xFFD3CABA),
    surfaceDim = PaperDeep,
    surfaceBright = Paper,
    surfaceContainerLowest = Color(0xFFFBF8F2),
    surfaceContainerLow = Color(0xFFF0EADF),
    surfaceContainer = PaperDim,
    surfaceContainerHigh = Color(0xFFE5DCCB),
    surfaceContainerHighest = PaperDeep,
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
