package com.antinormies.immersivechinese.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.antinormies.immersivechinese.core.common.HanziInfo
import com.antinormies.immersivechinese.core.common.HanziSegment

@Composable
fun TapToLearnText(
    text: String,
    segments: List<HanziSegment>,
    onSpeak: (String) -> Unit,
    onExplain: (String) -> HanziInfo?,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 19.sp,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    var explained by remember { mutableStateOf<HanziInfo?>(null) }

    val annotated = remember(text, segments) {
        buildAnnotatedString {
            segments.forEach { seg ->
                if (seg.tappable) {
                    withStyle(SpanStyle(color = Ink, textDecoration = TextDecoration.Underline)) {
                        append(seg.text)
                    }
                } else {
                    withStyle(SpanStyle(color = InkSoft)) {
                        append(seg.text)
                    }
                }
            }
        }
    }

    ClickableText(
        text = annotated,
        style = textStyle.copy(fontSize = fontSize),
        onClick = { offset ->
            val target = offset.coerceAtMost((text.length - 1).coerceAtLeast(0))
            var cursor = 0
            for (seg in segments) {
                val end = cursor + seg.text.length
                if (target in cursor until end) {
                    if (seg.tappable) {
                        onSpeak(seg.text)
                        onExplain(seg.text)?.let { explained = it }
                    }
                    break
                }
                cursor = end
            }
        },
        modifier = modifier,
    )

    explained?.let { info ->
        Dialog(onDismissRequest = { explained = null }) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        info.hanzi,
                        fontSize = 52.sp,
                        color = Ink,
                        style = MaterialTheme.typography.displayMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        info.pinyin.ifBlank { "—" },
                        fontSize = 20.sp,
                        color = Blue,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        info.meaning ?: "Not in the word list yet",
                        fontSize = 16.sp,
                        color = InkSoft,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SpeakerButton(onClick = { onSpeak(info.hanzi) })
                        DuoButton(
                            text = "Got it",
                            onClick = { explained = null },
                            modifier = Modifier.width(150.dp),
                            height = 46.dp,
                        )
                    }
                }
            }
        }
    }
}
