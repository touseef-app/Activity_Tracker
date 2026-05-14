package com.example.activitytracker.data.service

import android.view.accessibility.AccessibilityNodeInfo

object AccessibilityTextExtractor {
    private const val MAX_NODES = 250

    data class ExtractedText(
        val text: String,
        val containsPasswordField: Boolean
    )

    fun extract(root: AccessibilityNodeInfo?): ExtractedText {
        if (root == null) return ExtractedText(text = "", containsPasswordField = false)

        val sb = StringBuilder()
        var visited = 0
        var containsPassword = false

        fun visit(node: AccessibilityNodeInfo?) {
            if (node == null) return
            if (visited >= MAX_NODES) return
            visited++

            if (node.isPassword) containsPassword = true

            val t = node.text?.toString()?.trim().orEmpty()
            if (t.isNotEmpty()) {
                sb.append(t).append('\n')
            }

            val cd = node.contentDescription?.toString()?.trim().orEmpty()
            if (cd.isNotEmpty() && cd != t) {
                sb.append(cd).append('\n')
            }

            for (i in 0 until node.childCount) {
                visit(node.getChild(i))
            }
        }

        visit(root)
        return ExtractedText(text = sb.toString(), containsPasswordField = containsPassword)
    }
}

