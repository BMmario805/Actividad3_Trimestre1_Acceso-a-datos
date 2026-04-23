package com.example.login.data

import android.content.Context
import com.example.login.R
import com.example.login.model.League
import com.example.login.model.Team
import org.json.JSONObject

class FootballRepository(private val context: Context) {

    private val cachedLeagues: List<League> by lazy { loadLeagues() }

    fun getLeagues(): List<League> = cachedLeagues

    fun getLeagueById(leagueId: String): League? = cachedLeagues.firstOrNull { it.id == leagueId }

    fun getAllTeams(): List<Team> = cachedLeagues.flatMap { it.teams }

    private fun loadLeagues(): List<League> {
        val rawJson = context.resources.openRawResource(R.raw.leagues).bufferedReader().use {
            it.readText()
        }
        val leaguesArray = JSONObject(rawJson).getJSONArray("leagues")

        return buildList {
            for (leagueIndex in 0 until leaguesArray.length()) {
                val leagueJson = leaguesArray.getJSONObject(leagueIndex)
                val leagueId = leagueJson.getString("id")
                val leagueName = leagueJson.getString("name")
                val teamsArray = leagueJson.getJSONArray("teams")

                val teams = buildList {
                    for (teamIndex in 0 until teamsArray.length()) {
                        val teamJson = teamsArray.getJSONObject(teamIndex)
                        add(
                            Team(
                                id = teamJson.getString("id"),
                                name = teamJson.getString("name"),
                                imageUrl = teamJson.getString("imageUrl"),
                                leagueId = leagueId,
                                leagueName = leagueName
                            )
                        )
                    }
                }

                add(League(id = leagueId, name = leagueName, teams = teams))
            }
        }
    }
}
