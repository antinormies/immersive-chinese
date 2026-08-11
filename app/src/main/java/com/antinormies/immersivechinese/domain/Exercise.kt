package com.antinormies.immersivechinese.domain

import com.antinormies.immersivechinese.data.local.StoryQuizEntity
import com.antinormies.immersivechinese.data.local.StorySentenceEntity
import com.antinormies.immersivechinese.data.local.WordEntity

sealed interface Exercise {
    val id: String
    val xp: Int

    /** Flashcard introduction for a new word. Tap to reveal meaning, then continue. */
    data class IntroWord(
        val wordId: String,
        val word: WordEntity,
        override val xp: Int = 5,
    ) : Exercise {
        override val id get() = "intro_$wordId"
    }

    /** Multiple choice — pick the correct option among four chips. */
    data class Choice(
        val wordId: String,
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
        override val xp: Int = 10,
    ) : Exercise {
        override val id get() = "choice_$wordId"
    }

    /** Listen to the TTS audio and pick the matching Hanzi. */
    data class ListenChoose(
        val wordId: String,
        val spokenHanzi: String,
        val options: List<String>,
        val correctIndex: Int,
        override val xp: Int = 10,
    ) : Exercise {
        override val id get() = "listen_$wordId"
    }

    /** Match Hanzi tiles to their English meanings. */
    data class TapPairs(
        val words: List<WordEntity>,
        override val xp: Int = 10,
    ) : Exercise {
        override val id get() = "pairs_${words.joinToString("-") { it.id }}"
    }

    /** Speak a word, phrase or conversation line out loud. */
    data class Speak(
        val wordId: String?,
        val prompt: String,
        val hanzi: String,
        val pinyin: String,
        val meaning: String,
        val contextTitle: String? = null,
        override val xp: Int = 15,
    ) : Exercise {
        override val id get() = "speak_${wordId ?: "line"}_$hanzi"
    }

    /** Build a sentence from word chips (Duolingo-style word bank). */
    data class BuildSentence(
        val wordId: String,
        val target: String,
        val targetPinyin: String,
        val targetTranslation: String,
        val chips: List<String>,
        override val xp: Int = 15,
    ) : Exercise {
        override val id get() = "build_$wordId"
    }

    /** Read a short story passage, then answer one comprehension question. */
    data class StoryCheckpoint(
        val storyId: String,
        val storyTitle: String,
        val passage: List<StorySentenceEntity>,
        val question: StoryQuizEntity,
        override val xp: Int = 10,
    ) : Exercise {
        override val id get() = "checkpoint_$storyId"
    }
}

data class Lesson(
    val id: String,
    val level: Int,
    val index: Int,
    val title: String,
    val exercises: List<Exercise>,
    val words: List<WordEntity>,
)
