package com.antinormies.immersivechinese.core.common

object PinyinUtils {

    private val TONE_MAP = mapOf(
        'ā' to 'a', 'á' to 'a', 'ǎ' to 'a', 'à' to 'a',
        'ē' to 'e', 'é' to 'e', 'ě' to 'e', 'è' to 'e',
        'ī' to 'i', 'í' to 'i', 'ǐ' to 'i', 'ì' to 'i',
        'ō' to 'o', 'ó' to 'o', 'ǒ' to 'o', 'ò' to 'o',
        'ū' to 'u', 'ú' to 'u', 'ǔ' to 'u', 'ù' to 'u',
        'ǖ' to 'ü', 'ǘ' to 'ü', 'ǚ' to 'ü', 'ǜ' to 'ü',
        'ü' to 'ü', 'ń' to 'n', 'ň' to 'n', 'ǹ' to 'n',
    )

    val PARTICLES = setOf('的', '了', '吗', '呢', '啊', '吧', '呀', '嘛', '哟', '哦', '嗯')

    fun isCjk(c: Char): Boolean =
        c in '\u4E00'..'\u9FFF' || c in '\u3400'..'\u4DBF' || c in '\uF900'..'\uFAFF'

    fun stripTones(pinyin: String): String =
        pinyin.map { TONE_MAP[it] ?: it }.joinToString("")

    fun syllables(pinyin: String): List<String> =
        stripTones(pinyin).split(' ', ',', '，').filter { it.isNotBlank() }

    fun normalizeHanzi(text: String): String = text.filter { isCjk(it) }

    fun stripChars(text: String, chars: Set<Char>): String = text.filter { it !in chars }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
            }
        }
        return dp[a.length][b.length]
    }

    fun similarity(a: String, b: String): Float {
        if (a.isEmpty() && b.isEmpty()) return 1f
        if (a.isEmpty() || b.isEmpty()) return 0f
        return 1f - levenshtein(a, b).toFloat() / maxOf(a.length, b.length)
    }
}

class HanziPinyinTable {
    private val charToPinyin = HashMap<Char, String>()

    fun add(hanzi: String, pinyin: String) {
        val chars = hanzi.filter { PinyinUtils.isCjk(it) }
        val syls = PinyinUtils.syllables(pinyin)
        if (chars.isEmpty() || syls.isEmpty()) return
        if (chars.length == syls.size) {
            chars.forEachIndexed { i, c -> charToPinyin.putIfAbsent(c, syls[i]) }
        } else {
            charToPinyin.putIfAbsent(chars[0], syls.joinToString(" "))
        }
    }

    fun pinyinOf(c: Char): String? = charToPinyin[c]

    fun asMap(): Map<Char, String> = HashMap(charToPinyin)

    fun toPinyinSequence(hanzi: String): List<String> =
        hanzi.filter { PinyinUtils.isCjk(it) }.mapNotNull { charToPinyin[it] }
}
