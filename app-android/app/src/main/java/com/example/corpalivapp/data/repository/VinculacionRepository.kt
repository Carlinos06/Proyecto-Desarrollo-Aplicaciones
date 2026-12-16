package com.example.corpalivapp.data.repository

import android.content.Context
import com.example.corpalivapp.data.remote.ApiErrors
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.dto.EstadoRequest
import com.example.corpalivapp.data.remote.dto.HistorialDto
import com.example.corpalivapp.data.remote.dto.SolicitudRequest
import com.example.corpalivapp.data.remote.dto.SolicitudResponse
import com.example.corpalivapp.data.remote.dto.TipoColaboracionDto
import retrofit2.Response

class VinculacionRepository @JvmOverloads constructor(
    context: Context,
    private val api: ApiService = RetrofitClient.api(context)
) {
    suspend fun tipos(): Result<List<TipoColaboracionDto>> = runCatching {
        api.tiposColaboracion().cuerpo("Error al cargar tipos")
    }

    suspend fun misSolicitudes(): Result<List<SolicitudResponse>> = runCatching {
        api.misSolicitudes().cuerpo("Error al cargar solicitudes")
    }

    /** Solo disponible para GESTOR, AUDITOR y ADMIN (el backend responde 403 al resto). */
    suspend fun todasSolicitudes(estado: String? = null): Result<List<SolicitudResponse>> = runCatching {
        api.todasSolicitudes(estado).cuerpo("Error al cargar las solicitudes")
    }

    suspend fun crear(req: SolicitudRequest): Result<SolicitudResponse> = runCatching {
        api.crearSolicitud(req).cuerpo("Error al crear la solicitud")
    }

    suspend fun obtener(id: Long): Result<SolicitudResponse> = runCatching {
        api.solicitud(id).cuerpo("Error al obtener la solicitud")
    }

    suspend fun historial(id: Long): Result<List<HistorialDto>> = runCatching {
        api.historial(id).cuerpo("Error al cargar el historial")
    }

    suspend fun cambiarEstado(id: Long, estado: String, observacion: String? = null): Result<SolicitudResponse> = runCatching {
        api.cambiarEstado(id, EstadoRequest(estado, observacion?.takeIf { it.isNotBlank() }))
            .cuerpo("No se pudo cambiar el estado de la solicitud")
    }

    suspend fun eliminar(id: Long): Result<Unit> = runCatching {
        val respuesta = api.eliminarSolicitud(id)
        if (!respuesta.isSuccessful) {
            error(ApiErrors.mensaje(respuesta.errorBody()?.string(), respuesta.code(), "No se pudo eliminar la solicitud"))
        }
    }

    private fun <T> Response<T>.cuerpo(fallback: String): T {
        if (!isSuccessful) error(ApiErrors.mensaje(errorBody()?.string(), code(), fallback))
        return body() ?: error("Respuesta vacía del servidor.")
    }
}
