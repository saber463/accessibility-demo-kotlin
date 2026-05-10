package com.weiguangchangxing.tonghang.core

import android.content.Context
import android.view.accessibility.AccessibilityManager

object AccessibilityTools {
    fun isAccessibilityModeEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            ?: return false
        return manager.isEnabled && manager.isTouchExplorationEnabled
    }

    fun describeAccessibilityState(context: Context): String {
        return if (isAccessibilityModeEnabled(context)) {
            "无障碍模式已开启"
        } else {
            "无障碍模式未开启"
        }
    }
}
