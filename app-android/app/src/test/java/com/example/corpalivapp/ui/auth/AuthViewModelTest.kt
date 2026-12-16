package com.example.corpalivapp.ui.auth

import android.app.Application
import com.example.corpalivapp.data.local.UserPreferences
import com.example.corpalivapp.data.model.Roles
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
class AuthViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val app: Application = mockk(relaxed = true)
    private val preferences: UserPreferences = mockk()
    private val repo: AuthRepository = mockk()
    private lateinit var sesionFlow: MutableStateFlow<String?>

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        sesionFlow = MutableStateFlow(null)
        // AuthViewModel observa la sesion a traves del repositorio, no de UserPreferences.
        every { repo.sesionEmail() } returns sesionFlow
        every { repo.rolActual() } returns Roles.USER
        coEvery { repo.cerrarSesion() } returns Unit
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sin sesion el estado inicial es SinSesion`() = runTest(dispatcher) {
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        assertEquals(SesionEstado.SinSesion, vm.sesion.value)
        assertEquals(Roles.USER, vm.rol.value)
    }

    @Test
    fun `sesion persistida pasa a Activa`() = runTest(dispatcher) {
        sesionFlow.value = "ana@corpaliv.cl"

        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        assertEquals(SesionEstado.Activa("ana@corpaliv.cl"), vm.sesion.value)
    }

    @Test
    fun `login con campos invalidos muestra errores y no llama al repositorio`() = runTest(dispatcher) {
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        vm.onLoginEmailChange("no-es-correo")
        vm.iniciarSesion()

        assertNotNull(vm.login.value.emailError)
        assertNotNull(vm.login.value.passwordError)
        coVerify(exactly = 0) { repo.iniciarSesion(any(), any()) }
    }

    @Test
    fun `login exitoso actualiza rol y limpia el formulario`() = runTest(dispatcher) {
        coEvery { repo.iniciarSesion("gestor@corpaliv.cl", "Gestor1234!") } returns Result.success(
            Usuario(nombre = "Gestor", email = "gestor@corpaliv.cl", rol = Roles.GESTOR)
        )
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        vm.onLoginEmailChange("gestor@corpaliv.cl")
        vm.onLoginPasswordChange("Gestor1234!")
        vm.iniciarSesion()
        advanceUntilIdle()

        assertEquals(Roles.GESTOR, vm.rol.value)
        assertEquals(LoginUiState(), vm.login.value)
    }

    @Test
    fun `login fallido muestra errorGeneral y deja de cargar`() = runTest(dispatcher) {
        coEvery { repo.iniciarSesion(any(), any()) } returns
            Result.failure(IllegalStateException("Credenciales inválidas."))
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        vm.onLoginEmailChange("ana@corpaliv.cl")
        vm.onLoginPasswordChange("MalaClave1!")
        vm.iniciarSesion()
        advanceUntilIdle()

        assertEquals("Credenciales inválidas.", vm.login.value.errorGeneral)
        assertFalse(vm.login.value.cargando)
    }

    @Test
    fun `registro con datos invalidos marca errores de todos los campos`() = runTest(dispatcher) {
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        vm.enviarRegistroInvalido()

        val estado = vm.registro.value
        assertNotNull(estado.nombreError)
        assertNotNull(estado.emailError)
        assertNotNull(estado.telefonoError)
        assertNotNull(estado.fechaError)
        assertNotNull(estado.passwordError)
        assertNotNull(estado.terminosError)
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `registro exitoso deja rol USER y limpia el formulario`() = runTest(dispatcher) {
        coEvery {
            repo.registrar("Ana Pérez", "ana@corpaliv.cl", "912345678", "10/05/1990", true, "NuevaClave1!")
        } returns Result.success(
            Usuario(nombre = "Ana Pérez", email = "ana@corpaliv.cl", rol = Roles.USER)
        )
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        vm.onRegistroNombreChange("Ana Pérez")
        vm.onRegistroEmailChange("ana@corpaliv.cl")
        vm.onRegistroTelefonoChange("912345678")
        vm.onRegistroFechaChange("10/05/1990")
        vm.onRegistroPasswordChange("NuevaClave1!")
        vm.onRegistroConfirmarChange("NuevaClave1!")
        vm.onNotificacionesChange(true)
        vm.onTerminosChange(true)
        vm.registrar()
        advanceUntilIdle()

        assertEquals(RegistroUiState(), vm.registro.value)
        assertEquals(Roles.USER, vm.rol.value)
        coVerify(exactly = 1) {
            repo.registrar("Ana Pérez", "ana@corpaliv.cl", "912345678", "10/05/1990", true, "NuevaClave1!")
        }
    }

    @Test
    fun `registro fallido conserva datos y muestra errorGeneral`() = runTest(dispatcher) {
        coEvery { repo.registrar(any(), any(), any(), any(), any(), any()) } returns
            Result.failure(IllegalStateException("El correo ya está registrado."))
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        vm.onRegistroNombreChange("Ana Pérez")
        vm.onRegistroEmailChange("ana@corpaliv.cl")
        vm.onRegistroTelefonoChange("912345678")
        vm.onRegistroFechaChange("10/05/1990")
        vm.onRegistroPasswordChange("NuevaClave1!")
        vm.onRegistroConfirmarChange("NuevaClave1!")
        vm.onTerminosChange(true)
        vm.registrar()
        advanceUntilIdle()

        assertEquals("El correo ya está registrado.", vm.registro.value.errorGeneral)
        assertFalse(vm.registro.value.cargando)
        assertEquals("Ana Pérez", vm.registro.value.nombre)
    }

    @Test
    fun `cerrar sesion llama al repositorio y resetea rol y formularios`() = runTest(dispatcher) {
        coEvery { repo.iniciarSesion(any(), any()) } returns Result.success(
            Usuario(nombre = "Admin", email = "admin@corpaliv.cl", rol = Roles.ADMIN)
        )
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()
        vm.onLoginEmailChange("admin@corpaliv.cl")
        vm.onLoginPasswordChange("Admin1234!")
        vm.iniciarSesion()
        advanceUntilIdle()
        assertEquals(Roles.ADMIN, vm.rol.value)

        vm.cerrarSesion()
        advanceUntilIdle()

        coVerify(exactly = 1) { repo.cerrarSesion() }
        assertEquals(Roles.USER, vm.rol.value)
        assertEquals(LoginUiState(), vm.login.value)
        assertEquals(RegistroUiState(), vm.registro.value)
    }

    @Test
    fun `telefono solo acepta digitos y maximo nueve`() = runTest(dispatcher) {
        val vm = AuthViewModel(app, preferences, repo)
        advanceUntilIdle()

        vm.onRegistroTelefonoChange("9 1234 5678 abc")

        assertEquals("912345678", vm.registro.value.telefono)
        assertTrue(vm.registro.value.telefonoError == null)
    }

    private fun AuthViewModel.enviarRegistroInvalido() {
        // Forzamos validaciones enviando el formulario vacio con terminos sin aceptar.
        registrar()
    }
}
