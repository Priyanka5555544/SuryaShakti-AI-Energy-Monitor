package com.suryashakti.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val email: String,
    val password: String,
    val mobile: String = "",
    val solarCapacityKW: Float = 3.5f,
    val electricityRatePerUnit: Float = 7.5f,
    val location: String = "",
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "energy_logs")
data class EnergyLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String, // ✅ Added for multi-user support
    val date: String,
    val solarGenerated: Float,
    val consumed: Float,
    val batteryPercent: Int,
    val weatherCondition: String,
    val netEnergy: Float = solarGenerated - consumed,
    val exportedToGrid: Float = maxOf(0f, solarGenerated - consumed),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings")
data class SavingsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String, // ✅ Added for multi-user support
    val date: String,
    val solarUnitsUsed: Float,
    val ratePerUnit: Float,
    val amountSaved: Float,
    val month: String,
    val year: Int
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String, // ✅ Added for multi-user support
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
