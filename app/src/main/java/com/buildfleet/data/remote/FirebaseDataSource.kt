package com.buildfleet.data.remote

import com.buildfleet.data.model.FirestoreCollections
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Abstraction for cloud backend (Firebase Authentication, Cloud Firestore, Firebase Storage).
 *
 * When `google-services.json` is added and Firebase dependencies are enabled in `app/build.gradle.kts`,
 * bind a live `FirebaseRemoteDataSource` in `AppModule`. Until then, BuildFleet operates cleanly in
 * offline-first Room + demo mode so every screen and flow stays fully interactive.
 */
interface RemoteDataSource {
    val isCloudConfigured: Boolean
    val backendModeLabel: String
    val collections: List<String>
    suspend fun syncStatusMessage(): String
}

@Singleton
class DemoFirebaseFallbackDataSource @Inject constructor() : RemoteDataSource {
    override val isCloudConfigured: Boolean = false
    override val backendModeLabel: String = "Demo Mode (Local Room DB)"
    override val collections: List<String> = listOf(
        FirestoreCollections.USERS,
        FirestoreCollections.EQUIPMENT,
        FirestoreCollections.OWNERS,
        FirestoreCollections.BOOKINGS,
        FirestoreCollections.RENTAL_REQUESTS,
        FirestoreCollections.RENTAL_PROGRESS,
        FirestoreCollections.EARNINGS,
        FirestoreCollections.NOTIFICATIONS,
        FirestoreCollections.LOCATIONS,
        FirestoreCollections.REVIEWS
    )

    override suspend fun syncStatusMessage(): String =
        "Running in local demo mode. Add google-services.json to enable live Firebase sync."
}
