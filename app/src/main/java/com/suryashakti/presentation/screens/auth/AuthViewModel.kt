package com.suryashakti.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.data.local.entity.UserEntity
import com.suryashakti.data.repository.UserRepository
import com.suryashakti.firebase.FirebaseAuthManager
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authManager: FirebaseAuthManager,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    // ================= LOGIN =================
    fun login(email: String, password: String) {

        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(error = "Please fill in all fields")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = AuthUiState(error = "Please enter a valid email address")
            return
        }

        viewModelScope.launch {

            _uiState.value = AuthUiState(isLoading = true)

            val user = userRepository.login(email, password)

            if (user != null) {

                prefs.setLoggedIn(true)
                prefs.setUserEmail(user.email)
                prefs.setUserName(user.fullName)

                _uiState.value = AuthUiState(isSuccess = true)

            } else {

                _uiState.value = AuthUiState(
                    error = "Incorrect email or password"
                )
            }
        }
    }

    // ================= SIGNUP =================
    fun signup(
        fullName: String,
        mobile: String,
        email: String,
        password: String,
        confirmPassword: String,
        solarCapacity: Float,
        rate: Float
    ) {

        when {

            fullName.isBlank() -> {
                _uiState.value = AuthUiState(error = "Full name is required")
                return
            }

            email.isBlank() -> {
                _uiState.value = AuthUiState(error = "Email is required")
                return
            }

            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _uiState.value = AuthUiState(error = "Please enter a valid email address")
                return
            }

            password.isBlank() -> {
                _uiState.value = AuthUiState(error = "Password is required")
                return
            }

            password.length < 6 -> {
                _uiState.value = AuthUiState(error = "Password must be at least 6 characters")
                return
            }

            password != confirmPassword -> {
                _uiState.value = AuthUiState(error = "Passwords do not match")
                return
            }
        }

        viewModelScope.launch {

            _uiState.value = AuthUiState(isLoading = true)

            // ✅ CHECK IF EMAIL ALREADY EXISTS
            val existingUser = userRepository.getUserByEmail(email)

            if (existingUser != null) {
                _uiState.value = AuthUiState(
                    error = "User already exists. Please login."
                )
                return@launch
            }

            // ✅ SAVE USER
            val userEntity = UserEntity(
                fullName = fullName,
                email = email,
                password = password,
                mobile = mobile,
                solarCapacityKW = solarCapacity,
                electricityRatePerUnit = rate,
                location = "India"
            )

            userRepository.insertUser(userEntity)

            prefs.setLoggedIn(true)
            prefs.setUserEmail(email)
            prefs.setUserName(fullName)

            // OPTIONAL Firebase (ignore errors)
            try {
                authManager.signUpWithEmail(email, password)
            } catch (_: Exception) {
            }

            _uiState.value = AuthUiState(isSuccess = true)
        }
    }

    // ================= FORGOT PASSWORD =================
    fun forgotPassword(email: String) {

        if (email.isBlank()) {
            _uiState.value = AuthUiState(error = "Please enter your email first")
            return
        }

        viewModelScope.launch {
            try {
                authManager.sendPasswordResetEmail(email)
                _uiState.value = AuthUiState(
                    error = "Password reset email sent to $email"
                )
            } catch (_: Exception) {
                _uiState.value = AuthUiState(
                    error = "Could not send reset email"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}