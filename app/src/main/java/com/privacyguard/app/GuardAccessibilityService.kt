package com.privacyguard.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class GuardAccessibilityService : AccessibilityService() {

    private val WHATSAPP = setOf("com.whatsapp", "com.whatsapp.w4b")
    private val INSTAGRAM = "com.instagram.android"

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return

        if (packageName in WHATSAPP) {
            handleApp(PrefsManager.getRestrictedContacts(this))
        } else if (packageName == INSTAGRAM) {
            handleInstagram()
        }
    }

    private fun launchUnlock() {
        val intent = Intent(this, UnlockActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
    }

    private fun handleApp(restricted: Set<String>) {
        if (PrefsManager.isLocked(this)) {
            launchUnlock()
            return
        }
        val root = rootInActiveWindow ?: return
        hideRows(root, restricted)
    }

    private fun handleInstagram() {
        if (PrefsManager.isLocked(this)) {
            launchUnlock()
            return
        }
        val root = rootInActiveWindow ?: return
        hideRows(root, PrefsManager.getRestrictedInstagramContacts(this))

        val targetAccount = PrefsManager.getInstagramAccount(this)
        if (targetAccount.isNotEmpty()) {
            val matches = root.findAccessibilityNodeInfosByText(targetAccount)
            for (match in matches) {
                if (match.isClickable) {
                    match.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    break
                }
            }
        }
    }

    private fun hideRows(node: AccessibilityNodeInfo, restricted: Set<String>) {
        OverlayManager.clearAll(this)
        if (restricted.isEmpty()) return

        val screenHeight = resources.displayMetrics.heightPixels
        val screenWidth = resources.displayMetrics.widthPixels
        val maxRowHeight = screenHeight / 6

        for (name in restricted) {
            val matches = node.findAccessibilityNodeInfosByText(name)
            for (match in matches) {
                val bounds = Rect()
                match.getBoundsInScreen(bounds)
                if (bounds.width() <= 0 || bounds.height() <= 0) continue
                if (bounds.height() > maxRowHeight) continue
                if (bounds.width() > screenWidth) continue

                val expanded = Rect(
                    0,
                    bounds.top - 8,
                    screenWidth,
                    bounds.bottom + 8
                )
                OverlayManager.coverArea(this, expanded)
            }
        }
    }

    override fun onInterrupt() {
        OverlayManager.clearAll(this)
    }
}
