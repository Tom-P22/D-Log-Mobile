package com.duoc.d_log_mobile.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

enum class CiudadPronostico(val nombre: String, val latitud: Double, val longitud: Double) {
    SANTIAGO("Santiago", -33.45, -70.67),
    VALPARAISO("Valparaíso", -33.05, -71.62),
    CONCEPCION("Concepción", -36.83, -73.05),
    TEMUCO("Temuco", -38.74, -72.60),
    PUERTO_MONTT("Puerto Montt", -41.47, -72.94)
}

data class DiaPronostico(
    val fecha: String,
    val temperaturaMaxima: Int?,
    val probabilidadPrecipitacion: Int?,
    val vientoMaximo: Int?
)

object PronosticoRepository {
    suspend fun obtener(ciudad: CiudadPronostico): List<DiaPronostico> =
        withContext(Dispatchers.IO) {
            val variables = "temperature_2m_max,precipitation_probability_max,wind_speed_10m_max"
            val url = URI.create(
                "https://api.open-meteo.com/v1/forecast?latitude=${ciudad.latitud}" +
                    "&longitude=${ciudad.longitud}&daily=$variables" +
                    "&timezone=America%2FSantiago&forecast_days=3"
            ).toURL()
            val conexion = url.openConnection() as HttpURLConnection
            try {
                conexion.connectTimeout = 8_000
                conexion.readTimeout = 8_000
                conexion.setRequestProperty("Accept", "application/json")
                if (conexion.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("Open-Meteo devolvió HTTP ${conexion.responseCode}")
                }

                val respuesta = conexion.inputStream.bufferedReader().use { it.readText() }
                val diario = JSONObject(respuesta).getJSONObject("daily")
                val fechas = diario.getJSONArray("time")
                val temperaturas = diario.getJSONArray("temperature_2m_max")
                val precipitaciones = diario.getJSONArray("precipitation_probability_max")
                val vientos = diario.getJSONArray("wind_speed_10m_max")
                if (fechas.length() == 0) throw IOException("Pronóstico sin fechas")

                List(fechas.length()) { indice ->
                    DiaPronostico(
                        fecha = fechas.getString(indice),
                        temperaturaMaxima = temperaturas.optDouble(indice).takeIf { it.isFinite() }
                            ?.let { kotlin.math.round(it).toInt() },
                        probabilidadPrecipitacion = precipitaciones.optDouble(indice).takeIf { it.isFinite() }
                            ?.let { kotlin.math.round(it).toInt() },
                        vientoMaximo = vientos.optDouble(indice).takeIf { it.isFinite() }
                            ?.let { kotlin.math.round(it).toInt() }
                    )
                }
            } finally {
                conexion.disconnect()
            }
        }
}
