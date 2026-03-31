package com.adham.optilift.data.data_files

data class PlanExercise(
    val exerciseId: String = "",
    val exerciseName: String = "",
    val targetSets: Int = 0,
    val targetReps: Int = 0,
    val targetWeight: Double = 0.0,
    val restTime: String = "60s"
)