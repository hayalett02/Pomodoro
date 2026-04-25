package com.minimal.pomodoro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val POMODORO_DURATION = intPreferencesKey("pomodoro_duration")
        val SHORT_BREAK_DURATION = intPreferencesKey("short_break_duration")
        val LONG_BREAK_DURATION = intPreferencesKey("long_break_duration")
    }

    val pomodoroDurationFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[POMODORO_DURATION] ?: 25
        }

    val shortBreakDurationFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[SHORT_BREAK_DURATION] ?: 5
        }

    val longBreakDurationFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[LONG_BREAK_DURATION] ?: 15
        }

    suspend fun savePomodoroDuration(duration: Int) {
        context.dataStore.edit { preferences ->
            preferences[POMODORO_DURATION] = duration
        }
    }

    suspend fun saveShortBreakDuration(duration: Int) {
        context.dataStore.edit { preferences ->
            preferences[SHORT_BREAK_DURATION] = duration
        }
    }

    suspend fun saveLongBreakDuration(duration: Int) {
        context.dataStore.edit { preferences ->
            preferences[LONG_BREAK_DURATION] = duration
        }
    }
}
