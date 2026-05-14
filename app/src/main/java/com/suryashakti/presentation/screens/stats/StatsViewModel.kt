package com.suryashakti.presentation.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.data.local.entity.EnergyLogEntity
import com.suryashakti.data.repository.EnergyRepository
import com.suryashakti.data.repository.SavingsRepository
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class StatsUiState(
    val recentLogs: List<EnergyLogEntity> = emptyList(),
    val totalGenerated: Float = 0f,
    val totalExported: Float = 0f,
    val totalSavings: Float = 0f
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val energyRepository: EnergyRepository,
    private val savingsRepository: SavingsRepository,
    private val prefs: PreferencesManager
) : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<StatsUiState> = prefs.userEmail.flatMapLatest { email ->
        if (email.isEmpty()) {
            flowOf(StatsUiState())
        } else {
            combine(
                energyRepository.getRecentLogs(email),
                energyRepository.getTotalGenerated(email),
                energyRepository.getTotalExported(email),
                savingsRepository.getTotalSavings(email)
            ) { logs, total, exported, savings ->
                StatsUiState(
                    recentLogs = logs,
                    totalGenerated = total ?: 0f,
                    totalExported = exported ?: 0f,
                    totalSavings = savings ?: 0f
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())
}
