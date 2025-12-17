package com.example.portfoliogenerator.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Represents the different states of the UI during authentication
sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authUiState: StateFlow<AuthUiState> = _authUiState

    fun registerUser(name: String, email: String, password: String) {
        _authUiState.value = AuthUiState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    if (firebaseUser != null) {
                        val user = hashMapOf("name" to name, "email" to email)
                        db.collection("users").document(firebaseUser.uid)
                            .set(user)
                            .addOnSuccessListener { _authUiState.value = AuthUiState.Success }
                            .addOnFailureListener { e -> _authUiState.value = AuthUiState.Error(e.message ?: "Database error") }
                    } else {
                        _authUiState.value = AuthUiState.Error("User creation failed.")
                    }
                } else {
                    _authUiState.value = AuthUiState.Error(task.exception?.message ?: "Registration failed.")
                }
            }
    }

    fun loginUser(email: String, password: String) {
        _authUiState.value = AuthUiState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authUiState.value = AuthUiState.Success
                } else {
                    _authUiState.value = AuthUiState.Error(task.exception?.message ?: "Invalid email or password.")
                }
            }
    }

    // Resets the state to Idle, e.g., after an error has been shown
    fun resetAuthState() {
        _authUiState.value = AuthUiState.Idle
    }
}
