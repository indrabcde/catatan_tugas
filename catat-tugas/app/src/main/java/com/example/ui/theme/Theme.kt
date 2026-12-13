package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = MintPrimary,
    onPrimary = Color(0xFF0A2117),
    primaryContainer = DeepForestContainer,
    onPrimaryContainer = SageContainer,
    secondary = GoldSecondary,
    onSecondary = Color(0xFF2B1700),
    secondaryContainer = DeepAmberContainer,
    onSecondaryContainer = CreamAmberContainer,
    tertiary = MintPrimary,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightInkMuted,
    outline = NightOutline,
    error = CrimsonContainer,
    onError = CrimsonError,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = ForestPrimary,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = CreamAmberContainer,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = MossTertiary,
    tertiaryContainer = MossContainer,
    onTertiaryContainer = ForestPrimary,
    background = PaperBackground,
    onBackground = InkDark,
    surface = PaperSurface,
    onSurface = InkDark,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = PaperOutline,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFF410002),
  )

@Composable
fun CatatTugasTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
