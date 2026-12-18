package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherCondition

private val SkyPulseColorScheme =
  darkColorScheme(
    primary = SkyBlueLight,
    onPrimary = Color(0xFF0A2444),
    primaryContainer = Color(0xFF1A4373),
    onPrimaryContainer = Color(0xFFD6E9FF),
    secondary = SunAmber,
    onSecondary = Color(0xFF3E2900),
    tertiary = CoolCyan,
    background = MistSurfaceDark,
    onBackground = GlassWhiteStrong,
    surface = MistSurfaceContainer,
    onSurface = GlassWhiteStrong,
    surfaceVariant = Color(0x29FFFFFF),
    onSurfaceVariant = GlassWhiteMuted,
    outline = GlassCardStroke,
    error = Color(0xFFFF8F8A),
  )

private val SkyPulseShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

val LocalAtmospherePalette = staticCompositionLocalOf {
  AtmospherePalette.forCondition(WeatherCondition.CLEAR, isDay = true)
}

@Composable
fun SkyPulseTheme(
  atmosphere: AtmospherePalette =
    AtmospherePalette.forCondition(WeatherCondition.CLEAR, isDay = true),
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalAtmospherePalette provides atmosphere) {
    MaterialTheme(
      colorScheme = SkyPulseColorScheme,
      typography = AppTypography,
      shapes = SkyPulseShapes,
      content = content,
    )
  }
}
