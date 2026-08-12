package com.antinormies.immersivechinese.core.model

sealed interface Exercise {
    val id: String
    val xp: Int

    data class IntroWord(
        val wordId: String,
        val word: Word,
        override val xp: Int = 5,
    ) : Exercise {
        override val id get() = "intro_$wordId"
    }

    data class Choice(
        val wordId: String,
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
        override val xp: Int = 10,
    ) : Exercise {
        override val id get() = "choice_$wordId"
    }

    data class ListenChoose(
        val wordId: String,
        val spokenHanzi: String,
        val options: List<String>,
        val correctIndex: Int,
        override val xp: Int = 10,
    ) : Exercise {
        override val id get() = "listen_$wordId"
    }

    data class TapPairs(
        val words: List<Word>,
        override val xp: Int = 10,
    ) : Exercise {
        override val id get() = "pairs_${words.joinToString("-") { it.id }}"
    }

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

    data class WriteCharacter(
        val wordId: String,
        val hanzi: String,
        val pinyin: String,
        val meaning: String,
        override val xp: Int = 15,
    ) : Exercise {
        override val id get() = "write_$wordId"
    }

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

    data class StoryCheckpoint(
        val storyId: String,
        val storyTitle: String,
        val passage: List<StorySentence>,
        val question: StoryQuiz,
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
    val words: List<Word>,
)
