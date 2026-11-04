package com.example.ui.theme

import android.app.Activity
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SovereignDarkColorScheme = darkColorScheme(
  primary = CyanNeon,
  onPrimary = OceanDeep,
  primaryContainer = DeepTeal,
  onPrimaryContainer = CyanGlow,
  secondary = SovereignGold,
  onSecondary = OceanDeep,
  secondaryContainer = OceanSurfaceElevated,
  onSecondaryContainer = SovereignGold,
  tertiary = CoralAlert,
  onTertiary = WaveFoamWhite,
  background = OceanDeep,
  onBackground = TextPrimary,
  surface = OceanMidnight,
  onSurface = TextPrimary,
  surfaceVariant = OceanCard,
  onSurfaceVariant = TextSecondary,
  outline = OceanCardBorder,
  outlineVariant = OceanSurface
)

private val SovereignLightColorScheme = lightColorScheme(
  primary = DeepTeal,
  onPrimary = WaveFoamWhite,
  primaryContainer = Color(0xFFD6F5FF),
  onPrimaryContainer = OceanMidnight,
  secondary = AmberSun,
  onSecondary = OceanDeep,
  secondaryContainer = Color(0xFFFFF3D6),
  onSecondaryContainer = OceanMidnight,
  tertiary = CoralAlert,
  onTertiary = WaveFoamWhite,
  background = Color(0xFFF4F7FB),
  onBackground = OceanDeep,
  surface = Color(0xFFFFFFFF),
  onSurface = OceanDeep,
  surfaceVariant = Color(0xFFE2E8F0),
  onSurfaceVariant = TextSecondary,
  outline = Color(0xFFCBD5E1)
)

@Composable
fun WaveSovereignTheme(
  darkTheme: Boolean = true, // Default to deep ocean immersion
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) SovereignDarkColorScheme else SovereignLightColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as Activity).window
      WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
      WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
