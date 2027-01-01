package com.nyx.launcher.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nyx.launcher.R
import com.nyx.launcher.core.DataCore

class SettingsActivity : AppCompatActivity() {

    private lateinit var etResolution: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        etResolution = findViewById(R.id.etResolution)
        btnSave = findViewById(R.id.btnSaveSettings)

        val resolutionPref = DataCore.getPreference(this, "pref_resolution", "100")
        etResolution.setText(resolutionPref)

        btnSave.setOnClickListener {
            val resolution = etResolution.text.toString().trim()
            if (resolution.isNotEmpty()) {
                DataCore.savePreference(this, "pref_resolution", resolution)
                Toast.makeText(this, "Configurações salvas com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Insira um valor válido para a resolução.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
