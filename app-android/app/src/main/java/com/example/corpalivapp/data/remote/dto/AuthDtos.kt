package com.example.corpalivapp.data.remote.dto

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val nombre: String,
    val email: String,
    val telefono: String = "",
    val fechaNacimiento: String = "",
    val notificaciones: Boolean = true,
    val password: String,
    val aceptaTerminos: Boolean = true
)

data class UserResponse(
    val id: Long? = null,
    val nombre: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val fechaNacimiento: String? = null,
    val notificaciones: Boolean? = true,
    val activo: Boolean? = true,
    val rol: String? = null
)

data class AuthResponse(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val tokenType: String? = null,
    val expiresIn: Long? = null,
    val usuario: UserResponse? = null
)

data class RefreshRequest(val refreshToken: String)

data class LogoutRequest(val refreshToken: String)

data class ForgotPasswordRequest(val email: String)

data class ResetPasswordRequest(val token: String, val password: String)

data class PasswordResetResponse(val message: String? = null, val resetToken: String? = null)

data class UpdateProfileRequest(
    val nombre: String,
    val telefono: String = "",
    val fechaNacimiento: String = "",
    val notificaciones: Boolean = true
)

data class ChangePasswordRequest(
    val passwordActual: String,
    val passwordNueva: String
)
