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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.antinormies.immersivechinese.presenter.ConversationPracticeViewModel
import com.antinormies.immersivechinese.presenter.LessonPhase
import com.antinormies.immersivechinese.ui.components.ConfettiOverlay
import com.antinormies.immersivechinese.ui.components.DuoButton
import com.antinormies.immersivechinese.ui.components.FeedbackBanner
import com.antinormies.immersivechinese.ui.components.MicButton
import com.antinormies.immersivechinese.ui.components.SpeakerButton
import com.antinormies.immersivechinese.ui.theme.Amber
import com.antinormies.immersivechinese.ui.theme.Blue
import com.antinormies.immersivechinese.ui.theme.DisabledGray
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.GreenBorder
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.Red

@Composable
fun ConversationPracticeScreen(onExit: () -> Unit) {
    val viewModel: ConversationPracticeViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showTyped by remember { mutableStateOf(false) }
    var typed by remember { mutableStateOf("") }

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
                    state.conversation?.title ?: "Conversation",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                )
                Text(
                    state.conversation?.titleTranslation.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                    maxLines = 1,
                )
            }
            Text("+${state.xpGained} XP", style = MaterialTheme.typography.titleSmall, color = Amber)
        }

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Green)
            }
            state.finished -> ConversationFinished(state.xpGained, onExit)
            else -> Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(state.lines.size) { i ->
                        Box(
                            Modifier
                                .padding(3.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (i <= state.currentIndex) Green else DisabledGray)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                // previous line (spoken by partner)
                val prev = state.lines.getOrNull(state.currentIndex - 1)
                prev?.let { line ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(12.dp),
                    ) {
                        Text("Partner · ${line.speaker}", style = MaterialTheme.typography.labelSmall, color = InkSoft)
                        Text(line.hanzi, fontSize = 18.sp, style = MaterialTheme.typography.titleMedium, color = Ink)
                    }
                    Spacer(Modifier.height(12.dp))
                }

                state.currentLine?.let { line ->
                    Text(
                        "Your turn (${line.speaker}) — say this",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        line.translation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSoft,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(line.hanzi, fontSize = 26.sp, style = MaterialTheme.typography.titleLarge, color = Ink)
                        Spacer(Modifier.width(10.dp))
                        SpeakerButton({ viewModel.playCurrentLine() })
                    }
                    Text(line.pinyin, style = MaterialTheme.typography.bodyMedium, color = Blue)
                    Spacer(Modifier.height(16.dp))

                    if (state.listening) {
                        Text("Listening…", style = MaterialTheme.typography.titleMedium, color = Red)
                        Spacer(Modifier.height(4.dp))
                    }
                    MicButton(listening = state.listening, onClick = viewModel::startListening)
                    Spacer(Modifier.height(8.dp))

                    state.feedback?.let { fb ->
                        val color = when (fb.match) {
                            com.antinormies.immersivechinese.speech.VoiceMatch.PERFECT,
                            com.antinormies.immersivechinese.speech.VoiceMatch.CORRECT -> Green
                            com.antinormies.immersivechinese.speech.VoiceMatch.ALMOST -> Amber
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
                            "Can't speak? Type the line",
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showTyped = true }
                                .padding(6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = Blue,
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = typed,
                                onValueChange = { typed = it },
                                placeholder = { Text("Type in pinyin or Hanzi") },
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

                    if (state.phase == LessonPhase.CORRECT) {
                        Spacer(Modifier.height(16.dp))
                        DuoButton(
                            if (state.currentIndex + 1 >= state.lines.size) "Finish conversation" else "Next line",
                            onClick = viewModel::nextLine,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationFinished(xp: Int, onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(88.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Conversation complete!", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("You spoke every line out loud. 太棒了!", style = MaterialTheme.typography.bodyLarge, color = InkSoft, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text("+$xp XP", style = MaterialTheme.typography.headlineLarge, color = Amber)
        Spacer(Modifier.height(28.dp))
        DuoButton("Continue", onClick = onExit)
    }
}
