package com.ejemplo.toqueia

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class ToqueService : AccessibilityService() {
    companion object { var activo: ToqueService? = null }

    override fun onServiceConnected() { activo = this }
    override fun onUnbind(intent: Intent?): Boolean { activo = null; return super.onUnbind(intent) }

    fun tocar(x: Float, y: Float) {
        val punto = Path().apply { moveTo(x, y) }
        val gesto = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(punto, 0, 50))
            .build()
        dispatchGesture(gesto, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
