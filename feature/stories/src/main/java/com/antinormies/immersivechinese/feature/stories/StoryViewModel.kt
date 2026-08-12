package com.antinormies.immersivechinese.feature.stories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.common.HanziInfo
import com.antinormies.immersivechinese.core.common.HanziSegment
import com.antinormies.immersivechinese.core.common.HanziSegmenter
import com.antinormies.immersivechinese.core.common.TtsEngine
import com.antinormies.immersivechinese.core.common.buildHanziLookup
import com.antinormies.immersivechinese.core.domain.usecase.AwardXpUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetAllWordsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetPinyinTableUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetStoryUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveSettingsUseCase
import com.antinormies.immersivechinese.core.model.Story
import com.antinormies.immersivechinese.core.model.StoryQuiz
import com.antinormies.immersivechinese.core.model.StorySentence
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StoryUiState(
    val loading: Boolean = true,
    val story: Story? = null,
    val sentences: List<StorySentence> = emptyList(),
    val questions: List<StoryQuiz> = emptyList(),
    val readDone: Boolean = false,
    val showPinyin: Boolean = true,
    val showTranslation: Boolean = false,
    val quizIndex: Int = 0,
    val selectedOption: Int? = null,
    val quizAnswered: Boolean = false,
    val quizCorrect: Int = 0,
    val finished: Boolean = false,
    val xpEarned: Int = 0,
    val dictionary: Set<String> = emptySet(),
    val lookup: Map<String, HanziInfo> = emptyMap(),
)

@HiltViewModel
class StoryViewModel @Inject constructor(
    private val getStory: GetStoryUseCase,
    private val getAllWords: GetAllWordsUseCase,
    private val getPinyinTable: GetPinyinTableUseCase,
    private val observeSettings: ObserveSettingsUseCase,
    private val ttsEngine: TtsEngine,
    private val awardXp: AwardXpUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(StoryUiState())
    val state = _state.asStateFlow()

    private val startTime = System.currentTimeMillis()

    fun load(storyId: String) {
        viewModelScope.launch {
            val settings = observeSettings().first()
            val content = getStory(storyId)
            val words = getAllWords()
            val lookup = buildHanziLookup(words, getPinyinTable())
            _state.value = StoryUiState(
                loading = false,
                story = content?.story,
                sentences = content?.sentences ?: emptyList(),
                questions = content?.quizzes ?: emptyList(),
                showPinyin = settings.showPinyin,
                showTranslation = settings.showTranslation,
                dictionary = words.map { it.hanzi }.toSet(),
                lookup = lookup,
            )
        }
    }

    fun segmentsFor(text: String): List<HanziSegment> = HanziSegmenter.segment(text, _state.value.dictionary)

    fun explain(text: String): HanziInfo? = _state.value.lookup[text]

    fun togglePinyin() = _state.update { it.copy(showPinyin = !it.showPinyin) }
    fun toggleTranslation() = _state.update { it.copy(showTranslation = !it.showTranslation) }

    fun speak(sentence: StorySentence) = ttsEngine.speak(sentence.hanzi)
    fun speakText(text: String) = ttsEngine.speak(text)

    fun finishReading() = _state.update { it.copy(readDone = true) }

    fun selectOption(index: Int) {
        val s = _state.value
        if (s.quizAnswered) return
        _state.update { it.copy(selectedOption = index) }
    }

    fun checkQuiz() {
        val s = _state.value
        if (s.quizAnswered) return
        val q = s.questions.getOrNull(s.quizIndex) ?: return
        val selected = s.selectedOption ?: return
        val correct = selected == q.answerIndex
        _state.update { it.copy(quizAnswered = true, quizCorrect = it.quizCorrect + if (correct) 1 else 0) }
    }

    fun nextQuestion() {
        val s = _state.value
        if (!s.quizAnswered) return
        if (s.quizIndex + 1 >= s.questions.size) {
            finish()
        } else {
            _state.update { it.copy(quizIndex = it.quizIndex + 1, selectedOption = null, quizAnswered = false) }
        }
    }

    fun finish() {
        val s = _state.value
        if (s.finished) return
        val xp = 10 + s.quizCorrect * 10
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        viewModelScope.launch { awardXp(xp, minutes) }
        _state.update { it.copy(finished = true, xpEarned = xp) }
    }

    override fun onCleared() {
        ttsEngine.stop()
    }
}
