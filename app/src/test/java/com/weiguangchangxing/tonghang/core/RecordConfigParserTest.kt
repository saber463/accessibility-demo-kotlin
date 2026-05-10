package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordConfigParserTest {
    @Test
    fun `有效备案号配置应通过解析`() {
        val config = RecordConfigParser.parse(
            json = """{"recordNumber":"京ICP备2026012345号-1"}""",
            source = "asset"
        )

        assertTrue(config.isValid)
        assertEquals("京ICP备2026012345号-1", config.displayRecordNumber)
    }

    @Test
    fun `空备案号配置应显示未备案`() {
        val config = RecordConfigParser.parse(
            json = """{"recordNumber":""}""",
            source = "asset"
        )

        assertFalse(config.isValid)
        assertEquals("未备案", config.displayRecordNumber)
    }
}
