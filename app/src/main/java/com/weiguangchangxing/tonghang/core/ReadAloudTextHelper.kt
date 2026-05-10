package com.weiguangchangxing.tonghang.core

object ReadAloudTextHelper {
    fun splitParagraphs(text: String): List<String> {
        return text
            .replace("\r\n", "\n")
            .split(Regex("\\n\\s*\\n|\\n"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }
}
