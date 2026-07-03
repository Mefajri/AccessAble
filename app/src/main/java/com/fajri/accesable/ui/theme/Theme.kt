package com.fajri.accesable.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorScheme = lightColorScheme(
    primary = AccessBlue,
    onPrimary = Color.White,
    primaryContainer = AccessBlueLight,
    onPrimaryContainer = AccessBlueDark,
    secondary = AccessGreen,
    onSecondary = Color.White,
    secondaryContainer = AccessGreenLight,
    onSecondaryContainer = AccessGreen,
    tertiary = AccessOrange,
    onTertiary = Color.White,
    tertiaryContainer = AccessOrangeLight,
    background = CleanBackground,
    onBackground = TextDark,
    surface = CardBackground,
    onSurface = TextDark,
    error = AccessRed,
    onError = Color.White,
    errorContainer = AccessRedLight,
    onErrorContainer = AccessRed
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        content = content
    )
}
