package com.adham.optilift.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.adham.optilift.data.data_files.*
import kotlinx.coroutines.tasks.await

class WorkoutRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun createInitialWorkoutPlan(
        userId: String,
        plan: WorkoutPlan,
        daysWithExercises: List<Pair<WorkoutDay, List<PlanExercise>>>
    ) {
        // 1. Create the Plan Document
        val planRef = db.collection("users").document(userId)
            .collection("plans").document(plan.planId)

        planRef.set(plan).await()

        // 2. Create the Day Documents under that Plan
        for ((day, exercises) in daysWithExercises) {
            val dayRef = planRef.collection("days").document(day.dayId)
            dayRef.set(day).await()

            // 3. Create multiple Exercise Documents under that Day
            for (exercise in exercises) {
                val docRef = dayRef.collection("plan_exercises").document()
                val exerciseDto = exercise.copy(exerciseId = docRef.id)
                docRef.set(exerciseDto).await()
            }
        }
    }


    fun updateDailyStatus(userId: String, status: DailyStatus) {
        // Use the date as the document ID so it's easy to find for the calendar
        db.collection("users").document(userId)
            .collection("calendar").document(status.date)
            .set(status)
    }

    suspend fun getUserWorkoutPlans(userId: String): List<WorkoutPlan> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("plans")
                .get().await()
            snapshot.toObjects(WorkoutPlan::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getWorkoutDaysForPlan(userId: String, planId: String): List<WorkoutDay> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("plans").document(planId)
                .collection("days")
                .get().await()
            snapshot.toObjects(WorkoutDay::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getExercisesForDay(userId: String, planId: String, dayId: String): List<PlanExercise> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("plans").document(planId)
                .collection("days").document(dayId)
                .collection("plan_exercises")
                .get().await()
            snapshot.toObjects(PlanExercise::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getCalendarStatus(userId: String): List<DailyStatus> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("calendar")
                .get().await()
            snapshot.toObjects(DailyStatus::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    suspend fun saveExercisesForDay(userId: String, planId: String, dayId: String, exercises: List<PlanExercise>) {
        try {
            val exercisesRef = db.collection("users").document(userId)
                .collection("plans").document(planId)
                .collection("days").document(dayId)
                .collection("plan_exercises")
            
            // First clear existing if we want a full update (or we could just use set)
            val oldExercises = exercisesRef.get().await()
            for (doc in oldExercises.documents) {
                doc.reference.delete().await()
            }
            
            // Add new ones
            for (exercise in exercises) {
                val docRef = if (exercise.exerciseId.isNotEmpty()) exercisesRef.document(exercise.exerciseId) else exercisesRef.document()
                val updatedEx = if (exercise.exerciseId.isEmpty()) exercise.copy(exerciseId = docRef.id) else exercise
                docRef.set(updatedEx).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun saveDayInfo(userId: String, planId: String, day: WorkoutDay) {
        try {
            db.collection("users").document(userId)
                .collection("plans").document(planId)
                .collection("days").document(day.dayId)
                .set(day).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun saveReadinessLog(userId: String, log: ReadinessLog) {
        try {
            db.collection("users").document(userId)
                .collection("readiness_logs").document(log.date)
                .set(log).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getReadinessLogs(userId: String): List<ReadinessLog> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("readiness_logs")
                .get().await()
            snapshot.toObjects(ReadinessLog::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}