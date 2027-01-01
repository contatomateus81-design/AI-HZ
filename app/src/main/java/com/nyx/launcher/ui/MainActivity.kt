package com.nyx.launcher.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.nyx.launcher.R
import com.nyx.launcher.core.DataCore
import com.nyx.launcher.core.GameCore

class MainActivity : AppCompatActivity() {

    private lateinit var btnPlay: Button
    private lateinit var btnServers: Button
    private lateinit var btnMods: Button
    private lateinit var btnSettings: Button
    private lateinit var txtStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        DataCore.init(this)

        btnPlay = findViewById(R.id.btnPlay)
        btnServers = findViewById(R.id.btnServers)
        btnMods = findViewById(R.id.btnMods)
        btnSettings = findViewById(R.id.btnSettings)
        txtStatus = findViewById(R.id.txtStatus)

        updateStatus()

        btnPlay.setOnClickListener {
            if (!GameCore.isGameInstalled(this)) {
                startActivity(Intent(this, SetupActivity::class.java))
            } else {
                GameCore.startGame(this)
            }
        }

        btnServers.setOnClickListener {
            startActivity(Intent(this, ServerListActivity::class.java))
        }

        btnMods.setOnClickListener {
            startActivity(Intent(this, ModsActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        if (GameCore.isGameInstalled(this)) {
            txtStatus.text = getString(R.string.status_ready)
            btnPlay.text = getString(R.string.btn_play)
        } else {
            txtStatus.text = getString(R.string.status_not_installed)
            btnPlay.text = getString(R.string.btn_setup)
        }
    }
}
