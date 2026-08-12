package com.antinormies.immersivechinese.core.common

import com.antinormies.immersivechinese.core.model.Word

data class HanziSegment(
    val text: String,
    val tappable: Boolean,
)

data class HanziInfo(
    val hanzi: String,
    val pinyin: String,
    val meaning: String? = null,
)

object HanziSegmenter {

    fun segment(text: String, dictionary: Set<String>): List<HanziSegment> {
        val maxLen = (dictionary.maxOfOrNull { it.length } ?: 1).coerceAtLeast(1)
        val out = mutableListOf<HanziSegment>()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (!PinyinUtils.isCjk(c)) {
                var j = i + 1
                while (j < text.length && !PinyinUtils.isCjk(text[j])) j++
                out += HanziSegment(text.substring(i, j), tappable = false)
                i = j
                continue
            }
            var matched = false
            val max = minOf(maxLen, text.length - i)
            for (len in max downTo 1) {
                val candidate = text.substring(i, i + len)
                if (candidate in dictionary) {
                    out += HanziSegment(candidate, tappable = true)
                    i += len
                    matched = true
                    break
                }
            }
            if (!matched) {
                out += HanziSegment(c.toString(), tappable = true)
                i++
            }
        }
        return out
    }
}

fun buildHanziLookup(words: List<Word>, table: HanziPinyinTable): Map<String, HanziInfo> {
    val map = HashMap<String, HanziInfo>()
    words.forEach { map[it.hanzi] = HanziInfo(it.hanzi, it.pinyin, it.meaning) }
    val containers = HashMap<Char, Word>()
    words.forEach { w ->
        w.hanzi.forEach { c ->
            if (c.toString() !in map && c !in containers) containers[c] = w
        }
    }
    table.asMap().forEach { (c, pinyin) ->
        val key = c.toString()
        if (key !in map) {
            val context = containers[c]
            val meaning = if (context != null) "Part of ${context.hanzi} · ${context.meaning}" else null
            map[key] = HanziInfo(key, pinyin.substringBefore(' '), meaning)
        }
    }
    return map
}
