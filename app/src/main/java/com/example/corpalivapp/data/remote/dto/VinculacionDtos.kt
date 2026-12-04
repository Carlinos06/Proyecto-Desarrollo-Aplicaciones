package com.example.corpalivapp.data.remote.dto

data class TipoColaboracionDto(
    val id: Long? = null,
    val codigo: String? = null,
    val nombre: String? = null,
    val descripcion: String? = null
)

data class SolicitudRequest(
    val nombreContacto: String,
    val organizacion: String? = "",
    val email: String? = "",
    val telefono: String? = "",
    val tipoColaboracionId: Long,
    val programaId: Long? = null,
    val productoId: Long? = null,
    val mensaje: String,
    val aceptaPrivacidad: Boolean = true
)

data class SolicitudResponse(
    val id: Long? = null,
    val userId: Long? = null,
    val nombreContacto: String? = null,
    val organizacion: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val tipoColaboracion: TipoColaboracionDto? = null,
    val mensaje: String? = null,
    val aceptaPrivacidad: Boolean? = null,
    val estado: String? = null,
    val fechaCreacion: String? = null
)
