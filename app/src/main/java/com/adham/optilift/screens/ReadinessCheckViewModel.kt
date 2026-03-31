package com.adham.optilift.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReadinessStatus {
    INPUT, READY_TO_TRAIN, REST_RECOMMENDED, EXTENDED_REST
}

data class ReadinessUiState(
    val sleepHours: Float = 7f,
    val fatigueScore: Float = 3f,
    val mentalScore: Float = 8f,
    val status: ReadinessStatus = ReadinessStatus.INPUT,
    val finalScore: Float = 0f
)

class ReadinessCheckViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ReadinessUiState())
    val uiState: StateFlow<ReadinessUiState> = _uiState.asStateFlow()

    fun updateSleep(value: Float) { _uiState.update { it.copy(sleepHours = value) } }
    fun updateFatigue(value: Float) { _uiState.update { it.copy(fatigueScore = value) } }
    fun updateMental(value: Float) { _uiState.update { it.copy(mentalScore = value) } }

    fun analyzeReadiness() {
        val state = _uiState.value
        
        // Sleep scoring logic based on user rules
        val actualSleepScore = when {
            state.sleepHours <= 3f -> 1f
            state.sleepHours <= 4f -> 3f
            state.sleepHours <= 7f -> state.sleepHours
            else -> 10f
        }
        
        // Fatigue score reversed (as 10 exhausted = low readiness)
        val actualFatigueScore = 11f - state.fatigueScore
        // Mental score as input
        val actualMentalScore = state.mentalScore
        
        val totalScore = (actualSleepScore + actualFatigueScore + actualMentalScore) / 3f
        
        val newStatus = when {
            totalScore >= 7f -> ReadinessStatus.READY_TO_TRAIN
            totalScore >= 3.5f -> ReadinessStatus.REST_RECOMMENDED // User said "4 to 7" -> rest, using 3.5 float rounding boundary for safety
            else -> ReadinessStatus.EXTENDED_REST // "below 3" -> take a week off
        }
        
        _uiState.update { it.copy(status = newStatus, finalScore = totalScore) }
        
        viewModelScope.launch {
            val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                try {
                    val dateStr = java.time.LocalDate.now().toString()
                    val log = com.adham.optilift.data.data_files.ReadinessLog(
                        sleep = state.sleepHours,
                        fatigue = state.fatigueScore,
                        mental = state.mentalScore,
                        score = totalScore,
                        date = dateStr
                    )
                    val repository = com.adham.optilift.data.repository.WorkoutRepository()
                    repository.saveReadinessLog(userId, log)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    fun reset() {
        _uiState.update { it.copy(status = ReadinessStatus.INPUT) }
    }

    fun markAsExcused(onComplete: () -> Unit) {
        viewModelScope.launch {
            val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                try {
                    val dateStr = java.time.LocalDate.now().toString()
                    val status = com.adham.optilift.data.data_files.DailyStatus(dateStr, "EXCUSED")
                    val repository = com.adham.optilift.data.repository.WorkoutRepository()
                    repository.updateDailyStatus(userId, status)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            onComplete()
        }
    }
}
