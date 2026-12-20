package com.example.splittap

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }
    private lateinit var overlaySwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    override fun onResume() { super.onResume(); if (::overlaySwitch.isInitialized) overlaySwitch.isChecked = prefs.getBoolean("overlay", false) }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(38), dp(24), dp(24)); gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(0xFFF5F7FB.toInt())
        }
        root.addView(TextView(this).apply { text = "SplitTap"; textSize = 30f; setTextColor(0xFF183153.toInt()); gravity = Gravity.CENTER; setPadding(0, 0, 0, dp(8)) }, match())
        root.addView(TextView(this).apply {
            text = "Activa Dividir pantalla desde Accesibilidad, el mosaico de Ajustes rápidos o el botón flotante. La disponibilidad depende de Android y del fabricante."; textSize = 16f; setTextColor(0xFF374151.toInt()); gravity = Gravity.CENTER; setPadding(0, 0, 0, dp(20))
        }, match())
        root.addView(actionButton("Configurar servicio de Accesibilidad") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }, match())
        root.addView(actionButton("Probar: dividir pantalla") {
            if (!SplitAccessibilityService.toggle()) Toast.makeText(this, "Activa primero SplitTap en Accesibilidad.", Toast.LENGTH_LONG).show()
        }, match())
        overlaySwitch = Switch(this).apply {
            text = "Botón flotante"
            textSize = 17f
            setPadding(0, dp(18), 0, dp(18))
            isChecked = prefs.getBoolean("overlay", false)
            setOnCheckedChangeListener { _, checked -> setOverlay(checked) }
        }
        root.addView(overlaySwitch, match())
        root.addView(TextView(this).apply {
            text = "Para usar el mosaico: abre los Ajustes rápidos, toca Editar y arrastra “Dividir pantalla” a los mosaicos activos. Mantén pulsado el mosaico para localizarlo."; textSize = 14f; setTextColor(0xFF555F70.toInt()); setPadding(0, dp(12), 0, dp(16))
        }, match())
        root.addView(actionButton("Abrir Ajustes rápidos") {
            if (Build.VERSION.SDK_INT >= 24) startActivity(Intent(Settings.ACTION_QUICK_SETTINGS_SETTINGS))
        }, match())
        setContentView(root)
    }

    private fun setOverlay(enabled: Boolean) {
        if (enabled && !Settings.canDrawOverlays(this)) {
            overlaySwitch.isChecked = false
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this, "Permite mostrar sobre otras apps y vuelve a activar el botón.", Toast.LENGTH_LONG).show()
            return
        }
        prefs.edit().putBoolean("overlay", enabled).apply()
        val intent = Intent(this, FloatingOverlayService::class.java)
        if (enabled) startService(intent) else stopService(intent)
    }

    private fun actionButton(title: String, action: () -> Unit) = Button(this).apply {
        text = title; isAllCaps = false; textSize = 15f; setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(8) }
    }
    private fun match() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
