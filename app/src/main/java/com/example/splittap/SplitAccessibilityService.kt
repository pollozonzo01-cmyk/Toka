package com.example.splittap

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class SplitAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile private var instance: SplitAccessibilityService? = null

        fun isReady() = instance != null

        fun toggle(): Boolean {
            val service = instance ?: return false
            val succeeded = service.performGlobalAction(GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN)
            if (!succeeded) Toast.makeText(service, "El sistema no pudo activar pantalla dividida.", Toast.LENGTH_SHORT).show()
            return succeeded
        }
    }
}
