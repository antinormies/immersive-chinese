package com.antinormies.immersivechinese.presenter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antinormies.immersivechinese.data.prefs.SettingsRepository
import com.antinormies.immersivechinese.data.repository.ContentRepository
import com.antinormies.immersivechinese.data.repository.ProgressRepository
import com.antinormies.immersivechinese.domain.Exercise
import com.antinormies.immersivechinese.domain.Lesson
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class LessonPhase { ANSWERING, CORRECT, WRONG, OUT_OF_HEARTS, COMPLETED }

data class SpeechFeedback(
    val match: VoiceMatch,
    val message: String,
    val recognized: String,
)

data class LessonUiState(
    val loading: Boolean = true,
    val lesson: Lesson? = null,
    val currentIndex: Int = 0,
    val phase: LessonPhase = LessonPhase.ANSWERING,
    val selectedIndex: Int? = null,
    val matchedPairs: Set<Int> = emptySet(),
    val firstTap: Int? = null,
    val built: List<String> = emptyList(),
    val remainingChips: List<String> = emptyList(),
    val xpGained: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val hearts: Int = 5,
    val unlimitedHearts: Boolean = false,
    val speechFeedback: SpeechFeedback? = null,
    val showAnswer: Boolean = false,
    val listening: Boolean = false,
    val shakeTick: Int = 0,
) {
    val currentExercise: Exercise? get() = lesson?.exercises?.getOrNull(currentIndex)
    val progressFraction: Float
        get() = if (lesson == null) 0f
        else (currentIndex.toFloat() / lesson.exercises.size).coerceIn(0f, 1f)
    val finished: Boolean get() = phase == LessonPhase.COMPLETED || phase == LessonPhase.OUT_OF_HEARTS
}

@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val contentRepository: ContentRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val speechValidator: SpeechValidator,
    private val ttsEngine: TtsEngine,
) : ViewModel() {

    private val level: Int = savedStateHandle["level"] ?: 1
    private val lessonIndex: Int = savedStateHandle["lessonIndex"] ?: 0

    private val _state = MutableStateFlow(LessonUiState())
    val state = _state.asStateFlow()

    private var pinyinTable: HanziPinyinTable? = null
    private val heartsLost = mutableSetOf<String>()
    private val startTime = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            val stats = progressRepository.statsNow()
            val lesson = contentRepository.lessonFor(level, lessonIndex)
            pinyinTable = contentRepository.pinyinTable()
            val hearts = if (settings.unlimitedHearts) 5 else (stats?.hearts ?: 5)
            val ex = lesson?.exercises?.firstOrNull()
            _state.value = LessonUiState(
                loading = false,
                lesson = lesson,
                hearts = hearts,
                unlimitedHearts = settings.unlimitedHearts,
                remainingChips = (ex as? Exercise.BuildSentence)?.chips.orEmpty(),
            )
        }
    }

    // ---------- generic flow ----------

    fun onIntroGotIt() {
        val s = _state.value
        val ex = s.currentExercise as? Exercise.IntroWord ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        viewModelScope.launch { progressRepository.recordWordResult(ex.wordId, correct = true, isIntro = true) }
        correct(ex, listOf(ex.wordId), ex.xp)
    }

    fun selectOption(index: Int) {
        val s = _state.value
        val ex = s.currentExercise
        if (s.phase != LessonPhase.ANSWERING) return
        if (ex is Exercise.Choice || ex is Exercise.ListenChoose) {
            _state.updateState { it.copy(selectedIndex = index) }
        }
    }

    fun checkAnswer() {
        val s = _state.value
        if (s.phase != LessonPhase.ANSWERING) return
        val ex = s.currentExercise ?: return
        when (ex) {
            is Exercise.Choice -> {
                val sel = s.selectedIndex ?: return
                if (sel == ex.correctIndex) correct(ex, listOf(ex.wordId), ex.xp)
                else wrong(ex, listOf(ex.wordId))
            }
            is Exercise.ListenChoose -> {
                val sel = s.selectedIndex ?: return
                if (sel == ex.correctIndex) correct(ex, listOf(ex.wordId), ex.xp)
                else wrong(ex, listOf(ex.wordId))
            }
            is Exercise.BuildSentence -> {
                if (s.built.isEmpty()) return
                val answer = PinyinUtils.normalizeHanzi(s.built.joinToString(""))
                val target = PinyinUtils.normalizeHanzi(ex.target)
                if (answer == target) correct(ex, listOf(ex.wordId), ex.xp)
                else wrong(ex, listOf(ex.wordId))
            }
            else -> Unit
        }
    }

    // ---------- tap pairs ----------

    fun tapTile(index: Int) {
        val s = _state.value
        val ex = s.currentExercise as? Exercise.TapPairs ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        val n = ex.words.size
        val first = s.firstTap
        when {
            first == null -> _state.updateState { it.copy(firstTap = index) }
            first == index -> _state.updateState { it.copy(firstTap = null) }
            (first < n) == (index < n) -> _state.updateState { it.copy(firstTap = index) }
            else -> {
                val hanziIdx = if (first < n) first else index
                val meaningIdx = (if (first < n) index else first) - n
                if (ex.words[hanziIdx].meaning == ex.words[meaningIdx].meaning) {
                    val matched = s.matchedPairs + hanziIdx
                    _state.updateState { it.copy(firstTap = null, matchedPairs = matched) }
                    if (matched.size == n) {
                        correct(ex, ex.words.map { it.id }, ex.xp)
                    }
                } else {
                    _state.updateState { it.copy(firstTap = null) }
                    wrong(ex, listOf(ex.words[hanziIdx].id), blockPhase = false)
                }
            }
        }
    }

    // ---------- build sentence ----------

    fun tapChip(chip: String) {
        val s = _state.value
        if (s.phase != LessonPhase.ANSWERING || s.currentExercise !is Exercise.BuildSentence) return
        if (chip !in s.remainingChips) return
        _state.updateState {
            it.copy(built = it.built + chip, remainingChips = it.remainingChips - chip)
        }
    }

    fun removeBuilt(index: Int) {
        val s = _state.value
        if (s.phase != LessonPhase.ANSWERING || s.currentExercise !is Exercise.BuildSentence) return
        if (index !in s.built.indices) return
        val chip = s.built[index]
        _state.updateState {
            it.copy(built = it.built.toMutableList().also { l -> l.removeAt(index) }, remainingChips = it.remainingChips + chip)
        }
    }

    // ---------- speaking ----------

    fun playAudio(text: String) = ttsEngine.speak(text)

    fun startListening() {
        val s = _state.value
        if (s.phase != LessonPhase.ANSWERING) return
        if (s.currentExercise !is Exercise.Speak) return
        _state.updateState { it.copy(listening = true, speechFeedback = null) }
        viewModelScope.launch {
            val result = speechValidator.startListening { l ->
                _state.updateState { it.copy(listening = l != ListeningState.IDLE) }
            }.await()
            val ex = s.currentExercise as? Exercise.Speak ?: return@launch
            when (result) {
                is VoiceResult.Success -> {
                    if (result.text.isBlank()) {
                        _state.updateState {
                            it.copy(listening = false, speechFeedback = SpeechFeedback(VoiceMatch.ERROR, "I couldn't hear anything — try again", ""))
                        }
                        return@launch
                    }
                    val table = pinyinTable ?: return@launch
                    val v = SpeechGrader.validate(result.text, ex.hanzi, ex.pinyin, table)
                    _state.updateState { it.copy(listening = false) }
                    when (v.match) {
                        VoiceMatch.PERFECT, VoiceMatch.CORRECT -> {
                            _state.updateState {
                                it.copy(speechFeedback = SpeechFeedback(v.match, if (v.match == VoiceMatch.PERFECT) "Perfect! 🎉" else "Great pronunciation! ✅", v.recognized))
                            }
                            correct(ex, listOfNotNull(ex.wordId), ex.xp)
                        }
                        VoiceMatch.ALMOST -> {
                            _state.updateState {
                                it.copy(speechFeedback = SpeechFeedback(v.match, "Almost! Listen again and try once more", v.recognized))
                            }
                            wrong(ex, listOfNotNull(ex.wordId), blockPhase = false)
                        }
                        else -> {
                            _state.updateState {
                                it.copy(speechFeedback = SpeechFeedback(v.match, "Not quite — listen to the audio and try again", v.recognized))
                            }
                            wrong(ex, listOfNotNull(ex.wordId), blockPhase = false)
                        }
                    }
                }
                is VoiceResult.Failure -> {
                    _state.updateState {
                        it.copy(listening = false, speechFeedback = SpeechFeedback(VoiceMatch.ERROR, result.message, ""))
                    }
                }
            }
        }
    }

    /** Fallback when speech recognition is unavailable: type the pinyin or Hanzi. */
    fun validateTypedAnswer(text: String) {
        val s = _state.value
        val ex = s.currentExercise as? Exercise.Speak ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val hanziMatch = PinyinUtils.normalizeHanzi(clean) == PinyinUtils.normalizeHanzi(ex.hanzi)
        val typedNoTones = PinyinUtils.stripTones(clean).replace(" ", "")
        val targetNoTones = PinyinUtils.stripTones(ex.pinyin).replace(" ", "")
        val pinyinMatch = typedNoTones == targetNoTones ||
            PinyinUtils.similarity(typedNoTones, targetNoTones) >= 0.9f
        if (hanziMatch || pinyinMatch) {
            _state.updateState { it.copy(speechFeedback = SpeechFeedback(VoiceMatch.PERFECT, "Correct! ✅", clean)) }
            correct(ex, listOfNotNull(ex.wordId), ex.xp)
        } else {
            _state.updateState { it.copy(speechFeedback = SpeechFeedback(VoiceMatch.WRONG, "Not quite — the answer is ${ex.hanzi} (${ex.pinyin})", clean)) }
            wrong(ex, listOfNotNull(ex.wordId), blockPhase = false)
        }
    }

    // ---------- transitions ----------

    fun advance() {
        val s = _state.value
        if (s.phase != LessonPhase.CORRECT && s.phase != LessonPhase.WRONG) return
        val total = s.lesson?.exercises?.size ?: 0
        val next = s.currentIndex + 1
        if (next >= total) {
            finishLesson()
        } else {
            val nextEx = s.lesson?.exercises?.getOrNull(next)
            _state.updateState {
                it.copy(
                    currentIndex = next,
                    phase = LessonPhase.ANSWERING,
                    selectedIndex = null,
                    firstTap = null,
                    matchedPairs = emptySet(),
                    built = emptyList(),
                    remainingChips = (nextEx as? Exercise.BuildSentence)?.chips.orEmpty(),
                    showAnswer = false,
                    speechFeedback = null,
                    listening = false,
                )
            }
        }
    }

    fun exitLesson() {
        val s = _state.value
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        val total = s.lesson?.exercises?.size ?: 1
        val score = ((s.correctCount.toFloat() / total) * 100).toInt()
        viewModelScope.launch {
            if (s.xpGained > 0) progressRepository.awardXp(s.xpGained, minutes)
            if (score >= 50 && s.lesson != null) {
                progressRepository.completeLesson(s.lesson.id, 0, score, 0)
            }
        }
        _state.updateState { it.copy(phase = LessonPhase.OUT_OF_HEARTS) }
    }

    private fun finishLesson() {
        val s = _state.value
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        val total = s.lesson?.exercises?.size ?: 1
        val score = ((s.correctCount.toFloat() / total) * 100).toInt()
        viewModelScope.launch {
            progressRepository.completeLesson(s.lesson?.id ?: return@launch, s.xpGained, score, minutes)
        }
        _state.updateState { it.copy(phase = LessonPhase.COMPLETED) }
    }

    private fun correct(ex: Exercise, wordIds: List<String>, xp: Int) {
        val s = _state.value
        if (s.phase == LessonPhase.WRONG || s.phase == LessonPhase.CORRECT) return
        viewModelScope.launch { wordIds.forEach { progressRepository.recordWordResult(it, correct = true) } }
        _state.updateState {
            it.copy(
                phase = LessonPhase.CORRECT,
                xpGained = it.xpGained + xp,
                correctCount = it.correctCount + 1,
            )
        }
    }

    private fun wrong(ex: Exercise, wordIds: List<String>, blockPhase: Boolean = true) {
        val s = _state.value
        if (s.phase == LessonPhase.WRONG || s.phase == LessonPhase.CORRECT) return
        viewModelScope.launch { wordIds.forEach { progressRepository.recordWordResult(it, correct = false) } }
        val costHeart = !s.unlimitedHearts && heartsLost.add(ex.id)
        val hearts = if (costHeart) (s.hearts - 1).coerceAtLeast(0) else s.hearts
        if (costHeart) viewModelScope.launch { progressRepository.loseHeart() }
        _state.updateState {
            it.copy(
                phase = if (blockPhase) LessonPhase.WRONG else it.phase,
                hearts = hearts,
                wrongCount = it.wrongCount + 1,
                showAnswer = blockPhase,
                shakeTick = it.shakeTick + 1,
            )
        }
        if (!blockPhase && hearts <= 0) {
            _state.updateState { it.copy(phase = LessonPhase.OUT_OF_HEARTS) }
        }
    }

    override fun onCleared() {
        speechValidator.shutdown()
        ttsEngine.stop()
        super.onCleared()
    }
}

private fun MutableStateFlow<LessonUiState>.updateState(transform: (LessonUiState) -> LessonUiState) {
    value = transform(value)
}
