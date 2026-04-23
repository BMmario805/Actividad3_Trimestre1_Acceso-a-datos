package com.example.login.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.login.MainActivity
import com.example.login.R
import com.example.login.databinding.FragmentLeaguesBinding
import com.example.login.ui.MainViewModel
import com.example.login.ui.adapters.LeagueAdapter

class LeaguesFragment : Fragment() {

    private var _binding: FragmentLeaguesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private val leagueAdapter by lazy {
        LeagueAdapter { league ->
            findNavController().navigate(
                R.id.action_leaguesFragment_to_leagueFragment,
                LeagueFragment.bundleFor(league.id)
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLeaguesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().title = getString(R.string.leagues_title)

        binding.recyclerLeagues.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = leagueAdapter
        }

        binding.btnFavorites.setOnClickListener {
            (activity as? MainActivity)?.openFavorites()
        }

        binding.btnLogout.setOnClickListener {
            (activity as? MainActivity)?.logout()
        }

        viewModel.leagues.observe(viewLifecycleOwner) { leagues ->
            leagueAdapter.submitItems(leagues)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
