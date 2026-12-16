package com.example.corpalivapp.data.repository

import android.content.Context
import com.example.corpalivapp.data.remote.ApiErrors
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.dto.DonacionRequest
import com.example.corpalivapp.data.remote.dto.DonacionResponse

class DonacionRepository @JvmOverloads constructor(
    context: Context,
    private val api: ApiService = RetrofitClient.api(context)
) {
    suspend fun crear(request: DonacionRequest): Result<DonacionResponse> = runCatching {
        val respuesta = api.crearDonacion(request)
        if (respuesta.isSuccessful) {
            respuesta.body() ?: error("Respuesta vacía del servidor.")
        } else {
            error(ApiErrors.mensaje(respuesta.errorBody()?.string(), respuesta.code(), "No se pudo registrar la donación"))
        }
    }
}
