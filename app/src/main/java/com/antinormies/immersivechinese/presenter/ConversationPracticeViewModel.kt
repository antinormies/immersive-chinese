package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.local.ConversationEntity
import com.antinormies.immersivechinese.data.local.ConversationLineEntity
import com.antinormies.immersivechinese.data.repository.ContentRepository
import com.antinormies.immersivechinese.data.repository.ProgressRepository
import com.antinormies.immersivechinese.speech.HanziPinyinTable
import com.antinormies.immersivechinese.speech.ListeningState
import com.antinormies.immersivechinese.speech.PinyinUtils
import com.antinormies.immersivechinese.speech.SpeechGrader
import com.antinormies.immersivechinese.speech.SpeechValidator
import com.antinormies.immersivechinese.speech.TtsEngine
import com.antinormies.immersivechinese.speech.VoiceMatch
import com.antinormies.immersivechinese.speech.VoiceResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ConversationPracticeUiState(
    val loading: Boolean = true,
    val conversation: ConversationEntity? = null,
    val lines: List<ConversationLineEntity> = emptyList(),
    val currentIndex: Int = 0,
    val phase: LessonPhase = LessonPhase.ANSWERING,
    val listening: Boolean = false,
    val feedback: SpeechFeedback? = null,
    val xpGained: Int = 0,
    val finished: Boolean = false,
) {
    val currentLine: ConversationLineEntity? get() = lines.getOrNull(currentIndex)
}

@HiltViewModel
class ConversationPracticeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val speechValidator: SpeechValidator,
    private val ttsEngine: TtsEngine,
) : ViewModel() {

    private val conversationId: String = savedStateHandle["conversationId"] ?: ""

    private val _state = MutableStateFlow(ConversationPracticeUiState())
    val state = _state.asStateFlow()

    private var pinyinTable: HanziPinyinTable? = null
    private val startTime = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            contentRepository.ensureSeeded()
            pinyinTable = contentRepository.pinyinTable()
            val conversation = (1..5).firstNotNullOfOrNull { level ->
                contentRepository.conversationsByLevel(level).firstOrNull { it.id == conversationId }
            }
            val lines = conversation?.let { contentRepository.linesFor(it.id) }.orEmpty()
            _state.value = ConversationPracticeUiState(
                loading = false,
                conversation = conversation,
                lines = lines,
            )
        }
    }

    fun playCurrentLine() {
        _state.value.currentLine?.let { ttsEngine.speak(it.hanzi) }
    }

    fun playPreviousLine() {
        val s = _state.value
        if (s.currentIndex > 0) ttsEngine.speak(s.lines[s.currentIndex - 1].hanzi)
    }

    fun startListening() {
        val s = _state.value
        if (s.phase != LessonPhase.ANSWERING) return
        _state.updateConv { it.copy(listening = true, feedback = null) }
        viewModelScope.launch {
            val result = speechValidator.startListening { l ->
                _state.updateConv { it.copy(listening = l != ListeningState.IDLE) }
            }.await()
            val line = s.currentLine ?: return@launch
            when (result) {
                is VoiceResult.Success -> {
                    if (result.text.isBlank()) {
                        _state.updateConv {
                            it.copy(listening = false, feedback = SpeechFeedback(VoiceMatch.ERROR, "I couldn't hear anything — try again", ""))
                        }
                        return@launch
                    }
                    val table = pinyinTable ?: return@launch
                    val v = SpeechGrader.validate(result.text, line.hanzi, line.pinyin, table)
                    _state.updateConv { it.copy(listening = false) }
                    when (v.match) {
                        VoiceMatch.PERFECT, VoiceMatch.CORRECT -> {
                            _state.updateConv {
                                it.copy(
                                    feedback = SpeechFeedback(v.match, if (v.match == VoiceMatch.PERFECT) "Perfect! 🎉" else "Great! ✅", v.recognized),
                                    phase = LessonPhase.CORRECT,
                                    xpGained = it.xpGained + 10,
                                )
                            }
                        }
                        VoiceMatch.ALMOST -> {
                            _state.updateConv {
                                it.copy(feedback = SpeechFeedback(v.match, "Almost — try once more", v.recognized))
                            }
                        }
                        else -> {
                            _state.updateConv {
                                it.copy(feedback = SpeechFeedback(v.match, "Not quite — tap the speaker to listen, then try again", v.recognized))
                            }
                        }
                    }
                }
                is VoiceResult.Failure -> {
                    _state.updateConv {
                        it.copy(listening = false, feedback = SpeechFeedback(VoiceMatch.ERROR, result.message, ""))
                    }
                }
            }
        }
    }

    fun validateTypedAnswer(text: String) {
        val s = _state.value
        val line = s.currentLine ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val hanziMatch = PinyinUtils.normalizeHanzi(clean) == PinyinUtils.normalizeHanzi(line.hanzi)
        val typedNoTones = PinyinUtils.stripTones(clean).replace(" ", "")
        val targetNoTones = PinyinUtils.stripTones(line.pinyin).replace(" ", "")
        if (hanziMatch || typedNoTones == targetNoTones) {
            _state.updateConv {
                it.copy(feedback = SpeechFeedback(VoiceMatch.PERFECT, "Correct! ✅", clean), phase = LessonPhase.CORRECT, xpGained = it.xpGained + 10)
            }
        } else {
            _state.updateConv { it.copy(feedback = SpeechFeedback(VoiceMatch.WRONG, "The line is ${line.hanzi} (${line.pinyin})", clean)) }
        }
    }

    fun nextLine() {
        val s = _state.value
        if (s.phase != LessonPhase.CORRECT) return
        val next = s.currentIndex + 1
        if (next >= s.lines.size) {
            finish()
        } else {
            _state.updateConv {
                it.copy(currentIndex = next, phase = LessonPhase.ANSWERING, feedback = null)
            }
        }
    }

    fun finish() {
        val s = _state.value
        if (s.finished) return
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        viewModelScope.launch { progressRepository.awardXp(s.xpGained, minutes) }
        _state.updateConv { it.copy(finished = true) }
    }

    override fun onCleared() {
        speechValidator.shutdown()
        ttsEngine.stop()
        super.onCleared()
    }
}

private fun MutableStateFlow<ConversationPracticeUiState>.updateConv(transform: (ConversationPracticeUiState) -> ConversationPracticeUiState) {
    value = transform(value)
}
