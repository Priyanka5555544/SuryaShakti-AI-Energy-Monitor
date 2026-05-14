package com.suryashakti.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.data.local.entity.EnergyLogEntity
import com.suryashakti.data.local.entity.UserEntity
import com.suryashakti.data.repository.*
import com.suryashakti.domain.usecase.*
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class HomeUiState(
    val user: UserEntity? = null,
    val latestLog: EnergyLogEntity? = null,
    val totalGenerated: Float = 0f,
    val avgGenerated: Float = 0f,
    val totalExported: Float = 0f,
    val unreadCount: Int = 0,
    val suggestion: String = "",
    val greenScore: Int = 0
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val energyRepository: EnergyRepository,
    private val notificationRepository: NotificationRepository,
    private val generateSmartSuggestion: GenerateSmartSuggestion,
    private val calculateGreenScore: CalculateGreenScore,
    private val prefs: PreferencesManager
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = prefs.userEmail.flatMapLatest { email ->
        if (email.isEmpty()) {
            flowOf(HomeUiState())
        } else {
            combine(
                userRepository.getAllUsers().map { users -> users.find { it.email == email } },
                energyRepository.getLatestLog(email),
                energyRepository.getTotalGenerated(email),
                energyRepository.getAvgGenerated(email),
                notificationRepository.getUnreadCount(email)
            ) { user, log, total, avg, unread ->
                val suggestion = if (log != null) {
                    generateSmartSuggestion(
                        log.solarGenerated,
                        log.consumed,
                        log.batteryPercent,
                        log.weatherCondition,
                        log.exportedToGrid
                    )
                } else {
                    "Welcome! Log your first energy data."
                }

                val greenScore = if (log != null) {
                    calculateGreenScore(log.solarGenerated, log.consumed)
                } else 0

                HomeUiState(
                    user = user,
                    latestLog = log,
                    totalGenerated = total ?: 0f,
                    avgGenerated = avg ?: 0f,
                    unreadCount = unread,
                    suggestion = suggestion,
                    greenScore = greenScore
                )
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HomeUiState()
    )
}
