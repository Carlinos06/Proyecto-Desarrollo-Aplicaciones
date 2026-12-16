package com.example.corpalivapp.ui.auth

import android.app.Application
import com.example.corpalivapp.data.remote.dto.PasswordResetResponse
import com.example.corpalivapp.data.repository.AuthRepository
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val app: Application = mockk(relaxed = true)
    private val repo: AuthRepository = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `email invalido no llama al backend`() = runTest(dispatcher) {
        val vm = RecuperarViewModel(app, repo)
        vm.onEmailChange("correo-invalido")

        vm.solicitar()

        assertNotNull(vm.estado.value.emailError)
        assertEquals(PasoRecuperacion.SOLICITAR, vm.estado.value.paso)
        coVerify(exactly = 0) { repo.solicitarRecuperacion(any()) }
    }

    @Test
    fun `solicitar recuperacion pasa a restablecer y guarda token demo si existe`() = runTest(dispatcher) {
        coEvery { repo.solicitarRecuperacion("ana@corpaliv.cl") } returns Result.success(
            PasswordResetResponse(message = "Revisa tu correo.", resetToken = "TOKEN-123")
        )
        val vm = RecuperarViewModel(app, repo)
        vm.onEmailChange("ana@corpaliv.cl")

        vm.solicitar()
        advanceUntilIdle()

        val estado = vm.estado.value
        assertEquals(PasoRecuperacion.RESTABLECER, estado.paso)
        assertEquals("TOKEN-123", estado.token)
        assertEquals("TOKEN-123", estado.tokenDemo)
        assertEquals("Revisa tu correo.", estado.mensaje)
        assertFalse(estado.cargando)
    }

    @Test
    fun `solicitar recuperacion sin token demo deja el token vacio para ingresarlo manualmente`() = runTest(dispatcher) {
        coEvery { repo.solicitarRecuperacion(any()) } returns Result.success(
            PasswordResetResponse(message = "Si el correo existe recibirás instrucciones.")
        )
        val vm = RecuperarViewModel(app, repo)
        vm.onEmailChange("ana@corpaliv.cl")

        vm.solicitar()
        advanceUntilIdle()

        assertEquals(PasoRecuperacion.RESTABLECER, vm.estado.value.paso)
        assertEquals("", vm.estado.value.token)
        assertNull(vm.estado.value.tokenDemo)
    }

    @Test
    fun `fallo al solicitar muestra error y permanece en paso solicitar`() = runTest(dispatcher) {
        coEvery { repo.solicitarRecuperacion(any()) } returns
            Result.failure(IllegalStateException("No se pudo solicitar la recuperación (HTTP 429)"))
        val vm = RecuperarViewModel(app, repo)
        vm.onEmailChange("ana@corpaliv.cl")

        vm.solicitar()
        advanceUntilIdle()

        assertEquals(PasoRecuperacion.SOLICITAR, vm.estado.value.paso)
        assertEquals("No se pudo solicitar la recuperación (HTTP 429)", vm.estado.value.error)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `restablecer valida token y password antes de llamar al backend`() = runTest(dispatcher) {
        val vm = RecuperarViewModel(app, repo)

        vm.restablecer()

        assertNotNull(vm.estado.value.tokenError)
        assertNotNull(vm.estado.value.passwordError)
        assertNotNull(vm.estado.value.confirmarError)
        coVerify(exactly = 0) { repo.restablecerPassword(any(), any()) }
    }

    @Test
    fun `restablecer con confirmacion distinta queda en el paso restablecer`() = runTest(dispatcher) {
        val vm = RecuperarViewModel(app, repo)
        vm.onTokenChange("TOKEN-123")
        vm.onPasswordChange("NuevaClave1!")
        vm.onConfirmarChange("OtraClave1!")

        vm.restablecer()

        assertNotNull(vm.estado.value.confirmarError)
        coVerify(exactly = 0) { repo.restablecerPassword(any(), any()) }
    }

    @Test
    fun `token expirado invalido o usado muestra el mensaje del backend`() = runTest(dispatcher) {
        coEvery { repo.solicitarRecuperacion(any()) } returns Result.success(
            PasswordResetResponse(message = "Revisa tu correo.", resetToken = "TOKEN-VIEJO")
        )
        coEvery { repo.restablecerPassword("TOKEN-VIEJO", "NuevaClave1!") } returns
            Result.failure(IllegalStateException("El token de recuperación expiró o ya fue utilizado."))
        val vm = RecuperarViewModel(app, repo)
        vm.onEmailChange("ana@corpaliv.cl")
        vm.solicitar()
        advanceUntilIdle()
        assertEquals(PasoRecuperacion.RESTABLECER, vm.estado.value.paso)
        vm.onTokenChange("TOKEN-VIEJO")
        vm.onPasswordChange("NuevaClave1!")
        vm.onConfirmarChange("NuevaClave1!")

        vm.restablecer()
        advanceUntilIdle()

        assertEquals("El token de recuperación expiró o ya fue utilizado.", vm.estado.value.error)
        assertEquals(PasoRecuperacion.RESTABLECER, vm.estado.value.paso)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `restablecer exitoso pasa a listo y limpia password`() = runTest(dispatcher) {
        coEvery { repo.restablecerPassword("TOKEN-123", "NuevaClave1!") } returns
            Result.success("Contraseña actualizada correctamente.")
        val vm = RecuperarViewModel(app, repo)
        vm.onTokenChange("TOKEN-123")
        vm.onPasswordChange("NuevaClave1!")
        vm.onConfirmarChange("NuevaClave1!")

        vm.restablecer()
        advanceUntilIdle()

        val estado = vm.estado.value
        assertEquals(PasoRecuperacion.LISTO, estado.paso)
        assertEquals("Contraseña actualizada correctamente.", estado.mensaje)
        assertEquals("", estado.password)
        assertEquals("", estado.confirmar)
        assertNull(estado.error)
        coVerify(exactly = 1) { repo.restablecerPassword("TOKEN-123", "NuevaClave1!") }
    }
}
