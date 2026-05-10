package com.weiguangchangxing.tonghang

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun 首页应显示版本和核心入口() {
        composeRule.onNodeWithText("微光同行").assertIsDisplayed()
        composeRule.onNodeWithText("更新日志 1.1").assertIsDisplayed()
        composeRule.onNodeWithText("系统能力开关").assertIsDisplayed()
        composeRule.onNodeWithText("无障碍权限向导").assertIsDisplayed()
        composeRule.onNodeWithText("关于页").assertExists()
        composeRule.onNodeWithText("快捷设置磁贴").assertExists()
    }
}
