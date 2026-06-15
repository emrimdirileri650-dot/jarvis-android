package com.jarvis.assistant.services.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.jarvis.assistant.data.database.dao.LogDao
import com.jarvis.assistant.data.database.entities.LogEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import timber.log.Timber
import javax.inject.Inject

data class NotificationData(
    val id: Int,
    val packageName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val key: String
)

@AndroidEntryPoint
class JarvisNotificationListenerService : NotificationListenerService() {

    @Inject lateinit var logDao: LogDao

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        var instance: JarvisNotificationListenerService? = null
        val notificationFlow = MutableSharedFlow<NotificationData>(extraBufferCapacity = 50)
        val isEnabled = kotlinx.coroutines.flow.MutableStateFlow(false)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        isEnabled.value = true
        Timber.i("NotificationListenerService bağlandı")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        instance = null
        isEnabled.value = false
        Timber.i("NotificationListenerService ayrıldı")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""

        val data = NotificationData(
            id = sbn.id,
            packageName = sbn.packageName,
            title = title,
            text = text,
            timestamp = sbn.postTime,
            key = sbn.key
        )

        Timber.d("Bildirim alındı: ${sbn.packageName} - $title")

        scope.launch {
            notificationFlow.emit(data)
            logNotification(data)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        Timber.d("Bildirim silindi: ${sbn.packageName}")
    }

    fun dismissNotification(key: String): Boolean {
        return try {
            cancelNotification(key)
            true
        } catch (e: Exception) {
            Timber.e(e, "Bildirim silinemedi: $key")
            false
        }
    }

    fun dismissAllNotifications(): Boolean {
        return try {
            cancelAllNotifications()
            true
        } catch (e: Exception) {
            Timber.e(e, "Bildirimler temizlenemedi")
            false
        }
    }

    fun getActiveNotifications(): List<NotificationData> {
        return try {
            activeNotifications?.map { sbn ->
                val extras = sbn.notification.extras
                NotificationData(
                    id = sbn.id,
                    packageName = sbn.packageName,
                    title = extras.getCharSequence("android.title")?.toString() ?: "",
                    text = extras.getCharSequence("android.text")?.toString() ?: "",
                    timestamp = sbn.postTime,
                    key = sbn.key
                )
            } ?: emptyList()
        } catch (e: Exception) {
            Timber.e(e, "Aktif bildirimler alınamadı")
            emptyList()
        }
    }

    private suspend fun logNotification(data: NotificationData) {
        logDao.insertLog(LogEntity(
            id = java.util.UUID.randomUUID().toString(),
            level = "INFO",
            category = "SYSTEM",
            message = "Bildirim: [${data.packageName}] ${data.title}",
            details = data.text,
            timestamp = data.timestamp
        ))
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
