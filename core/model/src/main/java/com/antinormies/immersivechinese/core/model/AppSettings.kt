package com.antinormies.immersivechinese.core.model

data class AppSettings(
    val onboarded: Boolean = false,
    val name: String = "",
    val startingLevel: Int = 1,
    val dailyGoalMinutes: Int = 10,
    val unlimitedHearts: Boolean = false,
    val showPinyin: Boolean = true,
    val showTranslation: Boolean = false,
)
