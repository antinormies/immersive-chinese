package com.antinormies.immersivechinese.di

import android.content.Context
import com.antinormies.immersivechinese.data.local.AppDatabase
import com.antinormies.immersivechinese.data.local.ContentDao
import com.antinormies.immersivechinese.data.local.ProgressDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.get(context)

    @Provides
    fun provideContentDao(db: AppDatabase): ContentDao = db.contentDao()

    @Provides
    fun provideProgressDao(db: AppDatabase): ProgressDao = db.progressDao()
}
