package com.example.login.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.login.R
import com.example.login.databinding.ItemTeamBinding
import com.example.login.model.Team

class TeamAdapter(
    private val showLeagueName: Boolean,
    private val onFavoriteClicked: (Team) -> Unit
) : RecyclerView.Adapter<TeamAdapter.TeamViewHolder>() {

    private val items = mutableListOf<Team>()
    private var favoriteIds = emptySet<String>()

    fun submitItems(teams: List<Team>, favorites: Set<String>) {
        items.clear()
        items.addAll(teams)
        favoriteIds = favorites
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeamViewHolder {
        val binding = ItemTeamBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TeamViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TeamViewHolder, position: Int) {
        holder.bind(items[position], favoriteIds.contains(items[position].id))
    }

    override fun getItemCount(): Int = items.size

    inner class TeamViewHolder(
        private val binding: ItemTeamBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(team: Team, isFavorite: Boolean) {
            binding.tvTeamName.text = team.name
            binding.tvLeagueName.isVisible = showLeagueName
            binding.tvLeagueName.text = team.leagueName
            binding.btnFavorite.text = binding.root.context.getString(
                if (isFavorite) R.string.favorite_remove else R.string.favorite_add
            )
            binding.ivTeamLogo.contentDescription = binding.root.context.getString(
                R.string.team_logo_description,
                team.name
            )
            binding.btnFavorite.setOnClickListener { onFavoriteClicked(team) }

            Glide.with(binding.ivTeamLogo)
                .load(team.imageUrl)
                .centerCrop()
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(binding.ivTeamLogo)
        }
    }
}
