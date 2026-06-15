package com.jarvis.assistant.services.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.media.AudioManager
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import timber.log.Timber

class JarvisAccessibilityService : AccessibilityService() {

    companion object {
        var instance: JarvisAccessibilityService? = null
        val screenContent = MutableStateFlow<String>("")
        val isEnabled = MutableStateFlow(false)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val contentBuilder = StringBuilder()

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        isEnabled.value = true
        Timber.i("JarvisAccessibilityService bağlandı")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        isEnabled.value = false
        scope.cancel()
        Timber.i("JarvisAccessibilityService ayrıldı")
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                scope.launch(Dispatchers.Default) {
                    updateScreenContent()
                }
            }
        }
    }

    override fun onInterrupt() {
        Timber.w("AccessibilityService kesintiye uğradı")
    }

    // ==================== SCREEN ANALYSIS ====================

    private fun updateScreenContent() {
        try {
            val root = rootInActiveWindow ?: return
            contentBuilder.clear()
            traverseNode(root, contentBuilder, 0)
            screenContent.value = contentBuilder.toString().take(5000)
        } catch (e: Exception) {
            Timber.e(e, "Ekran içeriği okunamadı")
        }
    }

    private fun traverseNode(node: AccessibilityNodeInfo?, sb: StringBuilder, depth: Int) {
        node ?: return
        if (depth > 10) return

        val text = node.text?.toString()
        val desc = node.contentDescription?.toString()
        val hint = node.hintText?.toString()
        val className = node.className?.toString()?.substringAfterLast('.')

        if (!text.isNullOrBlank()) sb.append("$className:\"$text\" ")
        if (!desc.isNullOrBlank() && desc != text) sb.append("[desc:$desc] ")
        if (!hint.isNullOrBlank()) sb.append("[hint:$hint] ")

        for (i in 0 until node.childCount) {
            traverseNode(node.getChild(i), sb, depth + 1)
        }
    }

    fun getScreenText(): String = screenContent.value

    // ==================== APP CONTROL ====================

    fun launchApp(packageName: String): Boolean {
        return try {
            val pm = applicationContext.packageManager
            val intent = pm.getLaunchIntentForPackage(packageName)
                ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                ?: return false
            applicationContext.startActivity(intent)
            Timber.i("Uygulama başlatıldı: $packageName")
            true
        } catch (e: Exception) {
            Timber.e(e, "Uygulama başlatılamadı: $packageName")
            false
        }
    }

    fun closeApp(packageName: String): Boolean {
        return try {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            @Suppress("DEPRECATION")
            am.killBackgroundProcesses(packageName)
            Timber.i("Uygulama kapatıldı: $packageName")
            true
        } catch (e: Exception) {
            Timber.e(e, "Uygulama kapatılamadı: $packageName")
            false
        }
    }

    // ==================== UI INTERACTION ====================

    fun clickOnText(targetText: String): Boolean {
        return try {
            val root = rootInActiveWindow ?: return false
            val node = findNodeByText(root, targetText) ?: return false
            val result = node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            Timber.i("Tıklandı: \"$targetText\" -> $result")
            result
        } catch (e: Exception) {
            Timber.e(e, "Tıklama hatası")
            false
        }
    }

    fun typeText(text: String): Boolean {
        return try {
            val root = rootInActiveWindow ?: return false
            val editText = findFocusedEditText(root) ?: return false
            val args = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
            }
            val result = editText.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            Timber.i("Metin yazıldı: \"$text\" -> $result")
            result
        } catch (e: Exception) {
            Timber.e(e, "Metin yazma hatası")
            false
        }
    }

    fun scrollDown(): Boolean = performGlobalAction(GLOBAL_ACTION_SCROLL_FORWARD)

    fun scrollUp(): Boolean = performGlobalAction(GLOBAL_ACTION_SCROLL_BACKWARD)

    fun pressBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)

    fun pressHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)

    fun pressRecents(): Boolean = performGlobalAction(GLOBAL_ACTION_RECENTS)

    fun performTap(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 100))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun performSwipe(x1: Float, y1: Float, x2: Float, y2: Float, duration: Long = 300): Boolean {
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    // ==================== SYSTEM SETTINGS ====================

    fun changeSystemSetting(setting: String, value: String): Boolean {
        return try {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            when (setting) {
                "volume" -> {
                    when (value) {
                        "up" -> audioManager.adjustVolume(
                            AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                        "down" -> audioManager.adjustVolume(
                            AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                        "mute" -> audioManager.adjustVolume(
                            AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
                    }
                    true
                }
                "wifi" -> {
                    val intent = Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    true
                }
                "bluetooth" -> {
                    val intent = Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    true
                }
                "brightness" -> {
                    val intent = Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        } catch (e: Exception) {
            Timber.e(e, "Sistem ayarı değiştirilemedi: $setting=$value")
            false
        }
    }

    fun controlMedia(action: String): Boolean {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return when (action) {
            "play", "pause" -> {
                val key = android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                audioManager.dispatchMediaKeyEvent(
                    android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, key))
                audioManager.dispatchMediaKeyEvent(
                    android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, key))
                true
            }
            "next" -> {
                audioManager.dispatchMediaKeyEvent(
                    android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,
                        android.view.KeyEvent.KEYCODE_MEDIA_NEXT))
                true
            }
            "previous" -> {
                audioManager.dispatchMediaKeyEvent(
                    android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,
                        android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS))
                true
            }
            else -> false
        }
    }

    // ==================== HELPER METHODS ====================

    private fun findNodeByText(root: AccessibilityNodeInfo, text: String): AccessibilityNodeInfo? {
        if (root.text?.toString()?.contains(text, ignoreCase = true) == true) return root
        if (root.contentDescription?.toString()?.contains(text, ignoreCase = true) == true) return root
        for (i in 0 until root.childCount) {
            val found = findNodeByText(root.getChild(i) ?: continue, text)
            if (found != null) return found
        }
        return null
    }

    private fun findFocusedEditText(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (root.isFocused && root.className?.contains("EditText") == true) return root
        if (root.className?.contains("EditText") == true) return root
        for (i in 0 until root.childCount) {
            val found = findFocusedEditText(root.getChild(i) ?: continue)
            if (found != null) return found
        }
        return null
    }

    fun findNodeById(viewId: String): AccessibilityNodeInfo? {
        val root = rootInActiveWindow ?: return null
        return root.findAccessibilityNodeInfosByViewId(viewId)?.firstOrNull()
    }

    fun getNodesOfClass(className: String): List<AccessibilityNodeInfo> {
        val root = rootInActiveWindow ?: return emptyList()
        val results = mutableListOf<AccessibilityNodeInfo>()
        collectNodesByClass(root, className, results)
        return results
    }

    private fun collectNodesByClass(
        node: AccessibilityNodeInfo?,
        className: String,
        results: MutableList<AccessibilityNodeInfo>
    ) {
        node ?: return
        if (node.className?.contains(className) == true) results.add(node)
        for (i in 0 until node.childCount) {
            collectNodesByClass(node.getChild(i), className, results)
        }
    }
}
