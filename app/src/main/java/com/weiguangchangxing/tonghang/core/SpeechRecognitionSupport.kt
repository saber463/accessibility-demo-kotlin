package com.weiguangchangxing.tonghang.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

enum class SpeechRecognitionMode {
    EMBEDDED_SERVICE,
    SYSTEM_ACTIVITY,
    UNSUPPORTED
}

data class SpeechRecognitionSupport(
    val mode: SpeechRecognitionMode,
    val summary: String,
    val fallbackHint: String,
    val hasEmbeddedService: Boolean,
    val hasSystemActivity: Boolean
) {
    val canDoSpeechToText: Boolean
        get() = mode != SpeechRecognitionMode.UNSUPPORTED
}

object SpeechRecognitionSupportDetector {
    fun fromCapabilities(
        hasEmbeddedService: Boolean,
        hasSystemActivity: Boolean
    ): SpeechRecognitionSupport {
        return when {
            hasEmbeddedService -> SpeechRecognitionSupport(
                mode = SpeechRecognitionMode.EMBEDDED_SERVICE,
                summary = "当前设备支持原生语音识别服务。",
                fallbackHint = "可直接进行语音转文字。",
                hasEmbeddedService = true,
                hasSystemActivity = hasSystemActivity
            )

            hasSystemActivity -> SpeechRecognitionSupport(
                mode = SpeechRecognitionMode.SYSTEM_ACTIVITY,
                summary = "当前设备缺少嵌入式识别服务，已切换系统语音面板兼容模式。",
                fallbackHint = "语音转文字会通过系统语音面板完成。",
                hasEmbeddedService = false,
                hasSystemActivity = true
            )

            else -> SpeechRecognitionSupport(
                mode = SpeechRecognitionMode.UNSUPPORTED,
                summary = "当前设备未提供语音识别服务。",
                fallbackHint = "你仍可使用手动输入、粘贴朗读与系统 TTS 播报。",
                hasEmbeddedService = false,
                hasSystemActivity = false
            )
        }
    }

    fun inspect(context: Context): SpeechRecognitionSupport {
        val hasEmbedded = SpeechRecognizer.isRecognitionAvailable(context)
        val hasActivity = context.packageManager.hasRecognizerActivity()
        return fromCapabilities(hasEmbedded, hasActivity)
    }

    private fun PackageManager.hasRecognizerActivity(): Boolean {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())) != null
        } else {
            @Suppress("DEPRECATION")
            resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
        }
    }
}
