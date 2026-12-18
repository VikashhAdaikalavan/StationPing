package com.stationping.app.data

import android.content.Context
import com.stationping.app.journey.Destination
import com.stationping.app.journey.validCoordinates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class Destinations(private val context: Context) {
    suspend fun load(): List<Destination> = withContext(Dispatchers.IO) {
        val raw = context.assets.open("stations.geojson").bufferedReader().use { it.readText() }
        val features = JSONObject(raw).getJSONArray("features")
        buildList {
            for (index in 0 until features.length()) {
                val feature = features.getJSONObject(index)
                val coordinates = feature.optJSONObject("geometry")?.optJSONArray("coordinates") ?: continue
                val properties = feature.optJSONObject("properties") ?: continue
                val lat = coordinates.optDouble(1, Double.NaN)
                val lon = coordinates.optDouble(0, Double.NaN)
                val name = properties.optString("name").trim()
                if (name.isNotBlank() && validCoordinates(lat, lon)) {
                    add(Destination(name, lat, lon, properties.optString("code")))
                }
            }
        }.distinctBy { Triple(it.code, it.latitude, it.longitude) }.sortedBy { it.name }
    }
}
