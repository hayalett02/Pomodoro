package com.minimal.pomodoro.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class StatsRepository(context: Context) {
    private val dao = AppDatabase.getDatabase(context).focusSessionDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun getRecentSessions(limit: Int = 10): Flow<List<FocusSession>> {
        return dao.getRecentSessions(limit)
    }

    fun getAllSessions(): Flow<List<FocusSession>> {
        return dao.getAllSessions()
    }

    fun getTodayTotalFocusMinutes(): Flow<Int?> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return dao.getTodayFocusTime(calendar.timeInMillis)
    }

    suspend fun insertSession(durationMinutes: Int) {
        val session = FocusSession(timestamp = System.currentTimeMillis(), durationMinutes = durationMinutes)
        
        // 1. Yerel veritabanına kaydet (Room)
        dao.insertSession(session)
        
        // 2. Eğer kullanıcı giriş yapmışsa, buluta da (Firestore) yedekle
        auth.currentUser?.let { user ->
            val sessionMap = hashMapOf(
                "timestamp" to session.timestamp,
                "durationMinutes" to session.durationMinutes
            )
            try {
                firestore.collection("users")
                    .document(user.uid)
                    .collection("sessions")
                    .add(sessionMap)
            } catch (e: Exception) {
                Log.e("StatsRepository", "Buluta yedekleme başarsız", e)
            }
        }
    }

    suspend fun syncFromCloud() {
        val user = auth.currentUser ?: return
        
        try {
            val snapshot = firestore.collection("users")
                .document(user.uid)
                .collection("sessions")
                .get()
                .await()
                
            val cloudSessions = snapshot.documents.mapNotNull { doc ->
                val timestamp = doc.getLong("timestamp") ?: return@mapNotNull null
                val duration = doc.getLong("durationMinutes")?.toInt() ?: return@mapNotNull null
                FocusSession(timestamp = timestamp, durationMinutes = duration)
            }
            
            if (cloudSessions.isNotEmpty()) {
                // Yerel veriyi temizle ve buluttaki her şeyi yerleştir
                dao.clearAll()
                dao.insertAll(cloudSessions)
            } else {
                dao.clearAll() // Kullanıcının bulutta verisi yoksa, cihazı sıfırla ki önceki hesaptan kalmasın.
            }
        } catch (e: Exception) {
            Log.e("StatsRepository", "Buluttan senkronize etme hatası", e)
        }
    }

    suspend fun clearLocalData() {
        dao.clearAll()
    }
}
