package com.antinormies.immersivechinese.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.domain.usecase.GetMasteredWordCountUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveSettingsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveStatsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.RefillHeartsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.SetDailyGoalUseCase
import com.antinormies.immersivechinese.core.domain.usecase.SetShowPinyinUseCase
import com.antinormies.immersivechinese.core.domain.usecase.SetShowTranslationUseCase
import com.antinormies.immersivechinese.core.domain.usecase.SetUnlimitedHeartsUseCase
import com.antinormies.immersivechinese.core.model.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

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
    val wordsPerLevel: Map<Int, Int> = emptyMap(),
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val observeStats: ObserveStatsUseCase,
    private val observeSettings: ObserveSettingsUseCase,
    private val getMasteredWordCount: GetMasteredWordCountUseCase,
    private val refillHeartsUseCase: RefillHeartsUseCase,
    private val setShowPinyinUseCase: SetShowPinyinUseCase,
    private val setShowTranslationUseCase: SetShowTranslationUseCase,
    private val setUnlimitedHeartsUseCase: SetUnlimitedHeartsUseCase,
    private val setDailyGoalUseCase: SetDailyGoalUseCase,
) : ViewModel() {

    private val masteredFlow = MutableStateFlow(0)

    private val profileFlow: kotlinx.coroutines.flow.Flow<ProfileUiState> = observeStats()
        .combine(observeSettings()) { stats, settings -> stats to settings }
        .combine(masteredFlow) { (stats, settings), mastered ->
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
        }

    val uiState: StateFlow<ProfileUiState> = profileFlow.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        ProfileUiState(),
    )

    init {
        viewModelScope.launch { masteredFlow.value = getMasteredWordCount() }
    }

    fun refresh() {
        viewModelScope.launch { masteredFlow.value = getMasteredWordCount() }
    }

    fun setShowPinyin(show: Boolean) = viewModelScope.launch { setShowPinyinUseCase(show) }
    fun setShowTranslation(show: Boolean) = viewModelScope.launch { setShowTranslationUseCase(show) }
    fun setUnlimitedHearts(unlimited: Boolean) = viewModelScope.launch { setUnlimitedHeartsUseCase(unlimited) }
    fun setDailyGoal(minutes: Int) = viewModelScope.launch { setDailyGoalUseCase(minutes) }
    fun refillHearts() = viewModelScope.launch { refillHeartsUseCase() }
}
