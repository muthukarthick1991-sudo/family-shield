package com.familyshield.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.eventsStore by preferencesDataStore(name = "safety_events")

/**
 * A local ring buffer of safety events (SOS, check-in, alerts). In a cloud
 * build these also sync so the parent sees them on another device; locally
 * they are kept here so the UI has something to show.
 */
class EventsStore(private val context: Context) {

    private val key = stringPreferencesKey("events_json")
    private val maxEvents = 100

    val events: Flow<List<SafetyEvent>> = context.eventsStore.data.map { p ->
        parse(p[key])
    }

    suspend fun add(event: SafetyEvent) = context.eventsStore.edit { p ->
        val cur = parse(p[key]).toMutableList()
        cur.add(0, event)
        while (cur.size > maxEvents) cur.removeAt(cur.size - 1)
        p[key] = toJson(cur)
    }

    suspend fun clear() = context.eventsStore.edit { it[key] = "[]" }

    private fun toJson(list: List<SafetyEvent>): String {
        val arr = JSONArray()
        list.forEach { e ->
            val o = JSONObject()
                .put("type", e.type).put("detail", e.detail).put("t", e.timeMillis)
            if (e.lat != null) o.put("lat", e.lat)
            if (e.lng != null) o.put("lng", e.lng)
            arr.put(o)
        }
        return arr.toString()
    }

    private fun parse(s: String?): List<SafetyEvent> {
        if (s.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(s)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                SafetyEvent(
                    type = o.getString("type"),
                    detail = o.optString("detail", ""),
                    lat = if (o.has("lat")) o.getDouble("lat") else null,
                    lng = if (o.has("lng")) o.getDouble("lng") else null,
                    timeMillis = o.getLong("t")
                )
            }
        }.getOrDefault(emptyList())
    }
}
