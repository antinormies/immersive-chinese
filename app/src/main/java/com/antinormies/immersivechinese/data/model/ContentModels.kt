package com.antinormies.immersivechinese.data.model

import kotlinx.serialization.Serializable

/**
 * Bundled curriculum schema. Each asset file (hsk1.json … hsk5.json) holds one level's words,
 * conversations, stories and lesson names.
 */
@Serializable
data class HskLevelContent(
    val level: Int,
    val lessonNames: List<String> = emptyList(),
    val words: List<WordDto> = emptyList(),
    val conversations: List<ConversationDto> = emptyList(),
    val stories: List<StoryDto> = emptyList(),
)

@Serializable
data class WordDto(
    val id: String,
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val pos: String? = null,
    val example: String? = null,
    val examplePinyin: String? = null,
    val exampleTranslation: String? = null,
    /** Tokenized example sentence, used for "build the sentence" exercises. */
    val exampleSegments: List<String> = emptyList(),
)

@Serializable
data class ConversationDto(
    val id: String,
    val title: String,
    val titlePinyin: String,
    val titleTranslation: String,
    val lines: List<ConversationLineDto> = emptyList(),
)

@Serializable
data class ConversationLineDto(
    val speaker: String,
    val hanzi: String,
    val pinyin: String,
    val translation: String,
)

@Serializable
data class StoryDto(
    val id: String,
    val title: String,
    val titlePinyin: String,
    val titleTranslation: String,
    val sentences: List<StorySentenceDto> = emptyList(),
    val questions: List<StoryQuestionDto> = emptyList(),
)

@Serializable
data class StorySentenceDto(
    val hanzi: String,
    val pinyin: String,
    val translation: String,
)

@Serializable
data class StoryQuestionDto(
    val question: String,
    val questionPinyin: String,
    val questionTranslation: String,
    val options: List<String> = emptyList(),
    val optionsPinyin: List<String> = emptyList(),
    val answerIndex: Int = 0,
)
