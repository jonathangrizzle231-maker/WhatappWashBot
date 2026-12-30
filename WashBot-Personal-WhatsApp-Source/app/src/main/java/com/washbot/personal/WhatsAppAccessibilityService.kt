package com.washbot.personal

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class WhatsAppAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: WhatsAppAccessibilityService? = null
            private set

        const val WA_REGULAR = "com.whatsapp"
        const val WA_BUSINESS = "com.whatsapp.w4b"
    }

    private var pendingText: String? = null
    private var pendingPackage: String? = null
    private var lastAttemptAt = 0L

    override fun onServiceConnected() {
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onInterrupt() = Unit

    fun send(phone: String, message: String): Boolean {
        val pkg = pickPackage() ?: return false
        val digits = phone.filter { it.isDigit() }
        if (digits.length < 10 || message.isBlank()) return false

        pendingText = message
        pendingPackage = pkg
        lastAttemptAt = 0L

        val uri = Uri.parse("https://wa.me/$digits?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            startActivity(intent)
            true
        } catch (_: Exception) {
            pendingText = null
            pendingPackage = null
            false
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val expected = pendingText ?: return
        val pkg = pendingPackage ?: return
        if (event == null) return
        if (event.packageName?.toString() != pkg) return

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != pkg) return

        val now = System.currentTimeMillis()
        if (now - lastAttemptAt < 500) return
        lastAttemptAt = now

        val entry = findEntry(root) ?: return
        val composerText = entry.text?.toString().orEmpty()
        if (composerText != expected) return

        val sendButton = findSendButton(root) ?: return

        entry.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        val clicked = sendButton.performAction(AccessibilityNodeInfo.ACTION_CLICK)

        if (clicked) {
            pendingText = null
            pendingPackage = null
        }
    }

    private fun pickPackage(): String? = when {
        isInstalled(WA_REGULAR) -> WA_REGULAR
        isInstalled(WA_BUSINESS) -> WA_BUSINESS
        else -> null
    }

    private fun isInstalled(pkg: String): Boolean = try {
        packageManager.getPackageInfo(pkg, 0)
        true
    } catch (_: Exception) {
        false
    }

    private fun findEntry(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val ids = listOf("com.whatsapp:id/entry", "com.whatsapp:id/message_text")
        for (id in ids) {
            root.findAccessibilityNodeInfosByViewId(id).firstOrNull()?.let { return it }
        }
        return findEditable(root)
    }

    private fun findEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isEditable) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findEditable(child)?.let { return it }
        }
        return null
    }

    private fun findSendButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val ids = listOf(
            "com.whatsapp:id/send",
            "com.whatsapp:id/send_btn",
            "com.whatsapp:id/send_button",
            "com.whatsapp:id/sendButton"
        )
        for (id in ids) {
            root.findAccessibilityNodeInfosByViewId(id).firstOrNull()?.let { return it }
        }
        return findClickableByLabel(root, listOf("send", "send message"))
    }

    private fun findClickableByLabel(
        node: AccessibilityNodeInfo,
        labels: List<String>
    ): AccessibilityNodeInfo? {
        val desc = node.contentDescription?.toString().orEmpty().lowercase()
        val text = node.text?.toString().orEmpty().lowercase()
        if (node.isClickable && labels.any { desc.contains(it) || text.contains(it) }) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findClickableByLabel(child, labels)?.let { return it }
        }
        return null
    }
}