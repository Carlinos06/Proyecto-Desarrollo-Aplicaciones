package com.example.corpalivapp.data.repository


import android.content.Context
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.dto.DonacionRequest
import com.example.corpalivapp.data.remote.dto.DonacionResponse
import retrofit2.Response

class DonacionRepository(context: Context) {
    private val api = RetrofitClient.api(context)

    suspend fun crear(request: DonacionRequest): Result<DonacionResponse> = runCatching {
        val respuesta = api.crearDonacion(request)
        if (respuesta.isSuccessful) {
            respuesta.body() ?: error("Respuesta vacía del servidor.")
        } else {
            error(mensajeError(respuesta))
        }
    }

    private fun mensajeError(respuesta: Response<*>): String {
        val cuerpo = respuesta.errorBody()?.string().orEmpty()
        return cuerpo.ifBlank { "Error HTTP ${respuesta.code()}" }
    }
}
