package com.suryashakti.di

import com.suryashakti.firebase.FirebaseAuthManager
import com.suryashakti.firebase.FirestoreManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuthManager(): FirebaseAuthManager = FirebaseAuthManager()

    @Provides
    @Singleton
    fun provideFirestoreManager(): FirestoreManager = FirestoreManager()
}
