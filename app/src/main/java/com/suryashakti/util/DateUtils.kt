package com.suryashakti.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    private val monthSdf = SimpleDateFormat("MMMM", Locale.getDefault())
    private val displaySdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())

    fun today(): String = sdf.format(Date())
    fun currentMonth(): String = monthSdf.format(Date())
    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)
    fun formatDisplay(date: String): String {
        return try { displaySdf.format(sdf.parse(date)!!) } catch (e: Exception) { date }
    }
    fun getRelativeTime(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        return when {
            diff < 60_000 -> "Just now"
            diff < 3_600_000 -> "${diff / 60_000} min ago"
            diff < 86_400_000 -> "${diff / 3_600_000} hours ago"
            else -> "${diff / 86_400_000} days ago"
        }
    }
}

object Constants {
    const val INDIA_GRID_EMISSION_FACTOR = 0.82f
    const val DEFAULT_RATE_PER_UNIT = 7.5f
}
