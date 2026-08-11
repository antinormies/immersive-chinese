package com.antinormies.immersivechinese.data.repository

import android.content.Context
import com.antinormies.immersivechinese.data.local.ConversationEntity
import com.antinormies.immersivechinese.data.local.ConversationLineEntity
import com.antinormies.immersivechinese.data.local.ContentDao
import com.antinormies.immersivechinese.data.local.StoryEntity
import com.antinormies.immersivechinese.data.local.StoryQuizEntity
import com.antinormies.immersivechinese.data.local.StorySentenceEntity
import com.antinormies.immersivechinese.data.local.WordEntity
import com.antinormies.immersivechinese.data.local.toEntity
import com.antinormies.immersivechinese.data.model.HskLevelContent
import com.antinormies.immersivechinese.domain.Lesson
import com.antinormies.immersivechinese.domain.LessonGenerator
import com.antinormies.immersivechinese.speech.HanziPinyinTable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class ContentRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contentDao: ContentDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var seeded = false

    private var pinyinTable: HanziPinyinTable? = null

    suspend fun ensureSeeded() {
        if (seeded) return
        if (contentDao.wordCount() > 0) {
            seeded = true
            return
        }
        val assets = context.assets
        val levels = (1..MAX_LEVEL).map { level ->
            assets.open("content/hsk$level.json").bufferedReader().use {
                json.decodeFromString<HskLevelContent>(it.readText())
            }
        }

        contentDao.clearWords()
        contentDao.clearConversations()
        contentDao.clearLines()
        contentDao.clearStories()
        contentDao.clearSentences()
        contentDao.clearQuizzes()

        levels.forEach { c ->
            contentDao.insertWords(c.words.map { w -> w.toEntity(c.level) })
            contentDao.insertConversations(c.conversations.map { conv -> conv.toEntity(c.level) })
            contentDao.insertLines(c.conversations.flatMap { conv ->
                conv.lines.mapIndexed { i, line ->
                    line.toEntity(conv.id, i)
                }
            })
            contentDao.insertStories(c.stories.map { s -> s.toEntity(c.level, c.stories.indexOf(s)) })
            contentDao.insertSentences(c.stories.flatMap { s ->
                s.sentences.mapIndexed { i, sentence ->
                    sentence.toEntity(s.id, i)
                }
            })
            contentDao.insertQuizzes(c.stories.flatMap { s ->
                s.questions.mapIndexed { i, q ->
                    q.toEntity(s.id, i)
                }
            })
        }
        seeded = true
        pinyinTable = null
    }

    suspend fun wordsByLevel(level: Int): List<WordEntity> = contentDao.wordsByLevel(level)
    suspend fun allWords(): List<WordEntity> = contentDao.allWords()
    suspend fun conversationsByLevel(level: Int): List<ConversationEntity> = contentDao.conversationsByLevel(level)
    suspend fun linesFor(conversationId: String): List<ConversationLineEntity> =
        contentDao.linesForConversation(conversationId)
    suspend fun storiesByLevel(level: Int): List<StoryEntity> = contentDao.storiesByLevel(level)
    suspend fun sentencesFor(storyId: String): List<StorySentenceEntity> = contentDao.sentencesForStory(storyId)
    suspend fun quizzesFor(storyId: String): List<StoryQuizEntity> = contentDao.quizzesForStory(storyId)

    suspend fun lessonsForLevel(level: Int): List<Lesson> {
        ensureSeeded()
        val words = contentDao.wordsByLevel(level)
        val conversations = contentDao.conversationsByLevel(level)
        val linesByConv = conversations.associate { conv -> conv.id to contentDao.linesForConversation(conv.id) }
        val stories = contentDao.storiesByLevel(level)
        val sentencesByStory = stories.associate { s -> s.id to contentDao.sentencesForStory(s.id) }
        val quizzesByStory = stories.associate { s -> s.id to contentDao.quizzesForStory(s.id) }
        val names = levelNames(level)
        val count = LessonGenerator.lessonsPerLevel(words.size)
        return (0 until count).map { i ->
            LessonGenerator.buildLesson(
                level = level,
                index = i,
                title = names.getOrElse(i) { "Practice ${i + 1}" },
                words = words,
                conversations = conversations,
                linesByConversation = linesByConv,
                stories = stories,
                sentencesByStory = sentencesByStory,
                quizzesByStory = quizzesByStory,
            )
        }
    }

    suspend fun lessonFor(level: Int, lessonIndex: Int): Lesson? =
        lessonsForLevel(level).getOrNull(lessonIndex)

    private suspend fun levelNames(level: Int): List<String> {
        val stream = context.assets.open("content/hsk$level.json")
        val text = stream.bufferedReader().use { it.readText() }
        return json.decodeFromString<HskLevelContent>(text).lessonNames
    }

    /** A lookup table of every Hanzi used in the curriculum → its pinyin. */
    suspend fun pinyinTable(): HanziPinyinTable {
        pinyinTable?.let { return it }
        ensureSeeded()
        val table = HanziPinyinTable()
        contentDao.allWords().forEach { table.add(it.hanzi, it.pinyin) }
        contentDao.allWords().forEach { w ->
            w.example?.let { ex -> table.add(ex, w.examplePinyin ?: w.pinyin) }
        }
        (1..MAX_LEVEL).forEach { l ->
            contentDao.conversationsByLevel(l).forEach { conv ->
                contentDao.linesForConversation(conv.id).forEach { line -> table.add(line.hanzi, line.pinyin) }
            }
        }
        (1..MAX_LEVEL).forEach { l ->
            contentDao.storiesByLevel(l).forEach { story ->
                contentDao.sentencesForStory(story.id).forEach { s -> table.add(s.hanzi, s.pinyin) }
            }
        }
        pinyinTable = table
        return table
    }
}

private const val MAX_LEVEL = 5
