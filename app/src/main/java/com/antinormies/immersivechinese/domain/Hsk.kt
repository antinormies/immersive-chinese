package com.antinormies.immersivechinese.domain

enum class HskLevel(val level: Int, val title: String, val subtitle: String) {
    HSK1(1, "HSK 1", "Foundations"),
    HSK2(2, "HSK 2", "Everyday life"),
    HSK3(3, "HSK 3", "Getting fluent"),
    HSK4(4, "HSK 4", "Confidence"),
    HSK5(5, "HSK 5", "Mastery"),
    ;

    companion object {
        fun of(level: Int): HskLevel = entries.firstOrNull { it.level == level } ?: HSK1
        const val MAX = 5
    }
}
