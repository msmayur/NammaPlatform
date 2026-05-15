package com.namma.platform.data

import android.content.Context
import androidx.core.content.edit

class FavouritesManager(context: Context) {

    private val prefs = context.getSharedPreferences("namma_favourites", Context.MODE_PRIVATE)

    fun addFavourite(stationCode: String) {
        val current = getFavourites().toMutableSet()
        current.add(stationCode)
        prefs.edit { putStringSet("favourites", current) }
    }

    fun removeFavourite(stationCode: String) {
        val current = getFavourites().toMutableSet()
        current.remove(stationCode)
        prefs.edit { putStringSet("favourites", current) }
    }

    fun isFavourite(stationCode: String): Boolean {
        return getFavourites().contains(stationCode)
    }

    fun getFavourites(): Set<String> {
        return prefs.getStringSet("favourites", emptySet()) ?: emptySet()
    }

    fun saveLastStation(stationCode: String) {
        prefs.edit { putString("last_station", stationCode) }
    }

    fun getLastStation(): String? {
        return prefs.getString("last_station", null)
    }
}
