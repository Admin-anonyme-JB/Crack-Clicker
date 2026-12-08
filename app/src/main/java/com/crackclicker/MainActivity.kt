package com.crackclicker

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.text.InputType

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private lateinit var intervalInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(Color.rgb(13, 16, 25))
        }
        fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
            TextView(this).apply {
                this.text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }
        root.addView(text("CRACK CLICKER", 27f, Color.rgb(115, 145, 255), true))
        root.addView(text("Automatisation de clics Android", 14f, Color.LTGRAY).withMargins(0, 8, 0, 28))
        status = text("Vérification du service…", 14f, Color.YELLOW).withMargins(0, 0, 0, 20)
        root.addView(status)

        root.addView(text("POSITION DU CLIC (pixels)", 13f, Color.LTGRAY, true))
        xInput = field("X — horizontal", "500")
        yInput = field("Y — vertical", "900")
        root.addView(xInput)
        root.addView(yInput)
        root.addView(text("INTERVALLE ENTRE LES CLICS (ms)", 13f, Color.LTGRAY, true).withMargins(0, 18, 0, 4))
        intervalInput = field("Minimum : 100 ms", "500")
        root.addView(intervalInput)

        val settings = Button(this).apply {
            text = "1. ACTIVER LE SERVICE D’ACCESSIBILITÉ"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        root.addView(settings, matchWrap().withMargins(0, 24, 0, 8))

        val start = Button(this).apply {
            text = "DÉMARRER"
            setOnClickListener { startAutomation() }
        }
        root.addView(start, matchWrap().withMargins(0, 8, 0, 8))

        val stop = Button(this).apply {
            text = "ARRÊTER"
            setOnClickListener { AutoClickAccessibilityService.instance?.stopClicking(); status.text = "Automatisation arrêtée" }
        }
        root.addView(stop, matchWrap().withMargins(0, 8, 0, 18))

        root.addView(text("Choisis les coordonnées d’un point à l’écran. Le service doit être activé manuellement dans les paramètres Android. L’application ne clique que lorsque tu appuies sur DÉMARRER.", 12f, Color.LTGRAY))
        setContentView(root)
    }

    private fun field(hintText: String, value: String): EditText =
        EditText(this).apply {
            hint = hintText
            setText(value)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            setPadding(18, 8, 18, 8)
        }

    private fun startAutomation() {
        val service = AutoClickAccessibilityService.instance
        if (service == null) {
            status.text = "Active d’abord le service dans les paramètres Android."
            return
        }
        val x = xInput.text.toString().toFloatOrNull()
        val y = yInput.text.toString().toFloatOrNull()
        val delay = intervalInput.text.toString().toLongOrNull()
        if (x == null || y == null || delay == null || delay < 100) {
            status.text = "Coordonnées invalides ou intervalle inférieur à 100 ms."
            return
        }
        service.startClicking(x, y, delay)
        status.text = "Clics actifs — ${delay} ms. Appuie sur ARRÊTER pour terminer."
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) {
            status.text = if (AutoClickAccessibilityService.instance != null)
                "Service d’accessibilité actif" else "Service d’accessibilité désactivé"
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun LinearLayout.LayoutParams.withMargins(l: Int, t: Int, r: Int, b: Int): LinearLayout.LayoutParams {
        setMargins(l, t, r, b)
        return this
    }
    private fun <T : View> T.withMargins(l: Int, t: Int, r: Int, b: Int): T {
        val params = (layoutParams as? LinearLayout.LayoutParams) ?: matchWrap()
        params.setMargins(l, t, r, b)
        layoutParams = params
        return this
    }
}
