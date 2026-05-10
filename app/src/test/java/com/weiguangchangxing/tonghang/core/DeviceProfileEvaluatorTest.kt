package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceProfileEvaluatorTest {
    @Test
    fun `低于四核设备应触发降级`() {
        val profile = DeviceProfileEvaluator.fromRuntime(
            cpuCores = 2,
            totalMemoryBytes = 6L * 1024L * 1024L * 1024L
        )

        assertTrue(profile.isLowEnd)
    }

    @Test
    fun `内存低于三GB设备应触发降级`() {
        val profile = DeviceProfileEvaluator.fromRuntime(
            cpuCores = 8,
            totalMemoryBytes = 2L * 1024L * 1024L * 1024L
        )

        assertTrue(profile.isLowEnd)
    }

    @Test
    fun `高于阈值设备保持视频开屏策略`() {
        val profile = DeviceProfileEvaluator.fromRuntime(
            cpuCores = 8,
            totalMemoryBytes = 6L * 1024L * 1024L * 1024L
        )

        assertFalse(profile.isLowEnd)
    }
}
