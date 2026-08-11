package com.antinormies.immersivechinese.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.antinormies.immersivechinese.ui.theme.Amber
import com.antinormies.immersivechinese.ui.theme.Blue
import com.antinormies.immersivechinese.ui.theme.Green
import com.antinormies.immersivechinese.ui.theme.Pink
import com.antinormies.immersivechinese.ui.theme.Purple
import com.antinormies.immersivechinese.ui.theme.Red
import kotlin.math.sin
import kotlin.random.Random

private val CONFETTI_COLORS = listOf(Green, Blue, Purple, Amber, Red, Pink)

/** Full-screen falling confetti. Show for a moment after correct answers/lesson completion. */
@Composable
fun ConfettiOverlay(visible: Boolean, modifier: Modifier = Modifier) {
    if (!visible) return
    val colors = rememberConfettiColors()
    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1400, easing = LinearEasing)),
        label = "confettiProgress",
    )
    BoxWithConstraints(modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth
        val heightPx = constraints.maxHeight
        Canvas(Modifier.fillMaxSize()) {
            colors.forEachIndexed { i, c ->
                val seed = i * 31L
                val rnd = Random(seed)
                val x = rnd.nextFloat() * widthPx
                val speed = 0.6f + rnd.nextFloat() * 0.9f
                val delay = rnd.nextFloat()
                val t = (progress * speed + delay) % 1f
                val y = t * heightPx * 1.3f - 40f
                val wobble = sin((t * 6.28f * (1f + rnd.nextFloat() * 2f)) + delay * 12f) * 60f
                val size = 8f + rnd.nextFloat() * 8f
                val rotation = t * 720f + rnd.nextFloat() * 360f
                rotate(rotation, Offset(x + wobble, y)) {
                    drawRect(
                        color = c,
                        topLeft = Offset(x + wobble - size / 2, y - size / 4),
                        size = Size(size, size * 0.6f),
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberConfettiColors(): List<Color> {
    val rnd = Random(42)
    return List(36) { CONFETTI_COLORS[rnd.nextInt(CONFETTI_COLORS.size)] }
}
