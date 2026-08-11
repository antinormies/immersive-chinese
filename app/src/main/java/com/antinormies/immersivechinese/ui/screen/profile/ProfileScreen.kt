package com.antinormies.immersivechinese.ui.screen.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.antinormies.immersivechinese.presenter.ProfileViewModel
import com.antinormies.immersivechinese.ui.components.DuoButton
import com.antinormies.immersivechinese.ui.components.SectionLabel
import com.antinormies.immersivechinese.ui.theme.Amber
import com.antinormies.immersivechinese.ui.theme.Blue
import com.antinormies.immersivechinese.ui.theme.DisabledGray
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.GreenBorder
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.Red
import com.antinormies.immersivechinese.ui.theme.hskColor

@Composable
fun ProfileScreen() {
    val viewModel: ProfileViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
    ) {
        // header
        Row(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Green),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    state.settings.name.firstOrNull()?.uppercase() ?: "汉",
                    fontSize = 26.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    state.settings.name.ifBlank { "Learner" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink,
                )
                Text(
                    "HSK ${state.settings.startingLevel} learner",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                )
            }
        }

        // stats grid
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatCard("XP", "${state.xp}", Amber, Modifier.weight(1f))
            StatCard("Streak", "${state.streak}🔥", Red, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatCard("Words", "${state.wordsLearned}", Blue, Modifier.weight(1f))
            StatCard("Lessons", "${state.lessonsCompleted}", Green, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatCard("Mastered", "${state.masteredWords}", hskColor(3), Modifier.weight(1f))
            StatCard("Minutes", "${state.minutesLearned}", hskColor(5), Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("Learning stats")
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(
                "Words mastered",
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Text(
                "${state.masteredWords} words — keep practicing to master more!",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("Settings")
        Column(
            Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingToggle(
                title = "Show pinyin",
                subtitle = "Display pinyin under Chinese text",
                checked = state.settings.showPinyin,
                onChecked = viewModel::setShowPinyin,
            )
            SettingToggle(
                title = "Show English translations",
                subtitle = "For stories and example sentences",
                checked = state.settings.showTranslation,
                onChecked = viewModel::setShowTranslation,
            )
            SettingToggle(
                title = "Unlimited hearts",
                subtitle = "Personal mode — never fail a lesson",
                checked = state.settings.unlimitedHearts,
                onChecked = viewModel::setUnlimitedHearts,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Red, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Hearts: ${state.hearts}/5", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text("Refill manually", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                }
                DuoButton(
                    text = "Refill",
                    onClick = viewModel::refillHearts,
                    modifier = Modifier.width(110.dp),
                    height = 44.dp,
                    fontSize = 14.sp,
                    color = Red,
                    darkColor = Red,
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("About")
        Column(
            Modifier
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .padding(14.dp),
        ) {
            Text(
                "Immersive Chinese · v1.0.0",
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Text(
                "A personal, offline-first Mandarin course from HSK 1 to HSK 5. Voice recognition and text-to-speech run on-device — no subscriptions, no data sharing.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(tint))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
        }
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = Ink)
    }
}

@Composable
private fun SettingToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(checkedTrackColor = Green),
        )
    }
}
