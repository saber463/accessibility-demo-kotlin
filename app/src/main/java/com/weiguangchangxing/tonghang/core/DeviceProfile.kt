package com.weiguangchangxing.tonghang.core

import android.app.ActivityManager
import android.content.Context

data class DeviceProfile(
    val cpuCores: Int,
    val totalMemoryBytes: Long,
    val isLowEnd: Boolean
)

object DeviceProfileEvaluator {
    private const val MIN_CPU_CORES = 4
    private const val MIN_MEMORY_BYTES = 3L * 1024L * 1024L * 1024L

    fun fromRuntime(cpuCores: Int, totalMemoryBytes: Long): DeviceProfile {
        val isLowEnd = cpuCores < MIN_CPU_CORES || totalMemoryBytes < MIN_MEMORY_BYTES
        return DeviceProfile(cpuCores, totalMemoryBytes, isLowEnd)
    }

    fun fromContext(context: Context): DeviceProfile {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        return fromRuntime(Runtime.getRuntime().availableProcessors(), memoryInfo.totalMem)
    }
}
