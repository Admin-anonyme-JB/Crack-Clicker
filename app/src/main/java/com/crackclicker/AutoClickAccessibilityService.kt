package com.crackclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class AutoClickAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var windowManager: WindowManager
    private var controlPanel: View? = null
    private var selectorView: View? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var running = false
    private var x = -1f
    private var y = -1f
    private var interval = 500L
    private var statusLabel: TextView? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = stopClicking()

    fun setInterval(delayMs: Long) {
        interval = delayMs.coerceAtLeast(100L)
        updateStatus()
    }

    fun showControls() {
        if (controlPanel != null) return
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.rgb(25, 29, 48))
        }
        val header = TextView(this).apply {
            text = "CRACK CLICKER  ⋮"
            textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 12)
        }
        panel.addView(header)
        statusLabel = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(4, 4, 4, 10)
        }
        panel.addView(statusLabel)
        val choose = makeButton("CHOISIR LE POINT") { chooseTarget() }
        panel.addView(choose)
        val startPause = makeButton("DÉMARRER / PAUSE") {
            if (running) pauseClicking() else startClicking()
        }
        panel.addView(startPause)
        panel.addView(makeButton("ARRÊTER") { stopClicking() })
        panel.addView(makeButton("MASQUER") { hideControls() })

        header.setOnTouchListener { _, event ->
            val params = panelParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dragStartX = event.rawX.toInt()
                    dragStartY = event.rawY.toInt()
                    windowStartX = params.x
                    windowStartY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = windowStartX + event.rawX.toInt() - dragStartX
                    params.y = windowStartY + event.rawY.toInt() - dragStartY
                    windowManager.updateViewLayout(panel, params)
                    true
                }
                else -> true
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 180
        }
        panelParams = params
        controlPanel = panel
        windowManager.addView(panel, params)
        updateStatus()
    }

    private var dragStartX = 0
    private var dragStartY = 0
    private var windowStartX = 0
    private var windowStartY = 0

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setOnClickListener { action() }
    }

    fun chooseTarget() {
        removeSelector()
        val selector = FrameLayout(this).apply {
            setBackgroundColor(0x66000000)
            val instruction = TextView(this@AutoClickAccessibilityService).apply {
                text = "TOUCHE L’ENDROIT OÙ TU VEUX CLIQUER"
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(24, 24, 24, 24)
                setBackgroundColor(Color.rgb(35, 42, 70))
            }
            addView(instruction, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ))
        }
        selector.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                x = event.rawX
                y = event.rawY
                removeSelector()
                updateStatus()
                Toast.makeText(this, "Point sélectionné", Toast.LENGTH_SHORT).show()
                true
            } else true
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        selectorView = selector
        windowManager.addView(selector, params)
    }

    private fun removeSelector() {
        selectorView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) { }
        }
        selectorView = null
    }

    fun startClicking() {
        if (x < 0f || y < 0f) {
            Toast.makeText(this, "Choisis d’abord un point à l’écran", Toast.LENGTH_SHORT).show()
            chooseTarget()
            return
        }
        if (!running) {
            running = true
            handler.post(clickTask)
            updateStatus()
        }
    }

    private fun pauseClicking() {
        running = false
        handler.removeCallbacks(clickTask)
        updateStatus()
    }

    fun stopClicking() {
        pauseClicking()
        updateStatus()
    }

    private fun updateStatus() {
        statusLabel?.text = when {
            running -> "● ACTIF  •  ${interval} ms"
            x < 0f || y < 0f -> "En attente du point"
            else -> "En pause  •  ${interval} ms"
        }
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

    fun hideControls() {
        stopClicking()
        controlPanel?.let {
            try { windowManager.removeView(it) } catch (_: Exception) { }
        }
        controlPanel = null
        statusLabel = null
        panelParams = null
    }

    override fun onDestroy() {
        stopClicking()
        removeSelector()
        hideControls()
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile var instance: AutoClickAccessibilityService? = null
            private set
    }
}
