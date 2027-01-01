package com.nyx.launcher.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.io.File

object GameCore {

    fun isGameInstalled(context: Context): Boolean {
        val filesDir = context.filesDir
        val gtaDir = File(filesDir, "gta")
        val saFiles = File(gtaDir, "files")
        val sampConfig = File(saFiles, "SAMP/settings.ini")
        return saFiles.exists() && sampConfig.exists()
    }

    fun startGame(context: Context) {
        Toast.makeText(context, "Iniciando SA-MP...", Toast.LENGTH_SHORT).show()
        try {
            val intent = context.packageManager.getLaunchIntentForPackage("com.rockstargames.gtasa")
            if (intent != null) {
                context.startActivity(intent)
            } else {
                Toast.makeText(context, "GTA SA não encontrado no dispositivo.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Erro ao iniciar o jogo: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
