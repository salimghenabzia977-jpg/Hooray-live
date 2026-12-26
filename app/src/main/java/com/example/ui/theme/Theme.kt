package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val StadiumDarkColorScheme =
  darkColorScheme(
    primary = FloodlightEmerald,
    onPrimary = Color(0xFF002414),
    primaryContainer = FloodlightEmeraldDark,
    onPrimaryContainer = FloodlightEmerald,
    secondary = ElectricAmber,
    onSecondary = Color(0xFF2B1C00),
    secondaryContainer = ElectricAmberContainer,
    onSecondaryContainer = ElectricAmber,
    tertiary = BroadcastSky,
    onTertiary = Color(0xFF002438),
    error = LiveCrimson,
    onError = Color.White,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = LiveCrimson,
    background = MidnightPitch,
    onBackground = InkPrimary,
    surface = PitchSurface,
    onSurface = InkPrimary,
    surfaceVariant = PitchSurfaceElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = MidnightPitch,
    surfaceContainerLow = Color(0xFF0E161B),
    surfaceContainer = PitchSurface,
    surfaceContainerHigh = PitchSurfaceElevated,
    surfaceContainerHighest = PitchSurfaceBright,
    outline = PitchOutline,
    outlineVariant = PitchOutlineSubtle,
  )

private val StadiumLightColorScheme =
  lightColorScheme(
    primary = LightPrimaryEmerald,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF002B18),
    secondary = Color(0xFFB37400),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE6B5),
    onSecondaryContainer = Color(0xFF362200),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    error = Color(0xFFD92647),
    onError = Color.White,
    errorContainer = Color(0xFFFFD9DF),
    onErrorContainer = Color(0xFF40000D),
    background = LightCanvas,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFB),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFDFE7EB),
    outline = LightOutline,
    outlineVariant = Color(0xFFE0E7EC),
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun MubasherSportTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) StadiumDarkColorScheme else StadiumLightColorScheme

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
