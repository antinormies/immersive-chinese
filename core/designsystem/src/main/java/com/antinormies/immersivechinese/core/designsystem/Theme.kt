package com.antinormies.immersivechinese.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenBorder,
    secondary = Blue,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = Purple,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = Background,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = CardWhite,
    onSurfaceVariant = InkSoft,
    error = Red,
    onError = androidx.compose.ui.graphics.Color.White,
    outline = DisabledGrayDark,
)

@Composable
fun ImmersiveChineseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content,
    )
}
