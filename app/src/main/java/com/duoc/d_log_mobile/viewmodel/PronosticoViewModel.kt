package com.duoc.d_log_mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.d_log_mobile.model.CiudadPronostico
import com.duoc.d_log_mobile.model.PronosticoUiState
import com.duoc.d_log_mobile.repository.PronosticoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PronosticoViewModel(
    private val repository: PronosticoRepository = PronosticoRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(PronosticoUiState())
    val uiState = _uiState.asStateFlow()
    private var consulta: Job? = null

    init {
        cargar()
    }

    fun seleccionarCiudad(ciudad: CiudadPronostico) {
        if (ciudad == _uiState.value.ciudad) return
        _uiState.update { it.copy(ciudad = ciudad) }
        cargar()
    }

    fun reintentar() {
        cargar()
    }

    private fun cargar() {
        // Si se cambia de ciudad antes de recibir la respuesta, se descarta la consulta anterior.
        consulta?.cancel()
        val ciudad = _uiState.value.ciudad
        _uiState.update { it.copy(dias = emptyList(), cargando = true, error = false) }
        consulta = viewModelScope.launch {
            try {
                val dias = repository.obtener(ciudad)
                _uiState.update { it.copy(dias = dias, cargando = false) }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                _uiState.update { it.copy(cargando = false, error = true) }
            }
        }
    }
}
