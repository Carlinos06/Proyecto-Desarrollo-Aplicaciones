package com.example.corpalivapp.ui.donacion

import android.app.Application
import com.example.corpalivapp.data.remote.dto.DonacionResponse
import com.example.corpalivapp.data.repository.DonacionRepository
import io.mockk.coEvery
import io.mockk.coVerify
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
class DonacionViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val app: Application = mockk(relaxed = true)
    private val repo: DonacionRepository = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun DonacionViewModel.completarFormularioValido(
        monto: MontoDonacion = MontoDonacion.DIEZ_MIL,
        medio: MedioPago = MedioPago.TRANSBANK
    ) {
        onNombreChange("Ana Pérez")
        onRutChange("123456785")
        onEmailChange("ana@corpaliv.cl")
        onConfirmacionEmailChange("ana@corpaliv.cl")
        onMontoChange(monto)
        onMedioPagoChange(medio)
    }

    @Test
    fun `enviar con formulario vacio marca todos los errores y no llama al repositorio`() = runTest(dispatcher) {
        val vm = DonacionViewModel(app, repo)

        vm.enviarDonacion()
        advanceUntilIdle()

        val estado = vm.estado.value
        assertNotNull(estado.nombreError)
        assertNotNull(estado.rutError)
        assertNotNull(estado.emailError)
        assertNotNull(estado.confirmacionEmailError)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `monto personalizado invalido impide enviar`() = runTest(dispatcher) {
        val vm = DonacionViewModel(app, repo)
        vm.completarFormularioValido(monto = MontoDonacion.OTRO)

        vm.enviarDonacion()
        advanceUntilIdle()

        assertNotNull(vm.estado.value.montoError)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `RUT se formatea con puntos y guion mientras se escribe`() = runTest(dispatcher) {
        val vm = DonacionViewModel(app, repo)

        vm.onRutChange("123456785")

        assertEquals("12.345.678-5", vm.estado.value.rut)
    }

    @Test
    fun `donacion exitosa muestra confirmacion con id y monto`() = runTest(dispatcher) {
        coEvery { repo.crear(any()) } returns Result.success(DonacionResponse(id = 55L, monto = 10000.0))
        val vm = DonacionViewModel(app, repo)
        vm.completarFormularioValido()

        vm.enviarDonacion()
        advanceUntilIdle()

        val estado = vm.estado.value
        assertTrue(estado.mostrarConfirmacion)
        assertTrue(estado.mensajeConfirmacion.contains("ID 55"))
        assertTrue(estado.mensajeConfirmacion.contains("10.000"))
        coVerify(exactly = 1) {
            repo.crear(match {
                it.nombreDonante == "Ana Pérez" && it.rut == "12.345.678-5" && it.monto == 10_000L &&
                    it.medioPago == "TRANSBANK" && it.aceptaTerminos
            })
        }

        vm.cerrarConfirmacion()
        assertEquals(false, vm.estado.value.mostrarConfirmacion)
        assertEquals("", vm.estado.value.nombre)
    }

    @Test
    fun `donacion con monto personalizado y Flow envia el monto ingresado`() = runTest(dispatcher) {
        coEvery { repo.crear(any()) } returns Result.success(DonacionResponse(id = 56L))
        val vm = DonacionViewModel(app, repo)
        vm.completarFormularioValido(monto = MontoDonacion.OTRO, medio = MedioPago.FLOW)
        vm.onMontoPersonalizadoChange("25000")

        vm.enviarDonacion()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repo.crear(match { it.monto == 25_000L && it.medioPago == "FLOW" })
        }
        assertTrue(vm.estado.value.mensajeConfirmacion.contains("ID 56"))
    }

    @Test
    fun `donacion fallida muestra errorGeneral y permite reintentar`() = runTest(dispatcher) {
        coEvery { repo.crear(any()) } returns
            Result.failure(IllegalStateException("No se pudo registrar la donación (HTTP 400)"))
        val vm = DonacionViewModel(app, repo)
        vm.completarFormularioValido()

        vm.enviarDonacion()
        advanceUntilIdle()

        val estado = vm.estado.value
        assertEquals("No se pudo registrar la donación (HTTP 400)", estado.errorGeneral)
        assertFalse(estado.enviando)
        assertFalse(estado.mostrarConfirmacion)
        assertNull(estado.montoError)
    }
}
