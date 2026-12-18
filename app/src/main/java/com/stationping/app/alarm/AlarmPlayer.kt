package com.stationping.app.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator

class AlarmPlayer(private val context: Context) {
    private var player: MediaPlayer? = null
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private val audio = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(attributes).setOnAudioFocusChangeListener { change ->
            if (change < 0) player?.pause()
            else if (change == AudioManager.AUDIOFOCUS_GAIN) player?.start()
        }.build()

    fun start(sound: String, vibrate: Boolean, onError: () -> Unit = {}): Boolean {
        stop()
        val granted = audio.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        val uri = if (sound.isBlank()) RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) else Uri.parse(sound)
        val played = granted && runCatching {
            val created = MediaPlayer()
            player = created
            created.apply {
                setAudioAttributes(attributes)
                setDataSource(context, uri)
                isLooping = true
                setOnPreparedListener { ready -> if (player === ready) ready.start() }
                setOnErrorListener { failed, _, _ ->
                    if (player === failed) {
                        failed.release()
                        player = null
                        onError()
                    }
                    true
                }
                prepareAsync()
            }
        }.onFailure { player?.release(); player = null }.isSuccess
        if (vibrate) vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 600, 400), 0))
        return played
    }
    fun stop() {
        player?.release()
        player = null
        vibrator?.cancel()
        audio.abandonAudioFocusRequest(focus)
    }
}
