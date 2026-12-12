package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorErrorDark = androidx.compose.ui.graphics.Color(0xFF991B1B)

private val AyanLightColorScheme = lightColorScheme(
  primary = VioletPrimary,
  onPrimary = WhitePure,
  primaryContainer = VioletLight,
  onPrimaryContainer = VioletDark,
  secondary = IndigoAccent,
  onSecondary = WhitePure,
  secondaryContainer = SlateMist,
  onSecondaryContainer = NavyDeep,
  tertiary = CyanAccent,
  onTertiary = NavyDeep,
  background = SlateSnow,
  onBackground = NavyDeep,
  surface = WhitePure,
  onSurface = NavyDeep,
  surfaceVariant = SlateMist,
  onSurfaceVariant = SlateBody,
  outline = SlateLine,
  outlineVariant = SlateLine,
  error = RoseError,
  onError = WhitePure,
  errorContainer = RoseSoft,
  onErrorContainer = ColorErrorDark,
)

private val AyanDarkColorScheme = darkColorScheme(
  primary = VioletGlow,
  onPrimary = NavyDeep,
  primaryContainer = VioletDark,
  onPrimaryContainer = VioletLight,
  secondary = IndigoAccent,
  onSecondary = WhitePure,
  secondaryContainer = NavyElevated,
  onSecondaryContainer = SlateLightText,
  tertiary = CyanAccent,
  onTertiary = NavyDeep,
  background = NavyDeep,
  onBackground = WhitePure,
  surface = NavySurface,
  onSurface = WhitePure,
  surfaceVariant = NavyCard,
  onSurfaceVariant = SlateLightText,
  outline = NavyBorder,
  outlineVariant = NavyBorder,
  error = RoseError,
  onError = WhitePure,
  errorContainer = androidx.compose.ui.graphics.Color(0xFF450A0A),
  onErrorContainer = RoseSoft,
)

val AyanShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AyanAiTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) AyanDarkColorScheme else AyanLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AyanTypography,
    shapes = AyanShapes,
    content = content,
  )
}
