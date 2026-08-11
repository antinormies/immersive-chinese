package com.antinormies.immersivechinese.ui.screen.review

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.domain.ReviewGrade
import com.antinormies.immersivechinese.presenter.ReviewViewModel
import com.antinormies.immersivechinese.ui.components.DuoButton
import com.antinormies.immersivechinese.ui.theme.Amber
import com.antinormies.immersivechinese.ui.theme.AmberDark
import com.antinormies.immersivechinese.ui.theme.Blue
import com.antinormies.immersivechinese.ui.theme.BlueDark
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.GreenDark
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.Red
import com.antinormies.immersivechinese.ui.theme.RedDark

@Composable
fun ReviewScreen(onExit: () -> Unit) {
    val viewModel: ReviewViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = InkSoft)
            }
            Text("Daily review", style = MaterialTheme.typography.titleLarge, color = Ink, modifier = Modifier.weight(1f))
            if (state.xpEarned > 0) {
                Text("+${state.xpEarned} XP", style = MaterialTheme.typography.titleMedium, color = Amber)
            }
        }

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Green)
            }
            state.finished -> ReviewFinished(state.xpEarned, onExit)
            state.cards.isEmpty() -> EmptyReview(onExit)
            else -> ReviewCard(state, viewModel)
        }
    }
}

@Composable
private fun ReviewCard(state: com.antinormies.immersivechinese.presenter.ReviewUiState, viewModel: ReviewViewModel) {
    val card = viewModel.current ?: return
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${state.index + 1}/${state.cards.size}",
                style = MaterialTheme.typography.labelMedium,
                color = InkSoft,
            )
        }
        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .clickable { if (!state.revealed) viewModel.reveal() }
                .padding(24.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                card.word.hanzi,
                fontSize = 64.sp,
                style = MaterialTheme.typography.displayMedium,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            if (state.revealed) {
                Spacer(Modifier.height(12.dp))
                Text(card.word.pinyin, fontSize = 20.sp, style = MaterialTheme.typography.titleMedium, color = Blue)
                Spacer(Modifier.height(6.dp))
                Text(card.word.meaning, style = MaterialTheme.typography.bodyLarge, color = InkSoft, textAlign = TextAlign.Center)
                card.word.example?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = Ink)
                    card.word.exampleTranslation?.let { ex ->
                        Text(ex, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    }
                }
            } else {
                Spacer(Modifier.height(10.dp))
                Text("Tap to reveal", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }
        }
        Spacer(Modifier.height(16.dp))
        if (!state.revealed) {
            DuoButton("Show answer", onClick = viewModel::reveal, color = Blue, darkColor = BlueDark)
        } else {
            Text("How well did you know it?", style = MaterialTheme.typography.titleMedium, color = Ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradeButton("Again", Red, RedDark, Modifier.weight(1f)) { viewModel.grade(ReviewGrade.AGAIN) }
                GradeButton("Hard", Blue, BlueDark, Modifier.weight(1f)) { viewModel.grade(ReviewGrade.HARD) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradeButton("Good", Green, GreenDark, Modifier.weight(1f)) { viewModel.grade(ReviewGrade.GOOD) }
                GradeButton("Easy", Amber, AmberDark, Modifier.weight(1f)) { viewModel.grade(ReviewGrade.EASY) }
            }
        }
    }
}

@Composable
private fun GradeButton(text: String, color: Color, dark: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White)
    }
}

@Composable
private fun EmptyReview(onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(80.dp).clip(CircleShape).background(Green.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Green, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("All caught up!", style = MaterialTheme.typography.headlineLarge, color = Ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "No words need review right now. Come back after a lesson or two.",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        DuoButton("Back", onClick = onExit, color = Green)
    }
}

@Composable
private fun ReviewFinished(xp: Int, onExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(88.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Review complete!", style = MaterialTheme.typography.displaySmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("Your words are fresh again.", style = MaterialTheme.typography.bodyLarge, color = InkSoft)
        Spacer(Modifier.height(12.dp))
        Text("+$xp XP", style = MaterialTheme.typography.headlineLarge, color = Amber)
        Spacer(Modifier.height(28.dp))
        DuoButton("Continue", onClick = onExit)
    }
}
