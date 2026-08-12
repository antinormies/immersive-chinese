package com.antinormies.immersivechinese.core.model

data class Word(
    val id: String,
    val level: Int,
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val pos: String? = null,
    val example: String? = null,
    val examplePinyin: String? = null,
    val exampleTranslation: String? = null,
    val exampleSegments: List<String> = emptyList(),
)
