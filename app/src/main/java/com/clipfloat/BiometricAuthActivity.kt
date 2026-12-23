package com.clipfloat

import android.os.Bundle
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricAuthActivity : FragmentActivity() {

    private var resultEmitted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val language = AppLocalization.loadLanguage(this)
        val strings = AppLocalization.strings(language)

        if (!SecurityManager.isBiometricAvailable(this)) {
            emitOnce(BiometricAuthEvent.Error(strings.biometricUnavailable))
            finishSilently()
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    emitOnce(BiometricAuthEvent.Success)
                    finishSilently()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    val event = when (errorCode) {
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_CANCELED -> BiometricAuthEvent.Cancelled
                        else -> BiometricAuthEvent.Error(
                            errString.toString().ifBlank { strings.biometricAuthFailed }
                        )
                    }
                    emitOnce(event)
                    finishSilently()
                }

                override fun onAuthenticationFailed() {
                    // System prompt stays open and allows retry
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(strings.biometricPromptTitle)
            .setSubtitle(strings.biometricPromptSubtitle)
            .setNegativeButtonText(strings.biometricUsePassword)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .build()

        runCatching {
            prompt.authenticate(promptInfo)
        }.onFailure {
            emitOnce(BiometricAuthEvent.Error(strings.biometricAuthFailed))
            finishSilently()
        }
    }

    override fun onDestroy() {
        if (!resultEmitted) {
            emitOnce(BiometricAuthEvent.Cancelled)
        }
        super.onDestroy()
    }

    private fun emitOnce(event: BiometricAuthEvent) {
        if (resultEmitted) return
        resultEmitted = true
        SecurityManager.emitAuthEvent(event)
    }

    private fun finishSilently() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
