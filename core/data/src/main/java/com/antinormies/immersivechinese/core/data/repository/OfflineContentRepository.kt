package com.antinormies.immersivechinese.core.data.repository

import android.content.Context
import com.antinormies.immersivechinese.core.common.HanziPinyinTable
import com.antinormies.immersivechinese.core.data.local.ContentDao
import com.antinormies.immersivechinese.core.data.local.toEntity
import com.antinormies.immersivechinese.core.data.local.toModel
import com.antinormies.immersivechinese.core.data.model.HskLevelContent
import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.ConversationLine
import com.antinormies.immersivechinese.core.model.HskLevel
import com.antinormies.immersivechinese.core.model.Lesson
import com.antinormies.immersivechinese.core.model.LessonGenerator
import com.antinormies.immersivechinese.core.model.Story
import com.antinormies.immersivechinese.core.model.StoryQuiz
import com.antinormies.immersivechinese.core.model.StorySentence
import com.antinormies.immersivechinese.core.model.Word
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineContentRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contentDao: ContentDao,
) : ContentRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private var pinyinTable: HanziPinyinTable? = null
    private val seedLock = Mutex()

    override suspend fun ensureSeeded() = seedLock.withLock {
        val allLevels = 1..HskLevel.MAX
        val missing = allLevels.filter { contentDao.wordsByLevel(it).isEmpty() }
        if (missing.isEmpty()) return
        val levels = allLevels.map { level ->
            withContext(Dispatchers.IO) {
                context.assets.open("content/hsk$level.json").bufferedReader().use {
                    json.decodeFromString<HskLevelContent>(it.readText())
                }
            }
        }
        if (missing.isNotEmpty()) {
            contentDao.clearWords()
            contentDao.clearConversations()
            contentDao.clearLines()
            contentDao.clearStories()
            contentDao.clearSentences()
            contentDao.clearQuizzes()
        }
        levels.forEach { c ->
            contentDao.insertWords(c.words.map { it.toEntity(c.level) })
            contentDao.insertConversations(c.conversations.map { it.toEntity(c.level) })
            contentDao.insertLines(
                c.conversations.flatMap { conv -> conv.lines.mapIndexed { i, line -> line.toEntity(conv.id, i) } },
            )
            contentDao.insertStories(c.stories.mapIndexed { i, s -> s.toEntity(c.level, i) })
            contentDao.insertSentences(
                c.stories.flatMap { s -> s.sentences.mapIndexed { i, sentence -> sentence.toEntity(s.id, i) } },
            )
            contentDao.insertQuizzes(
                c.stories.flatMap { s -> s.questions.mapIndexed { i, q -> q.toEntity(s.id, i) } },
            )
        }
        pinyinTable = null
    }

    override suspend fun wordsByLevel(level: Int): List<Word> = contentDao.wordsByLevel(level).map { it.toModel() }
    override suspend fun allWords(): List<Word> = contentDao.allWords().map { it.toModel() }
    override suspend fun conversationsByLevel(level: Int): List<Conversation> =
        contentDao.conversationsByLevel(level).map { it.toModel() }

    override suspend fun linesFor(conversationId: String): List<ConversationLine> =
        contentDao.linesForConversation(conversationId).map { it.toModel() }

    override suspend fun storiesByLevel(level: Int): List<Story> = contentDao.storiesByLevel(level).map { it.toModel() }
    override suspend fun sentencesFor(storyId: String): List<StorySentence> =
        contentDao.sentencesForStory(storyId).map { it.toModel() }

    override suspend fun quizzesFor(storyId: String): List<StoryQuiz> =
        contentDao.quizzesForStory(storyId).map { it.toModel() }

    override suspend fun lessonsForLevel(level: Int): List<Lesson> {
        ensureSeeded()
        val words = wordsByLevel(level)
        val conversations = conversationsByLevel(level)
        val linesByConv = conversations.associate { conv -> conv.id to linesFor(conv.id) }
        val stories = storiesByLevel(level)
        val sentencesByStory = stories.associate { s -> s.id to sentencesFor(s.id) }
        val quizzesByStory = stories.associate { s -> s.id to quizzesFor(s.id) }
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

    override suspend fun lessonFor(level: Int, index: Int): Lesson? = lessonsForLevel(level).getOrNull(index)

    private suspend fun levelNames(level: Int): List<String> =
        withContext(Dispatchers.IO) {
            context.assets.open("content/hsk$level.json").bufferedReader().use {
                json.decodeFromString<HskLevelContent>(it.readText()).lessonNames
            }
        }

    override suspend fun pinyinTable(): HanziPinyinTable {
        pinyinTable?.let { return it }
        ensureSeeded()
        val table = HanziPinyinTable()
        allWords().forEach { table.add(it.hanzi, it.pinyin) }
        allWords().forEach { w -> w.example?.let { ex -> table.add(ex, w.examplePinyin ?: w.pinyin) } }
        (1..HskLevel.MAX).forEach { l ->
            conversationsByLevel(l).forEach { conv -> linesFor(conv.id).forEach { line -> table.add(line.hanzi, line.pinyin) } }
        }
        (1..HskLevel.MAX).forEach { l ->
            storiesByLevel(l).forEach { story -> sentencesFor(story.id).forEach { s -> table.add(s.hanzi, s.pinyin) } }
        }
        pinyinTable = table
        return table
    }
}
