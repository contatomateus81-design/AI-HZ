package com.zyon.horizonte

import android.content.Context
import android.content.Intent

/**
 * Controla o modo de análise autônoma do AI-HZ.
 *
 * Este núcleo coordena observação e análise visual. Ele não envia entradas
 * ao jogo, não injeta teclas e não executa toques.
 */
object AutonomyCore {
    const val PREFS = "autonomy_state"
    const val KEY_ENABLED = "analysis_enabled"
    const val ACTION_MODE_CHANGED = "com.zyon.horizonte.AUTONOMY_MODE_CHANGED"
    const val EXTRA_ENABLED = "autonomy_enabled"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()

        context.sendBroadcast(
            Intent(ACTION_MODE_CHANGED)
                .setPackage(context.packageName)
                .putExtra(EXTRA_ENABLED, enabled)
        )
    }
}
