package com.adham.optilift.data.data_files

data class ReadinessLog(
    val sleep: Float = 0f,
    val fatigue: Float = 0f,
    val soreness: Float = 0f,
    val mental: Float = 0f,
    val score: Float = 0f,
    val date: String = ""
)