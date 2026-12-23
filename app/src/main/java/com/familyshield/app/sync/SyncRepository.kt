package com.familyshield.app.sync

import android.util.Log
import com.familyshield.app.data.AppUsage
import com.familyshield.app.data.LocationPing
import com.familyshield.app.data.SafetyEvent

/**
 * Abstraction over the cloud backend. The default implementation just logs,
 * so the app builds and runs with zero configuration.
 *
 * To go live, create a Firebase project, drop google-services.json into /app,
 * uncomment the Firebase lines in build.gradle.kts, and implement
 * FirestoreSyncRepository (a stub is provided below).
 */
interface SyncRepository {
    suspend fun pushLocation(groupCode: String, memberId: String, ping: LocationPing)
    suspend fun pushUsage(groupCode: String, memberId: String, usage: List<AppUsage>)
    suspend fun pushEvent(groupCode: String, memberId: String, event: SafetyEvent)
}

class LoggingSyncRepository : SyncRepository {
    override suspend fun pushLocation(groupCode: String, memberId: String, ping: LocationPing) {
        Log.d(TAG, "pushLocation grp=$groupCode member=$memberId $ping")
    }
    override suspend fun pushUsage(groupCode: String, memberId: String, usage: List<AppUsage>) {
        Log.d(TAG, "pushUsage grp=$groupCode member=$memberId apps=${usage.size}")
    }
    override suspend fun pushEvent(groupCode: String, memberId: String, event: SafetyEvent) {
        Log.d(TAG, "pushEvent grp=$groupCode member=$memberId ${event.type} ${event.detail}")
    }
    companion object { private const val TAG = "SyncRepository" }
}

/*
// ---- Firebase Firestore implementation (uncomment after Firebase setup) ----
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : SyncRepository {

    override suspend fun pushLocation(groupCode: String, memberId: String, ping: LocationPing) {
        db.collection("groups").document(groupCode)
            .collection("members").document(memberId)
            .collection("locations").document(ping.timeMillis.toString())
            .set(mapOf(
                "lat" to ping.lat, "lng" to ping.lng,
                "acc" to ping.accuracyM, "t" to ping.timeMillis
            )).await()
    }

    override suspend fun pushUsage(groupCode: String, memberId: String, usage: List<AppUsage>) {
        db.collection("groups").document(groupCode)
            .collection("members").document(memberId)
            .collection("usage").document("today")
            .set(mapOf("apps" to usage.map {
                mapOf("pkg" to it.packageName, "label" to it.label, "ms" to it.foregroundMillis)
            }, "updated" to System.currentTimeMillis())).await()
    }
}
*/

object Sync {
    // Swap to FirestoreSyncRepository() once Firebase is configured.
    val repo: SyncRepository = LoggingSyncRepository()
}
