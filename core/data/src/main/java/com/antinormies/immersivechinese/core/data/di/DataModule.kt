package com.antinormies.immersivechinese.core.data.di

import android.content.Context
import androidx.room.Room
import com.antinormies.immersivechinese.core.data.local.AppDatabase
import com.antinormies.immersivechinese.core.data.local.ContentDao
import com.antinormies.immersivechinese.core.data.local.ProgressDao
import com.antinormies.immersivechinese.core.data.repository.ContentRepository
import com.antinormies.immersivechinese.core.data.repository.OfflineContentRepository
import com.antinormies.immersivechinese.core.data.repository.OfflineProgressRepository
import com.antinormies.immersivechinese.core.data.repository.ProgressRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindContentRepository(impl: OfflineContentRepository): ContentRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(impl: OfflineProgressRepository): ProgressRepository

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "immersive_chinese.db")
                .fallbackToDestructiveMigration()
                .build()

        @Provides
        fun provideContentDao(db: AppDatabase): ContentDao = db.contentDao()

        @Provides
        fun provideProgressDao(db: AppDatabase): ProgressDao = db.progressDao()
    }
}
