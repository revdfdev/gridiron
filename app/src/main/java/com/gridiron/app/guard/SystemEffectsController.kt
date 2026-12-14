package com.gridiron.app.guard

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.gridiron.app.data.GridIronState
import com.gridiron.app.data.PhoneMode

object SystemEffectsController {
    private const val PREFS_NAME = "gridiron_system_effects"
    private const val KEY_MANAGING_DND = "managing_dnd"
    private const val KEY_PREV_DND_FILTER = "prev_dnd_filter"
    private const val KEY_MANAGING_GRAYSCALE = "managing_grayscale"
    private const val KEY_PREV_DALTONIZER_ENABLED = "prev_daltonizer_enabled"
    private const val KEY_PREV_DALTONIZER_MODE = "prev_daltonizer_mode"

    private const val SETTING_DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
    private const val SETTING_DALTONIZER_MODE = "accessibility_display_daltonizer"
    private const val DALTONIZER_MONOCHROMACY = 0

    fun hasNotificationPolicyAccess(context: Context): Boolean {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        return nm.isNotificationPolicyAccessGranted
    }

    fun hasWriteSecureSettings(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun syncForState(context: Context, state: GridIronState) {
        val appContext = context.applicationContext
        val wantDnd = when (state.activeMode) {
            PhoneMode.BUSY -> state.busyRules.enableDnd
            PhoneMode.HARDCORE -> state.hardcoreRules.enableDnd
            PhoneMode.NORMAL, PhoneMode.KIDS -> false
        }
        val wantGrayscale = state.activeMode == PhoneMode.HARDCORE && state.hardcoreRules.enableGrayscale

        applyDnd(appContext, wantDnd)
        applyGrayscale(appContext, wantGrayscale)
    }

    private fun applyDnd(context: Context, enable: Boolean) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (!nm.isNotificationPolicyAccessGranted) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        try {
            val isManaging = prefs.getBoolean(KEY_MANAGING_DND, false)
            if (enable) {
                if (!isManaging) {
                    prefs.edit {
                        putBoolean(KEY_MANAGING_DND, true)
                        putInt(KEY_PREV_DND_FILTER, nm.currentInterruptionFilter)
                    }
                }
                if (nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_NONE) {
                    nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE)
                }
            } else if (isManaging) {
                val prev = prefs.getInt(KEY_PREV_DND_FILTER, NotificationManager.INTERRUPTION_FILTER_ALL)
                nm.setInterruptionFilter(prev)
                prefs.edit {
                    putBoolean(KEY_MANAGING_DND, false)
                    remove(KEY_PREV_DND_FILTER)
                }
            }
        } catch (_: SecurityException) {
            // Policy access may be revoked externally; ignore safely.
        }
    }

    private fun applyGrayscale(context: Context, enable: Boolean) {
        if (!hasWriteSecureSettings(context)) return
        val resolver = context.contentResolver
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        try {
            val isManaging = prefs.getBoolean(KEY_MANAGING_GRAYSCALE, false)
            if (enable) {
                if (!isManaging) {
                    val prevEnabled = Settings.Secure.getInt(resolver, SETTING_DALTONIZER_ENABLED, 0)
                    val prevMode = Settings.Secure.getInt(resolver, SETTING_DALTONIZER_MODE, -1)
                    prefs.edit {
                        putBoolean(KEY_MANAGING_GRAYSCALE, true)
                        putInt(KEY_PREV_DALTONIZER_ENABLED, prevEnabled)
                        putInt(KEY_PREV_DALTONIZER_MODE, prevMode)
                    }
                }
                Settings.Secure.putInt(resolver, SETTING_DALTONIZER_ENABLED, 1)
                Settings.Secure.putInt(resolver, SETTING_DALTONIZER_MODE, DALTONIZER_MONOCHROMACY)
            } else if (isManaging) {
                val prevEnabled = prefs.getInt(KEY_PREV_DALTONIZER_ENABLED, 0)
                val prevMode = prefs.getInt(KEY_PREV_DALTONIZER_MODE, -1)
                Settings.Secure.putInt(resolver, SETTING_DALTONIZER_ENABLED, prevEnabled)
                if (prevMode >= 0) {
                    Settings.Secure.putInt(resolver, SETTING_DALTONIZER_MODE, prevMode)
                }
                prefs.edit {
                    putBoolean(KEY_MANAGING_GRAYSCALE, false)
                    remove(KEY_PREV_DALTONIZER_ENABLED)
                    remove(KEY_PREV_DALTONIZER_MODE)
                }
            }
        } catch (_: SecurityException) {
            // WRITE_SECURE_SETTINGS may be revoked; ignore safely.
        }
    }
}
