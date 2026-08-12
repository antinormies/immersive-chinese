package com.antinormies.immersivechinese.core.domain.usecase

import com.antinormies.immersivechinese.core.data.repository.ProgressRepository
import com.antinormies.immersivechinese.core.model.ReviewGrade
import com.antinormies.immersivechinese.core.model.ReviewItem
import com.antinormies.immersivechinese.core.model.Word
import javax.inject.Inject

class RefreshDailyUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke() = repository.refreshDaily()
}

class EnsureStatsUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke() = repository.ensureStats()
}

class CompleteLessonUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke(lessonId: String, xp: Int, scorePercent: Int, minutes: Int) =
        repository.completeLesson(lessonId, xp, scorePercent, minutes)
}

class AwardXpUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke(xp: Int, minutes: Int = 0) = repository.awardXp(xp, minutes)
}

class LoseHeartUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke() = repository.loseHeart()
}

class RefillHeartsUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke() = repository.refillHearts()
}

class RecordWordResultUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke(wordId: String, correct: Boolean, isIntro: Boolean = false) =
        repository.recordWordResult(wordId, correct, isIntro)
}

class GetDueReviewCountUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke(): Int = repository.dueReviewCount()
}

class GetDueReviewsUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke(): List<Pair<ReviewItem, Word>> = repository.dueReviewItems()
}

class GradeReviewUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke(item: ReviewItem, wordId: String, grade: ReviewGrade) =
        repository.gradeReview(item, wordId, grade)
}

class GetMasteredWordCountUseCase @Inject constructor(
    private val repository: ProgressRepository,
) {
    suspend operator fun invoke(): Int = repository.masteredWordCount()
}
