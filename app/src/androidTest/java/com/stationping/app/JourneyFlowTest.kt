package com.stationping.app

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import java.io.File
import androidx.test.platform.app.InstrumentationRegistry
import com.stationping.app.service.JourneySession
import com.stationping.app.journey.TripState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JourneyFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @get:Rule val permissions = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.POST_NOTIFICATIONS
    )

    @Test fun system_alarm_wakes_cold_service_without_a_location_fix() {
        val context = compose.activity
        val recovery = com.stationping.app.service.Recovery(context)
        org.junit.Assume.assumeTrue("Requires Alarms & reminders access", recovery.allowed())
        val trip = Intent(context, com.stationping.app.service.JourneyService::class.java)
            .setAction("START").setIdentifier("clock-trip")
            .putExtra("name", "Clock test").putExtra("lat", 1.0).putExtra("lon", 2.0)
            .putExtra("backup", System.currentTimeMillis() + 5000L)
        recovery.save(trip)
        try {
            org.junit.Assert.assertTrue(recovery.schedule(trip))
            compose.waitUntil(20000) { JourneySession.running.value && JourneySession.state.value.timed }
            compose.onNodeWithText("Scheduled wake-up").assertIsDisplayed()
            compose.onNodeWithText("Stop alarm").performScrollTo().performClick()
            compose.waitUntil(5000) { !JourneySession.running.value }
            org.junit.Assert.assertNull(recovery.read())
        } finally {
            if (JourneySession.running.value) context.startService(Intent(trip).setAction("CANCEL"))
            recovery.clear()
        }
    }

    @Test fun saved_trip_recovers_and_backup_can_only_ring_once() {
        val context = compose.activity
        val recovery = com.stationping.app.service.Recovery(context)
        val trip = Intent(context, com.stationping.app.service.JourneyService::class.java)
            .setAction("START").setIdentifier("synthetic-trip")
            .putExtra("name", "Test trip").putExtra("code", "TEST")
            .putExtra("lat", 1.0).putExtra("lon", 2.0).putExtra("radius", 3000.0)
        recovery.save(trip)
        try {
            org.junit.Assert.assertEquals(trip.identifier, recovery.read()?.identifier)
            context.startForegroundService(Intent(context, com.stationping.app.service.JourneyService::class.java))
            compose.waitUntil(8000) { JourneySession.state.value.monitoring && JourneySession.running.value }
            org.junit.Assert.assertEquals("TEST", JourneySession.state.value.destination?.code)
            org.junit.Assert.assertEquals(3000.0, JourneySession.state.value.radiusMeters, 0.0)
            recovery.save(trip.putExtra("backup", System.currentTimeMillis()))
            context.startService(Intent(trip).setAction("BACKUP"))
            compose.waitUntil(5000) { JourneySession.state.value.timed }
            org.junit.Assert.assertEquals(true, recovery.read()?.getBooleanExtra("ringing", false))
            compose.onNodeWithText("Stop alarm").performScrollTo().performClick()
            compose.waitUntil(5000) { !JourneySession.running.value }
            org.junit.Assert.assertNull(recovery.read())
            context.startService(Intent(trip).setAction("BACKUP"))
            compose.waitForIdle()
            org.junit.Assert.assertFalse(JourneySession.running.value)
        } finally {
            if (JourneySession.running.value) context.startService(Intent(trip).setAction("CANCEL"))
            recovery.clear()
        }
    }

    @Test fun manual_destination_simulation_arrival_and_dismissal() {
        compose.onNodeWithContentDescription("Anywhere").performClick()
        compose.onNodeWithText("Destination name").performTextInput("Test destination")
        compose.onNodeWithText("Latitude (−90 to 90)").performTextInput("12.318946")
        compose.onNodeWithText("Longitude (−180 to 180)").performTextInput("76.646013")
        compose.onNodeWithText("Use destination").performScrollTo().performClick()
        compose.onNodeWithText("Developer journey simulator").performScrollTo().performClick()
        compose.onNodeWithText("Start simulation").performScrollTo().performClick()
        compose.waitUntil(5_000) { JourneySession.running.value }
        compose.onNodeWithText("Station").assertIsDisplayed()
        capture("verified-active.png")
        compose.runOnUiThread { compose.activity.moveTaskToBack(true) }
        compose.waitUntil(30_000) {
            JourneySession.state.value.state == TripState.ALARM_TRIGGERED
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.startActivity(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Approaching your destination").fetchSemanticsNodes().isNotEmpty()
        }
        capture("verified-arrival.png")
        compose.onNodeWithText("Stop alarm").performScrollTo().performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Where to next?").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Developer journey simulator").performScrollTo().performClick()
        compose.onNodeWithText("Start simulation").performScrollTo().performClick()
        compose.waitUntil(5_000) { JourneySession.state.value.monitoring }
        compose.onNodeWithText("Cancel journey").performScrollTo().performClick()
        compose.waitUntil(5_000) { JourneySession.state.value.state == TripState.CANCELLED && !JourneySession.running.value }
        compose.onNodeWithText("Where to next?").assertIsDisplayed()
    }

    @Test fun bus_area_selects_the_intended_district() {
        compose.onNodeWithContentDescription("Bus").performClick()
        compose.onNodeWithText("Area, village or town").performTextInput("Koramangala")
        val district = "Bangalore Urban, Karnataka"
        awaitText(district)
        compose.onNodeWithText(district).assert(hasText("KA"))
        compose.activityRule.scenario.onActivity { activity ->
            androidx.core.view.WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                .hide(androidx.core.view.WindowInsetsCompat.Type.ime())
        }
        capture("bus-results.png")
        compose.onNodeWithText(district).performScrollTo().performClick()
        awaitText("Bus area · " + district)
        capture("bus-selected.png")
        compose.onNodeWithText("Change destination").performClick()
        compose.onNodeWithText("Area, village or town").assertExists()
    }

    private fun chooseBeach() {
        compose.onNodeWithText("Train number or name").assertDoesNotExist()
        compose.onNodeWithText("Station name or code").performTextInput("msb")
        awaitText("CHENNAI BEACH")
        compose.onNodeWithText("MSB").assertExists()
        capture("station-results.png")
        compose.onNodeWithText("CHENNAI BEACH").performScrollTo().performClick()
        awaitText("MSB · CHENNAI BEACH")
        compose.onNodeWithText("Start journey").assertIsEnabled()
    }

    @Test fun timetable_is_read_only_and_preserves_alarm() {
        chooseBeach()
        compose.onNodeWithContentDescription("Increase radius").performClick()
        compose.onNodeWithText("Find your train stops").performClick()
        compose.onNodeWithText("Train number or name").performTextInput("12001")
        awaitText("Bhopal-New Delhi")
        compose.onNodeWithText("Bhopal-New Delhi Shatabdi Express").performScrollTo().performClick()
        awaitText("JHANSI JN")
        compose.onNodeWithText("BPL · BHOPAL JN").assertExists()
        compose.onNodeWithText("Origin · Dep 14:40", substring = true).assertExists()
        compose.onNodeWithText("SUW · ", substring = true).assertDoesNotExist()
        compose.onNodeWithText("JHS · JHANSI JN").assertHasNoClickAction()
        compose.onNodeWithText("NDLS · NEW DELHI").assertExists()
        capture("train-timetable.png")
        compose.onNodeWithText("Report a mistake").performScrollTo().performClick()
        compose.onNodeWithText("12001").assertExists()
        compose.onNodeWithText("Review on GitHub").assertIsNotEnabled()
        compose.onNodeWithText("Stops").performClick()
        compose.onNodeWithText("Suggested correction").performTextInput("Check the stop at JHS")
        compose.onNodeWithText("Review on GitHub").assertIsEnabled()
        capture("report-mistake.png")
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithContentDescription("Back").performScrollTo().performClick()
        compose.onNodeWithText("MSB · CHENNAI BEACH").assertExists()
        compose.onNodeWithText("6.0 km").assertExists()
    }

    @Test fun chennai_beach_code_survives_tab_switch() {
        capture("train-home.png")
        chooseBeach()
        compose.onNodeWithContentDescription("Bus").performClick()
        compose.onNodeWithText("Bus destination").assertExists()
        compose.onNodeWithContentDescription("Train").performClick()
        compose.onNodeWithText("MSB · CHENNAI BEACH").assertExists()
        capture("train-selected.png")
        compose.onRoot().performTouchInput { swipeUp(startY = centerY, endY = 0f) }
        compose.waitForIdle()
        val lastLine = compose.onNodeWithText("Optional. Set a time", substring = true).fetchSemanticsNode().boundsInRoot
        val wakeButton = compose.onNodeWithText("Set a wake-up time").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(wakeButton.bottom <= lastLine.top)
        val barIcon = compose.onNodeWithContentDescription("Train").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(lastLine.height > 0 && lastLine.bottom < barIcon.top)
        compose.onNodeWithText("Start journey").assertIsDisplayed()
        capture("readiness.png")
        compose.onNodeWithText("Station").performScrollTo()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Dark").performClick()
        compose.waitForIdle()
        capture("settings-dark.png")
        compose.onNodeWithText("Battery optimization settings").performScrollTo()
        capture("actions-dark.png")
        compose.onNodeWithContentDescription("Back").assertDoesNotExist()
        compose.onNodeWithContentDescription("Train").performClick()
        capture("train-dark.png")
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("System").performClick()
        compose.waitForIdle()
    }

    @Test fun location_mode_survives_settings_reopen() {
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Saver").performScrollTo().performClick()
        awaitText("Every 120 seconds")
        compose.onNodeWithContentDescription("Train").performClick()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Saver").assertIsSelected()
        capture("location-checks.png")
        compose.onNodeWithText("Balanced").performClick()
        awaitText("Every 60 seconds")
    }

    @Test fun typo_opens_only_selected_train() {
        compose.onNodeWithText("Find your train stops").performScrollTo().performClick()
        compose.onNodeWithText("Train number or name").performTextInput("Charminr")
        awaitText("12760")
        compose.onNodeWithText("12760").performScrollTo()
        compose.activityRule.scenario.onActivity { activity ->
            androidx.core.view.WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                .hide(androidx.core.view.WindowInsetsCompat.Type.ime())
        }
        capture("train-results.png")
        compose.onNodeWithText("12760").performScrollTo().performClick()
        awaitText("12760 · Charminar Express")
        awaitText("TBM · TAMBARAM")
    }

    @Test fun update_check_is_optional_and_handles_offline_devices() {
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Check for updates").performScrollTo().performClick()
        compose.waitUntil(25000) {
            listOf("up to date", "Couldn’t check GitHub", "Update available").any {
                compose.onAllNodesWithText(it, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
        }
        compose.onNodeWithText("Check for updates").performScrollTo().assertIsEnabled()
        capture("updates.png")
    }

    private fun awaitText(text: String) {
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        // Compose idleness does not include the system activity transition animation.
        android.os.SystemClock.sleep(700)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val image = instrumentation.uiAutomation.takeScreenshot()
        File(instrumentation.targetContext.getExternalFilesDir(null), name).outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
}
