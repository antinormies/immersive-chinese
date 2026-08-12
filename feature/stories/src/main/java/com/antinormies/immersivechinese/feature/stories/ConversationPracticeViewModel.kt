package com.antinormies.immersivechinese.feature.stories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.core.common.HanziInfo
import com.antinormies.immersivechinese.core.common.HanziPinyinTable
import com.antinormies.immersivechinese.core.common.HanziSegment
import com.antinormies.immersivechinese.core.common.HanziSegmenter
import com.antinormies.immersivechinese.core.common.ListeningState
import com.antinormies.immersivechinese.core.common.buildHanziLookup
import com.antinormies.immersivechinese.core.common.PinyinUtils
import com.antinormies.immersivechinese.core.common.SpeechGrader
import com.antinormies.immersivechinese.core.common.SpeechValidator
import com.antinormies.immersivechinese.core.common.TtsEngine
import com.antinormies.immersivechinese.core.common.VoiceMatch
import com.antinormies.immersivechinese.core.common.VoiceResult
import com.antinormies.immersivechinese.core.domain.usecase.AwardXpUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetAllWordsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetConversationUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetPinyinTableUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveSettingsUseCase
import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.ConversationLine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ConversationPhase { ANSWERING, CORRECT, FINISHED }

data class SpeechFeedback(
    val match: VoiceMatch,
    val message: String,
    val recognized: String,
)

data class ConversationUiState(
    val loading: Boolean = true,
    val conversation: Conversation? = null,
    val lines: List<ConversationLine> = emptyList(),
    val currentIndex: Int = 0,
    val phase: ConversationPhase = ConversationPhase.ANSWERING,
    val listening: Boolean = false,
    val feedback: SpeechFeedback? = null,
    val xpGained: Int = 0,
    val finished: Boolean = false,
    val dictionary: Set<String> = emptySet(),
    val lookup: Map<String, HanziInfo> = emptyMap(),
) {
    val currentLine: ConversationLine? get() = lines.getOrNull(currentIndex)
}

@HiltViewModel
class ConversationPracticeViewModel @Inject constructor(
    private val getConversation: GetConversationUseCase,
    private val getAllWords: GetAllWordsUseCase,
    private val getPinyinTable: GetPinyinTableUseCase,
    private val observeSettings: ObserveSettingsUseCase,
    private val speechValidator: SpeechValidator,
    private val ttsEngine: TtsEngine,
    private val awardXp: AwardXpUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ConversationUiState())
    val state = _state.asStateFlow()

    private var pinyinTable: HanziPinyinTable? = null
    private val startTime = System.currentTimeMillis()

    fun load(conversationId: String) {
        viewModelScope.launch {
            val settings = observeSettings().first()
            val table = getPinyinTable()
            pinyinTable = table
            val content = getConversation(conversationId)
            val words = getAllWords()
            val lookup = buildHanziLookup(words, table)
            _state.value = ConversationUiState(
                loading = false,
                conversation = content?.conversation,
                lines = content?.lines ?: emptyList(),
                dictionary = words.map { it.hanzi }.toSet(),
                lookup = lookup,
            )
        }
    }

    fun segmentsFor(text: String): List<HanziSegment> = HanziSegmenter.segment(text, _state.value.dictionary)

    fun explain(text: String): HanziInfo? = _state.value.lookup[text]

    fun speakText(text: String) = ttsEngine.speak(text)

    fun playCurrentLine() {
        _state.value.currentLine?.let { ttsEngine.speak(it.hanzi) }
    }

    fun playPreviousLine() {
        val s = _state.value
        if (s.currentIndex > 0) ttsEngine.speak(s.lines[s.currentIndex - 1].hanzi)
    }

    fun startListening() {
        val s = _state.value
        if (s.phase != ConversationPhase.ANSWERING) return
        _state.update { it.copy(listening = true, feedback = null) }
        viewModelScope.launch {
            val result = speechValidator.startListening { l ->
                _state.update { it.copy(listening = l != ListeningState.IDLE) }
            }.await()
            val line = s.currentLine ?: return@launch
            when (result) {
                is VoiceResult.Success -> {
                    if (result.text.isBlank()) {
                        _state.update {
                            it.copy(listening = false, feedback = SpeechFeedback(VoiceMatch.ERROR, "I couldn't hear anything — try again", ""))
                        }
                        return@launch
                    }
                    val table = pinyinTable ?: run {
                        _state.update { it.copy(listening = false) }
                        return@launch
                    }
                    val v = SpeechGrader.validate(result.text, line.hanzi, line.pinyin, table)
                    _state.update { it.copy(listening = false) }
                    when (v.match) {
                        VoiceMatch.PERFECT, VoiceMatch.CORRECT -> {
                            _state.update {
                                it.copy(
                                    feedback = SpeechFeedback(v.match, if (v.match == VoiceMatch.PERFECT) "Perfect! 🎉" else "Great! ✅", v.recognized),
                                    phase = ConversationPhase.CORRECT,
                                    xpGained = it.xpGained + 10,
                                )
                            }
                        }
                        VoiceMatch.ALMOST -> _state.update { it.copy(feedback = SpeechFeedback(v.match, "Almost — try once more", v.recognized)) }
                        else -> _state.update { it.copy(feedback = SpeechFeedback(v.match, "Not quite — tap the speaker to listen, then try again", v.recognized)) }
                    }
                }
                is VoiceResult.Failure -> _state.update { it.copy(listening = false, feedback = SpeechFeedback(VoiceMatch.ERROR, result.message, "")) }
            }
        }
    }

    fun validateTypedAnswer(text: String) {
        val s = _state.value
        val line = s.currentLine ?: return
        if (s.phase != ConversationPhase.ANSWERING) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val hanziMatch = PinyinUtils.normalizeHanzi(clean) == PinyinUtils.normalizeHanzi(line.hanzi)
        val typedNoTones = PinyinUtils.stripTones(clean).replace(" ", "")
        val targetNoTones = PinyinUtils.stripTones(line.pinyin).replace(" ", "")
        if (hanziMatch || typedNoTones == targetNoTones) {
            _state.update {
                it.copy(feedback = SpeechFeedback(VoiceMatch.PERFECT, "Correct! ✅", clean), phase = ConversationPhase.CORRECT, xpGained = it.xpGained + 10)
            }
        } else {
            _state.update { it.copy(feedback = SpeechFeedback(VoiceMatch.WRONG, "The line is ${line.hanzi} (${line.pinyin})", clean)) }
        }
    }

    fun nextLine() {
        val s = _state.value
        if (s.phase != ConversationPhase.CORRECT) return
        val next = s.currentIndex + 1
        if (next >= s.lines.size) {
            finish()
        } else {
            _state.update { it.copy(currentIndex = next, phase = ConversationPhase.ANSWERING, feedback = null) }
        }
    }

    fun finish() {
        val s = _state.value
        if (s.finished) return
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        viewModelScope.launch { awardXp(s.xpGained, minutes) }
        _state.update { it.copy(finished = true) }
    }

    override fun onCleared() {
        speechValidator.shutdown()
        ttsEngine.stop()
    }
}
