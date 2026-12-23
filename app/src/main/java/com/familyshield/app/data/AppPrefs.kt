package com.familyshield.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "family_shield")

/**
 * Local, on-device source of truth for role, pairing and consent.
 * Consent is stored here so the app can prove the user opted in before
 * any collector ever runs.
 */
class AppPrefs(private val context: Context) {

    private object Keys {
        val ROLE = stringPreferencesKey("role")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val GROUP_CODE = stringPreferencesKey("group_code")
        val MEMBER_ID = stringPreferencesKey("member_id")

        val C_LOCATION = booleanPreferencesKey("c_location")
        val C_APP_USAGE = booleanPreferencesKey("c_app_usage")
        val C_SCREEN_TIME = booleanPreferencesKey("c_screen_time")
        val C_GEOFENCE = booleanPreferencesKey("c_geofence")
        val C_CONTROLS = booleanPreferencesKey("c_controls")
        val C_AT = longPreferencesKey("c_at")
        val C_BY = stringPreferencesKey("c_by")

        val SHARING_PAUSED = booleanPreferencesKey("sharing_paused")
    }

    val role: Flow<Role> = context.dataStore.data.map {
        when (it[Keys.ROLE]) {
            "PARENT" -> Role.PARENT
            "CHILD" -> Role.CHILD
            else -> Role.UNSET
        }
    }

    val displayName: Flow<String> = context.dataStore.data.map { it[Keys.DISPLAY_NAME] ?: "" }
    val groupCode: Flow<String> = context.dataStore.data.map { it[Keys.GROUP_CODE] ?: "" }
    val memberId: Flow<String> = context.dataStore.data.map { it[Keys.MEMBER_ID] ?: "" }
    val sharingPaused: Flow<Boolean> = context.dataStore.data.map { it[Keys.SHARING_PAUSED] ?: false }

    val consent: Flow<SharingConsent> = context.dataStore.data.map {
        SharingConsent(
            location = it[Keys.C_LOCATION] ?: false,
            appUsage = it[Keys.C_APP_USAGE] ?: false,
            screenTime = it[Keys.C_SCREEN_TIME] ?: false,
            geofenceAlerts = it[Keys.C_GEOFENCE] ?: false,
            parentalControls = it[Keys.C_CONTROLS] ?: false,
            acceptedAtMillis = it[Keys.C_AT] ?: 0L,
            acceptedByName = it[Keys.C_BY] ?: ""
        )
    }

    suspend fun setRole(role: Role) = context.dataStore.edit { it[Keys.ROLE] = role.name }
    suspend fun setDisplayName(name: String) = context.dataStore.edit { it[Keys.DISPLAY_NAME] = name }
    suspend fun setGroupCode(code: String) = context.dataStore.edit { it[Keys.GROUP_CODE] = code }
    suspend fun setMemberId(id: String) = context.dataStore.edit { it[Keys.MEMBER_ID] = id }
    suspend fun setSharingPaused(paused: Boolean) =
        context.dataStore.edit { it[Keys.SHARING_PAUSED] = paused }

    suspend fun saveConsent(c: SharingConsent) = context.dataStore.edit {
        it[Keys.C_LOCATION] = c.location
        it[Keys.C_APP_USAGE] = c.appUsage
        it[Keys.C_SCREEN_TIME] = c.screenTime
        it[Keys.C_GEOFENCE] = c.geofenceAlerts
        it[Keys.C_CONTROLS] = c.parentalControls
        it[Keys.C_AT] = c.acceptedAtMillis
        it[Keys.C_BY] = c.acceptedByName
    }

    suspend fun clearAll() = context.dataStore.edit { it.clear() }
}
