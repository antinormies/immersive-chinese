package com.antinormies.immersivechinese.core.domain.usecase

import com.antinormies.immersivechinese.core.common.HanziPinyinTable
import com.antinormies.immersivechinese.core.data.repository.ContentRepository
import com.antinormies.immersivechinese.core.model.Conversation
import com.antinormies.immersivechinese.core.model.HskLevel
import com.antinormies.immersivechinese.core.model.Lesson
import com.antinormies.immersivechinese.core.model.Story
import com.antinormies.immersivechinese.core.model.Word
import com.antinormies.immersivechinese.core.domain.ConversationContent
import com.antinormies.immersivechinese.core.domain.StoryContent
import javax.inject.Inject

class SeedContentIfNeededUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke() = repository.ensureSeeded()
}

class GetLessonsForLevelUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(level: Int): List<Lesson> = repository.lessonsForLevel(level)
}

class GetLessonUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(level: Int, index: Int): Lesson? = repository.lessonFor(level, index)
}

class GetPinyinTableUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): HanziPinyinTable = repository.pinyinTable()
}

class GetAllWordsUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): List<Word> = repository.allWords()
}

class GetStoriesUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): List<Pair<HskLevel, List<Story>>> =
        HskLevel.entries.mapNotNull { level ->
            val list = repository.storiesByLevel(level.level)
            if (list.isEmpty()) null else level to list
        }
}

class GetConversationsUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): List<Pair<HskLevel, List<Conversation>>> =
        HskLevel.entries.mapNotNull { level ->
            val list = repository.conversationsByLevel(level.level)
            if (list.isEmpty()) null else level to list
        }
}

class GetStoryUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(storyId: String): StoryContent? {
        val story = HskLevel.entries.firstNotNullOfOrNull { level ->
            repository.storiesByLevel(level.level).firstOrNull { it.id == storyId }
        } ?: return null
        return StoryContent(story, repository.sentencesFor(storyId), repository.quizzesFor(storyId))
    }
}

class GetConversationUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(conversationId: String): ConversationContent? {
        val conversation = HskLevel.entries.firstNotNullOfOrNull { level ->
            repository.conversationsByLevel(level.level).firstOrNull { it.id == conversationId }
        } ?: return null
        return ConversationContent(conversation, repository.linesFor(conversationId))
    }
}
