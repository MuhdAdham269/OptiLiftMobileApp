package com.adham.optilift.data.data_files

data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val age: Int = 0,
    val experienceLevel: String = "",
    val streak: Int = 0,
    val currentSplit: String = "",
    val daysPerWeek: String = "",
    val profilePictureUrl: String = "",
    val password: String = ""
)