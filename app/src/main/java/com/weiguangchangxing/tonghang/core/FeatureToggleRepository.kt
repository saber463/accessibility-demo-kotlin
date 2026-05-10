package com.weiguangchangxing.tonghang.core

import android.content.Context

data class FeatureDescriptor(
    val key: String,
    val title: String,
    val description: String
)

object FeatureCatalog {
    val cameraPreview = FeatureDescriptor("camera_preview", "摄像头预览", "高分辨率后置摄像头画面")
    val speechToText = FeatureDescriptor("speech_to_text", "语音转文字", "语音输入与系统识别")
    val tts = FeatureDescriptor("tts", "文本朗读", "系统 TTS 播报与结果朗读")
    val flashlight = FeatureDescriptor("flashlight", "手电筒", "闪光灯照明控制")
    val vibration = FeatureDescriptor("vibration", "震动提醒", "靠近障碍或交互反馈时的震动")
    val volumePanel = FeatureDescriptor("volume_panel", "音量面板", "唤起系统音量面板")
    val quickSettingsTile = FeatureDescriptor("quick_settings_tile", "快捷设置磁贴", "从系统下拉快捷开关快速进入应用")
    val accelerometer = FeatureDescriptor("accelerometer", "加速度计", "读取设备移动强度")
    val gyroscope = FeatureDescriptor("gyroscope", "陀螺仪", "读取姿态角速度")
    val stepCounter = FeatureDescriptor("step_counter", "计步器", "读取步数传感器数据")
    val clipboard = FeatureDescriptor("clipboard", "剪贴板朗读", "粘贴即预览朗读")

    val highPriorityFeatures = listOf(
        cameraPreview,
        speechToText,
        tts,
        flashlight,
        vibration,
        volumePanel,
        quickSettingsTile,
        accelerometer,
        gyroscope,
        stepCounter,
        clipboard
    )
}

class FeatureToggleRepository(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isEnabled(featureKey: String): Boolean {
        return preferences.getBoolean(featureKey, true)
    }

    fun update(featureKey: String, enabled: Boolean) {
        preferences.edit().putBoolean(featureKey, enabled).apply()
    }

    fun snapshot(): Map<String, Boolean> {
        return FeatureCatalog.highPriorityFeatures.associate { it.key to isEnabled(it.key) }
    }

    companion object {
        private const val PREFS_NAME = "tonghang_feature_toggles"
    }
}
