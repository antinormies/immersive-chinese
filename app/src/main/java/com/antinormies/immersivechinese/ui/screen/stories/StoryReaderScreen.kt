package com.antinormies.immersivechinese.ui.screen.stories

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.presenter.StoryViewModel
import com.antinormies.immersivechinese.ui.components.ConfettiOverlay
import com.antinormies.immersivechinese.ui.components.DuoButton
import com.antinormies.immersivechinese.ui.components.FeedbackBanner
import com.antinormies.immersivechinese.ui.components.OptionChip
import com.antinormies.immersivechinese.ui.components.OptionState
import com.antinormies.immersivechinese.ui.theme.Amber
import com.antinormies.immersivechinese.ui.theme.Blue
import com.antinormies.immersivechinese.ui.theme.DisabledGray
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.GreenBorder
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.Red
import kotlinx.coroutines.delay

@Composable
fun StoryReaderScreen(onExit: () -> Unit) {
    val viewModel: StoryViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showConfetti by remember { mutableStateOf(false) }

    LaunchedEffect(state.finished) {
        if (state.finished) {
            showConfetti = true
            delay(1600)
            showConfetti = false
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = InkSoft)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    state.story?.title ?: "Story",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                )
                Text(
                    state.story?.titleTranslation.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                    maxLines = 1,
                )
            }
            if (state.finished) {
                Text("+${state.xpEarned} XP", style = MaterialTheme.typography.titleMedium, color = Amber)
            } else {
                Text("+${10 + state.questions.size * 10} XP", style = MaterialTheme.typography.titleSmall, color = Amber)
            }
        }

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Green)
            }
            state.finished -> StoryFinished(state, onExit)
            !state.readDone -> ReadingPhase(state, viewModel)
            else -> QuizPhase(state, viewModel)
        }
    }
    if (showConfetti) {
        ConfettiOverlay(visible = true, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun ReadingPhase(state: com.antinormies.immersivechinese.presenter.StoryUiState, viewModel: StoryViewModel) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TogglePill(
                text = "拼音",
                active = state.showPinyin,
                onClick = viewModel::togglePinyin,
                modifier = Modifier.weight(1f),
            )
            TogglePill(
                text = "English",
                active = state.showTranslation,
                onClick = viewModel::toggleTranslation,
                modifier = Modifier.weight(1f),
            )
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            state.sentences.forEach { sentence ->
                item(key = sentence.id) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable { viewModel.speak(sentence) }
                            .padding(14.dp),
                    ) {
                        Text(
                            sentence.hanzi,
                            fontSize = 21.sp,
                            style = MaterialTheme.typography.titleLarge,
                            color = Ink,
                        )
                        if (state.showPinyin) {
                            Text(sentence.pinyin, style = MaterialTheme.typography.bodyMedium, color = Blue)
                        }
                        if (state.showTranslation) {
                            Text(sentence.translation, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                        }
                    }
                }
            }
        }
        Box(Modifier.padding(20.dp)) {
            DuoButton("I finished reading — quiz time!", onClick = viewModel::finishReading)
        }
    }
}

@Composable
private fun QuizPhase(state: com.antinormies.immersivechinese.presenter.StoryUiState, viewModel: StoryViewModel) {
    val q = state.questions.getOrNull(state.quizIndex)
    Column(
        Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(state.questions.size) { i ->
                Box(
                    Modifier
                        .padding(4.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (i <= state.quizIndex) Green else DisabledGray)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (q != null) {
            Text(
                "Question ${state.quizIndex + 1}/${state.questions.size}",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(10.dp))
            Text(q.question, fontSize = 22.sp, style = MaterialTheme.typography.titleLarge, color = Ink, textAlign = TextAlign.Center)
            if (state.showPinyin) {
                Text(q.questionPinyin, style = MaterialTheme.typography.bodyMedium, color = Blue, textAlign = TextAlign.Center)
            }
            Text(q.questionTranslation, style = MaterialTheme.typography.bodyMedium, color = InkSoft, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            q.options.forEachIndexed { i, option ->
                val chipState = when {
                    state.quizAnswered && i == q.answerIndex -> OptionState.CORRECT
                    state.quizAnswered && i == state.selectedOption && i != q.answerIndex -> OptionState.WRONG
                    state.quizAnswered -> OptionState.DIM
                    i == state.selectedOption -> OptionState.SELECTED
                    else -> OptionState.IDLE
                }
                OptionChip(
                    text = option,
                    state = chipState,
                    enabled = !state.quizAnswered,
                    onClick = { viewModel.selectOption(i) },
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            when {
                state.quizAnswered && state.quizCorrect > 0 -> FeedbackBanner("Correct! 🎉", Green)
                state.quizAnswered -> FeedbackBanner("Answer: ${q.options[q.answerIndex]}", Red)
            }
            Spacer(Modifier.height(16.dp))
            if (state.quizAnswered) {
                DuoButton(
                    if (state.quizIndex + 1 >= state.questions.size) "Finish" else "Next question",
                    onClick = viewModel::nextQuestion,
                )
            } else {
                DuoButton("Check", onClick = viewModel::checkQuiz, enabled = state.selectedOption != null)
            }
        } else {
            Text("No quiz for this story yet.", style = MaterialTheme.typography.bodyLarge, color = InkSoft)
            Spacer(Modifier.height(16.dp))
            DuoButton("Finish", onClick = viewModel::finish)
        }
    }
}

@Composable
private fun StoryFinished(state: com.antinormies.immersivechinese.presenter.StoryUiState, onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(88.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Story finished!", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "You got ${state.quizCorrect}/${state.questions.size} questions right",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
        )
        Spacer(Modifier.height(12.dp))
        Text("+${state.xpEarned} XP", style = MaterialTheme.typography.headlineLarge, color = Amber)
        Spacer(Modifier.height(28.dp))
        DuoButton("Continue", onClick = onExit)
    }
}

@Composable
private fun TogglePill(text: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (active) Green.copy(alpha = 0.15f) else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            if (active) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
            contentDescription = null,
            tint = if (active) GreenBorder else InkSoft,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (active) GreenBorder else InkSoft)
    }
}
