package com.antinormies.immersivechinese.feature.onboarding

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.antinormies.immersivechinese.core.designsystem.Blue
import com.antinormies.immersivechinese.core.designsystem.DisabledGray
import com.antinormies.immersivechinese.core.designsystem.Green
import com.antinormies.immersivechinese.core.designsystem.GreenBorder
import com.antinormies.immersivechinese.core.designsystem.Ink
import com.antinormies.immersivechinese.core.designsystem.InkSoft
import com.antinormies.immersivechinese.core.designsystem.SectionLabel
import com.antinormies.immersivechinese.core.designsystem.DuoButton
import com.antinormies.immersivechinese.core.designsystem.hskColor
import com.antinormies.immersivechinese.core.model.HskLevel

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val viewModel: OnboardingViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Green),
            contentAlignment = Alignment.Center,
        ) {
            Text("汉", fontSize = 52.sp, color = Color.White, style = MaterialTheme.typography.displayMedium)
        }
        Spacer(Modifier.height(16.dp))
        Text("Immersive Chinese", style = MaterialTheme.typography.displaySmall, color = Ink)
        Text(
            "Learn Mandarin from HSK 1 to HSK 5 — words, conversations & stories",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))

        SectionLabel("What should we call you?")
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            placeholder = { Text("Your name") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Green,
                unfocusedBorderColor = DisabledGray,
                cursorColor = Green,
            ),
        )
        Spacer(Modifier.height(20.dp))

        SectionLabel("Where do you want to start?")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HskLevel.entries.forEach { level ->
                LevelPickerCard(
                    level = level,
                    selected = state.startingLevel == level.level,
                    onClick = { viewModel.onLevelChange(level.level) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        SectionLabel("Daily goal")
        Row(verticalAlignment = Alignment.CenterVertically) {
            listOf(5, 10, 15, 20).forEach { minutes ->
                GoalChip(
                    text = "${minutes}m",
                    selected = state.dailyGoalMinutes == minutes,
                    onClick = { viewModel.onGoalChange(minutes) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(2.dp, DisabledGray, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Unlimited hearts", style = MaterialTheme.typography.titleMedium, color = Ink)
                Text(
                    "Personal mode — never fail a lesson",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
            Switch(
                checked = state.unlimitedHearts,
                onCheckedChange = viewModel::onUnlimitedHeartsChange,
                colors = SwitchDefaults.colors(checkedTrackColor = Green),
            )
        }
        Spacer(Modifier.height(32.dp))

        DuoButton(
            text = "Let's go!",
            enabled = state.canContinue,
            onClick = { viewModel.saveAndContinue(onDone) },
        )
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun LevelPickerCard(level: HskLevel, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(2.dp, if (selected) hskColor(level.level) else DisabledGray, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(hskColor(level.level)),
            contentAlignment = Alignment.Center,
        ) {
            Text("$level.level", color = Color.White, fontSize = 13.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text("HSK", style = MaterialTheme.typography.labelSmall, color = InkSoft)
    }
}

@Composable
private fun GoalChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Green.copy(alpha = 0.15f) else Color.White)
            .border(2.dp, if (selected) GreenBorder else DisabledGray, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = if (selected) GreenBorder else Ink)
    }
}
