package com.example.geojournal.util

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricHelper(private val activity: FragmentActivity) {

    // Fingerprint or face, and the phone PIN or pattern as a back up.
    // This covers almost every phone.
    private val allowed = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL

    // true if the phone has a fingerprint, face, PIN or pattern set up
    fun canAuthenticate(): Boolean {
        val result = BiometricManager.from(activity).canAuthenticate(allowed)
        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    // shows the Android unlock window
    fun authenticate(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onError(errString.toString())
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock GeoJournal")
            .setSubtitle("Confirm that it is you")
            .setAllowedAuthenticators(allowed)
            .build()

        prompt.authenticate(info)
    }
}