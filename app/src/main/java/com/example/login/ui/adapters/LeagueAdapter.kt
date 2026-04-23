package com.example.login.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.login.databinding.ItemLeagueBinding
import com.example.login.model.League

class LeagueAdapter(
    private val onLeagueSelected: (League) -> Unit
) : RecyclerView.Adapter<LeagueAdapter.LeagueViewHolder>() {

    private val items = mutableListOf<League>()

    fun submitItems(leagues: List<League>) {
        items.clear()
        items.addAll(leagues)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeagueViewHolder {
        val binding = ItemLeagueBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LeagueViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LeagueViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class LeagueViewHolder(
        private val binding: ItemLeagueBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(league: League) {
            binding.tvLeagueName.text = league.name
            binding.root.setOnClickListener { onLeagueSelected(league) }
        }
    }
}
