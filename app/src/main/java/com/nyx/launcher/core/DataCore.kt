package com.nyx.launcher.core

import android.content.Context
import android.content.SharedPreferences

object DataCore {
    private const val PREF_NAME = "nyx_prefs"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getString(key: String, defaultVal: String = ""): String {
        return prefs.getString(key, defaultVal) ?: defaultVal
    }

    fun setString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getInt(key: String, defaultVal: Int = 0): Int {
        return prefs.getInt(key, defaultVal)
    }

    fun setInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }
}
