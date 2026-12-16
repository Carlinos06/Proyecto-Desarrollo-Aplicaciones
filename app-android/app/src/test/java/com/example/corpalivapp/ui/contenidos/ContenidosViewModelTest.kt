package com.example.corpalivapp.ui.contenidos

import android.app.Application
import com.example.corpalivapp.data.remote.dto.HistoriaDto
import com.example.corpalivapp.data.remote.dto.IndicadorDto
import com.example.corpalivapp.data.remote.dto.InicioDto
import com.example.corpalivapp.data.remote.dto.ProductoDto
import com.example.corpalivapp.data.remote.dto.ProgramaDto
import com.example.corpalivapp.data.repository.ContenidoRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContenidosViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val app: Application = mockk(relaxed = true)
    private val repo: ContenidoRepository = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `inicio exitoso llena programas historias indicadores y productos`() = runTest(dispatcher) {
        coEvery { repo.inicio() } returns Result.success(
            InicioDto(
                programas = listOf(ProgramaDto(id = 1L, nombre = "Acompañamiento")),
                historias = listOf(HistoriaDto(id = 2L, titulo = "Una nueva esperanza")),
                indicadores = listOf(IndicadorDto(id = 3L, nombre = "Familias", valor = "120")),
                productos = listOf(ProductoDto(id = 4L, nombre = "Taller"))
            )
        )

        val vm = ContenidosViewModel(app, repo)
        advanceUntilIdle()

        val estado = vm.estado.value
        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertFalse(estado.vacio)
        assertEquals("Acompañamiento", estado.programas.single().nombre)
        assertEquals("Una nueva esperanza", estado.historias.single().titulo)
        assertEquals("120", estado.indicadores.single().valor)
        assertEquals("Taller", estado.productos.single().nombre)
    }

    @Test
    fun `respuesta vacia del backend deja estado vacio sin error`() = runTest(dispatcher) {
        coEvery { repo.inicio() } returns Result.success(InicioDto())

        val vm = ContenidosViewModel(app, repo)
        advanceUntilIdle()

        val estado = vm.estado.value
        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertTrue(estado.vacio)
    }

    @Test
    fun `error de red muestra mensaje y permite reintentar`() = runTest(dispatcher) {
        coEvery { repo.inicio() } returns Result.failure(IllegalStateException("No se pudo cargar el contenido."))

        val vm = ContenidosViewModel(app, repo)
        advanceUntilIdle()

        assertEquals("No se pudo cargar el contenido.", vm.estado.value.error)
        assertFalse(vm.estado.value.cargando)
        assertFalse(vm.estado.value.vacio)

        coEvery { repo.inicio() } returns Result.success(InicioDto(programas = listOf(ProgramaDto(nombre = "Programa"))))
        vm.cargar()
        advanceUntilIdle()

        assertNull(vm.estado.value.error)
        assertEquals(1, vm.estado.value.programas.size)
        assertFalse(vm.estado.value.vacio)
    }
}
