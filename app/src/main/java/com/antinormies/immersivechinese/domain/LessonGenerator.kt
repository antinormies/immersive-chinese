package com.antinormies.immersivechinese.domain

import com.antinormies.immersivechinese.data.local.ConversationEntity
import com.antinormies.immersivechinese.data.local.ConversationLineEntity
import com.antinormies.immersivechinese.data.local.StoryEntity
import com.antinormies.immersivechinese.data.local.StoryQuizEntity
import com.antinormies.immersivechinese.data.local.StorySentenceEntity
import com.antinormies.immersivechinese.data.local.WordEntity
import kotlin.math.ceil
import kotlin.random.Random

object LessonGenerator {

    const val WORDS_PER_LESSON = 10

    /** How many lessons a level is split into so that every word is covered. */
    fun lessonsPerLevel(wordCount: Int): Int =
        maxOf(3, ceil(wordCount.toDouble() / WORDS_PER_LESSON).toInt())

    /**
     * Builds a varied lesson: per-word intros and drills, a tap-pairs block, two spoken
     * conversation lines and a story comprehension checkpoint.
     */
    fun buildLesson(
        level: Int,
        index: Int,
        title: String,
        words: List<WordEntity>,
        conversations: List<ConversationEntity>,
        linesByConversation: Map<String, List<ConversationLineEntity>>,
        stories: List<StoryEntity>,
        sentencesByStory: Map<String, List<StorySentenceEntity>>,
        quizzesByStory: Map<String, List<StoryQuizEntity>>,
        rng: Random = Random(level * 7919L + index * 104729L),
    ): Lesson {
        val chunks = words.chunked(WORDS_PER_LESSON)
        val chunk = chunks[index.coerceIn(0, chunks.lastIndex)]
        val pool = words.filter { it.id !in chunk.map { w -> w.id } }
        val exercises = mutableListOf<Exercise>()

        chunk.forEach { w ->
            exercises += Exercise.IntroWord(w.id, w)
            val distractors = pool.shuffled(rng).take(3).ifEmpty { words.filter { it.id != w.id }.shuffled(rng).take(3) }
            val meanings = (distractors.map { it.meaning } + w.meaning).shuffled(rng)
            exercises += Exercise.Choice(
                w.id,
                "What does “${w.hanzi}” mean?",
                meanings,
                meanings.indexOf(w.meaning)
            )
            if (rng.nextBoolean()) {
                val hanziOptions = (distractors.map { it.hanzi } + w.hanzi).shuffled(rng)
                exercises += Exercise.Choice(
                    w.id,
                    "Which character means “${w.meaning}”?",
                    hanziOptions,
                    hanziOptions.indexOf(w.hanzi)
                )
            }
            if (rng.nextFloat() < 0.45f) {
                val listenOptions = (distractors.map { it.hanzi } + w.hanzi).shuffled(rng)
                exercises += Exercise.ListenChoose(w.id, w.hanzi, listenOptions, listenOptions.indexOf(w.hanzi))
            }
            if (rng.nextFloat() < 0.6f) {
                exercises += Exercise.Speak(w.id, "Say this word", w.hanzi, w.pinyin, w.meaning)
            }
            if (w.example != null && w.exampleSegments.size >= 2) {
                val distractChips = pool.shuffled(rng).take(2).map { it.hanzi }
                val chips = (w.exampleSegments + distractChips).shuffled(rng)
                exercises += Exercise.BuildSentence(
                    w.id,
                    w.example,
                    w.examplePinyin ?: w.pinyin,
                    w.exampleTranslation ?: "",
                    chips
                )
            }
        }

        if (chunk.size >= 3) {
            exercises += Exercise.TapPairs(chunk.take(3))
        }

        if (conversations.isNotEmpty()) {
            val conv = conversations[index % conversations.size]
            linesByConversation[conv.id].orEmpty().take(2).forEach { line ->
                exercises += Exercise.Speak(
                    wordId = null,
                    prompt = "Say this line · ${conv.title}",
                    hanzi = line.hanzi,
                    pinyin = line.pinyin,
                    meaning = line.translation,
                    contextTitle = conv.title,
                )
            }
        }

        if (index >= 1 && stories.isNotEmpty()) {
            val story = stories[index % stories.size]
            val sentences = sentencesByStory[story.id].orEmpty()
            val quizzes = quizzesByStory[story.id].orEmpty()
            if (sentences.isNotEmpty() && quizzes.isNotEmpty()) {
                exercises += Exercise.StoryCheckpoint(
                    story.id,
                    story.title,
                    sentences.take(3),
                    quizzes.first()
                )
            }
        }

        return Lesson(
            id = "hsk${level}_lesson_${index + 1}",
            level = level,
            index = index,
            title = title,
            exercises = exercises,
            words = chunk,
        )
    }
}
