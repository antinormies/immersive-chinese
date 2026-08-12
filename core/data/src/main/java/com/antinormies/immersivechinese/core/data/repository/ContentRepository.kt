package com.antinormies.immersivechinese.core.data.repository

import com.antinormies.immersivechinese.core.common.HanziPinyinTable
import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.ConversationLine
import com.antinormies.immersivechinese.core.model.Lesson
import com.antinormies.immersivechinese.core.model.Story
import com.antinormies.immersivechinese.core.model.StoryQuiz
import com.antinormies.immersivechinese.core.model.StorySentence
import com.antinormies.immersivechinese.core.model.Word

interface ContentRepository {
    suspend fun ensureSeeded()
    suspend fun wordsByLevel(level: Int): List<Word>
    suspend fun allWords(): List<Word>
    suspend fun conversationsByLevel(level: Int): List<Conversation>
    suspend fun linesFor(conversationId: String): List<ConversationLine>
    suspend fun storiesByLevel(level: Int): List<Story>
    suspend fun sentencesFor(storyId: String): List<StorySentence>
    suspend fun quizzesFor(storyId: String): List<StoryQuiz>
    suspend fun lessonsForLevel(level: Int): List<Lesson>
    suspend fun lessonFor(level: Int, index: Int): Lesson?
    suspend fun pinyinTable(): HanziPinyinTable
}
