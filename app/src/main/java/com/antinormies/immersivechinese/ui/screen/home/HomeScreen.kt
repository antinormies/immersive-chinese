package com.antinormies.immersivechinese.ui.screen.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.domain.HskLevel
import com.antinormies.immersivechinese.presenter.HomeUiState
import com.antinormies.immersivechinese.presenter.HomeViewModel
import com.antinormies.immersivechinese.presenter.LessonNodeUi
import com.antinormies.immersivechinese.ui.components.HeartsRow
import com.antinormies.immersivechinese.ui.components.LevelBadge
import com.antinormies.immersivechinese.ui.components.StreakPill
import com.antinormies.immersivechinese.ui.components.XpPill
import com.antinormies.immersivechinese.ui.theme.Amber
import com.antinormies.immersivechinese.ui.theme.Blue
import com.antinormies.immersivechinese.ui.theme.BlueBorder
import com.antinormies.immersivechinese.ui.theme.DisabledGray
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.GreenLight
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.hskColor
import com.antinormies.immersivechinese.ui.theme.hskDarkColor

@Composable
fun HomeScreen(
    onLessonClick: (Int, Int) -> Unit,
    onOpenReview: () -> Unit,
) {
    val viewModel: HomeViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dueCount by viewModel.dueCount.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        HomeTopBar(state)
        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Green)
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
            ) {
                if (dueCount > 0) {
                    item { DailyReviewCard(dueCount, onOpenReview) }
                }
                if (state.stats?.wordsLearned == 0 && state.nodes.isNotEmpty()) {
                    item {
                        WelcomeBanner(state.name)
                    }
                }
                HskLevel.entries.forEach { level ->
                    val nodes = state.nodes.filter { it.level == level.level }
                    if (nodes.isNotEmpty()) {
                        item(key = "header_${level.level}") {
                            UnitHeader(level, nodes.count { it.completed })
                        }
                        items(nodes, key = { "${it.level}_${it.index}" }) { node ->
                            PathNode(
                                node = node,
                                isCurrent = !node.completed && !node.locked,
                                onClick = { if (!node.locked) onLessonClick(node.level, node.index) },
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun HomeTopBar(state: HomeUiState) {
    val stats = state.stats
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        StreakPill(stats?.streakDays ?: 0)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            XpPill(stats?.xp ?: 0)
            HeartsRow(stats?.hearts ?: 5, state.settings.unlimitedHearts)
        }
    }
}

@Composable
private fun UnitHeader(level: HskLevel, completed: Int) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LevelBadge(level.level, size = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(level.title, style = MaterialTheme.typography.headlineSmall, color = Ink)
            Text(level.subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
        Text(
            "$completed",
            style = MaterialTheme.typography.titleMedium,
            color = hskDarkColor(level.level),
        )
    }
}

@Composable
private fun PathNode(node: LessonNodeUi, isCurrent: Boolean, onClick: () -> Unit) {
    val zig = node.index % 2 == 0
    val bounce = rememberInfiniteTransition(label = "nodeBounce")
    val scale by bounce.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), repeatMode = RepeatMode.Reverse),
        label = "scale",
    )
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .padding(start = if (zig) 28.dp else 0.dp, end = if (zig) 0.dp else 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // connector line
        Box(
            Modifier
                .size(width = 6.dp, height = 26.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    when {
                        node.completed -> hskColor(node.level)
                        isCurrent -> DisabledGray
                        else -> DisabledGray.copy(alpha = 0.4f)
                    }
                )
        )
        Box(
            Modifier
                .size(56.dp)
                .scale(if (isCurrent) scale else 1f)
                .clip(CircleShape)
                .background(
                    when {
                        node.completed -> GreenLight
                        isCurrent -> hskColor(node.level)
                        else -> DisabledGray
                    }
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            when {
                node.completed -> Icon(
                    Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = hskDarkColor(node.level),
                    modifier = Modifier.size(30.dp),
                )
                isCurrent -> Text(
                    "${node.index + 1}",
                    color = Color.White,
                    fontSize = 20.sp,
                    style = MaterialTheme.typography.headlineSmall,
                )
                else -> Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            node.title,
            style = MaterialTheme.typography.labelSmall,
            color = if (node.completed) hskDarkColor(node.level) else InkSoft,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun DailyReviewCard(dueCount: Int, onOpenReview: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Blue.copy(alpha = 0.12f))
            .clickable(onClick = onOpenReview)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Blue),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.History, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Daily review", style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                "$dueCount word${if (dueCount == 1) "" else "s"} waiting — keep them fresh!",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
        Text("Go →", style = MaterialTheme.typography.titleMedium, color = BlueBorder)
    }
}

@Composable
private fun WelcomeBanner(name: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Amber.copy(alpha = 0.16f))
            .padding(16.dp),
    ) {
        Text(
            "Welcome${if (name.isNotBlank()) ", $name" else ""}! 🎉",
            style = MaterialTheme.typography.headlineSmall,
            color = Ink,
        )
        Text(
            "Tap the first green circle to begin your first lesson. You'll learn words, speak them, and read real stories.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft,
        )
    }
}
