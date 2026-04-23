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
import com.example.login.databinding.FragmentFavoritesBinding
import com.example.login.ui.MainViewModel
import com.example.login.ui.adapters.TeamAdapter
import com.google.android.material.snackbar.Snackbar

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private val teamAdapter by lazy {
        TeamAdapter(showLeagueName = true) { team ->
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
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().title = getString(R.string.favorites_title)

        binding.recyclerFavorites.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = teamAdapter
        }

        viewModel.favoriteTeams.observe(viewLifecycleOwner) { teams ->
            binding.tvEmptyFavorites.visibility = if (teams.isEmpty()) View.VISIBLE else View.GONE
            teamAdapter.submitItems(teams, teams.map { it.id }.toSet())
        }
    }

    private fun showFeedback(messageRes: Int) {
        Snackbar.make(binding.root, messageRes, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
