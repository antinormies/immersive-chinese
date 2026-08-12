package com.antinormies.immersivechinese.core.model

const val DEFAULT_HEARTS = 5

data class LessonProgress(
    val lessonId: String,
    val completed: Boolean = false,
    val xpEarned: Int = 0,
    val bestScore: Int = 0,
    val completedAt: Long = 0,
)

data class WordStats(
    val wordId: String,
    val timesSeen: Int = 0,
    val timesCorrect: Int = 0,
    val timesWrong: Int = 0,
    val mastered: Boolean = false,
)

data class ReviewItem(
    val wordId: String,
    val ease: Float = 2.5f,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val dueAt: Long = 0,
    val lastReviewedAt: Long = 0,
)

data class UserStats(
    val id: Int = 1,
    val xp: Int = 0,
    val streakDays: Int = 0,
    val lastActiveDay: String = "",
    val hearts: Int = 5,
    val lessonsCompleted: Int = 0,
    val wordsLearned: Int = 0,
    val minutesLearned: Int = 0,
    val bestStreak: Int = 0,
)
