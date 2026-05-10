package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechRecognitionSupportDetectorTest {
    @Test
    fun `嵌入式识别可用时应优先选择原生服务`() {
        val support = SpeechRecognitionSupportDetector.fromCapabilities(
            hasEmbeddedService = true,
            hasSystemActivity = true
        )

        assertEquals(SpeechRecognitionMode.EMBEDDED_SERVICE, support.mode)
        assertTrue(support.canDoSpeechToText)
    }

    @Test
    fun `仅系统语音面板可用时应降级到兼容模式`() {
        val support = SpeechRecognitionSupportDetector.fromCapabilities(
            hasEmbeddedService = false,
            hasSystemActivity = true
        )

        assertEquals(SpeechRecognitionMode.SYSTEM_ACTIVITY, support.mode)
        assertTrue(support.canDoSpeechToText)
    }

    @Test
    fun `两种能力都缺失时应返回不支持状态`() {
        val support = SpeechRecognitionSupportDetector.fromCapabilities(
            hasEmbeddedService = false,
            hasSystemActivity = false
        )

        assertEquals(SpeechRecognitionMode.UNSUPPORTED, support.mode)
        assertFalse(support.canDoSpeechToText)
    }
}
