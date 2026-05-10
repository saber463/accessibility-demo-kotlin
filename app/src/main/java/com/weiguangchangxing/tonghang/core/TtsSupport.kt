package com.weiguangchangxing.tonghang.core

import android.speech.tts.TextToSpeech
import java.util.Locale

enum class TtsVoiceProfile(val title: String) {
    FEMALE("女声"),
    MALE("男声")
}

data class TtsEngineCandidate(
    val packageName: String?,
    val displayName: String
)

object TtsSupport {
    val preferredEngineOrder = listOf(
        TtsEngineCandidate(null, "系统默认"),
        TtsEngineCandidate("com.google.android.tts", "Google TTS"),
        TtsEngineCandidate("com.iflytek.speechcloud", "讯飞语音")
    )

    fun describeLanguageResult(result: Int): String {
        return when (result) {
            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> "中文语言包可用"
            TextToSpeech.LANG_MISSING_DATA -> "中文语言包缺失"
            TextToSpeech.LANG_NOT_SUPPORTED -> "当前引擎不支持中文"
            else -> "TTS 引擎初始化异常"
        }
    }

    fun resolveEngineCandidates(
        installedPackages: Set<String>,
        defaultEnginePackage: String?
    ): List<TtsEngineCandidate> {
        val result = linkedSetOf<TtsEngineCandidate>()
        if (!defaultEnginePackage.isNullOrBlank()) {
            result += TtsEngineCandidate(defaultEnginePackage, "系统默认引擎")
        }
        preferredEngineOrder.forEach { candidate ->
            if (candidate.packageName == null || installedPackages.contains(candidate.packageName)) {
                result += candidate
            }
        }
        return result.toList()
    }

    fun preferredLocale(): Locale = Locale.SIMPLIFIED_CHINESE

    fun chooseVoiceName(
        availableVoiceNames: List<String>,
        profile: TtsVoiceProfile
    ): String? {
        val normalized = availableVoiceNames.map { it.lowercase() }
        val preferredKeywords = when (profile) {
            TtsVoiceProfile.FEMALE -> listOf("female", "woman", "girl", "xiaoyan", "f")
            TtsVoiceProfile.MALE -> listOf("male", "man", "boy", "xiaoyu", "m")
        }
        preferredKeywords.forEach { keyword ->
            val index = normalized.indexOfFirst { it.contains(keyword) }
            if (index >= 0) {
                return availableVoiceNames[index]
            }
        }
        return availableVoiceNames.firstOrNull()
    }
}
