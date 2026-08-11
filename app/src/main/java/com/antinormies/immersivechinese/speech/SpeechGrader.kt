package com.antinormies.immersivechinese.speech

enum class VoiceMatch { PERFECT, CORRECT, ALMOST, WRONG, ERROR }

data class SpeechValidation(
    val match: VoiceMatch,
    val recognized: String,
    val recognizedPinyin: String,
)

/**
 * Grades what the user actually said against the target Hanzi/pinyin.
 * - PERFECT: Hanzi matches after normalizing.
 * - CORRECT: pinyin sequence matches (homophones accepted — the meaning is what matters).
 * - ALMOST: pinyin is close but not exact.
 * - WRONG: clearly different.
 * - ERROR: nothing intelligible was recognized.
 */
object SpeechGrader {

    fun validate(
        recognized: String,
        targetHanzi: String,
        targetPinyin: String,
        table: HanziPinyinTable,
    ): SpeechValidation {
        val rec = PinyinUtils.stripChars(PinyinUtils.normalizeHanzi(recognized), PinyinUtils.PARTICLES)
        val tgt = PinyinUtils.stripChars(PinyinUtils.normalizeHanzi(targetHanzi), PinyinUtils.PARTICLES)
        val recPinyinRaw = PinyinUtils.syllables(recognized).joinToString(" ")

        if (rec.isBlank()) {
            return SpeechValidation(VoiceMatch.ERROR, recognized, recPinyinRaw)
        }
        if (rec == tgt) {
            return SpeechValidation(VoiceMatch.PERFECT, recognized, recPinyinRaw)
        }

        val recSeq = table.toPinyinSequence(rec).joinToString(" ")
        val tgtSeq = PinyinUtils.syllables(targetPinyin).joinToString(" ")

        if (recSeq.isNotBlank() && tgtSeq.isNotBlank() && recSeq == tgtSeq) {
            return SpeechValidation(VoiceMatch.CORRECT, recognized, recSeq)
        }

        val sim = if (recSeq.isNotBlank() && tgtSeq.isNotBlank()) {
            PinyinUtils.similarity(recSeq, tgtSeq)
        } else {
            PinyinUtils.similarity(rec, tgt)
        }
        val match = when {
            sim >= 0.75f -> VoiceMatch.ALMOST
            else -> VoiceMatch.WRONG
        }
        return SpeechValidation(match, recognized, recSeq.ifBlank { recPinyinRaw })
    }
}
