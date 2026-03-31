package com.adham.optilift.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adham.optilift.data.data_files.DailyStatus
import com.adham.optilift.data.data_files.User
import com.adham.optilift.data.repository.WorkoutRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

data class HistoryUiState(
    val streakCount: Int = 0,
    val dailyStatuses: List<DailyStatus> = emptyList(),
    val recentActivities: List<ActivityHistory> = emptyList(),
    val selectedTrainingDays: List<Int> = emptyList(),
    val isLoading: Boolean = true
)

class HistoryViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val repository = WorkoutRepository()

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistoryData()
    }

    private fun loadHistoryData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId == null) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                return@launch
            }

            try {
                // Fetch Streak
                val userDoc = db.collection("users").document(userId).get().await()
                val user = userDoc.toObject(User::class.java)
                val streak = user?.streak ?: 0

                // Fetch Daily Statuses
                val statuses = repository.getCalendarStatus(userId)

                // Fetch Workout Plans & active training days
                val plans = repository.getUserWorkoutPlans(userId)
                val activeTrainingDays = mutableListOf<Int>()
                
                if (plans.isNotEmpty()) {
                    val currentPlanId = (plans.firstOrNull { it.active } ?: plans.first()).planId
                    val days = repository.getWorkoutDaysForPlan(userId, currentPlanId)
                    
                    for (day in days) {
                        activeTrainingDays.add(day.dayOfWeek)
                    }
                }

                // Sort the statuses and convert them to recent activities
                val sortedStatuses = statuses.sortedByDescending { it.date }
                val recentActivities = sortedStatuses.take(10).mapNotNull { status ->
                    val isCompleted = status.statusType.equals("COMPLETED", ignoreCase = true)
                    val title = if (isCompleted) status.workoutDayName ?: "WORKOUT COMPLETED" else "DAY ${status.statusType}"
                    
                    // Simple formatting for the date. We assume "YYYY-MM-DD"
                    val parts = status.date.split("-")
                    val displayDate = if (parts.size >= 3) {
                        try {
                            // Extract year, month, day to handle potential timestamp strings
                            val dateStr = "${parts[0]}-${parts[1]}-${parts[2].take(2)}"
                            val localDate = LocalDate.parse(dateStr)
                            "${localDate.dayOfWeek.name}, ${localDate.month.name} ${localDate.dayOfMonth}"
                        } catch (e: Exception) {
                            status.date
                        }
                    } else {
                        status.date
                    }
                    
                    ActivityHistory(title, displayDate, status.statusType)
                }

                _uiState.value = HistoryUiState(
                    streakCount = streak,
                    dailyStatuses = statuses,
                    recentActivities = recentActivities,
                    selectedTrainingDays = activeTrainingDays,
                    isLoading = false
                )

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}
