package com.weiguangchangxing.tonghang.core

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechInputErrorMapperTest {
    @Test
    fun `网络超时错误应映射为可读提示`() {
        val failure = SpeechInputErrorMapper.fromRecognizerError(SpeechRecognizer.ERROR_NETWORK_TIMEOUT)

        assertEquals("network_timeout", failure.telemetryCode)
        assertEquals("语音服务连接超时，请检查网络后重试。", failure.userMessage)
    }

    @Test
    fun `权限不足错误应映射为授权提示`() {
        val failure = SpeechInputErrorMapper.fromRecognizerError(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)

        assertEquals("permission_denied", failure.telemetryCode)
        assertEquals("麦克风权限未开启，请先授权后再使用。", failure.userMessage)
    }

    @Test
    fun `服务忙错误应映射为稍后重试提示`() {
        val failure = SpeechInputErrorMapper.fromRecognizerError(SpeechRecognizer.ERROR_RECOGNIZER_BUSY)

        assertEquals("recognizer_busy", failure.telemetryCode)
        assertEquals("语音识别服务正忙，请稍后再试。", failure.userMessage)
    }
}
