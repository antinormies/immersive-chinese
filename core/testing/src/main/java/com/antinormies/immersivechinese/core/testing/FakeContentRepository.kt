package com.antinormies.immersivechinese.core.testing

import com.antinormies.immersivechinese.core.common.HanziPinyinTable
import com.antinormies.immersivechinese.core.data.repository.ContentRepository
import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.ConversationLine
import com.antinormies.immersivechinese.core.model.Lesson
import com.antinormies.immersivechinese.core.model.Story
import com.antinormies.immersivechinese.core.model.StoryQuiz
import com.antinormies.immersivechinese.core.model.StorySentence
import com.antinormies.immersivechinese.core.model.Word

class FakeContentRepository : ContentRepository {
    override suspend fun ensureSeeded() {}
    override suspend fun wordsByLevel(level: Int): List<Word> = emptyList()
    override suspend fun allWords(): List<Word> = emptyList()
    override suspend fun conversationsByLevel(level: Int): List<Conversation> = emptyList()
    override suspend fun linesFor(conversationId: String): List<ConversationLine> = emptyList()
    override suspend fun storiesByLevel(level: Int): List<Story> = emptyList()
    override suspend fun sentencesFor(storyId: String): List<StorySentence> = emptyList()
    override suspend fun quizzesFor(storyId: String): List<StoryQuiz> = emptyList()
    override suspend fun lessonsForLevel(level: Int): List<Lesson> = emptyList()
    override suspend fun lessonFor(level: Int, index: Int): Lesson? = null
    override suspend fun pinyinTable(): HanziPinyinTable = HanziPinyinTable()
}
