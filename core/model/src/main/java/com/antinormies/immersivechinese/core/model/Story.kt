package com.antinormies.immersivechinese.core.model

data class Story(
    val id: String,
    val level: Int,
    val title: String,
    val titlePinyin: String,
    val titleTranslation: String,
    val accent: Int,
)

data class StorySentence(
    val hanzi: String,
    val pinyin: String,
    val translation: String,
)

data class StoryQuiz(
    val question: String,
    val questionPinyin: String,
    val questionTranslation: String,
    val options: List<String>,
    val optionsPinyin: List<String>,
    val answerIndex: Int,
)
