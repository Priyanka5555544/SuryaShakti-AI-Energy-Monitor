package com.suryashakti.presentation.screens.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.data.local.entity.EnergyLogEntity
import com.suryashakti.data.local.entity.SavingsEntity
import com.suryashakti.data.local.entity.NotificationEntity
import com.suryashakti.data.repository.*
import com.suryashakti.domain.usecase.*
import com.suryashakti.util.DateUtils
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LogsUiState(val isLoading: Boolean = false, val isSaved: Boolean = false)

@HiltViewModel
class LogsViewModel @Inject constructor(
    private val energyRepository: EnergyRepository,
    private val savingsRepository: SavingsRepository,
    private val notificationRepository: NotificationRepository,
    private val generateSmartSuggestion: GenerateSmartSuggestion,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogsUiState())
    val uiState: StateFlow<LogsUiState> = _uiState

    @OptIn(ExperimentalCoroutinesApi::class)
    val allLogs: StateFlow<List<EnergyLogEntity>> = prefs.userEmail.flatMapLatest { email ->
        if (email.isEmpty()) flowOf(emptyList())
        else energyRepository.getAllLogs(email)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveLog(date: String, solarGenerated: Float, consumed: Float, batteryPercent: Int, weather: String) {
        viewModelScope.launch {
            _uiState.value = LogsUiState(isLoading = true)
            
            val email = prefs.userEmail.first()
            if (email.isEmpty()) {
                _uiState.value = LogsUiState(isLoading = false)
                return@launch
            }

            val netEnergy = solarGenerated - consumed
            val exported = maxOf(0f, netEnergy)
            val weatherUpper = weather.uppercase()

            energyRepository.insertLog(
                EnergyLogEntity(
                    userEmail = email,
                    date = date,
                    solarGenerated = solarGenerated,
                    consumed = consumed,
                    batteryPercent = batteryPercent,
                    weatherCondition = weatherUpper,
                    netEnergy = netEnergy,
                    exportedToGrid = exported
                )
            )

            // Save savings record
            val solarUsed = minOf(solarGenerated, consumed)
            val rate = 7.5f // Ideally should come from UserEntity
            savingsRepository.insertSavings(
                SavingsEntity(
                    userEmail = email,
                    date = date,
                    solarUnitsUsed = solarUsed,
                    ratePerUnit = rate,
                    amountSaved = solarUsed * rate,
                    month = DateUtils.currentMonth(),
                    year = DateUtils.currentYear()
                )
            )

            // Check trigger rules and create notifications
            val suggestion = generateSmartSuggestion(solarGenerated, consumed, batteryPercent, weatherUpper, exported)
            val notifType = when {
                solarGenerated > consumed * 1.5f -> "HIGH_SOLAR"
                batteryPercent < 20 -> "LOW_BATTERY"
                exported > 2.0f -> "EXCESS_GRID"
                weatherUpper == "RAINY" -> "MAINTENANCE"
                else -> null
            }
            notifType?.let {
                notificationRepository.insertNotification(
                    NotificationEntity(
                        userEmail = email,
                        title = "Energy Alert", 
                        message = suggestion, 
                        type = it
                    )
                )
            }

            _uiState.value = LogsUiState(isSaved = true)
        }
    }

    fun resetSaved() { _uiState.value = LogsUiState() }
}
