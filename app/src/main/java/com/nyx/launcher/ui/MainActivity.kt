package com.nyx.launcher.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nyx.launcher.R
import com.nyx.launcher.core.DataCore
import com.nyx.launcher.core.GameCore

class MainActivity : AppCompatActivity() {

    private lateinit var dataCore: DataCore
    private lateinit var gameCore: GameCore

    private lateinit var etPlayerNickname: EditText
    private lateinit var btnLaunchGame: Button
    private lateinit var btnServerList: Button
    private lateinit var btnModManager: Button
    private lateinit var btnSettings: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dataCore = DataCore(this)
        gameCore = GameCore(this)

        initViews()
        setupListeners()
        loadPreferences()
    }

    private fun initViews() {
        etPlayerNickname = findViewById(R.id.etPlayerNickname)
        btnLaunchGame = findViewById(R.id.btnLaunchGame)
        btnServerList = findViewById(R.id.btnServerList)
        btnModManager = findViewById(R.id.btnModManager)
        btnSettings = findViewById(R.id.btnSettings)
    }

    private fun setupListeners() {
        btnLaunchGame.setOnClickListener {
            val nickname = etPlayerNickname.text.toString().trim()
            if (nickname.isEmpty()) {
                etPlayerNickname.error = "Digite um nickname válido"
                Toast.makeText(this, "Por favor, insira seu Nickname!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dataCore.saveNickname(nickname)

            if (!gameCore.isEnvironmentReady()) {
                Toast.makeText(this, "Ambiente do jogo não preparado!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, SetupActivity::class.java))
                return@setOnClickListener
            }

            Toast.makeText(this, "Iniciando Nyx Launcher (SAMP)...", Toast.LENGTH_SHORT).show()
            gameCore.launchGame(nickname, "127.0.0.1", "7777")
        }

        btnServerList.setOnClickListener {
            startActivity(Intent(this, ServerListActivity::class.java))
        }

        btnModManager.setOnClickListener {
            startActivity(Intent(this, ModsActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun loadPreferences() {
        val savedNickname = dataCore.getSavedNickname()
        if (savedNickname.isNotEmpty()) {
            etPlayerNickname.setText(savedNickname)
        }
    }
}
