package com.nyx.launcher.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nyx.launcher.R
import com.nyx.launcher.core.ModCore

class ModsActivity : AppCompatActivity() {

    private lateinit var lvMods: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mods)

        lvMods = findViewById(R.id.lvMods)

        val modsList = ModCore.getInstalledMods(this)
        val adapterItems = modsList.map { "${it.name} (${it.type}) - ${if (it.isEnabled) "Ativo" else "Inativo"}" }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, adapterItems)
        lvMods.adapter = adapter

        lvMods.setOnItemClickListener { _, _, position, _ ->
            val mod = modsList[position]
            val success = ModCore.toggleMod(mod)
            if (success) {
                Toast.makeText(this, "Mod ${mod.name} alterado!", Toast.LENGTH_SHORT).show()
                recreate()
            } else {
                Toast.makeText(this, "Erro ao alterar Mod ${mod.name}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
