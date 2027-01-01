package com.nyx.launcher.core

import android.content.Context
import java.io.File

object ModCore {
    fun getInstalledMods(context: Context): List<String> {
        val modsDir = File(context.filesDir, "mods")
        if (!modsDir.exists()) modsDir.mkdirs()
        return modsDir.listFiles()?.map { it.name } ?: emptyList()
    }
}
