package com.antinormies.immersivechinese.ui.theme

import androidx.compose.ui.graphics.Color

// Duolingo-inspired palette, tuned for a premium learning feel.
val Green = Color(0xFF58CC02)
val GreenDark = Color(0xFF46A302)
val GreenBorder = Color(0xFF3B8F00)
val GreenLight = Color(0xFFD7FFB8)

val Amber = Color(0xFFFFC800)
val AmberDark = Color(0xFFE6A800)
val AmberBorder = Color(0xFFB98F00)

val Red = Color(0xFFFF4B4B)
val RedDark = Color(0xFFE63E3E)
val RedBorder = Color(0xFFC02F2F)

val Blue = Color(0xFF1CB0F6)
val BlueDark = Color(0xFF1899D6)
val BlueBorder = Color(0xFF1279AB)

val Purple = Color(0xFFCE82FF)
val PurpleDark = Color(0xFFA560E8)
val PurpleBorder = Color(0xFF8844CC)

val Pink = Color(0xFFFF86D4)
val PinkDark = Color(0xFFE56BB9)
val PinkBorder = Color(0xFFC04E9B)

val Ink = Color(0xFF3C3C3C)
val InkSoft = Color(0xFF777777)
val InkFaint = Color(0xFFAFAFAF)

val Background = Color(0xFFFAFAF7)
val CardWhite = Color(0xFFFFFFFF)
val DisabledGray = Color(0xFFE5E5E5)
val DisabledGrayDark = Color(0xFFCFCFCF)
val DisabledGrayText = Color(0xFF9A9A9A)

// Per-level accents used across the app (path, cards, stories).
fun hskColor(level: Int): Color = when (level) {
    1 -> Green
    2 -> Blue
    3 -> Purple
    4 -> Amber
    5 -> Pink
    else -> Green
}

fun hskDarkColor(level: Int): Color = when (level) {
    1 -> GreenDark
    2 -> BlueDark
    3 -> PurpleDark
    4 -> AmberDark
    5 -> PinkDark
    else -> GreenDark
}
