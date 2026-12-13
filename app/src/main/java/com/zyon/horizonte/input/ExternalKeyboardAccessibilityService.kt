package com.zyon.horizonte.input

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Observa teclas físicas sem bloquear o encaminhamento normal ao app em foco.
 * Não injeta, simula nem reenvia eventos.
 */
class ExternalKeyboardAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        serviceInfo = serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val label = when (event.keyCode) {
            KeyEvent.KEYCODE_W -> "W"
            KeyEvent.KEYCODE_A -> "A"
            KeyEvent.KEYCODE_S -> "S"
            KeyEvent.KEYCODE_D -> "D"
            else -> null
        }
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (event.action == KeyEvent.ACTION_DOWN) {
            prefs.edit()
                .putString(LAST_KEY, KeyLabels.label(event.keyCode))
                .putLong(LAST_EVENT_AT, System.currentTimeMillis())
                .apply()
        }
        if (label != null) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> prefs.edit().putBoolean("pressed_$label", true).apply()
                KeyEvent.ACTION_UP, KeyEvent.ACTION_CANCEL -> prefs.edit().putBoolean("pressed_$label", false).apply()
            }
        }
        return false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    companion object {
        const val PREFS = "keyboard_monitor"
        const val LAST_KEY = "last_key"
        const val LAST_EVENT_AT = "last_event_at"
    }
}

object KeyLabels {
    fun label(code: Int): String = when (code) {
        KeyEvent.KEYCODE_W -> "W · frente"
        KeyEvent.KEYCODE_A -> "A · esquerda"
        KeyEvent.KEYCODE_S -> "S · trás"
        KeyEvent.KEYCODE_D -> "D · direita"
        else -> KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_")
    }
}
