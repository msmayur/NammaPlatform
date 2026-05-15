package com.namma.platform.data.model

data class Station(
    val stationCode: String,
    val stationName: String,
    val stationNameKannada: String,
    val trains: List<Train>
)
