package com.stationping.app

import com.stationping.app.ui.newerVersion
import org.junit.Assert.*
import org.junit.Test

class VersionTest {
    @Test fun compare_numeric_segments_and_reject_downgrades() {
        assertTrue(newerVersion("1.10.0", "1.9.8"))
        assertTrue(newerVersion("2.0.0", "1.10.4"))
        assertFalse(newerVersion("1.1.0", "1.1.0"))
        assertFalse(newerVersion("1.0.4", "1.1.0"))
        assertFalse(newerVersion("1.2.0-beta", "1.1.0"))
    }
}
