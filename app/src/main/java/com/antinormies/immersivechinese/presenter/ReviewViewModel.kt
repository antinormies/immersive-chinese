package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.local.ReviewItemEntity
import com.antinormies.immersivechinese.data.local.WordEntity
import com.antinormies.immersivechinese.data.repository.ProgressRepository
import com.antinormies.immersivechinese.domain.ReviewGrade
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReviewCardUi(val item: ReviewItemEntity, val word: WordEntity)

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
    private val progressRepository: ProgressRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewUiState())
    val state = _state.asStateFlow()

    private val startTime = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            val due = progressRepository.dueReviewItems()
            _state.value = ReviewUiState(
                loading = false,
                cards = due.map { ReviewCardUi(it.first, it.second) },
            )
        }
    }

    val current: ReviewCardUi? get() = _state.value.cards.getOrNull(_state.value.index)

    fun reveal() = _state.updateReview { it.copy(revealed = true) }

    fun grade(grade: ReviewGrade) {
        val s = _state.value
        val card = s.cards.getOrNull(s.index) ?: return
        if (!s.revealed) return
        val xp = when (grade) {
            ReviewGrade.GOOD, ReviewGrade.EASY -> 5
            ReviewGrade.HARD -> 3
            ReviewGrade.AGAIN -> 0
        }
        viewModelScope.launch {
            progressRepository.gradeReview(card.item, card.word.id, grade)
        }
        val next = s.index + 1
        if (next >= s.cards.size) {
            finish(s.xpEarned + xp)
        } else {
            _state.updateReview { it.copy(index = next, revealed = false, xpEarned = it.xpEarned + xp) }
        }
    }

    fun finish(extraXp: Int = _state.value.xpEarned) {
        val s = _state.value
        if (s.finished) return
        val xp = extraXp
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(0)
        viewModelScope.launch {
            if (xp > 0) progressRepository.awardXp(xp, minutes)
        }
        _state.updateReview { it.copy(finished = true, xpEarned = xp) }
    }
}

private fun MutableStateFlow<ReviewUiState>.updateReview(transform: (ReviewUiState) -> ReviewUiState) {
    value = transform(value)
}
