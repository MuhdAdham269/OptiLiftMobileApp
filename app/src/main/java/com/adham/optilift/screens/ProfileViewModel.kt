package com.adham.optilift.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adham.optilift.data.data_files.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _joinedDate = MutableStateFlow("")
    val joinedDate: StateFlow<String> = _joinedDate.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _updateState = MutableStateFlow<AuthState>(AuthState.Idle)
    val updateState: StateFlow<AuthState> = _updateState.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val uid = currentUser.uid
                    val doc = db.collection("users").document(uid).get().await()
                    val userObj = doc.toObject(User::class.java)
                    _user.value = userObj

                    val creationTimestamp = currentUser.metadata?.creationTimestamp ?: 0L
                    if (creationTimestamp > 0) {
                        val sdf = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
                        _joinedDate.value = sdf.format(Date(creationTimestamp))
                    } else {
                        _joinedDate.value = "Unknown"
                    }
                }
            } catch (e: Exception) {
                // handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProfile(newName: String, newEmail: String, currentPasswordIfAny: String, newPasswordIfAny: String) {
        viewModelScope.launch {
            _updateState.value = AuthState.Loading
            try {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val uid = currentUser.uid

                    if (currentPasswordIfAny.isNotEmpty() || newPasswordIfAny.isNotEmpty()) {
                        if (currentPasswordIfAny.isEmpty() || newPasswordIfAny.isEmpty()) {
                            _updateState.value = AuthState.Error("Please enter both current and new password to change password.")
                            return@launch
                        }
                        try {
                            val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(currentUser.email!!, currentPasswordIfAny)
                            currentUser.reauthenticate(credential).await()
                            currentUser.updatePassword(newPasswordIfAny).await()
                            db.collection("users").document(uid).update("password", newPasswordIfAny).await()
                        } catch (e: Exception) {
                            _updateState.value = AuthState.Error(e.message ?: "Authentication failed. Wrong password?")
                            return@launch
                        }
                    }

                    // Update email in Auth if changed
                    if (newEmail.isNotEmpty() && newEmail != currentUser.email) {
                        currentUser.updateEmail(newEmail).await()
                    }

                    // Update user doc in Firestore
                    val updates = mutableMapOf<String, Any>(
                        "name" to newName,
                        "email" to newEmail
                    )
                    db.collection("users").document(uid).update(updates).await()

                    // Refresh user data local state
                    val newPass = if (newPasswordIfAny.isNotEmpty()) newPasswordIfAny else _user.value?.password ?: ""
                    _user.value = _user.value?.copy(name = newName, email = newEmail, password = newPass)
                    _updateState.value = AuthState.Success
                }
            } catch (e: Exception) {
                _updateState.value = AuthState.Error(e.message ?: "Failed to update profile")
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = AuthState.Idle
    }
    
    fun logout() {
        auth.signOut()
    }
}
