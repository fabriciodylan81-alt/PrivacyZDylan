package com.privacyguard.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class GuardAccessibilityService : AccessibilityService() {

    private val WHATSAPP = setOf("com.whatsapp", "com.whatsapp.w4b")
    private val INSTAGRAM = "com.instagram.android"

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return

        if (packageName in WHATSAPP) {
            handleApp(packageName, PrefsManager.getRestrictedContacts(this))
        } else if (packageName == INSTAGRAM) {
            handleInstagram()
        }
    }

    private fun launchUnlock() {
        val intent = Intent(this, UnlockActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
    }

    private fun handleApp(packageName: String, restricted: Set<String>) {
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
        if (restricted.isEmpty()) return

        for (name in restricted) {
            val matches = node.findAccessibilityNodeInfosByText(name)
            for (match in matches) {
                var target: AccessibilityNodeInfo? = match
                var hops = 0
                while (target != null && hops < 4) {
                    if (target.isClickable) break
                    target = target.parent
                    hops++
                }
                target?.let {
                    val bounds = android.graphics.Rect()
                    it.getBoundsInScreen(bounds)
                    OverlayManager.coverArea(this, bounds)
                }
            }
        }
    }

    override fun onInterrupt() {}
}
