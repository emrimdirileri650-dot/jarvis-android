package com.jarvis.assistant.core.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jarvis.assistant.services.foreground.JarvisForegroundService
import com.jarvis.assistant.services.foreground.WakeWordService
import timber.log.Timber

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Timber.i("Boot tamamlandı, Jarvis servisleri başlatılıyor")
            context.startForegroundService(Intent(context, JarvisForegroundService::class.java))
            context.startForegroundService(Intent(context, WakeWordService::class.java))
        }
    }
}
