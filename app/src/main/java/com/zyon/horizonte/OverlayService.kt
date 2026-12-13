package com.zyon.horizonte

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.zyon.horizonte.input.ExternalKeyboardAccessibilityService

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var chatView: TextView? = null
    private var keyboardView: View? = null
    private var autonomyView: TextView? = null
    private var keyViews = mutableMapOf<String, TextView>()
    private var chatParams: WindowManager.LayoutParams? = null
    private var keysParams: WindowManager.LayoutParams? = null

    private val refresh = object : Runnable {
        override fun run() {
            refreshOverlay()
            handler.postDelayed(this, 100L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createChatBubble()
        createKeyboard()
        createAutonomyToggle()
        handler.post(refresh)
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    private fun params(width: Int, height: Int, gravity: Int, x: Int, y: Int) =
        WindowManager.LayoutParams(
            width, height, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
            this.x = x
            this.y = y
        }

    private fun createChatBubble() {
        val bubble = TextView(this).apply {
            text = "IA: aguardando análise…"
            textSize = 13f
            setTextColor(Color.WHITE)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            maxLines = 9
            background = rounded(Color.argb(225, 24, 27, 35), dp(16))
        }
        chatView = bubble
        chatParams = params(dp(270), WindowManager.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END, dp(12), dp(90))
        windowManager.addView(bubble, chatParams)
        makeDraggable(bubble, chatParams!!)
    }

    private fun createAutonomyToggle() {
        val toggle = TextView(this).apply {
            text = "RETOMAR IA"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = rounded(Color.rgb(35, 105, 75), dp(18))
            contentDescription = "Alternar análise autônoma"
            setOnClickListener {
                AutonomyCore.setEnabled(this@OverlayService, !AutonomyCore.isEnabled(this@OverlayService))
                refreshOverlay()
            }
        }
        autonomyView = toggle
        val toggleParams = params(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.START,
            dp(12),
            dp(32)
        )
        windowManager.addView(toggle, toggleParams)
    }

    private fun createKeyboard() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(5), dp(5), dp(5))
            background = rounded(Color.argb(125, 12, 14, 18), dp(14))
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        val w = key("W")
        top.addView(space(dp(44)))
        top.addView(w)
        top.addView(space(dp(44)))
        listOf("A", "S", "D").forEach { bottom.addView(key(it)) }
        outer.addView(top)
        outer.addView(bottom)
        keysParams = params(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.START, dp(12), dp(34))
        keyboardView = outer
        windowManager.addView(outer, keysParams)
        makeDraggable(outer, keysParams!!)
    }

    private fun key(label: String): TextView {
        val view = TextView(this).apply {
            text = label
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(Color.argb(215, 70, 76, 88), dp(9))
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        }
        keyViews[label] = view
        return view
    }

    private fun space(width: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(width, dp(42))
    }

    private fun refreshOverlay() {
        val prefs = getSharedPreferences(ExternalKeyboardAccessibilityService.PREFS, Context.MODE_PRIVATE)
        val answer = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ANALYSIS, "").orEmpty()
        chatView?.text = if (answer.isBlank()) "IA: aguardando análise…" else "IA · $answer"
        val autonomyEnabled = AutonomyCore.isEnabled(this)
        autonomyView?.apply {
            text = if (autonomyEnabled) "PAUSAR IA" else "RETOMAR IA"
            background = rounded(
                if (autonomyEnabled) Color.rgb(150, 75, 38) else Color.rgb(35, 105, 75),
                dp(18)
            )
        }
        keyViews.forEach { (label, view) ->
            val pressed = prefs.getBoolean("pressed_$label", false)
            view.background = rounded(
                if (pressed) Color.argb(245, 25, 28, 35) else Color.argb(215, 70, 76, 88),
                dp(9)
            )
            view.alpha = if (pressed) 0.58f else 1f
        }
    }

    private fun makeDraggable(view: View, layout: WindowManager.LayoutParams) {
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = layout.x
                    startY = layout.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    layout.x = startX + (event.rawX - touchX).toInt()
                    layout.y = startY + (event.rawY - touchY).toInt()
                    runCatching { windowManager.updateViewLayout(view, layout) }
                    true
                }
                else -> true
            }
        }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(refresh)
        runCatching { chatView?.let { windowManager.removeView(it) } }
        runCatching { keyboardView?.let { windowManager.removeView(it) } }
        runCatching { autonomyView?.let { windowManager.removeView(it) } }
        keyboardView = null
        autonomyView = null
        chatView = null
        keyViews.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val PREFS = "overlay_state"
        const val KEY_ANALYSIS = "latest_analysis"
    }
}
