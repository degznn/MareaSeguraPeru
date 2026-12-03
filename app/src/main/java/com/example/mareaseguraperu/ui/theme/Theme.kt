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
    // Banderola de noche: papel sobre tinta, los mismos verde, ámbar y rojo para el estado del mar.
    primary = Paper,
    onPrimary = Ink,
    primaryContainer = Color(0xFF22303D),
    onPrimaryContainer = Paper,
    secondary = Paper,
    onSecondary = Ink,
    secondaryContainer = Color(0xFF22303D),
    onSecondaryContainer = Paper,
    tertiary = SeaIntensityModerate,
    onTertiary = Ink,
    tertiaryContainer = Color(0xFF4A3A10),
    onTertiaryContainer = Color(0xFFF6E3AE),
    background = InkNight,
    onBackground = Paper,
    surface = InkNight,
    onSurface = Paper,
    surfaceVariant = Color(0xFF1B2733),
    onSurfaceVariant = Color(0xFFB3BAC2),
    outline = Color(0xFF7D8792),
    outlineVariant = Color(0xFF2C3A48),
    surfaceDim = InkNight,
    surfaceBright = Color(0xFF2A3644),
    surfaceContainerLowest = Color(0xFF060C13),
    surfaceContainerLow = Color(0xFF111B26),
    surfaceContainer = Color(0xFF15202C),
    surfaceContainerHigh = Color(0xFF1B2733),
    surfaceContainerHighest = Color(0xFF22303D),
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
