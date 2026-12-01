package com.duoc.d_log_mobile.repository

import com.duoc.d_log_mobile.model.CiudadPronostico
import com.duoc.d_log_mobile.model.DiaPronostico
import com.duoc.d_log_mobile.remote.OpenMeteoApiService
import com.duoc.d_log_mobile.remote.RetrofitInstance
import java.io.IOException
import kotlin.math.round

// El servicio se recibe por parámetro para poder reemplazarlo por un mock en las pruebas.
class PronosticoRepository(
    private val api: OpenMeteoApiService = RetrofitInstance.openMeteo
) {
    suspend fun obtener(ciudad: CiudadPronostico): List<DiaPronostico> {
        val diario = api.obtenerPronostico(ciudad.latitud, ciudad.longitud).daily
        val fechas = diario?.time.orEmpty()
        if (fechas.isEmpty()) throw IOException("Pronóstico sin fechas")

        return fechas.mapIndexed { indice, fecha ->
            DiaPronostico(
                fecha = fecha,
                temperaturaMaxima = diario?.temperaturaMaxima.redondeado(indice),
                probabilidadPrecipitacion = diario?.probabilidadPrecipitacion.redondeado(indice),
                vientoMaximo = diario?.vientoMaximo.redondeado(indice)
            )
        }
    }

    private fun List<Double?>?.redondeado(indice: Int): Int? =
        this?.getOrNull(indice)?.takeIf { it.isFinite() }?.let { round(it).toInt() }
}
