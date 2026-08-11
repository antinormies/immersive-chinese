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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antinormies.immersivechinese.data.local.ConversationEntity
import com.antinormies.immersivechinese.data.local.StoryEntity
import com.antinormies.immersivechinese.domain.HskLevel
import com.antinormies.immersivechinese.presenter.StoriesViewModel
import com.antinormies.immersivechinese.ui.components.LevelBadge
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.hskColor

@Composable
fun StoriesScreen(
    onOpenStory: (String) -> Unit,
    onOpenConversation: (String) -> Unit,
) {
    val viewModel: StoriesViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
    ) {
        item {
            Text(
                "Stories & Conversations",
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Text(
                "Read, listen and speak real Chinese — graded to your level",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        if (state.loading) {
            item {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Green)
                }
            }
        }
        state.stories.forEach { (level, stories) ->
            item(key = "sh_${level.level}") { StoriesSectionHeader(level) }
            stories.forEach { story ->
                item(key = story.id) {
                    StoryCard(story, onClick = { onOpenStory(story.id) })
                }
            }
        }
        if (state.conversations.isNotEmpty()) {
            item {
                Row(
                    Modifier.padding(start = 20.dp, top = 24.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Forum, contentDescription = null, tint = hskColor(1), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Conversation practice", style = MaterialTheme.typography.titleMedium, color = Ink)
                }
            }
            state.conversations.forEach { (level, conversations) ->
                item(key = "ch_${level.level}") { StoriesSectionHeader(level) }
                conversations.forEach { conv ->
                    item(key = conv.id) {
                        ConversationCard(conv, onClick = { onOpenConversation(conv.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun StoriesSectionHeader(level: HskLevel) {
    Row(
        Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LevelBadge(level.level, size = 24.dp)
        Spacer(Modifier.width(8.dp))
        Text(level.title, style = MaterialTheme.typography.titleMedium, color = Ink)
        Text(" · ${level.subtitle}", style = MaterialTheme.typography.bodySmall, color = InkSoft)
    }
}

@Composable
private fun StoryCard(story: StoryEntity, onClick: () -> Unit) {
    val accent = hskColor(story.level)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(story.title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                story.titleTranslation,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                maxLines = 1,
            )
        }
        Text("Read →", style = MaterialTheme.typography.titleSmall, color = accent)
    }
}

@Composable
private fun ConversationCard(conversation: ConversationEntity, onClick: () -> Unit) {
    val accent = hskColor(conversation.level)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Forum, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(conversation.title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                conversation.titleTranslation,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                maxLines = 1,
            )
        }
        Text("Speak →", style = MaterialTheme.typography.titleSmall, color = accent)
    }
}
