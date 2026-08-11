package com.antinormies.immersivechinese.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.domain.usecase.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val name: String = "",
    val startingLevel: Int = 1,
    val dailyGoalMinutes: Int = 10,
    val unlimitedHearts: Boolean = false,
    val canContinue: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state = _state.asStateFlow()

    fun onNameChange(name: String) {
        _state.update { it.copy(name = name.trim(), canContinue = name.trim().isNotEmpty()) }
    }

    fun onLevelChange(level: Int) = _state.update { it.copy(startingLevel = level) }
    fun onGoalChange(minutes: Int) = _state.update { it.copy(dailyGoalMinutes = minutes) }
    fun onUnlimitedHeartsChange(value: Boolean) = _state.update { it.copy(unlimitedHearts = value) }

    fun saveAndContinue(onDone: () -> Unit) {
        val s = state.value
        if (!s.canContinue) return
        viewModelScope.launch {
            completeOnboarding(s.name, s.startingLevel, s.dailyGoalMinutes, s.unlimitedHearts)
            onDone()
        }
    }
}
