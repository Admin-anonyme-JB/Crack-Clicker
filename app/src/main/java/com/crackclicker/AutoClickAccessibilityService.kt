package com.crackclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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
    @Volatile private var running = false
    private var x = -1f
    private var y = -1f
    private var interval = 500L
    private var statusLabel: TextView? = null
    private var toggleButton: Button? = null
    private var lastGestureAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = stopClicking()

    fun setInterval(delayMs: Long) {
        interval = delayMs.coerceIn(100L, 5000L)
        updateStatus()
    }

    private fun rounded(color: Int, radius: Float = 22f, stroke: Int = 0) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            if (stroke != 0) setStroke(2, stroke)
        }

    fun showControls() {
        if (controlPanel != null) {
            controlPanel?.visibility = View.VISIBLE
            return
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            background = rounded(Color.rgb(12, 17, 39), 28f, Color.rgb(125, 70, 255))
            elevation = 18f
        }
        val header = TextView(this).apply {
            text = "✦  CRACK CLICKER  ⋮"
            textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 12)
        }
        panel.addView(header)
        statusLabel = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.rgb(130, 225, 255))
            gravity = Gravity.CENTER
            setPadding(8, 9, 8, 12)
            background = rounded(Color.rgb(24, 31, 62), 16f)
        }
        panel.addView(statusLabel)
        val choose = makeButton("⌖   CHOISIR LE POINT", Color.rgb(89, 55, 190)) { chooseTarget() }
        panel.addView(choose, buttonParams())
        toggleButton = makeButton("▶   DÉMARRER", Color.rgb(0, 145, 190)) {
            if (running) pauseClicking() else startClicking()
        }
        panel.addView(toggleButton, buttonParams())
        panel.addView(makeButton("■   ARRÊT IMMÉDIAT", Color.rgb(174, 48, 77)) { stopClicking() }, buttonParams())
        panel.addView(makeButton("—   MASQUER", Color.rgb(42, 51, 79)) { hideControls() }, buttonParams())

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
                    params.x = (windowStartX + event.rawX.toInt() - dragStartX).coerceAtLeast(0)
                    params.y = (windowStartY + event.rawY.toInt() - dragStartY).coerceAtLeast(0)
                    try { windowManager.updateViewLayout(panel, params) } catch (_: Exception) { }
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
            x = 18
            y = 150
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

    private fun buttonParams() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = 8 }

    private fun makeButton(label: String, color: Int, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = rounded(color, 16f)
        setPadding(12, 4, 12, 4)
        minHeight = 46
        setOnClickListener { action() }
    }

    fun chooseTarget() {
        stopClicking()
        removeSelector()
        val selector = FrameLayout(this).apply {
            setBackgroundColor(0x55050A22)
            val instruction = TextView(this@AutoClickAccessibilityService).apply {
                text = "TOUCHE L’ENDROIT À CLIQUER\n\nAppuie une fois pour confirmer"
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(24, 22, 24, 22)
                background = rounded(Color.rgb(25, 30, 66), 24f, Color.rgb(0, 220, 255))
            }
            addView(instruction, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ).apply { leftMargin = 28; rightMargin = 28 })
        }
        selector.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                // raw coordinates are screen coordinates, matching dispatchGesture.
                x = event.rawX.coerceAtLeast(0f)
                y = event.rawY.coerceAtLeast(0f)
                removeSelector()
                updateStatus()
                Toast.makeText(this, "Point enregistré", Toast.LENGTH_SHORT).show()
                true
            } else true
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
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
            Toast.makeText(this, "Choisis d’abord un point", Toast.LENGTH_SHORT).show()
            chooseTarget()
            return
        }
        if (!running) {
            running = true
            updateStatus()
            clickOnce()
        }
    }

    private fun clickOnce() {
        if (!running) return
        val now = System.currentTimeMillis()
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 40))
            .build()
        val accepted = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                if (running) {
                    val elapsed = System.currentTimeMillis() - now
                    handler.postDelayed({ clickOnce() }, (interval - elapsed).coerceAtLeast(0L))
                }
            }
            override fun onCancelled(gestureDescription: GestureDescription?) {
                if (running) {
                    running = false
                    handler.removeCallbacksAndMessages(null)
                    updateStatus()
                }
            }
        }, handler)
        if (!accepted) {
            running = false
            updateStatus()
            Toast.makeText(this, "Android a refusé le clic. Réessaie.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pauseClicking() {
        running = false
        handler.removeCallbacksAndMessages(null)
        updateStatus()
    }

    fun stopClicking() {
        // Prevents every subsequent gesture immediately; an already-dispatched tap can finish.
        pauseClicking()
    }

    private fun updateStatus() {
        statusLabel?.text = when {
            running -> "●  ACTIF  •  ${interval} ms"
            x < 0f || y < 0f -> "○  En attente du point"
            else -> "Ⅱ  EN PAUSE  •  ${interval} ms"
        }
        toggleButton?.text = if (running) "Ⅱ   METTRE EN PAUSE" else "▶   DÉMARRER"
    }

    fun hideControls() {
        stopClicking()
        removeSelector()
        controlPanel?.let {
            try { windowManager.removeView(it) } catch (_: Exception) { }
        }
        controlPanel = null
        statusLabel = null
        toggleButton = null
        panelParams = null
    }

    override fun onDestroy() {
        stopClicking()
        removeSelector()
        controlPanel?.let { try { windowManager.removeView(it) } catch (_: Exception) { } }
        controlPanel = null
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile var instance: AutoClickAccessibilityService? = null
            private set
    }
}
