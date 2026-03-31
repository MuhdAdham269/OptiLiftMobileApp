package com.adham.optilift.data.data_files

data class WorkoutDay(
    val dayId: String = "",
    val dayName: String = "", // e.g. "Push A"
    val dayOfWeek: Int = 1    // 1=Mon, 7=Sun
)