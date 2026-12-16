package com.example.corpalivapp.data.remote

import com.example.corpalivapp.BuildConfig
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.dto.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Renueva el access token cuando el backend responde 401.
 *
 * Flujo:
 * 1. Detecta el 401 y evita reintentar mas de una vez.
 * 2. Si otro hilo ya renovo el token, reintenta con el token nuevo.
 * 3. Si no, llama a POST /auth/refresh con el refresh token guardado.
 * 4. Guarda el nuevo par de tokens y reintenta la solicitud original.
 * 5. Si el refresh falla, limpia la sesion local y deja que la UI muestre el error.
 */
class TokenRefreshAuthenticator(
    private val tokenStore: TokenStore
) : Authenticator {

    private val refreshApi: ApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        if (contarIntentos(response) >= 2) return null

        val tokenUsado = response.request.header("Authorization")
            ?.removePrefix("Bearer ")
            ?.trim()
            ?: return null

        synchronized(this) {
            val tokenActual = tokenStore.getAccessToken()

            // Otro hilo ya renovo el token: reintentar con el vigente.
            if (!tokenActual.isNullOrBlank() && tokenActual != tokenUsado) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $tokenActual")
                    .build()
            }

            val refreshToken = tokenStore.getRefreshToken()?.takeIf { it.isNotBlank() }
                ?: return null

            val respuesta = runCatching {
                runBlocking { refreshApi.refresh(RefreshRequest(refreshToken)) }
            }.getOrNull()

            if (respuesta == null || !respuesta.isSuccessful) {
                tokenStore.clear()
                return null
            }

            val cuerpo = respuesta.body() ?: run {
                tokenStore.clear()
                return null
            }
            val nuevoAccess = cuerpo.accessToken?.takeIf { it.isNotBlank() } ?: run {
                tokenStore.clear()
                return null
            }

            tokenStore.saveTokens(nuevoAccess, cuerpo.refreshToken ?: refreshToken)
            cuerpo.usuario?.rol?.let { tokenStore.saveRol(it) }

            return response.request.newBuilder()
                .header("Authorization", "Bearer $nuevoAccess")
                .build()
        }
    }

    private fun contarIntentos(response: Response): Int {
        var intentos = 1
        var previa = response.priorResponse
        while (previa != null) {
            intentos++
            previa = previa.priorResponse
        }
        return intentos
    }
}
