package com.aycompro.controldemateriaprima.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimary,
    secondary = PrimaryBlueLight,
    onSecondary = OnPrimary,
    background = BackgroundSoft,
    onBackground = OnBackground,
    surface = Color.White,
    onSurface = OnBackground,
    outline = Color(0xFFA3C9FF)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography(),
        content = content
    )
}
