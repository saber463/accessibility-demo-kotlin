package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionGuideTest {
    @Test
    fun `Android 13 以上不需要读存储权限`() {
        assertEquals(null, PermissionGuide.storagePermissionForSdk(33))
    }

    @Test
    fun `拒绝且不再显示说明时视为永久拒绝`() {
        assertTrue(PermissionGuide.shouldTreatAsPermanentDenial(hasRequestedBefore = true, shouldShowRationale = false))
        assertFalse(PermissionGuide.shouldTreatAsPermanentDenial(hasRequestedBefore = false, shouldShowRationale = false))
    }

    @Test
    fun `进度标签应正确统计已授权数量`() {
        val statuses = PermissionGuide.buildStatuses(
            cameraGranted = true,
            microphoneGranted = false,
            storageGranted = true,
            overlayGranted = false,
            cameraPermanentDenied = false,
            microphonePermanentDenied = false,
            storagePermanentDenied = false
        )
        assertEquals("2/4", PermissionGuide.progressLabel(statuses))
        assertFalse(PermissionGuide.allGranted(statuses))
    }
}
