package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.prefs.AppSettings
import com.antinormies.immersivechinese.data.prefs.SettingsRepository
import com.antinormies.immersivechinese.data.repository.ContentRepository
import com.antinormies.immersivechinese.data.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val settings: AppSettings = AppSettings(),
    val xp: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val hearts: Int = 5,
    val lessonsCompleted: Int = 0,
    val wordsLearned: Int = 0,
    val minutesLearned: Int = 0,
    val masteredWords: Int = 0,
    val totalWords: Int = 0,
    val wordsPerLevel: Map<Int, Int> = emptyMap(),
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val masteredFlow = MutableStateFlow(0)

    val uiState: StateFlow<ProfileUiState> = combine(
        progressRepository.stats,
        settingsRepository.settings,
        masteredFlow,
    ) { stats, settings, mastered ->
        ProfileUiState(
            settings = settings,
            xp = stats?.xp ?: 0,
            streak = stats?.streakDays ?: 0,
            bestStreak = stats?.bestStreak ?: 0,
            hearts = stats?.hearts ?: 5,
            lessonsCompleted = stats?.lessonsCompleted ?: 0,
            wordsLearned = stats?.wordsLearned ?: 0,
            minutesLearned = stats?.minutesLearned ?: 0,
            masteredWords = mastered,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    init {
        viewModelScope.launch {
            contentRepository.ensureSeeded()
            masteredFlow.value = progressRepository.masteredWordCount()
        }
    }

    fun refresh() {
        viewModelScope.launch { masteredFlow.value = progressRepository.masteredWordCount() }
    }

    fun setShowPinyin(show: Boolean) = viewModelScope.launch { settingsRepository.setShowPinyin(show) }
    fun setShowTranslation(show: Boolean) = viewModelScope.launch { settingsRepository.setShowTranslation(show) }
    fun setUnlimitedHearts(unlimited: Boolean) = viewModelScope.launch { settingsRepository.setUnlimitedHearts(unlimited) }
    fun setDailyGoal(minutes: Int) = viewModelScope.launch { settingsRepository.setDailyGoal(minutes) }
    fun refillHearts() = viewModelScope.launch { progressRepository.refillHearts() }
}
