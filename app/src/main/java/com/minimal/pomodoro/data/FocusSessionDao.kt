package com.minimal.pomodoro.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert
    suspend fun insertSession(session: FocusSession)

    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSessions(limit: Int): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<FocusSession>>

    @Query("SELECT SUM(durationMinutes) FROM focus_sessions WHERE timestamp >= :startOfDay")
    fun getTodayFocusTime(startOfDay: Long): Flow<Int?>

    @Insert
    suspend fun insertAll(sessions: List<FocusSession>)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAll()
}
