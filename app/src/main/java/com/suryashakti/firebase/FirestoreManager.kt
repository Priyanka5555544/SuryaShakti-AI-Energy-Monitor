package com.suryashakti.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreManager @Inject constructor() {

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    suspend fun syncEnergyLog(
        userId: String,
        logData: Map<String, Any>
    ): Result<Unit> {

        return try {

            db.collection("users")
                .document(userId)
                .collection("energy_logs")
                .add(logData)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {

            Result.failure(e)
        }
    }

    suspend fun saveUserData(
        userId: String,
        userData: Map<String, Any>
    ): Result<Unit> {

        return try {

            db.collection("users")
                .document(userId)
                .set(userData)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {

            Result.failure(e)
        }
    }
}

class FCMService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {

        super.onMessageReceived(message)

        val title = message.notification?.title
        val body = message.notification?.body

        println("Notification Title: $title")
        println("Notification Body: $body")
    }

    override fun onNewToken(token: String) {

        super.onNewToken(token)

        println("FCM Token: $token")

        // Later you can save token to Firestore
    }
}