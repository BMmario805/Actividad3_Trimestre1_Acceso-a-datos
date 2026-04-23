package com.example.login.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.login.MainActivity
import com.example.login.R
import com.example.login.databinding.FragmentLeagueBinding
import com.example.login.model.League
import com.example.login.ui.MainViewModel
import com.example.login.ui.adapters.TeamAdapter
import com.google.android.material.snackbar.Snackbar

class LeagueFragment : Fragment() {

    private var _binding: FragmentLeagueBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private val teamAdapter by lazy {
        TeamAdapter(showLeagueName = false) { team ->
            val isFavorite = viewModel.toggleFavorite(
                (activity as? MainActivity)?.currentUserId(),
                team
            )
            showFeedback(
                if (isFavorite) R.string.favorite_added else R.string.favorite_removed
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLeagueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerTeams.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = teamAdapter
        }

        val leagueId = requireArguments().getString(ARG_LEAGUE_ID).orEmpty()
        val league = viewModel.getLeague(leagueId)
        updateLeague(league)

        viewModel.favoriteIds.observe(viewLifecycleOwner) { favoriteIds ->
            league?.let {
                teamAdapter.submitItems(it.teams, favoriteIds)
            }
        }
    }

    private fun updateLeague(league: League?) {
        if (league == null) {
            binding.tvEmptyTeams.visibility = View.VISIBLE
            binding.tvEmptyTeams.text = getString(R.string.league_not_found)
            teamAdapter.submitItems(emptyList(), emptySet())
            requireActivity().title = getString(R.string.league_title)
            return
        }

        requireActivity().title = league.name
        val hasTeams = league.teams.isNotEmpty()
        binding.tvEmptyTeams.visibility = if (hasTeams) View.GONE else View.VISIBLE
        binding.tvEmptyTeams.text = getString(R.string.teams_empty)
        teamAdapter.submitItems(league.teams, viewModel.favoriteIds.value.orEmpty())
    }

    private fun showFeedback(messageRes: Int) {
        Snackbar.make(binding.root, messageRes, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_LEAGUE_ID = "leagueId"

        fun bundleFor(leagueId: String): Bundle {
            return Bundle().apply {
                putString(ARG_LEAGUE_ID, leagueId)
            }
        }
    }
}
