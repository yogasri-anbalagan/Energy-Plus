package com.example.myenergyplus

data class EnergyHistory(
    val date: String = "",
    val energy: Float = 0f,
    val bill: Float = 0f
)