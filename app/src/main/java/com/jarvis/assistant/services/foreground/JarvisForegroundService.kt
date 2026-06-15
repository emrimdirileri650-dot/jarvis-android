package com.jarvis.assistant.services.foreground

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.jarvis.assistant.R
import com.jarvis.assistant.core.constants.AppConstants
import com.jarvis.assistant.presentation.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class JarvisForegroundService : Service() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        startForeground(AppConstants.NOTIF_ID_FOREGROUND, buildNotification())
        Timber.i("JarvisForegroundService başlatıldı")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannels() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        NotificationChannel(
            AppConstants.CHANNEL_JARVIS_MAIN,
            getString(R.string.channel_jarvis_main),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Jarvis ana servis bildirimi"
            setShowBadge(false)
            nm.createNotificationChannel(this)
        }

        NotificationChannel(
            AppConstants.CHANNEL_WAKE_WORD,
            getString(R.string.channel_wake_word),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            setShowBadge(false)
            nm.createNotificationChannel(this)
        }

        NotificationChannel(
            AppConstants.CHANNEL_TASKS,
            getString(R.string.channel_tasks),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            nm.createNotificationChannel(this)
        }
    }

    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, AppConstants.CHANNEL_JARVIS_MAIN)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_jarvis_running))
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    override fun onDestroy() {
        Timber.i("JarvisForegroundService durduruldu")
        super.onDestroy()
    }
}
