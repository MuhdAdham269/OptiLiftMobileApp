package com.adham.optilift.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adham.optilift.data.data_files.User
import com.adham.optilift.data.data_files.WorkoutDay
import com.adham.optilift.data.data_files.WorkoutPlan
import com.adham.optilift.data.repository.WorkoutRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val repository = WorkoutRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun loginWithEmail(email: String, pass: String) {
        if (email.isEmpty() || pass.isEmpty()) {
            _authState.value = AuthState.Error("Fields cannot be empty")
            return
        }
        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email.trim(), pass)
            .addOnSuccessListener {
                _authState.value = AuthState.Success
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState.Error(e.message ?: "Login Failed")
            }
    }

    fun registerWithEmail(
        name: String,
        email: String,
        pass: String,
        ageStr: String,
        experienceLevel: String,
        splitName: String,
        daysPerWeekStr: String,
        selectedDays: List<Boolean>
    ) {
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || ageStr.isEmpty()) {
            _authState.value = AuthState.Error("Please fill all required fields")
            return
        }
        
        val age = ageStr.toIntOrNull() ?: 0

        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email.trim(), pass)
            .addOnSuccessListener { result ->
                val userId = result.user?.uid ?: return@addOnSuccessListener

                val newUser = User(
                    userId = userId,
                    name = name.trim(),
                    email = email.trim(),
                    age = age,
                    experienceLevel = experienceLevel,
                    streak = 0,
                    currentSplit = splitName,
                    daysPerWeek = daysPerWeekStr,
                    password = pass
                )

                viewModelScope.launch {
                    try {
                        db.collection("users").document(userId).set(newUser).await()
                        
                        // Also initialize an empty plan for them based on their split choice
                        val planId = java.util.UUID.randomUUID().toString()
                        val newPlan = WorkoutPlan(
                            planId = planId,
                            splitName = splitName,
                            active = true
                        )
                        
                        val generatedDaysWithExercises = com.adham.optilift.utils.WorkoutTemplates.generateDaysWithExercises(splitName, selectedDays)
                        repository.createInitialWorkoutPlan(userId, newPlan, generatedDaysWithExercises)
                        
                        _authState.value = AuthState.Success
                    } catch (e: Exception) {
                        _authState.value = AuthState.Error(e.message ?: "Database Setup Failed")
                    }
                }
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState.Error(e.message ?: "Registration Failed")
            }
    }
    
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
