package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = NaturalPrimaryDark,
    secondary = NaturalSecondaryDark,
    tertiary = NaturalTertiaryDark,
    background = NaturalBackgroundDark,
    surface = NaturalSurfaceDark,
    onPrimary = NaturalBackgroundDark,
    onSecondary = NaturalTextLight,
    onTertiary = NaturalTextLight,
    onBackground = NaturalTextLight,
    onSurface = NaturalTextLight
  )

private val LightColorScheme =
  lightColorScheme(
    primary = NaturalPrimaryLight,
    secondary = NaturalSecondaryLight,
    tertiary = NaturalTertiaryLight,
    background = NaturalBackgroundLight,
    surface = NaturalSurfaceLight,
    onPrimary = Color.White,
    onSecondary = NaturalTextDark,
    onTertiary = NaturalBackgroundLight,
    onBackground = NaturalTextDark,
    onSurface = NaturalTextDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to maintain consistent Natural Tones branding
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
