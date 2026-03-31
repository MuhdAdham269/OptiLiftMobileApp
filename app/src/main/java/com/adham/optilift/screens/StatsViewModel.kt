package com.adham.optilift.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adham.optilift.data.data_files.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class StatsUiState(
    val isLoading: Boolean = true,
    val streakCount: Int = 0,
    val totalVolumeLifted: Int = 6575,
    val volumeIncreasePercent: Double = 12.5,
    val dailyVolume: List<Float> = listOf(4500f, 0f, 5200f, 0f, 4800f, 0f, 0f),
    val recoveryIndex: List<Float> = listOf(3f, 2f, 4f, 3f, 5f, 3f, 2f),
    val sessionsCompleted: Int = 8,
    val sessionsTarget: Int = 12,
    val volumeCompleted: Int = 26300,
    val volumeTarget: Int = 30000
)

class StatsViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                var streak = 0
                try {
                    val userDoc = db.collection("users").document(userId).get().await()
                    val user = userDoc.toObject(User::class.java)
                    streak = user?.streak ?: 0
                } catch (e: Exception) {
                    streak = 0
                }

                try {
                    val repository = com.adham.optilift.data.repository.WorkoutRepository()
                    
                    val now = java.time.LocalDate.now()

                    // Fetch readiness logs independently
                    val readinessLogs = repository.getReadinessLogs(userId)
                    val dailyRecovery = FloatArray(7) { 0f }
                    for (log in readinessLogs) {
                        try {
                            val date = java.time.LocalDate.parse(log.date)
                            val diff = java.time.temporal.ChronoUnit.DAYS.between(date, now).toInt()
                            if (diff in 0..6) {
                                val dateDayOfWeek = date.dayOfWeek.value // 1=Mon...7=Sun
                                dailyRecovery[dateDayOfWeek - 1] = log.score
                            }
                        } catch (e: Exception) {
                            // ignore
                        }
                    }

                    val plans = repository.getUserWorkoutPlans(userId)

                    if (plans.isEmpty()) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            streakCount = streak,
                            totalVolumeLifted = 0,
                            dailyVolume = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f),
                            recoveryIndex = dailyRecovery.toList(),
                            sessionsCompleted = 0,
                            sessionsTarget = 0,
                            volumeCompleted = 0,
                            volumeTarget = 0
                        )
                        return@launch
                    }

                    val plan = plans.firstOrNull { it.active } ?: plans.first()
                    val workoutDays = repository.getWorkoutDaysForPlan(userId, plan.planId)
                    
                    var weeklyTargetVolume = 0.0
                    val dayVolumes = java.util.HashMap<Int, Double>()

                    for (day in workoutDays) {
                        val exercises = repository.getExercisesForDay(userId, plan.planId, day.dayId)
                        var dayVol = 0.0
                        for (ex in exercises) {
                            dayVol += ex.targetSets * ex.targetReps * ex.targetWeight
                        }
                        weeklyTargetVolume += dayVol
                        dayVolumes[day.dayOfWeek] = dayVol
                    }
                    
                    val monthlyTargetVolume = (weeklyTargetVolume * 4).toInt()
                    val monthlySessionsTarget = workoutDays.size * 4
                    
                    val calendarStats = repository.getCalendarStatus(userId)
                    val thirtyDaysAgo = now.minusDays(30)
                    
                    var monthlySessionsCompleted = 0
                    var monthlyVolumeCompleted = 0.0
                    
                    val dailyVols = FloatArray(7) { 0f }
                    
                    for (status in calendarStats) {
                        if (status.statusType.equals("COMPLETED", ignoreCase = true)) {
                            try {
                                val dateStr = if (status.date.length > 10) status.date.substring(0, 10) else status.date
                                val date = java.time.LocalDate.parse(dateStr)
                                val dateDayOfWeek = date.dayOfWeek.value // 1=Mon, 7=Sun
                                
                                // Provide fallback if user's target weight is 0
                                val calculatedVol = dayVolumes[dateDayOfWeek] ?: 0.0
                                val dayVol = if (calculatedVol > 0.0) calculatedVol else 4500.0 // Default 4500kg if plan lacks weight
                                
                                // Monthly
                                if (!date.isBefore(thirtyDaysAgo) && !date.isAfter(now)) {
                                    monthlySessionsCompleted++
                                    monthlyVolumeCompleted += dayVol
                                }
                                
                                // Weekly Chart (current week or last 7 days)
                                val diff = java.time.temporal.ChronoUnit.DAYS.between(date, now).toInt()
                                if (diff in 0..6) {
                                    dailyVols[dateDayOfWeek - 1] += dayVol.toFloat()
                                }
                            } catch (e: Exception) {
                                // Ignore date parse errors
                            }
                        }
                    }
                    
                    val totalVolumeLiftedWeekly = dailyVols.sum().toInt()

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        streakCount = streak,
                        totalVolumeLifted = totalVolumeLiftedWeekly,
                        volumeIncreasePercent = 0.0, // No easy way to calculate percent increase without more robust history, defaulting to 0
                        dailyVolume = dailyVols.toList(),
                        recoveryIndex = dailyRecovery.toList(),
                        sessionsCompleted = monthlySessionsCompleted,
                        sessionsTarget = monthlySessionsTarget,
                        volumeCompleted = monthlyVolumeCompleted.toInt(),
                        volumeTarget = monthlyTargetVolume
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                    _uiState.value = _uiState.value.copy(isLoading = false, streakCount = streak)
                }
            } else {
                // Mock Mode / Previews
                _uiState.value = StatsUiState(isLoading = false, streakCount = 3)
            }
        }
    }
}
