package com.example.geojournal.util

import android.content.Context

// This object saves small settings on the phone.
// Right now it only remembers if the app lock is on or off.
object AppSettings {

    private const val FILE_NAME = "geojournal_settings"
    private const val KEY_LOCK = "lock_enabled"

    fun isLockEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        // the lock is off the first time, until the user turns it on
        return prefs.getBoolean(KEY_LOCK, false)
    }

    fun setLockEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_LOCK, enabled).apply()
    }
}