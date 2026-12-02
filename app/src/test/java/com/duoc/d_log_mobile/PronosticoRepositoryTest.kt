package com.duoc.d_log_mobile

import com.duoc.d_log_mobile.model.CiudadPronostico
import com.duoc.d_log_mobile.model.DiaPronostico
import com.duoc.d_log_mobile.remote.OpenMeteoApiService
import com.duoc.d_log_mobile.remote.PronosticoDiarioResponse
import com.duoc.d_log_mobile.remote.PronosticoResponse
import com.duoc.d_log_mobile.repository.PronosticoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

// El ApiService se reemplaza por un mock: las pruebas no usan internet.
class PronosticoRepositoryTest {
    private val api = mockk<OpenMeteoApiService>()
    private val repository = PronosticoRepository(api)

    private fun responder(diario: PronosticoDiarioResponse?) {
        coEvery { api.obtenerPronostico(any(), any(), any(), any(), any()) } returns PronosticoResponse(diario)
    }

    @Test
    fun convierteLaRespuestaEnDiasRedondeados() = runTest {
        responder(
            PronosticoDiarioResponse(
                time = listOf("2026-12-01", "2026-12-02"),
                temperaturaMaxima = listOf(28.6, 31.2),
                probabilidadPrecipitacion = listOf(14.0, 4.0),
                vientoMaximo = listOf(12.7, 13.1)
            )
        )

        val dias = repository.obtener(CiudadPronostico.SANTIAGO)

        assertEquals(
            listOf(DiaPronostico("2026-12-01", 29, 14, 13), DiaPronostico("2026-12-02", 31, 4, 13)),
            dias
        )
        coVerify { api.obtenerPronostico(-33.45, -70.67, any(), any(), any()) }
    }

    @Test
    fun datosNulosOFaltantesQuedanSinValor() = runTest {
        responder(
            PronosticoDiarioResponse(
                time = listOf("2026-12-01"),
                temperaturaMaxima = listOf(null),
                probabilidadPrecipitacion = null,
                vientoMaximo = emptyList()
            )
        )

        val dias = repository.obtener(CiudadPronostico.TEMUCO)

        assertEquals(listOf(DiaPronostico("2026-12-01", null, null, null)), dias)
    }

    @Test
    fun respuestaSinFechasLanzaError() = runTest {
        responder(null)

        try {
            repository.obtener(CiudadPronostico.SANTIAGO)
            fail("Debía lanzar IOException")
        } catch (_: IOException) {
        }
    }

    @Test
    fun errorDeRedSePropagaAlViewModel() = runTest {
        coEvery { api.obtenerPronostico(any(), any(), any(), any(), any()) } throws IOException("Sin conexión")

        try {
            repository.obtener(CiudadPronostico.SANTIAGO)
            fail("Debía lanzar IOException")
        } catch (error: IOException) {
            assertEquals("Sin conexión", error.message)
        }
    }
}
