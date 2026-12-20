package com.example.splittap

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class FloatingOverlayService : Service() {
    private lateinit var wm: WindowManager
    private var button: View? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (button == null) showButton()
        return START_STICKY
    }

    private fun showButton() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val label = TextView(this).apply {
            text = "▣"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(40, 93, 180))
                setStroke(dp(2), Color.WHITE)
            }
            contentDescription = "Dividir pantalla; arrastra para mover"
            elevation = dp(8).toFloat()
        }
        val type = if (android.os.Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(dp(58), dp(58), type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18); y = dp(220)
        }
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
        label.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { downX = event.rawX; downY = event.rawY; startX = params.x; startY = params.y; moved = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt(); val dy = (event.rawY - downY).toInt()
                    if (abs(dx) + abs(dy) > dp(6)) moved = true
                    params.x = startX + dx; params.y = startY + dy
                    wm.updateViewLayout(label, params); true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved && !SplitAccessibilityService.toggle()) Toast.makeText(this, "Activa SplitTap en Accesibilidad para usar el botón.", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> true
            }
        }
        try { wm.addView(label, params); button = label } catch (_: Exception) {
            Toast.makeText(this, "No se pudo mostrar el botón flotante.", Toast.LENGTH_SHORT).show(); stopSelf()
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    override fun onDestroy() { button?.let { try { wm.removeView(it) } catch (_: Exception) {} }; button = null; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
