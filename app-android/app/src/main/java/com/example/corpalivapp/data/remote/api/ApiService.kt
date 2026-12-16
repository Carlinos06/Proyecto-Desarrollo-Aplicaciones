package com.example.corpalivapp.data.remote.api

import com.example.corpalivapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ------------------------------------------------------------------
    // Autenticacion (ms-auth)
    // ------------------------------------------------------------------

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest): Response<Unit>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<PasswordResetResponse>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<PasswordResetResponse>

    @GET("auth/me")
    suspend fun me(): Response<UserResponse>

    @PUT("auth/me")
    suspend fun actualizarPerfil(@Body request: UpdateProfileRequest): Response<UserResponse>

    @PUT("auth/me/password")
    suspend fun cambiarPassword(@Body request: ChangePasswordRequest): Response<Unit>

    // ------------------------------------------------------------------
    // Contenidos publicos (ms-contenidos)
    // ------------------------------------------------------------------

    @GET("contenidos/public/inicio")
    suspend fun inicio(): Response<InicioDto>

    @GET("contenidos/public/programas")
    suspend fun programas(): Response<List<ProgramaDto>>

    @GET("contenidos/public/historias")
    suspend fun historias(): Response<List<HistoriaDto>>

    @GET("contenidos/public/indicadores")
    suspend fun indicadores(): Response<List<IndicadorDto>>

    @GET("contenidos/public/productos")
    suspend fun productos(): Response<List<ProductoDto>>

    // ------------------------------------------------------------------
    // Vinculacion (ms-vinculacion)
    // ------------------------------------------------------------------

    @GET("vinculaciones/tipos")
    suspend fun tiposColaboracion(): Response<List<TipoColaboracionDto>>

    @POST("vinculaciones/solicitudes")
    suspend fun crearSolicitud(@Body request: SolicitudRequest): Response<SolicitudResponse>

    @GET("vinculaciones/solicitudes/mis")
    suspend fun misSolicitudes(): Response<List<SolicitudResponse>>

    /** Lista todas las solicitudes (GESTOR / AUDITOR / ADMIN). */
    @GET("vinculaciones/solicitudes")
    suspend fun todasSolicitudes(@Query("estado") estado: String? = null): Response<List<SolicitudResponse>>

    @GET("vinculaciones/solicitudes/{id}")
    suspend fun solicitud(@Path("id") id: Long): Response<SolicitudResponse>

    @GET("vinculaciones/solicitudes/{id}/historial")
    suspend fun historial(@Path("id") id: Long): Response<List<HistorialDto>>

    /** Cambia el estado de una solicitud (GESTOR / ADMIN). */
    @PATCH("vinculaciones/solicitudes/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Long,
        @Body request: EstadoRequest
    ): Response<SolicitudResponse>

    /** Elimina una solicitud (solo ADMIN). */
    @DELETE("vinculaciones/solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Long): Response<Unit>

    // ------------------------------------------------------------------
    // Donaciones (ms-donaciones)
    // ------------------------------------------------------------------

    @POST("donaciones")
    suspend fun crearDonacion(@Body request: DonacionRequest): Response<DonacionResponse>
}
