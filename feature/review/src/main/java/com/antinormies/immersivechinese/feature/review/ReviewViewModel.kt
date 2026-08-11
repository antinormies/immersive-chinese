package com.antinormies.immersivechinese.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.domain.usecase.AwardXpUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetDueReviewsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GradeReviewUseCase
import com.antinormies.immersivechinese.core.model.ReviewGrade
import com.antinormies.immersivechinese.core.model.ReviewItem
import com.antinormies.immersivechinese.core.model.Word
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReviewCardUi(val item: ReviewItem, val word: Word)

data class ReviewUiState(
    val loading: Boolean = true,
    val cards: List<ReviewCardUi> = emptyList(),
    val index: Int = 0,
    val revealed: Boolean = false,
    val finished: Boolean = false,
    val xpEarned: Int = 0,
)

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val getDueReviews: GetDueReviewsUseCase,
    private val gradeReview: GradeReviewUseCase,
    private val awardXp: AwardXpUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewUiState())
    val state = _state.asStateFlow()

    private val startTime = System.currentTimeMillis()

    init {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        val due = getDueReviews()
        _state.value = ReviewUiState(loading = false, cards = due.map { ReviewCardUi(it.first, it.second) })
    }

    val current: ReviewCardUi? get() = _state.value.cards.getOrNull(_state.value.index)

    fun reveal() = _state.update { it.copy(revealed = true) }

    fun grade(grade: ReviewGrade) {
        val s = _state.value
        val card = s.cards.getOrNull(s.index) ?: return
        if (!s.revealed) return
        val xp = when (grade) {
            ReviewGrade.GOOD, ReviewGrade.EASY -> 5
            ReviewGrade.HARD -> 3
            ReviewGrade.AGAIN -> 0
        }
        viewModelScope.launch { gradeReview(card.item, card.word.id, grade) }
        val next = s.index + 1
        if (next >= s.cards.size) {
            finish(s.xpEarned + xp)
        } else {
            _state.update { it.copy(index = next, revealed = false, xpEarned = it.xpEarned + xp) }
        }
    }

    fun finish(extraXp: Int = _state.value.xpEarned) {
        val s = _state.value
        if (s.finished) return
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(0)
        viewModelScope.launch { if (extraXp > 0) awardXp(extraXp, minutes) }
        _state.update { it.copy(finished = true, xpEarned = extraXp) }
    }
}
