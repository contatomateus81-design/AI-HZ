package com.nyx.launcher.core

import android.content.Context
import android.util.Log
import java.io.File

class ModCore(private val context: Context) {

    companion object {
        private const val TAG = "ModCore"
    }

    /**
     * Retorna a lista de mods instalados (CLEO, MonetLoader, AML) no diretório de dados do jogo.
     */
    fun getInstalledMods(): List<File> {
        val externalFilesDir = context.getExternalFilesDir(null) ?: return emptyList()
        val modDir = File(externalFilesDir, "game/mods")
        if (!modDir.exists()) {
            modDir.mkdirs()
        }
        return modDir.listFiles()?.toList() ?: emptyList()
    }

    fun toggleMod(modFile: File, enable: Boolean): Boolean {
        return try {
            val newName = if (enable) {
                modFile.name.removeSuffix(".disabled")
            } else {
                if (!modFile.name.endsWith(".disabled")) "${modFile.name}.disabled" else modFile.name
            }
            val targetFile = File(modFile.parentFile, newName)
            val success = modFile.renameTo(targetFile)
            Log.d(TAG, "Mod ${modFile.name} alterado para $newName: $success")
            success
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao alternar mod: ${e.message}")
            false
        }
    }
}
