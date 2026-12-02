package com.redaddphone.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF070B10)
val SurfaceDark = Color(0xFF0E151D)
val NeonGreen = Color(0xFF39FF9A)
val Cyan = Color(0xFF22E4F0)
val TextMuted = Color(0xFF8FA3B3)
val Warn = Color(0xFFFFB84D)
val Danger = Color(0xFFFF5C7A)

private val Scheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Bg,
    secondary = Cyan,
    onSecondary = Bg,
    background = Bg,
    onBackground = Color.White,
    surface = SurfaceDark,
    onSurface = Color.White,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextMuted
)

/** Dark-only theme: the app is always dark with green/cyan neon accents. */
@Composable
fun RedAddTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
