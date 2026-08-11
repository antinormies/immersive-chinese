package com.antinormies.immersivechinese.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class AppSettings(
    val onboarded: Boolean = false,
    val name: String = "",
    val startingLevel: Int = 1,
    val dailyGoalMinutes: Int = 10,
    val unlimitedHearts: Boolean = false,
    val showPinyin: Boolean = true,
    val showTranslation: Boolean = false,
)

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.dataStore

    private object Keys {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val NAME = stringPreferencesKey("name")
        val LEVEL = intPreferencesKey("starting_level")
        val GOAL = intPreferencesKey("daily_goal_minutes")
        val UNLIMITED_HEARTS = booleanPreferencesKey("unlimited_hearts")
        val SHOW_PINYIN = booleanPreferencesKey("show_pinyin")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
    }

    val settings: Flow<AppSettings> = dataStore.data.map { p ->
        AppSettings(
            onboarded = p[Keys.ONBOARDED] ?: false,
            name = p[Keys.NAME] ?: "",
            startingLevel = p[Keys.LEVEL] ?: 1,
            dailyGoalMinutes = p[Keys.GOAL] ?: 10,
            unlimitedHearts = p[Keys.UNLIMITED_HEARTS] ?: false,
            showPinyin = p[Keys.SHOW_PINYIN] ?: true,
            showTranslation = p[Keys.SHOW_TRANSLATION] ?: false,
        )
    }

    suspend fun completeOnboarding(
        name: String,
        startingLevel: Int,
        dailyGoalMinutes: Int,
        unlimitedHearts: Boolean,
    ) {
        dataStore.edit { p ->
            p[Keys.ONBOARDED] = true
            p[Keys.NAME] = name
            p[Keys.LEVEL] = startingLevel
            p[Keys.GOAL] = dailyGoalMinutes
            p[Keys.UNLIMITED_HEARTS] = unlimitedHearts
        }
    }

    suspend fun setShowPinyin(show: Boolean) = dataStore.edit { it[Keys.SHOW_PINYIN] = show }
    suspend fun setShowTranslation(show: Boolean) = dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    suspend fun setUnlimitedHearts(unlimited: Boolean) = dataStore.edit { it[Keys.UNLIMITED_HEARTS] = unlimited }
    suspend fun setDailyGoal(minutes: Int) = dataStore.edit { it[Keys.GOAL] = minutes }
}
