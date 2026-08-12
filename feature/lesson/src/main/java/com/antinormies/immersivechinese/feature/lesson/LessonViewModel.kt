package com.antinormies.immersivechinese.feature.lesson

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
import com.antinormies.immersivechinese.core.domain.usecase.CompleteLessonUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetAllWordsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetLessonUseCase
import com.antinormies.immersivechinese.core.domain.usecase.GetPinyinTableUseCase
import com.antinormies.immersivechinese.core.domain.usecase.LoseHeartUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveSettingsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.ObserveStatsUseCase
import com.antinormies.immersivechinese.core.domain.usecase.RecordWordResultUseCase
import com.antinormies.immersivechinese.core.model.DEFAULT_HEARTS
import com.antinormies.immersivechinese.core.model.Exercise
import com.antinormies.immersivechinese.core.model.Lesson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LessonPhase { ANSWERING, CORRECT, WRONG, COMPLETED, OUT_OF_HEARTS }

data class SpeechFeedback(
    val match: VoiceMatch,
    val message: String,
    val recognized: String,
)

data class LessonUiState(
    val loading: Boolean = true,
    val lesson: Lesson? = null,
    val currentIndex: Int = 0,
    val selectedIndex: Int? = null,
    val firstTap: Int? = null,
    val matchedPairs: Set<Int> = emptySet(),
    val phase: LessonPhase = LessonPhase.ANSWERING,
    val showAnswer: Boolean = false,
    val shakeTick: Int = 0,
    val built: List<String> = emptyList(),
    val remainingChips: List<String> = emptyList(),
    val speechFeedback: SpeechFeedback? = null,
    val listening: Boolean = false,
    val writeTyped: String = "",
    val hearts: Int = DEFAULT_HEARTS,
    val unlimitedHearts: Boolean = false,
    val showPinyin: Boolean = true,
    val showTranslation: Boolean = false,
    val xpGained: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val finished: Boolean = false,
    val dictionary: Set<String> = emptySet(),
    val lookup: Map<String, HanziInfo> = emptyMap(),
) {
    val progressFraction: Float
        get() = (lesson?.exercises?.size ?: 0).let { if (it == 0) 0f else currentIndex.toFloat() / it }
}

@HiltViewModel
class LessonViewModel @Inject constructor(
    private val getLesson: GetLessonUseCase,
    private val getAllWords: GetAllWordsUseCase,
    private val getPinyinTable: GetPinyinTableUseCase,
    private val recordWordResult: RecordWordResultUseCase,
    private val completeLesson: CompleteLessonUseCase,
    private val awardXp: AwardXpUseCase,
    private val loseHeart: LoseHeartUseCase,
    private val observeSettings: ObserveSettingsUseCase,
    private val observeStats: ObserveStatsUseCase,
    private val ttsEngine: TtsEngine,
    private val speechValidator: SpeechValidator,
) : ViewModel() {

    private val _state = MutableStateFlow(LessonUiState())
    val state = _state.asStateFlow()

    private var lessonLevel = 1
    private var lessonIndex = 0
    private var pinyinTable: HanziPinyinTable? = null
    private val startTime = System.currentTimeMillis()

    fun load(level: Int, index: Int) {
        lessonLevel = level
        lessonIndex = index
        viewModelScope.launch {
            val settings = observeSettings().first()
            val stats = observeStats().first()
            _state.update {
                it.copy(
                    showPinyin = settings.showPinyin,
                    showTranslation = settings.showTranslation,
                    unlimitedHearts = settings.unlimitedHearts,
                )
            }
            val lesson = getLesson(level, index)
            if (lesson == null) {
                _state.update { it.copy(loading = false, finished = true) }
                return@launch
            }
            val table = getPinyinTable()
            pinyinTable = table
            val words = getAllWords()
            val lookup = buildHanziLookup(words, table)
            _state.update {
                it.copy(
                    loading = false,
                    lesson = lesson,
                    dictionary = words.map { it.hanzi }.toSet(),
                    lookup = lookup,
                    currentIndex = 0,
                    selectedIndex = null,
                    phase = if (!settings.unlimitedHearts && (stats?.hearts ?: DEFAULT_HEARTS) <= 0) {
                        LessonPhase.OUT_OF_HEARTS
                    } else {
                        LessonPhase.ANSWERING
                    },
                    hearts = if (settings.unlimitedHearts) DEFAULT_HEARTS else (stats?.hearts ?: DEFAULT_HEARTS),
                    xpGained = 0,
                    correctCount = 0,
                    wrongCount = 0,
                    showAnswer = false,
                    shakeTick = 0,
                    built = emptyList(),
                    remainingChips = emptyList(),
                    speechFeedback = null,
                    listening = false,
                    writeTyped = "",
                    finished = false,
                )
            }
        }
    }

    val currentExercise: Exercise? get() = state.value.lesson?.exercises?.getOrNull(state.value.currentIndex)

    fun playAudio(text: String) = ttsEngine.speak(text)

    fun segmentsFor(text: String): List<HanziSegment> = HanziSegmenter.segment(text, _state.value.dictionary)

    fun explain(text: String): HanziInfo? = _state.value.lookup[text]

    fun onWriteTypedChange(text: String) {
        _state.update { it.copy(writeTyped = text) }
    }

    fun selectOption(index: Int) {
        val s = _state.value
        if (s.phase != LessonPhase.ANSWERING) return
        _state.update { it.copy(selectedIndex = index) }
    }

    fun checkAnswer() {
        val s = _state.value
        val ex = currentExercise ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        val correct = when (ex) {
            is Exercise.Choice -> s.selectedIndex != null && ex.correctIndex == s.selectedIndex
            is Exercise.ListenChoose -> s.selectedIndex != null && ex.correctIndex == s.selectedIndex
            is Exercise.StoryCheckpoint -> s.selectedIndex != null && ex.question.answerIndex == s.selectedIndex
            is Exercise.BuildSentence -> s.built.joinToString("") == ex.target
            else -> false
        }
        val isIntro = ex is Exercise.IntroWord
        if (correct) {
            val id = wordIdOf(ex)
            if (id != null) viewModelScope.launch { recordWordResult(id, true, isIntro) }
        }
        _state.update {
            it.copy(
                phase = if (correct) LessonPhase.CORRECT else LessonPhase.WRONG,
                showAnswer = !correct,
                correctCount = it.correctCount + if (correct) 1 else 0,
                wrongCount = it.wrongCount + if (correct) 0 else 1,
            )
        }
        if (!correct) applyHeartLoss()
    }

    fun onIntroGotIt() {
        val s = _state.value
        val ex = currentExercise ?: return
        val id = wordIdOf(ex)
        if (id != null) viewModelScope.launch { recordWordResult(id, true, true) }
        _state.update { it.copy(phase = LessonPhase.CORRECT, correctCount = it.correctCount + 1) }
    }

    private fun applyHeartLoss() {
        val s = _state.value
        if (s.unlimitedHearts) return
        viewModelScope.launch { loseHeart() }
        if (s.hearts - 1 <= 0) {
            val earned = s.correctCount * 5
            if (earned > 0) {
                val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
                viewModelScope.launch { awardXp(earned, minutes) }
            }
            _state.update { it.copy(hearts = 0, phase = LessonPhase.OUT_OF_HEARTS) }
        } else {
            _state.update { it.copy(hearts = it.hearts - 1) }
        }
    }

    fun advance() {
        val s = _state.value
        if (s.phase != LessonPhase.CORRECT && s.phase != LessonPhase.WRONG) return
        val ex = currentExercise ?: return
        val idx = s.currentIndex + 1
        if (idx >= (s.lesson?.exercises?.size ?: 0)) {
            finish()
        } else {
            _state.update {
                it.copy(
                    currentIndex = idx,
                    selectedIndex = null,
                    firstTap = null,
                    matchedPairs = emptySet(),
                    phase = LessonPhase.ANSWERING,
                    showAnswer = false,
                    built = emptyList(),
                    remainingChips = emptyList(),
                    speechFeedback = null,
                    listening = false,
                    writeTyped = "",
                    shakeTick = it.shakeTick + 1,
                )
            }
        }
    }

    fun tapTile(tileIndex: Int) {
        val s = _state.value
        val ex = currentExercise as? Exercise.TapPairs ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        val n = ex.words.size
        val firstTap = s.firstTap
        if (firstTap == null) {
            _state.update { it.copy(firstTap = tileIndex) }
            return
        }
        if (firstTap == tileIndex) {
            _state.update { it.copy(firstTap = null) }
            return
        }
        val matched = if (tileIndex < n) {
            firstTap >= n && ex.words[tileIndex].meaning == ex.words[firstTap - n].meaning
        } else {
            firstTap < n && ex.words[firstTap].meaning == ex.words[tileIndex - n].meaning
        }
        if (matched) {
            _state.update {
                it.copy(
                    matchedPairs = it.matchedPairs + tileIndex + firstTap,
                    firstTap = null,
                )
            }
            val total = (0 until n).flatMap { listOf(it, it + n) }.toSet()
            if (s.matchedPairs.containsAll(total)) {
                viewModelScope.launch { recordWordResult(ex.words.first().id, true) }
                _state.update { it.copy(phase = LessonPhase.CORRECT, correctCount = it.correctCount + 1) }
            }
        } else {
            _state.update { it.copy(firstTap = null, shakeTick = it.shakeTick + 1) }
        }
    }

    fun removeBuilt(index: Int) {
        val s = _state.value
        val ex = currentExercise as? Exercise.BuildSentence ?: return
        val word = s.built[index]
        _state.update {
            it.copy(
                built = it.built.toMutableList().also { b -> b.removeAt(index) },
                remainingChips = (it.remainingChips + word).shuffled(),
            )
        }
    }

    fun tapChip(chip: String) {
        val s = _state.value
        val ex = currentExercise as? Exercise.BuildSentence ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        val built = s.built.toMutableList().also { it.add(chip) }
        val remaining = s.remainingChips.toMutableList().also { it.remove(chip) }
        val done = built.joinToString("") == ex.target
        _state.update {
            it.copy(
                built = built,
                remainingChips = remaining,
                phase = if (done) LessonPhase.CORRECT else it.phase,
                correctCount = if (done) it.correctCount + 1 else it.correctCount,
            )
        }
        if (done) viewModelScope.launch { recordWordResult(ex.wordId, true) }
    }

    fun startListening() {
        val s = _state.value
        val ex = currentExercise ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        if (ex !is Exercise.Speak) return
        _state.update { it.copy(listening = true, speechFeedback = null) }
        viewModelScope.launch {
            val result = speechValidator.startListening { l ->
                _state.update { it.copy(listening = l != ListeningState.IDLE) }
            }.await()
            when (result) {
                is VoiceResult.Success -> {
                    if (result.text.isBlank()) {
                        _state.update {
                            it.copy(listening = false, speechFeedback = SpeechFeedback(VoiceMatch.ERROR, "I couldn't hear anything — try again", ""))
                        }
                        return@launch
                    }
                    val table = pinyinTable ?: run {
                        _state.update { it.copy(listening = false) }
                        return@launch
                    }
                    val v = SpeechGrader.validate(result.text, ex.hanzi, ex.pinyin, table)
                    _state.update { it.copy(listening = false) }
                    when (v.match) {
                        VoiceMatch.PERFECT, VoiceMatch.CORRECT -> {
                            val id = ex.wordId
                            if (id != null) viewModelScope.launch { recordWordResult(id, true) }
                            _state.update {
                                it.copy(
                                    speechFeedback = SpeechFeedback(v.match, if (v.match == VoiceMatch.PERFECT) "Perfect! 🎉" else "Great! ✅", v.recognized),
                                    phase = LessonPhase.CORRECT,
                                    correctCount = it.correctCount + 1,
                                )
                            }
                        }
                        VoiceMatch.ALMOST -> _state.update { it.copy(speechFeedback = SpeechFeedback(v.match, "Almost — try once more", v.recognized)) }
                        else -> _state.update { it.copy(speechFeedback = SpeechFeedback(v.match, "Not quite — tap the speaker to listen, then try again", v.recognized)) }
                    }
                }
                is VoiceResult.Failure -> _state.update { it.copy(listening = false, speechFeedback = SpeechFeedback(VoiceMatch.ERROR, result.message, "")) }
            }
        }
    }

    fun validateTypedAnswer(text: String) {
        val s = _state.value
        val ex = currentExercise as? Exercise.Speak ?: return
        if (s.phase != LessonPhase.ANSWERING) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val hanziMatch = PinyinUtils.normalizeHanzi(clean) == PinyinUtils.normalizeHanzi(ex.hanzi)
        val typedNoTones = PinyinUtils.stripTones(clean).replace(" ", "")
        val targetNoTones = PinyinUtils.stripTones(ex.pinyin).replace(" ", "")
        if (hanziMatch || typedNoTones == targetNoTones) {
            val id = ex.wordId
            if (id != null) viewModelScope.launch { recordWordResult(id, true) }
            _state.update {
                it.copy(speechFeedback = SpeechFeedback(VoiceMatch.PERFECT, "Correct! ✅", clean), phase = LessonPhase.CORRECT, correctCount = it.correctCount + 1)
            }
        } else {
            _state.update { it.copy(speechFeedback = SpeechFeedback(VoiceMatch.WRONG, "The line is ${ex.hanzi} (${ex.pinyin})", clean)) }
        }
    }

    fun checkWriteAnswer(exercise: Exercise.WriteCharacter, text: String) {
        val s = _state.value
        if (s.phase != LessonPhase.ANSWERING) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val hanziMatch = PinyinUtils.normalizeHanzi(clean) == PinyinUtils.normalizeHanzi(exercise.hanzi)
        val typedNoTones = PinyinUtils.stripTones(clean).replace(" ", "")
        val targetNoTones = PinyinUtils.stripTones(exercise.pinyin).replace(" ", "")
        if (hanziMatch || typedNoTones == targetNoTones) {
            viewModelScope.launch { recordWordResult(exercise.wordId, true) }
            _state.update {
                it.copy(
                    phase = LessonPhase.CORRECT,
                    correctCount = it.correctCount + 1,
                    showAnswer = false,
                )
            }
        } else {
            _state.update {
                it.copy(
                    phase = LessonPhase.WRONG,
                    showAnswer = true,
                    wrongCount = it.wrongCount + 1,
                )
            }
            applyHeartLoss()
        }
    }

    fun finish() {
        val s = _state.value
        if (s.finished) return
        val total = (s.lesson?.exercises?.size ?: 1).coerceAtLeast(1)
        val score = ((s.correctCount.toFloat() / total) * 100).toInt()
        val xp = 10 + s.xpGained + s.correctCount * 5
        val minutes = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        viewModelScope.launch {
            if (s.lesson != null) completeLesson(s.lesson.id, xp, score, minutes)
        }
        _state.update { it.copy(finished = true, xpGained = xp, phase = LessonPhase.COMPLETED) }
    }

    private fun wordIdOf(ex: Exercise): String? = when (ex) {
        is Exercise.IntroWord -> ex.wordId
        is Exercise.Choice -> ex.wordId
        is Exercise.ListenChoose -> ex.wordId
        is Exercise.TapPairs -> ex.words.firstOrNull()?.id
        is Exercise.Speak -> ex.wordId
        is Exercise.BuildSentence -> ex.wordId
        is Exercise.WriteCharacter -> ex.wordId
        is Exercise.StoryCheckpoint -> null
    }

    override fun onCleared() {
        speechValidator.shutdown()
        ttsEngine.stop()
    }
}
