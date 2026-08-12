package com.antinormies.immersivechinese.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WritePad(
    guide: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    inkColor: Color = Ink,
) {
    var paths by remember { mutableStateOf(emptyList<Path>()) }
    var current by remember { mutableStateOf<Path?>(null) }

    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(2.dp, DisabledGray, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                guide,
                fontSize = 120.sp,
                color = Ink.copy(alpha = 0.10f),
                textAlign = TextAlign.Center,
            )
            Canvas(
                Modifier
                    .fillMaxSize()
                    .pointerInput(enabled) {
                        if (!enabled) return@pointerInput
                        detectDragGestures(
                            onDragStart = { offset -> current = Path().apply { moveTo(offset.x, offset.y) } },
                            onDrag = { change, _ ->
                                current = Path().apply {
                                    current?.let { addPath(it) }
                                    lineTo(change.position.x, change.position.y)
                                }
                            },
                            onDragEnd = {
                                current?.let { paths = paths + it }
                                current = null
                            },
                        )
                    },
            ) {
                val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                paths.forEach { drawPath(it, color = inkColor, style = stroke) }
                current?.let { drawPath(it, color = inkColor, style = stroke) }
            }
        }
        if (enabled) {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Undo",
                    style = MaterialTheme.typography.labelLarge,
                    color = Blue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = paths.isNotEmpty()) { paths = paths.dropLast(1); current = null }
                        .padding(6.dp),
                )
                Text(
                    "Clear",
                    style = MaterialTheme.typography.labelLarge,
                    color = Red,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { paths = emptyList(); current = null }
                        .padding(6.dp),
                )
            }
        }
    }
}
