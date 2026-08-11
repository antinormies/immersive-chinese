package com.antinormies.immersivechinese.core.model

data class Conversation(
    val id: String,
    val level: Int,
    val title: String,
    val titlePinyin: String,
    val titleTranslation: String,
)

data class ConversationLine(
    val speaker: String,
    val hanzi: String,
    val pinyin: String,
    val translation: String,
)
