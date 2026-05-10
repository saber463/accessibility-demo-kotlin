package com.weiguangchangxing.tonghang.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

data class VoiceAssistantApp(
    val displayName: String,
    val packageName: String
)

object VoiceAssistantIntegration {
    private val candidates = listOf(
        VoiceAssistantApp(displayName = "小爱同学", packageName = "com.miui.voiceassist"),
        VoiceAssistantApp(displayName = "小艺", packageName = "com.huawei.vassistant"),
        VoiceAssistantApp(displayName = "Breeno", packageName = "com.heytap.speechassist")
    )

    fun detect(installedPackages: Set<String>): VoiceAssistantApp? {
        return candidates.firstOrNull { installedPackages.contains(it.packageName) }
    }

    fun buildLaunchIntent(context: Context, app: VoiceAssistantApp?): Intent {
        if (app == null) {
            return Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val packageManager = context.packageManager
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent != null) {
            return launchIntent.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("target_package", context.packageName)
            }
        }

        return Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", app.packageName, null)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
