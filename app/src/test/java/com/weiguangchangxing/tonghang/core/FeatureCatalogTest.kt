package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureCatalogTest {
    @Test
    fun `高频能力清单应包含快捷设置磁贴`() {
        assertTrue(FeatureCatalog.highPriorityFeatures.contains(FeatureCatalog.quickSettingsTile))
    }

    @Test
    fun `高频能力 key 不应重复`() {
        val featureKeys = FeatureCatalog.highPriorityFeatures.map { it.key }
        assertEquals(featureKeys.size, featureKeys.toSet().size)
    }
}
