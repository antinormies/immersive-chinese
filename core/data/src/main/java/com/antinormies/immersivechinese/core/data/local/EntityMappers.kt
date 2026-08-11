package com.antinormies.immersivechinese.core.data.local

import com.antinormies.immersivechinese.core.data.model.ConversationDto
import com.antinormies.immersivechinese.core.data.model.ConversationLineDto
import com.antinormies.immersivechinese.core.data.model.StoryDto
import com.antinormies.immersivechinese.core.data.model.StoryQuestionDto
import com.antinormies.immersivechinese.core.data.model.StorySentenceDto
import com.antinormies.immersivechinese.core.data.model.WordDto
import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.ConversationLine
import com.antinormies.immersivechinese.core.model.LessonProgress
import com.antinormies.immersivechinese.core.model.ReviewItem
import com.antinormies.immersivechinese.core.model.Story
import com.antinormies.immersivechinese.core.model.StoryQuiz
import com.antinormies.immersivechinese.core.model.StorySentence
import com.antinormies.immersivechinese.core.model.UserStats
import com.antinormies.immersivechinese.core.model.Word
import com.antinormies.immersivechinese.core.model.WordStats

fun WordEntity.toModel() = Word(
    id = id, level = level, hanzi = hanzi, pinyin = pinyin, meaning = meaning,
    pos = pos, example = example, examplePinyin = examplePinyin,
    exampleTranslation = exampleTranslation, exampleSegments = exampleSegments,
)

fun ConversationEntity.toModel() = Conversation(id, level, title, titlePinyin, titleTranslation)

fun ConversationLineEntity.toModel() = ConversationLine(speaker, hanzi, pinyin, translation)

fun StoryEntity.toModel() = Story(id, level, title, titlePinyin, titleTranslation, accent)

fun StorySentenceEntity.toModel() = StorySentence(hanzi, pinyin, translation)

fun StoryQuizEntity.toModel() = StoryQuiz(
    question, questionPinyin, questionTranslation, options, optionsPinyin, answerIndex,
)

fun LessonProgressEntity.toModel() = LessonProgress(lessonId, completed, xpEarned, bestScore, completedAt)

fun WordStatsEntity.toModel() = WordStats(wordId, timesSeen, timesCorrect, timesWrong, mastered)

fun ReviewItemEntity.toModel() = ReviewItem(wordId, ease, intervalDays, repetitions, dueAt, lastReviewedAt)

fun UserStatsEntity.toModel() = UserStats(
    id, xp, streakDays, lastActiveDay, hearts, lessonsCompleted, wordsLearned, minutesLearned, bestStreak,
)

fun WordDto.toEntity(level: Int) = WordEntity(
    id = id, level = level, hanzi = hanzi, pinyin = pinyin, meaning = meaning,
    pos = pos, example = example, examplePinyin = examplePinyin,
    exampleTranslation = exampleTranslation, exampleSegments = exampleSegments,
)

fun ConversationDto.toEntity(level: Int) = ConversationEntity(
    id = id, level = level, title = title, titlePinyin = titlePinyin, titleTranslation = titleTranslation,
)

fun ConversationLineDto.toEntity(conversationId: String, order: Int) = ConversationLineEntity(
    id = "${conversationId}_l$order", conversationId = conversationId, order = order,
    speaker = speaker, hanzi = hanzi, pinyin = pinyin, translation = translation,
)

fun StoryDto.toEntity(level: Int, accentIndex: Int) = StoryEntity(
    id = id, level = level, title = title, titlePinyin = titlePinyin,
    titleTranslation = titleTranslation, accent = accentIndex % 5,
)

fun StorySentenceDto.toEntity(storyId: String, order: Int) = StorySentenceEntity(
    id = "${storyId}_p$order", storyId = storyId, order = order,
    hanzi = hanzi, pinyin = pinyin, translation = translation,
)

fun StoryQuestionDto.toEntity(storyId: String, order: Int) = StoryQuizEntity(
    id = "${storyId}_q$order", storyId = storyId, order = order,
    question = question, questionPinyin = questionPinyin, questionTranslation = questionTranslation,
    options = options, optionsPinyin = optionsPinyin, answerIndex = answerIndex,
)

fun ReviewItem.toEntity() = ReviewItemEntity(
    wordId = wordId, ease = ease, intervalDays = intervalDays,
    repetitions = repetitions, dueAt = dueAt, lastReviewedAt = lastReviewedAt,
)

fun UserStats.toEntity() = UserStatsEntity(
    id = id, xp = xp, streakDays = streakDays, lastActiveDay = lastActiveDay, hearts = hearts,
    lessonsCompleted = lessonsCompleted, wordsLearned = wordsLearned,
    minutesLearned = minutesLearned, bestStreak = bestStreak,
)

fun LessonProgress.toEntity() = LessonProgressEntity(
    lessonId = lessonId, completed = completed, xpEarned = xpEarned, bestScore = bestScore, completedAt = completedAt,
)

fun WordStats.toEntity() = WordStatsEntity(
    wordId = wordId, timesSeen = timesSeen, timesCorrect = timesCorrect, timesWrong = timesWrong, mastered = mastered,
)
