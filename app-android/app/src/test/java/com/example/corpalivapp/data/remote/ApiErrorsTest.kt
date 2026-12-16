package com.example.corpalivapp.data.remote

import android.app.Application
import com.example.corpalivapp.data.repository.ExternalApiRepository
import com.example.corpalivapp.data.repository.VinculacionRepository
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.dto.AuthResponse
import com.example.corpalivapp.data.remote.dto.SolicitudResponse
import io.mockk.every
import io.mockk.mockk
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ApiErrorsTest {

    @Test
    fun `extrae el campo message del json del backend`() {
        val body = "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Solo ADMIN puede eliminar\",\"path\":\"/x\"}"

        assertEquals("Solo ADMIN puede eliminar", ApiErrors.mensaje(body, 403, "fallback"))
    }

    @Test
    fun `sin body usa mensajes por codigo http`() {
        assertEquals("Tu sesión expiró. Inicia sesión nuevamente.", ApiErrors.mensaje(null, 401, "fallback"))
        assertEquals("No tienes permisos para realizar esta acción.", ApiErrors.mensaje("", 403, "fallback"))
        assertEquals("El recurso solicitado no existe.", ApiErrors.mensaje("  ", 404, "fallback"))
    }

    @Test
    fun `body no json o sin message usa fallback con codigo`() {
        assertEquals("No se pudo guardar (HTTP 500)", ApiErrors.mensaje("<html>error</html>", 500, "No se pudo guardar"))
        assertEquals("No se pudo guardar (HTTP 500)", ApiErrors.mensaje("{\"error\":\"x\"}", 500, "No se pudo guardar"))
        assertEquals("No se pudo guardar (HTTP 422)", ApiErrors.mensaje("{\"message\":\"   \"}", 422, "No se pudo guardar"))
    }

    @Test
    fun `roles distingue permisos de cada perfil`() {
        assertEquals(true, com.example.corpalivapp.data.model.Roles.esGestor("GESTOR"))
        assertEquals(true, com.example.corpalivapp.data.model.Roles.esAdmin("ADMIN"))
        assertEquals(true, com.example.corpalivapp.data.model.Roles.esAuditor("AUDITOR"))
        assertEquals(false, com.example.corpalivapp.data.model.Roles.esStaff("USER"))
        assertEquals(true, com.example.corpalivapp.data.model.Roles.esStaff("AUDITOR"))
        assertEquals("Auditor (solo lectura)", com.example.corpalivapp.data.model.Roles.etiqueta("AUDITOR"))
    }

    @Test
    fun `estado de solicitud tiene etiquetas legibles para todos los estados`() {
        val estados = com.example.corpalivapp.data.remote.dto.EstadoSolicitud
        estados.todos.forEach { estado ->
            assertEquals(true, estados.etiqueta(estado) != estado)
        }
        assertEquals("Sin estado", estados.etiqueta(null))
        assertEquals("OTRO", estados.etiqueta("OTRO"))
    }
}
