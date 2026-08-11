package com.antinormies.immersivechinese.data.local

import com.antinormies.immersivechinese.data.model.ConversationDto
import com.antinormies.immersivechinese.data.model.ConversationLineDto
import com.antinormies.immersivechinese.data.model.StoryDto
import com.antinormies.immersivechinese.data.model.StoryQuestionDto
import com.antinormies.immersivechinese.data.model.StorySentenceDto
import com.antinormies.immersivechinese.data.model.WordDto

fun WordDto.toEntity(level: Int) = WordEntity(
    id = id,
    level = level,
    hanzi = hanzi,
    pinyin = pinyin,
    meaning = meaning,
    pos = pos,
    example = example,
    examplePinyin = examplePinyin,
    exampleTranslation = exampleTranslation,
    exampleSegments = exampleSegments,
)

fun ConversationDto.toEntity(level: Int) = ConversationEntity(
    id = id,
    level = level,
    title = title,
    titlePinyin = titlePinyin,
    titleTranslation = titleTranslation,
)

fun ConversationLineDto.toEntity(conversationId: String, order: Int) = ConversationLineEntity(
    id = "${conversationId}_l$order",
    conversationId = conversationId,
    order = order,
    speaker = speaker,
    hanzi = hanzi,
    pinyin = pinyin,
    translation = translation,
)

fun StoryDto.toEntity(level: Int, accentIndex: Int) = StoryEntity(
    id = id,
    level = level,
    title = title,
    titlePinyin = titlePinyin,
    titleTranslation = titleTranslation,
    accent = accentIndex % 5,
)

fun StorySentenceDto.toEntity(storyId: String, order: Int) = StorySentenceEntity(
    id = "${storyId}_p$order",
    storyId = storyId,
    order = order,
    hanzi = hanzi,
    pinyin = pinyin,
    translation = translation,
)

fun StoryQuestionDto.toEntity(storyId: String, order: Int) = StoryQuizEntity(
    id = "${storyId}_q$order",
    storyId = storyId,
    order = order,
    question = question,
    questionPinyin = questionPinyin,
    questionTranslation = questionTranslation,
    options = options,
    optionsPinyin = optionsPinyin,
    answerIndex = answerIndex,
)
