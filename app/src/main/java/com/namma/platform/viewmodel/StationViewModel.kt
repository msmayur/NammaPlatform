package com.namma.platform.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.namma.platform.data.model.Station
import com.namma.platform.data.model.Train
import com.namma.platform.data.repository.StationRepository

class StationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StationRepository(application)

    private val _stations = MutableLiveData<List<Station>>()
    val stations: LiveData<List<Station>> = _stations

    private val _trains = MutableLiveData<List<Train>>()
    val trains: LiveData<List<Train>> = _trains

    private val _selectedStation = MutableLiveData<Station?>()
    val selectedStation: LiveData<Station?> = _selectedStation

    init {
        loadStations()
    }

    private fun loadStations() {
        _stations.value = repository.getAllStations()
    }

    fun selectStation(station: Station) {
        _selectedStation.value = station
        _trains.value = station.trains.take(3)
    }

    fun getStationByCode(code: String): Station? {
        return _stations.value?.find { it.stationCode == code }
    }
}
