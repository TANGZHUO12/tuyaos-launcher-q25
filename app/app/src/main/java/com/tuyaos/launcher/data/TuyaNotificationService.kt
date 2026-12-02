package com.tuyaos.launcher.data

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TuyaNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long,
    val contentIntent: PendingIntent?,
    val isBannerVisible: Boolean = true
)

/** macOS 风格右上角通知总线（纯触屏版：点击打开、向右滑直接消除通知） */
object TuyaNotificationBus {
    private val _notifications = MutableStateFlow<List<TuyaNotificationItem>>(emptyList())
    val notifications: StateFlow<List<TuyaNotificationItem>> = _notifications.asStateFlow()

    @Volatile
    internal var serviceRef: TuyaNotificationService? = null

    fun dismissNotification(key: String) {
        _notifications.value = _notifications.value.filterNot { it.key == key }
        runCatching { serviceRef?.cancelNotification(key) }
    }

    fun hideBannerOnly(key: String) {
        _notifications.value = _notifications.value.map {
            if (it.key == key) it.copy(isBannerVisible = false) else it
        }
    }

    fun clearAll() {
        val keys = _notifications.value.map { it.key }
        _notifications.value = emptyList()
        keys.forEach { k -> runCatching { serviceRef?.cancelNotification(k) } }
    }

    internal fun upsert(item: TuyaNotificationItem) {
        val current = _notifications.value.filterNot { it.key == item.key }
        _notifications.value = (listOf(item) + current).take(25)
    }

    internal fun removeByKey(key: String) {
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }

    internal fun replaceAll(items: List<TuyaNotificationItem>) {
        _notifications.value = items.take(25)
    }
}

class TuyaNotificationService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        TuyaNotificationBus.serviceRef = this
        syncActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (TuyaNotificationBus.serviceRef === this) {
            TuyaNotificationBus.serviceRef = null
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val item = sbn?.let { toItem(it, showBanner = true) } ?: return
        TuyaNotificationBus.upsert(item)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn?.key?.let { TuyaNotificationBus.removeByKey(it) }
    }

    private fun syncActiveNotifications() {
        val list = runCatching { activeNotifications?.toList().orEmpty() }.getOrDefault(emptyList())
        val items = list
            .mapNotNull { toItem(it, showBanner = false) }
            .sortedByDescending { it.postTime }
        TuyaNotificationBus.replaceAll(items)
    }

    private fun toItem(sbn: StatusBarNotification, showBanner: Boolean): TuyaNotificationItem? {
        if (sbn.packageName == packageName) return null
        val notif = sbn.notification ?: return null
        if ((notif.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return null
        if (sbn.isOngoing) return null

        val extras = notif.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras?.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
        if (title.isEmpty() && text.isEmpty()) return null

        val appName = runCatching {
            val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        }.getOrDefault(sbn.packageName.substringAfterLast('.'))

        return TuyaNotificationItem(
            key = sbn.key,
            packageName = sbn.packageName,
            appName = appName,
            title = title.ifEmpty { appName },
            text = text,
            postTime = sbn.postTime,
            contentIntent = notif.contentIntent,
            isBannerVisible = showBanner
        )
    }
}
