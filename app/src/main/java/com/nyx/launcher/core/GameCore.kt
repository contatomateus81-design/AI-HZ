package com.nyx.launcher.core

import android.content.Context
import android.os.Environment
import android.util.Log
import android.widget.Toast
import java.io.File

class GameCore(private val context: Context) {

    companion object {
        private const val TAG = "GameCore"
    }

    /**
     * Verifica se os arquivos essenciais do GTA SA 2.10 (OBBs principal e patch, e pasta data) existem no dispositivo.
     * Exige rigorosamente a presença do OBB principal e do patch, garantindo integridade completa do ambiente.
     */
    fun isEnvironmentReady(): Boolean {
        val externalFilesDir = context.getExternalFilesDir(null) ?: return false
        val gameDir = File(externalFilesDir, "game")
        val dataDir = File(gameDir, "data/com.rockstargames.gtasa")
        val obbDir = File(gameDir, "obb")
        
        val mainObb = File(obbDir, "main.8.com.rockstargames.gtasa.obb")
        val patchObb = File(obbDir, "patch.8.com.rockstargames.gtasa.obb")

        val rockstarObbDir = File(Environment.getExternalStorageDirectory(), "Android/obb/com.rockstargames.gtasa")
        val standardMainObb = File(rockstarObbDir, "main.8.com.rockstargames.gtasa.obb")
        val standardPatchObb = File(rockstarObbDir, "patch.8.com.rockstargames.gtasa.obb")

        val hasMain = mainObb.exists() || standardMainObb.exists()
        val hasPatch = patchObb.exists() || standardPatchObb.exists()

        // Ambiente considerado pronto somente se a data do jogo e ambos os OBBs (principal e patch) estiverem presentes
        val isReady = dataDir.exists() && hasMain && hasPatch
        
        Log.d(TAG, "isEnvironmentReady: $isReady (dataDir=${dataDir.exists()}, hasMain=$hasMain, hasPatch=$hasPatch)")
        return isReady
    }

    fun launchGame(nickname: String, ip: String, port: String) {
        try {
            Log.d(TAG, "Iniciando processo do SA-MP com Nick: $nickname, IP: $ip, Porta: $port")
            
            val externalFilesDir = context.getExternalFilesDir(null)
            if (externalFilesDir != null) {
                val sampCfg = File(externalFilesDir, "game/samp.cfg")
                sampCfg.parentFile?.mkdirs()
                sampCfg.writeText("player name = $nickname\naddress = $ip\nport = $port\n")
            }

            Toast.makeText(context, "Iniciando SA-MP em $ip:$port...", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao iniciar o jogo: ${e.message}")
            Toast.makeText(context, "Erro ao iniciar o jogo: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
