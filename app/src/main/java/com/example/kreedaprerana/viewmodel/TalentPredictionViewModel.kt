package com.example.kreedaprerana.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kreedaprerana.repository.AthleteRepository
import com.example.kreedaprerana.utils.GeminiHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TalentPredictionViewModel(
    private val repository: AthleteRepository
) : ViewModel() {

    private val _predictionResult = MutableStateFlow<String?>(null)
    val predictionResult: StateFlow<String?> = _predictionResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Replace with secure key loading in production
    private val apiKey = "AIzaSyDCyy9DYtf6pA_MLx6Vo72RyFGxZ3Z2l4o"
    private val geminiHelper = GeminiHelper(apiKey)

    fun runPredictionAnalysis() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val athletes = repository.allAthletes.first()
                if (athletes.isEmpty()) {
                    _predictionResult.value = "No athletes registered yet."
                    _isLoading.value = false
                    return@launch
                }
                
                // Fetch all trials for all athletes (In a real app, this should be optimized)
                val allTrials = athletes.flatMap { athlete ->
                    repository.getTrialsForAthlete(athlete.id).first()
                }

                val prediction = geminiHelper.predictTalent(athletes, allTrials)
                _predictionResult.value = prediction

            } catch (e: Exception) {
                _predictionResult.value = "Error analyzing talent: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}

class TalentPredictionViewModelFactory(private val repository: AthleteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TalentPredictionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TalentPredictionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
