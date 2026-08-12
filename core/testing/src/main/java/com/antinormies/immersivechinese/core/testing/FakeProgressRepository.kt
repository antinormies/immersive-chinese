package com.antinormies.immersivechinese.core.testing

import com.antinormies.immersivechinese.core.data.repository.ProgressRepository
import com.antinormies.immersivechinese.core.model.LessonProgress
import com.antinormies.immersivechinese.core.model.ReviewGrade
import com.antinormies.immersivechinese.core.model.ReviewItem
import com.antinormies.immersivechinese.core.model.UserStats
import com.antinormies.immersivechinese.core.model.Word
import com.antinormies.immersivechinese.core.model.WordStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeProgressRepository : ProgressRepository {
    override val stats: Flow<UserStats?> = flowOf(null)
    override val lessonProgress: Flow<List<LessonProgress>> = flowOf(emptyList())
    override val wordStats: Flow<List<WordStats>> = flowOf(emptyList())
    override suspend fun ensureStats() {}
    override suspend fun refreshDaily() {}
    override suspend fun completeLesson(lessonId: String, xp: Int, scorePercent: Int, minutes: Int) {}
    override suspend fun awardXp(xp: Int, minutes: Int) {}
    override suspend fun loseHeart() {}
    override suspend fun refillHearts() {}
    override suspend fun recordWordResult(wordId: String, correct: Boolean, isIntro: Boolean) {}
    override suspend fun masteredWordCount(): Int = 0
    override suspend fun dueReviewCount(): Int = 0
    override suspend fun dueReviewItems(): List<Pair<ReviewItem, Word>> = emptyList()
    override suspend fun gradeReview(item: ReviewItem, wordId: String, grade: ReviewGrade) {}
    override suspend fun statsNow(): UserStats? = null
}
