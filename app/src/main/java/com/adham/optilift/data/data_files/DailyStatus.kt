package com.adham.optilift.data.data_files

data class DailyStatus(
    val date: String = "", // YYYY-MM-DD
    val statusType: String = "PLANNED", // PLANNED, COMPLETED, EXCUSED, MISSED
    val readinessId: String? = null,
    val workoutDayName: String? = null
)