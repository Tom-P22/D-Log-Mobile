package com.duoc.d_log_mobile.remote

import com.google.gson.annotations.SerializedName

// Forma del JSON de Open-Meteo. Gson puede dejar nulos, por eso los campos lo admiten.
data class PronosticoResponse(
    val daily: PronosticoDiarioResponse?
)

data class PronosticoDiarioResponse(
    val time: List<String>?,
    @SerializedName("temperature_2m_max") val temperaturaMaxima: List<Double?>?,
    @SerializedName("precipitation_probability_max") val probabilidadPrecipitacion: List<Double?>?,
    @SerializedName("wind_speed_10m_max") val vientoMaximo: List<Double?>?
)
