package com.stationping.app

import com.stationping.app.data.rankedStations
import org.junit.Assert.assertEquals
import org.junit.Test

class StationSearchTest {
    private val stations = listOf("MSB1" to "Chennai Beach West", "MAS" to "Chennai Central",
        "MSB" to "Chennai Beach", "MS" to "Chennai Egmore")
    private fun first(key: String) = rankedStations(key, stations, { it.first }, { it.second }).firstOrNull()?.first

    @Test fun exact_code_and_name_outrank_partial_matches() {
        assertEquals("MS", first("ms"))
        assertEquals("MSB", first(" M.S.B "))
        assertEquals("MSB", first("chennai-beach"))
    }
    @Test fun tolerates_swaps_and_missing_letters() {
        assertEquals("MSB", first("chenai beach"))
        assertEquals("MAS", first("Chennai Cnetral"))
        assertEquals("MSB", first("mbs"))
        assertEquals(null, first("zzzzzz"))
    }
}
