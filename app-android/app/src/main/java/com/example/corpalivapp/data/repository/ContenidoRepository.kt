package com.example.corpalivapp.data.repository

import android.content.Context
import com.example.corpalivapp.data.remote.ApiErrors
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.dto.HistoriaDto
import com.example.corpalivapp.data.remote.dto.IndicadorDto
import com.example.corpalivapp.data.remote.dto.InicioDto
import com.example.corpalivapp.data.remote.dto.ProductoDto
import com.example.corpalivapp.data.remote.dto.ProgramaDto
import retrofit2.Response

/**
 * Repositorio de contenidos publicos (ms-contenidos).
 * La app consume los endpoints publicos a traves del api-gateway.
 */
class ContenidoRepository @JvmOverloads constructor(
    context: Context,
    private val api: ApiService = RetrofitClient.api(context)
) {
    suspend fun inicio(): Result<InicioDto> = pedir("No se pudo cargar el contenido.") {
        api.inicio().cuerpo("No se pudo cargar el contenido.")
    }

    suspend fun programas(): Result<List<ProgramaDto>> = pedir("No se pudieron cargar los programas.") {
        api.programas().cuerpo("No se pudieron cargar los programas.")
    }

    suspend fun historias(): Result<List<HistoriaDto>> = pedir("No se pudieron cargar las historias.") {
        api.historias().cuerpo("No se pudieron cargar las historias.")
    }

    suspend fun indicadores(): Result<List<IndicadorDto>> = pedir("No se pudieron cargar los indicadores.") {
        api.indicadores().cuerpo("No se pudieron cargar los indicadores.")
    }

    suspend fun productos(): Result<List<ProductoDto>> = pedir("No se pudieron cargar los productos.") {
        api.productos().cuerpo("No se pudieron cargar los productos.")
    }

    private inline fun <T> pedir(fallback: String, bloque: () -> T): Result<T> = runCatching {
        bloque()
    }.recoverCatching { error ->
        throw IllegalStateException(error.message ?: fallback)
    }

    private fun <T> Response<T>.cuerpo(fallback: String): T {
        if (!isSuccessful) error(ApiErrors.mensaje(errorBody()?.string(), code(), fallback))
        return body() ?: error("Respuesta vacía del servidor.")
    }
}
