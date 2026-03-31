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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class WorkoutDayUiState(
    val day: WorkoutDay,
    val exercises: List<PlanExercise>,
    val isExpanded: Boolean = false
)

class SettingsViewModel : ViewModel() {
    private val repository = WorkoutRepository()
    private val _uiState = MutableStateFlow<List<WorkoutDayUiState>>(emptyList())
    val uiState: StateFlow<List<WorkoutDayUiState>> = _uiState.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _profilePictureUrl = MutableStateFlow("")
    val profilePictureUrl: StateFlow<String> = _profilePictureUrl.asStateFlow()

    private val _streakCount = MutableStateFlow(0)
    val streakCount: StateFlow<Int> = _streakCount.asStateFlow()

    // Assuming a single plan setup for now
    private var currentPlanId: String? = null

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                // Fetch User Name
                try {
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userDoc = db.collection("users").document(userId).get().await()
                    _userName.value = userDoc.getString("name")?.uppercase() ?: "USER"
                    _profilePictureUrl.value = userDoc.getString("profilePictureUrl") ?: ""
                    _streakCount.value = userDoc.getLong("streak")?.toInt() ?: 0
                } catch (e: Exception) {
                    _userName.value = "USER"
                    _profilePictureUrl.value = ""
                    _streakCount.value = 0
                }

                // Fetch Workout Plans
                val plans = repository.getUserWorkoutPlans(userId)
                if (plans.isNotEmpty()) {
                    val plan = plans.firstOrNull { it.active } ?: plans.first()
                    currentPlanId = plan.planId
                    val days = repository.getWorkoutDaysForPlan(userId, plan.planId)
                    
                    val uiStates = days.map { day ->
                        val exercises = repository.getExercisesForDay(userId, plan.planId, day.dayId)
                        WorkoutDayUiState(
                            day = day,
                            exercises = exercises,
                            isExpanded = false
                        )
                    }
                    _uiState.value = uiStates
                }
            }
            _isLoading.value = false
        }
    }

    fun toggleExpand(dayId: String) {
        _uiState.update { currentList ->
            currentList.map {
                if (it.day.dayId == dayId) it.copy(isExpanded = !it.isExpanded) else it
            }
        }
    }

    fun updateExercise(dayId: String, exerciseId: String, updatedExercise: PlanExercise) {
        _uiState.update { currentList ->
            currentList.map { uiState ->
                if (uiState.day.dayId == dayId) {
                    val updatedExercises = uiState.exercises.map {
                        if (it.exerciseId == exerciseId) updatedExercise else it
                    }
                    uiState.copy(exercises = updatedExercises)
                } else {
                    uiState
                }
            }
        }
    }

    fun addExercise(dayId: String) {
        _uiState.update { currentList ->
            currentList.map { uiState ->
                if (uiState.day.dayId == dayId) {
                    val newExercise = PlanExercise(
                        exerciseId = java.util.UUID.randomUUID().toString(),
                        exerciseName = "NEW EXERCISE",
                        targetSets = 3,
                        targetReps = 10,
                        targetWeight = 0.0,
                        restTime = "60s"
                    )
                    uiState.copy(exercises = uiState.exercises + newExercise, isExpanded = true)
                } else {
                    uiState
                }
            }
        }
    }

    fun deleteExercise(dayId: String, exerciseId: String) {
        _uiState.update { currentList ->
            currentList.map { uiState ->
                if (uiState.day.dayId == dayId) {
                    uiState.copy(exercises = uiState.exercises.filter { it.exerciseId != exerciseId })
                } else {
                    uiState
                }
            }
        }
    }

    fun updateDayName(dayId: String, newName: String) {
        _uiState.update { currentList ->
            currentList.map { uiState ->
                if (uiState.day.dayId == dayId) {
                    uiState.copy(day = uiState.day.copy(dayName = newName))
                } else {
                    uiState
                }
            }
        }
    }

    fun saveChanges() {
        viewModelScope.launch {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            val planId = currentPlanId
            if (userId != null && planId != null) {
                _uiState.value.forEach { uiState ->
                    repository.saveDayInfo(userId, planId, uiState.day)
                    repository.saveExercisesForDay(userId, planId, uiState.day.dayId, uiState.exercises)
                }
            }
        }
    }

    fun startNewPlan(splitName: String, daysPerWeekStr: String, selectedDays: List<Boolean>) {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                try {
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userRef = db.collection("users").document(userId)
                    
                    userRef.update(
                        "currentSplit", splitName,
                        "daysPerWeek", daysPerWeekStr
                    ).await()

                    val planId = java.util.UUID.randomUUID().toString()
                    val newPlan = com.adham.optilift.data.data_files.WorkoutPlan(
                        planId = planId,
                        splitName = splitName,
                        active = true
                    )
                    
                    val oldPlans = repository.getUserWorkoutPlans(userId)
                    for (oldPlan in oldPlans) {
                        try {
                            db.collection("users").document(userId)
                                .collection("plans").document(oldPlan.planId)
                                .set(oldPlan.copy(active = false)).await()
                        } catch (e: Exception) {}
                    }
                    
                    val generatedDaysWithExercises = com.adham.optilift.utils.WorkoutTemplates.generateDaysWithExercises(splitName, selectedDays)
                    repository.createInitialWorkoutPlan(userId, newPlan, generatedDaysWithExercises)
                    
                    // Force reload data to catch the newest plan. Note: getWorkoutPlans currently returns all, you might want to adjust if multiple plans conflict
                    // For now, loadData will just take the new plan if it is returned first, or we can explicitely fetch it. Right now we rely on repository.
                    loadData()
                } catch (e: Exception) {
                    e.printStackTrace()
                    _isLoading.value = false
                }
            } else {
                _isLoading.value = false
            }
        }
    }
}
