package com.antinormies.immersivechinese.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        WordEntity::class,
        ConversationEntity::class,
        ConversationLineEntity::class,
        StoryEntity::class,
        StorySentenceEntity::class,
        StoryQuizEntity::class,
        LessonProgressEntity::class,
        WordStatsEntity::class,
        ReviewItemEntity::class,
        UserStatsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun progressDao(): ProgressDao
}
