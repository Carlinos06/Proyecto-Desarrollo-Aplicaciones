package com.example.corpalivapp.data.repository

import android.content.Context
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.dto.SolicitudRequest
import com.example.corpalivapp.data.remote.dto.SolicitudResponse
import com.example.corpalivapp.data.remote.dto.TipoColaboracionDto

class VinculacionRepository(context: Context) {
    private val api = RetrofitClient.api(context)

    suspend fun tipos(): Result<List<TipoColaboracionDto>> = runCatching {
        val r = api.tiposColaboracion()
        if (r.isSuccessful) r.body().orEmpty() else error(r.errorBody()?.string() ?: "Error al cargar tipos")
    }

    suspend fun misSolicitudes(): Result<List<SolicitudResponse>> = runCatching {
        val r = api.misSolicitudes()
        if (r.isSuccessful) r.body().orEmpty() else error(r.errorBody()?.string() ?: "Error al cargar solicitudes")
    }

    suspend fun crear(req: SolicitudRequest): Result<SolicitudResponse> = runCatching {
        val r = api.crearSolicitud(req)
        if (r.isSuccessful) r.body() ?: error("Respuesta vacía") else error(r.errorBody()?.string() ?: "Error al crear")
    }
}
