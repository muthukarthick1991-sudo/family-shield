package com.familyshield.app.sync

import android.util.Log
import com.familyshield.app.data.AppUsage
import com.familyshield.app.data.LocationPing
import com.familyshield.app.data.MemberState
import com.familyshield.app.data.SafetyEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Abstraction over the backend. The default implementation logs locally, so the
 * app builds and runs with no configuration. When a valid google-services.json
 * is present, FamilyShieldApp swaps in FirestoreSyncRepository automatically.
 */
interface SyncRepository {
    suspend fun registerMember(groupCode: String, memberId: String, name: String, role: String) {}
    suspend fun pushLocation(groupCode: String, memberId: String, ping: LocationPing)
    suspend fun pushUsage(groupCode: String, memberId: String, usage: List<AppUsage>)
    suspend fun pushEvent(groupCode: String, memberId: String, event: SafetyEvent)

    // Read side (parent). Default: nothing (local-only mode).
    fun observeEvents(groupCode: String): Flow<List<SafetyEvent>> = flowOf(emptyList())
    fun observeMembers(groupCode: String): Flow<List<MemberState>> = flowOf(emptyList())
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

object Sync {
    // Replaced at startup by FirestoreSyncRepository when Firebase is configured.
    @Volatile var repo: SyncRepository = LoggingSyncRepository()
}
