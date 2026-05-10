package com.weiguangchangxing.tonghang.core

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat

object SpeechInputErrorMapper {
    fun fromRecognizerError(errorCode: Int): SpeechInputFailure {
        return when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> SpeechInputFailure("麦克风采集异常，请稍后重试。", "audio_error")
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> SpeechInputFailure("语音服务连接超时，请检查网络后重试。", "network_timeout")
            SpeechRecognizer.ERROR_NETWORK -> SpeechInputFailure("语音服务连接失败，请检查网络后重试。", "network_error")
            SpeechRecognizer.ERROR_SERVER,
            SpeechRecognizer.ERROR_SERVER_DISCONNECTED -> SpeechInputFailure("语音服务暂时不可用，请稍后再试。", "service_unavailable")
            SpeechRecognizer.ERROR_CLIENT -> SpeechInputFailure("语音输入未正常完成，请重新尝试。", "client_error")
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
            SpeechRecognizer.ERROR_NO_MATCH -> SpeechInputFailure("没有识别到有效语音，请再说一遍。", "no_match")
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> SpeechInputFailure("语音识别服务正忙，请稍后再试。", "recognizer_busy")
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> SpeechInputFailure("麦克风权限未开启，请先授权后再使用。", "permission_denied")
            else -> SpeechInputFailure("语音输入暂时不可用，请稍后再试。", "unknown_error")
        }
    }

    fun fromThrowable(context: Context, throwable: Throwable): SpeechInputFailure {
        return when (throwable) {
            is ActivityNotFoundException ->
                SpeechInputFailure("当前设备不支持语音识别服务。", "activity_not_found")
            is SecurityException ->
                SpeechInputFailure("麦克风权限未开启，请先授权后再使用。", "security_exception")
            else -> {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    SpeechInputFailure("麦克风权限未开启，请先授权后再使用。", "permission_denied")
                } else {
                    SpeechInputFailure("语音输入服务启动失败，请稍后再试。", "start_failed")
                }
            }
        }
    }
}
