package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionPromptPolicyTest {
    @Test
    fun `首次进入且未授权时应自动弹出权限请求`() {
        val flags = VoicePermissionFlags(
            hasRequestedAtLaunch = false,
            deniedOnce = false
        )

        assertTrue(PermissionPromptPolicy.shouldAutoRequest(isGranted = false, flags = flags))
    }

    @Test
    fun `已授权后不应再弹出权限请求`() {
        val flags = VoicePermissionFlags(
            hasRequestedAtLaunch = false,
            deniedOnce = false
        )

        assertFalse(PermissionPromptPolicy.shouldAutoRequest(isGranted = true, flags = flags))
    }

    @Test
    fun `用户拒绝一次后应停止自动弹窗并显示设置引导`() {
        val flags = VoicePermissionFlags(
            hasRequestedAtLaunch = true,
            deniedOnce = true
        )

        assertFalse(PermissionPromptPolicy.shouldAutoRequest(isGranted = false, flags = flags))
        assertTrue(PermissionPromptPolicy.shouldShowSettingsGuidance(isGranted = false, flags = flags))
    }
}
