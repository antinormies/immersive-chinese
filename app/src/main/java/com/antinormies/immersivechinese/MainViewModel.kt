package com.antinormies.immersivechinese

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.domain.usecase.RefreshDailyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val refreshDaily: RefreshDailyUseCase,
) : ViewModel() {

    fun refresh() {
        viewModelScope.launch { refreshDaily() }
    }
}
