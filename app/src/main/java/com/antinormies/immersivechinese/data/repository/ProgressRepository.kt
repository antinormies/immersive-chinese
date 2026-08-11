package com.antinormies.immersivechinese.data.repository

import com.antinormies.immersivechinese.data.local.LessonProgressEntity
import com.antinormies.immersivechinese.data.local.ProgressDao
import com.antinormies.immersivechinese.data.local.ReviewItemEntity
import com.antinormies.immersivechinese.data.local.UserStatsEntity
import com.antinormies.immersivechinese.data.local.WordStatsEntity
import com.antinormies.immersivechinese.data.local.WordEntity
import com.antinormies.immersivechinese.domain.ReviewGrade
import com.antinormies.immersivechinese.domain.ReviewScheduler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class ProgressRepository @Inject constructor(
    private val progressDao: ProgressDao,
    private val contentRepository: ContentRepository,
) {
    val stats: Flow<UserStatsEntity?> = progressDao.observeStats()
    val lessonProgress: Flow<List<LessonProgressEntity>> = progressDao.observeLessonProgress()
    val wordStats: Flow<List<WordStatsEntity>> = progressDao.observeWordStats()

    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun today(): String = dayFormat.format(Date())

    suspend fun ensureStats() {
        if (progressDao.getStats() == null) {
            progressDao.upsertStats(UserStatsEntity())
        }
    }

    /** Called when the app opens or a lesson starts: refreshes hearts and streak for the new day. */
    suspend fun refreshDaily() {
        ensureStats()
        val s = progressDao.getStats() ?: return
        val today = today()
        if (s.lastActiveDay != today) {
            val streak = if (s.lastActiveDay == yesterday()) s.streakDays + 1 else 1
            progressDao.upsertStats(
                s.copy(
                    streakDays = streak,
                    bestStreak = maxOf(streak, s.bestStreak),
                    lastActiveDay = today,
                    hearts = DEFAULT_HEARTS,
                )
            )
        }
    }

    suspend fun completeLesson(lessonId: String, xp: Int, scorePercent: Int, minutes: Int) {
        ensureStats()
        val now = System.currentTimeMillis()
        val s = progressDao.getStats() ?: return
        val prev = progressDao.lessonProgress(lessonId)
        progressDao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = true,
                xpEarned = maxOf(prev?.xpEarned ?: 0, xp),
                bestScore = maxOf(prev?.bestScore ?: 0, scorePercent),
                completedAt = now,
            )
        )
        val today = today()
        val streak = if (s.lastActiveDay == today) s.streakDays
        else if (s.lastActiveDay == yesterday()) s.streakDays + 1 else 1
        progressDao.upsertStats(
            s.copy(
                xp = s.xp + xp,
                streakDays = streak,
                bestStreak = maxOf(streak, s.bestStreak),
                lastActiveDay = today,
                lessonsCompleted = s.lessonsCompleted + if (prev?.completed == true) 0 else 1,
                minutesLearned = s.minutesLearned + minutes,
            )
        )
    }

    /** Awards XP and touches the daily streak (used by stories, reviews and conversations). */
    suspend fun awardXp(xp: Int, minutes: Int = 0) {
        ensureStats()
        val s = progressDao.getStats() ?: return
        val today = today()
        val streak = if (s.lastActiveDay == today) s.streakDays
        else if (s.lastActiveDay == yesterday()) s.streakDays + 1 else 1
        progressDao.upsertStats(
            s.copy(
                xp = s.xp + xp,
                streakDays = streak,
                bestStreak = maxOf(streak, s.bestStreak),
                lastActiveDay = today,
                minutesLearned = s.minutesLearned + minutes,
            )
        )
    }

    suspend fun loseHeart() {
        ensureStats()
        val s = progressDao.getStats() ?: return
        progressDao.upsertStats(s.copy(hearts = (s.hearts - 1).coerceAtLeast(0)))
    }

    suspend fun refillHearts() {
        ensureStats()
        val s = progressDao.getStats() ?: return
        progressDao.upsertStats(s.copy(hearts = DEFAULT_HEARTS))
    }

    suspend fun recordWordResult(wordId: String, correct: Boolean, isIntro: Boolean = false) {
        val s = progressDao.wordStats(wordId) ?: WordStatsEntity(wordId)
        val seen = s.timesSeen + 1
        val updated = s.copy(
            timesSeen = seen,
            timesCorrect = s.timesCorrect + if (correct) 1 else 0,
            timesWrong = s.timesWrong + if (correct) 0 else 1,
            mastered = s.mastered || (s.timesCorrect + if (correct) 1 else 0) >= 3,
        )
        progressDao.upsertWordStats(updated)
        if (!correct && !isIntro) {
            progressDao.upsertReviewItem(ReviewScheduler.scheduleAfterWrong(wordId))
        }
    }

    suspend fun masteredWordCount(): Int = progressDao.masteredCount()

    suspend fun dueReviewCount(): Int = progressDao.dueReviewCount(System.currentTimeMillis())

    suspend fun dueReviewItems(): List<Pair<ReviewItemEntity, WordEntity>> {
        contentRepository.ensureSeeded()
        val items = progressDao.dueReviews(System.currentTimeMillis())
        if (items.isEmpty()) return emptyList()
        val words = contentRepository.allWords().associateBy { it.id }
        return items.mapNotNull { item -> words[item.wordId]?.let { item to it } }
    }

    suspend fun gradeReview(item: ReviewItemEntity, wordId: String, grade: ReviewGrade) {
        val graded = ReviewScheduler.grade(item, grade)
        if (ReviewScheduler.isMastered(graded)) {
            progressDao.deleteReviewItem(wordId)
        } else {
            progressDao.upsertReviewItem(graded)
        }
        if (grade == ReviewGrade.GOOD || grade == ReviewGrade.EASY || grade == ReviewGrade.HARD) {
            recordWordResult(wordId, correct = true)
        } else {
            recordWordResult(wordId, correct = false)
        }
    }

    suspend fun statsNow(): UserStatsEntity? = progressDao.getStats()

    private fun yesterday(): String = dayFormat.format(Date(System.currentTimeMillis() - 86_400_000L))

    companion object {
        const val DEFAULT_HEARTS = 5
    }
}
