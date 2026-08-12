package com.antinormies.immersivechinese.core.data.repository

import com.antinormies.immersivechinese.core.data.local.LessonProgressEntity
import com.antinormies.immersivechinese.core.data.local.ProgressDao
import com.antinormies.immersivechinese.core.data.local.ReviewItemEntity
import com.antinormies.immersivechinese.core.data.local.UserStatsEntity
import com.antinormies.immersivechinese.core.data.local.WordStatsEntity
import com.antinormies.immersivechinese.core.data.local.toEntity
import com.antinormies.immersivechinese.core.data.local.toModel
import com.antinormies.immersivechinese.core.model.DEFAULT_HEARTS
import com.antinormies.immersivechinese.core.model.LessonProgress
import com.antinormies.immersivechinese.core.model.ReviewGrade
import com.antinormies.immersivechinese.core.model.ReviewItem
import com.antinormies.immersivechinese.core.model.UserStats
import com.antinormies.immersivechinese.core.model.Word
import com.antinormies.immersivechinese.core.model.WordStats
import com.antinormies.immersivechinese.core.model.gradeReview
import com.antinormies.immersivechinese.core.model.isReviewMastered
import com.antinormies.immersivechinese.core.model.scheduleAfterWrong
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import javax.inject.Inject
import javax.inject.Singleton

interface ProgressRepository {
    val stats: Flow<UserStats?>
    val lessonProgress: Flow<List<LessonProgress>>
    val wordStats: Flow<List<WordStats>>
    suspend fun ensureStats()
    suspend fun refreshDaily()
    suspend fun completeLesson(lessonId: String, xp: Int, scorePercent: Int, minutes: Int)
    suspend fun awardXp(xp: Int, minutes: Int = 0)
    suspend fun loseHeart()
    suspend fun refillHearts()
    suspend fun recordWordResult(wordId: String, correct: Boolean, isIntro: Boolean = false)
    suspend fun masteredWordCount(): Int
    suspend fun dueReviewCount(): Int
    suspend fun dueReviewItems(): List<Pair<ReviewItem, Word>>
    suspend fun gradeReview(item: ReviewItem, wordId: String, grade: ReviewGrade)
    suspend fun statsNow(): UserStats?
}

@Singleton
class OfflineProgressRepository @Inject constructor(
    private val progressDao: ProgressDao,
    private val contentRepository: ContentRepository,
) : ProgressRepository {

    override val stats: Flow<UserStats?> = progressDao.observeStats().map { it?.toModel() }
    override val lessonProgress: Flow<List<LessonProgress>> =
        progressDao.observeLessonProgress().map { list -> list.map { it.toModel() } }
    override val wordStats: Flow<List<WordStats>> =
        progressDao.observeWordStats().map { list -> list.map { it.toModel() } }

    private val dayFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private fun today(): String = LocalDate.now().format(dayFormat)
    private fun yesterday(): String = LocalDate.now().minusDays(1).format(dayFormat)

    override suspend fun ensureStats() {
        if (progressDao.getStats() == null) progressDao.upsertStats(UserStatsEntity())
    }

    override suspend fun refreshDaily() {
        ensureStats()
        val s = progressDao.getStats() ?: return
        val today = today()
        if (s.lastActiveDay != today) {
            val streak = if (s.lastActiveDay == yesterday()) s.streakDays + 1 else 1
            progressDao.upsertStats(
                s.toModel().copy(
                    streakDays = streak,
                    bestStreak = maxOf(streak, s.bestStreak),
                    lastActiveDay = today,
                    hearts = DEFAULT_HEARTS,
                ).toEntity(),
            )
        }
    }

    override suspend fun completeLesson(lessonId: String, xp: Int, scorePercent: Int, minutes: Int) {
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
            ),
        )
        val today = today()
        val streak = if (s.lastActiveDay == today) s.streakDays
        else if (s.lastActiveDay == yesterday()) s.streakDays + 1 else 1
        progressDao.upsertStats(
            s.toModel().copy(
                xp = s.xp + xp,
                streakDays = streak,
                bestStreak = maxOf(streak, s.bestStreak),
                lastActiveDay = today,
                lessonsCompleted = s.lessonsCompleted + if (prev?.completed == true) 0 else 1,
                minutesLearned = s.minutesLearned + minutes,
            ).toEntity(),
        )
    }

    override suspend fun awardXp(xp: Int, minutes: Int) {
        ensureStats()
        val s = progressDao.getStats() ?: return
        val today = today()
        val streak = if (s.lastActiveDay == today) s.streakDays
        else if (s.lastActiveDay == yesterday()) s.streakDays + 1 else 1
        progressDao.upsertStats(
            s.toModel().copy(
                xp = s.xp + xp,
                streakDays = streak,
                bestStreak = maxOf(streak, s.bestStreak),
                lastActiveDay = today,
                minutesLearned = s.minutesLearned + minutes,
            ).toEntity(),
        )
    }

    override suspend fun loseHeart() {
        ensureStats()
        val s = progressDao.getStats() ?: return
        progressDao.upsertStats(s.toModel().copy(hearts = (s.hearts - 1).coerceAtLeast(0)).toEntity())
    }

    override suspend fun refillHearts() {
        ensureStats()
        val s = progressDao.getStats() ?: return
        progressDao.upsertStats(s.toModel().copy(hearts = DEFAULT_HEARTS).toEntity())
    }

    override suspend fun recordWordResult(wordId: String, correct: Boolean, isIntro: Boolean) {
        if (wordId.isBlank()) return
        updateWordStats(wordId, correct)
        if (!correct && !isIntro) {
            progressDao.upsertReviewItem(scheduleAfterWrong(wordId).toEntity())
        }
    }

    private suspend fun updateWordStats(wordId: String, correct: Boolean) {
        val s = progressDao.wordStats(wordId) ?: WordStatsEntity(wordId)
        val updated = s.toModel().copy(
            timesSeen = s.timesSeen + 1,
            timesCorrect = s.timesCorrect + if (correct) 1 else 0,
            timesWrong = s.timesWrong + if (correct) 0 else 1,
            mastered = s.mastered || (s.timesCorrect + if (correct) 1 else 0) >= 3,
        )
        progressDao.upsertWordStats(updated.toEntity())
        if (correct && s.timesCorrect == 0) {
            val stats = progressDao.getStats()
            val base = stats?.toModel() ?: UserStats()
            progressDao.upsertStats(base.copy(wordsLearned = base.wordsLearned + 1).toEntity())
        }
    }

    override suspend fun masteredWordCount(): Int = progressDao.masteredCount()

    override suspend fun dueReviewCount(): Int = progressDao.dueReviewCount(System.currentTimeMillis())

    override suspend fun dueReviewItems(): List<Pair<ReviewItem, Word>> {
        contentRepository.ensureSeeded()
        val items = progressDao.dueReviews(System.currentTimeMillis())
        if (items.isEmpty()) return emptyList()
        val words = contentRepository.allWords().associateBy { it.id }
        return items.mapNotNull { item -> words[item.wordId]?.let { item.toModel() to it } }
    }

    override suspend fun gradeReview(item: ReviewItem, wordId: String, grade: ReviewGrade) {
        val graded = gradeReview(item, grade)
        if (isReviewMastered(graded)) {
            progressDao.deleteReviewItem(wordId)
        } else {
            progressDao.upsertReviewItem(graded.toEntity())
        }
        updateWordStats(wordId, correct = grade != ReviewGrade.AGAIN)
    }

    override suspend fun statsNow(): UserStats? = progressDao.getStats()?.toModel()
}
