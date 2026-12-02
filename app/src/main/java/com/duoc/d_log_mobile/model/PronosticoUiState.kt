package com.duoc.d_log_mobile.model

data class PronosticoUiState(
    val ciudad: CiudadPronostico = CiudadPronostico.SANTIAGO,
    val dias: List<DiaPronostico> = emptyList(),
    val cargando: Boolean = false,
    val error: Boolean = false
)
