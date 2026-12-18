package com.stationping.app

import com.stationping.app.data.rankedTrains
import org.junit.Assert.assertEquals
import org.junit.Test

class TrainSearchTest {
    private val rows = sequenceOf("11276\tLocal\tCharminar", "12761\tLocal", "12760\tCharminar Express",
        "12001\tBhopal-New Delhi Shatabdi Express")
    private fun ids(query: String) = rankedTrains(query, rows).map { it.substringBefore('\t') }

    @Test fun numbers_prioritize_exact_then_prefix() {
        assertEquals("12760", ids("12760").first())
        assertEquals(listOf("12761", "12760", "11276"), ids("1276"))
        assertEquals("12760", ids("12706").first())
    }

    @Test fun names_allow_typos_inside_route_names_and_ignore_stops() {
        assertEquals(listOf("12760"), ids("Charminr"))
        assertEquals(listOf("12001"), ids("shatbadi"))
        assertEquals(listOf("12001"), ids("NEW-DELHI"))
        assertEquals(emptyList<String>(), ids("zzzzzz"))
    }
}
