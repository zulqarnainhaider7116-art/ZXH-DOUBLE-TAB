package com.zxh.official.doubletap

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Android Accessibility click events do not expose arbitrary raw taps on blank
 * areas or reliably provide a system-wide double-tap gesture. Do not lock on
 * ordinary view clicks; the launcher shortcut and manual action handle locking.
 */
class GlobalDoubleTapService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
}
