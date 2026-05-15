package com.namma.platform.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.namma.platform.data.model.Station

class StationRepository(private val context: Context) {

    // Parse JSON from assets and return list of stations
    fun getAllStations(): List<Station> {
        return try {
            val json = context.assets.open("stations_data.json")
                .bufferedReader().use { it.readText() }

            val root = Gson().fromJson(json, JsonObject::class.java)
            val stationsArray = root.getAsJsonArray("stations")

            val type = object : TypeToken<List<Station>>() {}.type
            Gson().fromJson(stationsArray, type)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // Return just 3 trains for a station
    fun getTrainsForStation(stationCode: String): List<com.namma.platform.data.model.Train> {
        val station = getAllStations().find { it.stationCode == stationCode }
        return station?.trains?.take(3) ?: emptyList()
    }
}
