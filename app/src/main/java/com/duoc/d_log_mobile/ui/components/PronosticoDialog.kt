package com.duoc.d_log_mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.duoc.d_log_mobile.model.CiudadPronostico
import com.duoc.d_log_mobile.model.DiaPronostico
import com.duoc.d_log_mobile.repository.PronosticoRepository
import kotlinx.coroutines.CancellationException

@Composable
fun PronosticoDialog(onCerrar: () -> Unit) {
    var ciudad by rememberSaveable { mutableStateOf(CiudadPronostico.SANTIAGO) }
    var menuAbierto by remember { mutableStateOf(false) }
    var intento by remember { mutableIntStateOf(0) }
    var dias by remember(ciudad, intento) { mutableStateOf<List<DiaPronostico>?>(null) }
    var error by remember(ciudad, intento) { mutableStateOf(false) }
    val enlaces = LocalUriHandler.current
    val repositorio = remember { PronosticoRepository() }

    LaunchedEffect(ciudad, intento) {
        try {
            dias = repositorio.obtener(ciudad)
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: Exception) {
            error = true
        }
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Pronóstico para mi obra") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    OutlinedButton(
                        onClick = { menuAbierto = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ciudad · ${ciudad.nombre}") }
                    DropdownMenu(
                        expanded = menuAbierto,
                        onDismissRequest = { menuAbierto = false }
                    ) {
                        CiudadPronostico.entries.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion.nombre) },
                                onClick = {
                                    ciudad = opcion
                                    menuAbierto = false
                                }
                            )
                        }
                    }
                }

                val pronostico = dias
                when {
                    error -> {
                        Text("No se pudo cargar el pronóstico. Revisa tu conexión.")
                        TextButton(onClick = { intento++ }) { Text("Reintentar") }
                    }
                    pronostico == null -> {
                        CircularProgressIndicator()
                        Text("Consultando pronóstico…")
                    }
                    else -> {
                        pronostico.forEach { dia ->
                            Column {
                                Text(dia.fecha, style = MaterialTheme.typography.titleSmall)
                                val maxima = dia.temperaturaMaxima?.let { "$it °C" } ?: "Sin dato"
                                val precipitacion = dia.probabilidadPrecipitacion?.let { "$it %" } ?: "Sin dato"
                                val viento = dia.vientoMaximo?.let { "$it km/h" } ?: "Sin dato"
                                Text("Máxima: $maxima")
                                Text("Probabilidad de precipitación: $precipitacion")
                                Text("Viento máximo: $viento")
                            }
                        }
                        TextButton(onClick = { enlaces.openUri("https://open-meteo.com/") }) {
                            Text("Datos de Open-Meteo")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}
