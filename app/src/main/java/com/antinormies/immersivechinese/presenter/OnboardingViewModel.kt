package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.prefs.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val name: String = "",
    val startingLevel: Int = 1,
    val dailyGoalMinutes: Int = 10,
    val unlimitedHearts: Boolean = false,
    val canContinue: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state = _state.asStateFlow()

    fun onNameChange(name: String) {
        update { it.copy(name = name.trim(), canContinue = name.trim().isNotEmpty()) }
    }

    fun onLevelChange(level: Int) = update { it.copy(startingLevel = level) }

    fun onGoalChange(minutes: Int) = update { it.copy(dailyGoalMinutes = minutes) }

    fun onUnlimitedHeartsChange(value: Boolean) = update { it.copy(unlimitedHearts = value) }

    fun saveAndContinue(onDone: () -> Unit) {
        val s = state.value
        if (!s.canContinue) return
        viewModelScope.launch {
            settingsRepository.completeOnboarding(
                name = s.name,
                startingLevel = s.startingLevel,
                dailyGoalMinutes = s.dailyGoalMinutes,
                unlimitedHearts = s.unlimitedHearts,
            )
            onDone()
        }
    }

    private fun update(transform: (OnboardingUiState) -> OnboardingUiState) {
        _state.value = transform(state.value)
    }
}
