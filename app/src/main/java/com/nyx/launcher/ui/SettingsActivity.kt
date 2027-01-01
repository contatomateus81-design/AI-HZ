package com.nyx.launcher.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nyx.launcher.R
import com.nyx.launcher.core.DataCore

class SettingsActivity : AppCompatActivity() {

    private lateinit var edtNickname: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        edtNickname = findViewById(R.id.edtNickname)
        btnSave = findViewById(R.id.btnSave)

        val currentNickname = DataCore.getString("nickname", "NyxPlayer")
        edtNickname.setText(currentNickname)

        btnSave.setOnClickListener {
            val nick = edtNickname.text.toString().trim()
            if (nick.isNotEmpty()) {
                DataCore.setString("nickname", nick)
                Toast.makeText(this, "Configurações salvas!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Insira um nickname válido.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
