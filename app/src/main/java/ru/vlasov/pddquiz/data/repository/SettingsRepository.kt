package ru.vlasov.pddquiz.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.vlasov.pddquiz.domain.model.ThemeMode

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pdd_settings")

/** Настройки пользователя и текущая сессия (DataStore). */
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    val userId: Flow<Long?> = dataStore.data.map { it[KEY_USER_ID] }

    val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        val stored = preferences[KEY_THEME_MODE]
        ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
    }

    val remindersEnabled: Flow<Boolean> = dataStore.data.map { it[KEY_REMINDERS] ?: false }

    suspend fun setUserId(userId: Long?) {
        dataStore.edit { preferences ->
            if (userId == null) preferences.remove(KEY_USER_ID) else preferences[KEY_USER_ID] = userId
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[KEY_THEME_MODE] = mode.name }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[KEY_REMINDERS] = enabled }
    }

    companion object {
        private val KEY_USER_ID = longPreferencesKey("user_id")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_REMINDERS = booleanPreferencesKey("reminders_enabled")
    }
}
