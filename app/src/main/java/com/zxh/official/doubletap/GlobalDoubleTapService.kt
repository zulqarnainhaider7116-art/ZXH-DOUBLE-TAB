package com.zxh.official.doubletap

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Intentionally does not convert ordinary click events into a "double tap".
 * TYPE_VIEW_CLICKED is emitted by controls, not by arbitrary screen touches,
 * and treating two unrelated clicks as a gesture can lock the device unexpectedly.
 */
class GlobalDoubleTapService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
}
