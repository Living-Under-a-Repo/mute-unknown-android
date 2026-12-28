package com.dynamicdevapps.muteunknown.core

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object CallVibrationHelper {

    // 4 clean incoming-call pulses (~3.2 seconds total, stops automatically)
    private val CALL_VIBRATION_PATTERN = longArrayOf(
        0L, 500L, 350L, 500L, 350L, 500L, 350L, 500L
    )

    private val TEST_VIBRATION_PATTERN = longArrayOf(0L, 350L, 200L, 350L)

    /**
     * Triggers an incoming-call vibration pulse when the user chooses "Vibrate" for unknown callers.
     * Respects Total Silent mode and Do Not Disturb unless [isTest] is true.
     */
    fun vibrateForUnknownCall(context: Context, isTest: Boolean = false) {
        val appContext = context.applicationContext

        if (!isTest) {
            val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager?.ringerMode == AudioManager.RINGER_MODE_SILENT) {
                return
            }

            val notifManager =
                appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val filter = notifManager?.currentInterruptionFilter
            if (filter == NotificationManager.INTERRUPTION_FILTER_NONE ||
                filter == NotificationManager.INTERRUPTION_FILTER_ALARMS
            ) {
                return
            }
        }

        val pattern = if (isTest) TEST_VIBRATION_PATTERN else CALL_VIBRATION_PATTERN
        val effect = VibrationEffect.createWaveform(pattern, -1)

        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_RINGTONE)
                    .build()
                vibrator.vibrate(effect, attrs)
            } else {
                val audioAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect, audioAttrs)
            }
        } catch (_: Exception) {
            // Device may restrict or lack vibration hardware
        }
    }
}
