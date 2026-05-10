package com.weiguangchangxing.tonghang.core

import android.content.Context

class AppPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getVoicePermissionFlags(): VoicePermissionFlags {
        return VoicePermissionFlags(
            hasRequestedAtLaunch = preferences.getBoolean(KEY_VOICE_PERMISSION_REQUESTED, false),
            deniedOnce = preferences.getBoolean(KEY_VOICE_PERMISSION_DENIED, false)
        )
    }

    fun markVoicePermissionRequested() {
        preferences.edit().putBoolean(KEY_VOICE_PERMISSION_REQUESTED, true).apply()
    }

    fun updateVoicePermissionResult(granted: Boolean) {
        preferences.edit()
            .putBoolean(KEY_VOICE_PERMISSION_REQUESTED, true)
            .putBoolean(KEY_VOICE_PERMISSION_DENIED, !granted)
            .apply()
    }

    fun hasPlayedAccessibilityGuide(): Boolean {
        return preferences.getBoolean(KEY_ACCESSIBILITY_GUIDE_PLAYED, false)
    }

    fun markAccessibilityGuidePlayed() {
        preferences.edit().putBoolean(KEY_ACCESSIBILITY_GUIDE_PLAYED, true).apply()
    }

    fun hasCheckedRecordConfig(): Boolean {
        return preferences.getBoolean(KEY_RECORD_CONFIG_CHECKED, false)
    }

    fun markRecordConfigChecked() {
        preferences.edit().putBoolean(KEY_RECORD_CONFIG_CHECKED, true).apply()
    }

    fun hasSeenAccessibilityWizard(): Boolean {
        return preferences.getBoolean(KEY_ACCESSIBILITY_WIZARD_SEEN, false)
    }

    fun markAccessibilityWizardSeen() {
        preferences.edit().putBoolean(KEY_ACCESSIBILITY_WIZARD_SEEN, true).apply()
    }

    fun hasSeenBatteryGuide(): Boolean {
        return preferences.getBoolean(KEY_BATTERY_GUIDE_SEEN, false)
    }

    fun markBatteryGuideSeen() {
        preferences.edit().putBoolean(KEY_BATTERY_GUIDE_SEEN, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "tonghang_accessibility_preferences"
        private const val KEY_VOICE_PERMISSION_REQUESTED = "voice_permission_requested"
        private const val KEY_VOICE_PERMISSION_DENIED = "voice_permission_denied"
        private const val KEY_ACCESSIBILITY_GUIDE_PLAYED = "accessibility_guide_played"
        private const val KEY_RECORD_CONFIG_CHECKED = "record_config_checked"
        private const val KEY_ACCESSIBILITY_WIZARD_SEEN = "accessibility_wizard_seen"
        private const val KEY_BATTERY_GUIDE_SEEN = "battery_guide_seen"
    }
}
