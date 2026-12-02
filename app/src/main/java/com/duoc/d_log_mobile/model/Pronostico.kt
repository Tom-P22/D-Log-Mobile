package com.duoc.d_log_mobile.model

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
