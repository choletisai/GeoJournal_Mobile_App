package com.example.geojournal.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.geojournal.util.AppSettings

// This ViewModel knows two things.
// 1. Is the lock turned on in Settings?
// 2. Is the app unlocked right now?
class LockViewModel(application: Application) : AndroidViewModel(application) {

    var lockEnabled by mutableStateOf(AppSettings.isLockEnabled(application))
        private set

    // if the lock is on, the app starts locked
    var isUnlocked by mutableStateOf(!lockEnabled)
        private set

    fun unlock() {
        isUnlocked = true
    }

    // called when the user leaves the app
    fun lockApp() {
        if (lockEnabled) {
            isUnlocked = false
        }
    }

    // called from the Settings switch.
    // The name is changeLockSetting and not setLockEnabled,
    // because Kotlin already makes a function with that name for the variable above.
    fun changeLockSetting(enabled: Boolean) {
        AppSettings.setLockEnabled(getApplication(), enabled)
        lockEnabled = enabled
        // the user is already inside the app, so it stays open
        isUnlocked = true
    }
}