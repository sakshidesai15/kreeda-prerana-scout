package com.example.kreedaprerana.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {

    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime: StateFlow<Long> = _elapsedTime.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var startTime = 0L
    private var timeAtPause = 0L
    private var timerJob: Job? = null

    fun start() {
        if (_isRunning.value) return
        _isRunning.value = true
        startTime = SystemClock.elapsedRealtime() - timeAtPause

        timerJob = viewModelScope.launch {
            while (isActive) {
                _elapsedTime.value = SystemClock.elapsedRealtime() - startTime
                delay(10) // Update every ~10ms for 0.01s accuracy
            }
        }
    }

    fun stop() {
        if (!_isRunning.value) return
        _isRunning.value = false
        timerJob?.cancel()
        timeAtPause = SystemClock.elapsedRealtime() - startTime
        _elapsedTime.value = timeAtPause
    }

    fun reset() {
        _isRunning.value = false
        timerJob?.cancel()
        timeAtPause = 0L
        _elapsedTime.value = 0L
    }

    fun formatTime(timeMillis: Long): String {
        val totalSeconds = timeMillis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val fraction = (timeMillis % 1000) / 10
        return String.format("%02d:%02d.%02d", minutes, seconds, fraction)
    }
}
