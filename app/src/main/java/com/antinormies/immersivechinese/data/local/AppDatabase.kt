package com.antinormies.immersivechinese.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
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
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun contentDao(): ContentDao
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "immersive_chinese.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
