package com.example.login.data

import android.content.Context

class FavoriteStore(context: Context) {

    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun getFavorites(userId: String?): Set<String> {
        return preferences.getStringSet(buildKey(userId), emptySet()).orEmpty().toSet()
    }

    fun toggleFavorite(userId: String?, teamId: String): Set<String> {
        val updatedFavorites = getFavorites(userId).toMutableSet()
        if (!updatedFavorites.add(teamId)) {
            updatedFavorites.remove(teamId)
        }

        preferences.edit()
            .putStringSet(buildKey(userId), HashSet(updatedFavorites))
            .apply()

        return updatedFavorites
    }

    private fun buildKey(userId: String?): String {
        return "$KEY_PREFIX${userId ?: GUEST_USER}"
    }

    private companion object {
        const val PREFERENCES_NAME = "favorite_teams"
        const val KEY_PREFIX = "favorites_"
        const val GUEST_USER = "guest"
    }
}
