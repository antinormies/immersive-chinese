package com.antinormies.immersivechinese.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {

    @Query("SELECT COUNT(*) FROM words")
    suspend fun wordCount(): Int

    @Query("SELECT * FROM words ORDER BY id")
    suspend fun allWords(): List<WordEntity>

    @Query("SELECT * FROM words WHERE level = :level ORDER BY id")
    suspend fun wordsByLevel(level: Int): List<WordEntity>

    @Query("SELECT * FROM words WHERE id IN (:ids)")
    suspend fun wordsByIds(ids: List<String>): List<WordEntity>

    @Query("SELECT * FROM conversations WHERE level = :level ORDER BY id")
    suspend fun conversationsByLevel(level: Int): List<ConversationEntity>

    @Query("SELECT * FROM conversation_lines WHERE conversationId = :conversationId ORDER BY `order`")
    suspend fun linesForConversation(conversationId: String): List<ConversationLineEntity>

    @Query("SELECT * FROM stories WHERE level = :level ORDER BY id")
    suspend fun storiesByLevel(level: Int): List<StoryEntity>

    @Query("SELECT * FROM story_sentences WHERE storyId = :storyId ORDER BY `order`")
    suspend fun sentencesForStory(storyId: String): List<StorySentenceEntity>

    @Query("SELECT * FROM story_quizzes WHERE storyId = :storyId ORDER BY `order`")
    suspend fun quizzesForStory(storyId: String): List<StoryQuizEntity>

    @Insert
    suspend fun insertWords(words: List<WordEntity>)

    @Insert
    suspend fun insertConversations(conversations: List<ConversationEntity>)

    @Insert
    suspend fun insertLines(lines: List<ConversationLineEntity>)

    @Insert
    suspend fun insertStories(stories: List<StoryEntity>)

    @Insert
    suspend fun insertSentences(sentences: List<StorySentenceEntity>)

    @Insert
    suspend fun insertQuizzes(quizzes: List<StoryQuizEntity>)

    @Query("DELETE FROM words")
    suspend fun clearWords()

    @Query("DELETE FROM conversations")
    suspend fun clearConversations()

    @Query("DELETE FROM conversation_lines")
    suspend fun clearLines()

    @Query("DELETE FROM stories")
    suspend fun clearStories()

    @Query("DELETE FROM story_sentences")
    suspend fun clearSentences()

    @Query("DELETE FROM story_quizzes")
    suspend fun clearQuizzes()
}

@Dao
interface ProgressDao {

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun lessonProgress(lessonId: String): LessonProgressEntity?

    @Upsert
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM word_stats")
    fun observeWordStats(): Flow<List<WordStatsEntity>>

    @Query("SELECT * FROM word_stats WHERE wordId = :wordId")
    suspend fun wordStats(wordId: String): WordStatsEntity?

    @Upsert
    suspend fun upsertWordStats(stats: WordStatsEntity)

    @Query("SELECT COUNT(*) FROM word_stats WHERE mastered = 1")
    suspend fun masteredCount(): Int

    @Query("SELECT * FROM review_items WHERE dueAt <= :now ORDER BY dueAt LIMIT 50")
    suspend fun dueReviews(now: Long): List<ReviewItemEntity>

    @Query("SELECT COUNT(*) FROM review_items WHERE dueAt <= :now")
    suspend fun dueReviewCount(now: Long): Int

    @Upsert
    suspend fun upsertReviewItem(item: ReviewItemEntity)

    @Query("DELETE FROM review_items WHERE wordId = :wordId")
    suspend fun deleteReviewItem(wordId: String)

    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun observeStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getStats(): UserStatsEntity?

    @Upsert
    suspend fun upsertStats(stats: UserStatsEntity)
}
