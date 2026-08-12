package com.antinormies.immersivechinese.feature.stories

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VolumeUp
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
import com.antinormies.immersivechinese.core.designsystem.DisabledGray
import com.antinormies.immersivechinese.core.designsystem.DuoButton
import com.antinormies.immersivechinese.core.designsystem.FeedbackBanner
import com.antinormies.immersivechinese.core.designsystem.Green
import com.antinormies.immersivechinese.core.designsystem.Ink
import com.antinormies.immersivechinese.core.designsystem.InkSoft
import com.antinormies.immersivechinese.core.designsystem.MicButton
import com.antinormies.immersivechinese.core.designsystem.Red
import com.antinormies.immersivechinese.core.designsystem.TapToLearnText

@Composable
fun ConversationPracticeScreen(conversationId: String, onExit: () -> Unit) {
    val viewModel: ConversationPracticeViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var typed by remember { mutableStateOf("") }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.startListening()
    }

    LaunchedEffect(Unit) { viewModel.load(conversationId) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = InkSoft)
            }
            Text(state.conversation?.title ?: "Conversation", style = MaterialTheme.typography.titleLarge, color = Ink, modifier = Modifier.weight(1f))
        }

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading…", color = InkSoft)
            }
            state.finished -> ConversationFinishedView(state.xpGained, onExit)
            else -> {
                val line = state.currentLine
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                ) {
                    if (line != null) {
                        Text("${state.currentIndex + 1}/${state.lines.size}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                        Spacer(Modifier.height(10.dp))
                        Text(line.speaker, style = MaterialTheme.typography.labelSmall, color = Blue)
                        val lineSegments = remember(line.hanzi, state.dictionary) { viewModel.segmentsFor(line.hanzi) }
                        TapToLearnText(
                            text = line.hanzi,
                            segments = lineSegments,
                            onSpeak = viewModel::speakText,
                            onExplain = viewModel::explain,
                            fontSize = 28.sp,
                        )
                        Text(line.pinyin, fontSize = 18.sp, color = Blue)
                        Text(line.translation, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                Modifier.size(56.dp).clip(CircleShape).background(Blue.copy(alpha = 0.12f)).clickable { viewModel.playCurrentLine() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen", tint = Blue, modifier = Modifier.size(28.dp))
                            }
                            if (state.currentIndex > 0) {
                                Box(
                                    Modifier.size(56.dp).clip(CircleShape).background(DisabledGray.copy(alpha = 0.4f)).clickable { viewModel.playPreviousLine() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Previous", tint = InkSoft, modifier = Modifier.size(28.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        if (state.listening) {
                            Text("Listening…", style = MaterialTheme.typography.titleMedium, color = Red)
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
                        Spacer(Modifier.height(10.dp))
                        state.feedback?.let { fb ->
                            val color = when (fb.match) {
                                VoiceMatch.PERFECT, VoiceMatch.CORRECT -> Green
                                VoiceMatch.ALMOST -> Amber
                                else -> Red
                            }
                            FeedbackBanner(fb.message, color)
                            if (fb.recognized.isNotBlank()) {
                                Text("You said: ${fb.recognized}", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = typed,
                                onValueChange = { typed = it },
                                placeholder = { Text("Or type it") },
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
                                onClick = { viewModel.validateTypedAnswer(typed); typed = "" },
                                modifier = Modifier.width(96.dp),
                                enabled = typed.isNotBlank(),
                                height = 50.dp,
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    if (state.phase == ConversationPhase.CORRECT) {
                        DuoButton("Continue", onClick = viewModel::nextLine, color = Green)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationFinishedView(xp: Int, onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(88.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Conversation done!", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("You practiced speaking every line. 加油!", style = MaterialTheme.typography.bodyLarge, color = InkSoft)
        Spacer(Modifier.height(12.dp))
        Text("+$xp XP", style = MaterialTheme.typography.headlineLarge, color = Amber)
        Spacer(Modifier.height(28.dp))
        DuoButton("Continue", onClick = onExit)
    }
}
