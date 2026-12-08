package com.example.geojournal

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import com.example.geojournal.navigation.AppNavigation
import com.example.geojournal.screens.LockScreen
import com.example.geojournal.ui.theme.GeoJournalTheme
import com.example.geojournal.util.BiometricHelper
import com.example.geojournal.viewmodel.LockViewModel

// FragmentActivity is used instead of ComponentActivity,
// because the biometric window needs it.
class MainActivity : FragmentActivity() {

    private val lockViewModel: LockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // On Android 13 and newer, this hides the picture of the app
        // in the recent apps view. It does not block screenshots.
        if (Build.VERSION.SDK_INT >= 33) {
            setRecentsScreenshotEnabled(false)
        }

        setContent {
            GeoJournalTheme {
                if (lockViewModel.isUnlocked) {
                    AppNavigation(lockViewModel = lockViewModel)
                } else {
                    LockScreen(onUnlockClick = { showUnlockWindow() })
                }
            }
        }
    }

    private fun showUnlockWindow() {
        val helper = BiometricHelper(this)

        if (helper.canAuthenticate()) {
            helper.authenticate(
                onSuccess = { lockViewModel.unlock() },
                onError = { message ->
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            // The phone has no screen lock any more. The app cannot check the user,
            // so the lock is turned off to stop the user from being locked out.
            Toast.makeText(
                this,
                "This phone has no screen lock, so the app lock was turned off.",
                Toast.LENGTH_LONG
            ).show()
            lockViewModel.changeLockSetting(false)
        }
    }

    // onStop runs when the user leaves the app.
    // isChangingConfigurations is true when the phone is only being rotated,
    // and we do not want to lock the app for a rotation.
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            lockViewModel.lockApp()
        }
    }
}