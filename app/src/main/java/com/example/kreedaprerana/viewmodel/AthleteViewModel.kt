package com.example.kreedaprerana.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kreedaprerana.data.Athlete
import com.example.kreedaprerana.data.LeaderboardEntry
import com.example.kreedaprerana.data.Trial
import com.example.kreedaprerana.repository.AthleteRepository
import com.example.kreedaprerana.utils.GeminiHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AthleteViewModel(
    private val repository: AthleteRepository
) : ViewModel() {

    val allAthletes: StateFlow<List<Athlete>> = repository.allAthletes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _aiInsight = MutableStateFlow<String?>(null)
    val aiInsight: StateFlow<String?> = _aiInsight.asStateFlow()

    private val _isLoadingInsight = MutableStateFlow(false)
    val isLoadingInsight: StateFlow<Boolean> = _isLoadingInsight.asStateFlow()

    fun addAthlete(name: String, age: Int, sport: String, school: String, gender: String) {
        viewModelScope.launch {
            repository.addAthlete(
                Athlete(name = name, age = age, sport = sport, school = school, gender = gender)
            )
        }
    }

    fun deleteAthlete(athlete: Athlete) {
        viewModelScope.launch {
            repository.deleteAthlete(athlete)
        }
    }

    fun addTrial(athleteId: Int, eventType: String, result: Float) {
        viewModelScope.launch {
            repository.addTrial(Trial(athleteId = athleteId, eventType = eventType, result = result))
        }
    }

    fun addBatchTrials(trials: List<Trial>) {
        viewModelScope.launch {
            repository.addBatchTrials(trials)
        }
    }

    fun getTrialsForAthlete(athleteId: Int): StateFlow<List<Trial>> {
        return repository.getTrialsForAthlete(athleteId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun getLeaderboard(eventType: String): StateFlow<List<LeaderboardEntry>> {
        return repository.getLeaderboard(eventType).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun generatePerformanceInsight(trials: List<Trial>) {
        if (trials.isEmpty()) {
            _aiInsight.value = "Not enough data to generate insights."
            return
        }

        viewModelScope.launch {
            _isLoadingInsight.value = true
            // Provide your API key here
            val apiKey = "AIzaSyDCyy9DYtf6pA_MLx6Vo72RyFGxZ3Z2l4o"
            val helper = GeminiHelper(apiKey)
            
            val performanceData = trials.joinToString(separator = "\n") { 
                "${it.eventType}: ${it.result}s"
            }
            
            val insight = helper.getPerformanceInsight(performanceData)
            _aiInsight.value = insight
            _isLoadingInsight.value = false
        }
    }
}

class AthleteViewModelFactory(private val repository: AthleteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AthleteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AthleteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
