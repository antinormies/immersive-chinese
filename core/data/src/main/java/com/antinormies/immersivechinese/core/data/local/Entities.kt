package com.antinormies.immersivechinese.core.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val id: String,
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

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val level: Int,
    val title: String,
    val titlePinyin: String,
    val titleTranslation: String,
)

@Entity(tableName = "conversation_lines")
data class ConversationLineEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val order: Int,
    val speaker: String,
    val hanzi: String,
    val pinyin: String,
    val translation: String,
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val level: Int,
    val title: String,
    val titlePinyin: String,
    val titleTranslation: String,
    val accent: Int,
)

@Entity(tableName = "story_sentences")
data class StorySentenceEntity(
    @PrimaryKey val id: String,
    val storyId: String,
    val order: Int,
    val hanzi: String,
    val pinyin: String,
    val translation: String,
)

@Entity(tableName = "story_quizzes")
data class StoryQuizEntity(
    @PrimaryKey val id: String,
    val storyId: String,
    val order: Int,
    val question: String,
    val questionPinyin: String,
    val questionTranslation: String,
    val options: List<String>,
    val optionsPinyin: List<String>,
    val answerIndex: Int,
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean = false,
    val xpEarned: Int = 0,
    val bestScore: Int = 0,
    val completedAt: Long = 0,
)

@Entity(tableName = "word_stats")
data class WordStatsEntity(
    @PrimaryKey val wordId: String,
    val timesSeen: Int = 0,
    val timesCorrect: Int = 0,
    val timesWrong: Int = 0,
    val mastered: Boolean = false,
)

@Entity(tableName = "review_items")
data class ReviewItemEntity(
    @PrimaryKey val wordId: String,
    val ease: Float = 2.5f,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val dueAt: Long = 0,
    val lastReviewedAt: Long = 0,
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val streakDays: Int = 0,
    val lastActiveDay: String = "",
    val hearts: Int = 5,
    val lessonsCompleted: Int = 0,
    val wordsLearned: Int = 0,
    val minutesLearned: Int = 0,
    val bestStreak: Int = 0,
)
