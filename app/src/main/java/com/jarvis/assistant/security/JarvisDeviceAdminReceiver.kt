package com.jarvis.assistant.security

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import timber.log.Timber

class JarvisDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        Timber.i("Device Admin etkinleştirildi")
    }
    override fun onDisabled(context: Context, intent: Intent) {
        Timber.i("Device Admin devre dışı bırakıldı")
    }
}
