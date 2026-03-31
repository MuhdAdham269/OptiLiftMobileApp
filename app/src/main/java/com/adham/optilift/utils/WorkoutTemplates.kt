package com.adham.optilift.utils

import com.adham.optilift.data.data_files.PlanExercise
import com.adham.optilift.data.data_files.WorkoutDay
import java.util.UUID

object WorkoutTemplates {
    fun getTemplatesForSplit(splitName: String): List<List<PlanExercise>> {
        return when (splitName) {
            "Upper-Lower", "Upper-lower" -> listOf(
                // Upper Day
                listOf(
                    PlanExercise(exerciseId = "", exerciseName = "Barbell Bench Press", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "150s"),
                    PlanExercise(exerciseId = "", exerciseName = "Cable Rows", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Lateral Raises", targetSets = 3, targetReps = 15, targetWeight = 0.0, restTime = "90s"),
                    PlanExercise(exerciseId = "", exerciseName = "Dumbbell Curls", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "90s")
                ),
                // Lower Day
                listOf(
                    PlanExercise(exerciseId = "", exerciseName = "Barbell Squat", targetSets = 3, targetReps = 8, targetWeight = 0.0, restTime = "180s"),
                    PlanExercise(exerciseId = "", exerciseName = "Leg Curls", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Leg Extension", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Calf Raises", targetSets = 3, targetReps = 15, targetWeight = 0.0, restTime = "90s")
                )
            )
            "Push-Pull-Legs", "Push-pull-legs" -> listOf(
                // Push Day
                listOf(
                    PlanExercise(exerciseId = "", exerciseName = "Barbell Bench Press", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "150s"),
                    PlanExercise(exerciseId = "", exerciseName = "Overhead Press", targetSets = 3, targetReps = 8, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Triceps Pushdowns", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "90s"),
                    PlanExercise(exerciseId = "", exerciseName = "Lateral Raises", targetSets = 3, targetReps = 15, targetWeight = 0.0, restTime = "90s")
                ),
                // Pull Day
                listOf(
                    PlanExercise(exerciseId = "", exerciseName = "Barbell Rows", targetSets = 3, targetReps = 8, targetWeight = 0.0, restTime = "180s"),
                    PlanExercise(exerciseId = "", exerciseName = "Pull-ups", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Cable Rows", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Dumbbell Curls", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "90s")
                ),
                // Leg Day
                listOf(
                    PlanExercise(exerciseId = "", exerciseName = "Barbell Squat", targetSets = 3, targetReps = 8, targetWeight = 0.0, restTime = "180s"),
                    PlanExercise(exerciseId = "", exerciseName = "Leg Curls", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Leg Extension", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Calf Raises", targetSets = 3, targetReps = 15, targetWeight = 0.0, restTime = "90s")
                )
            )
            else -> listOf(
                // Full-body Day
                listOf(
                    PlanExercise(exerciseId = "", exerciseName = "Barbell Bench Press", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "150s"),
                    PlanExercise(exerciseId = "", exerciseName = "Cable Rows", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "120s"),
                    PlanExercise(exerciseId = "", exerciseName = "Barbell Squat", targetSets = 3, targetReps = 8, targetWeight = 0.0, restTime = "180s"),
                    PlanExercise(exerciseId = "", exerciseName = "Leg Curls", targetSets = 3, targetReps = 12, targetWeight = 0.0, restTime = "120s")
                )
            )
        }
    }

    fun generateDaysWithExercises(splitName: String, selectedDays: List<Boolean>): List<Pair<WorkoutDay, List<PlanExercise>>> {
        val templates = getTemplatesForSplit(splitName)
        val generatedDays = mutableListOf<Pair<WorkoutDay, List<PlanExercise>>>()
        var templateIndex = 0

        selectedDays.forEachIndexed { index, isSelected ->
            if (isSelected) {
                val dayNum = index + 1
                val dayNamePrefix = when(splitName) {
                    "Upper-Lower", "Upper-lower" -> if (templateIndex % 2 == 0) "Upper Day" else "Lower Day"
                    "Push-Pull-Legs", "Push-pull-legs" -> when(templateIndex % 3) {
                        0 -> "Push Day"
                        1 -> "Pull Day"
                        else -> "Leg Day"
                    }
                    else -> "Full-body"
                }

                val dayOfWeekStr = when (dayNum) {
                    1 -> "Monday"
                    2 -> "Tuesday"
                    3 -> "Wednesday"
                    4 -> "Thursday"
                    5 -> "Friday"
                    6 -> "Saturday"
                    7 -> "Sunday"
                    else -> "Day"
                }

                val dayNameStr = "$dayNamePrefix ($dayOfWeekStr)"

                val day = WorkoutDay(
                    dayId = UUID.randomUUID().toString(),
                    dayName = dayNameStr,
                    dayOfWeek = dayNum
                )

                val exercises = templates[templateIndex % templates.size]
                generatedDays.add(Pair(day, exercises))
                templateIndex++
            }
        }

        if (generatedDays.isEmpty()) {
            val dayNamePrefix = when(splitName) {
                "Upper-Lower", "Upper-lower" -> "Upper Day"
                "Push-Pull-Legs", "Push-pull-legs" -> "Push Day"
                else -> "Full-body"
            }
            val day = WorkoutDay(
                dayId = UUID.randomUUID().toString(),
                dayName = "$dayNamePrefix (Start)",
                dayOfWeek = 1
            )
            generatedDays.add(Pair(day, templates[0]))
        }

        return generatedDays
    }
}
