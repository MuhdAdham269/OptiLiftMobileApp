package com.adham.optilift.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adham.optilift.data.data_files.User
import com.adham.optilift.data.repository.WorkoutRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class HomeUiState(
    val streakCount: Int = 0,
    val userWorkoutSplit: String = "",
    val selectedTrainingDays: List<String> = emptyList(),
    val noticeTitle: String? = null,
    val noticeMessage: String? = null,
    val isLoading: Boolean = true
)

class HomeViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val repository = WorkoutRepository()
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId == null) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                return@launch
            }

            try {
                // 1. Fetch User data for Streak and Split Name
                val userDoc = db.collection("users").document(userId).get().await()
                val user = userDoc.toObject(User::class.java)

                val streak = user?.streak ?: 0
                val split = user?.currentSplit ?: "No Split"

                // 2. Fetch Days to determine the active days of the week
                val plans = repository.getUserWorkoutPlans(userId)
                
                val activeDaysStr = mutableListOf<String>()
                
                if (plans.isNotEmpty()) {
                    val currentPlanId = (plans.firstOrNull { it.active } ?: plans.first()).planId
                    val days = repository.getWorkoutDaysForPlan(userId, currentPlanId)
                    
                    val dayMap = mapOf(
                        1 to "MON", 2 to "TUE", 3 to "WED", 
                        4 to "THU", 5 to "FRI", 6 to "SAT", 7 to "SUN"
                    )
                    
                    for (day in days) {
                        dayMap[day.dayOfWeek]?.let { activeDaysStr.add(it) }
                    }
                }

                // 3. Fetch Readiness Logs to determine Notice text
                val readinessLogs = repository.getReadinessLogs(userId)
                
                var noticeTitleStr: String? = null
                var noticeMessageStr: String? = null
                
                val today = java.time.LocalDate.now()
                val sevenDaysAgo = today.minusDays(7)
                
                val recentLogs = readinessLogs.filter { log ->
                    try {
                        val date = java.time.LocalDate.parse(log.date)
                        !date.isBefore(sevenDaysAgo) && !date.isAfter(today) // within last 7 days including today
                    } catch(e: Exception) { false }
                }
                
                val highScoresCount = recentLogs.count { it.score >= 7f }
                val lowScoresCount = recentLogs.count { it.score < 7f }
                
                if (lowScoresCount >= 5) {
                    noticeTitleStr = "LOWER INTENSITY"
                    noticeMessageStr = "We suggest you lower the intensity of your plan: lower the weight, lower the sets, increase rest time, and improve recovery outside of training."
                } else if (highScoresCount >= 5) {
                    noticeTitleStr = "INCREASE INTENSITY"
                    noticeMessageStr = "We suggest you increase the intensity of your workout: increase reps for the first 2 weeks, then weight after 2 more weeks, and back to increasing reps and then weight again, in a cycle."
                }

                _uiState.value = HomeUiState(
                    streakCount = streak,
                    userWorkoutSplit = split,
                    selectedTrainingDays = activeDaysStr,
                    noticeTitle = noticeTitleStr,
                    noticeMessage = noticeMessageStr,
                    isLoading = false
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}
