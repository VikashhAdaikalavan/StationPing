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

    @Test fun manual_destination_simulation_arrival_and_dismissal() {
        compose.onNodeWithText("Enter coordinates manually").performScrollTo().performClick()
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
            compose.onAllNodesWithText("Journey completed. Ready for your next stop.").fetchSemanticsNodes().isNotEmpty()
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
