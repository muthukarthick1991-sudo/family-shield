package com.familyshield.app.sync

import com.familyshield.app.data.AppUsage
import com.familyshield.app.data.LocationPing
import com.familyshield.app.data.MemberState
import com.familyshield.app.data.SafetyEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Live cloud sync via Cloud Firestore. Used automatically when the app has a
 * valid google-services.json. Anonymous auth is used so Firestore rules can
 * scope each member to their own documents.
 *
 * Data model:
 *   groups/{code}/members/{id}                -> {name, role, lat, lng, lastSeen, battery}
 *   groups/{code}/members/{id}/usage/today    -> {apps:[...]}
 *   groups/{code}/events/{autoId}             -> {type, detail, lat, lng, t, memberId}
 */
class FirestoreSyncRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : SyncRepository {

    private suspend fun ensureAuth() {
        if (auth.currentUser == null) auth.signInAnonymously().await()
    }

    override suspend fun registerMember(groupCode: String, memberId: String, name: String, role: String) {
        ensureAuth()
        db.collection("groups").document(groupCode)
            .collection("members").document(memberId)
            .set(mapOf("name" to name, "role" to role, "lastSeen" to System.currentTimeMillis()),
                SetOptions.merge()).await()
    }

    override suspend fun pushLocation(groupCode: String, memberId: String, ping: LocationPing) {
        ensureAuth()
        db.collection("groups").document(groupCode)
            .collection("members").document(memberId)
            .set(
                mapOf(
                    "lat" to ping.lat, "lng" to ping.lng,
                    "accuracy" to ping.accuracyM, "lastSeen" to ping.timeMillis
                ),
                SetOptions.merge()
            ).await()
    }

    override suspend fun pushUsage(groupCode: String, memberId: String, usage: List<AppUsage>) {
        ensureAuth()
        db.collection("groups").document(groupCode)
            .collection("members").document(memberId)
            .collection("usage").document("today")
            .set(
                mapOf(
                    "updated" to System.currentTimeMillis(),
                    "apps" to usage.take(50).map {
                        mapOf("pkg" to it.packageName, "label" to it.label, "ms" to it.foregroundMillis)
                    }
                )
            ).await()
    }

    override suspend fun pushEvent(groupCode: String, memberId: String, event: SafetyEvent) {
        ensureAuth()
        db.collection("groups").document(groupCode)
            .collection("events").add(
                mapOf(
                    "type" to event.type, "detail" to event.detail,
                    "lat" to event.lat, "lng" to event.lng,
                    "t" to event.timeMillis, "memberId" to memberId
                )
            ).await()
        if (event.type == "LOW_BATTERY") {
            val pct = event.detail.filter { it.isDigit() }.toIntOrNull()
            if (pct != null) {
                db.collection("groups").document(groupCode)
                    .collection("members").document(memberId)
                    .set(mapOf("battery" to pct), SetOptions.merge()).await()
            }
        }
    }

    override fun observeEvents(groupCode: String): Flow<List<SafetyEvent>> = callbackFlow {
        val reg = db.collection("groups").document(groupCode)
            .collection("events")
            .orderBy("t", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { d ->
                    runCatching {
                        SafetyEvent(
                            type = d.getString("type") ?: return@mapNotNull null,
                            detail = d.getString("detail") ?: "",
                            lat = d.getDouble("lat"),
                            lng = d.getDouble("lng"),
                            timeMillis = d.getLong("t") ?: 0L
                        )
                    }.getOrNull()
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    override fun observeMembers(groupCode: String): Flow<List<MemberState>> = callbackFlow {
        val reg = db.collection("groups").document(groupCode)
            .collection("members")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.map { d ->
                    MemberState(
                        memberId = d.id,
                        displayName = d.getString("name") ?: d.id,
                        lat = d.getDouble("lat"),
                        lng = d.getDouble("lng"),
                        lastSeenMillis = d.getLong("lastSeen") ?: 0L,
                        batteryPct = d.getLong("battery")?.toInt()
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }
}
