package com.example.corpalivapp.data.repository

import android.content.Context
import com.example.corpalivapp.data.local.UserPreferences
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.TokenStore
import com.example.corpalivapp.data.remote.dto.LoginRequest
import com.example.corpalivapp.data.remote.dto.RegisterRequest
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val preferences: UserPreferences,
    private val context: Context
) {
    private val api = RetrofitClient.api(context)
    private val tokenStore = TokenStore(context)

    fun sesionEmail(): Flow<String?> = preferences.sesionEmail
    fun portadaPath(): Flow<String?> = preferences.portadaPath
    fun avatarPath(): Flow<String?> = preferences.avatarPath

    suspend fun registrar(
        nombre: String,
        email: String,
        telefono: String,
        fechaNacimiento: String,
        notificaciones: Boolean,
        password: String
    ): Result<Usuario> = runCatching {
        val resp = api.register(
            RegisterRequest(
                nombre = nombre.trim(),
                email = email.trim().lowercase(),
                telefono = telefono.trim(),
                fechaNacimiento = fechaNacimiento.trim(),
                notificaciones = notificaciones,
                password = password,
                aceptaTerminos = true
            )
        )
        if (!resp.isSuccessful) error(resp.errorBody()?.string() ?: "No se pudo crear la cuenta.")
        val body = resp.body() ?: error("Respuesta vacía del servidor.")
        tokenStore.saveAccessToken(body.accessToken)
        tokenStore.saveRefreshToken(body.refreshToken)
        val u = body.usuario
        val usuario = Usuario(
            nombre = u?.nombre.orEmpty(),
            email = u?.email.orEmpty(),
            telefono = u?.telefono.orEmpty(),
            fechaNacimiento = u?.fechaNacimiento.orEmpty(),
            notificaciones = u?.notificaciones ?: true
        )
        preferences.guardarSesion(usuario.email)
        usuario
    }

    suspend fun iniciarSesion(email: String, password: String): Result<Usuario> = runCatching {
        val resp = api.login(LoginRequest(email.trim().lowercase(), password))
        if (!resp.isSuccessful) error(resp.errorBody()?.string() ?: "Credenciales inválidas.")
        val body = resp.body() ?: error("Respuesta vacía del servidor.")
        tokenStore.saveAccessToken(body.accessToken)
        tokenStore.saveRefreshToken(body.refreshToken)
        val u = body.usuario
        val usuario = Usuario(
            nombre = u?.nombre.orEmpty(),
            email = u?.email.orEmpty(),
            telefono = u?.telefono.orEmpty(),
            fechaNacimiento = u?.fechaNacimiento.orEmpty(),
            notificaciones = u?.notificaciones ?: true
        )
        preferences.guardarSesion(usuario.email)
        usuario
    }

    suspend fun cerrarSesion() {
        tokenStore.clear()
        preferences.guardarSesion(null)
    }

    suspend fun obtenerUsuario(email: String): Usuario? {
        return try {
            val resp = api.me()
            if (resp.isSuccessful) {
                val u = resp.body()
                Usuario(
                    nombre = u?.nombre.orEmpty(),
                    email = u?.email.orEmpty(),
                    telefono = u?.telefono.orEmpty(),
                    fechaNacimiento = u?.fechaNacimiento.orEmpty(),
                    notificaciones = u?.notificaciones ?: true
                )
            } else preferences.buscarCuenta(email)?.usuario
        } catch (_: Exception) {
            preferences.buscarCuenta(email)?.usuario
        }
    }

    suspend fun guardarPortada(path: String?) = preferences.guardarPortada(path)
    suspend fun guardarAvatar(path: String?) = preferences.guardarAvatar(path)
}
