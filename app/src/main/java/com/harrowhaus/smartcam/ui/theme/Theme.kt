package com.harrowhaus.smartcam.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BeigeBackground = Color(0xFFF6F2EB)
val DarkAccent = Color(0xFF1C1B19)
val MutedAccent = Color(0xFF9E9A96)
val SubtleGray = Color(0xFFE5E0D8)
val ActionOrange = Color(0xFFE65C3B)

private val SmartCamColors = lightColorScheme(
    background = BeigeBackground,
    surface = BeigeBackground,
    onBackground = DarkAccent,
    onSurface = DarkAccent,
    primary = DarkAccent,
    onPrimary = BeigeBackground,
    secondary = ActionOrange,
    surfaceVariant = SubtleGray,
    onSurfaceVariant = MutedAccent
)

@Composable
fun SmartCamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmartCamColors,
        content = content,
    )
}
