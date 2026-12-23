package com.familyshield.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.rulesStore by preferencesDataStore(name = "family_rules")

/**
 * Stores the enforced rules on the child device. In a cloud build these are
 * written by the parent and synced down; the enforcement logic reads them here
 * either way. All rules are visible to the child in the app.
 */
class FamilyRulesStore(private val context: Context) {

    private object K {
        val LIMITS = stringPreferencesKey("limits_json")        // [{"p":pkg,"l":label,"m":min}]
        val BLOCKED = stringPreferencesKey("blocked_json")       // ["pkg", ...]
        val DT_ENABLED = booleanPreferencesKey("dt_enabled")
        val DT_START = intPreferencesKey("dt_start")
        val DT_END = intPreferencesKey("dt_end")
        val BONUS_MIN = intPreferencesKey("bonus_min")
        val BONUS_DATE = stringPreferencesKey("bonus_date")
        val FILTER = booleanPreferencesKey("content_filter")
        val GEOFENCES = stringPreferencesKey("geofences_json") // [{"id","label","lat","lng","r"}]
        val CONTACTS = stringPreferencesKey("contacts_json")   // [{"n","p"}]
    }

    val rules: Flow<FamilyRules> = context.rulesStore.data.map { p ->
        FamilyRules(
            limits = parseLimits(p[K.LIMITS]),
            blockedApps = parseStringArray(p[K.BLOCKED]),
            downtime = Downtime(
                enabled = p[K.DT_ENABLED] ?: false,
                startMinuteOfDay = p[K.DT_START] ?: (21 * 60),
                endMinuteOfDay = p[K.DT_END] ?: (6 * 60)
            ),
            bonusMinutesToday = p[K.BONUS_MIN] ?: 0,
            bonusDate = p[K.BONUS_DATE] ?: "",
            contentFilterEnabled = p[K.FILTER] ?: false,
            geofences = parseGeofences(p[K.GEOFENCES]),
            approvedContacts = parseContacts(p[K.CONTACTS])
        )
    }

    suspend fun upsertLimit(limit: AppLimit) = context.rulesStore.edit { p ->
        val list = parseLimits(p[K.LIMITS]).filterNot { it.packageName == limit.packageName } + limit
        p[K.LIMITS] = limitsToJson(list)
    }

    suspend fun removeLimit(pkg: String) = context.rulesStore.edit { p ->
        val list = parseLimits(p[K.LIMITS]).filterNot { it.packageName == pkg }
        p[K.LIMITS] = limitsToJson(list)
    }

    suspend fun setBlockedApps(pkgs: List<String>) = context.rulesStore.edit { p ->
        p[K.BLOCKED] = JSONArray(pkgs).toString()
    }

    suspend fun toggleBlockedApp(pkg: String) = context.rulesStore.edit { p ->
        val cur = parseStringArray(p[K.BLOCKED]).toMutableList()
        if (cur.contains(pkg)) cur.remove(pkg) else cur.add(pkg)
        p[K.BLOCKED] = JSONArray(cur).toString()
    }

    suspend fun setDowntime(dt: Downtime) = context.rulesStore.edit { p ->
        p[K.DT_ENABLED] = dt.enabled
        p[K.DT_START] = dt.startMinuteOfDay
        p[K.DT_END] = dt.endMinuteOfDay
    }

    suspend fun grantBonusMinutes(minutes: Int) = context.rulesStore.edit { p ->
        val today = todayKey()
        val existing = if (p[K.BONUS_DATE] == today) (p[K.BONUS_MIN] ?: 0) else 0
        p[K.BONUS_MIN] = (existing + minutes).coerceAtLeast(0)
        p[K.BONUS_DATE] = today
    }

    suspend fun setContentFilter(enabled: Boolean) = context.rulesStore.edit { p ->
        p[K.FILTER] = enabled
    }

    suspend fun addGeofence(g: Geofence) = context.rulesStore.edit { p ->
        val list = parseGeofences(p[K.GEOFENCES]).filterNot { it.id == g.id } + g
        p[K.GEOFENCES] = geofencesToJson(list)
    }

    suspend fun removeGeofence(id: String) = context.rulesStore.edit { p ->
        val list = parseGeofences(p[K.GEOFENCES]).filterNot { it.id == id }
        p[K.GEOFENCES] = geofencesToJson(list)
    }

    suspend fun addContact(c: ApprovedContact) = context.rulesStore.edit { p ->
        val list = parseContacts(p[K.CONTACTS]).filterNot { it.phone == c.phone } + c
        p[K.CONTACTS] = contactsToJson(list)
    }

    suspend fun removeContact(phone: String) = context.rulesStore.edit { p ->
        val list = parseContacts(p[K.CONTACTS]).filterNot { it.phone == phone }
        p[K.CONTACTS] = contactsToJson(list)
    }

    // --- helpers ---
    private fun geofencesToJson(list: List<Geofence>): String {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("label", it.label)
                .put("lat", it.lat).put("lng", it.lng).put("r", it.radiusM.toDouble()))
        }
        return arr.toString()
    }

    private fun parseGeofences(s: String?): List<Geofence> {
        if (s.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(s)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                Geofence(o.getString("id"), o.getString("label"),
                    o.getDouble("lat"), o.getDouble("lng"), o.getDouble("r").toFloat())
            }
        }.getOrDefault(emptyList())
    }

    private fun contactsToJson(list: List<ApprovedContact>): String {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("n", it.name).put("p", it.phone)) }
        return arr.toString()
    }

    private fun parseContacts(s: String?): List<ApprovedContact> {
        if (s.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(s)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                ApprovedContact(o.getString("n"), o.getString("p"))
            }
        }.getOrDefault(emptyList())
    }

    private fun limitsToJson(list: List<AppLimit>): String {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("p", it.packageName).put("l", it.label).put("m", it.dailyLimitMinutes))
        }
        return arr.toString()
    }

    private fun parseLimits(s: String?): List<AppLimit> {
        if (s.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(s)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                AppLimit(o.getString("p"), o.optString("l", o.getString("p")), o.getInt("m"))
            }
        }.getOrDefault(emptyList())
    }

    private fun parseStringArray(s: String?): List<String> {
        if (s.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(s)
            (0 until arr.length()).map { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    companion object {
        fun todayKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
