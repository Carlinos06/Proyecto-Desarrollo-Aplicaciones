package com.example.corpalivapp.data.remote.api

import com.example.corpalivapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("auth/me")
    suspend fun me(): Response<UserResponse>

    @GET("vinculaciones/tipos")
    suspend fun tiposColaboracion(): Response<List<TipoColaboracionDto>>

    @POST("vinculaciones/solicitudes")
    suspend fun crearSolicitud(@Body request: SolicitudRequest): Response<SolicitudResponse>

    @GET("vinculaciones/solicitudes/mis")
    suspend fun misSolicitudes(): Response<List<SolicitudResponse>>

    @POST("donaciones")
    suspend fun crearDonacion(@Body request: DonacionRequest): Response<DonacionResponse>
}
