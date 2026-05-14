package com.suryashakti.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.data.local.entity.UserEntity
import com.suryashakti.data.repository.UserRepository
import com.suryashakti.firebase.FirebaseAuthManager
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: UserEntity? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authManager: FirebaseAuthManager,
    private val prefs: PreferencesManager
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ProfileUiState> = prefs.userEmail.flatMapLatest { email ->
        if (email.isEmpty()) {
            flowOf(ProfileUiState())
        } else {
            userRepository.getAllUsers()
                .map { users ->
                    ProfileUiState(user = users.find { it.email == email })
                }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ProfileUiState(isLoading = true)
    )

    fun logout() {
        viewModelScope.launch {
            authManager.signOut()
            prefs.setLoggedIn(false)
            prefs.setUserEmail("")
            prefs.setUserName("")
        }
    }

    fun updateProfile(name: String, mobile: String, location: String) {
        viewModelScope.launch {
            uiState.value.user?.let { user ->
                userRepository.updateUser(
                    user.copy(
                        fullName = name,
                        mobile = mobile,
                        location = location
                    )
                )
                prefs.setUserName(name)
            }
        }
    }

    fun updateSolarCapacity(capacity: Float) {
        viewModelScope.launch {
            uiState.value.user?.let { user ->
                userRepository.updateUser(
                    user.copy(solarCapacityKW = capacity)
                )
            }
        }
    }

    fun updateElectricityRate(rate: Float) {
        viewModelScope.launch {
            uiState.value.user?.let { user ->
                userRepository.updateUser(
                    user.copy(electricityRatePerUnit = rate)
                )
            }
        }
    }
}
