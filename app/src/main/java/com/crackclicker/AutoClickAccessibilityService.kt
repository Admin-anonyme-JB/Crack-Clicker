package com.crackclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class AutoClickAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var x = 0f
    private var y = 0f
    private var interval = 500L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = stopClicking()

    fun startClicking(px: Float, py: Float, delayMs: Long) {
        x = px
        y = py
        interval = delayMs.coerceAtLeast(100L)
        if (!running) {
            running = true
            handler.post(clickTask)
        }
    }

    fun stopClicking() {
        running = false
        handler.removeCallbacks(clickTask)
    }

    private val clickTask = object : Runnable {
        override fun run() {
            if (!running) return
            val path = Path().apply { moveTo(x, y) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 60))
                .build()
            dispatchGesture(gesture, null, null)
            handler.postDelayed(this, interval)
        }
    }

    override fun onDestroy() {
        stopClicking()
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile var instance: AutoClickAccessibilityService? = null
            private set
    }
}
