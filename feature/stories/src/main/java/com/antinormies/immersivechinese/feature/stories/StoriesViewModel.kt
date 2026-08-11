package com.antinormies.immersivechinese.feature.stories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.domain.usecase.GetConversationsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetStoriesUseCase
import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.HskLevel
import com.antinormies.immersivechinese.core.model.Story
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StoriesUiState(
    val loading: Boolean = true,
    val stories: List<Pair<HskLevel, List<Story>>> = emptyList(),
    val conversations: List<Pair<HskLevel, List<Conversation>>> = emptyList(),
)

@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val getStories: GetStoriesUseCase,
    private val getConversations: GetConversationsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(StoriesUiState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        val stories = getStories()
        val conversations = getConversations()
        _state.value = StoriesUiState(loading = false, stories = stories, conversations = conversations)
    }
}
