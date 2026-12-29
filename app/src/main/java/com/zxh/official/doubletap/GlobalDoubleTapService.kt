package com.zxh.official.doubletap

import android.accessibilityservice.AccessibilityService
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class GlobalDoubleTapService : AccessibilityService() {
    private var previousClickAt = 0L
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_CLICKED) return
        val now = SystemClock.uptimeMillis()
        if (previousClickAt != 0L && now - previousClickAt in 1..420) {
            previousClickAt = 0L
            val dpm = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(this, LockAdminReceiver::class.java)
            if (dpm.isAdminActive(admin)) dpm.lockNow()
        } else previousClickAt = now
    }
    override fun onInterrupt() { previousClickAt = 0L }
}