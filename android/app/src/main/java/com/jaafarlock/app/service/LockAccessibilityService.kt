package com.jaafarlock.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.jaafarlock.app.JaafarlockApp
import com.jaafarlock.app.core.model.LockMode
import java.util.Calendar

/**
 * Lightweight offline foreground app detector.
 * Only inspects window-state package names (canRetrieveWindowContent = false).
 */
class LockAccessibilityService : AccessibilityService() {

    private var lastCheckedPkg: String = ""
    private var lastLaunchMs: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui") return

        val app = application as? JaafarlockApp ?: return
        val config = app.vault.findApp(pkg) ?: return
        if (!config.enabled) return
        if (config.isGraceActive()) return

        if (config.mode == LockMode.SCHEDULED) {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (!config.isWithinSchedule(hour)) return
        }

        val now = System.currentTimeMillis()
        if (pkg == lastCheckedPkg && now - lastLaunchMs < 900L) return
        lastCheckedPkg = pkg
        lastLaunchMs = now

        val intent = Intent(this, LockOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NO_ANIMATION)
            putExtra(LockOverlayActivity.EXTRA_PKG, pkg)
        }
        startActivity(intent)
    }

    override fun onInterrupt() = Unit
}
