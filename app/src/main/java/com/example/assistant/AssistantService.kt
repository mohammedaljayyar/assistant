package com.example.assistant
import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AssistantService : AccessibilityService() {
    companion object { var pendingName = ""; var pendingMsg = ""; var step = -1 }
    val h = Handler(Looper.getMainLooper())
    override fun onInterrupt() {}
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (step < 0 || e?.packageName != "com.whatsapp") return
        h.removeCallbacksAndMessages(null)
        h.postDelayed({ act() }, 1200)
    }
    fun find(root: AccessibilityNodeInfo?, texts: List<String>): AccessibilityNodeInfo? {
        if (root == null) return null
        for (t in texts) {
            root.findAccessibilityNodeInfosByText(t).firstOrNull()?.let { return it }
        }
        fun walk(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (n.contentDescription?.toString() in texts) return n
            for (i in 0 until n.childCount) n.getChild(i)?.let { walk(it)?.let { r -> return r } }
            return null
        }
        return walk(root)
    }
    fun editable(root: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (root == null) return null
        if (root.isEditable) return root
        for (i in 0 until root.childCount) root.getChild(i)?.let { editable(it)?.let { r -> return r } }
        return null
    }
    fun click(n: AccessibilityNodeInfo?): Boolean {
        var node = n
        while (node != null) {
            if (node.isClickable) return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            node = node.parent
        }
        return false
    }
    fun type(n: AccessibilityNodeInfo?, text: String) {
        n?.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        val args = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
        n?.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }
    fun act() {
        val root = rootInActiveWindow ?: return
        when (step) {
            0 -> if (click(find(root, listOf("Search", "بحث")))) step = 1
            1 -> { type(editable(root), pendingName); step = 2; h.postDelayed({ act() }, 1500) }
            2 -> if (click(find(root, listOf(pendingName)))) { step = 3; h.postDelayed({ act() }, 1500) }
            3 -> { type(editable(root), pendingMsg); step = 4; h.postDelayed({ act() }, 800) }
            4 -> if (click(find(root, listOf("Send", "إرسال")))) step = -1
        }
    }
}
