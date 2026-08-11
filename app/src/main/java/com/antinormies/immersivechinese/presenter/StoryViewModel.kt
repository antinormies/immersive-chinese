package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.local.StoryEntity
import com.antinormies.immersivechinese.data.local.StoryQuizEntity
import com.antinormies.immersivechinese.data.local.StorySentenceEntity
import com.antinormies.immersivechinese.data.prefs.SettingsRepository
import com.antinormies.immersivechinese.data.repository.ContentRepository
import com.antinormies.immersivechinese.data.repository.ProgressRepository
import com.antinormies.immersivechinese.speech.TtsEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class StoryUiState(
    val loading: Boolean = true,
    val story: StoryEntity? = null,
    val sentences: List<StorySentenceEntity> = emptyList(),
    val questions: List<StoryQuizEntity> = emptyList(),
    val readDone: Boolean = false,
    val showPinyin: Boolean = true,
    val showTranslation: Boolean = false,
    val quizIndex: Int = 0,
    val selectedOption: Int? = null,
    val quizAnswered: Boolean = false,
    val quizCorrect: Int = 0,
    val finished: Boolean = false,
    val xpEarned: Int = 0,
)

@HiltViewModel
class StoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val ttsEngine: TtsEngine,
) : ViewModel() {

    private val storyId: String = savedStateHandle["storyId"] ?: ""

    private val _state = MutableStateFlow(StoryUiState())
    val state = _state.asStateFlow()

    private val startTime = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            contentRepository.ensureSeeded()
            val settings = settingsRepository.settings.first()
            val sentences = contentRepository.sentencesFor(storyId)
            val questions = contentRepository.quizzesFor(storyId)
            val story = (1..5).firstNotNullOfOrNull { level ->
                contentRepository.storiesByLevel(level).firstOrNull { it.id == storyId }
            }
            _state.value = StoryUiState(
                loading = false,
                story = story,
                sentences = sentences,
                questions = questions,
                showPinyin = settings.showPinyin,
                showTranslation = settings.showTranslation,
            )
        }
    }

    fun togglePinyin() = _state.updateStory { it.copy(showPinyin = !it.showPinyin) }
    fun toggleTranslation() = _state.updateStory { it.copy(showTranslation = !it.showTranslation) }

    fun speak(sentence: StorySentenceEntity) = ttsEngine.speak(sentence.hanzi)
    fun speakText(text: String) = ttsEngine.speak(text)

    fun finishReading() = _state.updateStory { it.copy(readDone = true) }

    fun selectOption(index: Int) {
        val s = _state.value
        if (s.quizAnswered) return
        _state.updateStory { it.copy(selectedOption = index) }
    }

    fun checkQuiz() {
        val s = _state.value
        if (s.quizAnswered) return
        val q = s.questions.getOrNull(s.quizIndex) ?: return
        val selected = s.selectedOption ?: return
        val correct = selected == q.answerIndex
        _state.updateStory { it.copy(quizAnswered = true, quizCorrect = it.quizCorrect + if (correct) 1 else 0) }
    }

    fun nextQuestion() {
        val s = _state.value
        if (!s.quizAnswered) return
        if (s.quizIndex + 1 >= s.questions.size) {
            finish()
        } else {
            _state.updateStory {
                it.copy(quizIndex = it.quizIndex + 1, selectedOption = null, quizAnswered = false)
            }
        }
    }

    fun finish() {
        val s = _state.value
        if (s.finished) return
        val xp = 10 + s.quizCorrect * 10
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        viewModelScope.launch { progressRepository.awardXp(xp, minutes) }
        _state.updateStory { it.copy(finished = true, xpEarned = xp) }
    }
}

private fun MutableStateFlow<StoryUiState>.updateStory(transform: (StoryUiState) -> StoryUiState) {
    value = transform(value)
}
