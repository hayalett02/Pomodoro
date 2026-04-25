package com.minimal.pomodoro

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.minimal.pomodoro.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)

    val pomodoroDuration: StateFlow<Int> = repository.pomodoroDurationFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25)

    val shortBreakDuration: StateFlow<Int> = repository.shortBreakDurationFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    val longBreakDuration: StateFlow<Int> = repository.longBreakDurationFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 15)

    fun updatePomodoroDuration(duration: Int) {
        viewModelScope.launch { repository.savePomodoroDuration(duration) }
    }

    fun updateShortBreakDuration(duration: Int) {
        viewModelScope.launch { repository.saveShortBreakDuration(duration) }
    }

    fun updateLongBreakDuration(duration: Int) {
        viewModelScope.launch { repository.saveLongBreakDuration(duration) }
    }
}
