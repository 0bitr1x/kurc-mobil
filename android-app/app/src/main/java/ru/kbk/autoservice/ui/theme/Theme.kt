package ru.kbk.autoservice.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = BlueAccent,
    secondary = BlueMuted,
    background = WhiteSoft,
    surface = WhiteSoft
)

private val DarkColors = darkColorScheme(
    primary = BlueAccent,
    secondary = BlueMuted
)

@Composable
fun AutoServiceTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
