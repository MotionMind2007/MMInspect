package com.motionmind.mminspect

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.support.v4.media.session.MediaSessionCompat
import androidx.core.app.NotificationCompat

class MediaPlaybackService : Service() {

    private var mediaSession: MediaSessionCompat? = null
    private var silentPlayer: MediaPlayer? = null
    private val CHANNEL_ID = "media_playback_channel"
    private val NOTIFICATION_ID = 101

    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSessionCompat(this, "MediaPlaybackService")
        createNotificationChannel()

        // Initialize the silent audio player only ONCE
        initializeSilentPlayer()
    }

    private fun initializeSilentPlayer() {
        if (silentPlayer == null) {
            try {
                silentPlayer = MediaPlayer.create(this, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
                silentPlayer?.isLooping = true
                silentPlayer?.setVolume(0f, 0f) // Keep it completely mute
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Build and display the persistent foreground notification
        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)

        // Handle incoming actions from MainActivity
        when (intent?.action) {
            "START_SILENT_PLAYBACK" -> {
                if (silentPlayer == null) {
                    initializeSilentPlayer()
                }
                if (silentPlayer?.isPlaying == false) {
                    silentPlayer?.start()
                }
            }
            "STOP_SILENT_PLAYBACK" -> {
                if (silentPlayer?.isPlaying == true) {
                    silentPlayer?.pause()
                }
            }
        }

        return START_STICKY
    }

    private fun buildNotification(): Notification {
        val playIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(this, 0, playIntent, pendingIntentFlags)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("YouTube Background Active")
            .setContentText("Playing smooth in background...")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle()
                .setMediaSession(mediaSession?.sessionToken)
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Media Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        silentPlayer?.stop()
        silentPlayer?.release()
        silentPlayer = null
        mediaSession?.release()
        super.onDestroy()
    }
}