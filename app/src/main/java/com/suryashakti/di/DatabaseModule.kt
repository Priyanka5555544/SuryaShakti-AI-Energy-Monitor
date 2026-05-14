package com.suryashakti.di

import android.content.Context
import androidx.room.Room
import com.suryashakti.data.local.AppDatabase
import com.suryashakti.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getInstance(context)

    @Provides fun provideUserDao(db: AppDatabase): UserDao = db.userDao()
    @Provides fun provideEnergyLogDao(db: AppDatabase): EnergyLogDao = db.energyLogDao()
    @Provides fun provideSavingsDao(db: AppDatabase): SavingsDao = db.savingsDao()
    @Provides fun provideNotificationDao(db: AppDatabase): NotificationDao = db.notificationDao()
}
