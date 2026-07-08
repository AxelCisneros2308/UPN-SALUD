package com.example.upnsalud.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val UpnYellow = Color(0xFFFFB800)
val UpnYellowDark = Color(0xFFE6A600)
val AmarilloClimax = Color(0xFFF7B500)
val UpnBlack = Color(0xFF111111)
val UpnText = Color(0xFF222222)
val UpnMuted = Color(0xFF6E6E73)
val UpnSoft = Color(0xFFFFF8E1)
val UpnBackground = Color(0xFFFFFEFB)
val UpnCard = Color(0xFFFFFFFF)
val UpnLine = Color(0xFFE8E8E8)
val UpnGreen = Color(0xFF2E9D42)
val UpnPurple = Color(0xFF7D63C8)
val UpnBlue = Color(0xFF4BA3E3)

private val UpnColorScheme = lightColorScheme(
    primary = UpnYellow,
    secondary = UpnYellowDark,
    background = UpnBackground,
    surface = UpnCard,
    onPrimary = UpnBlack,
    onBackground = UpnText,
    onSurface = UpnText
)

@Composable
fun UpnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UpnColorScheme,
        typography = Typography,
        content = content
    )
}