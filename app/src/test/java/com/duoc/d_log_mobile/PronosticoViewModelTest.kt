package com.duoc.d_log_mobile

import com.duoc.d_log_mobile.model.CiudadPronostico
import com.duoc.d_log_mobile.model.DiaPronostico
import com.duoc.d_log_mobile.repository.PronosticoRepository
import com.duoc.d_log_mobile.viewmodel.PronosticoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// El repositorio se reemplaza por un mock para controlar cada respuesta.
@OptIn(ExperimentalCoroutinesApi::class)
class PronosticoViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<PronosticoRepository>()
    private val diasSantiago = listOf(DiaPronostico("2026-12-01", 29, 14, 13))
    private val diasPuertoMontt = listOf(DiaPronostico("2026-12-01", 17, 0, 28))

    // viewModelScope usa Dispatchers.Main, que no existe fuera de Android.
    @Before
    fun configurarMain() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun restaurarMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun alCrearseCargaElPronosticoDeSantiago() = runTest(dispatcher) {
        coEvery { repository.obtener(CiudadPronostico.SANTIAGO) } returns diasSantiago

        val viewModel = PronosticoViewModel(repository)
        assertTrue(viewModel.uiState.value.cargando)

        advanceUntilIdle()
        val estado = viewModel.uiState.value
        assertEquals(diasSantiago, estado.dias)
        assertFalse(estado.cargando)
        assertFalse(estado.error)
    }

    @Test
    fun errorDeRedMuestraErrorYReintentarRecupera() = runTest(dispatcher) {
        coEvery { repository.obtener(any()) } throws IOException("Sin conexión")
        val viewModel = PronosticoViewModel(repository)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.dias.isEmpty())

        coEvery { repository.obtener(any()) } returns diasSantiago
        viewModel.reintentar()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.error)
        assertEquals(diasSantiago, viewModel.uiState.value.dias)
    }

    @Test
    fun seleccionarCiudadConsultaLaNuevaCiudad() = runTest(dispatcher) {
        coEvery { repository.obtener(CiudadPronostico.SANTIAGO) } returns diasSantiago
        coEvery { repository.obtener(CiudadPronostico.PUERTO_MONTT) } returns diasPuertoMontt
        val viewModel = PronosticoViewModel(repository)
        advanceUntilIdle()

        viewModel.seleccionarCiudad(CiudadPronostico.PUERTO_MONTT)
        advanceUntilIdle()

        assertEquals(CiudadPronostico.PUERTO_MONTT, viewModel.uiState.value.ciudad)
        assertEquals(diasPuertoMontt, viewModel.uiState.value.dias)
        coVerify(exactly = 1) { repository.obtener(CiudadPronostico.PUERTO_MONTT) }
    }

    @Test
    fun cambiarDeCiudadDescartaLaConsultaAnterior() = runTest(dispatcher) {
        // Santiago responde tarde; si su consulta no se cancela, pisaría los datos de Puerto Montt.
        coEvery { repository.obtener(CiudadPronostico.SANTIAGO) } coAnswers {
            delay(1_000)
            diasSantiago
        }
        coEvery { repository.obtener(CiudadPronostico.PUERTO_MONTT) } returns diasPuertoMontt
        val viewModel = PronosticoViewModel(repository)

        viewModel.seleccionarCiudad(CiudadPronostico.PUERTO_MONTT)
        advanceUntilIdle()

        assertEquals(diasPuertoMontt, viewModel.uiState.value.dias)
        assertFalse(viewModel.uiState.value.cargando)
    }
}
