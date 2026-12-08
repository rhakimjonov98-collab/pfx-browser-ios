package com.rasuljon.pfxbrowser.data

import android.content.Context

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings_v1", Context.MODE_PRIVATE)

    var homeUrl: String
        get() = prefs.getString("homeUrl", "https://www.google.com") ?: "https://www.google.com"
        set(v) = prefs.edit().putString("homeUrl", v).apply()

    var appLockEnabled: Boolean
        get() = prefs.getBoolean("appLock", false)
        set(v) = prefs.edit().putBoolean("appLock", v).apply()

    var desktopUserAgent: Boolean
        get() = prefs.getBoolean("desktopUa", false)
        set(v) = prefs.edit().putBoolean("desktopUa", v).apply()
}