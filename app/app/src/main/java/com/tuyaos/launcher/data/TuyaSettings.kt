package com.tuyaos.launcher.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class AppFolder(
    val id: String,
    val name: String,
    val packages: List<String>
)

data class DesktopShortcutRef(
    val id: String,
    val name: String,
    val targetPath: String,
    val isDirectory: Boolean,
    val gridIndex: Int = -1
)

data class TuyaConfig(
    val darkTheme: Boolean = false,
    val activeWallpaperId: String = "builtin_light",
    val customWallpapers: List<String> = emptyList(),
    val dockMaxUserApps: Int = 5,                 // 右侧 Dock 常用应用上限（不含应用库和访达）
    val dockPackages: List<String> = emptyList(),
    val appFolders: List<AppFolder> = emptyList(),
    val desktopShortcuts: List<DesktopShortcutRef> = emptyList(),
    val desktopOrder: List<String> = emptyList()
)

class TuyaSettings(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("tuyaos_q25_settings_v1", Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(load())
    val config: StateFlow<TuyaConfig> = _config.asStateFlow()

    private fun load(): TuyaConfig {
        val dark = prefs.getBoolean(KEY_DARK_THEME, false)
        return TuyaConfig(
            darkTheme = dark,
            activeWallpaperId = prefs.getString(KEY_ACTIVE_WALLPAPER, null)
                ?: if (dark) "builtin_dark" else "builtin_light",
            customWallpapers = decodeStringList(prefs.getString(KEY_CUSTOM_WALLPAPERS, null)),
            dockMaxUserApps = prefs.getInt(KEY_DOCK_MAX_USER, 5).coerceIn(3, 6),
            dockPackages = decodeStringList(prefs.getString(KEY_DOCK_PACKAGES, null)),
            appFolders = decodeFolders(prefs.getString(KEY_APP_FOLDERS, null)),
            desktopShortcuts = decodeShortcuts(prefs.getString(KEY_DESKTOP_SHORTCUTS, null)),
            desktopOrder = decodeStringList(prefs.getString(KEY_DESKTOP_ORDER, null))
        )
    }

    fun update(transform: (TuyaConfig) -> TuyaConfig) {
        val next = transform(_config.value)
        _config.value = next
        save(next)
    }

    private fun save(c: TuyaConfig) {
        prefs.edit()
            .putBoolean(KEY_DARK_THEME, c.darkTheme)
            .putString(KEY_ACTIVE_WALLPAPER, c.activeWallpaperId)
            .putString(KEY_CUSTOM_WALLPAPERS, encodeStringList(c.customWallpapers))
            .putInt(KEY_DOCK_MAX_USER, c.dockMaxUserApps)
            .putString(KEY_DOCK_PACKAGES, encodeStringList(c.dockPackages))
            .putString(KEY_APP_FOLDERS, encodeFolders(c.appFolders))
            .putString(KEY_DESKTOP_SHORTCUTS, encodeShortcuts(c.desktopShortcuts))
            .putString(KEY_DESKTOP_ORDER, encodeStringList(c.desktopOrder))
            .apply()
    }

    private fun encodeStringList(list: List<String>): String =
        JSONArray().apply { list.forEach { put(it) } }.toString()

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    private fun encodeFolders(folders: List<AppFolder>): String {
        val arr = JSONArray()
        folders.forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("packages", JSONArray().apply { f.packages.forEach { put(it) } })
            })
        }
        return arr.toString()
    }

    private fun decodeFolders(raw: String?): List<AppFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                val pArr = o.optJSONArray("packages") ?: JSONArray()
                AppFolder(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    packages = List(pArr.length()) { pArr.getString(it) }
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeShortcuts(list: List<DesktopShortcutRef>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("targetPath", s.targetPath)
                put("isDirectory", s.isDirectory)
                put("gridIndex", s.gridIndex)
            })
        }
        return arr.toString()
    }

    private fun decodeShortcuts(raw: String?): List<DesktopShortcutRef> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                DesktopShortcutRef(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    targetPath = o.getString("targetPath"),
                    isDirectory = o.optBoolean("isDirectory", false),
                    gridIndex = o.optInt("gridIndex", -1)
                )
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_ACTIVE_WALLPAPER = "active_wallpaper_id"
        private const val KEY_CUSTOM_WALLPAPERS = "custom_wallpapers"
        private const val KEY_DOCK_MAX_USER = "dock_max_user"
        private const val KEY_DOCK_PACKAGES = "dock_packages"
        private const val KEY_APP_FOLDERS = "app_folders"
        private const val KEY_DESKTOP_SHORTCUTS = "desktop_shortcuts"
        private const val KEY_DESKTOP_ORDER = "desktop_order"
    }
}
