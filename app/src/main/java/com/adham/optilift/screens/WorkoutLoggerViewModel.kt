package com.adham.optilift.screens

import android.content.Context
import android.media.RingtoneManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adham.optilift.data.data_files.DailyStatus
import com.adham.optilift.data.data_files.PlanExercise
import com.adham.optilift.data.data_files.User
import com.adham.optilift.data.data_files.WorkoutDay
import com.adham.optilift.data.repository.WorkoutRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.util.Calendar
import java.util.UUID

data class LoggerSetState(
    val setId: String = UUID.randomUUID().toString(),
    val exerciseId: String,
    val setNumber: Int,
    var weight: Double,
    var reps: Int,
    var isCompleted: Boolean = false
)

data class LoggerExerciseState(
    val planExercise: PlanExercise,
    val sets: List<LoggerSetState>
)

data class WorkoutLoggerUiState(
    val isLoading: Boolean = true,
    val streakCount: Int = 0,
    val today: WorkoutDay? = null,
    val isRestDay: Boolean = false,
    val exercises: List<LoggerExerciseState> = emptyList(),
    val activeRestSeconds: Int = 0,
    val currentRestString: String = "60s",
    val isTimerRunning: Boolean = false,
    val isFinished: Boolean = false
)

class WorkoutLoggerViewModel : ViewModel() {
    private val repository = WorkoutRepository()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(WorkoutLoggerUiState())
    val uiState: StateFlow<WorkoutLoggerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var currentPlanId: String? = null

    init {
        loadTodaySession()
    }

    private fun loadTodaySession() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                var streak = 0
                try {
                    val userDoc = db.collection("users").document(userId).get().await()
                    streak = userDoc.toObject(User::class.java)?.streak ?: 0
                } catch (e: Exception) {
                    // Ignore
                }

                val cal = Calendar.getInstance()
                val dayOfWeekAndroid = cal.get(Calendar.DAY_OF_WEEK)
                val todayDayOfWeek = if (dayOfWeekAndroid == Calendar.SUNDAY) 7 else dayOfWeekAndroid - 1

                val plans = repository.getUserWorkoutPlans(userId)
                if (plans.isNotEmpty()) {
                    val plan = plans.firstOrNull { it.active } ?: plans.first()
                    currentPlanId = plan.planId
                    val days = repository.getWorkoutDaysForPlan(userId, plan.planId)
                    val todayDay = days.find { it.dayOfWeek == todayDayOfWeek }

                    if (todayDay != null) {
                        val exercises = repository.getExercisesForDay(userId, plan.planId, todayDay.dayId)
                        val loggerExercises = exercises.map { ex ->
                            val sets = (1..ex.targetSets).map { setNum ->
                                LoggerSetState(
                                    exerciseId = ex.exerciseId,
                                    setNumber = setNum,
                                    weight = ex.targetWeight,
                                    reps = ex.targetReps,
                                    isCompleted = false
                                )
                            }
                            LoggerExerciseState(planExercise = ex, sets = sets)
                        }

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            streakCount = streak,
                            today = todayDay,
                            isRestDay = false,
                            exercises = loggerExercises
                        )
                    } else {
                        // Rest Day
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            streakCount = streak,
                            today = null,
                            isRestDay = true,
                            exercises = emptyList()
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, streakCount = streak, isRestDay = true)
                }
            } else {
                // Mock Mode
                val mockExercises = listOf(
                    PlanExercise("1", "BARBELL BENCH PRESS", 3, 10, 85.0, "90s"),
                    PlanExercise("2", "OVERHEAD PRESS", 3, 8, 52.5, "90s")
                )
                val loggerExercises = mockExercises.map { ex ->
                    val sets = (1..ex.targetSets).map { setNum ->
                        LoggerSetState(
                            exerciseId = ex.exerciseId,
                            setNumber = setNum,
                            weight = ex.targetWeight,
                            reps = ex.targetReps,
                            isCompleted = false
                        )
                    }
                    LoggerExerciseState(planExercise = ex, sets = sets)
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    streakCount = 3,
                    today = WorkoutDay("", "Push Day", 1),
                    isRestDay = false,
                    exercises = loggerExercises
                )
            }
        }
    }

    fun updateSet(exerciseId: String, setId: String, weight: Double, reps: Int) {
        val currentExs = _uiState.value.exercises.toMutableList()
        val exIndex = currentExs.indexOfFirst { it.planExercise.exerciseId == exerciseId }
        if (exIndex != -1) {
            val ex = currentExs[exIndex]
            val setIndex = ex.sets.indexOfFirst { it.setId == setId }
            if (setIndex != -1) {
                val updatedSets = ex.sets.toMutableList()
                updatedSets[setIndex] = updatedSets[setIndex].copy(weight = weight, reps = reps)
                currentExs[exIndex] = ex.copy(sets = updatedSets)
                _uiState.value = _uiState.value.copy(exercises = currentExs)
            }
        }
    }

    fun toggleSetComplete(exerciseId: String, setId: String, context: Context, restTimeString: String) {
        val currentExs = _uiState.value.exercises.toMutableList()
        val exIndex = currentExs.indexOfFirst { it.planExercise.exerciseId == exerciseId }
        if (exIndex != -1) {
            val ex = currentExs[exIndex]
            val setIndex = ex.sets.indexOfFirst { it.setId == setId }
            if (setIndex != -1) {
                val setNode = ex.sets[setIndex]
                val newState = !setNode.isCompleted
                val updatedSets = ex.sets.toMutableList()
                updatedSets[setIndex] = setNode.copy(isCompleted = newState)
                currentExs[exIndex] = ex.copy(sets = updatedSets)
                _uiState.value = _uiState.value.copy(exercises = currentExs)

                if (newState) {
                    startRestTimer(restTimeString, context)
                }
            }
        }
    }

    fun addSet(exerciseId: String) {
        val currentExs = _uiState.value.exercises.toMutableList()
        val exIndex = currentExs.indexOfFirst { it.planExercise.exerciseId == exerciseId }
        if (exIndex != -1) {
            val ex = currentExs[exIndex]
            val newSetNum = ex.sets.size + 1
            val lastSet = ex.sets.lastOrNull()
            val newSet = LoggerSetState(
                exerciseId = exerciseId,
                setNumber = newSetNum,
                weight = lastSet?.weight ?: ex.planExercise.targetWeight,
                reps = lastSet?.reps ?: ex.planExercise.targetReps,
                isCompleted = false
            )
            currentExs[exIndex] = ex.copy(sets = ex.sets + newSet)
            _uiState.value = _uiState.value.copy(exercises = currentExs)
        }
    }

    private fun startRestTimer(restTimeString: String, context: Context) {
        timerJob?.cancel()
        val seconds = try {
            restTimeString.replace(Regex("[^0-9]"), "").toInt()
        } catch (e: Exception) {
            60
        }

        _uiState.value = _uiState.value.copy(
            activeRestSeconds = seconds,
            currentRestString = restTimeString,
            isTimerRunning = true
        )

        timerJob = viewModelScope.launch {
            while (_uiState.value.activeRestSeconds > 0) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    activeRestSeconds = _uiState.value.activeRestSeconds - 1
                )
            }
            // Timer Done
            playRingtone(context)
        }
    }

    fun skipTimer() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(isTimerRunning = false, activeRestSeconds = 0)
    }

    private fun playRingtone(context: Context) {
        try {
            val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val r = RingtoneManager.getRingtone(context, notification)
            r.play()

            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(500, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(500)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun logCompletion(onComplete: () -> Unit) {
        viewModelScope.launch {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                try {
                    // Update Streak
                    val userRef = db.collection("users").document(userId)
                    db.runTransaction { transaction ->
                        val snapshot = transaction.get(userRef)
                        val user = snapshot.toObject(User::class.java)
                        val newStreak = (user?.streak ?: 0) + 1
                        transaction.update(userRef, "streak", newStreak)
                    }.await()

                    // Update Plan Exercise targets based on logged session
                    val planId = currentPlanId
                    val todayId = _uiState.value.today?.dayId
                    if (planId != null && todayId != null) {
                        val updatedExercises = _uiState.value.exercises.map { loggerEx ->
                            val maxWeight = loggerEx.sets.maxOfOrNull { it.weight } ?: loggerEx.planExercise.targetWeight
                            val maxReps = loggerEx.sets.maxOfOrNull { it.reps } ?: loggerEx.planExercise.targetReps
                            val setsCount = loggerEx.sets.size
                            
                            loggerEx.planExercise.copy(
                                targetWeight = maxWeight,
                                targetReps = maxReps,
                                targetSets = setsCount
                            )
                        }
                        repository.saveExercisesForDay(userId, planId, todayId, updatedExercises)
                    }

                    // Add Status
                    val dateStr = LocalDate.now().toString()
                    val dayName = _uiState.value.today?.dayName?.uppercase()
                    val status = DailyStatus(dateStr, "COMPLETED", workoutDayName = dayName ?: "WORKOUT COMPLETED")
                    repository.updateDailyStatus(userId, status)

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            _uiState.value = _uiState.value.copy(isFinished = true)
            onComplete()
        }
    }
}
