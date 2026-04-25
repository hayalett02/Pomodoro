package com.minimal.pomodoro

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.minimal.pomodoro.data.SettingsRepository
import com.minimal.pomodoro.data.StatsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class TimerState { FOCUS, SHORT_BREAK, LONG_BREAK }

class PomodoroViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)
    private val statsRepository = StatsRepository(application)
    
    private val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private val _totalTime = MutableStateFlow(25 * 60)
    val totalTime: StateFlow<Int> = _totalTime.asStateFlow()

    private val _currentSessionType = MutableStateFlow(TimerState.FOCUS)
    val currentSessionType: StateFlow<TimerState> = _currentSessionType.asStateFlow()

    private val _focusSessionCount = MutableStateFlow(0)
    val focusSessionCount: StateFlow<Int> = _focusSessionCount.asStateFlow()

    private val _remainingTime = MutableStateFlow(25 * 60)
    val remainingTime: StateFlow<Int> = _remainingTime.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private var timerJob: Job? = null
    
    init {
        viewModelScope.launch {
            repository.pomodoroDurationFlow.collect { focusMins ->
                if (_currentSessionType.value == TimerState.FOCUS && _totalTime.value / 60 != focusMins) {
                    pause()
                    _totalTime.value = focusMins * 60
                    _remainingTime.value = focusMins * 60
                }
            }
        }
        viewModelScope.launch {
            repository.shortBreakDurationFlow.collect { breakMins ->
                if (_currentSessionType.value == TimerState.SHORT_BREAK && _totalTime.value / 60 != breakMins) {
                    pause()
                    _totalTime.value = breakMins * 60
                    _remainingTime.value = breakMins * 60
                }
            }
        }
        viewModelScope.launch {
            repository.longBreakDurationFlow.collect { breakMins ->
                if (_currentSessionType.value == TimerState.LONG_BREAK && _totalTime.value / 60 != breakMins) {
                    pause()
                    _totalTime.value = breakMins * 60
                    _remainingTime.value = breakMins * 60
                }
            }
        }
    }

    fun start() {
        if (_isRunning.value) return
        if (_remainingTime.value <= 0) return
        
        _isRunning.value = true
        timerJob = viewModelScope.launch {
            val targetEndTime = System.currentTimeMillis() + (_remainingTime.value * 1000L)
            
            while (_isRunning.value) {
                val currentTime = System.currentTimeMillis()
                val timeLeft = ((targetEndTime - currentTime) / 1000).toInt()
                
                if (timeLeft <= 0) {
                    _remainingTime.value = 0
                    _isRunning.value = false
                    handleSessionComplete()
                    break
                }
                
                if (_remainingTime.value != timeLeft) {
                    _remainingTime.value = timeLeft
                }
                delay(200L)
            }
        }
    }

    private suspend fun handleSessionComplete() {
        triggerVibration()
        
        if (_currentSessionType.value == TimerState.FOCUS) {
            val completedMins = _totalTime.value / 60
            viewModelScope.launch { statsRepository.insertSession(completedMins) }
            
            _focusSessionCount.value += 1
            if (_focusSessionCount.value >= 4 && _focusSessionCount.value % 4 == 0) {
                _toastEvent.emit("Time for a long break!")
                _currentSessionType.value = TimerState.LONG_BREAK
                val breakMins = repository.longBreakDurationFlow.first()
                _totalTime.value = breakMins * 60
                _remainingTime.value = breakMins * 60
            } else {
                _toastEvent.emit("Time for a short break!")
                _currentSessionType.value = TimerState.SHORT_BREAK
                val breakMins = repository.shortBreakDurationFlow.first()
                _totalTime.value = breakMins * 60
                _remainingTime.value = breakMins * 60
            }
        } else {
            if (_currentSessionType.value == TimerState.LONG_BREAK) {
                _focusSessionCount.value = 0
            }
            _toastEvent.emit("Back to focus!")
            _currentSessionType.value = TimerState.FOCUS
            val focusMins = repository.pomodoroDurationFlow.first()
            _totalTime.value = focusMins * 60
            _remainingTime.value = focusMins * 60
        }
        
        // Start automatically again
        start()
    }
    
    private fun triggerVibration() {
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    fun pause() {
        _isRunning.value = false
        timerJob?.cancel()
    }

    fun reset() {
        pause()
        viewModelScope.launch {
            val focusMins = repository.pomodoroDurationFlow.first()
            _totalTime.value = focusMins * 60
            _remainingTime.value = focusMins * 60
            _currentSessionType.value = TimerState.FOCUS
        }
    }

    fun skipBreak() {
        pause()
        viewModelScope.launch {
            _currentSessionType.value = TimerState.FOCUS
            val focusMins = repository.pomodoroDurationFlow.first()
            _totalTime.value = focusMins * 60
            _remainingTime.value = focusMins * 60
            start()
        }
    }
}
