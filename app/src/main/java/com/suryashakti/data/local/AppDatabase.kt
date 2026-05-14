package com.suryashakti.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.suryashakti.data.local.dao.*
import com.suryashakti.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Database(
    entities = [UserEntity::class, EnergyLogEntity::class, SavingsEntity::class, NotificationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun energyLogDao(): EnergyLogDao
    abstract fun savingsDao(): SavingsDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "surya_shakti_db"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                seedDatabase(database)
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedDatabase(db: AppDatabase) {
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val calendar = Calendar.getInstance()
            val seedEmail = "priya@example.com"

            // Seed user
            db.userDao().insertUser(
                UserEntity(
                    fullName = "Priya",
                    email = seedEmail,
                    password = "123456",
                    mobile = "9876543210",
                    solarCapacityKW = 3.5f,
                    electricityRatePerUnit = 7.5f,
                    location = "Hyderabad, IN"
                )
            )

            // Seed 7 days of energy logs
            val logs = listOf(
                Triple(14.2f, 9.5f, "SUNNY"),
                Triple(12.8f, 11.0f, "SUNNY"),
                Triple(6.5f, 10.2f, "CLOUDY"),
                Triple(2.1f, 12.5f, "RAINY"),
                Triple(15.0f, 8.0f, "SUNNY"),
                Triple(13.5f, 9.8f, "SUNNY"),
                Triple(11.2f, 10.1f, "CLOUDY")
            )
            val batteries = listOf(80, 65, 40, 20, 95, 88, 72)

            logs.forEachIndexed { index, (solar, consumed, weather) ->
                val currentCal = Calendar.getInstance()
                currentCal.add(Calendar.DAY_OF_YEAR, -index)
                val date = sdf.format(currentCal.time)

                val netEnergy = solar - consumed
                val exported = maxOf(0f, netEnergy)
                
                db.energyLogDao().insertLog(
                    EnergyLogEntity(
                        userEmail = seedEmail,
                        date = date,
                        solarGenerated = solar,
                        consumed = consumed,
                        batteryPercent = batteries[index],
                        weatherCondition = weather,
                        netEnergy = netEnergy,
                        exportedToGrid = exported,
                        createdAt = System.currentTimeMillis() - (index * 86400000L)
                    )
                )
                
                // Seed savings
                val solarUsed = minOf(solar, consumed)
                val rate = 7.5f
                val monthStr = SimpleDateFormat("MMMM", Locale.getDefault()).format(currentCal.time)
                val year = currentCal.get(Calendar.YEAR)

                db.savingsDao().insertSavings(
                    SavingsEntity(
                        userEmail = seedEmail,
                        date = date,
                        solarUnitsUsed = solarUsed,
                        ratePerUnit = rate,
                        amountSaved = solarUsed * rate,
                        month = monthStr,
                        year = year
                    )
                )
            }

            // Seed notifications
            db.notificationDao().insertNotification(
                NotificationEntity(
                    userEmail = seedEmail,
                    title = "High Solar Production",
                    message = "Surplus energy detected! Use heavy appliances now.",
                    type = "HIGH_SOLAR",
                    isRead = false,
                    timestamp = System.currentTimeMillis() - 3600000
                )
            )
            db.notificationDao().insertNotification(
                NotificationEntity(
                    userEmail = seedEmail,
                    title = "Battery Status",
                    message = "Battery is at 95%. Fully charged and ready.",
                    type = "HIGH_SOLAR",
                    isRead = true,
                    timestamp = System.currentTimeMillis() - 7200000
                )
            )
        }
    }
}
