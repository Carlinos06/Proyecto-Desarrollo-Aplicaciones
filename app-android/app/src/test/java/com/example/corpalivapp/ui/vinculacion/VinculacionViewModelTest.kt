package com.example.corpalivapp.ui.vinculacion

import android.app.Application
import com.example.corpalivapp.data.model.Roles
import com.example.corpalivapp.data.remote.dto.SolicitudResponse
import com.example.corpalivapp.data.remote.dto.TipoColaboracionDto
import com.example.corpalivapp.data.repository.ExternalApiRepository
import com.example.corpalivapp.data.repository.VinculacionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VinculacionViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val app: Application = mockk(relaxed = true)
    private val repo: VinculacionRepository = mockk()
    private val externalRepo: ExternalApiRepository = mockk()

    private val solicitud = SolicitudResponse(
        id = 7L,
        nombreContacto = "Ana Pérez",
        email = "ana@corpaliv.cl",
        estado = "RECIBIDA",
        tipoColaboracion = TipoColaboracionDto(1L, "VOL", "Voluntariado", null)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { repo.tipos() } returns Result.success(
            listOf(TipoColaboracionDto(1L, "VOL", "Voluntariado", null))
        )
        coEvery { repo.misSolicitudes() } returns Result.success(listOf(solicitud))
        coEvery { repo.todasSolicitudes(any()) } returns Result.success(listOf(solicitud))
        coEvery { externalRepo.getPosts() } returns Result.success(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crearVm(rol: String) =
        VinculacionViewModel(app, repo, externalRepo) { rol }

    @Test
    fun `carga inicial expone tipos y solicitudes del usuario`() = runTest(dispatcher) {
        val vm = crearVm(Roles.USER)
        advanceUntilIdle()

        val estado = vm.estado.value
        assertEquals(1, estado.tipos.size)
        assertEquals(1L, estado.tipoId)
        assertEquals(1, estado.misSolicitudes.size)
        assertTrue(estado.todasSolicitudes.isEmpty())
        assertEquals(Roles.USER, estado.rol)
        assertNull(estado.error)
        coVerify(exactly = 0) { repo.todasSolicitudes(any()) }
    }

    @Test
    fun `usuario con rol staff carga todas las solicitudes`() = runTest(dispatcher) {
        val vm = crearVm(Roles.GESTOR)
        advanceUntilIdle()

        assertEquals(1, vm.estado.value.todasSolicitudes.size)
        coVerify(exactly = 1) { repo.todasSolicitudes(any()) }
    }

    @Test
    fun `USER no puede abrir edicion ni eliminar`() = runTest(dispatcher) {
        val vm = crearVm(Roles.USER)
        advanceUntilIdle()

        vm.abrirEdicion(solicitud)
        assertNull(vm.estado.value.solicitudEditando)
        assertNotNull(vm.estado.value.error)

        vm.pedirEliminar(solicitud)
        assertNull(vm.estado.value.solicitudEliminando)
    }

    @Test
    fun `AUDITOR es solo lectura y no puede editar ni eliminar`() = runTest(dispatcher) {
        val vm = crearVm(Roles.AUDITOR)
        advanceUntilIdle()

        assertTrue(vm.estado.value.esAuditor)
        assertTrue(vm.estado.value.esStaff)

        vm.abrirEdicion(solicitud)
        vm.pedirEliminar(solicitud)

        assertNull(vm.estado.value.solicitudEditando)
        assertNull(vm.estado.value.solicitudEliminando)
        assertNotNull(vm.estado.value.error)
    }

    @Test
    fun `GESTOR puede editar estado pero no eliminar`() = runTest(dispatcher) {
        val vm = crearVm(Roles.GESTOR)
        advanceUntilIdle()

        vm.abrirEdicion(solicitud)
        assertEquals(7L, vm.estado.value.solicitudEditando?.id)

        vm.pedirEliminar(solicitud)
        assertNull(vm.estado.value.solicitudEliminando)
        assertNotNull(vm.estado.value.error)
    }

    @Test
    fun `ADMIN puede abrir confirmacion de eliminacion`() = runTest(dispatcher) {
        val vm = crearVm(Roles.ADMIN)
        advanceUntilIdle()

        vm.pedirEliminar(solicitud)
        assertEquals(7L, vm.estado.value.solicitudEliminando?.id)

        vm.cancelarEliminar()
        assertNull(vm.estado.value.solicitudEliminando)
    }

    @Test
    fun `guardarEstado exige seleccionar un estado`() = runTest(dispatcher) {
        val vm = crearVm(Roles.GESTOR)
        advanceUntilIdle()
        vm.abrirEdicion(solicitud)

        vm.guardarEstado()

        assertEquals("Selecciona el nuevo estado.", vm.estado.value.error)
        coVerify(exactly = 0) { repo.cambiarEstado(any(), any(), any()) }
    }

    @Test
    fun `guardarEstado exitoso cierra dialogo muestra exito y refresca listas`() = runTest(dispatcher) {
        val vm = crearVm(Roles.GESTOR)
        advanceUntilIdle()
        coEvery { repo.cambiarEstado(7L, "CONTACTADO", "Llamado realizado") } returns
            Result.success(solicitud.copy(estado = "CONTACTADO"))

        vm.abrirEdicion(solicitud)
        vm.onEstadoNuevo("CONTACTADO")
        vm.onObservacion("Llamado realizado")
        vm.guardarEstado()
        advanceUntilIdle()

        val estado = vm.estado.value
        assertNull(estado.solicitudEditando)
        assertEquals("Solicitud #7 actualizada a CONTACTADO.", estado.exito)
        assertNull(estado.error)
        coVerify(exactly = 1) { repo.cambiarEstado(7L, "CONTACTADO", "Llamado realizado") }
        // Se vuelven a pedir las listas despues de actualizar (carga inicial + refresco).
        coVerify(atLeast = 2) { repo.todasSolicitudes(any()) }
        coVerify(atLeast = 2) { repo.misSolicitudes() }
    }

    @Test
    fun `guardarEstado con 403 muestra el mensaje del backend`() = runTest(dispatcher) {
        val vm = crearVm(Roles.GESTOR)
        advanceUntilIdle()
        coEvery { repo.cambiarEstado(any(), any(), any()) } returns
            Result.failure(IllegalStateException("No tienes permisos para realizar esta acción."))

        vm.abrirEdicion(solicitud)
        vm.onEstadoNuevo("CONCRETADO")
        vm.guardarEstado()
        advanceUntilIdle()

        assertEquals("No tienes permisos para realizar esta acción.", vm.estado.value.error)
        assertNotNull(vm.estado.value.solicitudEditando)
        assertEquals(false, vm.estado.value.actualizando)
    }

    @Test
    fun `confirmarEliminar sin dialogo abierto no llama al repositorio`() = runTest(dispatcher) {
        val vm = crearVm(Roles.ADMIN)
        advanceUntilIdle()

        vm.confirmarEliminar()
        advanceUntilIdle()

        coVerify(exactly = 0) { repo.eliminar(any()) }
    }

    @Test
    fun `ADMIN confirma eliminacion y se refrescan las listas`() = runTest(dispatcher) {
        val vm = crearVm(Roles.ADMIN)
        advanceUntilIdle()
        coEvery { repo.eliminar(7L) } returns Result.success(Unit)
        coEvery { repo.misSolicitudes() } returns Result.success(emptyList())
        coEvery { repo.todasSolicitudes(any()) } returns Result.success(emptyList())

        vm.pedirEliminar(solicitud)
        vm.confirmarEliminar()
        advanceUntilIdle()

        val estado = vm.estado.value
        assertNull(estado.solicitudEliminando)
        assertEquals("Solicitud #7 eliminada.", estado.exito)
        assertTrue(estado.misSolicitudes.isEmpty())
        assertTrue(estado.todasSolicitudes.isEmpty())
        coVerify(exactly = 1) { repo.eliminar(7L) }
    }

    @Test
    fun `eliminar fallido muestra error y cierra confirmacion`() = runTest(dispatcher) {
        val vm = crearVm(Roles.ADMIN)
        advanceUntilIdle()
        coEvery { repo.eliminar(any()) } returns
            Result.failure(IllegalStateException("Solo un administrador puede eliminar solicitudes."))

        vm.pedirEliminar(solicitud)
        vm.confirmarEliminar()
        advanceUntilIdle()

        assertEquals("Solo un administrador puede eliminar solicitudes.", vm.estado.value.error)
        assertNull(vm.estado.value.solicitudEliminando)
    }

    @Test
    fun `enviar valida campos obligatorios antes de llamar al backend`() = runTest(dispatcher) {
        val vm = crearVm(Roles.USER)
        advanceUntilIdle()
        vm.onNombre("")
        vm.onEmail("")
        vm.onMensaje("")

        vm.enviar()

        assertEquals("Completa nombre, email y mensaje.", vm.estado.value.error)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `enviar solicitud valida registra exito y recarga`() = runTest(dispatcher) {
        val vm = crearVm(Roles.USER)
        advanceUntilIdle()
        coEvery { repo.crear(any()) } returns Result.success(SolicitudResponse(id = 21L))

        vm.onNombre("Ana Pérez")
        vm.onEmail("ana@corpaliv.cl")
        vm.onMensaje("Quiero colaborar")
        vm.enviar()
        advanceUntilIdle()

        assertEquals("Solicitud enviada (ID 21).", vm.estado.value.exito)
        assertEquals("", vm.estado.value.mensaje)
        assertEquals(false, vm.estado.value.enviando)
        coVerify(exactly = 1) { repo.crear(match { it.nombreContacto == "Ana Pérez" && it.email == "ana@corpaliv.cl" }) }
    }
}
