package com.weiguangchangxing.tonghang

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.widget.Toast
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.weiguangchangxing.tonghang.core.AccessibilityTools
import com.weiguangchangxing.tonghang.core.AppPreferences
import com.weiguangchangxing.tonghang.core.DeviceProfile
import com.weiguangchangxing.tonghang.core.DeviceProfileEvaluator
import com.weiguangchangxing.tonghang.core.FeatureCatalog
import com.weiguangchangxing.tonghang.core.FeatureDescriptor
import com.weiguangchangxing.tonghang.core.FeatureToggleRepository
import com.weiguangchangxing.tonghang.core.GuideContent
import com.weiguangchangxing.tonghang.core.LocalUsageAnalytics
import com.weiguangchangxing.tonghang.core.PermissionGuide
import com.weiguangchangxing.tonghang.core.PermissionStepId
import com.weiguangchangxing.tonghang.core.PermissionStepStatus
import com.weiguangchangxing.tonghang.core.PermissionPromptPolicy
import com.weiguangchangxing.tonghang.core.ReadAloudTextHelper
import com.weiguangchangxing.tonghang.core.RecordConfig
import com.weiguangchangxing.tonghang.core.RecordConfigRepository
import com.weiguangchangxing.tonghang.core.SpeechInputErrorMapper
import com.weiguangchangxing.tonghang.core.SpeechInputFailure
import com.weiguangchangxing.tonghang.core.SpeechInputTelemetry
import com.weiguangchangxing.tonghang.core.SpeechRecognitionMode
import com.weiguangchangxing.tonghang.core.SpeechRecognitionSupport
import com.weiguangchangxing.tonghang.core.SpeechRecognitionSupportDetector
import com.weiguangchangxing.tonghang.core.TtsController
import com.weiguangchangxing.tonghang.core.TtsRuntimeStatus
import com.weiguangchangxing.tonghang.core.TtsVoiceProfile
import com.weiguangchangxing.tonghang.core.VoiceAssistantApp
import com.weiguangchangxing.tonghang.core.VoiceAssistantIntegration
import com.weiguangchangxing.tonghang.core.VoicePermissionFlags
import com.weiguangchangxing.tonghang.ui.theme.TongHangTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val TAG = "TongHangMain"
private const val APP_VERSION = "1.1"
private const val SPLASH_DURATION_MS = 2600L
private const val ACCESSIBILITY_GUIDE_TEXT = "已开启无障碍模式，即将进入语音交互界面"
private val CHANGELOG_ITEMS = listOf(
    "语音识别兼容模式：优先嵌入式识别，失败后回退系统语音面板",
    "全新高对比 UI：统一配色、间距、标题层级与状态提示",
    "权限与策略实时同步：授权、拒绝、后台限制会立刻刷新",
    "新增无障碍权限向导、后台静默策略引导与关于页版本说明",
    "接入高频系统能力开关组，并用本地埋点记录使用率"
)

data class HomeBootstrapData(
    val deviceProfile: DeviceProfile,
    val accessibilityEnabled: Boolean,
    val launchVideoAvailable: Boolean,
    val speechSupport: SpeechRecognitionSupport
)

class MainActivity : ComponentActivity() {
    private lateinit var ttsController: TtsController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ttsController = TtsController(this)
        setContent {
            TongHangTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppRoot(ttsController = ttsController)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsController.shutdown()
    }
}

@Composable
private fun AppRoot(ttsController: TtsController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val preferences = remember(context) { AppPreferences(context) }
    val recordConfigRepository = remember(context) { RecordConfigRepository(context) }
    val speechTelemetry = remember(context) { SpeechInputTelemetry(context) }
    val featureToggleRepository = remember(context) { FeatureToggleRepository(context) }
    val analytics = remember(context) { LocalUsageAnalytics(context) }

    var voiceGranted by rememberSaveable { mutableStateOf(context.hasPermission(Manifest.permission.RECORD_AUDIO)) }
    var cameraGranted by rememberSaveable { mutableStateOf(context.hasPermission(Manifest.permission.CAMERA)) }
    var storageGranted by rememberSaveable { mutableStateOf(context.hasStoragePermissionCompat()) }
    var overlayGranted by rememberSaveable { mutableStateOf(context.canDrawOverlayCompat()) }
    var activityRecognitionGranted by rememberSaveable { mutableStateOf(context.hasActivityRecognitionPermission()) }
    var voicePermanentDenied by rememberSaveable { mutableStateOf(false) }
    var cameraPermanentDenied by rememberSaveable { mutableStateOf(false) }
    var storagePermanentDenied by rememberSaveable { mutableStateOf(false) }
    var nextPermissionRetryAt by rememberSaveable { mutableLongStateOf(0L) }
    var pendingRetryStep by rememberSaveable { mutableStateOf<PermissionStepId?>(null) }
    var voiceFlags by remember { mutableStateOf(preferences.getVoicePermissionFlags()) }
    var accessibilityEnabled by rememberSaveable { mutableStateOf(AccessibilityTools.isAccessibilityModeEnabled(context)) }
    var backgroundRestricted by rememberSaveable { mutableStateOf(context.isBackgroundRestrictedCompat()) }
    var recognizedText by rememberSaveable { mutableStateOf("点击开始语音转文字后即可听写输入。") }
    var speechStatusMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var readAloudText by rememberSaveable { mutableStateOf("") }
    var activeParagraphIndex by rememberSaveable { mutableStateOf(-1) }
    var isReadingAloud by rememberSaveable { mutableStateOf(false) }
    var isListening by rememberSaveable { mutableStateOf(false) }
    var splashElapsed by rememberSaveable { mutableStateOf(false) }
    var splashSkipped by rememberSaveable { mutableStateOf(false) }
    var homeDataReady by rememberSaveable { mutableStateOf(false) }
    var showMissingRecordDialog by rememberSaveable { mutableStateOf(false) }
    var showAccessibilityGuideDialog by rememberSaveable { mutableStateOf(false) }
    var showAccessibilityRequiredDialog by rememberSaveable { mutableStateOf(false) }
    var showBatteryGuideDialog by rememberSaveable { mutableStateOf(false) }
    var recordConfig by remember { mutableStateOf(RecordConfig(recordNumber = null, source = "missing")) }
    var featureToggles by remember { mutableStateOf(featureToggleRepository.snapshot()) }
    var ttsStatus by remember { mutableStateOf(ttsController.status()) }
    var assistantApp by remember { mutableStateOf(context.detectVoiceAssistantApp()) }
    var bootstrapData by remember {
        mutableStateOf(
            HomeBootstrapData(
                deviceProfile = DeviceProfileEvaluator.fromContext(context),
                accessibilityEnabled = accessibilityEnabled,
                launchVideoAvailable = launchVideoExists(context),
                speechSupport = SpeechRecognitionSupportDetector.inspect(context)
            )
        )
    }
    var welcomeTtsStartedAt by rememberSaveable { mutableLongStateOf(0L) }

    val speechActivityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val resultText = data?.firstOrNull().orEmpty()
            if (resultText.isBlank()) {
                val failure = SpeechInputFailure("没有识别到有效语音，请再说一遍。", "empty_result")
                speechStatusMessage = failure.userMessage
                speechTelemetry.reportFailure(failure, "activity_empty_result")
            } else {
                recognizedText = resultText
                speechStatusMessage = "已通过系统语音面板完成识别。"
                analytics.trackFeatureUsage(FeatureCatalog.speechToText.key)
                if (featureEnabled(featureToggles, FeatureCatalog.tts)) {
                    ttsController.speak("识别结果是：$resultText")
                }
            }
        } else {
            val failure = SpeechInputFailure("语音输入已取消或系统未返回结果。", "activity_cancelled")
            speechStatusMessage = failure.userMessage
            speechTelemetry.reportFailure(failure, "activity_cancelled")
        }
    }

    val speechRecognizer = remember(context, bootstrapData.speechSupport.mode) {
        if (bootstrapData.speechSupport.mode == SpeechRecognitionMode.EMBEDDED_SERVICE) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    val voicePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        voiceGranted = granted
        preferences.updateVoicePermissionResult(granted)
        voiceFlags = preferences.getVoicePermissionFlags()
        voicePermanentDenied = !granted &&
            PermissionGuide.shouldTreatAsPermanentDenial(
                hasRequestedBefore = true,
                shouldShowRationale = context.shouldShowPermissionRationaleCompat(Manifest.permission.RECORD_AUDIO)
            )
        if (!granted) {
            val failure = SpeechInputFailure("麦克风权限未开启，请先授权后再使用。", "permission_denied")
            speechStatusMessage = failure.userMessage
            speechTelemetry.reportFailure(failure, "runtime_permission_denied")
            pendingRetryStep = PermissionStepId.MICROPHONE
            nextPermissionRetryAt = SystemClock.elapsedRealtime() + 30_000L
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
        cameraPermanentDenied = !granted &&
            PermissionGuide.shouldTreatAsPermanentDenial(
                hasRequestedBefore = true,
                shouldShowRationale = context.shouldShowPermissionRationaleCompat(Manifest.permission.CAMERA)
            )
        if (!granted) {
            pendingRetryStep = PermissionStepId.CAMERA
            nextPermissionRetryAt = SystemClock.elapsedRealtime() + 30_000L
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        storageGranted = granted
        storagePermanentDenied = !granted &&
            PermissionGuide.shouldTreatAsPermanentDenial(
                hasRequestedBefore = true,
                shouldShowRationale = context.shouldShowPermissionRationaleCompat(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            )
        if (!granted) {
            pendingRetryStep = PermissionStepId.STORAGE
            nextPermissionRetryAt = SystemClock.elapsedRealtime() + 30_000L
        }
    }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        overlayGranted = context.canDrawOverlayCompat()
        if (!overlayGranted) {
            pendingRetryStep = PermissionStepId.OVERLAY
            nextPermissionRetryAt = SystemClock.elapsedRealtime() + 30_000L
        }
    }

    val activityRecognitionPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        activityRecognitionGranted = granted
        if (!granted) {
            analytics.trackEvent("activity_permission_denied")
        }
    }

    DisposableEffect(lifecycleOwner, speechRecognizer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                voiceGranted = context.hasPermission(Manifest.permission.RECORD_AUDIO)
                cameraGranted = context.hasPermission(Manifest.permission.CAMERA)
                storageGranted = context.hasStoragePermissionCompat()
                overlayGranted = context.canDrawOverlayCompat()
                activityRecognitionGranted = context.hasActivityRecognitionPermission()
                voiceFlags = preferences.getVoicePermissionFlags()
                accessibilityEnabled = AccessibilityTools.isAccessibilityModeEnabled(context)
                backgroundRestricted = context.isBackgroundRestrictedCompat()
                assistantApp = context.detectVoiceAssistantApp()
                ttsStatus = ttsController.status()
                bootstrapData = bootstrapData.copy(
                    accessibilityEnabled = accessibilityEnabled,
                    speechSupport = SpeechRecognitionSupportDetector.inspect(context)
                )
                featureToggles = featureToggleRepository.snapshot()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        if (speechRecognizer != null) {
            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    speechStatusMessage = "正在聆听，请开始说话。"
                }

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) = Unit

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    isListening = false
                }

                override fun onError(error: Int) {
                    isListening = false
                    val failure = SpeechInputErrorMapper.fromRecognizerError(error)
                    speechStatusMessage = failure.userMessage
                    speechTelemetry.reportFailure(failure, "speech_recognizer_error=$error")
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    val data = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val resultText = data?.firstOrNull().orEmpty()
                    if (resultText.isBlank()) {
                        val failure = SpeechInputFailure("没有识别到有效语音，请再说一遍。", "empty_result")
                        speechStatusMessage = failure.userMessage
                        speechTelemetry.reportFailure(failure, "embedded_empty_result")
                    } else {
                        recognizedText = resultText
                        speechStatusMessage = "语音输入成功。"
                        analytics.trackFeatureUsage(FeatureCatalog.speechToText.key)
                        if (featureEnabled(featureToggles, FeatureCatalog.tts)) {
                            ttsController.speak("识别结果是：$resultText")
                        }
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) = Unit

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            speechRecognizer?.destroy()
        }
    }

    LaunchedEffect(Unit) {
        val preloadData = withContext(Dispatchers.Default) {
            HomeBootstrapData(
                deviceProfile = DeviceProfileEvaluator.fromContext(context),
                accessibilityEnabled = AccessibilityTools.isAccessibilityModeEnabled(context),
                launchVideoAvailable = launchVideoExists(context),
                speechSupport = SpeechRecognitionSupportDetector.inspect(context)
            )
        }
        val loadedRecordConfig = withContext(Dispatchers.IO) { recordConfigRepository.load() }
        bootstrapData = preloadData
        recordConfig = loadedRecordConfig
        homeDataReady = true

        if (!loadedRecordConfig.isValid && !preferences.hasCheckedRecordConfig()) {
            showMissingRecordDialog = true
        }
        if (!preloadData.accessibilityEnabled && !preferences.hasSeenAccessibilityWizard()) {
            showAccessibilityGuideDialog = true
        }
        if (backgroundRestricted && !preferences.hasSeenBatteryGuide()) {
            showBatteryGuideDialog = true
        }
        preferences.markRecordConfigChecked()
    }

    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        splashElapsed = true
    }

    LaunchedEffect(voiceGranted, voiceFlags) {
        if (PermissionPromptPolicy.shouldAutoRequest(voiceGranted, voiceFlags)) {
            preferences.markVoicePermissionRequested()
            voiceFlags = preferences.getVoicePermissionFlags()
            delay(450)
            voicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(accessibilityEnabled, splashElapsed, homeDataReady) {
        if (accessibilityEnabled && splashElapsed && homeDataReady && !preferences.hasPlayedAccessibilityGuide()) {
            preferences.markAccessibilityGuidePlayed()
            ttsController.speak(ACCESSIBILITY_GUIDE_TEXT, rate = 0.92f)
        }
    }

    LaunchedEffect(homeDataReady, bootstrapData.speechSupport.mode) {
        if (homeDataReady) {
            analytics.trackEvent("speech_support_mode", bootstrapData.speechSupport.mode.name)
        }
    }

    LaunchedEffect(homeDataReady) {
        repeat(5) {
            delay(300)
            ttsStatus = ttsController.status()
        }
    }

    LaunchedEffect(pendingRetryStep, nextPermissionRetryAt) {
        val step = pendingRetryStep ?: return@LaunchedEffect
        val statuses = permissionStatuses(
            cameraGranted = cameraGranted,
            voiceGranted = voiceGranted,
            storageGranted = storageGranted,
            overlayGranted = overlayGranted,
            cameraPermanentDenied = cameraPermanentDenied,
            voicePermanentDenied = voicePermanentDenied,
            storagePermanentDenied = storagePermanentDenied
        )
        if (PermissionGuide.allGranted(statuses)) {
            pendingRetryStep = null
            return@LaunchedEffect
        }
        val waitDuration = (nextPermissionRetryAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        delay(waitDuration)
        if (PermissionGuide.allGranted(statuses)) {
            pendingRetryStep = null
            return@LaunchedEffect
        }
        when (step) {
            PermissionStepId.CAMERA -> cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            PermissionStepId.MICROPHONE -> voicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            PermissionStepId.STORAGE -> {
                PermissionGuide.storagePermissionForSdk(Build.VERSION.SDK_INT)?.let(storagePermissionLauncher::launch)
            }
            PermissionStepId.OVERLAY -> overlayPermissionLauncher.launch(context.buildOverlayPermissionIntent())
        }
        pendingRetryStep = null
    }

    val permissionStatuses = remember(
        cameraGranted,
        voiceGranted,
        storageGranted,
        overlayGranted,
        cameraPermanentDenied,
        voicePermanentDenied,
        storagePermanentDenied
    ) {
        permissionStatuses(
            cameraGranted = cameraGranted,
            voiceGranted = voiceGranted,
            storageGranted = storageGranted,
            overlayGranted = overlayGranted,
            cameraPermanentDenied = cameraPermanentDenied,
            voicePermanentDenied = voicePermanentDenied,
            storagePermanentDenied = storagePermanentDenied
        )
    }
    val allCriticalPermissionsGranted = PermissionGuide.allGranted(permissionStatuses)

    if (showMissingRecordDialog) {
        AlertDialog(
            onDismissRequest = { showMissingRecordDialog = false },
            title = { Text("未备案提醒") },
            text = { Text("当前未读取到有效备案号配置，请补充备案号.config.json 后重新启动应用。") },
            confirmButton = {
                TextButton(onClick = { showMissingRecordDialog = false }) {
                    Text("我知道了")
                }
            }
        )
    }

    if (showAccessibilityGuideDialog) {
        AlertDialog(
            onDismissRequest = {
                showAccessibilityGuideDialog = false
                preferences.markAccessibilityWizardSeen()
            },
            title = { Text("无障碍权限向导") },
            text = {
                Text(
                    GuideContent.accessibilityRequirements.joinToString("\n\n") {
                        "${it.serviceName}\n用途：${it.purpose}\n开启方法：${it.enableGuide}"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showAccessibilityGuideDialog = false
                    preferences.markAccessibilityWizardSeen()
                    context.openAccessibilitySettings()
                }) {
                    Text("去开启")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAccessibilityGuideDialog = false
                    preferences.markAccessibilityWizardSeen()
                }) {
                    Text("稍后")
                }
            }
        )
    }

    if (showAccessibilityRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showAccessibilityRequiredDialog = false },
            title = { Text("需要先开启无障碍") },
            text = {
                Text("当前尚未开启系统无障碍服务，依赖状态播报的功能已自动禁用。请先进入系统设置 > 无障碍，开启 TalkBack 或系统屏幕阅读器。")
            },
            confirmButton = {
                TextButton(onClick = {
                    showAccessibilityRequiredDialog = false
                    context.openAccessibilitySettings()
                }) {
                    Text("去开启")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityRequiredDialog = false }) {
                    Text("稍后")
                }
            }
        )
    }

    if (showBatteryGuideDialog) {
        AlertDialog(
            onDismissRequest = {
                showBatteryGuideDialog = false
                preferences.markBatteryGuideSeen()
            },
            title = { Text("后台静默策略引导") },
            text = {
                Text(GuideContent.batteryOptimizationSteps.joinToString("\n") { "${it.title}：${it.description}" })
            },
            confirmButton = {
                TextButton(onClick = {
                    showBatteryGuideDialog = false
                    preferences.markBatteryGuideSeen()
                    context.openBatteryOptimizationSettings()
                }) {
                    Text("一键跳转")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showBatteryGuideDialog = false
                    preferences.markBatteryGuideSeen()
                }) {
                    Text("知道了")
                }
            }
        )
    }

    val showSplash = !(homeDataReady && (splashElapsed || splashSkipped))
    if (showSplash) {
        LaunchExperience(
            bootstrapData = bootstrapData,
            recordNumber = recordConfig.displayRecordNumber,
            ttsController = ttsController,
            onSkip = { splashSkipped = true },
            onFirstFrame = { firstFrameAt ->
                ttsController.speak(
                    text = "欢迎使用微光同行 1.1",
                    rate = 1.0f,
                    volume = 0.8f,
                    onStart = {
                        welcomeTtsStartedAt = SystemClock.elapsedRealtime()
                        Log.i(TAG, "开屏首帧与欢迎播报启动偏差=${welcomeTtsStartedAt - firstFrameAt}ms")
                    }
                )
            }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            MainScreen(
                bootstrapData = bootstrapData,
                recordConfig = recordConfig,
                voiceGranted = voiceGranted,
                cameraGranted = cameraGranted,
                storageGranted = storageGranted,
                overlayGranted = overlayGranted,
                activityRecognitionGranted = activityRecognitionGranted,
                backgroundRestricted = backgroundRestricted,
                voiceFlags = voiceFlags,
                speechSupport = bootstrapData.speechSupport,
                featureToggles = featureToggles,
                recognizedText = recognizedText,
                speechStatusMessage = speechStatusMessage,
                readAloudText = readAloudText,
                activeParagraphIndex = activeParagraphIndex,
                isReadingAloud = isReadingAloud,
                isListening = isListening,
                assistantApp = assistantApp,
                ttsStatus = ttsStatus,
                onFeatureToggle = { descriptor, enabled ->
                    featureToggleRepository.update(descriptor.key, enabled)
                    featureToggles = featureToggleRepository.snapshot()
                    analytics.trackEvent("feature_toggle", "${descriptor.key}=$enabled")
                    if (descriptor.key == FeatureCatalog.tts.key && !enabled) {
                        ttsController.stop()
                        isReadingAloud = false
                        activeParagraphIndex = -1
                    }
                },
                onRequestCameraPermission = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onRequestVoicePermission = {
                    preferences.markVoicePermissionRequested()
                    voiceFlags = preferences.getVoicePermissionFlags()
                    voicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onRequestStoragePermission = {
                    PermissionGuide.storagePermissionForSdk(Build.VERSION.SDK_INT)?.let(storagePermissionLauncher::launch)
                        ?: run { storageGranted = true }
                },
                onRequestOverlayPermission = {
                    overlayPermissionLauncher.launch(context.buildOverlayPermissionIntent())
                },
                onRequestActivityRecognitionPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        activityRecognitionPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    }
                },
                onOpenAppSettings = { context.openAppSettings() },
                onOpenAccessibilitySettings = { context.openAccessibilitySettings() },
                onOpenBatterySettings = { context.openBatteryOptimizationSettings() },
                onOpenVolumePanel = {
                    analytics.trackFeatureUsage(FeatureCatalog.volumePanel.key)
                    context.showSystemVolumePanel()
                },
                onReadAccessibilityState = {
                    if (!accessibilityEnabled) {
                        showAccessibilityRequiredDialog = true
                        analytics.trackEvent("accessibility_required_dialog", "read_state")
                    } else if (featureEnabled(featureToggles, FeatureCatalog.tts)) {
                        ttsController.speak(AccessibilityTools.describeAccessibilityState(context))
                        ttsStatus = ttsController.status()
                        analytics.trackEvent("accessibility_state_read")
                    }
                },
                onAccessibilityQuickToggle = {
                    analytics.trackEvent("accessibility_quick_toggle")
                    if (!accessibilityEnabled) {
                        showAccessibilityRequiredDialog = true
                    } else {
                        if (featureEnabled(featureToggles, FeatureCatalog.tts)) {
                            ttsController.speak("${AccessibilityTools.describeAccessibilityState(context)}，即将打开系统设置")
                            ttsStatus = ttsController.status()
                        }
                        context.openAccessibilitySettings()
                    }
                },
                onSpeechToText = {
                    if (!featureEnabled(featureToggles, FeatureCatalog.speechToText)) {
                        speechStatusMessage = "语音转文字能力已关闭。"
                    } else {
                        startSpeechInput(
                            context = context,
                            voiceGranted = voiceGranted,
                            speechSupport = bootstrapData.speechSupport,
                            speechRecognizer = speechRecognizer,
                            activityLauncher = speechActivityLauncher,
                            onFailure = { failure, detail ->
                                speechStatusMessage = failure.userMessage
                                speechTelemetry.reportFailure(failure, detail)
                            },
                            onModeFallback = { modeDescription ->
                                speechStatusMessage = modeDescription
                                analytics.trackEvent("speech_mode", modeDescription)
                            }
                        )
                    }
                },
                onSpeakResult = {
                    if (!featureEnabled(featureToggles, FeatureCatalog.tts)) {
                        speechStatusMessage = "文本朗读能力已关闭。"
                    } else if (recognizedText.isNotBlank()) {
                        analytics.trackFeatureUsage(FeatureCatalog.tts.key)
                        ttsController.speak(recognizedText)
                        ttsStatus = ttsController.status()
                    }
                },
                onReadAloudTextChange = {
                    readAloudText = it
                    activeParagraphIndex = -1
                },
                onPasteAndPreview = {
                    if (!featureEnabled(featureToggles, FeatureCatalog.clipboard)) {
                        speechStatusMessage = "剪贴板朗读能力已关闭。"
                    } else {
                        val clipboardText = context.readClipboardText()
                        if (clipboardText.isNullOrBlank()) {
                            speechStatusMessage = "剪贴板暂无可朗读内容。"
                        } else {
                            readAloudText = clipboardText
                            previewReadAloud(
                                text = clipboardText,
                                ttsController = ttsController,
                                onParagraphChanged = { activeParagraphIndex = it },
                                onStateChanged = { isReadingAloud = it }
                            )
                            ttsStatus = ttsController.status()
                            analytics.trackFeatureUsage(FeatureCatalog.clipboard.key)
                            speechStatusMessage = "已粘贴内容，并开始朗读预览。"
                        }
                    }
                },
                onStartReadAloud = {
                    if (!featureEnabled(featureToggles, FeatureCatalog.tts)) {
                        speechStatusMessage = "文本朗读能力已关闭。"
                    } else {
                        startReadAloud(
                            text = readAloudText,
                            ttsController = ttsController,
                            onFailure = { message -> speechStatusMessage = message },
                            onParagraphChanged = { activeParagraphIndex = it },
                            onStateChanged = { isReadingAloud = it }
                        )
                        ttsStatus = ttsController.status()
                        analytics.trackFeatureUsage(FeatureCatalog.tts.key)
                    }
                },
                onStopReadAloud = {
                    ttsController.stop()
                    ttsStatus = ttsController.status()
                    isReadingAloud = false
                    activeParagraphIndex = -1
                    speechStatusMessage = "已停止朗读。"
                },
                onSwitchTtsVoice = {
                    ttsController.setVoiceProfile(it)
                    ttsStatus = ttsController.status()
                },
                onInstallTtsData = {
                    runCatching { context.startActivity(ttsController.buildInstallDataIntent()) }
                },
                onOpenVoiceAssistant = {
                    val launchIntent = VoiceAssistantIntegration.buildLaunchIntent(context, assistantApp)
                    runCatching { context.startActivity(launchIntent) }
                    analytics.trackEvent("voice_assistant_open", assistantApp?.packageName ?: "system_fallback")
                },
                onTrackUsage = { analytics.trackFeatureUsage(it) }
            )

            if (!allCriticalPermissionsGranted) {
                PermissionGuideOverlay(
                    statuses = permissionStatuses,
                    retryStep = pendingRetryStep,
                    retryRemainingSeconds = ((nextPermissionRetryAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L) / 1000L),
                    onStepAction = { step ->
                        when (step) {
                            PermissionStepId.CAMERA -> {
                                if (cameraPermanentDenied) {
                                    context.openAppSettings()
                                    Toast.makeText(context, "摄像头权限已被永久拒绝，请到应用设置中开启。", Toast.LENGTH_SHORT).show()
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                            PermissionStepId.MICROPHONE -> {
                                if (voicePermanentDenied) {
                                    context.openAppSettings()
                                    Toast.makeText(context, "麦克风权限已被永久拒绝，请到应用设置中开启。", Toast.LENGTH_SHORT).show()
                                } else {
                                    voicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                            PermissionStepId.STORAGE -> {
                                if (storagePermanentDenied) {
                                    context.openAppSettings()
                                    Toast.makeText(context, "存储权限已被永久拒绝，请到应用设置中开启。", Toast.LENGTH_SHORT).show()
                                } else {
                                    PermissionGuide.storagePermissionForSdk(Build.VERSION.SDK_INT)?.let(storagePermissionLauncher::launch)
                                        ?: run { storageGranted = true }
                                }
                            }
                            PermissionStepId.OVERLAY -> overlayPermissionLauncher.launch(context.buildOverlayPermissionIntent())
                        }
                    },
                    onOpenAppSettings = { context.openAppSettings() }
                )
            }
        }
    }
}

@Composable
private fun LaunchExperience(
    bootstrapData: HomeBootstrapData,
    recordNumber: String,
    ttsController: TtsController,
    onSkip: () -> Unit,
    onFirstFrame: (Long) -> Unit
) {
    var hasTriggeredTts by rememberSaveable { mutableStateOf(false) }
    val firstFrameCallback by rememberUpdatedState(onFirstFrame)

    Box(modifier = Modifier.fillMaxSize()) {
        if (bootstrapData.launchVideoAvailable && !bootstrapData.deviceProfile.isLowEnd) {
            VideoSplash(
                onFirstFrame = {
                    if (!hasTriggeredTts) {
                        hasTriggeredTts = true
                        firstFrameCallback(it)
                    }
                }
            )
        } else {
            StaticSplash(
                lowEndMode = bootstrapData.deviceProfile.isLowEnd,
                onFirstFrame = {
                    if (!hasTriggeredTts) {
                        hasTriggeredTts = true
                        firstFrameCallback(it)
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "应用图标",
                modifier = Modifier.size(84.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "微光同行 v$APP_VERSION",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            CircularProgressIndicator(color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (bootstrapData.deviceProfile.isLowEnd) {
                    "检测到低端设备，已切换静态开屏保护模式"
                } else {
                    bootstrapData.speechSupport.summary
                },
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = recordNumber,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { ttsController.speak("欢迎使用微光同行 1.1", rate = 1.0f, volume = 0.8f) }) {
                Text("重新播报欢迎语", color = Color.White)
            }
        }

        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text("跳过", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun VideoSplash(
    onFirstFrame: (Long) -> Unit
) {
    val context = LocalContext.current
    val exoPlayer = remember(context) {
        runCatching {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri("asset:///launch/开屏动画.MP4".toUri()))
                repeatMode = Player.REPEAT_MODE_OFF
                playWhenReady = true
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                prepare()
            }
        }.getOrElse { error ->
            Log.e(TAG, "Video splash init failed, fallback needed", error)
            null
        }
    }

    if (exoPlayer == null) {
        StaticSplash(lowEndMode = false, onFirstFrame = onFirstFrame)
        return
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                onFirstFrame(SystemClock.elapsedRealtime())
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                layoutParams = android.view.ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                keepScreenOn = true
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun StaticSplash(
    lowEndMode: Boolean,
    onFirstFrame: (Long) -> Unit
) {
    val transition = rememberInfiniteTransition(label = "static-splash")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fade"
    )

    LaunchedEffect(Unit) {
        onFirstFrame(SystemClock.elapsedRealtime())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF071A2C), Color(0xFF0E3651), Color(0xFF2A628F))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .alpha(alpha),
            colors = CardDefaults.cardColors(containerColor = Color(0xCC123456))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "应用图标",
                    modifier = Modifier.size(88.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "微光同行 v$APP_VERSION",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (lowEndMode) "静态开屏保护模式已启用" else "正在进入语音交互界面",
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MainScreen(
    bootstrapData: HomeBootstrapData,
    recordConfig: RecordConfig,
    voiceGranted: Boolean,
    cameraGranted: Boolean,
    storageGranted: Boolean,
    overlayGranted: Boolean,
    activityRecognitionGranted: Boolean,
    backgroundRestricted: Boolean,
    voiceFlags: VoicePermissionFlags,
    speechSupport: SpeechRecognitionSupport,
    featureToggles: Map<String, Boolean>,
    recognizedText: String,
    speechStatusMessage: String?,
    readAloudText: String,
    activeParagraphIndex: Int,
    isReadingAloud: Boolean,
    isListening: Boolean,
    assistantApp: VoiceAssistantApp?,
    ttsStatus: TtsRuntimeStatus,
    onFeatureToggle: (FeatureDescriptor, Boolean) -> Unit,
    onRequestCameraPermission: () -> Unit,
    onRequestVoicePermission: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestActivityRecognitionPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenVolumePanel: () -> Unit,
    onReadAccessibilityState: () -> Unit,
    onAccessibilityQuickToggle: () -> Unit,
    onSpeechToText: () -> Unit,
    onSpeakResult: () -> Unit,
    onReadAloudTextChange: (String) -> Unit,
    onPasteAndPreview: () -> Unit,
    onStartReadAloud: () -> Unit,
    onStopReadAloud: () -> Unit,
    onSwitchTtsVoice: (TtsVoiceProfile) -> Unit,
    onInstallTtsData: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onTrackUsage: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isFlashlightOn by rememberSaveable { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    val vibrator = remember(context) { context.defaultVibrator() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .statusBarsPadding()
                .padding(top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeroHeaderCard(recordConfig = recordConfig, speechSupport = speechSupport)
            UpdateLogCard()
            AboutPageCard(recordConfig = recordConfig, speechSupport = speechSupport)
            FeatureToggleCard(featureToggles = featureToggles, onFeatureToggle = onFeatureToggle)
            QuickSettingsTileCard(tileEnabled = featureEnabled(featureToggles, FeatureCatalog.quickSettingsTile))
            AccessibilityGuideCard(
                accessibilityEnabled = bootstrapData.accessibilityEnabled,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onReadAccessibilityState = onReadAccessibilityState
            )
            BatteryStrategyGuideCard(
                backgroundRestricted = backgroundRestricted,
                onOpenBatterySettings = onOpenBatterySettings
            )
            PermissionStatusCard(
                voiceGranted = voiceGranted,
                cameraGranted = cameraGranted,
                storageGranted = storageGranted,
                overlayGranted = overlayGranted,
                activityRecognitionGranted = activityRecognitionGranted,
                accessibilityEnabled = bootstrapData.accessibilityEnabled,
                voiceFlags = voiceFlags,
                onRequestVoicePermission = onRequestVoicePermission,
                onRequestCameraPermission = onRequestCameraPermission,
                onRequestStoragePermission = onRequestStoragePermission,
                onRequestOverlayPermission = onRequestOverlayPermission,
                onRequestActivityRecognitionPermission = onRequestActivityRecognitionPermission,
                onOpenAppSettings = onOpenAppSettings
            )
            VoiceAssistantCard(
                assistantApp = assistantApp,
                onOpenVoiceAssistant = onOpenVoiceAssistant
            )
            SpeechInteractionCard(
                speechSupport = speechSupport,
                speechFeatureEnabled = featureEnabled(featureToggles, FeatureCatalog.speechToText),
                ttsEnabled = featureEnabled(featureToggles, FeatureCatalog.tts),
                recognizedText = recognizedText,
                speechStatusMessage = speechStatusMessage,
                isListening = isListening,
                onSpeechToText = onSpeechToText,
                onSpeakResult = onSpeakResult
            )
            TtsStatusCard(
                ttsStatus = ttsStatus,
                onSwitchTtsVoice = onSwitchTtsVoice,
                onInstallTtsData = onInstallTtsData
            )
            ReadAloudInputCard(
                text = readAloudText,
                activeParagraphIndex = activeParagraphIndex,
                isReadingAloud = isReadingAloud,
                clipboardEnabled = featureEnabled(featureToggles, FeatureCatalog.clipboard),
                ttsEnabled = featureEnabled(featureToggles, FeatureCatalog.tts),
                onTextChange = onReadAloudTextChange,
                onPasteAndPreview = onPasteAndPreview,
                onStartReadAloud = onStartReadAloud,
                onStopReadAloud = onStopReadAloud
            )
            SystemActionCard(
                flashlightEnabled = featureEnabled(featureToggles, FeatureCatalog.flashlight),
                vibrationEnabled = featureEnabled(featureToggles, FeatureCatalog.vibration),
                volumeEnabled = featureEnabled(featureToggles, FeatureCatalog.volumePanel),
                isFlashlightOn = isFlashlightOn,
                onToggleFlashlight = {
                    isFlashlightOn = !isFlashlightOn
                    camera?.cameraControl?.enableTorch(isFlashlightOn)
                    onTrackUsage(FeatureCatalog.flashlight.key)
                },
                onVibrate = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(500)
                    }
                    onTrackUsage(FeatureCatalog.vibration.key)
                },
                onOpenVolumePanel = onOpenVolumePanel
            )
            SensorStatusCard(
                accelerometerEnabled = featureEnabled(featureToggles, FeatureCatalog.accelerometer),
                gyroscopeEnabled = featureEnabled(featureToggles, FeatureCatalog.gyroscope),
                stepCounterEnabled = featureEnabled(featureToggles, FeatureCatalog.stepCounter),
                activityRecognitionGranted = activityRecognitionGranted,
                onRequestActivityRecognitionPermission = onRequestActivityRecognitionPermission
            )
            CameraPreviewCard(
                cameraFeatureEnabled = featureEnabled(featureToggles, FeatureCatalog.cameraPreview),
                cameraGranted = cameraGranted,
                lifecycleOwner = lifecycleOwner,
                isFlashlightOn = isFlashlightOn,
                onCameraReady = { camera = it },
                onRequestCameraPermission = onRequestCameraPermission
            )
        }

        FloatingActionButton(
            onClick = onReadAccessibilityState,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp, end = 20.dp)
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { onAccessibilityQuickToggle() })
                }
                .semantics {
                    contentDescription = "无障碍快捷开关，双击后打开系统无障碍设置，并朗读当前状态"
                },
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Text("无障碍")
        }
    }
}

@Composable
private fun HeroHeaderCard(
    recordConfig: RecordConfig,
    speechSupport: SpeechRecognitionSupport
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "微光同行",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "版本 v$APP_VERSION",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "关于页版本、启动屏文案与更新日志已同步升级到 1.1。",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text("备案号：${recordConfig.displayRecordNumber}")
            Text("语音识别兼容状态：${speechSupport.summary}")
            Text(
                text = GuideContent.obstacleRadarDisclaimer,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun UpdateLogCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("更新日志 1.1", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            CHANGELOG_ITEMS.forEach { item ->
                Text(" $item")
            }
        }
    }
}

@Composable
private fun AboutPageCard(
    recordConfig: RecordConfig,
    speechSupport: SpeechRecognitionSupport
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("关于页", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("微光同行 v$APP_VERSION")
            Text("定位：面向视障与弱视场景的高对比无障碍辅助工具。")
            Text("当前版本重点：语音识别兼容修复、权限实时同步、无障碍向导、高频系统能力开关。")
            Text("语音识别状态：${speechSupport.summary}")
            Text("备案号：${recordConfig.displayRecordNumber}")
        }
    }
}

@Composable
private fun FeatureToggleCard(
    featureToggles: Map<String, Boolean>,
    onFeatureToggle: (FeatureDescriptor, Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("系统能力开关", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("默认全部开启，可结合两周使用率决定保留或移除。")
            FeatureCatalog.highPriorityFeatures.forEach { feature ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(feature.title, fontWeight = FontWeight.Medium)
                        Text(feature.description, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = featureEnabled(featureToggles, feature),
                        onCheckedChange = { onFeatureToggle(feature, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                    )
                }
                Divider()
            }
        }
    }
}

@Composable
private fun QuickSettingsTileCard(tileEnabled: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("快捷设置磁贴", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(if (tileEnabled) "当前已允许快捷设置磁贴入口。" else "当前已停用快捷设置磁贴入口。")
            Text("添加路径：下拉状态栏 > 编辑快捷开关 > 找到“微光同行快捷入口”并拖入。")
            Text("磁贴点击后会直接拉起应用首页，并记录本地使用埋点。", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AccessibilityGuideCard(
    accessibilityEnabled: Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onReadAccessibilityState: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("无障碍权限向导", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                if (accessibilityEnabled) {
                    "当前已开启系统屏幕阅读器。"
                } else {
                    "当前未开启系统屏幕阅读器，依赖无障碍状态播报的功能已自动禁用。"
                }
            )
            GuideContent.accessibilityRequirements.forEach {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text("${it.serviceName}\n用途：${it.purpose}\n开启方法：${it.enableGuide}")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onOpenAccessibilitySettings) {
                    Text("去开启")
                }
                OutlinedButton(onClick = onReadAccessibilityState, enabled = accessibilityEnabled) {
                    Text("朗读当前状态")
                }
            }
        }
    }
}

@Composable
private fun BatteryStrategyGuideCard(
    backgroundRestricted: Boolean,
    onOpenBatterySettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (backgroundRestricted) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("后台静默策略引导", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(if (backgroundRestricted) "系统检测到后台限制，语音与提醒能力可能被静默。" else "当前未检测到明显的后台限制。")
            GuideContent.batteryOptimizationSteps.forEach { step ->
                Text("${step.title}：${step.description}")
            }
            Button(onClick = onOpenBatterySettings) {
                Text("一键跳转")
            }
        }
    }
}

@Composable
private fun PermissionStatusCard(
    voiceGranted: Boolean,
    cameraGranted: Boolean,
    storageGranted: Boolean,
    overlayGranted: Boolean,
    activityRecognitionGranted: Boolean,
    accessibilityEnabled: Boolean,
    voiceFlags: VoicePermissionFlags,
    onRequestVoicePermission: () -> Unit,
    onRequestCameraPermission: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestActivityRecognitionPermission: () -> Unit,
    onOpenAppSettings: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("实时权限状态", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("麦克风：${if (voiceGranted) "已授权" else "未授权"}")
            Text("摄像头：${if (cameraGranted) "已授权" else "未授权"}")
            Text("存储：${if (storageGranted) "已授权/不需要" else "未授权"}")
            Text("悬浮窗：${if (overlayGranted) "已授权" else "未授权"}")
            Text("计步权限：${if (activityRecognitionGranted) "已授权" else "未授权/无需授权"}")
            Text("无障碍：${if (accessibilityEnabled) "已开启" else "未开启"}")
            Text("首次启动自动申请：${if (voiceFlags.hasRequestedAtLaunch) "已执行" else "未执行"}")
            Text("拒绝后静默策略：${if (voiceFlags.deniedOnce) "已启用" else "未触发"}")
            FlowActionRow {
                if (!voiceGranted) {
                    Button(onClick = onRequestVoicePermission) {
                        Text("请求麦克风")
                    }
                }
                if (!cameraGranted) {
                    OutlinedButton(onClick = onRequestCameraPermission) {
                        Text("请求摄像头")
                    }
                }
                if (!activityRecognitionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    OutlinedButton(onClick = onRequestActivityRecognitionPermission) {
                        Text("请求计步权限")
                    }
                }
                if (!storageGranted) {
                    OutlinedButton(onClick = onRequestStoragePermission) {
                        Text("请求存储")
                    }
                }
                if (!overlayGranted) {
                    OutlinedButton(onClick = onRequestOverlayPermission) {
                        Text("请求悬浮窗")
                    }
                }
            }
            TextButton(onClick = onOpenAppSettings) {
                Text("打开应用设置")
            }
        }
    }
}

@Composable
private fun VoiceAssistantCard(
    assistantApp: VoiceAssistantApp?,
    onOpenVoiceAssistant: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("语音助手集成", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                if (assistantApp == null) {
                    "当前未识别到小爱同学、小艺或 Breeno，将降级到系统语音输入设置页。"
                } else {
                    "已识别到 ${assistantApp.displayName}，可一键跳转到对应入口。"
                }
            )
            Button(onClick = onOpenVoiceAssistant, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (assistantApp == null) "打开系统语音设置" else "打开${assistantApp.displayName}")
            }
        }
    }
}

@Composable
private fun SpeechInteractionCard(
    speechSupport: SpeechRecognitionSupport,
    speechFeatureEnabled: Boolean,
    ttsEnabled: Boolean,
    recognizedText: String,
    speechStatusMessage: String?,
    isListening: Boolean,
    onSpeechToText: () -> Unit,
    onSpeakResult: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("语音识别兼容性", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(speechSupport.summary)
            Text(speechSupport.fallbackHint, color = MaterialTheme.colorScheme.secondary)
            FlowActionRow {
                Button(
                    onClick = onSpeechToText,
                    enabled = speechFeatureEnabled && !isListening
                ) {
                    Text(if (isListening) "识别中..." else "开始语音转文字")
                }
                OutlinedButton(onClick = onSpeakResult, enabled = ttsEnabled && recognizedText.isNotBlank()) {
                    Text("朗读识别结果")
                }
            }
            if (!speechStatusMessage.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(speechStatusMessage)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(recognizedText)
            }
        }
    }
}

@Composable
private fun TtsStatusCard(
    ttsStatus: TtsRuntimeStatus,
    onSwitchTtsVoice: (TtsVoiceProfile) -> Unit,
    onInstallTtsData: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("朗读引擎状态", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("当前引擎：${ttsStatus.engineName}")
            Text(ttsStatus.message, color = if (ttsStatus.ready) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
            FlowActionRow {
                Button(
                    onClick = { onSwitchTtsVoice(TtsVoiceProfile.FEMALE) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("切换女声")
                }
                OutlinedButton(
                    onClick = { onSwitchTtsVoice(TtsVoiceProfile.MALE) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("切换男声")
                }
                if (!ttsStatus.ready || ttsStatus.message.contains("缺失")) {
                    OutlinedButton(
                        onClick = onInstallTtsData,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("下载语言包")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadAloudInputCard(
    text: String,
    activeParagraphIndex: Int,
    isReadingAloud: Boolean,
    clipboardEnabled: Boolean,
    ttsEnabled: Boolean,
    onTextChange: (String) -> Unit,
    onPasteAndPreview: () -> Unit,
    onStartReadAloud: () -> Unit,
    onStopReadAloud: () -> Unit
) {
    val paragraphs = remember(text) { ReadAloudTextHelper.splitParagraphs(text) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("朗读输入框", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            TextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                placeholder = { Text("请输入或粘贴需要朗读的文本") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            FlowActionRow {
                Button(onClick = onPasteAndPreview, enabled = clipboardEnabled && ttsEnabled) {
                    Text("粘贴并预览")
                }
                Button(onClick = onStartReadAloud, enabled = ttsEnabled) {
                    Text("朗读")
                }
                OutlinedButton(onClick = onStopReadAloud, enabled = isReadingAloud) {
                    Text("停止")
                }
            }
            if (paragraphs.isEmpty()) {
                Text("当前暂无可朗读段落。")
            } else {
                paragraphs.forEachIndexed { index, paragraph ->
                    val isActive = index == activeParagraphIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(paragraph)
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemActionCard(
    flashlightEnabled: Boolean,
    vibrationEnabled: Boolean,
    volumeEnabled: Boolean,
    isFlashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onVibrate: () -> Unit,
    onOpenVolumePanel: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("高频系统能力", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            FlowActionRow {
                Button(onClick = onToggleFlashlight, enabled = flashlightEnabled) {
                    Text(if (isFlashlightOn) "关闭闪光灯" else "打开闪光灯")
                }
                OutlinedButton(onClick = onVibrate, enabled = vibrationEnabled) {
                    Text("震动提醒")
                }
                OutlinedButton(onClick = onOpenVolumePanel, enabled = volumeEnabled) {
                    Text("音量面板")
                }
            }
        }
    }
}

@Composable
private fun SensorStatusCard(
    accelerometerEnabled: Boolean,
    gyroscopeEnabled: Boolean,
    stepCounterEnabled: Boolean,
    activityRecognitionGranted: Boolean,
    onRequestActivityRecognitionPermission: () -> Unit
) {
    val context = LocalContext.current
    val sensorManager = remember(context) { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    var accelerometerText by rememberSaveable { mutableStateOf("未启用") }
    var gyroscopeText by rememberSaveable { mutableStateOf("未启用") }
    var stepCounterText by rememberSaveable { mutableStateOf("未启用") }

    DisposableEffect(sensorManager, accelerometerEnabled, gyroscopeEnabled, stepCounterEnabled, activityRecognitionGranted) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        accelerometerText = "x=${event.values[0].format1()} / y=${event.values[1].format1()} / z=${event.values[2].format1()}"
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        gyroscopeText = "x=${event.values[0].format1()} / y=${event.values[1].format1()} / z=${event.values[2].format1()}"
                    }
                    Sensor.TYPE_STEP_COUNTER -> {
                        stepCounterText = "累计步数：${event.values[0].toInt()}"
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val accelerometer = if (accelerometerEnabled) sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) else null
        val gyroscope = if (gyroscopeEnabled) sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) else null
        val stepCounter = if (stepCounterEnabled && activityRecognitionGranted) sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) else null

        accelerometerText = when {
            !accelerometerEnabled -> "功能已关闭"
            accelerometer == null -> "设备不支持加速度计"
            else -> "等待传感器数据..."
        }
        gyroscopeText = when {
            !gyroscopeEnabled -> "功能已关闭"
            gyroscope == null -> "设备不支持陀螺仪"
            else -> "等待传感器数据..."
        }
        stepCounterText = when {
            !stepCounterEnabled -> "功能已关闭"
            !activityRecognitionGranted -> "计步权限未授予"
            stepCounter == null -> "设备不支持计步传感器"
            else -> "等待步数数据..."
        }

        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        gyroscope?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        stepCounter?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("传感器状态", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("加速度计：$accelerometerText")
            Text("陀螺仪：$gyroscopeText")
            Text("计步器：$stepCounterText")
            if (stepCounterEnabled && !activityRecognitionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                OutlinedButton(onClick = onRequestActivityRecognitionPermission) {
                    Text("开启计步权限")
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewCard(
    cameraFeatureEnabled: Boolean,
    cameraGranted: Boolean,
    lifecycleOwner: LifecycleOwner,
    isFlashlightOn: Boolean,
    onCameraReady: (Camera) -> Unit,
    onRequestCameraPermission: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("摄像头预览", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (!cameraFeatureEnabled) {
                Text("摄像头预览能力已关闭。")
            } else if (!cameraGranted) {
                Text("当前未授予摄像头权限，开启后可使用高分辨率预览与闪光灯。")
                Button(onClick = onRequestCameraPermission) {
                    Text("请求摄像头权限")
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val resolutionSelector = ResolutionSelector.Builder()
                                    .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
                                    .build()
                                val preview = Preview.Builder()
                                    .setResolutionSelector(resolutionSelector)
                                    .build()
                                    .also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }

                                try {
                                    cameraProvider.unbindAll()
                                    val camera = cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview
                                    )
                                    camera.cameraControl.enableTorch(isFlashlightOn)
                                    onCameraReady(camera)
                                } catch (exception: Exception) {
                                    Log.e(TAG, "Camera preview bind failed", exception)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionGuideOverlay(
    statuses: List<PermissionStepStatus>,
    retryStep: PermissionStepId?,
    retryRemainingSeconds: Long,
    onStepAction: (PermissionStepId) -> Unit,
    onOpenAppSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD9121724))
    ) {
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("权限引导流程", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("当前仍有关键权限未开启，已阻塞后续功能页面。完成 4/4 权限后将自动进入主页面。".replace("4/4", PermissionGuide.progressLabel(statuses)))
                statuses.forEachIndexed { index, status ->
                    val statusText = when {
                        status.granted -> "已完成"
                        status.permanentlyDenied -> "已永久拒绝"
                        else -> "待授权"
                    }
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (status.granted) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("${index + 1}. ${status.stepId.title}", fontWeight = FontWeight.SemiBold)
                            Text(status.stepId.description, style = MaterialTheme.typography.bodySmall)
                            Text("状态：$statusText")
                            if (!status.granted) {
                                Button(
                                    onClick = { onStepAction(status.stepId) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(status.actionLabel)
                                }
                            }
                        }
                    }
                }
                if (retryStep != null && retryRemainingSeconds > 0) {
                    Text(
                        text = "${retryStep.title} 将在 ${retryRemainingSeconds}s 后自动再次申请。",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                OutlinedButton(
                    onClick = onOpenAppSettings,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("打开应用设置")
                }
            }
        }
    }
}

@Composable
private fun FlowActionRow(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

private fun startSpeechInput(
    context: Context,
    voiceGranted: Boolean,
    speechSupport: SpeechRecognitionSupport,
    speechRecognizer: SpeechRecognizer?,
    activityLauncher: ActivityResultLauncher<Intent>,
    onFailure: (SpeechInputFailure, String) -> Unit,
    onModeFallback: (String) -> Unit
) {
    if (!voiceGranted) {
        onFailure(
            SpeechInputFailure("麦克风权限未开启，请先授权后再使用。", "permission_denied"),
            "voice_permission_missing"
        )
        return
    }

    when (speechSupport.mode) {
        SpeechRecognitionMode.EMBEDDED_SERVICE -> {
            if (speechRecognizer == null) {
                onFailure(
                    SpeechInputFailure("语音识别服务初始化失败，请稍后再试。", "service_init_failed"),
                    "embedded_recognizer_null"
                )
                return
            }
            try {
                speechRecognizer.cancel()
                speechRecognizer.startListening(buildSpeechRecognizerIntent())
            } catch (throwable: Throwable) {
                val failure = SpeechInputErrorMapper.fromThrowable(context, throwable)
                onFailure(failure, throwable.javaClass.simpleName)
            }
        }

        SpeechRecognitionMode.SYSTEM_ACTIVITY -> {
            try {
                onModeFallback("当前机型已切换为系统语音面板兼容模式。")
                activityLauncher.launch(buildSpeechRecognizerIntent())
            } catch (throwable: Throwable) {
                val failure = SpeechInputErrorMapper.fromThrowable(context, throwable)
                onFailure(failure, throwable.javaClass.simpleName)
            }
        }

        SpeechRecognitionMode.UNSUPPORTED -> {
            onFailure(
                SpeechInputFailure("当前设备未提供语音识别服务，请使用手动输入或粘贴朗读。", "service_unavailable"),
                "speech_unsupported"
            )
        }
    }
}

private fun buildSpeechRecognizerIntent(): Intent {
    return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "请说话...")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
    }
}

private fun previewReadAloud(
    text: String,
    ttsController: TtsController,
    onParagraphChanged: (Int) -> Unit,
    onStateChanged: (Boolean) -> Unit
) {
    val previewParagraph = ReadAloudTextHelper.splitParagraphs(text).firstOrNull()
    if (previewParagraph.isNullOrBlank()) return
    onStateChanged(true)
    ttsController.stop()
    ttsController.speak(
        text = previewParagraph,
        onStart = { onParagraphChanged(0) },
        onDone = {
            onParagraphChanged(-1)
            onStateChanged(false)
        }
    )
}

private fun startReadAloud(
    text: String,
    ttsController: TtsController,
    onFailure: (String) -> Unit,
    onParagraphChanged: (Int) -> Unit,
    onStateChanged: (Boolean) -> Unit
) {
    val paragraphs = ReadAloudTextHelper.splitParagraphs(text)
    if (paragraphs.isEmpty()) {
        onFailure("请输入或粘贴需要朗读的文本。")
        return
    }

    ttsController.stop()
    onStateChanged(true)
    paragraphs.forEachIndexed { index, paragraph ->
        ttsController.speak(
            text = paragraph,
            flush = index == 0,
            onStart = { onParagraphChanged(index) },
            onDone = {
                if (index == paragraphs.lastIndex) {
                    onParagraphChanged(-1)
                    onStateChanged(false)
                }
            }
        )
    }
}

private fun featureEnabled(featureToggles: Map<String, Boolean>, feature: FeatureDescriptor): Boolean {
    return featureToggles[feature.key] ?: true
}

private fun Context.readClipboardText(): String? {
    val clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    return clipboardManager.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
}

private fun Context.openAppSettings() {
    startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
    )
}

private fun Context.openAccessibilitySettings() {
    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
}

private fun Context.openBatteryOptimizationSettings() {
    val powerIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    } else {
        null
    }
    runCatching {
        if (powerIntent != null) {
            startActivity(powerIntent)
        } else {
            openAppSettings()
        }
    }.onFailure {
        openAppSettings()
    }
}

private fun Context.showSystemVolumePanel() {
    val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
    audioManager.adjustSuggestedStreamVolume(
        AudioManager.ADJUST_SAME,
        AudioManager.STREAM_MUSIC,
        AudioManager.FLAG_SHOW_UI
    )
}

private fun Context.hasPermission(permission: String): Boolean {
    return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}

private fun Context.hasStoragePermissionCompat(): Boolean {
    val storagePermission = PermissionGuide.storagePermissionForSdk(Build.VERSION.SDK_INT) ?: return true
    return hasPermission(storagePermission)
}

private fun Context.canDrawOverlayCompat(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)
}

private fun Context.buildOverlayPermissionIntent(): Intent {
    return Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:$packageName")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

private fun Context.shouldShowPermissionRationaleCompat(permission: String): Boolean {
    val activity = this as? Activity ?: return false
    return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
}

private fun Context.detectVoiceAssistantApp(): VoiceAssistantApp? {
    val installedPackages = packageManager.getInstalledPackages(0)
        .map { it.packageName }
        .toSet()
    return VoiceAssistantIntegration.detect(installedPackages)
}

private fun Context.hasActivityRecognitionPermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        hasPermission(Manifest.permission.ACTIVITY_RECOGNITION)
    } else {
        true
    }
}

private fun Context.isBackgroundRestrictedCompat(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.isBackgroundRestricted
    } else {
        false
    }
}

private fun permissionStatuses(
    cameraGranted: Boolean,
    voiceGranted: Boolean,
    storageGranted: Boolean,
    overlayGranted: Boolean,
    cameraPermanentDenied: Boolean,
    voicePermanentDenied: Boolean,
    storagePermanentDenied: Boolean
): List<PermissionStepStatus> {
    return PermissionGuide.buildStatuses(
        cameraGranted = cameraGranted,
        microphoneGranted = voiceGranted,
        storageGranted = storageGranted,
        overlayGranted = overlayGranted,
        cameraPermanentDenied = cameraPermanentDenied,
        microphonePermanentDenied = voicePermanentDenied,
        storagePermanentDenied = storagePermanentDenied
    )
}

private fun Context.defaultVibrator(): Vibrator {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
}

private fun launchVideoExists(context: Context): Boolean {
    return try {
        context.assets.list("launch")?.contains("开屏动画.MP4") == true
    } catch (_: Exception) {
        false
    }
}

private fun Float.format1(): String = String.format("%.1f", this)
