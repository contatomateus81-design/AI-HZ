package com.nyx.launcher.core

import android.content.Context
import android.content.SharedPreferences
import java.io.File

class DataCore(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("nyx_prefs", Context.MODE_PRIVATE)

    fun saveNickname(nickname: String) {
        prefs.edit().putString("nickname", nickname).apply()
    }

    fun getSavedNickname(): String {
        return prefs.getString("nickname", "") ?: ""
    }

    fun savePreference(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getPreference(key: String, defaultValue: String): String {
        return prefs.getString(key, defaultValue) ?: defaultValue
    }

    companion object {
        /**
         * Inicializa o ambiente e garante individualmente a criação de todas as subpastas essenciais,
         * mesmo se a pasta principal 'Nyx' já existir.
         */
        fun initializeEnvironment(context: Context) {
            val nyxDir = context.getExternalFilesDir(null)?.let { File(it, "Nyx") }
            if (nyxDir != null) {
                if (!nyxDir.exists()) {
                    nyxDir.mkdirs()
                }
                File(nyxDir, "mods").mkdirs()
                File(nyxDir, "cleo").mkdirs()
                File(nyxDir, "monetloader").mkdirs()
            }
        }

        fun savePreference(context: Context, key: String, value: String) {
            DataCore(context).savePreference(key, value)
        }

        fun getPreference(context: Context, key: String, defaultValue: String): String {
            return DataCore(context).getPreference(key, defaultValue)
        }
    }
}
