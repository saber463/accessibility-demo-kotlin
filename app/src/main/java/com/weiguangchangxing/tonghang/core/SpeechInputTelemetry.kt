package com.weiguangchangxing.tonghang.core

import android.content.Context
import android.util.Log

data class SpeechInputFailure(
    val userMessage: String,
    val telemetryCode: String
)

class SpeechInputTelemetry(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun reportFailure(failure: SpeechInputFailure, detail: String? = null) {
        val key = "speech_failure_${failure.telemetryCode}"
        val currentCount = preferences.getInt(key, 0)
        preferences.edit().putInt(key, currentCount + 1).apply()
        Log.e(TAG, "speech_input_failure code=${failure.telemetryCode} detail=${detail.orEmpty()}")
    }

    companion object {
        private const val PREFS_NAME = "tonghang_speech_telemetry"
        private const val TAG = "TongHangSpeech"
    }
}
