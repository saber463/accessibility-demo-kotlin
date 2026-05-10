package com.weiguangchangxing.tonghang.core

import android.os.Build

enum class PermissionStepId(
    val title: String,
    val description: String
) {
    CAMERA("摄像头", "用于障碍观察与高分辨率预览"),
    MICROPHONE("麦克风", "用于语音转文字与语音助手能力"),
    STORAGE("存储", "用于读取外部配置与后续多媒体扩展"),
    OVERLAY("悬浮窗", "用于系统级权限引导和悬浮提醒")
}

data class PermissionStepStatus(
    val stepId: PermissionStepId,
    val granted: Boolean,
    val permanentlyDenied: Boolean,
    val actionLabel: String
)

object PermissionGuide {
    fun storagePermissionForSdk(sdkInt: Int): String? {
        return when {
            sdkInt >= Build.VERSION_CODES.TIRAMISU -> null
            else -> android.Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    fun buildStatuses(
        cameraGranted: Boolean,
        microphoneGranted: Boolean,
        storageGranted: Boolean,
        overlayGranted: Boolean,
        cameraPermanentDenied: Boolean,
        microphonePermanentDenied: Boolean,
        storagePermanentDenied: Boolean
    ): List<PermissionStepStatus> {
        return listOf(
            PermissionStepStatus(
                stepId = PermissionStepId.CAMERA,
                granted = cameraGranted,
                permanentlyDenied = cameraPermanentDenied,
                actionLabel = actionLabel(cameraGranted, cameraPermanentDenied)
            ),
            PermissionStepStatus(
                stepId = PermissionStepId.MICROPHONE,
                granted = microphoneGranted,
                permanentlyDenied = microphonePermanentDenied,
                actionLabel = actionLabel(microphoneGranted, microphonePermanentDenied)
            ),
            PermissionStepStatus(
                stepId = PermissionStepId.STORAGE,
                granted = storageGranted,
                permanentlyDenied = storagePermanentDenied,
                actionLabel = if (storageGranted) "已完成" else actionLabel(false, storagePermanentDenied)
            ),
            PermissionStepStatus(
                stepId = PermissionStepId.OVERLAY,
                granted = overlayGranted,
                permanentlyDenied = false,
                actionLabel = if (overlayGranted) "已完成" else "去开启"
            )
        )
    }

    fun progressLabel(statuses: List<PermissionStepStatus>): String {
        val grantedCount = statuses.count { it.granted }
        return "$grantedCount/${statuses.size}"
    }

    fun allGranted(statuses: List<PermissionStepStatus>): Boolean {
        return statuses.all { it.granted }
    }

    fun shouldTreatAsPermanentDenial(hasRequestedBefore: Boolean, shouldShowRationale: Boolean): Boolean {
        return hasRequestedBefore && !shouldShowRationale
    }

    private fun actionLabel(granted: Boolean, permanentlyDenied: Boolean): String {
        return when {
            granted -> "已完成"
            permanentlyDenied -> "去设置"
            else -> "立即授权"
        }
    }
}
