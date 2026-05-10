package com.weiguangchangxing.tonghang.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadAloudTextHelperTest {
    @Test
    fun `应按段落拆分文本并过滤空行`() {
        val paragraphs = ReadAloudTextHelper.splitParagraphs(
            "第一段内容\n\n第二段内容\n第三段内容"
        )

        assertEquals(listOf("第一段内容", "第二段内容", "第三段内容"), paragraphs)
    }

    @Test
    fun `空文本不应产生段落`() {
        val paragraphs = ReadAloudTextHelper.splitParagraphs("   \n  ")

        assertEquals(emptyList<String>(), paragraphs)
    }
}
