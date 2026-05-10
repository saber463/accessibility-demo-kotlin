package com.weiguangchangxing.tonghang.core

import android.speech.tts.TextToSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TtsSupportTest {
    @Test
    fun `应优先返回默认引擎和已安装候选引擎`() {
        val engines = TtsSupport.resolveEngineCandidates(
            installedPackages = setOf("com.google.android.tts", "com.iflytek.speechcloud"),
            defaultEnginePackage = "com.google.android.tts"
        )
        assertTrue(engines.first().packageName == "com.google.android.tts")
        assertTrue(engines.any { it.packageName == "com.iflytek.speechcloud" })
    }

    @Test
    fun `中文语言缺失时应给出明确提示`() {
        assertEquals("中文语言包缺失", TtsSupport.describeLanguageResult(TextToSpeech.LANG_MISSING_DATA))
    }

    @Test
    fun `应根据音色偏好选择匹配 voice`() {
        val female = TtsSupport.chooseVoiceName(
            availableVoiceNames = listOf("google-zh-female", "google-zh-male"),
            profile = TtsVoiceProfile.FEMALE
        )
        val male = TtsSupport.chooseVoiceName(
            availableVoiceNames = listOf("google-zh-female", "google-zh-male"),
            profile = TtsVoiceProfile.MALE
        )
        assertNotNull(female)
        assertNotNull(male)
        assertTrue(female!!.contains("female"))
        assertTrue(male!!.contains("male"))
    }
}
