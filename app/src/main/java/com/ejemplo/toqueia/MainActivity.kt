package com.ejemplo.toqueia

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var toques = 0
        val activar = Button(this).apply { text = "1. Activar accesibilidad" }
        val probar = Button(this).apply { text = "2. Probar toque automático" }
        val objetivo = Button(this).apply { text = "Toques: 0" }

        activar.setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        objetivo.setOnClickListener { toques++; objetivo.text = "Toques: $toques" }
        probar.setOnClickListener {
            if (ToqueService.activo == null) {
                Toast.makeText(this, "Primero activa el servicio", Toast.LENGTH_SHORT).show()
            } else {
                objetivo.postDelayed({
                    if (hasWindowFocus()) {
                        val pos = IntArray(2)
                        objetivo.getLocationOnScreen(pos)
                        ToqueService.activo?.tocar(
                            pos[0] + objetivo.width / 2f, pos[1] + objetivo.height / 2f)
                    }
                }, 1000)
            }
        }

        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(activar); addView(probar); addView(objetivo)
        })
    }
}
