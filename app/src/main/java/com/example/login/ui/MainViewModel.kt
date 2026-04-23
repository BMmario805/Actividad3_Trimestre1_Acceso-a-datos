package com.example.login.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.example.login.data.FavoriteStore
import com.example.login.data.FootballRepository
import com.example.login.model.League
import com.example.login.model.Team

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FootballRepository(application)
    private val favoriteStore = FavoriteStore(application)

    private val leaguesData = MutableLiveData(repository.getLeagues())
    private val favoriteIdsData = MutableLiveData(emptySet<String>())

    val leagues: LiveData<List<League>> = leaguesData
    val favoriteIds: LiveData<Set<String>> = favoriteIdsData
    val favoriteTeams = MediatorLiveData<List<Team>>().apply {
        val updateFavorites = {
            value = repository.getAllTeams().filter { team ->
                favoriteIdsData.value.orEmpty().contains(team.id)
            }
        }

        addSource(leaguesData) { updateFavorites() }
        addSource(favoriteIdsData) { updateFavorites() }
        updateFavorites()
    }

    fun getLeague(leagueId: String): League? = repository.getLeagueById(leagueId)

    fun refreshFavorites(userId: String?) {
        favoriteIdsData.value = favoriteStore.getFavorites(userId)
    }

    fun toggleFavorite(userId: String?, team: Team): Boolean {
        val updatedFavorites = favoriteStore.toggleFavorite(userId, team.id)
        favoriteIdsData.value = updatedFavorites
        return updatedFavorites.contains(team.id)
    }
}
