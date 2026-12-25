package com.widevineguard.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

/**
 * Optional, opt-in one-shot helper.
 * Does NOTHING unless explicitly armed from inside Widevine Guard, and auto-expires after 20 seconds.
 */
class WidevineAccessibilityService : AccessibilityService() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastActionTimeMs = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val now = System.currentTimeMillis()
        if (now > armedUntilMs) {
            if (armedUntilMs != 0L) {
                resetSession()
            }
            return
        }
        // Throttle clicks to avoid rapid loops
        if (now - lastActionTimeMs < 900L) return

        val root = rootInActiveWindow ?: return
        val step = currentStep

        when (step) {
            Step.FIND_CERT_MENU -> {
                if (clickNodeMatching(root, listOf("security certificate", "certificate update", "key update", "widevine"))) {
                    lastActionTimeMs = now
                    currentStep = Step.FIND_WIDEVINE_OPTION
                    showToast("Opened certificate menu…")
                } else if (scrollCount < 4 && scrollForward(root)) {
                    lastActionTimeMs = now
                    scrollCount++
                }
            }
            Step.FIND_WIDEVINE_OPTION -> {
                if (clickNodeMatching(root, listOf("widevine certification update", "widevine certificate", "widevine"))) {
                    lastActionTimeMs = now
                    currentStep = Step.FIND_UPDATE_BUTTON
                    showToast("Selecting Widevine update…")
                } else if (scrollCount < 6 && scrollForward(root)) {
                    lastActionTimeMs = now
                    scrollCount++
                }
            }
            Step.FIND_UPDATE_BUTTON -> {
                if (clickNodeMatching(root, listOf("update", "download", "start", "retry"))) {
                    lastActionTimeMs = now
                    resetSession()
                    showToast("Triggered update! Wait for success message, then reboot your Pad 6.")
                }
            }
        }
    }

    override fun onInterrupt() {
        resetSession()
    }

    private fun clickNodeMatching(root: AccessibilityNodeInfo, keywords: List<String>): Boolean {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val text = listOfNotNull(node.text?.toString(), node.contentDescription?.toString())
                .joinToString(" ")
                .lowercase()
            if (text.isNotBlank() && keywords.any { text.contains(it) }) {
                if (performClickUpward(node)) return true
            }
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return false
    }

    private fun performClickUpward(node: AccessibilityNodeInfo): Boolean {
        var curr: AccessibilityNodeInfo? = node
        var depth = 0
        while (curr != null && depth < 5) {
            if (curr.isClickable && curr.isEnabled) {
                return curr.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            curr = curr.parent
            depth++
        }
        return false
    }

    private fun scrollForward(root: AccessibilityNodeInfo): Boolean {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            if (node.isScrollable) {
                return node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            }
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return false
    }

    private fun showToast(msg: String) {
        mainHandler.post {
            Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private enum class Step {
        FIND_CERT_MENU,
        FIND_WIDEVINE_OPTION,
        FIND_UPDATE_BUTTON
    }

    companion object {
        @Volatile private var armedUntilMs: Long = 0L
        @Volatile private var currentStep: Step = Step.FIND_CERT_MENU
        @Volatile private var scrollCount: Int = 0

        fun armOneShotSession(durationMs: Long = 20_000L) {
            currentStep = Step.FIND_CERT_MENU
            scrollCount = 0
            armedUntilMs = System.currentTimeMillis() + durationMs
        }

        fun resetSession() {
            armedUntilMs = 0L
            currentStep = Step.FIND_CERT_MENU
            scrollCount = 0
        }

        fun isServiceEnabled(context: Context): Boolean {
            val expected = "${context.packageName}/${WidevineAccessibilityService::class.java.canonicalName}"
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabled)
            while (splitter.hasNext()) {
                val component = splitter.next()
                if (component.equals(expected, ignoreCase = true)) return true
            }
            return false
        }
    }
}
