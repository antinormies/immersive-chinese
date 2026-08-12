package com.antinormies.immersivechinese.core.domain.usecase

import com.antinormies.immersivechinese.core.data.prefs.SettingsRepository
import com.antinormies.immersivechinese.core.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveOnboardingStatusUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<Boolean> = settingsRepository.settings.map { it.onboarded }
}

class CompleteOnboardingUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(name: String, startingLevel: Int, dailyGoalMinutes: Int, unlimitedHearts: Boolean) =
        settingsRepository.completeOnboarding(name, startingLevel, dailyGoalMinutes, unlimitedHearts)
}

class ObserveSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = settingsRepository.settings
}

class SetShowPinyinUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(show: Boolean) = settingsRepository.setShowPinyin(show)
}

class SetShowTranslationUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(show: Boolean) = settingsRepository.setShowTranslation(show)
}

class SetUnlimitedHeartsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(unlimited: Boolean) = settingsRepository.setUnlimitedHearts(unlimited)
}

class SetDailyGoalUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(minutes: Int) = settingsRepository.setDailyGoal(minutes)
}
