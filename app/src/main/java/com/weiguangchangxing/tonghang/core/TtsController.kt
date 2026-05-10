package com.weiguangchangxing.tonghang.core

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.Voice
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class TtsRuntimeStatus(
    val ready: Boolean,
    val engineName: String,
    val message: String,
    val voiceProfile: TtsVoiceProfile
)

class TtsController(context: Context) {
    private val appContext = context.applicationContext
    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private val startCallbacks = ConcurrentHashMap<String, () -> Unit>()
    private val doneCallbacks = ConcurrentHashMap<String, () -> Unit>()
    private var runtimeStatus = TtsRuntimeStatus(
        ready = false,
        engineName = "初始化中",
        message = "TTS 引擎初始化中",
        voiceProfile = TtsVoiceProfile.FEMALE
    )
    private var engineCandidates: List<TtsEngineCandidate> = emptyList()
    private var currentEngineIndex = 0

    init {
        engineCandidates = TtsSupport.resolveEngineCandidates(
            installedPackages = installedEnginePackages(),
            defaultEnginePackage = null
        )
        initializeEngine(0)
    }

    fun speak(
        text: String,
        rate: Float = 1.0f,
        volume: Float = 1.0f,
        flush: Boolean = true,
        onStart: (() -> Unit)? = null,
        onDone: (() -> Unit)? = null
    ): Boolean {
        val tts = textToSpeech ?: return false
        if (!isReady) return false

        val utteranceId = UUID.randomUUID().toString()
        if (onStart != null) {
            startCallbacks[utteranceId] = onStart
        }
        if (onDone != null) {
            doneCallbacks[utteranceId] = onDone
        }

        tts.setSpeechRate(rate)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
            putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
        }
        val speakResult = tts.speak(
            text,
            if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
            params,
            utteranceId
        )
        if (speakResult < 0) {
            runtimeStatus = runtimeStatus.copy(message = "朗读调用失败，错误码=$speakResult")
            clearCallbacks(utteranceId)
            return false
        }
        return true
    }

    fun stop() {
        textToSpeech?.stop()
        startCallbacks.clear()
        doneCallbacks.clear()
    }

    fun shutdown() {
        stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isReady = false
    }

    fun status(): TtsRuntimeStatus = runtimeStatus

    fun setVoiceProfile(profile: TtsVoiceProfile) {
        runtimeStatus = runtimeStatus.copy(voiceProfile = profile)
        val targetVoiceName = TtsSupport.chooseVoiceName(
            availableVoiceNames = textToSpeech
                ?.voices
                ?.filter { it.locale?.language == TtsSupport.preferredLocale().language }
                ?.map(Voice::getName)
                .orEmpty(),
            profile = profile
        )
        val selectedVoice = textToSpeech?.voices?.firstOrNull { it.name == targetVoiceName }
        if (selectedVoice != null) {
            textToSpeech?.voice = selectedVoice
        }
    }

    fun buildInstallDataIntent(): Intent {
        return Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    private fun initializeEngine(index: Int) {
        currentEngineIndex = index
        val candidate = engineCandidates.getOrNull(index)
        if (candidate == null) {
            runtimeStatus = runtimeStatus.copy(
                ready = false,
                engineName = "不可用",
                message = "没有可用的中文 TTS 引擎，请先安装系统语音引擎或语言包。"
            )
            return
        }

        textToSpeech?.shutdown()
        isReady = false
        runtimeStatus = runtimeStatus.copy(
            ready = false,
            engineName = candidate.displayName,
            message = "正在初始化 ${candidate.displayName}"
        )

        textToSpeech = if (candidate.packageName.isNullOrBlank()) {
            TextToSpeech(appContext) { status -> onEngineInitialized(status, candidate) }
        } else {
            TextToSpeech(appContext, { status -> onEngineInitialized(status, candidate) }, candidate.packageName)
        }
    }

    private fun onEngineInitialized(status: Int, candidate: TtsEngineCandidate) {
        if (status != TextToSpeech.SUCCESS) {
            initializeEngine(currentEngineIndex + 1)
            return
        }

        val tts = textToSpeech ?: run {
            initializeEngine(currentEngineIndex + 1)
            return
        }
        val languageResult = tts.setLanguage(TtsSupport.preferredLocale())
        val canSpeakChinese = languageResult == TextToSpeech.LANG_AVAILABLE ||
            languageResult == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
            languageResult == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE

        if (!canSpeakChinese) {
            runtimeStatus = runtimeStatus.copy(
                ready = false,
                engineName = candidate.displayName,
                message = TtsSupport.describeLanguageResult(languageResult)
            )
            initializeEngine(currentEngineIndex + 1)
            return
        }

        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                utteranceId?.let { startCallbacks.remove(it)?.invoke() }
            }

            override fun onDone(utteranceId: String?) {
                utteranceId?.let { doneCallbacks.remove(it)?.invoke() }
            }

            @Deprecated("Framework compatibility override")
            override fun onError(utteranceId: String?) {
                utteranceId?.let { clearCallbacks(it) }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                utteranceId?.let { clearCallbacks(it) }
                runtimeStatus = runtimeStatus.copy(message = "TTS 播报失败，错误码=$errorCode")
            }
        })
        isReady = true
        runtimeStatus = runtimeStatus.copy(
            ready = true,
            engineName = candidate.displayName,
            message = "中文朗读已就绪"
        )
        setVoiceProfile(runtimeStatus.voiceProfile)
    }

    private fun clearCallbacks(utteranceId: String) {
        startCallbacks.remove(utteranceId)
        doneCallbacks.remove(utteranceId)
    }

    private fun installedEnginePackages(): Set<String> {
        return appContext.packageManager.getInstalledPackages(0)
            .map { it.packageName }
            .toSet()
    }
}
