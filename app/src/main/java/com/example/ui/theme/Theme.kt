package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme =
  lightColorScheme(
    primary = DeepBlue,
    secondary = PrimaryRed,
    tertiary = AccentBlue,
    background = BaseWhite,
    surface = LightBg,
    onPrimary = BaseWhite,
    onSecondary = BaseWhite,
    onBackground = DeepBlue,
    onSurface = DeepBlue
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DeepBlue,
    secondary = PrimaryRed,
    tertiary = AccentBlue,
    background = DeepBlue,
    surface = AccentBlue,
    onPrimary = BaseWhite,
    onSecondary = BaseWhite,
    onBackground = BaseWhite,
    onSurface = BaseWhite
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Force HAJ AUTO brand colors
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
