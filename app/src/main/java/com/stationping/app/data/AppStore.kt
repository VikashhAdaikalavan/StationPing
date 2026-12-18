package com.stationping.app.data

import android.content.Context
import com.stationping.app.journey.CheckMode
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.stationping.app.journey.Destination
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore("stationping")
data class Preferences(
    val radiusKm: Int = 5,
    val vibration: Boolean = true,
    val theme: String = "System",
    val miles: Boolean = false,
    val sound: String = "",
    val recents: List<Destination> = emptyList(),
    val interrupted: Boolean = false,
    val checkMode: CheckMode = CheckMode.BALANCED
)

class AppStore(private val context: Context) {
    private val mode = stringPreferencesKey("checkMode")
    private val radius = intPreferencesKey("radius")
    private val vibration = booleanPreferencesKey("vibration")
    private val theme = stringPreferencesKey("theme")
    private val miles = booleanPreferencesKey("miles")
    private val sound = stringPreferencesKey("sound")
    private val recents = stringPreferencesKey("recents")
    private val active = booleanPreferencesKey("active")
    val preferences = context.dataStore.data.map { values ->
        Preferences(
            (values[radius] ?: 5).coerceIn(1, 20), values[vibration] ?: true,
            values[theme] ?: "System", values[miles] ?: false, values[sound] ?: "",
            decode(values[recents] ?: "[]"), values[active] ?: false,
            CheckMode.entries.firstOrNull { it.name == values[mode] } ?: CheckMode.BALANCED
        )
    }
    suspend fun save(settings: Preferences) {
        context.dataStore.edit {
            it[radius] = settings.radiusKm.coerceIn(1, 20)
            it[vibration] = settings.vibration
            it[theme] = settings.theme
            it[miles] = settings.miles
            it[sound] = settings.sound
            it[mode] = settings.checkMode.name
        }
    }
    suspend fun setActive(value: Boolean) { context.dataStore.edit { it[active] = value } }
    suspend fun remember(destination: Destination) {
        context.dataStore.edit {
            val updated = (listOf(destination) + decode(it[recents] ?: "[]"))
                .distinctBy { d -> Pair(d.latitude, d.longitude) }.take(8)
            it[recents] = JSONArray().apply {
                updated.forEach { d -> put(JSONObject().put("name", d.name).put("lat", d.latitude)
                    .put("lon", d.longitude).put("code", d.code)) }
            }.toString()
        }
    }
    private fun decode(raw: String): List<Destination> = runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).map {
            val item = array.getJSONObject(it)
            Destination(item.getString("name"), item.getDouble("lat"), item.getDouble("lon"), item.optString("code"))
        }
    }.getOrDefault(emptyList())
}
