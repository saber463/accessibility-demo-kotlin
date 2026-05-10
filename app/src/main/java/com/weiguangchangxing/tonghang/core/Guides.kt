package com.weiguangchangxing.tonghang.core

data class GuideStep(
    val title: String,
    val description: String
)

data class AccessibilityRequirement(
    val serviceName: String,
    val purpose: String,
    val enableGuide: String
)

object GuideContent {
    val batteryOptimizationSteps = listOf(
        GuideStep("第 1 步", "打开系统设置，进入应用管理，找到“微光同行”。"),
        GuideStep("第 2 步", "进入“电池与性能”或“后台管理”，查看后台启动限制。"),
        GuideStep("第 3 步", "允许后台活动、自启动或无限制运行，避免系统静默拦截语音服务。"),
        GuideStep("第 4 步", "返回应用重新测试语音输入、朗读与提醒能力。")
    )

    val accessibilityRequirements = listOf(
        AccessibilityRequirement(
            serviceName = "TalkBack / 系统屏幕阅读器",
            purpose = "为视障用户朗读页面元素、按钮与状态变化。",
            enableGuide = "进入系统设置 > 无障碍 > TalkBack（或屏幕阅读器），打开后返回应用。"
        ),
        AccessibilityRequirement(
            serviceName = "系统语音输入服务",
            purpose = "为语音转文字提供识别能力，在不支持时将自动降级到手动输入与粘贴朗读。",
            enableGuide = "若系统无语音识别服务，请安装可用语音服务或直接使用手动输入模式。"
        )
    )

    const val obstacleRadarDisclaimer =
        "真实障碍距离预警需要深度硬件、ToF、超声波或专门视觉模型。当前单目摄像头预览不能被伪装成真实雷达测距。"
}
