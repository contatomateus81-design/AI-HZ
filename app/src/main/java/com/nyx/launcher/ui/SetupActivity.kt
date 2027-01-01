package com.nyx.launcher.ui

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nyx.launcher.R
import java.io.File

class SetupActivity : AppCompatActivity() {

    private lateinit var txtSetupStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnStartSetup: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)

        txtSetupStatus = findViewById(R.id.txtSetupStatus)
        progressBar = findViewById(R.id.progressBar)
        btnStartSetup = findViewById(R.id.btnStartSetup)

        btnStartSetup.setOnClickListener {
            simulateSetup()
        }
    }

    private fun simulateSetup() {
        btnStartSetup.isEnabled = false
        txtSetupStatus.text = "Configurando arquivos do jogo..."
        progressBar.progress = 50

        // Simula criação da estrutura de arquivos
        val filesDir = filesDir
        val gtaDir = File(filesDir, "gta/files/SAMP")
        if (!gtaDir.exists()) {
            gtaDir.mkdirs()
        }
        val settingsFile = File(gtaDir, "settings.ini")
        settingsFile.writeText("[settings]\nnickname = NyxPlayer\n")

        progressBar.progress = 100
        txtSetupStatus.text = "Configuração concluída com sucesso!"
        Toast.makeText(this, "Setup finalizado!", Toast.LENGTH_SHORT).show()

        finish()
    }
}
