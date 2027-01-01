package com.nyx.launcher.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.nyx.launcher.core.DataCore
import com.nyx.launcher.core.GameCore
import com.nyx.launcher.databinding.ActivityServerListBinding

class ServerListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServerListBinding
    private lateinit var dataCore: DataCore
    private lateinit var gameCore: GameCore
    private val serverList = mutableListOf<ServerItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServerListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dataCore = DataCore(this)
        gameCore = GameCore(this)

        loadServers()
        setupServerList()
    }

    private fun loadServers() {
        serverList.clear()
        serverList.add(ServerItem("Nyx Roleplay [PT/BR]", "127.0.0.1", 7777, "150/500"))
        serverList.add(ServerItem("Nyx DM / Stunt Arena", "127.0.0.1", 7778, "85/200"))
        
        val saved = dataCore.getPreference("saved_servers", "")
        if (saved.isNotEmpty()) {
            saved.split(";").forEach { item ->
                val parts = item.split("|")
                if (parts.size >= 3) {
                    serverList.add(ServerItem(parts[2], parts[0], parts[1].toIntOrNull() ?: 7777, "0/100"))
                }
            }
        }
    }

    private fun setupServerList() {
        binding.rvServers.layoutManager = LinearLayoutManager(this)
        
        val adapter = ServerAdapter(
            context = this,
            servers = serverList,
            onServerClick = { server ->
                Toast.makeText(this, "Selecionado: ${server.name}", Toast.LENGTH_SHORT).show()
            },
            onConnectClick = { server ->
                val nickname = dataCore.getSavedNickname()
                if (nickname.isEmpty()) {
                    Toast.makeText(this, "Defina um Nickname na tela principal primeiro!", Toast.LENGTH_SHORT).show()
                    return@ServerAdapter
                }
                Toast.makeText(this, "Conectando a ${server.name} (${server.ip}:${server.port})...", Toast.LENGTH_LONG).show()
                gameCore.launchGame(nickname, server.ip, server.port.toString())
            }
        )
        
        binding.rvServers.adapter = adapter

        binding.btnAddServer.setOnClickListener {
            val ip = binding.etServerIp.text.toString().trim()
            val portStr = binding.etServerPort.text.toString().trim()
            val port = portStr.toIntOrNull() ?: 7777

            if (ip.isNotEmpty()) {
                val newServer = ServerItem("Servidor Favorito", ip, port, "0/100")
                serverList.add(newServer)
                adapter.notifyItemInserted(serverList.size - 1)
                
                val currentSaved = dataCore.getPreference("saved_servers", "")
                val updated = if (currentSaved.isEmpty()) "$ip|$port|Servidor Favorito" else "$currentSaved;$ip|$port|Servidor Favorito"
                dataCore.savePreference("saved_servers", updated)

                Toast.makeText(this, "Servidor $ip:$port adicionado e salvo!", Toast.LENGTH_SHORT).show()
                binding.etServerIp.text?.clear()
                binding.etServerPort.text?.clear()
            } else {
                Toast.makeText(this, "Digite um IP válido para o servidor", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
