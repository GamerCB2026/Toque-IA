package com.ejemplo.toqueia

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = TextView(this).apply {
            text = "Chit AI\n\nDi: Oye Chit, abre TikTok\nPara frenar: Oye Chit, para"
            gravity = Gravity.CENTER
        }
        val micro = Button(this).apply { text = "1. Permitir micrófono" }
        val acceso = Button(this).apply { text = "2. Activar accesibilidad" }
        micro.setOnClickListener { requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1) }
        acceso.setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        val prefs = getSharedPreferences("chit", MODE_PRIVATE)
        val clave = EditText(this).apply {
            hint = "Clave de Gemini"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val guardar = Button(this).apply { text = "3. Guardar clave" }
        guardar.setOnClickListener {
            prefs.edit().putString("clave", clave.text.toString().trim()).apply()
            clave.setText("")
            Toast.makeText(this, "Clave guardada", Toast.LENGTH_SHORT).show()
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(info); addView(micro); addView(acceso); addView(clave); addView(guardar)
        })
    }
}
