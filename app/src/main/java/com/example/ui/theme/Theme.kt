package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CivicLightColorScheme =
  lightColorScheme(
    primary = CivicNavy,
    onPrimary = Color.White,
    primaryContainer = CivicNavySoft,
    onPrimaryContainer = CivicNavyDark,
    secondary = CivicTeal,
    onSecondary = Color.White,
    secondaryContainer = CivicTealSoft,
    onSecondaryContainer = CivicTealDark,
    tertiary = CivicWarning,
    onTertiary = CivicWarningText,
    tertiaryContainer = CivicWarningSoft,
    onTertiaryContainer = CivicWarningText,
    background = CivicBackground,
    onBackground = CivicTextPrimary,
    surface = CivicSurface,
    onSurface = CivicTextPrimary,
    surfaceVariant = CivicSurfaceVariant,
    onSurfaceVariant = CivicTextSecondary,
    outline = CivicOutline,
    outlineVariant = CivicOutline,
    error = CivicError,
    onError = Color.White,
    errorContainer = CivicErrorSoft,
    onErrorContainer = CivicError,
  )

val CivicShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
  )

@Composable
fun NammaSivakasiTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = CivicLightColorScheme,
    typography = CivicTypography,
    shapes = CivicShapes,
    content = content,
  )
}
