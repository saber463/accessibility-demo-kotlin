package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceAssistantIntegrationTest {
    @Test
    fun `应优先识别小爱同学`() {
        val app = VoiceAssistantIntegration.detect(
            installedPackages = setOf("com.miui.voiceassist", "com.huawei.vassistant")
        )
        assertEquals("小爱同学", app?.displayName)
    }

    @Test
    fun `未安装候选语音助手时返回空`() {
        assertNull(VoiceAssistantIntegration.detect(installedPackages = setOf("com.example.other")))
    }
}
