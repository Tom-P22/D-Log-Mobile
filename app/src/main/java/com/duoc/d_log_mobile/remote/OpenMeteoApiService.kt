package com.duoc.d_log_mobile.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApiService {
    // GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&daily=..
    @GET("v1/forecast")
    suspend fun obtenerPronostico(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("daily") variables: String = "temperature_2m_max,precipitation_probability_max,wind_speed_10m_max",
        @Query("timezone") zonaHoraria: String = "America/Santiago",
        @Query("forecast_days") dias: Int = 3
    ): PronosticoResponse
}
