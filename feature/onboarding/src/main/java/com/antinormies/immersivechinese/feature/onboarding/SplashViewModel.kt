package com.antinormies.immersivechinese.feature.onboarding

import androidx.lifecycle.ViewModel
import com.antinormies.immersivechinese.core.domain.usecase.ObserveOnboardingStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    observeOnboardingStatus: ObserveOnboardingStatusUseCase,
) : ViewModel() {
    val isOnboarded: Flow<Boolean> = observeOnboardingStatus()
}
