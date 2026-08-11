package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.prefs.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    fun check(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val onboarded = settingsRepository.settings.first().onboarded
            onResult(onboarded)
        }
    }
}
