package com.example.corpalivapp.data.repository

import android.content.Context
import com.example.corpalivapp.data.local.UserPreferences
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.data.remote.ApiErrors
import com.example.corpalivapp.data.remote.RetrofitClient
import com.example.corpalivapp.data.remote.TokenStore
import com.example.corpalivapp.data.remote.api.ApiService
import com.example.corpalivapp.data.remote.dto.AuthResponse
import com.example.corpalivapp.data.remote.dto.ChangePasswordRequest
import com.example.corpalivapp.data.remote.dto.ForgotPasswordRequest
import com.example.corpalivapp.data.remote.dto.LoginRequest
import com.example.corpalivapp.data.remote.dto.LogoutRequest
import com.example.corpalivapp.data.remote.dto.PasswordResetResponse
import com.example.corpalivapp.data.remote.dto.RefreshRequest
import com.example.corpalivapp.data.remote.dto.RegisterRequest
import com.example.corpalivapp.data.remote.dto.ResetPasswordRequest
import com.example.corpalivapp.data.remote.dto.UpdateProfileRequest
import com.example.corpalivapp.data.remote.dto.UserResponse
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

class AuthRepository @JvmOverloads constructor(
    private val preferences: UserPreferences,
    context: Context,
    private val api: ApiService = RetrofitClient.api(context),
    private val tokenStore: TokenStore = TokenStore(context)
) {
    fun sesionEmail(): Flow<String?> = preferences.sesionEmail
    fun portadaPath(): Flow<String?> = preferences.portadaPath
    fun avatarPath(): Flow<String?> = preferences.avatarPath

    fun rolActual(): String = tokenStore.getRol()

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
        guardarSesion(resp, "No se pudo crear la cuenta.")
    }

    suspend fun iniciarSesion(email: String, password: String): Result<Usuario> = runCatching {
        val resp = api.login(LoginRequest(email.trim().lowercase(), password))
        guardarSesion(resp, "Credenciales inválidas.")
    }

    suspend fun cerrarSesion() {
        // Avisa al backend para revocar el refresh token; si falla, igual se limpia la sesion local.
        val refresh = tokenStore.getRefreshToken()
        if (!refresh.isNullOrBlank()) {
            runCatching { api.logout(LogoutRequest(refresh)) }
        }
        tokenStore.clear()
        preferences.guardarSesion(null)
    }

    /** Renueva el par de tokens usando el refresh token guardado. */
    suspend fun refrescarSesion(): Result<AuthResponse> = runCatching {
        val refresh = tokenStore.getRefreshToken()?.takeIf { it.isNotBlank() }
            ?: error("No hay sesión activa para renovar.")
        val resp = api.refresh(RefreshRequest(refresh))
        if (!resp.isSuccessful) {
            error(ApiErrors.mensaje(resp.errorBody()?.string(), resp.code(), "No se pudo renovar la sesión."))
        }
        val body = resp.body() ?: error("Respuesta vacía del servidor.")
        val access = body.accessToken?.takeIf { it.isNotBlank() } ?: error("El servidor no entregó un token válido.")
        tokenStore.saveTokens(access, body.refreshToken ?: refresh)
        body
    }

    suspend fun solicitarRecuperacion(email: String): Result<PasswordResetResponse> = runCatching {
        val resp = api.forgotPassword(ForgotPasswordRequest(email.trim().lowercase()))
        if (!resp.isSuccessful) {
            error(ApiErrors.mensaje(resp.errorBody()?.string(), resp.code(), "No se pudo solicitar la recuperación."))
        }
        resp.body() ?: PasswordResetResponse(message = "Revisa tu correo para continuar.")
    }

    suspend fun restablecerPassword(token: String, nuevaPassword: String): Result<String> = runCatching {
        val resp = api.resetPassword(ResetPasswordRequest(token.trim(), nuevaPassword))
        if (!resp.isSuccessful) {
            error(ApiErrors.mensaje(resp.errorBody()?.string(), resp.code(), "No se pudo restablecer la contraseña."))
        }
        resp.body()?.message ?: "Contraseña actualizada correctamente."
    }

    suspend fun obtenerUsuario(email: String): Usuario? {
        return try {
            val resp = api.me()
            if (resp.isSuccessful) {
                resp.body()?.toUsuario()?.also { tokenStore.saveRol(it.rol) }
            } else preferences.buscarCuenta(email)?.usuario
        } catch (_: Exception) {
            preferences.buscarCuenta(email)?.usuario
        }
    }

    suspend fun actualizarPerfil(
        nombre: String,
        telefono: String,
        fechaNacimiento: String,
        notificaciones: Boolean
    ): Result<Usuario> = runCatching {
        val resp = api.actualizarPerfil(
            UpdateProfileRequest(
                nombre = nombre.trim(),
                telefono = telefono.trim(),
                fechaNacimiento = fechaNacimiento.trim(),
                notificaciones = notificaciones
            )
        )
        if (!resp.isSuccessful) {
            error(ApiErrors.mensaje(resp.errorBody()?.string(), resp.code(), "No se pudo actualizar el perfil."))
        }
        val usuario = (resp.body() ?: error("Respuesta vacía del servidor.")).toUsuario()
        tokenStore.saveRol(usuario.rol)
        preferences.buscarCuenta(usuario.email)?.let { cuenta ->
            preferences.guardarCuenta(cuenta.copy(usuario = usuario))
        }
        usuario
    }

    suspend fun cambiarPassword(actual: String, nueva: String): Result<Unit> = runCatching {
        val resp = api.cambiarPassword(ChangePasswordRequest(actual, nueva))
        if (!resp.isSuccessful) {
            error(ApiErrors.mensaje(resp.errorBody()?.string(), resp.code(), "No se pudo cambiar la contraseña."))
        }
    }

    suspend fun guardarPortada(path: String?) = preferences.guardarPortada(path)
    suspend fun guardarAvatar(path: String?) = preferences.guardarAvatar(path)

    private suspend fun guardarSesion(resp: Response<AuthResponse>, fallback: String): Usuario {
        if (!resp.isSuccessful) {
            error(ApiErrors.mensaje(resp.errorBody()?.string(), resp.code(), fallback))
        }
        val body = resp.body() ?: error("Respuesta vacía del servidor.")
        tokenStore.saveAccessToken(body.accessToken)
        tokenStore.saveRefreshToken(body.refreshToken)
        val usuario = (body.usuario ?: UserResponse()).toUsuario()
        tokenStore.saveRol(usuario.rol)
        preferences.guardarSesion(usuario.email)
        if (usuario.email.isNotBlank()) {
            preferences.guardarCuenta(
                com.example.corpalivapp.data.model.Cuenta(usuario, passwordHash = "", salt = "")
            )
        }
        return usuario
    }

    private fun UserResponse.toUsuario(): Usuario = Usuario(
        nombre = nombre.orEmpty(),
        email = email.orEmpty(),
        telefono = telefono.orEmpty(),
        fechaNacimiento = fechaNacimiento.orEmpty(),
        notificaciones = notificaciones ?: true,
        rol = rol?.takeIf { it.isNotBlank() } ?: "USER"
    )
}
