package com.suryashakti.presentation.screens.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.data.repository.EnergyRepository
import com.suryashakti.domain.usecase.GenerateSmartSuggestion
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class AIUiState(
    val aiAnalysis: String = "Loading analysis...",
    val isLoading: Boolean = false
)

@HiltViewModel
class AIViewModel @Inject constructor(
    private val energyRepository: EnergyRepository,
    private val generateSmartSuggestion: GenerateSmartSuggestion,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIUiState())
    val uiState: StateFlow<AIUiState> = _uiState

    init {
        loadAnalysis()
    }

    fun loadAnalysis() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val email = prefs.userEmail.first()
                if (email.isEmpty()) {
                    _uiState.value = AIUiState(aiAnalysis = "Please login to see insights.")
                    return@launch
                }

                val log = energyRepository.getLatestLog(email).first()
                if (log != null) {
                    val netEnergy = log.solarGenerated - log.consumed
                    val absNet = kotlin.math.abs(netEnergy)
                    val analysis = buildString {
                        val label = if (netEnergy < 0) "deficit" else "surplus"
                        appendLine(
                            "As Surya-Shakti AI, here are your tips based on today's " +
                            String.format(Locale.US, "%.1f", absNet) + " kWh $label:"
                        )
                        appendLine()
                        if (netEnergy < 0) {
                            val pct = if (log.consumed > 0) String.format(Locale.US, "%.0f", log.solarGenerated / log.consumed * 100) else "0"
                            val solar = String.format(Locale.US, "%.1f", log.solarGenerated)
                            val con = String.format(Locale.US, "%.1f", log.consumed)
                            val net = String.format(Locale.US, "%.1f", absNet)
                            appendLine("1. **Postpone High-Energy Tasks:** Defer heavy appliances like washing machines or dishwashers; your ${solar} kWh output covers only ${pct}% of your current ${con} kWh consumption.")
                            appendLine()
                            appendLine("2. **Check for Obstructions:** Such low generation suggests a possible issue; inspect panels for heavy dust, debris, or shading.")
                            appendLine()
                            append("3. **Minimize Baseload:** Turn off non-essential electronics to reduce the ${net} kWh reliance on the grid.")
                        } else {
                            val surplus = String.format(Locale.US, "%.1f", netEnergy)
                            val bat = log.batteryPercent
                            val batMsg = if (bat > 80) "fully charged, consider exporting excess to grid." else "still charging, avoid heavy grid loads."
                            val weatherMsg = if (log.weatherCondition == "SUNNY")
                                "Excellent solar day — maximize usage between 10AM–3PM."
                            else "Moderate production expected today."
                            appendLine("1. **Run Heavy Appliances Now:** Your surplus of ${surplus} kWh is ideal for washing machine, dishwasher, or EV charging.")
                            appendLine()
                            appendLine("2. **Battery Status:** At ${bat}% — $batMsg")
                            appendLine()
                            val weath = log.weatherCondition.lowercase()
                                .replaceFirstChar { it.uppercase() }
                            append("3. **Today's Weather:** $weath conditions detected. $weatherMsg")
                        }
                    }
                    _uiState.value = AIUiState(aiAnalysis = analysis, isLoading = false)
                } else {
                    _uiState.value = AIUiState(
                        aiAnalysis = "No energy data yet. Please add your first log entry to get AI-powered insights.",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = AIUiState(aiAnalysis = "Unable to load analysis. Please try again.", isLoading = false)
            }
        }
    }

    fun refreshAnalysis() {
        loadAnalysis()
    }
}
