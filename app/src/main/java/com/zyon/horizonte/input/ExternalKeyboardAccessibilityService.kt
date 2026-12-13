package com.zyon.horizonte.input

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Diagnostica teclas físicas sem consumir nem reinjetar eventos.
 * O jogo em primeiro plano recebe a entrada normalmente, se oferecer suporte
 * a teclado externo. Nenhum comando é gerado automaticamente.
 */
class ExternalKeyboardAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        serviceInfo = serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(MONITOR_ENABLED, true)) return false

        val key = keyName(event.keyCode) ?: return false
        if (event.action == KeyEvent.ACTION_DOWN) {
            prefs.edit()
                .putString(LAST_KEY, KeyLabels.label(event.keyCode))
                .putLong(LAST_EVENT_AT, System.currentTimeMillis())
                .putString(KEYBOARD_NAME, event.device?.name ?: "Teclado físico")
                .apply()
        }
        when (event.action) {
            KeyEvent.ACTION_DOWN -> prefs.edit().putBoolean("pressed_$key", true).apply()
            KeyEvent.ACTION_UP -> prefs.edit().putBoolean("pressed_$key", false).apply()
            KeyEvent.ACTION_CANCEL -> prefs.edit().putBoolean("pressed_$key", false).apply()
        }

        // Crucial: false deixa o Android encaminhar a tecla ao app em primeiro plano.
        return false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() {
        clearPressedKeys()
    }

    override fun onDestroy() {
        clearPressedKeys()
        super.onDestroy()
    }

    private fun clearPressedKeys() {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().apply {
            listOf("W", "A", "S", "D", "UP", "DOWN", "LEFT", "RIGHT", "SPACE").forEach {
                putBoolean("pressed_$it", false)
            }
        }.apply()
    }

    private fun keyName(code: Int): String? = when (code) {
        KeyEvent.KEYCODE_W -> "W"
        KeyEvent.KEYCODE_A -> "A"
        KeyEvent.KEYCODE_S -> "S"
        KeyEvent.KEYCODE_D -> "D"
        KeyEvent.KEYCODE_DPAD_UP -> "UP"
        KeyEvent.KEYCODE_DPAD_DOWN -> "DOWN"
        KeyEvent.KEYCODE_DPAD_LEFT -> "LEFT"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "RIGHT"
        KeyEvent.KEYCODE_SPACE -> "SPACE"
        else -> null
    }

    companion object {
        const val PREFS = "keyboard_monitor"
        const val LAST_KEY = "last_key"
        const val LAST_EVENT_AT = "last_event_at"
        const val KEYBOARD_NAME = "keyboard_name"
        const val MONITOR_ENABLED = "monitor_enabled"
    }
}

object KeyLabels {
    fun label(code: Int): String = when (code) {
        KeyEvent.KEYCODE_W -> "W · frente"
        KeyEvent.KEYCODE_A -> "A · esquerda"
        KeyEvent.KEYCODE_S -> "S · trás"
        KeyEvent.KEYCODE_D -> "D · direita"
        KeyEvent.KEYCODE_DPAD_UP -> "↑ · cima"
        KeyEvent.KEYCODE_DPAD_DOWN -> "↓ · baixo"
        KeyEvent.KEYCODE_DPAD_LEFT -> "← · esquerda"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "→ · direita"
        KeyEvent.KEYCODE_SPACE -> "ESPAÇO"
        else -> KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_")
    }
}
