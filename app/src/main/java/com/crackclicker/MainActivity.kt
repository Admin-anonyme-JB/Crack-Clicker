package com.crackclicker

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.text.InputType

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var intervalInput: EditText

    private val navy = Color.rgb(8, 12, 31)
    private val cardColor = Color.rgb(18, 25, 55)
    private val cyan = Color.rgb(0, 205, 235)
    private val purple = Color.rgb(137, 72, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        buildScreen()
    }

    private fun cardBackground(color: Int, stroke: Int = 0) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = 26f
        if (stroke != 0) setStroke(2, stroke)
    }

    private fun buildScreen() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 26, 22, 28)
            setBackgroundColor(navy)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.crack_clicker_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Logo Crack Clicker"
        }
        content.addView(logo, LinearLayout.LayoutParams(132, 132).apply { bottomMargin = 12 })

        content.addView(text("CRACK CLICKER", 27f, Color.WHITE, true))
        content.addView(text("PRECISION AUTO CLICKER", 11f, cyan, true).withMargins(0, 6, 0, 24))

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            background = cardBackground(cardColor, Color.rgb(70, 72, 145))
        }
        statusCard.addView(text("ÉTAT DU SERVICE", 11f, Color.LTGRAY, true))
        status = text("Vérification…", 15f, Color.WHITE, true).withMargins(0, 9, 0, 0)
        statusCard.addView(status)
        content.addView(statusCard, matchWrap().withMargins(0, 0, 0, 22))

        content.addView(text("RÉGLAGES DE CLIC", 12f, Color.LTGRAY, true).withMargins(2, 0, 0, 8))
        intervalInput = EditText(this).apply {
            hint = "Intervalle en millisecondes (100 à 5000)"
            setText("500")
            setTextColor(Color.WHITE)
            setHintTextColor(Color.rgb(150, 160, 190))
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            textSize = 15f
            setPadding(16, 14, 16, 14)
            background = cardBackground(Color.rgb(24, 32, 67), Color.rgb(65, 77, 140))
        }
        content.addView(intervalInput, matchWrap().withMargins(0, 0, 0, 18))

        content.addView(makeButton("AUTORISER LE SERVICE", Color.rgb(48, 56, 95)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }, matchWrap().withMargins(0, 0, 0, 10))

        content.addView(makeButton("OUVRIR LE PANNEAU FLOTTANT", purple) {
            val service = AutoClickAccessibilityService.instance
            if (service == null) {
                status.text = "Active d’abord le service dans les paramètres Android."
            } else {
                val delay = intervalInput.text.toString().toLongOrNull()
                if (delay == null || delay !in 100L..5000L) {
                    status.text = "Choisis un intervalle entre 100 et 5000 ms."
                } else {
                    service.setInterval(delay)
                    service.showControls()
                    status.text = "Panneau prêt. Retourne dans ton jeu."
                }
            }
        }, matchWrap().withMargins(0, 0, 0, 10))

        content.addView(makeButton("ARRÊT IMMÉDIAT DES CLICS", Color.rgb(165, 47, 76)) {
            AutoClickAccessibilityService.instance?.stopClicking()
            status.text = "Automatisation arrêtée."
        }, matchWrap().withMargins(0, 0, 0, 10))

        content.addView(makeButton("MASQUER LE PANNEAU", Color.rgb(39, 49, 78)) {
            AutoClickAccessibilityService.instance?.hideControls()
            status.text = "Panneau masqué et clics arrêtés."
        }, matchWrap().withMargins(0, 0, 0, 20))

        val help = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            background = cardBackground(Color.rgb(14, 20, 45))
        }
        help.addView(text("COMMENT L’UTILISER", 12f, cyan, true))
        help.addView(text(
            "1. Active le service d’accessibilité.\n2. Ouvre le panneau flottant dans ton jeu.\n3. Choisis le point en touchant l’écran.\n4. Démarre, mets en pause ou arrête depuis le panneau.",
            13f, Color.LTGRAY
        ).withMargins(0, 10, 0, 0))
        content.addView(help, matchWrap())
        setContentView(scroll)
    }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }

    private fun makeButton(label: String, color: Int, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 12f
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = cardBackground(color)
        setPadding(12, 7, 12, 7)
        minHeight = 52
        setOnClickListener { action() }
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) {
            status.text = if (AutoClickAccessibilityService.instance != null)
                "● Service d’accessibilité prêt" else "○ Service d’accessibilité non activé"
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )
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
