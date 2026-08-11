package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.local.ConversationEntity
import com.antinormies.immersivechinese.data.local.StoryEntity
import com.antinormies.immersivechinese.data.repository.ContentRepository
import com.antinormies.immersivechinese.domain.HskLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StoriesUiState(
    val loading: Boolean = true,
    val stories: List<Pair<HskLevel, List<StoryEntity>>> = emptyList(),
    val conversations: List<Pair<HskLevel, List<ConversationEntity>>> = emptyList(),
)

@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(StoriesUiState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            contentRepository.ensureSeeded()
            val stories = HskLevel.entries.mapNotNull { level ->
                val list = contentRepository.storiesByLevel(level.level)
                if (list.isEmpty()) null else level to list
            }
            val conversations = HskLevel.entries.mapNotNull { level ->
                val list = contentRepository.conversationsByLevel(level.level)
                if (list.isEmpty()) null else level to list
            }
            _state.value = StoriesUiState(loading = false, stories = stories, conversations = conversations)
        }
    }
}
