package com.nyx.launcher.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nyx.launcher.R

data class ServerItem(
    val name: String,
    val ip: String,
    val port: Int,
    val players: String
)

class ServerAdapter(
    private val context: Context,
    private val servers: MutableList<ServerItem>,
    private val onServerClick: (ServerItem) -> Unit,
    private val onConnectClick: (ServerItem) -> Unit
) : RecyclerView.Adapter<ServerAdapter.ServerViewHolder>() {

    class ServerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvServerName: TextView = view.findViewById(R.id.tvServerName)
        val tvServerAddress: TextView = view.findViewById(R.id.tvServerAddress)
        val tvServerPlayers: TextView = view.findViewById(R.id.tvServerPlayers)
        val btnConnect: Button = view.findViewById(R.id.btnConnect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServerViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_server, parent, false)
        return ServerViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServerViewHolder, position: Int) {
        val server = servers[position]
        holder.tvServerName.text = server.name
        holder.tvServerAddress.text = "${server.ip}:${server.port}"
        
        // Se houver textView de players no layout no futuro ou item auxiliar
        try {
            holder.tvServerPlayers.text = server.players
        } catch (_: Exception) {}

        holder.itemView.setOnClickListener {
            onServerClick(server)
        }

        holder.btnConnect.setOnClickListener {
            onConnectClick(server)
        }
    }

    override fun getItemCount() = servers.size
}
