package com.antinormies.immersivechinese.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.domain.usecase.GetDueReviewCountUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetLessonsForLevelUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveLessonProgressUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveSettingsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveStatsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.RefreshDailyUseCase
import com.antinormies.immersivechinese.core.domain.usecase.SeedContentIfNeededUseCase
import com.antinormies.immersivechinese.core.model.AppSettings
import com.antinormies.immersivechinese.core.model.HskLevel
import com.antinormies.immersivechinese.core.model.UserStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LessonNodeUi(
    val id: String,
    val level: Int,
    val index: Int,
    val title: String,
    val completed: Boolean,
    val locked: Boolean,
)

data class HomeUiState(
    val loading: Boolean = true,
    val name: String = "",
    val stats: UserStats? = null,
    val nodes: List<LessonNodeUi> = emptyList(),
    val settings: AppSettings = AppSettings(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val seed: SeedContentIfNeededUseCase,
    private val refreshDaily: RefreshDailyUseCase,
    private val getLessons: GetLessonsForLevelUseCase,
    private val observeStats: ObserveStatsUseCase,
    private val observeLessonProgress: ObserveLessonProgressUseCase,
    private val getDueReviewCount: GetDueReviewCountUseCase,
    private val observeSettings: ObserveSettingsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    private val _dueCount = MutableStateFlow(0)
    val dueCount = _dueCount.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    fun refresh() {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        seed()
        refreshDaily()
        val stats = observeStats().first()
        val progress = observeLessonProgress().first()
        val settings = observeSettings().first()
        val completedIds = progress.filter { it.completed }.map { it.lessonId }.toSet()
        val completedByLevel = mutableMapOf<Int, Int>()
        val nodes = mutableListOf<LessonNodeUi>()
        HskLevel.entries.forEach { hsk ->
            getLessons(hsk.level).forEach { lesson ->
                val done = lesson.id in completedIds
                val prevDone = completedByLevel[hsk.level] ?: 0
                nodes.add(LessonNodeUi(lesson.id, lesson.level, lesson.index, lesson.title, done, lesson.index > prevDone))
                if (done) completedByLevel[hsk.level] = prevDone + 1
            }
        }
        _dueCount.value = getDueReviewCount()
        _uiState.value = HomeUiState(
            loading = false,
            name = settings.name,
            stats = stats,
            nodes = nodes,
            settings = settings,
        )
    }
}
