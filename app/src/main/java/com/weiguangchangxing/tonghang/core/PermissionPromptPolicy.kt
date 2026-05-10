package com.weiguangchangxing.tonghang.core

data class VoicePermissionFlags(
    val hasRequestedAtLaunch: Boolean,
    val deniedOnce: Boolean
)

object PermissionPromptPolicy {
    fun shouldAutoRequest(
        isGranted: Boolean,
        flags: VoicePermissionFlags
    ): Boolean {
        return !isGranted && !flags.hasRequestedAtLaunch && !flags.deniedOnce
    }

    fun shouldShowSettingsGuidance(
        isGranted: Boolean,
        flags: VoicePermissionFlags
    ): Boolean {
        return !isGranted && flags.deniedOnce
    }
}
