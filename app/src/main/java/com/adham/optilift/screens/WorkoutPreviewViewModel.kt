package com.adham.optilift.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adham.optilift.data.data_files.PlanExercise
import com.adham.optilift.data.data_files.WorkoutDay
import com.adham.optilift.data.repository.WorkoutRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar

data class WorkoutPreviewUiState(
    val isLoading: Boolean = true,
    val streakCount: Int = 0,
    val today: WorkoutDay? = null,
    val exercises: List<PlanExercise> = emptyList()
)

class WorkoutPreviewViewModel : ViewModel() {
    private val repository = WorkoutRepository()
    
    private val _uiState = MutableStateFlow(WorkoutPreviewUiState())
    val uiState: StateFlow<WorkoutPreviewUiState> = _uiState.asStateFlow()

    init {
        loadTodaySession()
    }

    private fun loadTodaySession() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                // Fetch Streak
                var streak = 0
                try {
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userDoc = db.collection("users").document(userId).get().await()
                    streak = userDoc.toObject(com.adham.optilift.data.data_files.User::class.java)?.streak ?: 0
                } catch (e: Exception) {
                    // Ignore exception, keep default
                }

                // Get current day of week (1=Mon, ..., 7=Sun)
                val cal = Calendar.getInstance()
                val dayOfWeekAndroid = cal.get(Calendar.DAY_OF_WEEK)
                // Convert Android Calendar day to 1=Mon...7=Sun
                val todayDayOfWeek = if (dayOfWeekAndroid == Calendar.SUNDAY) 7 else dayOfWeekAndroid - 1

                // Fetch Workout Plans
                val plans = repository.getUserWorkoutPlans(userId)
                if (plans.isNotEmpty()) {
                    val plan = plans.firstOrNull { it.active } ?: plans.first()
                    // Find today's workout day
                    val days = repository.getWorkoutDaysForPlan(userId, plan.planId)
                    val todayDay = days.find { it.dayOfWeek == todayDayOfWeek }

                    if (todayDay != null) {
                        val exercises = repository.getExercisesForDay(userId, plan.planId, todayDay.dayId)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            streakCount = streak,
                            today = todayDay,
                            exercises = exercises
                        )
                    } else {
                        // No workout for today
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            streakCount = streak,
                            today = null,
                            exercises = emptyList()
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, streakCount = streak)
                }
            } else {
                // Not logged in or mock mode
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}
