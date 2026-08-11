package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.local.LessonProgressEntity
import com.antinormies.immersivechinese.data.local.UserStatsEntity
import com.antinormies.immersivechinese.data.prefs.AppSettings
import com.antinormies.immersivechinese.data.prefs.SettingsRepository
import com.antinormies.immersivechinese.data.repository.ContentRepository
import com.antinormies.immersivechinese.data.repository.ProgressRepository
import com.antinormies.immersivechinese.domain.Lesson
import com.antinormies.immersivechinese.domain.HskLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LessonNodeUi(
    val level: Int,
    val index: Int,
    val title: String,
    val completed: Boolean,
    val locked: Boolean,
)

data class HomeUiState(
    val loading: Boolean = true,
    val name: String = "",
    val settings: AppSettings = AppSettings(),
    val stats: UserStatsEntity? = null,
    val nodes: List<LessonNodeUi> = emptyList(),
    val levels: List<HskLevel> = HskLevel.entries,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val lessonsCache = HashMap<Int, List<Lesson>>()

    private val refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> =
        combine(
            progressRepository.stats,
            progressRepository.lessonProgress,
            settingsRepository.settings,
            refreshTrigger,
        ) { stats, lessonProgress, settings, _ ->
            HomeUiState(
                loading = lessonsCache.isEmpty(),
                name = settings.name,
                settings = settings,
                stats = stats,
                nodes = buildNodes(lessonProgress),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    private val dueCountFlow = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            contentRepository.ensureSeeded()
            progressRepository.refreshDaily()
            (1..HskLevel.MAX).forEach { level ->
                lessonsCache[level] = contentRepository.lessonsForLevel(level)
            }
            dueCountFlow.value = progressRepository.dueReviewCount()
            refreshTrigger.value++
        }
    }

    fun refresh() {
        viewModelScope.launch {
            progressRepository.refreshDaily()
            dueCountFlow.value = progressRepository.dueReviewCount()
            refreshTrigger.value++
        }
    }

    val dueCount: StateFlow<Int> = dueCountFlow.asStateFlow()

    private fun buildNodes(lessonProgress: List<LessonProgressEntity>): List<LessonNodeUi> {
        val completed = lessonProgress.associateBy { it.lessonId }
        val nodes = mutableListOf<LessonNodeUi>()
        var unlocked = true
        (1..HskLevel.MAX).forEach { level ->
            val lessons = lessonsCache[level].orEmpty()
            if (lessons.isEmpty()) return@forEach
            lessons.forEachIndexed { index, lesson ->
                val isCompleted = completed[lesson.id]?.completed == true
                nodes += LessonNodeUi(
                    level = level,
                    index = index,
                    title = lesson.title,
                    completed = isCompleted,
                    locked = !unlocked,
                )
                if (!isCompleted) unlocked = false
            }
        }
        return nodes
    }
}
