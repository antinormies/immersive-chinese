package com.antinormies.immersivechinese.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antinormies.immersivechinese.ui.theme.Amber
import com.antinormies.immersivechinese.ui.theme.AmberDark
import com.antinormies.immersivechinese.ui.theme.DisabledGray
import com.antinormies.immersivechinese.ui.theme.DisabledGrayDark
import com.antinormies.immersivechinese.ui.theme.DisabledGrayText
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.GreenDark
import com.antinormies.immersivechinese.ui.theme.Ink
import com.antinormies.immersivechinese.ui.theme.InkSoft
import com.antinormies.immersivechinese.ui.theme.Red
import com.antinormies.immersivechinese.ui.theme.RedDark
import com.antinormies.immersivechinese.ui.theme.hskColor

/** Duolingo-style chunky button with a 3D press effect. */
@Composable
fun DuoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Green,
    darkColor: Color = GreenDark,
    height: Dp = 54.dp,
    fontSize: TextUnit = 17.sp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shadow = 6.dp
    Box(modifier.fillMaxWidth().height(height + shadow)) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(top = shadow)
                .clip(RoundedCornerShape(16.dp))
                .background(if (enabled) darkColor else DisabledGrayDark)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(16.dp))
                .background(if (enabled) color else DisabledGray)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                )
                .graphicsLayer {
                    translationY = if (pressed && enabled) shadow.toPx() else 0f
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text,
                color = if (enabled) Color.White else DisabledGrayText,
                fontSize = fontSize,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Small pill showing an icon + value (streak, XP, hearts). */
@Composable
fun Pill(
    icon: ImageVector,
    value: String,
    modifier: Modifier = Modifier,
    tint: Color = Amber,
    contentColor: Color = Ink,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = contentColor)
    }
}

@Composable
fun StreakPill(streak: Int, modifier: Modifier = Modifier) {
    Pill(Icons.Rounded.LocalFireDepartment, "$streak", modifier, tint = Amber)
}

@Composable
fun XpPill(xp: Int, modifier: Modifier = Modifier) {
    Pill(Icons.Rounded.LocalFireDepartment, "$xp XP", modifier, tint = Amber)
}

@Composable
fun HeartsRow(hearts: Int, unlimited: Boolean = false, modifier: Modifier = Modifier) {
    if (unlimited) {
        Pill(Icons.Rounded.Favorite, "∞", modifier, tint = Red)
    } else {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(5) { i ->
                val filled = i < hearts
                val scale by animateFloatAsState(
                    targetValue = if (filled && i == hearts - 1) 1f else 1f,
                    animationSpec = spring(dampingRatio = 0.4f),
                    label = "heart"
                )
                Icon(
                    Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = if (filled) Red else DisabledGray,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { this.scaleX = scale; this.scaleY = scale },
                )
            }
        }
    }
}

/** Rounded square badge with the HSK level number, colored by level. */
@Composable
fun LevelBadge(level: Int, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(hskColor(level)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$level",
            color = Color.White,
            fontSize = 14.sp,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

/** Big "check" style floating button used at the bottom of lessons. */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Green,
    darkColor: Color = GreenDark,
    size: Dp = 64.dp,
    contentDescription: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shadow = 5.dp
    Box(modifier.size(size + shadow), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(size)
                .align(Alignment.BottomCenter)
                .padding(top = shadow)
                .clip(CircleShape)
                .background(if (enabled) darkColor else DisabledGrayDark)
        )
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(if (enabled) color else DisabledGray)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
                .graphicsLayer { translationY = if (pressed && enabled) shadow.toPx() else 0f },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(size * 0.5f),
            )
        }
    }
}

@Composable
fun FeedbackBanner(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = InkSoft) {
    Text(
        text,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        style = MaterialTheme.typography.labelSmall,
        color = color,
    )
}
