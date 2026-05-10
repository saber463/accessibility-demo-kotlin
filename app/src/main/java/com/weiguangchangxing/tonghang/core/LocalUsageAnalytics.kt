package com.weiguangchangxing.tonghang.core

import android.content.Context
import android.util.Log

class LocalUsageAnalytics(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun trackFeatureUsage(featureKey: String) {
        val count = preferences.getInt(featureKey, 0) + 1
        preferences.edit().putInt(featureKey, count).apply()
        Log.i(TAG, "feature_usage key=$featureKey count=$count")
    }

    fun trackEvent(eventKey: String, detail: String = "") {
        val key = "event_$eventKey"
        val count = preferences.getInt(key, 0) + 1
        preferences.edit().putInt(key, count).apply()
        Log.i(TAG, "event_usage key=$eventKey count=$count detail=$detail")
    }

    fun getUsageCount(featureKey: String): Int {
        return preferences.getInt(featureKey, 0)
    }

    companion object {
        private const val PREFS_NAME = "tonghang_local_analytics"
        private const val TAG = "TongHangAnalytics"
    }
}
