package com.tuyaos.launcher.permissions

import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.Process
import android.provider.Settings

data class PermissionItemStatus(
    val id: String,
    val title: String,
    val subtitle: String,
    val granted: Boolean,
    val required: Boolean,
    val actionLabel: String
)

data class PermissionSummary(
    val items: List<PermissionItemStatus>
) {
    val missingRequiredCount: Int get() = items.count { it.required && !it.granted }
    val allGranted: Boolean get() = items.all { it.granted }
}

class PermissionManager(private val context: Context) {

    fun inspect(): PermissionSummary {
        val allFiles = isAllFilesAccessGranted()
        val notificationAccess = isNotificationListenerEnabled()
        val usageStats = isUsageStatsGranted()
        val defaultHome = isDefaultLauncher()
        val battery = isIgnoringBatteryOptimizations()

        val items = listOf(
            PermissionItemStatus(
                id = ID_ALL_FILES,
                title = "所有文件访问权限",
                subtitle = "用于 /TuyaOS/Desktop 真实桌面文件管理与内置访达全盘浏览",
                granted = allFiles,
                required = true,
                actionLabel = if (allFiles) "已授权" else "去授权"
            ),
            PermissionItemStatus(
                id = ID_USAGE_STATS,
                title = "使用情况访问权限（左侧最近访问栏）",
                subtitle = "读取系统近期使用记录，让左侧最近访问栏实时同步你打开过的应用",
                granted = usageStats,
                required = false,
                actionLabel = if (usageStats) "已授权" else "去授权"
            ),
            PermissionItemStatus(
                id = ID_NOTIFICATION_LISTENER,
                title = "通知使用权（右上角通知）",
                subtitle = "在桌面右上角弹出系统通知，向右滑动即可消除",
                granted = notificationAccess,
                required = false,
                actionLabel = if (notificationAccess) "已授权" else "去授权"
            ),
            PermissionItemStatus(
                id = ID_DEFAULT_HOME,
                title = "设为默认主屏幕",
                subtitle = "按 Home 键时始终返回涂鸦OS桌面（随时可切回原生桌面）",
                granted = defaultHome,
                required = false,
                actionLabel = if (defaultHome) "当前默认" else "去设置"
            ),
            PermissionItemStatus(
                id = ID_BATTERY,
                title = "忽略电池优化",
                subtitle = "保持桌面与右上角通知服务稳定不掉线",
                granted = battery,
                required = false,
                actionLabel = if (battery) "已豁免" else "去设置"
            )
        )

        return PermissionSummary(items = items)
    }

    fun openSettingFor(id: String) {
        val intent = when (id) {
            ID_ALL_FILES -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                } else {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                }
            }
            ID_NOTIFICATION_LISTENER -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            ID_USAGE_STATS -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            ID_DEFAULT_HOME -> Intent(Settings.ACTION_HOME_SETTINGS)
            ID_BATTERY -> Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${context.packageName}")
            )
            else -> Intent(Settings.ACTION_SETTINGS)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun switchToStockLauncher(): Boolean {
        val pm = context.packageManager
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val candidates = pm.queryIntentActivities(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            .filter { it.activityInfo.packageName != context.packageName }

        val stock = candidates.firstOrNull { it.activityInfo.packageName == "com.android.launcher3" }
            ?: candidates.firstOrNull()

        if (stock != null) {
            val launch = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                component = ComponentName(stock.activityInfo.packageName, stock.activityInfo.name)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            if (runCatching { context.startActivity(launch) }.isSuccess) return true
        }
        openSettingFor(ID_DEFAULT_HOME)
        return false
    }

    fun openAppDetails(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun isAllFilesAccessGranted(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else true

    fun isNotificationListenerEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(context.packageName, ignoreCase = true)
    }

    fun isUsageStatsGranted(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun isDefaultLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val res = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return res?.activityInfo?.packageName == context.packageName
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    companion object {
        const val ID_ALL_FILES = "all_files"
        const val ID_NOTIFICATION_LISTENER = "notification_listener"
        const val ID_USAGE_STATS = "usage_stats"
        const val ID_DEFAULT_HOME = "default_home"
        const val ID_BATTERY = "battery"
    }
}
