package com.example.corpalivapp.data.repository

import android.content.Context
import com.example.corpalivapp.data.local.UserPreferences
import com.example.corpalivapp.data.model.Roles
import com.example.corpalivapp.data.remote.TokenStore
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.dto.AuthResponse
import com.example.corpalivapp.data.remote.dto.DonacionRequest
import com.example.corpalivapp.data.remote.dto.DonacionResponse
import com.example.corpalivapp.data.remote.dto.HistorialDto
import com.example.corpalivapp.data.remote.dto.InicioDto
import com.example.corpalivapp.data.remote.dto.PasswordResetResponse
import com.example.corpalivapp.data.remote.dto.ProgramaDto
import com.example.corpalivapp.data.remote.dto.SolicitudRequest
import com.example.corpalivapp.data.remote.dto.SolicitudResponse
import com.example.corpalivapp.data.remote.dto.TipoColaboracionDto
import com.example.corpalivapp.data.remote.dto.UserResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class RepositoriosTest {

    private val context: Context = mockk(relaxed = true)
    private val api: ApiService = mockk()

    private fun <T> errorJson(code: Int, body: String): Response<T> =
        Response.error(code, body.toResponseBody("application/json".toMediaType()))

    // ------------------------------------------------------------------
    // VinculacionRepository
    // ------------------------------------------------------------------

    @Test
    fun `vinculacion todasSolicitudes devuelve la lista del backend`() = runTest {
        val lista = listOf(SolicitudResponse(id = 1L, estado = "RECIBIDA"))
        coEvery { api.todasSolicitudes(null) } returns Response.success(lista)
        val repo = VinculacionRepository(context, api)

        val resultado = repo.todasSolicitudes()

        assertEquals(lista, resultado.getOrThrow())
    }

    @Test
    fun `vinculacion misSolicitudes con 401 usa mensaje del backend`() = runTest {
        coEvery { api.misSolicitudes() } returns Response.error(
            401, "{\"status\":401,\"message\":\"Token inválido o expirado\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = VinculacionRepository(context, api)

        val resultado = repo.misSolicitudes()

        assertTrue(resultado.isFailure)
        assertEquals("Token inválido o expirado", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `vinculacion cambiarEstado hace PATCH con estado y observacion`() = runTest {
        val actualizada = SolicitudResponse(id = 9L, estado = "CONTACTADO")
        coEvery { api.cambiarEstado(9L, match { it.estado == "CONTACTADO" && it.observacion == "Llamada" }) } returns
            Response.success(actualizada)
        val repo = VinculacionRepository(context, api)

        val resultado = repo.cambiarEstado(9L, "CONTACTADO", "Llamada")

        assertEquals("CONTACTADO", resultado.getOrThrow().estado)
    }

    @Test
    fun `vinculacion cambiarEstado con 403 propaga el mensaje de permisos`() = runTest {
        coEvery { api.cambiarEstado(any(), any()) } returns Response.error(
            403, "{\"status\":403,\"message\":\"Solo GESTOR o ADMIN pueden cambiar el estado\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = VinculacionRepository(context, api)

        val resultado = repo.cambiarEstado(1L, "CANCELADA")

        assertEquals(
            "Solo GESTOR o ADMIN pueden cambiar el estado",
            resultado.exceptionOrNull()?.message
        )
    }

    @Test
    fun `vinculacion cambiarEstado con observacion en blanco envia null`() = runTest {
        coEvery { api.cambiarEstado(1L, match { it.observacion == null }) } returns
            Response.success(SolicitudResponse(id = 1L, estado = "EN_REVISION"))
        val repo = VinculacionRepository(context, api)

        val resultado = repo.cambiarEstado(1L, "EN_REVISION", "   ")

        assertTrue(resultado.isSuccess)
    }

    @Test
    fun `vinculacion eliminar exitoso devuelve Unit`() = runTest {
        coEvery { api.eliminarSolicitud(5L) } returns Response.success(Unit)
        val repo = VinculacionRepository(context, api)

        val resultado = repo.eliminar(5L)

        assertTrue(resultado.isSuccess)
        coVerify(exactly = 1) { api.eliminarSolicitud(5L) }
    }

    @Test
    fun `vinculacion eliminar con 403 explica que solo ADMIN puede`() = runTest {
        coEvery { api.eliminarSolicitud(5L) } returns Response.error(
            403, "{\"message\":\"Solo ADMIN puede eliminar solicitudes\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = VinculacionRepository(context, api)

        val resultado = repo.eliminar(5L)

        assertEquals("Solo ADMIN puede eliminar solicitudes", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `vinculacion historial y obtener delegan en el API`() = runTest {
        val historial = listOf(HistorialDto(id = 1L, estadoAnterior = "RECIBIDA", estadoNuevo = "CONTACTADO"))
        coEvery { api.historial(3L) } returns Response.success(historial)
        coEvery { api.solicitud(3L) } returns Response.success(SolicitudResponse(id = 3L))
        val repo = VinculacionRepository(context, api)

        assertEquals(1, repo.historial(3L).getOrThrow().size)
        assertEquals(3L, repo.obtener(3L).getOrThrow().id)
    }

    @Test
    fun `vinculacion crear solicitud envia los datos y devuelve la respuesta`() = runTest {
        coEvery { api.crearSolicitud(match { it.nombreContacto == "Ana" && it.tipoColaboracionId == 2L }) } returns
            Response.success(SolicitudResponse(id = 12L, estado = "RECIBIDA"))
        val repo = VinculacionRepository(context, api)

        val resultado = repo.crear(
            SolicitudRequest(
                nombreContacto = "Ana",
                email = "ana@corpaliv.cl",
                tipoColaboracionId = 2L,
                mensaje = "Hola"
            )
        )

        assertEquals(12L, resultado.getOrThrow().id)
    }

    @Test
    fun `vinculacion tipos devuelve vacio si el backend responde error`() = runTest {
        coEvery { api.tiposColaboracion() } returns errorJson(500, "")
        val repo = VinculacionRepository(context, api)

        val resultado = repo.tipos()

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull()!!.message!!.contains("Error al cargar tipos"))
    }

    // ------------------------------------------------------------------
    // ContenidoRepository
    // ------------------------------------------------------------------

    @Test
    fun `contenidos inicio exitoso devuelve el agregado`() = runTest {
        val dto = InicioDto(programas = listOf(ProgramaDto(id = 1L, nombre = "Programa")))
        coEvery { api.inicio() } returns Response.success(dto)
        val repo = ContenidoRepository(context, api)

        val resultado = repo.inicio()

        assertEquals("Programa", resultado.getOrThrow().programas.single().nombre)
    }

    @Test
    fun `contenidos inicio con error 503 informa fallback con codigo`() = runTest {
        coEvery { api.inicio() } returns errorJson(503, "")
        val repo = ContenidoRepository(context, api)

        val resultado = repo.inicio()

        assertEquals("No se pudo cargar el contenido. (HTTP 503)", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `contenidos programas con body nulo falla con mensaje claro`() = runTest {
        coEvery { api.programas() } returns Response.success(null)
        val repo = ContenidoRepository(context, api)

        val resultado = repo.programas()

        assertEquals("Respuesta vacía del servidor.", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `contenidos indicadores con error usa mensaje json del backend`() = runTest {
        coEvery { api.indicadores() } returns Response.error(
            500, "{\"message\":\"Error interno de contenidos\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = ContenidoRepository(context, api)

        val resultado = repo.indicadores()

        assertEquals("Error interno de contenidos", resultado.exceptionOrNull()?.message)
    }

    // ------------------------------------------------------------------
    // DonacionRepository
    // ------------------------------------------------------------------

    @Test
    fun `donacion crear exitosa devuelve la respuesta`() = runTest {
        coEvery { api.crearDonacion(any()) } returns Response.success(DonacionResponse(id = 7L, estado = "PENDIENTE"))
        val repo = DonacionRepository(context, api)

        val resultado = repo.crear(
            DonacionRequest(
                nombreDonante = "Ana",
                email = "ana@corpaliv.cl",
                rut = "12.345.678-9",
                monto = 10_000L,
                medioPago = "TRANSBANK"
            )
        )

        assertEquals(7L, resultado.getOrThrow().id)
    }

    @Test
    fun `donacion crear con 400 muestra mensaje del backend`() = runTest {
        coEvery { api.crearDonacion(any()) } returns Response.error(
            400, "{\"message\":\"El RUT no es válido\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = DonacionRepository(context, api)

        val resultado = repo.crear(
            DonacionRequest(
                nombreDonante = "Ana",
                email = "ana@corpaliv.cl",
                rut = "1-9",
                monto = 10_000L,
                medioPago = "TRANSBANK"
            )
        )

        assertEquals("El RUT no es válido", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `donacion crear con 500 sin body usa fallback con codigo`() = runTest {
        coEvery { api.crearDonacion(any()) } returns errorJson(500, "")
        val repo = DonacionRepository(context, api)

        val resultado = repo.crear(
            DonacionRequest(
                nombreDonante = "Ana",
                email = "ana@corpaliv.cl",
                rut = "12.345.678-9",
                monto = 10_000L,
                medioPago = "FLOW"
            )
        )

        assertEquals("No se pudo registrar la donación (HTTP 500)", resultado.exceptionOrNull()?.message)
    }

    // ------------------------------------------------------------------
    // AuthRepository
    // ------------------------------------------------------------------

    private fun authRepo(
        preferences: UserPreferences = mockk(relaxed = true),
        tokenStore: TokenStore = mockk(relaxed = true)
    ) = AuthRepository(preferences, context, api, tokenStore)

    private val loginOk = AuthResponse(
        accessToken = "access-1",
        refreshToken = "refresh-1",
        usuario = UserResponse(
            id = 2L,
            nombre = "Gestor",
            email = "gestor@corpaliv.cl",
            rol = Roles.GESTOR
        )
    )

    @Test
    fun `auth login exitoso guarda tokens rol y sesion`() = runTest {
        val preferences: UserPreferences = mockk(relaxed = true)
        val tokenStore: TokenStore = mockk(relaxed = true)
        coEvery { preferences.guardarSesion(any()) } returns Unit
        coEvery { preferences.guardarCuenta(any()) } returns Unit
        coEvery { api.login(match { it.email == "gestor@corpaliv.cl" && it.password == "Gestor1234!" }) } returns
            Response.success(loginOk)
        val repo = authRepo(preferences, tokenStore)

        val resultado = repo.iniciarSesion(" Gestor@Corpaliv.cl ", "Gestor1234!")

        val usuario = resultado.getOrThrow()
        assertEquals(Roles.GESTOR, usuario.rol)
        assertEquals("gestor@corpaliv.cl", usuario.email)
        verify { tokenStore.saveAccessToken("access-1") }
        verify { tokenStore.saveRefreshToken("refresh-1") }
        verify { tokenStore.saveRol(Roles.GESTOR) }
        coVerify { preferences.guardarSesion("gestor@corpaliv.cl") }
        coVerify { preferences.guardarCuenta(match { it.usuario.rol == Roles.GESTOR }) }
    }

    @Test
    fun `auth login fallido propaga mensaje del backend y no guarda tokens`() = runTest {
        val tokenStore: TokenStore = mockk(relaxed = true)
        coEvery { api.login(any()) } returns Response.error(
            401, "{\"message\":\"Credenciales inválidas\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = authRepo(tokenStore = tokenStore)

        val resultado = repo.iniciarSesion("ana@corpaliv.cl", "mal")

        assertEquals("Credenciales inválidas", resultado.exceptionOrNull()?.message)
        verify(exactly = 0) { tokenStore.saveAccessToken(any()) }
    }

    @Test
    fun `auth login con 401 sin body usa fallback de credenciales`() = runTest {
        coEvery { api.login(any()) } returns errorJson(401, "")
        val repo = authRepo()

        val resultado = repo.iniciarSesion("ana@corpaliv.cl", "mal")

        assertEquals("Tu sesión expiró. Inicia sesión nuevamente.", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `auth registrar guarda sesion y devuelve rol USER por defecto`() = runTest {
        val preferences: UserPreferences = mockk(relaxed = true)
        val tokenStore: TokenStore = mockk(relaxed = true)
        coEvery { preferences.guardarSesion(any()) } returns Unit
        coEvery { preferences.guardarCuenta(any()) } returns Unit
        coEvery {
            api.register(match { it.email == "ana@corpaliv.cl" && it.aceptaTerminos && it.password == "NuevaClave1!" })
        } returns Response.success(
            AuthResponse(
                accessToken = "a",
                refreshToken = "r",
                usuario = UserResponse(nombre = "Ana", email = "ana@corpaliv.cl", rol = null)
            )
        )
        val repo = authRepo(preferences, tokenStore)

        val usuario = repo.registrar("Ana", "Ana@Corpaliv.cl", "912345678", "10/05/1990", true, "NuevaClave1!").getOrThrow()

        assertEquals(Roles.USER, usuario.rol)
        verify { tokenStore.saveRol(Roles.USER) }
    }

    @Test
    fun `auth refrescarSesion exitoso guarda el nuevo par de tokens`() = runTest {
        val tokenStore: TokenStore = mockk(relaxed = true)
        every { tokenStore.getRefreshToken() } returns "refresh-viejo"
        coEvery { api.refresh(match { it.refreshToken == "refresh-viejo" }) } returns Response.success(
            AuthResponse(
                accessToken = "access-nuevo",
                refreshToken = "refresh-nuevo",
                usuario = UserResponse(rol = Roles.ADMIN)
            )
        )
        val repo = authRepo(tokenStore = tokenStore)

        val respuesta = repo.refrescarSesion().getOrThrow()

        assertEquals("access-nuevo", respuesta.accessToken)
        verify { tokenStore.saveTokens("access-nuevo", "refresh-nuevo") }
    }

    @Test
    fun `auth refrescarSesion sin refresh token falla sin llamar al API`() = runTest {
        val tokenStore: TokenStore = mockk(relaxed = true)
        every { tokenStore.getRefreshToken() } returns null
        val repo = authRepo(tokenStore = tokenStore)

        val resultado = repo.refrescarSesion()

        assertTrue(resultado.isFailure)
        coVerify(exactly = 0) { api.refresh(any()) }
    }

    @Test
    fun `auth refrescarSesion con 401 propaga mensaje`() = runTest {
        val tokenStore: TokenStore = mockk(relaxed = true)
        every { tokenStore.getRefreshToken() } returns "refresh-vencido"
        coEvery { api.refresh(any()) } returns Response.error(
            401, "{\"message\":\"Refresh token expirado\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = authRepo(tokenStore = tokenStore)

        val resultado = repo.refrescarSesion()

        assertEquals("Refresh token expirado", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `auth solicitarRecuperacion devuelve token demo si el backend lo expone`() = runTest {
        coEvery { api.forgotPassword(match { it.email == "ana@corpaliv.cl" }) } returns Response.success(
            PasswordResetResponse(message = "Token generado", resetToken = "abc-123")
        )
        val repo = authRepo()

        val respuesta = repo.solicitarRecuperacion("Ana@Corpaliv.cl ").getOrThrow()

        assertEquals("abc-123", respuesta.resetToken)
    }

    @Test
    fun `auth solicitarRecuperacion propaga error 429`() = runTest {
        coEvery { api.forgotPassword(any()) } returns Response.error(
            429, "{\"message\":\"Demasiados intentos\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = authRepo()

        val resultado = repo.solicitarRecuperacion("ana@corpaliv.cl")

        assertEquals("Demasiados intentos", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `auth restablecerPassword exitoso devuelve mensaje`() = runTest {
        coEvery { api.resetPassword(match { it.token == "tok" && it.password == "NuevaClave1!" }) } returns
            Response.success(PasswordResetResponse(message = "Contraseña actualizada"))
        val repo = authRepo()

        assertEquals("Contraseña actualizada", repo.restablecerPassword("tok", "NuevaClave1!").getOrThrow())
    }

    @Test
    fun `auth restablecerPassword con token expirado propaga el error`() = runTest {
        coEvery { api.resetPassword(any()) } returns Response.error(
            400, "{\"message\":\"El token expiró o ya fue utilizado\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = authRepo()

        val resultado = repo.restablecerPassword("viejo", "NuevaClave1!")

        assertEquals("El token expiró o ya fue utilizado", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `auth actualizarPerfil guarda rol y actualiza cuenta local`() = runTest {
        val preferences: UserPreferences = mockk(relaxed = true)
        val tokenStore: TokenStore = mockk(relaxed = true)
        coEvery { preferences.buscarCuenta("auditor@corpaliv.cl") } returns null
        coEvery { api.actualizarPerfil(any()) } returns Response.success(
            UserResponse(nombre = "Auditora", email = "auditor@corpaliv.cl", rol = Roles.AUDITOR)
        )
        val repo = authRepo(preferences, tokenStore)

        val usuario = repo.actualizarPerfil("Auditora", "912345678", "10/05/1990", false).getOrThrow()

        assertEquals(Roles.AUDITOR, usuario.rol)
        verify { tokenStore.saveRol(Roles.AUDITOR) }
    }

    @Test
    fun `auth actualizarPerfil con 403 propaga mensaje`() = runTest {
        coEvery { api.actualizarPerfil(any()) } returns errorJson(403, "")
        val repo = authRepo()

        val resultado = repo.actualizarPerfil("Ana", "912345678", "10/05/1990", true)

        assertEquals("No tienes permisos para realizar esta acción.", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `auth cambiarPassword exitoso no lanza error`() = runTest {
        coEvery { api.cambiarPassword(match { it.passwordActual == "Vieja1!" && it.passwordNueva == "NuevaClave1!" }) } returns
            Response.success(Unit)
        val repo = authRepo()

        assertTrue(repo.cambiarPassword("Vieja1!", "NuevaClave1!").isSuccess)
    }

    @Test
    fun `auth cambiarPassword con password actual incorrecta propaga mensaje`() = runTest {
        coEvery { api.cambiarPassword(any()) } returns Response.error(
            400, "{\"message\":\"La contraseña actual no coincide\"}".toResponseBody("application/json".toMediaType())
        )
        val repo = authRepo()

        val resultado = repo.cambiarPassword("mal", "NuevaClave1!")

        assertEquals("La contraseña actual no coincide", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `auth cerrarSesion revoca refresh token y limpia almacenamiento`() = runTest {
        val preferences: UserPreferences = mockk(relaxed = true)
        val tokenStore: TokenStore = mockk(relaxed = true)
        every { tokenStore.getRefreshToken() } returns "refresh-1"
        coEvery { api.logout(match { it.refreshToken == "refresh-1" }) } returns Response.success(Unit)
        coEvery { preferences.guardarSesion(null) } returns Unit
        val repo = authRepo(preferences, tokenStore)

        repo.cerrarSesion()

        coVerify { api.logout(match { it.refreshToken == "refresh-1" }) }
        verify { tokenStore.clear() }
        coVerify { preferences.guardarSesion(null) }
    }

    @Test
    fun `auth cerrarSesion limpia local aunque falle el backend`() = runTest {
        val preferences: UserPreferences = mockk(relaxed = true)
        val tokenStore: TokenStore = mockk(relaxed = true)
        every { tokenStore.getRefreshToken() } returns "refresh-1"
        coEvery { api.logout(any()) } throws RuntimeException("sin red")
        coEvery { preferences.guardarSesion(null) } returns Unit
        val repo = authRepo(preferences, tokenStore)

        repo.cerrarSesion()

        verify { tokenStore.clear() }
        coVerify { preferences.guardarSesion(null) }
    }

    @Test
    fun `auth rolActual lee el rol guardado en TokenStore`() {
        val tokenStore: TokenStore = mockk(relaxed = true)
        every { tokenStore.getRol() } returns Roles.ADMIN
        val repo = authRepo(tokenStore = tokenStore)

        assertEquals(Roles.ADMIN, repo.rolActual())
    }

    @Test
    fun `auth obtenerUsuario sincroniza rol desde el backend`() = runTest {
        val tokenStore: TokenStore = mockk(relaxed = true)
        coEvery { api.me() } returns Response.success(
            UserResponse(nombre = "Gestor", email = "gestor@corpaliv.cl", rol = Roles.GESTOR)
        )
        val repo = authRepo(tokenStore = tokenStore)

        val usuario = repo.obtenerUsuario("gestor@corpaliv.cl")

        assertEquals(Roles.GESTOR, usuario?.rol)
        verify { tokenStore.saveRol(Roles.GESTOR) }
    }
}
