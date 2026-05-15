package com.namma.platform.data.model

data class Coach(
    val type: String,      // "ENGINE", "GENERAL", "LADIES", "SLEEPER", "AC"
    val label: String,     // "GEN", "S1", "B1", etc.
    val labelKannada: String
)
