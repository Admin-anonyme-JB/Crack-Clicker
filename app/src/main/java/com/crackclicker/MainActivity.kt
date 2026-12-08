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
    private lateinit var intervalInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(26, 34, 26, 24)
            setBackgroundColor(Color.rgb(12, 15, 27))
        }
        fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
            TextView(this).apply {
                this.text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }

        root.addView(text("CRACK CLICKER", 29f, Color.rgb(139, 158, 255), true))
        root.addView(text("Ton panneau de clics, même en jeu", 14f, Color.LTGRAY).withMargins(0, 8, 0, 28))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(26, 31, 49))
        }
        card.addView(text("ÉTAT DU SERVICE", 12f, Color.LTGRAY, true))
        status = text("Vérification…", 15f, Color.WHITE, true).withMargins(0, 10, 0, 4)
        card.addView(status)
        root.addView(card, matchWrap().withMargins(0, 0, 0, 24))

        root.addView(text("VITESSE DES CLICS", 13f, Color.LTGRAY, true))
        intervalInput = EditText(this).apply {
            hint = "Intervalle en millisecondes (min. 100)"
            setText("500")
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.rgb(32, 38, 58))
        }
        root.addView(intervalInput, matchWrap().withMargins(0, 10, 0, 18))

        root.addView(makeButton("1  •  AUTORISER LE SERVICE", Color.rgb(66, 78, 118)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }, matchWrap().withMargins(0, 6, 0, 8))

        root.addView(makeButton("2  •  OUVRIR LE PANNEAU EN JEU", Color.rgb(91, 105, 220)) {
            val service = AutoClickAccessibilityService.instance
            if (service == null) {
                status.text = "Active d’abord le service dans les paramètres Android."
            } else {
                val delay = intervalInput.text.toString().toLongOrNull()
                if (delay == null || delay < 100) {
                    status.text = "Choisis un intervalle d’au moins 100 ms."
                } else {
                    service.setInterval(delay)
                    service.showControls()
                    status.text = "Panneau flottant ouvert. Tu peux retourner dans ton jeu."
                }
            }
        }, matchWrap().withMargins(0, 8, 0, 8))

        root.addView(makeButton("ARRÊTER LES CLICS", Color.rgb(151, 62, 78)) {
            AutoClickAccessibilityService.instance?.stopClicking()
            status.text = "Clics arrêtés."
        }, matchWrap().withMargins(0, 8, 0, 8))

        root.addView(makeButton("MASQUER LE PANNEAU", Color.rgb(65, 70, 88)) {
            AutoClickAccessibilityService.instance?.hideControls()
            status.text = "Panneau masqué et clics arrêtés."
        }, matchWrap().withMargins(0, 8, 0, 18))

        root.addView(text(
            "Dans le jeu : touche « Choisir le point », puis touche l’endroit à cliquer. Utilise Démarrer / Pause ou Arrêter depuis le panneau flottant. Le service reste sous ton contrôle.",
            12f, Color.LTGRAY
        ))
        setContentView(root)
    }

    private fun makeButton(label: String, color: Int, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 12f
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(color)
        setOnClickListener { action() }
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) {
            status.text = if (AutoClickAccessibilityService.instance != null)
                "Service d’accessibilité prêt" else "Service d’accessibilité non activé"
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
