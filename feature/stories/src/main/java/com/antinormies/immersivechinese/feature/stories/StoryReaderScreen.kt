package com.antinormies.immersivechinese.feature.stories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.core.designsystem.Amber
import com.antinormies.immersivechinese.core.designsystem.Blue
import com.antinormies.immersivechinese.core.designsystem.DuoButton
import com.antinormies.immersivechinese.core.designsystem.Green
import com.antinormies.immersivechinese.core.designsystem.Ink
import com.antinormies.immersivechinese.core.designsystem.InkSoft
import com.antinormies.immersivechinese.core.designsystem.OptionChip
import com.antinormies.immersivechinese.core.designsystem.OptionState
import com.antinormies.immersivechinese.core.designsystem.TapToLearnText

@Composable
fun StoryReaderScreen(storyId: String, onExit: () -> Unit) {
    val viewModel: StoryViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.load(storyId) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = InkSoft)
            }
            Text(state.story?.title ?: "Story", style = MaterialTheme.typography.titleLarge, color = Ink, modifier = Modifier.weight(1f))
            if (!state.readDone) {
                Text("Hide pinyin", style = MaterialTheme.typography.labelMedium, color = Blue,
                    modifier = Modifier.clickable { viewModel.togglePinyin() })
            }
        }

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading…", color = InkSoft)
            }
            !state.readDone -> ReadingView(state, viewModel)
            state.finished -> StoryFinishedView(state.xpEarned, onExit)
            else -> QuizView(state, viewModel, onExit)
        }
    }
}

@Composable
private fun ReadingView(state: StoryUiState, viewModel: StoryViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        state.sentences.forEach { sentence ->
            val segments = remember(sentence.hanzi, state.dictionary) { viewModel.segmentsFor(sentence.hanzi) }
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable { viewModel.speak(sentence) }
                    .padding(16.dp)
                    .padding(end = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TapToLearnText(
                        text = sentence.hanzi,
                        segments = segments,
                        onSpeak = viewModel::speakText,
                        onExplain = viewModel::explain,
                        fontSize = 19.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen", tint = Blue, modifier = Modifier.size(24.dp).clickable { viewModel.speak(sentence) })
                }
                if (state.showPinyin) {
                    Spacer(Modifier.height(4.dp))
                    Text(sentence.pinyin, style = MaterialTheme.typography.bodyMedium, color = Blue)
                }
                if (state.showTranslation) {
                    Text(sentence.translation, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(8.dp))
        DuoButton("I finished reading", onClick = viewModel::finishReading, color = Green)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuizView(state: StoryUiState, viewModel: StoryViewModel, onExit: () -> Unit) {
    val q = state.questions.getOrNull(state.quizIndex) ?: run {
        viewModel.finish()
        return
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("Comprehension", style = MaterialTheme.typography.titleLarge, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("${state.quizIndex + 1}/${state.questions.size}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
        Spacer(Modifier.height(12.dp))
        val questionSegments = remember(q.question, state.dictionary) { viewModel.segmentsFor(q.question) }
        TapToLearnText(
            text = q.question,
            segments = questionSegments,
            onSpeak = viewModel::speakText,
            onExplain = viewModel::explain,
            fontSize = 16.sp,
        )
        if (state.showTranslation) {
            Text(q.questionTranslation, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
        }
        Spacer(Modifier.height(16.dp))
        q.options.forEachIndexed { i, option ->
            val chipState = when {
                state.quizAnswered && i == q.answerIndex -> OptionState.CORRECT
                state.quizAnswered && i == state.selectedOption -> OptionState.WRONG
                i == state.selectedOption -> OptionState.SELECTED
                else -> OptionState.IDLE
            }
            OptionChip(
                text = option,
                state = chipState,
                enabled = !state.quizAnswered,
                onClick = { viewModel.selectOption(i) },
                modifier = Modifier.padding(vertical = 5.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        if (!state.quizAnswered) {
            DuoButton("Check", onClick = viewModel::checkQuiz, enabled = state.selectedOption != null)
        } else {
            if (state.quizCorrect > 0) {
                Text("Correct! +10 XP", color = Green, style = MaterialTheme.typography.titleMedium)
            }
            DuoButton(if (state.quizIndex + 1 >= state.questions.size) "Finish" else "Next", onClick = viewModel::nextQuestion, color = Green)
        }
    }
}

@Composable
private fun StoryFinishedView(xp: Int, onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(88.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Story complete!", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("You read and understood the story.", style = MaterialTheme.typography.bodyLarge, color = InkSoft)
        Spacer(Modifier.height(12.dp))
        Text("+$xp XP", style = MaterialTheme.typography.headlineLarge, color = Amber)
        Spacer(Modifier.height(28.dp))
        DuoButton("Continue", onClick = onExit)
    }
}
