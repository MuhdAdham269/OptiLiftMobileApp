package com.adham.optilift.data.data_files

data class WorkoutPlan(
    val planId: String = "",
    val splitName: String = "", // e.g. "PPL Split"
    var active: Boolean = true
)