package com.suryashakti.domain.usecase

import javax.inject.Inject

class CalculateNetEnergy @Inject constructor() {
    operator fun invoke(solarGenerated: Float, consumed: Float): Float =
        solarGenerated - consumed
}

class CalculateSavings @Inject constructor() {
    operator fun invoke(solarGenerated: Float, consumed: Float, ratePerUnit: Float): Float =
        minOf(solarGenerated, consumed) * ratePerUnit
}

class CalculateGreenScore @Inject constructor() {
    operator fun invoke(solarGenerated: Float, totalConsumed: Float): Int {
        if (totalConsumed == 0f) return 0
        return (minOf(solarGenerated, totalConsumed) / totalConsumed * 100).toInt().coerceIn(0, 100)
    }
}

class CalculateExportToGrid @Inject constructor() {
    operator fun invoke(solarGenerated: Float, consumed: Float): Float =
        maxOf(0f, solarGenerated - consumed)
}

class CalculateCarbonReduction @Inject constructor() {
    // India grid emission factor: 0.82 kg CO2/kWh
    operator fun invoke(solarGenerated: Float): Float = solarGenerated * 0.82f
}

class GenerateSmartSuggestion @Inject constructor() {
    operator fun invoke(
        solarGenerated: Float,
        consumed: Float,
        batteryPercent: Int,
        weatherCondition: String,
        exportedToGrid: Float
    ): String {
        return when {
            solarGenerated > consumed * 1.5f ->
                "Surplus energy detected! Use heavy appliances now."
            batteryPercent < 20 ->
                "Low battery – reduce consumption to save energy."
            exportedToGrid > 2.0f ->
                "You are exporting ${String.format(java.util.Locale.US, "%.1f", exportedToGrid)} kWh to grid! Earn credits."
            weatherCondition == "RAINY" ->
                "Low solar today – switch to grid-saving mode."
            batteryPercent > 80 && solarGenerated > 5f ->
                "Great solar day! Battery fully charged at $batteryPercent%."
            else ->
                "Solar system running normally. ${String.format(java.util.Locale.US, "%.1f", solarGenerated)} kWh generated today."
        }
    }
}
