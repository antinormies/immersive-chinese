package com.antinormies.immersivechinese.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antinormies.immersivechinese.ui.theme.Blue
import com.antinormies.immersivechinese.ui.theme.BlueBorder
import com.antinormies.immersivechinese.ui.theme.DisabledGray
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.GreenBorder
import com.antinormies.immersivechinese.ui.theme.GreenDark
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.Red
import com.antinormies.immersivechinese.ui.theme.RedBorder

/** Thin lesson progress bar. */
@Composable
fun LessonProgressBar(fraction: Float, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(fraction, animationSpec = spring(dampingRatio = 0.7f), label = "progress")
    Box(
        modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(50))
            .background(DisabledGray)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated.coerceIn(0.02f, 1f))
                .clip(RoundedCornerShape(50))
                .background(Green)
        )
    }
}

/** Large Hanzi with optional pinyin, meaning and a speaker button. */
@Composable
fun HanziDisplay(
    hanzi: String,
    pinyin: String? = null,
    meaning: String? = null,
    modifier: Modifier = Modifier,
    hanziSize: TextUnit = 56.sp,
    onSpeak: (() -> Unit)? = null,
    meaningVisible: Boolean = true,
) {
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            hanzi,
            fontSize = hanziSize,
            style = MaterialTheme.typography.displayMedium,
            color = Ink,
            textAlign = TextAlign.Center,
        )
        if (pinyin != null) {
            Text(
                pinyin,
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleMedium,
                color = Blue,
                textAlign = TextAlign.Center,
            )
        }
        if (meaning != null && meaningVisible) {
            Text(
                meaning,
                fontSize = 15.sp,
                style = MaterialTheme.typography.bodyLarge,
                color = InkSoft,
                textAlign = TextAlign.Center,
            )
        }
        if (onSpeak != null) {
            SpeakerButton(onSpeak)
        }
    }
}

@Composable
fun SpeakerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = GreenDark,
    size: Dp = 44.dp,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Green.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.VolumeUp, contentDescription = "Play", tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}

enum class OptionState { IDLE, SELECTED, CORRECT, WRONG, DIM }

@Composable
fun OptionChip(
    text: String,
    state: OptionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val borderColor = when (state) {
        OptionState.IDLE -> DisabledGray
        OptionState.SELECTED -> BlueBorder
        OptionState.CORRECT -> GreenBorder
        OptionState.WRONG -> RedBorder
        OptionState.DIM -> DisabledGray
    }
    val bg = when (state) {
        OptionState.IDLE -> Color.White
        OptionState.SELECTED -> Blue.copy(alpha = 0.10f)
        OptionState.CORRECT -> Green.copy(alpha = 0.16f)
        OptionState.WRONG -> Red.copy(alpha = 0.12f)
        OptionState.DIM -> Color(0xFFF2F2F2)
    }
    val textColor = when (state) {
        OptionState.DIM -> InkSoft
        else -> Ink
    }
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(2.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = textColor)
    }
}

/** Tile used in tap-pairs matching (Hanzi on left, meanings on right). */
@Composable
fun PairTile(
    text: String,
    matched: Boolean,
    selected: Boolean,
    shakeTick: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    big: Boolean = false,
) {
    var shake by remember { mutableStateOf(false) }
    LaunchedEffect(shakeTick) {
        if (shakeTick > 0) {
            shake = true
            kotlinx.coroutines.delay(350)
            shake = false
        }
    }
    val bg by animateColorAsState(
        when {
            matched -> Green.copy(alpha = 0.18f)
            selected -> Blue.copy(alpha = 0.10f)
            else -> Color.White
        },
        label = "tileBg"
    )
    val border by animateColorAsState(
        when {
            matched -> GreenBorder
            selected -> BlueBorder
            else -> DisabledGray
        },
        label = "tileBorder"
    )
    val scale by animateFloatAsState(if (shake) 0.94f else 1f, label = "shake")
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(2.dp, border, RoundedCornerShape(14.dp))
            .clickable(enabled = !matched, onClick = onClick)
            .scale(scale)
            .padding(vertical = if (big) 22.dp else 14.dp, horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = if (big) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
            color = if (matched) GreenDark else Ink,
            textAlign = TextAlign.Center,
        )
    }
}

/** Round mic button with a pulsing halo while listening. */
@Composable
fun MicButton(
    listening: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
) {
    val pulse by animateFloatAsState(if (listening) 1f else 0f, label = "micPulse")
    Box(modifier.size(size * 2.2f), contentAlignment = Alignment.Center) {
        if (listening) {
            // expanding pulse rings
            Box(
                Modifier
                    .size(size * (1.3f + pulse * 0.5f))
                    .clip(CircleShape)
                    .background(Red.copy(alpha = (0.25f - pulse * 0.15f).coerceAtLeast(0.05f)))
            )
            Box(
                Modifier
                    .size(size * (1.15f + pulse * 0.35f))
                    .clip(CircleShape)
                    .background(Red.copy(alpha = (0.35f - pulse * 0.2f).coerceAtLeast(0.08f)))
            )
        }
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(if (listening) Red else Green)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Mic,
                contentDescription = "Speak",
                tint = Color.White,
                modifier = Modifier.size(size * 0.45f),
            )
        }
    }
}

/** Sentence chip used in build-the-sentence exercises. */
@Composable
fun SentenceChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = true,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) Color.White else DisabledGray)
            .border(2.dp, if (active) DisabledGray else DisabledGray, RoundedCornerShape(12.dp))
            .clickable(enabled = active, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = Ink)
    }
}
