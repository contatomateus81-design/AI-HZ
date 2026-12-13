package com.zyon.horizonte.input

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Observa teclas físicas quando o Android encaminha eventos ao serviço.
 * Retornar false é essencial: o evento continua seu caminho normal até o app em foco.
 * Este serviço não injeta, simula nem reenvia eventos de teclado.
 */
class ExternalKeyboardAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        serviceInfo = serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(LAST_KEY, KeyLabels.label(event.keyCode))
                .putLong(LAST_EVENT_AT, System.currentTimeMillis())
                .apply()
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
