package com.antinormies.immersivechinese.feature.lesson

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.core.common.VoiceMatch
import com.antinormies.immersivechinese.core.designsystem.Amber
import com.antinormies.immersivechinese.core.designsystem.Blue
import com.antinormies.immersivechinese.core.designsystem.BlueBorder
import com.antinormies.immersivechinese.core.designsystem.ConfettiOverlay
import com.antinormies.immersivechinese.core.designsystem.DisabledGray
import com.antinormies.immersivechinese.core.designsystem.DisabledGrayText
import com.antinormies.immersivechinese.core.designsystem.DuoButton
import com.antinormies.immersivechinese.core.designsystem.FeedbackBanner
import com.antinormies.immersivechinese.core.designsystem.Green
import com.antinormies.immersivechinese.core.designsystem.GreenBorder
import com.antinormies.immersivechinese.core.designsystem.GreenDark
import com.antinormies.immersivechinese.core.designsystem.HeartsRow
import com.antinormies.immersivechinese.core.designsystem.HanziDisplay
import com.antinormies.immersivechinese.core.designsystem.Ink
import com.antinormies.immersivechinese.core.designsystem.InkSoft
import com.antinormies.immersivechinese.core.designsystem.LessonProgressBar
import com.antinormies.immersivechinese.core.designsystem.MicButton
import com.antinormies.immersivechinese.core.designsystem.OptionChip
import com.antinormies.immersivechinese.core.designsystem.OptionState
import com.antinormies.immersivechinese.core.designsystem.PairTile
import com.antinormies.immersivechinese.core.designsystem.Red
import com.antinormies.immersivechinese.core.designsystem.SentenceChip
import com.antinormies.immersivechinese.core.designsystem.SpeakerButton
import com.antinormies.immersivechinese.core.designsystem.TapToLearnText
import com.antinormies.immersivechinese.core.designsystem.WritePad
import com.antinormies.immersivechinese.core.model.Exercise
import kotlinx.coroutines.delay

@Composable
fun LessonScreen(level: Int, index: Int, onExit: () -> Unit) {
    val viewModel: LessonViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showConfetti by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.load(level, index)
    }
    LaunchedEffect(state.phase) {
        if (state.phase == LessonPhase.CORRECT || state.phase == LessonPhase.COMPLETED) {
            showConfetti = true
            delay(1300)
            showConfetti = false
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            LessonTopBar(state, onExit)
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Green)
                }
                state.lesson?.exercises.isNullOrEmpty() -> EmptyLessonView(onExit)
                state.phase == LessonPhase.COMPLETED -> LessonResultView(state, onExit)
                state.phase == LessonPhase.OUT_OF_HEARTS -> OutOfHeartsView(onExit)
                else -> {
                    ExerciseContent(state, viewModel, Modifier.weight(1f))
                    Footer(state, viewModel)
                }
            }
        }
        ConfettiOverlay(showConfetti)
    }
}

@Composable
private fun LessonTopBar(state: LessonUiState, onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!state.finished) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.Close, contentDescription = "Exit lesson", tint = InkSoft)
            }
        } else {
            Spacer(Modifier.width(48.dp))
        }
        Box(Modifier.weight(1f)) {
            if (!state.finished) {
                LessonProgressBar(state.progressFraction)
            }
        }
        Row(Modifier.padding(end = 8.dp)) {
            HeartsRow(state.hearts, state.unlimitedHearts)
        }
    }
}

@Composable
private fun ExerciseContent(state: LessonUiState, viewModel: LessonViewModel, modifier: Modifier = Modifier) {
    val exercise = viewModel.currentExercise ?: return
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (exercise) {
            is Exercise.IntroWord -> IntroView(exercise, state, viewModel)
            is Exercise.Choice -> ChoiceView(
                prompt = exercise.prompt,
                options = exercise.options,
                correctIndex = exercise.correctIndex,
                selected = state.selectedIndex,
                phase = state.phase,
                showAnswer = state.showAnswer,
                shakeTick = state.shakeTick,
                onSelect = viewModel::selectOption,
            )
            is Exercise.ListenChoose -> ListenView(exercise, state, viewModel)
            is Exercise.TapPairs -> PairsView(exercise, state, viewModel)
            is Exercise.Speak -> SpeakView(exercise, state, viewModel)
            is Exercise.BuildSentence -> BuildView(exercise, state, viewModel)
            is Exercise.StoryCheckpoint -> CheckpointView(exercise, state, viewModel)
            is Exercise.WriteCharacter -> WriteView(exercise, state, viewModel)
        }
    }
}

@Composable
private fun IntroView(exercise: Exercise.IntroWord, state: LessonUiState, viewModel: LessonViewModel) {
    var revealed by rememberSaveable(exercise.id) { mutableStateOf(false) }
    val word = exercise.word
    Spacer(Modifier.height(12.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(enabled = state.phase == LessonPhase.ANSWERING) { revealed = true }
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("New word", style = MaterialTheme.typography.labelSmall, color = InkSoft)
        Spacer(Modifier.height(8.dp))
        val introSegments = remember(word.hanzi, state.dictionary) { viewModel.segmentsFor(word.hanzi) }
        HanziDisplay(
            hanzi = word.hanzi,
            pinyin = word.pinyin,
            meaning = word.meaning,
            meaningVisible = revealed,
            onSpeak = { viewModel.playAudio(word.hanzi) },
            tappableSegments = introSegments.takeIf { revealed },
            onSegmentSpeak = viewModel::playAudio,
            onExplain = viewModel::explain,
        )
        Spacer(Modifier.height(8.dp))
        if (revealed) {
            word.pos?.let {
                Text(it, style = MaterialTheme.typography.labelMedium, color = Blue)
            }
        } else {
            Text("Tap to reveal", style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
    }
    val example = word.example
    if (revealed && example != null) {
        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Green.copy(alpha = 0.08f))
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Example", style = MaterialTheme.typography.labelSmall, color = GreenBorder)
                Spacer(Modifier.weight(1f))
                SpeakerButton({ viewModel.playAudio(example) }, size = 32.dp)
            }
            Spacer(Modifier.height(4.dp))
            val exampleSegments = remember(example, state.dictionary) { viewModel.segmentsFor(example) }
            TapToLearnText(
                text = example,
                segments = exampleSegments,
                onSpeak = viewModel::playAudio,
                onExplain = viewModel::explain,
                fontSize = 22.sp,
            )
            word.examplePinyin?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = Blue)
            }
            word.exampleTranslation?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    if (state.phase == LessonPhase.CORRECT) {
        FeedbackBanner("Word added to your deck! 🃏", Green)
    }
}

@Composable
private fun ChoiceView(
    prompt: String,
    options: List<String>,
    correctIndex: Int,
    selected: Int?,
    phase: LessonPhase,
    showAnswer: Boolean,
    shakeTick: Int,
    onSelect: (Int) -> Unit,
) {
    Spacer(Modifier.height(16.dp))
    Text(prompt, style = MaterialTheme.typography.headlineSmall, color = Ink, textAlign = TextAlign.Center)
    Spacer(Modifier.height(20.dp))
    options.forEachIndexed { i, option ->
        val chipState = when {
            phase == LessonPhase.WRONG && showAnswer && i == correctIndex -> OptionState.CORRECT
            phase == LessonPhase.WRONG && showAnswer && i == selected -> OptionState.WRONG
            phase == LessonPhase.CORRECT && i == correctIndex -> OptionState.CORRECT
            phase == LessonPhase.WRONG && showAnswer -> OptionState.DIM
            i == selected -> OptionState.SELECTED
            else -> OptionState.IDLE
        }
        OptionChip(
            text = option,
            state = chipState,
            enabled = phase == LessonPhase.ANSWERING,
            onClick = { onSelect(i) },
            modifier = Modifier.padding(vertical = 5.dp),
        )
    }
}

@Composable
private fun ListenView(exercise: Exercise.ListenChoose, state: LessonUiState, viewModel: LessonViewModel) {
    LaunchedEffect(exercise.id) { viewModel.playAudio(exercise.spokenHanzi) }
    Spacer(Modifier.height(16.dp))
    Text("What did you hear?", style = MaterialTheme.typography.headlineSmall, color = Ink, textAlign = TextAlign.Center)
    Spacer(Modifier.height(16.dp))
    SpeakerButton({ viewModel.playAudio(exercise.spokenHanzi) }, size = 72.dp)
    Spacer(Modifier.height(24.dp))
    exercise.options.forEachIndexed { i, option ->
        val chipState = when {
            state.phase == LessonPhase.WRONG && state.showAnswer && i == exercise.correctIndex -> OptionState.CORRECT
            state.phase == LessonPhase.WRONG && state.showAnswer && i == state.selectedIndex -> OptionState.WRONG
            state.phase == LessonPhase.CORRECT && i == exercise.correctIndex -> OptionState.CORRECT
            state.phase == LessonPhase.WRONG && state.showAnswer -> OptionState.DIM
            i == state.selectedIndex -> OptionState.SELECTED
            else -> OptionState.IDLE
        }
        OptionChip(
            text = option,
            state = chipState,
            enabled = state.phase == LessonPhase.ANSWERING,
            onClick = { viewModel.selectOption(i) },
            modifier = Modifier.padding(vertical = 5.dp),
        )
    }
}

@Composable
private fun PairsView(exercise: Exercise.TapPairs, state: LessonUiState, viewModel: LessonViewModel) {
    Spacer(Modifier.height(16.dp))
    Text("Match the pairs", style = MaterialTheme.typography.headlineSmall, color = Ink, textAlign = TextAlign.Center)
    Text(
        "Tap a character, then its meaning",
        style = MaterialTheme.typography.bodyMedium,
        color = InkSoft,
    )
    Spacer(Modifier.height(20.dp))
    val n = exercise.words.size
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        exercise.words.forEachIndexed { i, word ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PairTile(
                    text = word.hanzi,
                    matched = i in state.matchedPairs,
                    selected = state.firstTap == i,
                    shakeTick = state.shakeTick,
                    onClick = { viewModel.tapTile(i) },
                    modifier = Modifier.weight(1f),
                    big = true,
                )
                PairTile(
                    text = word.meaning,
                    matched = i in state.matchedPairs,
                    selected = state.firstTap == n + i,
                    shakeTick = state.shakeTick,
                    onClick = { viewModel.tapTile(n + i) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    if (state.phase == LessonPhase.CORRECT) {
        Spacer(Modifier.height(12.dp))
        FeedbackBanner("All matched! 🎯", Green)
    }
}

@Composable
private fun SpeakView(exercise: Exercise.Speak, state: LessonUiState, viewModel: LessonViewModel) {
    var showTyped by rememberSaveable(exercise.id) { mutableStateOf(false) }
    var typed by rememberSaveable(exercise.id) { mutableStateOf("") }

    Spacer(Modifier.height(12.dp))
    Text(exercise.prompt, style = MaterialTheme.typography.headlineSmall, color = Ink, textAlign = TextAlign.Center)
    exercise.contextTitle?.let {
        Text(it, style = MaterialTheme.typography.labelMedium, color = Blue)
    }
    Spacer(Modifier.height(12.dp))
    val speakSegments = remember(exercise.hanzi, state.dictionary) { viewModel.segmentsFor(exercise.hanzi) }
    HanziDisplay(
        hanzi = exercise.hanzi,
        pinyin = exercise.pinyin,
        meaning = exercise.meaning,
        onSpeak = { viewModel.playAudio(exercise.hanzi) },
        hanziSize = 44.sp,
        tappableSegments = speakSegments,
        onSegmentSpeak = viewModel::playAudio,
        onExplain = viewModel::explain,
    )
    Spacer(Modifier.height(8.dp))

    if (state.listening) {
        Text("Listening…", style = MaterialTheme.typography.titleMedium, color = Red)
        Spacer(Modifier.height(4.dp))
    }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.startListening()
    }
    MicButton(
        listening = state.listening,
        onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                viewModel.startListening()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
    )
    Spacer(Modifier.height(8.dp))

    state.speechFeedback?.let { fb ->
        val color = when (fb.match) {
            VoiceMatch.PERFECT,
            VoiceMatch.CORRECT -> Green
            VoiceMatch.ALMOST -> Amber
            else -> Red
        }
        FeedbackBanner(fb.message, color)
        if (fb.recognized.isNotBlank()) {
            Text("You said: ${fb.recognized}", style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
    }

    Spacer(Modifier.height(8.dp))
    if (!showTyped) {
        Text(
            "Can't speak? Type it instead",
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { showTyped = true }
                .padding(6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = Blue,
        )
    } else {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it },
                placeholder = { Text("Type 你好 or nǐ hǎo") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Green,
                    unfocusedBorderColor = DisabledGray,
                    cursorColor = Green,
                ),
            )
            DuoButton(
                text = "OK",
                onClick = {
                    viewModel.validateTypedAnswer(typed)
                    typed = ""
                },
                modifier = Modifier.width(96.dp),
                enabled = typed.isNotBlank(),
                height = 50.dp,
            )
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun WriteView(exercise: Exercise.WriteCharacter, state: LessonUiState, viewModel: LessonViewModel) {
    Spacer(Modifier.height(12.dp))
    Text("Write this character", style = MaterialTheme.typography.headlineSmall, color = Ink, textAlign = TextAlign.Center)
    Text(exercise.meaning, style = MaterialTheme.typography.bodyMedium, color = InkSoft, textAlign = TextAlign.Center)
    Spacer(Modifier.height(12.dp))
    WritePad(guide = exercise.hanzi, enabled = state.phase == LessonPhase.ANSWERING)
    Spacer(Modifier.height(10.dp))
    if (state.phase == LessonPhase.WRONG && state.showAnswer) {
        FeedbackBanner("Answer: ${exercise.hanzi} (${exercise.pinyin})", Red)
    }
}

@Composable
private fun WriteControls(exercise: Exercise.WriteCharacter, state: LessonUiState, viewModel: LessonViewModel) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = state.writeTyped,
            onValueChange = viewModel::onWriteTypedChange,
            placeholder = { Text("Type what you wrote") },
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Green,
                unfocusedBorderColor = DisabledGray,
                cursorColor = Green,
            ),
        )
        DuoButton(
            text = "Check",
            onClick = {
                viewModel.checkWriteAnswer(exercise, state.writeTyped)
                viewModel.onWriteTypedChange("")
            },
            modifier = Modifier.width(96.dp),
            enabled = state.writeTyped.isNotBlank() && state.phase == LessonPhase.ANSWERING,
            height = 50.dp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildView(exercise: Exercise.BuildSentence, state: LessonUiState, viewModel: LessonViewModel) {
    Spacer(Modifier.height(16.dp))
    Text("Make a sentence", style = MaterialTheme.typography.headlineSmall, color = Ink, textAlign = TextAlign.Center)
    Text(
        exercise.targetTranslation.ifBlank { exercise.targetPinyin },
        style = MaterialTheme.typography.bodyLarge,
        color = InkSoft,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(20.dp))
    FlowRow(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .then(if (state.built.isEmpty()) Modifier.height(72.dp) else Modifier)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.built.isEmpty()) {
            Text(
                "Tap the words below in the right order",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        } else {
            state.built.forEachIndexed { i, chip ->
                SentenceChip(text = chip, onClick = { viewModel.removeBuilt(i) })
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.remainingChips.forEach { chip ->
            SentenceChip(text = chip, onClick = { viewModel.tapChip(chip) })
        }
    }
    Spacer(Modifier.height(8.dp))
    if (state.phase == LessonPhase.WRONG && state.showAnswer) {
        FeedbackBanner("Answer: ${exercise.target}", Red)
    }
}

@Composable
private fun CheckpointView(exercise: Exercise.StoryCheckpoint, state: LessonUiState, viewModel: LessonViewModel) {
    Spacer(Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Blue, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(exercise.storyTitle, style = MaterialTheme.typography.titleMedium, color = Blue)
    }
    Spacer(Modifier.height(10.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        exercise.passage.forEach { sentence ->
            val passageSegments = remember(sentence.hanzi, state.dictionary) { viewModel.segmentsFor(sentence.hanzi) }
            Column(Modifier.clickable { viewModel.playAudio(sentence.hanzi) }) {
                TapToLearnText(
                    text = sentence.hanzi,
                    segments = passageSegments,
                    onSpeak = viewModel::playAudio,
                    onExplain = viewModel::explain,
                    fontSize = 19.sp,
                )
                Text(sentence.pinyin, style = MaterialTheme.typography.bodySmall, color = Blue)
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    val q = exercise.question
    Text(q.question, style = MaterialTheme.typography.titleLarge, color = Ink, textAlign = TextAlign.Center)
    Text(q.questionTranslation, style = MaterialTheme.typography.bodyMedium, color = InkSoft, textAlign = TextAlign.Center)
    Spacer(Modifier.height(12.dp))
    q.options.forEachIndexed { i, option ->
        val chipState = when {
            state.phase == LessonPhase.WRONG && state.showAnswer && i == q.answerIndex -> OptionState.CORRECT
            state.phase == LessonPhase.WRONG && state.showAnswer && i == state.selectedIndex -> OptionState.WRONG
            state.phase == LessonPhase.CORRECT && i == q.answerIndex -> OptionState.CORRECT
            state.phase == LessonPhase.WRONG && state.showAnswer -> OptionState.DIM
            i == state.selectedIndex -> OptionState.SELECTED
            else -> OptionState.IDLE
        }
        OptionChip(
            text = option,
            state = chipState,
            enabled = state.phase == LessonPhase.ANSWERING,
            onClick = { viewModel.selectOption(i) },
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }
}

@Composable
private fun Footer(state: LessonUiState, viewModel: LessonViewModel) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (state.phase) {
            LessonPhase.CORRECT -> {
                FeedbackBanner("Great job! +XP", Green)
                DuoButton("Continue", onClick = viewModel::advance, color = Green)
            }
            LessonPhase.WRONG -> {
                FeedbackBanner("Not quite", Red)
                DuoButton("Continue", onClick = viewModel::advance, color = Green)
            }
            else -> {
                when (val ex = viewModel.currentExercise) {
                    is Exercise.IntroWord -> {
                        DuoButton(
                            text = "Got it!",
                            onClick = viewModel::onIntroGotIt,
                            enabled = state.phase == LessonPhase.ANSWERING,
                        )
                    }
                    is Exercise.Choice, is Exercise.ListenChoose, is Exercise.StoryCheckpoint -> {
                        DuoButton(
                            text = "Check",
                            onClick = viewModel::checkAnswer,
                            enabled = state.selectedIndex != null && state.phase == LessonPhase.ANSWERING,
                        )
                    }
                    is Exercise.BuildSentence -> {
                        DuoButton(
                            text = "Check",
                            onClick = viewModel::checkAnswer,
                            enabled = state.built.isNotEmpty() && state.phase == LessonPhase.ANSWERING,
                        )
                    }
                    is Exercise.Speak -> {
                        Spacer(Modifier.height(8.dp))
                    }
                    is Exercise.TapPairs -> {
                        Spacer(Modifier.height(8.dp))
                    }
                    is Exercise.WriteCharacter -> {
                        WriteControls(exercise = ex, state = state, viewModel = viewModel)
                    }
                    null -> Unit
                }
            }
        }
    }
}

@Composable
private fun LessonResultView(state: LessonUiState, onExit: () -> Unit) {
    val total = state.lesson?.exercises?.size ?: 1
    val score = ((state.correctCount.toFloat() / total) * 100).toInt()
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(Green),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Lesson complete!", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "Score $score% · ${state.correctCount} correct · ${state.wrongCount} missed",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "+${state.xpGained} XP",
            style = MaterialTheme.typography.headlineLarge,
            color = Amber,
        )
        Spacer(Modifier.height(28.dp))
        DuoButton("Continue", onClick = onExit)
    }
}

@Composable
private fun EmptyLessonView(onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(DisabledGray),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Nothing to practice yet", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "This lesson has no content. Try another lesson or check back after more words are added.",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        DuoButton("Back to path", onClick = onExit, color = Green)
    }
}

@Composable
private fun OutOfHeartsView(onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(Red),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Out of hearts!", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "Hearts refill every day. Your XP from this lesson is saved — come back tomorrow to finish it!",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        DuoButton("Back to path", onClick = onExit, color = Green)
    }
}
