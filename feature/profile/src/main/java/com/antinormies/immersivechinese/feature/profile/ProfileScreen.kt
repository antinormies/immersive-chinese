package com.antinormies.immersivechinese.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.core.designsystem.Amber
import com.antinormies.immersivechinese.core.designsystem.Blue
import com.antinormies.immersivechinese.core.designsystem.DisabledGray
import com.antinormies.immersivechinese.core.designsystem.DuoButton
import com.antinormies.immersivechinese.core.designsystem.Green
import com.antinormies.immersivechinese.core.designsystem.Ink
import com.antinormies.immersivechinese.core.designsystem.InkSoft
import com.antinormies.immersivechinese.core.designsystem.Red
import com.antinormies.immersivechinese.core.designsystem.SectionLabel

@Composable
fun ProfileScreen() {
    val viewModel: ProfileViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            if (state.settings.name.isNotBlank()) "Hi ${state.settings.name}!" else "Your progress",
            style = MaterialTheme.typography.headlineSmall,
            color = Ink,
        )
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("${state.xp}", "Total XP", Blue, Modifier.weight(1f))
            StatCard("${state.streak}", "Day streak", Amber, Modifier.weight(1f))
            StatCard("${state.hearts}", "Hearts", Red, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("${state.lessonsCompleted}", "Lessons", Green, Modifier.weight(1f))
            StatCard("${state.wordsLearned}", "Words", Blue, Modifier.weight(1f))
            StatCard("${state.masteredWords}", "Mastered", Green, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        StatCard("${state.minutesLearned} min", "Time learned", InkSoft, Modifier.fillMaxWidth())

        Spacer(Modifier.height(20.dp))
        SectionLabel("Learning preferences")
        ToggleRow("Show pinyin", state.settings.showPinyin) { viewModel.setShowPinyin(it) }
        ToggleRow("Show translations", state.settings.showTranslation) { viewModel.setShowTranslation(it) }
        ToggleRow("Unlimited hearts", state.settings.unlimitedHearts) { viewModel.setUnlimitedHearts(it) }

        Spacer(Modifier.height(12.dp))
        SectionLabel("Daily goal")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(5, 10, 15, 20).forEach { minutes ->
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (state.settings.dailyGoalMinutes == minutes) Green.copy(alpha = 0.15f) else Color.White)
                        .border(if (state.settings.dailyGoalMinutes == minutes) 2.dp else 0.dp, Green, RoundedCornerShape(12.dp))
                        .clickable { viewModel.setDailyGoal(minutes) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${minutes}m", style = MaterialTheme.typography.titleMedium, color = if (state.settings.dailyGoalMinutes == minutes) Green else Ink)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        DuoButton(
            text = if (state.settings.unlimitedHearts) "Hearts unlimited" else "Refill hearts",
            enabled = !state.settings.unlimitedHearts,
            onClick = viewModel::refillHearts,
        )
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun StatCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkSoft)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked, colors = SwitchDefaults.colors(checkedTrackColor = Green))
    }
}

private fun Modifier.borderIf(active: Boolean): Modifier =
    if (active) this else this
