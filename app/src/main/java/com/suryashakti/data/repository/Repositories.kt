package com.suryashakti.data.repository

import com.suryashakti.data.local.dao.*
import com.suryashakti.data.local.entity.*
import com.suryashakti.firebase.FirebaseAuthManager
import com.suryashakti.firebase.FirestoreManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val authManager: FirebaseAuthManager,
    private val firestoreManager: FirestoreManager
) {
    fun getAllUsers(): Flow<List<UserEntity>> = userDao.getAllUsers()
    suspend fun getUserByEmail(email: String): UserEntity? = userDao.getUserByEmail(email)

    suspend fun login(email: String, password: String): UserEntity? {
        val localUser = userDao.login(email, password)
        if (localUser != null) {
            authManager.signInWithEmail(email, password)
        }
        return localUser
    }

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
        val userData = mapOf(
            "fullName" to user.fullName,
            "email" to user.email,
            "mobile" to user.mobile,
            "solarCapacityKW" to user.solarCapacityKW,
            "electricityRatePerUnit" to user.electricityRatePerUnit,
            "location" to user.location,
            "createdAt" to user.createdAt
        )
        authManager.currentUser?.uid?.let { uid ->
            firestoreManager.saveUserData(uid, userData)
        }
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
        val uid = authManager.currentUser?.uid
        if (uid != null) {
            val userData = mapOf(
                "fullName" to user.fullName,
                "mobile" to user.mobile,
                "location" to user.location,
                "solarCapacityKW" to user.solarCapacityKW,
                "electricityRatePerUnit" to user.electricityRatePerUnit
            )
            firestoreManager.saveUserData(uid, userData)
        }
    }

    suspend fun deleteUser(user: UserEntity) = userDao.deleteUser(user)
}

@Singleton
class EnergyRepository @Inject constructor(
    private val energyLogDao: EnergyLogDao,
    private val firestoreManager: FirestoreManager,
    private val authManager: FirebaseAuthManager
) {
    fun getAllLogs(email: String): Flow<List<EnergyLogEntity>> = energyLogDao.getAllLogs(email)
    fun getRecentLogs(email: String): Flow<List<EnergyLogEntity>> = energyLogDao.getRecentLogs(email)
    fun getLatestLog(email: String): Flow<EnergyLogEntity?> = energyLogDao.getLatestLog(email)
    suspend fun getLatestLogOnce(email: String): EnergyLogEntity? = energyLogDao.getLatestLogOnce(email)
    fun getTotalGenerated(email: String): Flow<Float?> = energyLogDao.getTotalGenerated(email)
    fun getAvgGenerated(email: String): Flow<Float?> = energyLogDao.getAvgGenerated(email)
    fun getTotalExported(email: String): Flow<Float?> = energyLogDao.getTotalExported(email)
    fun getLogCount(email: String): Flow<Int> = energyLogDao.getLogCount(email)

    suspend fun insertLog(log: EnergyLogEntity) {
        energyLogDao.insertLog(log)
        val uid = authManager.currentUser?.uid
        if (uid != null) {
            val logData = mapOf(
                "userEmail" to log.userEmail,
                "date" to log.date,
                "solarGenerated" to log.solarGenerated,
                "consumed" to log.consumed,
                "batteryPercent" to log.batteryPercent,
                "weatherCondition" to log.weatherCondition,
                "netEnergy" to log.netEnergy,
                "exportedToGrid" to log.exportedToGrid,
                "createdAt" to log.createdAt
            )
            firestoreManager.syncEnergyLog(uid, logData)
        }
    }
}

@Singleton
class SavingsRepository @Inject constructor(
    private val savingsDao: SavingsDao
) {
    fun getAllSavings(email: String): Flow<List<SavingsEntity>> = savingsDao.getAllSavings(email)
    fun getMonthlySavings(email: String, month: String, year: Int): Flow<Float?> = savingsDao.getMonthlySavings(email, month, year)
    fun getTotalSavings(email: String): Flow<Float?> = savingsDao.getTotalSavings(email)
    fun getYearlySavings(email: String, year: Int): Flow<Float?> = savingsDao.getYearlySavings(email, year)
    suspend fun insertSavings(savings: SavingsEntity) = savingsDao.insertSavings(savings)
}

@Singleton
class NotificationRepository @Inject constructor(
    private val notificationDao: NotificationDao
) {
    fun getAllNotifications(email: String): Flow<List<NotificationEntity>> = notificationDao.getAllNotifications(email)
    fun getUnreadNotifications(email: String): Flow<List<NotificationEntity>> = notificationDao.getUnreadNotifications(email)
    fun getUnreadCount(email: String): Flow<Int> = notificationDao.getUnreadCount(email)
    suspend fun insertNotification(notification: NotificationEntity) = notificationDao.insertNotification(notification)
    suspend fun markAsRead(id: Int) = notificationDao.markAsRead(id)
    suspend fun markAllAsRead(email: String) = notificationDao.markAllAsRead(email)
    suspend fun deleteNotification(notification: NotificationEntity) = notificationDao.deleteNotification(notification)
}
