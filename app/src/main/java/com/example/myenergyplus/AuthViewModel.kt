package com.example.myenergyplus

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    var isLoggedIn by mutableStateOf(auth.currentUser != null)
        private set

    var errorMessage by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    // ✅ CLEAR ERROR
    fun clearError() {
        errorMessage = ""
    }

    // =========================
    // 🔐 LOGIN
    // =========================
    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (isLoading) return

        clearError()
        isLoading = true

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                isLoading = false

                if (task.isSuccessful) {
                    isLoggedIn = true
                    onSuccess()
                } else {
                    errorMessage = task.exception?.message ?: "Login failed"
                }
            }
    }

    // =========================
    // 📝 SIGNUP
    // =========================
    fun signup(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (isLoading) return

        clearError()
        isLoading = true

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                isLoading = false

                if (task.isSuccessful) {

                    auth.signOut()
                    isLoggedIn = false

                    onSuccess()

                } else {
                    errorMessage = task.exception?.message ?: "Signup failed"
                }
            }
    }

    // =========================
    // 🔑 FORGOT PASSWORD
    // =========================
    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        if (email.isBlank()) {
            onResult(false, "Please enter your email first")
            return
        }
        if (isLoading) return  // 👈 prevent spam tap
        isLoading = true

        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                isLoading = false
                onResult(true, "✅ Password reset email sent! Check your inbox.")
            }
            .addOnFailureListener {
                isLoading = false
                onResult(false, it.message ?: "Failed to send password reset email")
            }
    }

    // =========================
    // 🚪 LOGOUT
    // =========================
    fun logout() {
        auth.signOut()
        isLoggedIn = false
    }
}