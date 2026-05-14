package com.suryashakti.data.local.dao

import androidx.room.*
import com.suryashakti.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}

@Dao
interface EnergyLogDao {
    @Query("SELECT * FROM energy_logs WHERE userEmail = :email ORDER BY createdAt DESC")
    fun getAllLogs(email: String): Flow<List<EnergyLogEntity>>

    @Query("SELECT * FROM energy_logs WHERE userEmail = :email ORDER BY createdAt DESC LIMIT 7")
    fun getRecentLogs(email: String): Flow<List<EnergyLogEntity>>

    @Query("SELECT * FROM energy_logs WHERE userEmail = :email AND date = :date LIMIT 1")
    suspend fun getLogByDate(email: String, date: String): EnergyLogEntity?

    @Query("SELECT * FROM energy_logs WHERE userEmail = :email ORDER BY createdAt DESC LIMIT 1")
    fun getLatestLog(email: String): Flow<EnergyLogEntity?>

    @Query("SELECT * FROM energy_logs WHERE userEmail = :email ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestLogOnce(email: String): EnergyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: EnergyLogEntity)

    @Query("SELECT SUM(solarGenerated) FROM energy_logs WHERE userEmail = :email")
    fun getTotalGenerated(email: String): Flow<Float?>

    @Query("SELECT AVG(solarGenerated) FROM energy_logs WHERE userEmail = :email")
    fun getAvgGenerated(email: String): Flow<Float?>

    @Query("SELECT SUM(exportedToGrid) FROM energy_logs WHERE userEmail = :email")
    fun getTotalExported(email: String): Flow<Float?>

    @Query("SELECT COUNT(*) FROM energy_logs WHERE userEmail = :email")
    fun getLogCount(email: String): Flow<Int>
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings WHERE userEmail = :email ORDER BY date DESC")
    fun getAllSavings(email: String): Flow<List<SavingsEntity>>

    @Query("SELECT SUM(amountSaved) FROM savings WHERE userEmail = :email AND month = :month AND year = :year")
    fun getMonthlySavings(email: String, month: String, year: Int): Flow<Float?>

    @Query("SELECT SUM(amountSaved) FROM savings WHERE userEmail = :email AND year = :year")
    fun getYearlySavings(email: String, year: Int): Flow<Float?>

    @Query("SELECT SUM(amountSaved) FROM savings WHERE userEmail = :email")
    fun getTotalSavings(email: String): Flow<Float?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavings(savings: SavingsEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userEmail = :email ORDER BY timestamp DESC")
    fun getAllNotifications(email: String): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE userEmail = :email AND isRead = 0 ORDER BY timestamp DESC")
    fun getUnreadNotifications(email: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE userEmail = :email AND isRead = 0")
    fun getUnreadCount(email: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE notifications SET isRead = 1 WHERE userEmail = :email")
    suspend fun markAllAsRead(email: String)

    @Delete
    suspend fun deleteNotification(notification: NotificationEntity)
}
