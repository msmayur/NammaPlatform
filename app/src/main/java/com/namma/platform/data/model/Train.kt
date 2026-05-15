package com.namma.platform.data.model

data class Train(
    val trainNumber: String,
    val trainName: String,
    val trainNameKannada: String,
    val platform: Int,
    val departureTime: String,
    val coaches: List<Coach>
)
