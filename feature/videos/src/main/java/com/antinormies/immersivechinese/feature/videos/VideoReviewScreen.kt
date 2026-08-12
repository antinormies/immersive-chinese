package com.antinormies.immersivechinese.feature.videos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.antinormies.immersivechinese.core.designsystem.Blue
import com.antinormies.immersivechinese.core.designsystem.DisabledGray
import com.antinormies.immersivechinese.core.designsystem.Ink
import com.antinormies.immersivechinese.core.designsystem.InkSoft
import com.antinormies.immersivechinese.core.designsystem.LevelBadge
import com.antinormies.immersivechinese.core.designsystem.hskColor
import com.antinormies.immersivechinese.core.designsystem.hskDarkColor
import com.antinormies.immersivechinese.core.model.HskLevel

@Composable
fun VideoReviewScreen(onOpenVideo: (ReviewVideo) -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        VideoReviewHeader()
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            HskLevel.entries.forEach { level ->
                val levelVideos = VideoCatalog.forLevel(level.level)
                if (levelVideos.isNotEmpty()) {
                    item(key = "video_header_${level.level}") {
                        VideoSectionHeader(level, levelVideos.size)
                    }
                    items(levelVideos, key = { it.youtubeId }) { video ->
                        VideoCard(video = video, onClick = { onOpenVideo(video) })
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoReviewHeader() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Blue),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Column {
            Text("Video Review", style = MaterialTheme.typography.headlineSmall, color = Ink)
            Text(
                "Watch curated HSK reviews from top Chinese-learning channels",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun VideoSectionHeader(level: HskLevel, count: Int) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LevelBadge(level.level, size = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(level.title, style = MaterialTheme.typography.headlineSmall, color = Ink)
            Text(level.subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
        Text(
            "$count video${if (count == 1) "" else "s"}",
            style = MaterialTheme.typography.labelMedium,
            color = hskDarkColor(level.level),
        )
    }
}

@Composable
private fun VideoCard(video: ReviewVideo, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            AsyncImage(
                model = "https://i.ytimg.com/vi/${video.youtubeId}/hqdefault.jpg",
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                placeholder = ColorPainter(DisabledGray),
                error = ColorPainter(hskColor(video.level).copy(alpha = 0.35f)),
            )
            Box(
                Modifier
                    .size(52.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp),
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    video.durationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontSize = 12.sp,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            video.title,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            "${video.channel} · ${video.durationLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
