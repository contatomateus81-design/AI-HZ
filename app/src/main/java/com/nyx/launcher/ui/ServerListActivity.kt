package com.nyx.launcher.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nyx.launcher.R

class ServerListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_server_list)

        recyclerView = findViewById(R.id.recyclerServers)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val servers = listOf(
            Server("Nyx Roleplay [PT/BR]", "127.0.0.1:7777", "120/500"),
            Server("Nyx Deathmatch Arena", "127.0.0.1:7778", "45/100")
        )

        recyclerView.adapter = ServerAdapter(servers)
    }
}

data class Server(val name: String, val ip: String, val players: String)

class ServerAdapter(private val servers: List<Server>) : RecyclerView.Adapter<ServerAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtServerName)
        val txtIp: TextView = view.findViewById(R.id.txtServerIp)
        val txtPlayers: TextView = view.findViewById(R.id.txtServerPlayers)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_server, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val server = servers[position]
        holder.txtName.text = server.name
        holder.txtIp.text = server.ip
        holder.txtPlayers.text = server.players
    }

    override fun getItemCount() = servers.size
}
