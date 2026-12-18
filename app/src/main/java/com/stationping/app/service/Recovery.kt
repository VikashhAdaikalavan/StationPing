package com.stationping.app.service

import android.app.*
import android.content.*
import android.os.Build
import androidx.core.app.NotificationCompat
import com.stationping.app.MainActivity
import com.stationping.app.R

class Recovery(private val context: Context) {
    private val prefs = context.getSharedPreferences("current_trip", Context.MODE_PRIVATE)
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val open get() = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE)

    fun read(): Intent? = prefs.getString("trip", null)?.let {
        runCatching { Intent.parseUri(it, Intent.URI_INTENT_SCHEME) }.getOrNull()
    }

    // Commit before returning from a service command so process death cannot revive a cancelled trip.
    fun save(intent: Intent) {
        check(prefs.edit().putString("trip", intent.toUri(Intent.URI_INTENT_SCHEME)).commit())
    }

    fun clear() {
        val old = read()
        check(prefs.edit().clear().commit())
        old?.let { cancelBackup(it) }
        clearWarning()
    }

    fun allowed() = Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()

    private fun operation(trip: Intent) = PendingIntent.getForegroundService(context, 3,
        Intent(context, JourneyService::class.java).setAction("BACKUP").setIdentifier(trip.identifier),
        PendingIntent.FLAG_IMMUTABLE)

    fun schedule(trip: Intent): Boolean {
        val time = trip.getLongExtra("backup", 0)
        if (time == 0L) return true
        if (!allowed() || time <= System.currentTimeMillis()) return false
        return try {
            alarms.setAlarmClock(AlarmManager.AlarmClockInfo(time, open), operation(trip))
            true
        } catch (_: SecurityException) { false }
    }

    fun cancelBackup(trip: Intent) {
        if (trip.getLongExtra("backup", 0) > 0) alarms.cancel(operation(trip))
    }

    fun clearWarning() = notifications.cancel(4)

    fun warn(message: String) {
        if (!notifications.areNotificationsEnabled()) return
        notifications.createNotificationChannel(NotificationChannel("health", "Journey warnings", NotificationManager.IMPORTANCE_HIGH))
        notifications.notify(4, NotificationCompat.Builder(context, "health")
            .setSmallIcon(R.drawable.ic_stationping).setContentTitle("StationPing")
            .setContentText(message).setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true).setContentIntent(open).build())
    }
}

class RebootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val recovery = Recovery(context)
        val trip = recovery.read() ?: return
        recovery.save(trip.putExtra("backup", 0L).putExtra("ringing", false))
        recovery.warn("Phone restarted. Open StationPing to resume your journey and set your wake-up time again.")
    }
}
